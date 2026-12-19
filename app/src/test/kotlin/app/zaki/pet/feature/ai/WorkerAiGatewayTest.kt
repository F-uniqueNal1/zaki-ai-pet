package app.zaki.pet.feature.ai

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkerAiGatewayTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun chatSuccessPostsPayloadAndParsesResponse() = runTest {
        val transport = FakeTransport(
            response = AiHttpResponse(
                statusCode = 200,
                body = """{"reply":"  Hello!  ","provider":" groq ","model":"llama","extra":true}"""
            )
        )
        val gateway = WorkerAiGateway(transport, "https://zaki.example.workers.dev/")

        val response = gateway.chat(
            AiChatRequest(
                message = "  hi  ",
                language = AiLanguage.EN,
                stage = GrowthStage.KID,
                personality = PetPersonality.FUNNY
            )
        )

        assertEquals(AiChatResponse(reply = "Hello!", provider = "groq", model = "llama"), response)
        assertEquals("https://zaki.example.workers.dev/v1/chat", transport.lastUrl)
        val body = json.parseToJsonElement(requireNotNull(transport.lastBody)).jsonObject
        assertEquals("hi", body.getValue("message").jsonPrimitive.content)
        assertEquals("en", body.getValue("language").jsonPrimitive.content)
        assertEquals("KID", body.getValue("stage").jsonPrimitive.content)
        assertEquals("FUNNY", body.getValue("personality").jsonPrimitive.content)
    }

    @Test
    fun chatErrorsMalformedBodiesAndBlankRepliesBecomeNull() = runTest {
        val request = AiChatRequest("hi", AiLanguage.EN, GrowthStage.BABY, PetPersonality.SERIOUS)

        assertNull(
            WorkerAiGateway(FakeTransport(AiHttpResponse(503, "{}")), "https://worker.test").chat(request)
        )
        assertNull(
            WorkerAiGateway(FakeTransport(AiHttpResponse(200, "not-json")), "https://worker.test").chat(request)
        )
        assertNull(
            WorkerAiGateway(FakeTransport(AiHttpResponse(200, """{"reply":"   "}""")), "https://worker.test")
                .chat(request)
        )
        assertNull(WorkerAiGateway(FakeTransport(null), "https://worker.test").chat(request))
    }

    @Test
    fun storySuccessMapsGeneratedStoryAndSendsRecentExclusions() = runTest {
        val transport = FakeTransport(
            response = AiHttpResponse(
                statusCode = 200,
                body = """{
                    "kind":"STORY",
                    "title":" The Lantern ",
                    "pages":[" Page one ","","Page two","Page three"],
                    "cues":["CALM","GIGGLY","UNKNOWN","PROUD"],
                    "provider":" gemini ",
                    "model":"flash"
                }"""
            )
        )
        val gateway = WorkerAiGateway(transport, "https://zaki.example.workers.dev")

        val response = gateway.story(
            AiStoryRequest(
                kind = AiStoryKind.STORY,
                language = AiLanguage.AR,
                stage = GrowthStage.TEEN,
                personality = PetPersonality.SERIOUS,
                excludeTitles = listOf(" A ", "", "B", "C", "D", "E", "F")
            )
        )

        val story = response as AiStoryResponse.Story
        assertEquals("The Lantern", story.title)
        assertEquals(listOf("Page one", "Page two", "Page three"), story.pages)
        assertEquals(listOf(AiStoryCue.CALM, AiStoryCue.GIGGLY, AiStoryCue.PROUD), story.cues)
        assertEquals("gemini", story.provider)
        assertEquals("flash", story.model)
        assertEquals("https://zaki.example.workers.dev/v1/story", transport.lastUrl)
        val body = json.parseToJsonElement(requireNotNull(transport.lastBody)).jsonObject
        assertEquals("STORY", body.getValue("kind").jsonPrimitive.content)
        assertEquals("ar", body.getValue("language").jsonPrimitive.content)
        assertEquals("TEEN", body.getValue("stage").jsonPrimitive.content)
        assertEquals("SERIOUS", body.getValue("personality").jsonPrimitive.content)
        val exclusions = body.getValue("excludeTitles").jsonArray.map { item -> item.jsonPrimitive.content }
        assertEquals(listOf("A", "B", "C", "D", "E"), exclusions)
    }

    @Test
    fun jokeSuccessMapsJokeAndOmitsStoryExclusions() = runTest {
        val transport = FakeTransport(
            response = AiHttpResponse(
                statusCode = 200,
                body = """{"kind":"JOKE","text":" Knock knock ","cue":"GIGGLY","provider":"groq","model":"m"}"""
            )
        )
        val gateway = WorkerAiGateway(transport, "https://zaki.example.workers.dev")

        val response = gateway.story(
            AiStoryRequest(
                kind = AiStoryKind.JOKE,
                language = AiLanguage.EN,
                stage = GrowthStage.KID,
                personality = PetPersonality.FUNNY,
                excludeTitles = listOf("ignored")
            )
        )

        val joke = response as AiStoryResponse.Joke
        assertEquals("Knock knock", joke.text)
        assertEquals(AiStoryCue.GIGGLY, joke.cue)
        assertEquals("groq", joke.provider)
        val body = json.parseToJsonElement(requireNotNull(transport.lastBody)).jsonObject
        assertEquals("JOKE", body.getValue("kind").jsonPrimitive.content)
        assertFalse(body.containsKey("excludeTitles"))
    }

    @Test
    fun jokeWithoutCueDefaultsToCurious() = runTest {
        val transport = FakeTransport(
            response = AiHttpResponse(200, """{"kind":"JOKE","text":"Why?","cue":"MYSTERY"}""")
        )
        val gateway = WorkerAiGateway(transport, "https://zaki.example.workers.dev")

        val joke = gateway.story(
            AiStoryRequest(
                kind = AiStoryKind.JOKE,
                language = AiLanguage.EN,
                stage = GrowthStage.ADULT,
                personality = PetPersonality.SERIOUS
            )
        ) as AiStoryResponse.Joke

        assertEquals(AiStoryCue.CURIOUS, joke.cue)
    }

    @Test
    fun invalidStoryPayloadsAndHttpErrorsBecomeNull() = runTest {
        val request = AiStoryRequest(
            kind = AiStoryKind.STORY,
            language = AiLanguage.EN,
            stage = GrowthStage.BABY,
            personality = PetPersonality.FUNNY
        )
        val invalidBodies = listOf(
            """{"kind":"OTHER","title":"x","pages":["p"]}""",
            """{"kind":"STORY","title":"   ","pages":["p"]}""",
            """{"kind":"STORY","title":"x","pages":[]}""",
            """{"kind":"JOKE","text":"   "}""",
            """not-json"""
        )
        invalidBodies.forEach { body ->
            val gateway = WorkerAiGateway(FakeTransport(AiHttpResponse(200, body)), "https://worker.test")
            assertNull(gateway.story(request))
        }
        val errorGateway = WorkerAiGateway(FakeTransport(AiHttpResponse(429, "{}")), "https://worker.test")
        assertNull(errorGateway.story(request))
        val noResponseGateway = WorkerAiGateway(FakeTransport(null), "https://worker.test")
        assertNull(noResponseGateway.story(request))
    }

    @Test
    fun unconfiguredGatewayNeverCallsTransport() = runTest {
        val chatRequest = AiChatRequest("hi", AiLanguage.EN, GrowthStage.KID, PetPersonality.FUNNY)
        val storyRequest = AiStoryRequest(
            kind = AiStoryKind.STORY,
            language = AiLanguage.EN,
            stage = GrowthStage.KID,
            personality = PetPersonality.FUNNY
        )

        val blankUrlTransport = FakeTransport(AiHttpResponse(200, """{"reply":"x","kind":"STORY"}"""))
        val blankUrlGateway = WorkerAiGateway(blankUrlTransport, "   ")
        assertNull(blankUrlGateway.chat(chatRequest))
        assertNull(blankUrlGateway.story(storyRequest))
        assertEquals(0, blankUrlTransport.calls)

        val plainHttpTransport = FakeTransport(AiHttpResponse(200, """{"reply":"x","kind":"STORY"}"""))
        val plainHttpGateway = WorkerAiGateway(plainHttpTransport, "http://worker.test")
        assertNull(plainHttpGateway.chat(chatRequest))
        assertNull(plainHttpGateway.story(storyRequest))
        assertEquals(0, plainHttpTransport.calls)

        val httpsTransport = FakeTransport(AiHttpResponse(200, """{"reply":"x"}"""))
        val httpsGateway = WorkerAiGateway(httpsTransport, "https://worker.test")
        assertNull(httpsGateway.chat(AiChatRequest("   ", AiLanguage.EN, GrowthStage.KID, PetPersonality.FUNNY)))
        assertEquals(0, httpsTransport.calls)
        assertTrue(httpsGateway.chat(chatRequest) != null)
        assertEquals(1, httpsTransport.calls)
    }

    @Test
    fun dynamicBaseUrlProviderIsResolvedForEveryRequest() = runTest {
        val transport = FakeTransport(AiHttpResponse(200, """{"reply":"hi"}"""))
        var baseUrl = "https://one.example.workers.dev/"
        val gateway = WorkerAiGateway(transport, baseUrlProvider = { baseUrl })
        val request = AiChatRequest("hello", AiLanguage.EN, GrowthStage.BABY, PetPersonality.FUNNY)

        assertEquals("hi", gateway.chat(request)?.reply)
        assertEquals("https://one.example.workers.dev/v1/chat", transport.lastUrl)

        baseUrl = "https://two.example.workers.dev:8443"
        assertEquals("hi", gateway.chat(request)?.reply)
        assertEquals("https://two.example.workers.dev:8443/v1/chat", transport.lastUrl)
        assertEquals(2, transport.calls)

        baseUrl = "http://insecure.example.workers.dev"
        assertNull(gateway.chat(request))
        assertEquals(2, transport.calls)
        assertNull(
            gateway.story(
                AiStoryRequest(AiStoryKind.STORY, AiLanguage.EN, GrowthStage.BABY, PetPersonality.FUNNY)
            )
        )
        assertEquals(2, transport.calls)
    }

    private class FakeTransport(var response: AiHttpResponse?) : AiHttpTransport {
        var calls = 0
        var lastUrl: String? = null
        var lastBody: String? = null

        override suspend fun postJson(url: String, body: String): AiHttpResponse? {
            calls += 1
            lastUrl = url
            lastBody = body
            return response
        }
    }
}
