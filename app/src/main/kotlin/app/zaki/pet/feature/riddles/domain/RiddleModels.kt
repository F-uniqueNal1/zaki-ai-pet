package app.zaki.pet.feature.riddles.domain

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.ai.AiLanguage
import app.zaki.pet.feature.game.domain.GrowthStage

enum class RiddleCategory {
    RIDDLE,
    TRIVIA
}

data class RiddlePhrase(val en: String, val ar: String) {
    fun resolve(language: AiLanguage): String = if (language == AiLanguage.AR) ar else en

    companion object {
        fun single(text: String): RiddlePhrase = RiddlePhrase(en = text, ar = text)
    }
}

data class RiddleQuestion(
    val id: String,
    val category: RiddleCategory,
    val prompt: RiddlePhrase,
    val options: List<RiddlePhrase>,
    val correctIndex: Int,
    val rewardTokens: Int,
    val isAiGenerated: Boolean = false
) {
    init {
        require(options.size == OPTION_COUNT) { "A riddle needs exactly $OPTION_COUNT options" }
        require(correctIndex in 0 until OPTION_COUNT) { "Correct option index is out of range" }
    }

    val correctOption: RiddlePhrase
        get() = options[correctIndex]

    companion object {
        const val OPTION_COUNT = 4
    }
}

data class RiddleRequest(
    val category: RiddleCategory,
    val language: AiLanguage,
    val stage: GrowthStage = GrowthStage.KID,
    val personality: PetPersonality = PetPersonality.FUNNY,
    val excludeIds: Set<String> = emptySet()
)

interface RiddleProvider {
    suspend fun nextQuestion(request: RiddleRequest): RiddleQuestion
}

sealed interface RiddleAnswerEvaluation {
    data class Correct(val rewardTokens: Int) : RiddleAnswerEvaluation

    data class Wrong(val correctIndex: Int) : RiddleAnswerEvaluation
}

object RiddleSessionRules {
    fun evaluate(question: RiddleQuestion, selectedIndex: Int): RiddleAnswerEvaluation =
        if (selectedIndex == question.correctIndex) {
            RiddleAnswerEvaluation.Correct(rewardTokens = question.rewardTokens)
        } else {
            RiddleAnswerEvaluation.Wrong(correctIndex = question.correctIndex)
        }

    fun nextQuestionNumber(current: Int, totalAnswered: Int): Int = (current + 1).coerceAtLeast(totalAnswered + 1)
}
