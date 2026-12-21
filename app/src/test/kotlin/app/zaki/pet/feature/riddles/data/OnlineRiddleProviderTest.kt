package app.zaki.pet.feature.riddles.data

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.ai.AiChatRequest
import app.zaki.pet.feature.ai.AiChatResponse
import app.zaki.pet.feature.ai.AiGateway
import app.zaki.pet.feature.ai.AiLanguage
import app.zaki.pet.feature.ai.AiPolicy
import app.zaki.pet.feature.ai.AiRiddleKind
import app.zaki.pet.feature.ai.AiRiddleRequest
import app.zaki.pet.feature.ai.AiRiddleResponse
import app.zaki.pet.feature.ai.AiStoryRequest
import app.zaki.pet.feature.ai.AiStoryResponse
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.riddles.domain.OfflineRiddleLibrary
import app.zaki.pet.feature.riddles.domain.RiddleCategory
import app.zaki.pet.feature.riddles.domain.RiddleRequest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnlineRiddleProviderTest {

    private val policy = FakeAiPolicy()
    private val gateway = FakeAiGateway()
    private val provider = OnlineRiddleProvider(aiGateway = gateway, aiPolicy = policy)

    @Test
    fun smartAiOffFallsBackToOfflineWithoutCallingGateway() = runTest {
        policy.active = false
        val request = RiddleRequest(category = RiddleCategory.RIDDLE, language = AiLanguage.EN)

        val question = provider.nextQuestion(request)

        assertEquals(
            OfflineRiddleLibrary.select(category = RiddleCategory.RIDDLE, excludeIds = emptySet()),
            question
        )
        assertTrue(gateway.riddleRequests.isEmpty())
    }

    @Test
    fun onlineRiddleMapsGeneratedContentAndRequestContext() = runTest {
        policy.active = true
        gateway.response = AiRiddleResponse(
            question = "  I am round and float. What am I?  ",
            options = listOf(" Bubble ", "Rock", "Shoe", "Cup"),
            answerIndex = 0,
            provider = "gemini",
            model = "flash"
        )

        val question = provider.nextQuestion(
            RiddleRequest(
                category = RiddleCategory.RIDDLE,
                language = AiLanguage.AR,
                stage = GrowthStage.TEEN,
                personality = PetPersonality.SERIOUS
            )
        )

        assertTrue(question.isAiGenerated)
        assertTrue(question.id.startsWith("ai_riddle_"))
        assertEquals(RiddleCategory.RIDDLE, question.category)
        assertEquals("I am round and float. What am I?", question.prompt.en)
        assertEquals(listOf("Bubble", "Rock", "Shoe", "Cup"), question.options.map { option -> option.en })
        assertEquals(0, question.correctIndex)
        assertEquals(8, question.rewardTokens)

        val sent = gateway.riddleRequests.single()
        assertEquals(AiRiddleKind.RIDDLE, sent.kind)
        assertEquals(AiLanguage.AR, sent.language)
        assertEquals(GrowthStage.TEEN, sent.stage)
        assertEquals(PetPersonality.SERIOUS, sent.personality)
    }

    @Test
    fun onlineTriviaUsesTriviaRewardAndKind() = runTest {
        policy.active = true
        gateway.response = AiRiddleResponse(
            question = "What do bees make?",
            options = listOf("Honey", "Bread", "Cheese", "Rice"),
            answerIndex = 0,
            provider = "groq",
            model = "llama"
        )

        val question = provider.nextQuestion(
            RiddleRequest(category = RiddleCategory.TRIVIA, language = AiLanguage.EN)
        )

        assertTrue(question.id.startsWith("ai_trivia_"))
        assertEquals(10, question.rewardTokens)
        assertEquals(AiRiddleKind.TRIVIA, gateway.riddleRequests.single().kind)
    }

    @Test
    fun invalidOnlineResponsesSilentlyFallBackToOffline() = runTest {
        policy.active = true
        val request = RiddleRequest(
            category = RiddleCategory.RIDDLE,
            language = AiLanguage.EN,
            excludeIds = setOf(OfflineRiddleLibrary.questionsIn(RiddleCategory.RIDDLE).first().id)
        )
        val expected = OfflineRiddleLibrary.select(RiddleCategory.RIDDLE, request.excludeIds)

        gateway.response = null
        assertEquals(expected, provider.nextQuestion(request))

        val invalidResponses = listOf(
            AiRiddleResponse("   ", listOf("A", "B", "C", "D"), 0, "p", "m"),
            AiRiddleResponse("Question?", listOf("A", "B", "C"), 0, "p", "m"),
            AiRiddleResponse("Question?", listOf("A", "B", "C", "D", "E"), 0, "p", "m"),
            AiRiddleResponse("Question?", listOf("A", "", "C", "D"), 0, "p", "m"),
            AiRiddleResponse("Question?", listOf("A", "a", "C", "D"), 0, "p", "m"),
            AiRiddleResponse("Question?", listOf("A", "B", "C", "D"), 4, "p", "m"),
            AiRiddleResponse("Question?", listOf("A", "B", "C", "D"), -1, "p", "m")
        )
        invalidResponses.forEach { response ->
            gateway.response = response
            val question = provider.nextQuestion(request)
            assertNotNull(question)
            assertFalse(question.isAiGenerated)
            assertEquals(expected, question)
        }
    }

    private class FakeAiPolicy(var active: Boolean = true) : AiPolicy {
        override suspend fun smartAiActive(): Boolean = active

        override suspend fun language(): AiLanguage = AiLanguage.EN
    }

    private class FakeAiGateway : AiGateway {
        var response: AiRiddleResponse? = null
        val riddleRequests = mutableListOf<AiRiddleRequest>()

        override suspend fun chat(request: AiChatRequest): AiChatResponse? = null

        override suspend fun story(request: AiStoryRequest): AiStoryResponse? = null

        override suspend fun riddle(request: AiRiddleRequest): AiRiddleResponse? {
            riddleRequests += request
            return response
        }
    }
}
