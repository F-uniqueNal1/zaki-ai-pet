package app.zaki.pet.feature.chat.voice

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.game.domain.GrowthStage

private const val BABY_PITCH = 1.30f
private const val KID_PITCH = 1.18f
private const val TEEN_PITCH = 1.08f
private const val ADULT_PITCH = 0.96f
private const val BABY_FORMANT = 1.22f
private const val KID_FORMANT = 1.12f
private const val TEEN_FORMANT = 1.05f
private const val ADULT_FORMANT = 0.98f
private const val PLAYFUL_PITCH_OFFSET = 0.03f
private const val CALM_PITCH_OFFSET = -0.02f
private const val EXCITED_PITCH_OFFSET = 0.05f
private const val CURIOUS_PITCH_OFFSET = 0.02f
private const val PROUD_PITCH_OFFSET = 0.01f
private const val PLAYFUL_FORMANT_OFFSET = 0.02f
private const val CALM_FORMANT_OFFSET = -0.02f
private const val EXCITED_FORMANT_OFFSET = 0.04f
private const val CURIOUS_FORMANT_OFFSET = 0.01f
private const val PROUD_FORMANT_OFFSET = 0.03f
private const val PLAYFUL_RATE = 1.03f
private const val CALM_RATE = 0.95f
private const val EXCITED_RATE = 1.06f
private const val NEUTRAL_RATE = 1.0f

private data class StageTune(val pitch: Float, val formant: Float)

private data class MoodTune(val pitch: Float, val formant: Float, val rate: Float)

private val STAGE_TUNES: Map<GrowthStage, StageTune> = mapOf(
    GrowthStage.BABY to StageTune(pitch = BABY_PITCH, formant = BABY_FORMANT),
    GrowthStage.KID to StageTune(pitch = KID_PITCH, formant = KID_FORMANT),
    GrowthStage.TEEN to StageTune(pitch = TEEN_PITCH, formant = TEEN_FORMANT),
    GrowthStage.ADULT to StageTune(pitch = ADULT_PITCH, formant = ADULT_FORMANT)
)

private val MOOD_TUNES: Map<ZakiVoiceMood, MoodTune> = mapOf(
    ZakiVoiceMood.PLAYFUL to MoodTune(
        pitch = PLAYFUL_PITCH_OFFSET,
        formant = PLAYFUL_FORMANT_OFFSET,
        rate = PLAYFUL_RATE
    ),
    ZakiVoiceMood.CALM to MoodTune(
        pitch = CALM_PITCH_OFFSET,
        formant = CALM_FORMANT_OFFSET,
        rate = CALM_RATE
    ),
    ZakiVoiceMood.EXCITED to MoodTune(
        pitch = EXCITED_PITCH_OFFSET,
        formant = EXCITED_FORMANT_OFFSET,
        rate = EXCITED_RATE
    ),
    ZakiVoiceMood.CURIOUS to MoodTune(
        pitch = CURIOUS_PITCH_OFFSET,
        formant = CURIOUS_FORMANT_OFFSET,
        rate = NEUTRAL_RATE
    ),
    ZakiVoiceMood.PROUD to MoodTune(
        pitch = PROUD_PITCH_OFFSET,
        formant = PROUD_FORMANT_OFFSET,
        rate = NEUTRAL_RATE
    )
)

enum class ZakiVoiceMood {
    PLAYFUL,
    CALM,
    EXCITED,
    CURIOUS,
    PROUD
    ;

    companion object {
        fun forReply(stage: GrowthStage, personality: PetPersonality, isClassicMode: Boolean): ZakiVoiceMood = when {
            isClassicMode && personality == PetPersonality.SERIOUS -> CALM
            isClassicMode -> PLAYFUL
            stage == GrowthStage.BABY || stage == GrowthStage.KID ->
                if (personality == PetPersonality.FUNNY) PLAYFUL else CALM
            personality == PetPersonality.FUNNY -> EXCITED
            else -> CURIOUS
        }
    }
}

data class VoiceEffectProfile(val pitchFactor: Float, val formantFactor: Float, val rateFactor: Float) {
    companion object {
        val PLAIN = VoiceEffectProfile(
            pitchFactor = 1f,
            formantFactor = 1f,
            rateFactor = 1f
        )
    }
}

/**
 * Maps Zaki's growth stage and reply mood to a small, kid-friendly pitch/formant/rate
 * profile. The plain profile bypasses DSP completely.
 */
object VoiceEffectPlanner {
    const val MIN_PITCH_FACTOR = 0.78f
    const val MAX_PITCH_FACTOR = 1.42f
    const val MIN_FORMANT_FACTOR = 0.85f
    const val MAX_FORMANT_FACTOR = 1.35f
    const val MIN_RATE_FACTOR = 0.85f
    const val MAX_RATE_FACTOR = 1.15f

    fun profileFor(stage: GrowthStage, mood: ZakiVoiceMood, funEffectsEnabled: Boolean): VoiceEffectProfile {
        val stageTune = STAGE_TUNES.getValue(stage)
        val moodTune = MOOD_TUNES.getValue(mood)
        return if (!funEffectsEnabled) {
            VoiceEffectProfile.PLAIN
        } else {
            VoiceEffectProfile(
                pitchFactor = (stageTune.pitch + moodTune.pitch).coerceIn(
                    MIN_PITCH_FACTOR,
                    MAX_PITCH_FACTOR
                ),
                formantFactor = (stageTune.formant + moodTune.formant).coerceIn(
                    MIN_FORMANT_FACTOR,
                    MAX_FORMANT_FACTOR
                ),
                rateFactor = moodTune.rate.coerceIn(MIN_RATE_FACTOR, MAX_RATE_FACTOR)
            )
        }
    }
}
