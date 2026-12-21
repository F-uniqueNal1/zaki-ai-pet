package app.zaki.pet.core.feedback

import android.media.AudioManager
import android.media.ToneGenerator

private const val TONE_VOLUME = 35
private const val OPEN_DURATION_MILLIS = 140
private const val PAGE_DURATION_MILLIS = 90
private const val CATCH_DURATION_MILLIS = 90
private const val MISS_DURATION_MILLIS = 120
private const val REWARD_DURATION_MILLIS = 200
private const val FEED_DURATION_MILLIS = 110
private const val CRUNCH_DURATION_MILLIS = 70
private const val PLAY_DURATION_MILLIS = 150
private const val POKE_DURATION_MILLIS = 60
private const val TICKLE_DURATION_MILLIS = 130
private const val PET_DURATION_MILLIS = 180
private const val BUBBLE_DURATION_MILLIS = 100
private const val SPLASH_DURATION_MILLIS = 160
private const val NIGHT_DURATION_MILLIS = 280
private const val SWING_DURATION_MILLIS = 170

private data class ToneSpec(val type: Int, val durationMillis: Int)

private val toneSpecs: Map<ZakiSoundEffect, ToneSpec> = mapOf(
    ZakiSoundEffect.OPEN to ToneSpec(ToneGenerator.TONE_PROP_ACK, OPEN_DURATION_MILLIS),
    ZakiSoundEffect.PAGE to ToneSpec(ToneGenerator.TONE_PROP_BEEP, PAGE_DURATION_MILLIS),
    ZakiSoundEffect.CATCH to ToneSpec(ToneGenerator.TONE_PROP_BEEP2, CATCH_DURATION_MILLIS),
    ZakiSoundEffect.MISS to ToneSpec(ToneGenerator.TONE_PROP_NACK, MISS_DURATION_MILLIS),
    ZakiSoundEffect.REWARD to ToneSpec(ToneGenerator.TONE_PROP_PROMPT, REWARD_DURATION_MILLIS),
    ZakiSoundEffect.FEED to ToneSpec(ToneGenerator.TONE_PROP_BEEP, FEED_DURATION_MILLIS),
    ZakiSoundEffect.CRUNCH to ToneSpec(ToneGenerator.TONE_PROP_BEEP2, CRUNCH_DURATION_MILLIS),
    ZakiSoundEffect.PLAY to ToneSpec(ToneGenerator.TONE_PROP_ACK, PLAY_DURATION_MILLIS),
    ZakiSoundEffect.POKE to ToneSpec(ToneGenerator.TONE_PROP_BEEP, POKE_DURATION_MILLIS),
    ZakiSoundEffect.TICKLE to ToneSpec(ToneGenerator.TONE_PROP_BEEP2, TICKLE_DURATION_MILLIS),
    ZakiSoundEffect.PET to ToneSpec(ToneGenerator.TONE_PROP_ACK, PET_DURATION_MILLIS),
    ZakiSoundEffect.BUBBLE to ToneSpec(ToneGenerator.TONE_PROP_PROMPT, BUBBLE_DURATION_MILLIS),
    ZakiSoundEffect.SPLASH to ToneSpec(ToneGenerator.TONE_PROP_BEEP2, SPLASH_DURATION_MILLIS),
    ZakiSoundEffect.NIGHT to ToneSpec(ToneGenerator.TONE_PROP_PROMPT, NIGHT_DURATION_MILLIS),
    ZakiSoundEffect.SWING to ToneSpec(ToneGenerator.TONE_PROP_BEEP2, SWING_DURATION_MILLIS)
)

class DeviceZakiTonePlayer : ZakiTonePlayer {

    private var toneGenerator: ToneGenerator? = null
    private var released = false

    override fun play(effect: ZakiSoundEffect) {
        val generator = generator() ?: return
        val tone = toneSpecs.getValue(effect)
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
