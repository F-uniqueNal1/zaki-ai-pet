package app.zaki.pet.feature.ai

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val CHAT_PATH = "/v1/chat"
private const val STORY_PATH = "/v1/story"
private const val HTTP_OK = 200
private const val HTTPS_PREFIX = "https://"
private const val MAX_EXCLUDE_TITLES = 5

@Serializable
private data class ChatRequestDto(val message: String, val language: String, val stage: String, val personality: String)

@Serializable
private data class StoryRequestDto(
    val kind: String,
    val language: String,
    val stage: String,
    val personality: String,
    val excludeTitles: List<String>? = null
)

@Serializable
private data class ChatResponseDto(val reply: String = "", val provider: String = "", val model: String = "")

@Serializable
private data class StoryResponseDto(
    val kind: String = "",
    val title: String? = null,
    val pages: List<String> = emptyList(),
    val cues: List<String> = emptyList(),
    val text: String? = null,
    val cue: String? = null,
    val provider: String = "",
    val model: String = ""
)

/**
 * Talks to the Phase 4 Cloudflare Worker (`/v1/chat`, `/v1/story`). The app never holds
 * provider keys; any error, timeout, non-200, or unexpected body becomes `null` so callers
 * silently drop into Classic Mode.
 */
class WorkerAiGateway(private val transport: AiHttpTransport, baseUrl: String) : AiGateway {

    private val normalizedBaseUrl = baseUrl.trim().trimEnd('/')
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
    }

    override suspend fun chat(request: AiChatRequest): AiChatResponse? {
        val message = request.message.trim()
        val configured = isConfigured() && message.isNotEmpty()
        val payload = ChatRequestDto(
            message = message,
            language = request.language.apiCode,
            stage = request.stage.name,
            personality = request.personality.name
        )
        return if (configured) {
            parseChatResponse(postChat(payload))
        } else {
            null
        }
    }

    override suspend fun story(request: AiStoryRequest): AiStoryResponse? {
        val payload = buildStoryRequest(request)
        return if (isConfigured()) {
            parseStory(postStory(payload))
        } else {
            null
        }
    }

    private fun buildStoryRequest(request: AiStoryRequest): StoryRequestDto {
        val eligibleTitles = request.kind == AiStoryKind.STORY
        val excludeTitles = if (eligibleTitles) {
            request.excludeTitles
                .map { title -> title.trim() }
                .filter { title -> title.isNotEmpty() }
                .take(MAX_EXCLUDE_TITLES)
                .takeIf { titles -> titles.isNotEmpty() }
        } else {
            null
        }
        return StoryRequestDto(
            kind = request.kind.apiCode,
            language = request.language.apiCode,
            stage = request.stage.name,
            personality = request.personality.name,
            excludeTitles = excludeTitles
        )
    }

    private suspend fun postChat(payload: ChatRequestDto): ChatResponseDto? {
        val body = json.encodeToString(ChatRequestDto.serializer(), payload)
        val response = transport.postJson(normalizedBaseUrl + CHAT_PATH, body)
        return if (response == null || response.statusCode != HTTP_OK) {
            null
        } else {
            decode { json.decodeFromString(ChatResponseDto.serializer(), response.body) }
        }
    }

    private suspend fun postStory(payload: StoryRequestDto): StoryResponseDto? {
        val body = json.encodeToString(StoryRequestDto.serializer(), payload)
        val response = transport.postJson(normalizedBaseUrl + STORY_PATH, body)
        return if (response == null || response.statusCode != HTTP_OK) {
            null
        } else {
            decode { json.decodeFromString(StoryResponseDto.serializer(), response.body) }
        }
    }

    private fun parseChatResponse(dto: ChatResponseDto?): AiChatResponse? {
        val reply = dto?.reply?.trim().orEmpty()
        return if (reply.isEmpty() || dto == null) {
            null
        } else {
            AiChatResponse(
                reply = reply,
                provider = dto.provider.trim(),
                model = dto.model.trim()
            )
        }
    }

    private fun parseStory(dto: StoryResponseDto?): AiStoryResponse? = when (dto?.kind) {
        AiStoryKind.STORY.apiCode -> parseGeneratedStory(dto)
        AiStoryKind.JOKE.apiCode -> parseGeneratedJoke(dto)
        else -> null
    }

    private fun parseGeneratedStory(dto: StoryResponseDto): AiStoryResponse? {
        val title = dto.title?.trim().orEmpty()
        val pages = dto.pages.map { page -> page.trim() }.filter { page -> page.isNotEmpty() }
        return if (title.isEmpty() || pages.isEmpty()) {
            null
        } else {
            AiStoryResponse.Story(
                title = title,
                pages = pages,
                cues = dto.cues.mapNotNull(AiStoryCue::fromApi),
                provider = dto.provider.trim(),
                model = dto.model.trim()
            )
        }
    }

    private fun parseGeneratedJoke(dto: StoryResponseDto): AiStoryResponse? {
        val text = dto.text?.trim().orEmpty()
        return if (text.isEmpty()) {
            null
        } else {
            AiStoryResponse.Joke(
                text = text,
                cue = AiStoryCue.fromApi(dto.cue) ?: AiStoryCue.CURIOUS,
                provider = dto.provider.trim(),
                model = dto.model.trim()
            )
        }
    }

    private fun isConfigured(): Boolean = normalizedBaseUrl.startsWith(HTTPS_PREFIX)

    private inline fun <T> decode(block: () -> T): T? = try {
        block()
    } catch (_: IllegalArgumentException) {
        null
    }
}
