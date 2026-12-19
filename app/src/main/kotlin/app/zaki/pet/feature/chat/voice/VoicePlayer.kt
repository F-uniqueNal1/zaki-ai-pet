package app.zaki.pet.feature.chat.voice

import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.ai.AiLanguage
import app.zaki.pet.feature.game.domain.GrowthStage

data class VoiceSpeakRequest(
    val utteranceId: String,
    val text: String,
    val language: AiLanguage,
    val stage: GrowthStage,
    val personality: PetPersonality,
    val isClassicMode: Boolean,
    val funEffectsEnabled: Boolean
)

interface ZakiVoicePlayer {
    fun speak(request: VoiceSpeakRequest)

    fun stop()

    fun release()
}
