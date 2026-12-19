package app.zaki.pet.feature.stories.domain

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage

object StoryCueRules {

    /**
     * Produces exactly one cue per generated page, padding missing cues with the stage and
     * personality pattern and always ending on [StoryCue.PROUD].
     */
    fun normalize(
        cues: List<StoryCue>,
        pageCount: Int,
        stage: GrowthStage,
        personality: PetPersonality
    ): List<StoryCue> {
        if (pageCount <= 0) return emptyList()
        val defaults = defaultCues(pageCount = pageCount, stage = stage, personality = personality)
        val resolved = List(pageCount) { index ->
            cues.getOrNull(index) ?: defaults[index]
        }.toMutableList()
        resolved[pageCount - 1] = StoryCue.PROUD
        return resolved
    }

    private fun defaultCues(pageCount: Int, stage: GrowthStage, personality: PetPersonality): List<StoryCue> {
        val opening = if (personality == PetPersonality.FUNNY) StoryCue.EXCITED else StoryCue.CALM
        val middle = if (stage == GrowthStage.BABY || stage == GrowthStage.KID) {
            StoryCue.GIGGLY
        } else {
            StoryCue.CURIOUS
        }
        return List(pageCount) { index ->
            when {
                index == pageCount - 1 -> StoryCue.PROUD
                index == 0 -> opening
                else -> middle
            }
        }
    }
}
