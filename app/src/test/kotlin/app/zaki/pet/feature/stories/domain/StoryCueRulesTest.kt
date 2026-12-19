package app.zaki.pet.feature.stories.domain

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoryCueRulesTest {

    @Test
    fun normalizePadsCuesToPageCountAndEndsProud() {
        val cues = StoryCueRules.normalize(
            cues = listOf(StoryCue.EXCITED),
            pageCount = 4,
            stage = GrowthStage.KID,
            personality = PetPersonality.FUNNY
        )

        assertEquals(
            listOf(StoryCue.EXCITED, StoryCue.GIGGLY, StoryCue.GIGGLY, StoryCue.PROUD),
            cues
        )
    }

    @Test
    fun normalizeDefaultsVaryByStageAndPersonality() {
        assertEquals(
            listOf(StoryCue.CALM, StoryCue.CURIOUS, StoryCue.PROUD),
            StoryCueRules.normalize(emptyList(), 3, GrowthStage.TEEN, PetPersonality.SERIOUS)
        )
        assertEquals(
            listOf(StoryCue.EXCITED, StoryCue.CURIOUS, StoryCue.PROUD),
            StoryCueRules.normalize(emptyList(), 3, GrowthStage.TEEN, PetPersonality.FUNNY)
        )
        assertEquals(
            listOf(StoryCue.EXCITED, StoryCue.GIGGLY, StoryCue.PROUD),
            StoryCueRules.normalize(emptyList(), 3, GrowthStage.BABY, PetPersonality.FUNNY)
        )
        assertEquals(
            listOf(StoryCue.CALM, StoryCue.GIGGLY, StoryCue.PROUD),
            StoryCueRules.normalize(emptyList(), 3, GrowthStage.BABY, PetPersonality.SERIOUS)
        )
        assertEquals(
            listOf(StoryCue.EXCITED, StoryCue.CURIOUS, StoryCue.PROUD),
            StoryCueRules.normalize(emptyList(), 3, GrowthStage.ADULT, PetPersonality.FUNNY)
        )
    }

    @Test
    fun normalizeHandlesZeroPagesAndTruncatesExcessCues() {
        assertTrue(StoryCueRules.normalize(listOf(StoryCue.CALM), 0, GrowthStage.KID, PetPersonality.FUNNY).isEmpty())
        assertEquals(
            listOf(StoryCue.CALM, StoryCue.PROUD),
            StoryCueRules.normalize(
                cues = listOf(StoryCue.CALM, StoryCue.GIGGLY, StoryCue.EXCITED),
                pageCount = 2,
                stage = GrowthStage.KID,
                personality = PetPersonality.FUNNY
            )
        )
    }
}
