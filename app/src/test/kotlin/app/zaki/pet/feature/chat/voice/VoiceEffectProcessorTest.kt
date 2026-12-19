package app.zaki.pet.feature.chat.voice

import kotlin.math.PI
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceEffectProcessorTest {

    private val sampleRate = 16_000

    @Test
    fun emptyInputReturnsEmptyCopy() {
        val output = VoiceEffectProcessor.process(ShortArray(0), sampleRate, PROFILE)

        assertTrue(output.isEmpty())
    }

    @Test
    fun plainProfileReturnsAnIndependentCopy() {
        val input = ShortArray(32) { index -> index.toShort() }

        val output = VoiceEffectProcessor.process(input, sampleRate, VoiceEffectProfile.PLAIN)

        assertTrue(input.contentEquals(output))
        assertFalse(input === output)
    }

    @Test
    fun pitchShiftPreservesLengthAndChangesWaveform() {
        val input = sineWave(SAMPLE_COUNT, frequency = 440.0)

        val output = VoiceEffectProcessor.process(
            samples = input,
            sampleRate = sampleRate,
            profile = VoiceEffectProfile(pitchFactor = 1.3f, formantFactor = 1f, rateFactor = 1f)
        )

        assertEquals(input.size, output.size)
        assertFalse(input.contentEquals(output))
        assertTrue(output.any { sample -> sample.toInt() != 0 })
    }

    @Test
    fun pitchDownAlsoPreservesLengthAndChangesWaveform() {
        val input = sineWave(SAMPLE_COUNT, frequency = 300.0)

        val output = VoiceEffectProcessor.process(
            samples = input,
            sampleRate = sampleRate,
            profile = VoiceEffectProfile(pitchFactor = 0.82f, formantFactor = 1f, rateFactor = 1f)
        )

        assertEquals(input.size, output.size)
        assertFalse(input.contentEquals(output))
    }

    @Test
    fun formantColouringPreservesLengthAndChangesWaveform() {
        val input = sineWave(SAMPLE_COUNT, frequency = 1_200.0)

        val output = VoiceEffectProcessor.process(
            samples = input,
            sampleRate = sampleRate,
            profile = VoiceEffectProfile(pitchFactor = 1f, formantFactor = 1.24f, rateFactor = 1f)
        )

        assertEquals(input.size, output.size)
        assertFalse(input.contentEquals(output))
    }

    @Test
    fun combinedProfileRunsPitchThenFormant() {
        val input = sineWave(SAMPLE_COUNT, frequency = 700.0)

        val output = VoiceEffectProcessor.process(input, sampleRate, PROFILE)

        assertEquals(input.size, output.size)
        assertFalse(input.contentEquals(output))
    }

    @Test
    fun lowOrZeroSampleRatesAreHandledSafely() {
        val input = sineWave(SAMPLE_COUNT, frequency = 440.0)

        val lowRate = VoiceEffectProcessor.process(input, 4_000, PROFILE)
        val zeroRate = VoiceEffectProcessor.process(input, 0, PROFILE)

        assertEquals(input.size, lowRate.size)
        assertEquals(input.size, zeroRate.size)
        assertTrue(lowRate.any { sample -> sample.toInt() != 0 })
        assertTrue(zeroRate.any { sample -> sample.toInt() != 0 })
    }

    @Test
    fun silenceStaysSilent() {
        val input = ShortArray(SAMPLE_COUNT)

        val output = VoiceEffectProcessor.process(input, sampleRate, PROFILE)

        assertTrue(output.all { sample -> sample.toInt() == 0 })
    }

    @Test
    fun highSampleRateUsesLongerGrain() {
        val input = sineWave(SAMPLE_COUNT, frequency = 440.0)

        val output = VoiceEffectProcessor.process(
            samples = input,
            sampleRate = 48_000,
            profile = VoiceEffectProfile(pitchFactor = 1.2f, formantFactor = 1.1f, rateFactor = 1f)
        )

        assertEquals(input.size, output.size)
        assertFalse(input.contentEquals(output))
    }

    private fun sineWave(count: Int, frequency: Double): ShortArray = ShortArray(count) { index ->
        (sin(PI * 2.0 * frequency * index / sampleRate) * PEAK).toInt().toShort()
    }

    private companion object {
        const val SAMPLE_COUNT = 4_096
        const val PEAK = 12_000.0
        val PROFILE = VoiceEffectProfile(pitchFactor = 1.18f, formantFactor = 1.12f, rateFactor = 1f)
    }
}
