package app.zaki.pet.feature.chat.voice

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import app.zaki.pet.feature.ai.AiLanguage
import java.io.File
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

private const val CACHE_DIR_NAME = "zaki_voice"
private const val VOICE_FILE_PREFIX = "zaki_voice_"
private const val VOICE_FILE_SUFFIX = ".wav"
private const val BITS_PER_SAMPLE_BYTES = 2
private const val PLAYBACK_POLL_MILLIS = 20L
private const val MIN_TTS_RATE = 0.5f
private const val MAX_TTS_RATE = 2.0f
private const val DEFAULT_TTS_PITCH = 1.0f
private const val MIN_TTS_PITCH = 0.5f
private const val MAX_TTS_PITCH = 2.0f
private const val ENGLISH_TAG = "en"
private const val ARABIC_TAG = "ar"

/**
 * On-device voice for Zaki. Uses Android's TTS engine. When fun effects are enabled it
 * synthesizes speech to a private cache WAV, runs [VoiceEffectProcessor] on the PCM, and
 * plays the result with [AudioTrack]. Any failure falls back to direct TTS with pitch/rate
 * parameters. Nothing leaves the device.
 */
class DeviceZakiVoicePlayer(context: Context, private val onSpeakingChanged: (Boolean) -> Unit = {}) : ZakiVoicePlayer {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pending = ConcurrentHashMap<String, PendingUtterance>()
    private val voiceCacheDir = File(appContext.cacheDir, CACHE_DIR_NAME)

    @Volatile
    private var engineReady = false

    @Volatile
    private var released = false

    @Volatile
    private var activeSpeechToken: String? = null

    private var utteranceCounter = 0

    @Volatile
    private var currentTrack: AudioTrack? = null
    private var tts: TextToSpeech? = null

