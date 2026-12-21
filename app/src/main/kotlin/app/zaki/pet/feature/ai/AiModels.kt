package app.zaki.pet.feature.ai

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage

enum class AiLanguage(val apiCode: String) {
    EN("en"),
    AR("ar")
}

enum class AiStoryKind(val apiCode: String) {
    STORY("STORY"),
    JOKE("JOKE")
}

enum class AiStoryCue {
    CALM,
    GIGGLY,
    EXCITED,
    CURIOUS,
    PROUD
    ;

    companion object {
        fun fromApi(value: String?): AiStoryCue? {
            val normalized = value?.trim()?.uppercase() ?: return null
            return entries.firstOrNull { cue -> cue.name == normalized }
        }
    }
}

data class AiChatRequest(
    val message: String,
    val language: AiLanguage,
    val stage: GrowthStage,
    val personality: PetPersonality
)

data class AiChatResponse(val reply: String, val provider: String, val model: String)

data class AiStoryRequest(
    val kind: AiStoryKind,
    val language: AiLanguage,
    val stage: GrowthStage,
    val personality: PetPersonality,
    val excludeTitles: List<String> = emptyList()
)

enum class AiRiddleKind(val apiCode: String) {
    RIDDLE("RIDDLE"),
    TRIVIA("TRIVIA")
}

data class AiRiddleRequest(
    val kind: AiRiddleKind,
    val language: AiLanguage,
    val stage: GrowthStage,
    val personality: PetPersonality
)

data class AiRiddleResponse(
    val question: String,
    val options: List<String>,
    val answerIndex: Int,
    val provider: String,
    val model: String
)

sealed interface AiStoryResponse {
    data class Story(
        val title: String,
        val pages: List<String>,
        val cues: List<AiStoryCue>,
        val provider: String,
        val model: String
    ) : AiStoryResponse

    data class Joke(val text: String, val cue: AiStoryCue, val provider: String, val model: String) : AiStoryResponse
}

interface AiGateway {
    /** Returns null on any failure or when Smart AI is not configured, never throws. */
    suspend fun chat(request: AiChatRequest): AiChatResponse?

    /** Returns null on any failure; callers silently fall back to offline content. */
    suspend fun story(request: AiStoryRequest): AiStoryResponse?

    /** Returns null on any failure; callers silently fall back to offline content. */
    suspend fun riddle(request: AiRiddleRequest): AiRiddleResponse? = null
}
