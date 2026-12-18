package app.zaki.pet.core.feedback

import android.media.AudioManager
import android.media.ToneGenerator

private const val TONE_VOLUME = 35
private const val OPEN_DURATION_MILLIS = 140
private const val PAGE_DURATION_MILLIS = 90
private const val CATCH_DURATION_MILLIS = 90
private const val MISS_DURATION_MILLIS = 120
private const val REWARD_DURATION_MILLIS = 200

private data class ToneSpec(val type: Int, val durationMillis: Int)

class DeviceZakiTonePlayer : ZakiTonePlayer {

    private var toneGenerator: ToneGenerator? = null
    private var released = false

    override fun play(effect: ZakiSoundEffect) {
        val generator = generator() ?: return
        val tone = effect.toTone()
        runCatching { generator.startTone(tone.type, tone.durationMillis) }
    }

    fun release() {
        released = true
        toneGenerator?.let { generator -> runCatching { generator.release() } }
        toneGenerator = null
    }

    private fun generator(): ToneGenerator? {
        if (released) return null
        return toneGenerator ?: runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, TONE_VOLUME) }
            .getOrNull()
            ?.also { created -> toneGenerator = created }
    }
}

private fun ZakiSoundEffect.toTone(): ToneSpec = when (this) {
    ZakiSoundEffect.OPEN -> ToneSpec(ToneGenerator.TONE_PROP_ACK, OPEN_DURATION_MILLIS)
    ZakiSoundEffect.PAGE -> ToneSpec(ToneGenerator.TONE_PROP_BEEP, PAGE_DURATION_MILLIS)
    ZakiSoundEffect.CATCH -> ToneSpec(ToneGenerator.TONE_PROP_BEEP2, CATCH_DURATION_MILLIS)
    ZakiSoundEffect.MISS -> ToneSpec(ToneGenerator.TONE_PROP_NACK, MISS_DURATION_MILLIS)
    ZakiSoundEffect.REWARD -> ToneSpec(ToneGenerator.TONE_PROP_PROMPT, REWARD_DURATION_MILLIS)
}
