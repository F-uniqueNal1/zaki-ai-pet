data class Pcm16Audio(val samples: ShortArray, val sampleRate: Int)

private const val WAV_HEADER_MIN_SIZE = 44
private const val CHUNK_HEADER_SIZE = 8
private const val CHUNK_ID_LENGTH = 4
private const val FIRST_CHUNK_OFFSET = 12
private const val WAVE_TAG_OFFSET = 8
private const val FMT_MIN_SIZE = 16
private const val FMT_CHANNELS_OFFSET = 2
private const val FMT_RATE_OFFSET = 4
private const val FMT_BITS_OFFSET = 14
private const val PCM_FORMAT = 1
private const val PCM_BITS = 16
private const val BYTES_PER_SAMPLE = 2
private const val BYTE_MASK = 0xFF
private const val SHIFT_8 = 8
private const val SHIFT_16 = 16
private const val SHIFT_24 = 24
private const val WORD_ALIGN = 2
private const val NO_DATA = -1
private const val HEADER_TAG_OFFSET = 0
private const val RIFF_TAG = "RIFF"
private const val WAVE_TAG = "WAVE"
private const val FMT_TAG = "fmt "
private const val DATA_TAG = "data"

private data class WavFormat(val audioFormat: Int, val channels: Int, val sampleRate: Int, val bitsPerSample: Int)

private data class ChunkScan(val format: WavFormat?, val dataOffset: Int, val dataSize: Int, val valid: Boolean)

/**
 * Small RIFF/WAVE PCM-16 decoder for files produced by Android [android.speech.tts.TextToSpeech]
 * `synthesizeToFile`. Handles mono or multichannel PCM (downmixed to mono) and ignores
 * unknown chunks.
 */
object WavPcm16Codec {

    fun decode(bytes: ByteArray): Pcm16Audio? {
        if (!hasRiffWaveHeader(bytes)) return null
        val scan = scanChunks(bytes = bytes, format = null, offset = FIRST_CHUNK_OFFSET)
        return buildAudio(bytes = bytes, scan = scan)
    }
}

private fun hasRiffWaveHeader(bytes: ByteArray): Boolean = bytes.size >= WAV_HEADER_MIN_SIZE &&
    matches(bytes, HEADER_TAG_OFFSET, RIFF_TAG) &&
    matches(bytes, WAVE_TAG_OFFSET, WAVE_TAG)

private fun scanChunks(bytes: ByteArray, format: WavFormat?, offset: Int): ChunkScan {
    if (offset + CHUNK_HEADER_SIZE > bytes.size) {
        return ChunkScan(format = format, dataOffset = NO_DATA, dataSize = 0, valid = true)
    }
    val chunkId = String(bytes, offset, CHUNK_ID_LENGTH, Charsets.US_ASCII)
    val chunkSize = readIntLittleEndian(bytes, offset + CHUNK_ID_LENGTH)
    val payloadOffset = offset + CHUNK_HEADER_SIZE
    val nextOffset = payloadOffset + chunkSize + (chunkSize % WORD_ALIGN)
    return when {
        chunkSize < 0 || nextOffset <= offset ->
            ChunkScan(format = format, dataOffset = NO_DATA, dataSize = 0, valid = false)
        isFormatChunk(chunkId, chunkSize, payloadOffset, bytes.size) ->
            scanChunks(bytes, readFormat(bytes, payloadOffset), nextOffset)
        chunkId == DATA_TAG -> ChunkScan(
            format = format,
            dataOffset = payloadOffset,
            dataSize = chunkSize.coerceAtMost(bytes.size - payloadOffset),
            valid = true
        )
        else -> scanChunks(bytes, format, nextOffset)
    }
}

private fun isFormatChunk(chunkId: String, chunkSize: Int, payloadOffset: Int, totalSize: Int): Boolean =
    chunkId == FMT_TAG && chunkSize >= FMT_MIN_SIZE && payloadOffset + FMT_MIN_SIZE <= totalSize

private fun readFormat(bytes: ByteArray, payloadOffset: Int): WavFormat = WavFormat(
    audioFormat = readShortLittleEndian(bytes, payloadOffset),
    channels = readShortLittleEndian(bytes, payloadOffset + FMT_CHANNELS_OFFSET),
    sampleRate = readIntLittleEndian(bytes, payloadOffset + FMT_RATE_OFFSET),
    bitsPerSample = readShortLittleEndian(bytes, payloadOffset + FMT_BITS_OFFSET)
)

private fun buildAudio(bytes: ByteArray, scan: ChunkScan): Pcm16Audio? {
    val format = scan.format
    val supported = format != null && isSupportedFormat(format)
    val dataFits = scan.dataOffset >= 0 && scan.dataSize >= BYTES_PER_SAMPLE * (format?.channels ?: 1)
    val playable = scan.valid && supported && dataFits && format != null
    return if (playable && format != null) {
        decodeSamples(
            bytes = bytes,
            format = format,
            dataOffset = scan.dataOffset,
            dataSize = scan.dataSize
        )
    } else {
        null
    }
}

private fun isSupportedFormat(format: WavFormat): Boolean =
    isSupportedPcm(format) && format.channels > 0 && format.sampleRate > 0

private fun isSupportedPcm(format: WavFormat): Boolean =
    format.audioFormat == PCM_FORMAT && format.bitsPerSample == PCM_BITS

private fun decodeSamples(bytes: ByteArray, format: WavFormat, dataOffset: Int, dataSize: Int): Pcm16Audio {
    val channels = format.channels
    val bytesPerFrame = BYTES_PER_SAMPLE * channels
    val frameCount = dataSize / bytesPerFrame
    val samples = ShortArray(frameCount) { frame ->
        readFrame(bytes = bytes, frameOffset = dataOffset + frame * bytesPerFrame, channels = channels)
    }
    return Pcm16Audio(samples = samples, sampleRate = format.sampleRate)
}

private fun readFrame(bytes: ByteArray, frameOffset: Int, channels: Int): Short {
    var sum = 0
    for (channel in 0 until channels) {
        sum += readShortLittleEndian(bytes, frameOffset + channel * BYTES_PER_SAMPLE)
    }
    return (sum / channels).toShort()
}

private fun matches(bytes: ByteArray, offset: Int, tag: String): Boolean = offset + CHUNK_ID_LENGTH <= bytes.size &&
    String(bytes, offset, CHUNK_ID_LENGTH, Charsets.US_ASCII) == tag

private fun readIntLittleEndian(bytes: ByteArray, offset: Int): Int {
    val b0 = bytes[offset].toInt() and BYTE_MASK
    val b1 = (bytes[offset + 1].toInt() and BYTE_MASK) shl SHIFT_8
    val b2 = (bytes[offset + 2].toInt() and BYTE_MASK) shl SHIFT_16
    val b3 = (bytes[offset + 3].toInt() and BYTE_MASK) shl SHIFT_24
    return b0 or b1 or b2 or b3
}

private fun readShortLittleEndian(bytes: ByteArray, offset: Int): Int {
    val b0 = bytes[offset].toInt() and BYTE_MASK
    val b1 = (bytes[offset + 1].toInt() and BYTE_MASK) shl SHIFT_8
    return (b0 or b1).toShort().toInt()
}
