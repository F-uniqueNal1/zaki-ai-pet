package app.zaki.pet.feature.riddles.data

import app.zaki.pet.feature.ai.AiGateway
import app.zaki.pet.feature.ai.AiPolicy
import app.zaki.pet.feature.ai.AiRiddleKind
import app.zaki.pet.feature.ai.AiRiddleRequest
import app.zaki.pet.feature.ai.AiRiddleResponse
import app.zaki.pet.feature.riddles.domain.OfflineRiddleLibrary
import app.zaki.pet.feature.riddles.domain.RiddleCategory
import app.zaki.pet.feature.riddles.domain.RiddlePhrase
import app.zaki.pet.feature.riddles.domain.RiddleProvider
import app.zaki.pet.feature.riddles.domain.RiddleQuestion
import app.zaki.pet.feature.riddles.domain.RiddleRequest
import javax.inject.Inject

/**
 * Uses the Worker AI gateway when Smart AI is active, and silently falls back to the
 * built-in [OfflineRiddleLibrary] in Classic Mode or on any network/validation failure.
 */
class OnlineRiddleProvider @Inject constructor(private val aiGateway: AiGateway, private val aiPolicy: AiPolicy) :
    RiddleProvider {

    override suspend fun nextQuestion(request: RiddleRequest): RiddleQuestion {
        if (!aiPolicy.smartAiActive()) return offlineQuestion(request)
        val generated = requestOnlineQuestion(request)
        return generated ?: offlineQuestion(request)
    }

    private suspend fun requestOnlineQuestion(request: RiddleRequest): RiddleQuestion? {
        val response = aiGateway.riddle(
            AiRiddleRequest(
                kind = when (request.category) {
                    RiddleCategory.RIDDLE -> AiRiddleKind.RIDDLE
                    RiddleCategory.TRIVIA -> AiRiddleKind.TRIVIA
                },
                language = request.language,
                stage = request.stage,
                personality = request.personality
            )
        )
        return response?.let { generated -> buildOnlineQuestion(request = request, response = generated) }
    }

    private fun buildOnlineQuestion(request: RiddleRequest, response: AiRiddleResponse): RiddleQuestion? {
        val question = response.question.trim()
        val options = response.options.map { option -> option.trim() }
        val valid = question.isNotEmpty() &&
            options.size == RiddleQuestion.OPTION_COUNT &&
            options.all { option -> option.isNotEmpty() } &&
            options.map { option -> option.lowercase() }.distinct().size == RiddleQuestion.OPTION_COUNT &&
            response.answerIndex in 0 until RiddleQuestion.OPTION_COUNT
        return if (valid) {
            RiddleQuestion(
                id = "ai_${request.category.name.lowercase()}_${question.hashCode()}",
                category = request.category,
                prompt = RiddlePhrase.single(question),
                options = options.map { option -> RiddlePhrase.single(option) },
                correctIndex = response.answerIndex,
                rewardTokens = if (request.category == RiddleCategory.RIDDLE) AI_RIDDLE_REWARD else AI_TRIVIA_REWARD,
                isAiGenerated = true
            )
        } else {
            null
        }
    }

    private fun offlineQuestion(request: RiddleRequest): RiddleQuestion =
        OfflineRiddleLibrary.select(category = request.category, excludeIds = request.excludeIds)

    private companion object {
        const val AI_RIDDLE_REWARD = 8
        const val AI_TRIVIA_REWARD = 10
    }
}
