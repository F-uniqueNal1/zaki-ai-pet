package app.zaki.pet.feature.riddles.domain

import app.zaki.pet.feature.ai.AiLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineRiddleLibraryTest {

    @Test
    fun libraryProvidesSixRiddlesAndSixTriviaQuestions() {
        val riddles = OfflineRiddleLibrary.questionsIn(RiddleCategory.RIDDLE)
        val trivia = OfflineRiddleLibrary.questionsIn(RiddleCategory.TRIVIA)

        assertEquals(6, riddles.size)
        assertEquals(6, trivia.size)
        assertEquals(12, OfflineRiddleLibrary.questions.size)
        assertEquals(12, OfflineRiddleLibrary.questions.map { question -> question.id }.toSet().size)
    }

    @Test
    fun everyQuestionIsBilingualWithFourDistinctOptions() {
        OfflineRiddleLibrary.questions.forEach { question ->
            assertTrue(question.id, question.prompt.en.isNotBlank())
            assertTrue(question.id, question.prompt.ar.isNotBlank())
            assertTrue(question.id, question.prompt.en.trim().endsWith("?"))
            assertTrue(question.id, question.prompt.ar.trim().endsWith("؟"))
            assertEquals(question.id, RiddleQuestion.OPTION_COUNT, question.options.size)
            assertEquals(question.id, 4, question.options.map { option -> option.en }.toSet().size)
            assertEquals(question.id, 4, question.options.map { option -> option.ar }.toSet().size)
            assertTrue(question.id, question.options.all { option -> option.en.isNotBlank() && option.ar.isNotBlank() })
            assertTrue(question.id, question.correctIndex in question.options.indices)
            assertEquals(question.id, question.correctIndex, question.options.indexOf(question.correctOption))
            assertFalse(question.id, question.isAiGenerated)
        }
    }

    @Test
    fun rewardsMatchCategory() {
        OfflineRiddleLibrary.questionsIn(RiddleCategory.RIDDLE).forEach { question ->
            assertEquals(8, question.rewardTokens)
        }
        OfflineRiddleLibrary.questionsIn(RiddleCategory.TRIVIA).forEach { question ->
            assertEquals(10, question.rewardTokens)
        }
    }

    @Test
    fun selectSkipsExcludedQuestionsAndWrapsWhenAllSeen() {
        val riddles = OfflineRiddleLibrary.questionsIn(RiddleCategory.RIDDLE)
        val first = riddles.first()
        val second = OfflineRiddleLibrary.select(
            category = RiddleCategory.RIDDLE,
            excludeIds = setOf(first.id)
        )
        assertEquals(riddles[1].id, second.id)

        val allIds = riddles.map { question -> question.id }.toSet()
        val wrapped = OfflineRiddleLibrary.select(category = RiddleCategory.RIDDLE, excludeIds = allIds)
        assertEquals(first.id, wrapped.id)

        val trivia = OfflineRiddleLibrary.select(category = RiddleCategory.TRIVIA, excludeIds = emptySet())
        assertEquals(RiddleCategory.TRIVIA, trivia.category)
    }

    @Test
    fun resolvesPhrasesByLanguageAndReadsOptionText() {
        val question = OfflineRiddleLibrary.questions.first()
        assertEquals(question.prompt.en, question.prompt.resolve(AiLanguage.EN))
        assertEquals(question.prompt.ar, question.prompt.resolve(AiLanguage.AR))
        assertEquals(question.options[1].en, OfflineRiddleLibrary.optionText(question, 1, AiLanguage.EN))
        assertEquals(question.options[1].ar, OfflineRiddleLibrary.optionText(question, 1, AiLanguage.AR))
        assertEquals("", OfflineRiddleLibrary.optionText(question, 9, AiLanguage.EN))

        val single = RiddlePhrase.single("Same text")
        assertEquals("Same text", single.resolve(AiLanguage.EN))
        assertEquals("Same text", single.resolve(AiLanguage.AR))
    }

    @Test
    fun sessionRulesEvaluateAnswersAndAdvanceNumbers() {
        val question = OfflineRiddleLibrary.questions.first()
        assertEquals(
            RiddleAnswerEvaluation.Correct(rewardTokens = question.rewardTokens),
            RiddleSessionRules.evaluate(question, question.correctIndex)
        )
        val wrongIndex = (question.correctIndex + 1) % RiddleQuestion.OPTION_COUNT
        assertEquals(
            RiddleAnswerEvaluation.Wrong(correctIndex = question.correctIndex),
            RiddleSessionRules.evaluate(question, wrongIndex)
        )
        assertEquals(2, RiddleSessionRules.nextQuestionNumber(current = 1, totalAnswered = 0))
        assertEquals(4, RiddleSessionRules.nextQuestionNumber(current = 1, totalAnswered = 3))
    }
}
