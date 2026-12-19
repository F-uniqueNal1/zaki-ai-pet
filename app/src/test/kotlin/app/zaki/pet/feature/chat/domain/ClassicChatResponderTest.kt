package app.zaki.pet.feature.chat.domain

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.ai.AiLanguage
import app.zaki.pet.feature.game.domain.GrowthStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassicChatResponderTest {

    private val responder = ClassicChatResponder()

    @Test
    fun greetingUsesRequestedLanguageAndStage() {
        val english = responder.reply(
            text = "hello",
            language = AiLanguage.EN,
            stage = GrowthStage.KID,
            personality = PetPersonality.FUNNY,
            turnIndex = 0
        )
        val arabic = responder.reply(
            text = "مرحبا",
            language = AiLanguage.AR,
            stage = GrowthStage.KID,
            personality = PetPersonality.FUNNY,
            turnIndex = 0
        )

        assertTrue(english.contains("Zaki"))
        assertTrue(arabic.contains("زكي"))
    }

    @Test
    fun jokeStoryNameAndSnackKeywordsSelectDedicatedReplies() {
        val joke = responder.reply("tell me a joke", AiLanguage.EN, GrowthStage.KID, PetPersonality.FUNNY, 0)
        val arabicJoke = responder.reply("نكتة", AiLanguage.AR, GrowthStage.KID, PetPersonality.FUNNY, 0)
        val story = responder.reply("tell me a story", AiLanguage.EN, GrowthStage.TEEN, PetPersonality.FUNNY, 0)
        val arabicStory = responder.reply("حكاية", AiLanguage.AR, GrowthStage.TEEN, PetPersonality.FUNNY, 0)
        val name = responder.reply("who are you", AiLanguage.EN, GrowthStage.BABY, PetPersonality.FUNNY, 0)
        val arabicName = responder.reply("من انت", AiLanguage.AR, GrowthStage.BABY, PetPersonality.FUNNY, 0)
        val snack = responder.reply(
            "what is your favorite snack?",
            AiLanguage.EN,
            GrowthStage.KID,
            PetPersonality.FUNNY,
            0
        )
        val arabicSnack = responder.reply("طعام", AiLanguage.AR, GrowthStage.KID, PetPersonality.FUNNY, 0)

        assertTrue(joke.contains("cactus"))
        assertTrue(arabicJoke.contains("الصبار"))
        assertTrue(story.contains("lantern"))
        assertTrue(arabicStory.contains("فانوس"))
        assertTrue(name.contains("little fennec"))
        assertTrue(arabicName.contains("صغير"))
        assertTrue(snack.contains("crickets"))
        assertTrue(arabicSnack.contains("الصراصير"))
    }

    @Test
    fun generalMessagesUseChatPoolByStage() {
        val kid = responder.reply("just chatting", AiLanguage.EN, GrowthStage.KID, PetPersonality.FUNNY, 0)
        val adult = responder.reply("just chatting", AiLanguage.EN, GrowthStage.ADULT, PetPersonality.FUNNY, 0)
        val arabic = responder.reply("شيء عشوائي", AiLanguage.AR, GrowthStage.TEEN, PetPersonality.FUNNY, 0)

        assertTrue(kid.contains("fennec foxes"))
        assertTrue(adult.contains("dune"))
        assertTrue(arabic.contains("لغز صحراوي"))
        assertNotEquals(kid, adult)
    }

    @Test
    fun personalityAndTurnIndexShiftReplyChoice() {
        val funny = responder.reply("just chatting", AiLanguage.EN, GrowthStage.KID, PetPersonality.FUNNY, 0)
        val serious = responder.reply("just chatting", AiLanguage.EN, GrowthStage.KID, PetPersonality.SERIOUS, 0)
        val nextTurn = responder.reply("just chatting", AiLanguage.EN, GrowthStage.KID, PetPersonality.FUNNY, 1)
        val wrappedTurn = responder.reply("just chatting", AiLanguage.EN, GrowthStage.KID, PetPersonality.FUNNY, 2)

        assertNotEquals(funny, serious)
        assertNotEquals(funny, nextTurn)
        assertEquals(funny, wrappedTurn)
    }

    @Test
    fun everyLanguageStageAndPersonalityReturnsNonBlankReplies() {
        val inputs = listOf("hello", "joke", "story", "who are you", "snack", "random")
        val languages = AiLanguage.entries
        val stages = GrowthStage.entries
        val personalities = PetPersonality.entries
        val combinations = languages.size * stages.size * personalities.size * inputs.size
        val replies = (0 until combinations).map { index ->
            val input = inputs[index % inputs.size]
            val rest = index / inputs.size
            val personality = personalities[rest % personalities.size]
            val restAfterPersonality = rest / personalities.size
            val stage = stages[restAfterPersonality % stages.size]
            val language = languages[restAfterPersonality / stages.size]
            responder.reply(input, language, stage, personality, 0)
        }

        replies.forEach { reply -> assertTrue(reply.isNotBlank()) }
    }
}
