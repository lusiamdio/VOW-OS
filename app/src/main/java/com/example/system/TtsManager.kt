package com.example.system

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID

class TtsManager(context: Context) : TextToSpeech.OnInitListener {
    private val tts: TextToSpeech = TextToSpeech(context.applicationContext, this)
    private var ready = false
    private var activeTrack: AudioTrack? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.US
            tts.setSpeechRate(0.98f)
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }
            })
            ready = true
        }
    }

    suspend fun playPcmAudio(pcmBytes: ByteArray, sampleRateHz: Int = 24000): Boolean {
        stop()
        if (pcmBytes.isEmpty()) return false
        return withContext(Dispatchers.IO) {
            runCatching {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRateHz,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRateHz)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, pcmBytes.size))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                activeTrack = track
                _isSpeaking.value = true
                track.write(pcmBytes, 0, pcmBytes.size)
                track.play()
                val durationMs = (pcmBytes.size.toLong() * 1000L) / (sampleRateHz * 2L)
                kotlinx.coroutines.delay(durationMs + 250L)
                track.stop()
                track.release()
                if (activeTrack === track) activeTrack = null
                _isSpeaking.value = false
                true
            }.onFailure { e ->
                Log.w("TtsManager", "PCM playback failed, falling back to Android TTS", e)
                _isSpeaking.value = false
            }.getOrDefault(false)
        }
    }

    fun speak(text: String) {
        if (!ready) return
        stop()
        _isSpeaking.value = true
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun stop() {
        runCatching {
            activeTrack?.stop()
            activeTrack?.release()
            activeTrack = null
        }
        if (ready) {
            tts.stop()
        }
        _isSpeaking.value = false
    }

    fun shutdown() {
        stop()
        tts.shutdown()
    }
}
