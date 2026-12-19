package app.zaki.pet.feature.chat.voice

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceEffectPlannerTest {

    @Test
    fun disabledFunEffectsReturnPlainProfileForEveryStageAndMood() {
        GrowthStage.entries.forEach { stage ->
            ZakiVoiceMood.entries.forEach { mood ->
                assertEquals(
                    VoiceEffectProfile.PLAIN,
                    VoiceEffectPlanner.profileFor(stage, mood, funEffectsEnabled = false)
                )
            }
        }
    }

    @Test
    fun enabledFunEffectsStayWithinDocumentedRanges() {
        GrowthStage.entries.forEach { stage ->
            ZakiVoiceMood.entries.forEach { mood ->
                val profile = VoiceEffectPlanner.profileFor(stage, mood, funEffectsEnabled = true)
                assertTrue(
                    profile.pitchFactor in VoiceEffectPlanner.MIN_PITCH_FACTOR..VoiceEffectPlanner.MAX_PITCH_FACTOR
                )
                assertTrue(
                    profile.formantFactor in
                        VoiceEffectPlanner.MIN_FORMANT_FACTOR..VoiceEffectPlanner.MAX_FORMANT_FACTOR
                )
                assertTrue(profile.rateFactor in VoiceEffectPlanner.MIN_RATE_FACTOR..VoiceEffectPlanner.MAX_RATE_FACTOR)
            }
        }
    }

    @Test
    fun youngerStagesHaveHigherPitchAndFormantThanOlderStages() {
        val baby = VoiceEffectPlanner.profileFor(GrowthStage.BABY, ZakiVoiceMood.PLAYFUL, true)
        val kid = VoiceEffectPlanner.profileFor(GrowthStage.KID, ZakiVoiceMood.PLAYFUL, true)
        val teen = VoiceEffectPlanner.profileFor(GrowthStage.TEEN, ZakiVoiceMood.PLAYFUL, true)
        val adult = VoiceEffectPlanner.profileFor(GrowthStage.ADULT, ZakiVoiceMood.PLAYFUL, true)

        assertTrue(baby.pitchFactor > kid.pitchFactor)
        assertTrue(kid.pitchFactor > teen.pitchFactor)
        assertTrue(teen.pitchFactor > adult.pitchFactor)
        assertTrue(baby.formantFactor > kid.formantFactor)
        assertTrue(kid.formantFactor > teen.formantFactor)
        assertTrue(teen.formantFactor > adult.formantFactor)
    }

    @Test
    fun profileCombinesStageBaseAndMoodOffsets() {
        val babyPlayful = VoiceEffectPlanner.profileFor(GrowthStage.BABY, ZakiVoiceMood.PLAYFUL, true)
        val adultCalm = VoiceEffectPlanner.profileFor(GrowthStage.ADULT, ZakiVoiceMood.CALM, true)
        val teenCurious = VoiceEffectPlanner.profileFor(GrowthStage.TEEN, ZakiVoiceMood.CURIOUS, true)
        val kidExcited = VoiceEffectPlanner.profileFor(GrowthStage.KID, ZakiVoiceMood.EXCITED, true)

        assertTrue(babyPlayful.pitchFactor > 1.3f)
        assertTrue(babyPlayful.formantFactor > 1.2f)
        assertTrue(babyPlayful.rateFactor > 1f)
        assertTrue(adultCalm.pitchFactor < 1f)
        assertTrue(adultCalm.formantFactor < 1f)
        assertTrue(adultCalm.rateFactor < 1f)
        assertTrue(teenCurious.rateFactor == 1f)
        assertTrue(kidExcited.rateFactor > 1f)
        assertTrue(kidExcited.pitchFactor > teenCurious.pitchFactor)
    }

    @Test
    fun classicModeUsesMoodFromPersonalityOnly() {
        assertEquals(
            ZakiVoiceMood.CALM,
            ZakiVoiceMood.forReply(GrowthStage.BABY, PetPersonality.SERIOUS, isClassicMode = true)
        )
        assertEquals(
            ZakiVoiceMood.PLAYFUL,
            ZakiVoiceMood.forReply(GrowthStage.ADULT, PetPersonality.FUNNY, isClassicMode = true)
        )
    }

    @Test
    fun smartModeMoodFollowsStageAndPersonality() {
        assertEquals(
            ZakiVoiceMood.PLAYFUL,
            ZakiVoiceMood.forReply(GrowthStage.BABY, PetPersonality.FUNNY, isClassicMode = false)
        )
        assertEquals(
            ZakiVoiceMood.CALM,
            ZakiVoiceMood.forReply(GrowthStage.KID, PetPersonality.SERIOUS, isClassicMode = false)
        )
        assertEquals(
            ZakiVoiceMood.EXCITED,
            ZakiVoiceMood.forReply(GrowthStage.TEEN, PetPersonality.FUNNY, isClassicMode = false)
        )
        assertEquals(
            ZakiVoiceMood.EXCITED,
            ZakiVoiceMood.forReply(GrowthStage.ADULT, PetPersonality.FUNNY, isClassicMode = false)
        )
        assertEquals(
            ZakiVoiceMood.CURIOUS,
            ZakiVoiceMood.forReply(GrowthStage.TEEN, PetPersonality.SERIOUS, isClassicMode = false)
        )
        assertEquals(
            ZakiVoiceMood.CURIOUS,
            ZakiVoiceMood.forReply(GrowthStage.ADULT, PetPersonality.SERIOUS, isClassicMode = false)
        )
    }
}