    init {
        val engine = TextToSpeech(appContext) { status ->
            engineReady = status == TextToSpeech.SUCCESS
        }
        tts = engine
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit

            override fun onDone(utteranceId: String?) {
                val pendingUtterance = utteranceId?.let { id -> pending.remove(id) }
                if (pendingUtterance != null) {
                    scope.launch { playSynthesized(pendingUtterance) }
                } else {
                    finishSpeaking(utteranceId)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                handleSynthesisError(utteranceId)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                handleSynthesisError(utteranceId)
            }
        })
    }

    override fun speak(request: VoiceSpeakRequest) {
        val engine = tts
        if (released || !engineReady || engine == null) {
            finishActiveSpeech()
            return
        }
        stopCurrentAudio(engine = engine, stopTts = true)
        val mood = ZakiVoiceMood.forReply(
            stage = request.stage,
            personality = request.personality,
            isClassicMode = request.isClassicMode
        )
        val profile = VoiceEffectPlanner.profileFor(
            stage = request.stage,
            mood = mood,
            funEffectsEnabled = request.funEffectsEnabled
        )
        val id = "${request.utteranceId}_$utteranceCounter"
        utteranceCounter += 1
        activeSpeechToken = id
        notifySpeaking(true)
        engine.setLanguage(localeFor(request.language))
        if (!request.funEffectsEnabled || !synthesizeWithEffects(engine, request, profile, id)) {
            directSpeak(engine = engine, request = request, profile = profile, utteranceId = id)
        }
    }

    override fun stop() {
        stopCurrentAudio(engine = tts, stopTts = true)
        finishActiveSpeech()
    }

    override fun release() {
        if (released) return
        released = true
        activeSpeechToken = null
        pending.clear()
        engineReady = false
        stopCurrentAudio(engine = tts, stopTts = true)
        runCatching { tts?.shutdown() }
        tts = null
        scope.cancel()
        mainHandler.removeCallbacksAndMessages(null)
        notifySpeaking(false)
        runCatching {
            voiceCacheDir.listFiles()
                ?.filter { file -> file.name.startsWith(VOICE_FILE_PREFIX) }
                ?.forEach { file -> file.delete() }
        }
    }

    private fun synthesizeWithEffects(
        engine: TextToSpeech,
        request: VoiceSpeakRequest,
        profile: VoiceEffectProfile,
        id: String
    ): Boolean {
        if (!ensureCacheDir()) return false
        val file = File(voiceCacheDir, "$VOICE_FILE_PREFIX$id$VOICE_FILE_SUFFIX")
        runCatching {
            engine.setPitch(DEFAULT_TTS_PITCH)
            engine.setSpeechRate(profile.rateFactor.coerceIn(MIN_TTS_RATE, MAX_TTS_RATE))
        }
        pending[id] = PendingUtterance(token = id, request = request, profile = profile, file = file)
        val result = runCatching { engine.synthesizeToFile(request.text, Bundle(), file, id) }
            .getOrDefault(TextToSpeech.ERROR)
        val success = result == TextToSpeech.SUCCESS
        if (!success) {
            pending.remove(id)
            runCatching { file.delete() }
        }
        return success
    }

    private fun ensureCacheDir(): Boolean = voiceCacheDir.exists() || voiceCacheDir.mkdirs()

    private fun playSynthesized(pendingUtterance: PendingUtterance) {
        val bytes = runCatching { pendingUtterance.file.readBytes() }.getOrNull()
        runCatching { pendingUtterance.file.delete() }
        val audio = bytes?.let(WavPcm16Codec::decode)
        if (audio == null || released) {
            mainHandler.post {
                val engine = tts
                if (engine != null && !released) {
                    directSpeak(
                        engine = engine,
                        request = pendingUtterance.request,
                        profile = pendingUtterance.profile,
                        utteranceId = pendingUtterance.token
                    )
                } else {
                    finishSpeaking(pendingUtterance.token)
                }
            }
            return
        }
        val processed = VoiceEffectProcessor.process(
            samples = audio.samples,
            sampleRate = audio.sampleRate,
            profile = pendingUtterance.profile
        )
        playPcm(samples = processed, sampleRate = audio.sampleRate)
        finishSpeaking(pendingUtterance.token)
    }

    private fun playPcm(samples: ShortArray, sampleRate: Int) {
        if (released || samples.isEmpty()) return
        val track = createAudioTrack(samples = samples, sampleRate = sampleRate) ?: return
        currentTrack = track
        playTrack(track = track, samples = samples)
    }

    private fun createAudioTrack(samples: ShortArray, sampleRate: Int): AudioTrack? {
        val minBuffer = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuffer <= 0) return null
        val bufferBytes = maxOf(minBuffer, samples.size * BITS_PER_SAMPLE_BYTES)
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        return try {
            AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(format)
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        } catch (_: IllegalStateException) {
            null
        } catch (_: UnsupportedOperationException) {
            null
        }
    }

    private fun playTrack(track: AudioTrack, samples: ShortArray) {
        try {
            val written = track.write(samples, 0, samples.size)
            if (written > 0) {
                track.play()
                awaitPlayback(track = track, frameCount = samples.size)
            }
        } catch (_: IllegalStateException) {
            // Audio device changed; silently stop this utterance.
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        } finally {
            if (currentTrack === track) currentTrack = null
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    private fun awaitPlayback(track: AudioTrack, frameCount: Int) {
        var playing = isCurrentTrack(track) && track.playbackHeadPosition < frameCount
        while (playing) {
            Thread.sleep(PLAYBACK_POLL_MILLIS)
            playing = shouldKeepPolling(track = track, frameCount = frameCount)
        }
    }

    private fun shouldKeepPolling(track: AudioTrack, frameCount: Int): Boolean = isCurrentTrack(track) &&
        track.playState == AudioTrack.PLAYSTATE_PLAYING &&
        track.playbackHeadPosition < frameCount

    private fun isCurrentTrack(track: AudioTrack): Boolean = !released && currentTrack === track

    private fun directSpeak(
        engine: TextToSpeech,
        request: VoiceSpeakRequest,
        profile: VoiceEffectProfile,
        utteranceId: String
    ) {
        if (released) return
        runCatching {
            engine.setPitch(profile.pitchFactor.coerceIn(MIN_TTS_PITCH, MAX_TTS_PITCH))
            engine.setSpeechRate(profile.rateFactor.coerceIn(MIN_TTS_RATE, MAX_TTS_RATE))
            engine.speak(request.text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    private fun handleSynthesisError(utteranceId: String?) {
        val pendingUtterance = utteranceId?.let { id -> pending.remove(id) }
        if (pendingUtterance == null) {
            finishSpeaking(utteranceId)
            return
        }
        runCatching { pendingUtterance.file.delete() }
        mainHandler.post {
            val engine = tts
            if (engine != null && !released) {
                directSpeak(
                    engine = engine,
                    request = pendingUtterance.request,
                    profile = pendingUtterance.profile,
                    utteranceId = pendingUtterance.token
                )
            } else {
                finishSpeaking(pendingUtterance.token)
            }
        }
    }

    private fun finishActiveSpeech() {
        val hadActiveSpeech = activeSpeechToken != null
        activeSpeechToken = null
        if (hadActiveSpeech) {
            notifySpeaking(false)
        }
    }

    private fun finishSpeaking(token: String?) {
        if (token == null || activeSpeechToken != token) return
        activeSpeechToken = null
        notifySpeaking(false)
    }

    private fun notifySpeaking(speaking: Boolean) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            onSpeakingChanged(speaking)
        } else {
            mainHandler.post { onSpeakingChanged(speaking) }
        }
    }

    private fun stopCurrentAudio(engine: TextToSpeech?, stopTts: Boolean) {
        pending.clear()
        if (stopTts) runCatching { engine?.stop() }
        val track = currentTrack
        currentTrack = null
        if (track != null) {
            runCatching { track.pause() }
            runCatching { track.flush() }
        }
    }

    private fun localeFor(language: AiLanguage): Locale = when (language) {
        AiLanguage.AR -> Locale.forLanguageTag(ARABIC_TAG)
        AiLanguage.EN -> Locale.forLanguageTag(ENGLISH_TAG)
    }

    private data class PendingUtterance(
        val token: String,
        val request: VoiceSpeakRequest,
        val profile: VoiceEffectProfile,
        val file: File
    )
}
