package app.zaki.pet.feature.chat.voice

import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class WavPcm16CodecTest {

    @Test
    fun decodesMonoPcm16WavWithSamplesAndRate() {
        val samples = shortArrayOf(0, 1, -1, 12_345, -32_768, 32_767)

        val audio = WavPcm16Codec.decode(
            buildWav(samples = samples, sampleRate = 22_050, channels = 1)
        )

        assertNotNull(audio)
        requireNotNull(audio)
        assertEquals(22_050, audio.sampleRate)
        assertArrayEquals(samples, audio.samples)
    }

    @Test
    fun downmixesStereoByAveragingChannels() {
        val wav = buildWav(
            samples = shortArrayOf(100, 200, -1_000, 0),
            sampleRate = 16_000,
            channels = 2
        )

        val audio = WavPcm16Codec.decode(wav)

        assertNotNull(audio)
        requireNotNull(audio)
        assertArrayEquals(shortArrayOf(150, -500), audio.samples)
    }

    @Test
    fun skipsUnknownChunksIncludingOddSizedPadding() {
        val prefixChunk = chunk(tag = "LIST", payload = byteArrayOf(1, 2, 3))
        val middleChunk = chunk(tag = "JUNK", payload = byteArrayOf(9, 8))
        val fmt = formatChunk(audioFormat = 1, channels = 1, sampleRate = 8_000, bitsPerSample = 16)
        val dataSamples = shortArrayOf(42, -42)
        val data = dataChunk(dataSamples)
        val body = prefixChunk + fmt + middleChunk + data
        val wav = riff(body)

        val audio = WavPcm16Codec.decode(wav)

        assertNotNull(audio)
        requireNotNull(audio)
        assertEquals(8_000, audio.sampleRate)
        assertArrayEquals(dataSamples, audio.samples)
    }

    @Test
    fun clipsTruncatedDataToAvailableBytes() {
        val fmt = formatChunk(audioFormat = 1, channels = 1, sampleRate = 16_000, bitsPerSample = 16)
        val header = dataHeader(declaredBytes = 100)
        val partialPayload = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN)
            .putShort(7)
            .putShort(-7)
            .array()
        val bytes = riff(fmt + header + partialPayload)

        val audio = WavPcm16Codec.decode(bytes)

        assertNotNull(audio)
        requireNotNull(audio)
        assertArrayEquals(shortArrayOf(7, -7), audio.samples)
    }

    @Test
    fun rejectsMissingOrInvalidRiffWaveHeaders() {
        val valid = buildWav(shortArrayOf(1, 2))

        assertNull(WavPcm16Codec.decode(ByteArray(0)))
        assertNull(WavPcm16Codec.decode(ByteArray(43)))
        assertNull(WavPcm16Codec.decode(valid.copyOf().also { bytes -> bytes[0] = 'X'.code.toByte() }))
        assertNull(WavPcm16Codec.decode(valid.copyOf().also { bytes -> bytes[8] = 'X'.code.toByte() }))
    }

    @Test
    fun rejectsUnsupportedFormatVariants() {
        val samples = shortArrayOf(1, 2, 3, 4)

        assertNull(WavPcm16Codec.decode(buildWav(samples, audioFormat = 3)))
        assertNull(WavPcm16Codec.decode(buildWav(samples, bitsPerSample = 8)))
        assertNull(WavPcm16Codec.decode(buildWav(samples, channels = 0)))
        assertNull(WavPcm16Codec.decode(buildWav(samples, sampleRate = 0)))
    }

    @Test
    fun rejectsMissingEmptyOrInvalidDataChunks() {
        val fmt = formatChunk(audioFormat = 1, channels = 1, sampleRate = 16_000, bitsPerSample = 16)

        assertNull(WavPcm16Codec.decode(riff(fmt)))
        assertNull(WavPcm16Codec.decode(riff(fmt + dataChunk(shortArrayOf()))))
        assertNull(WavPcm16Codec.decode(riff(dataChunk(shortArrayOf(1, 2)) + fmt)))

        val negativeSizeData = dataHeader(declaredBytes = -4) + byteArrayOf(0, 5)
        assertNull(WavPcm16Codec.decode(riff(fmt + negativeSizeData)))
    }

    @Test
    fun rejectsFormatChunkThatIsTooShortOrIncomplete() {
        val fmt = formatChunk(audioFormat = 1, channels = 1, sampleRate = 16_000, bitsPerSample = 16)
        val shortFmt = chunk(tag = "fmt ", payload = ByteArray(10))
        val data = dataChunk(shortArrayOf(1, 2))

        assertNull(WavPcm16Codec.decode(riff(shortFmt + data)))
        assertNull(WavPcm16Codec.decode(riff(fmt.copyOf(fmt.size - 1) + data)))
    }

    private fun buildWav(
        samples: ShortArray,
        sampleRate: Int = 16_000,
        channels: Int = 1,
        audioFormat: Int = 1,
        bitsPerSample: Int = 16
    ): ByteArray = riff(
        formatChunk(audioFormat, channels, sampleRate, bitsPerSample) + dataChunk(samples)
    )

    private fun riff(body: ByteArray): ByteArray {
        val buffer = ByteBuffer.allocate(RIFF_HEADER_BYTES + body.size).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put("RIFF".toByteArray(Charsets.US_ASCII))
        buffer.putInt(body.size + WAVE_TAG_BYTES)
        buffer.put("WAVE".toByteArray(Charsets.US_ASCII))
        buffer.put(body)
        return buffer.array()
    }

    private fun formatChunk(audioFormat: Int, channels: Int, sampleRate: Int, bitsPerSample: Int): ByteArray {
        val payload = ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN)
            .putShort(audioFormat.toShort())
            .putShort(channels.toShort())
            .putInt(sampleRate)
            .putInt(sampleRate * channels * bitsPerSample / 8)
            .putShort((channels * bitsPerSample / 8).toShort())
            .putShort(bitsPerSample.toShort())
            .array()
        return chunk(tag = "fmt ", payload = payload)
    }

    private fun dataChunk(samples: ShortArray): ByteArray {
        val payload = ByteBuffer.allocate(samples.size * 2).order(ByteOrder.LITTLE_ENDIAN)
            .apply { samples.forEach { sample -> putShort(sample) } }
            .array()
        return chunk(tag = "data", payload = payload)
    }

    private fun dataHeader(declaredBytes: Int): ByteArray = ByteBuffer.allocate(8)
        .order(ByteOrder.LITTLE_ENDIAN)
        .put("data".toByteArray(Charsets.US_ASCII))
        .putInt(declaredBytes)
        .array()

    private fun chunk(tag: String, payload: ByteArray): ByteArray {
        val pad = payload.size % 2
        val buffer = ByteBuffer.allocate(8 + payload.size + pad).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put(tag.toByteArray(Charsets.US_ASCII))
        buffer.putInt(payload.size)
        buffer.put(payload)
        if (pad == 1) buffer.put(0)
        return buffer.array()
    }

    private companion object {
        const val RIFF_HEADER_BYTES = 12
        const val WAVE_TAG_BYTES = 4
    }
}
