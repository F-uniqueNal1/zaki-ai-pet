package app.zaki.pet.feature.chat.voice

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Pure-Kotlin voice DSP for Zaki's spoken replies:
 * - pitch shift with overlapping Hann-windowed grains (preserves duration),
 * - formant colouring with a peaking biquad around the voice formant band.
 * All output samples are clamped to 16-bit PCM range.
 */
object VoiceEffectProcessor {
    private const val HIGH_RATE_THRESHOLD = 32_000
    private const val HIGH_RATE_GRAIN_SIZE = 2_048
    private const val LOW_RATE_GRAIN_SIZE = 1_024
    private const val GRAIN_HOP_DIVISOR = 2
    private const val MIN_SAMPLE_RATE = 8_000
    private const val FORMANT_BASE_HZ = 1_200f
    private const val MIN_FORMANT_HZ = 400f
    private const val MAX_FORMANT_SAFE_DIVISOR = 3f
    private const val FORMANT_Q = 1.2f
    private const val FORMANT_GAIN_DB_PER_STEP = 10f
    private const val TWO_PI = (PI * 2.0).toFloat()
    private const val DECIBEL_DIVISOR = 40f
    private const val WINDOW_HALF = 0.5f
    private const val WINDOW_CENTER = 0.5f
    private const val SHORT_MAX = Short.MAX_VALUE.toFloat()
    private const val SHORT_MIN = Short.MIN_VALUE.toFloat()
    private const val TWO = 2f
    private const val NEGATIVE_TWO = -2f

    fun process(samples: ShortArray, sampleRate: Int, profile: VoiceEffectProfile): ShortArray {
        if (samples.isEmpty() || (profile.pitchFactor == 1f && profile.formantFactor == 1f)) {
            return samples.copyOf()
        }
        val safeRate = sampleRate.coerceAtLeast(MIN_SAMPLE_RATE)
        val shifted = if (profile.pitchFactor == 1f) {
            samples.copyOf()
        } else {
            pitchShift(samples = samples, pitchFactor = profile.pitchFactor, sampleRate = safeRate)
        }
        return if (profile.formantFactor == 1f) {
            shifted
        } else {
            formantColour(samples = shifted, sampleRate = safeRate, formantFactor = profile.formantFactor)
        }
    }

    private fun pitchShift(samples: ShortArray, pitchFactor: Float, sampleRate: Int): ShortArray {
        val grainSize = if (sampleRate >= HIGH_RATE_THRESHOLD) HIGH_RATE_GRAIN_SIZE else LOW_RATE_GRAIN_SIZE
        val hop = grainSize / GRAIN_HOP_DIVISOR
        val window = FloatArray(grainSize) { index ->
            WINDOW_HALF - WINDOW_CENTER * cos(TWO_PI * index / (grainSize - 1))
        }
        val accumulator = FloatArray(samples.size)
        var grainStart = 0
        while (grainStart < samples.size) {
            val maxOffset = minOf(grainSize, samples.size - grainStart)
            for (offset in 0 until maxOffset) {
                val sourceIndex = grainStart + (offset * pitchFactor).toInt()
                if (sourceIndex < samples.size) {
                    accumulator[grainStart + offset] += samples[sourceIndex] * window[offset]
                }
            }
            grainStart += hop
        }
        return ShortArray(samples.size) { index -> clamp(accumulator[index]) }
    }

    private fun formantColour(samples: ShortArray, sampleRate: Int, formantFactor: Float): ShortArray {
        val frequency = (FORMANT_BASE_HZ * formantFactor)
            .coerceIn(MIN_FORMANT_HZ, sampleRate / MAX_FORMANT_SAFE_DIVISOR)
        val gainDb = (formantFactor - 1f) * FORMANT_GAIN_DB_PER_STEP
        val amplitude = 10f.pow(gainDb / DECIBEL_DIVISOR)
        val omega = TWO_PI * frequency / sampleRate
        val cosOmega = cos(omega)
        val alpha = sin(omega) / (FORMANT_Q * TWO)
        val a0 = 1f + alpha / amplitude
        val b0 = (1f + alpha * amplitude) / a0
        val b1 = (NEGATIVE_TWO * cosOmega) / a0
        val b2 = (1f - alpha * amplitude) / a0
        val a1 = (NEGATIVE_TWO * cosOmega) / a0
        val a2 = (1f - alpha / amplitude) / a0
        var state1 = 0f
        var state2 = 0f
        return ShortArray(samples.size) { index ->
            val input = samples[index].toFloat()
            val output = b0 * input + state1
            state1 = b1 * input - a1 * output + state2
            state2 = b2 * input - a2 * output
            clamp(output)
        }
    }

    private fun clamp(value: Float): Short = value.coerceIn(SHORT_MIN, SHORT_MAX).toInt().toShort()
}
