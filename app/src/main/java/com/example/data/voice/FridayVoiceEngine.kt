package com.example.data.voice

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.sin

class FridayVoiceEngine(private val context: Context) : TextToSpeech.OnInitListener {

    private val scope = CoroutineScope(Dispatchers.Default)
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _audioAmplitude = MutableStateFlow(0f)
    val audioAmplitude: StateFlow<Float> = _audioAmplitude.asStateFlow()

    private val _recognizedText = MutableStateFlow("")
    val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var amplitudeJob: Job? = null
    private var onSpeechResultCallback: ((String) -> Unit)? = null

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.let { engine ->
                // FRIDAY's signature cadence: crisp UK English, sharp pitch and brisk speed
                val result = engine.setLanguage(Locale.UK)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.ENGLISH)
                }
                // FRIDAY's conversational and warm assistant voice
                engine.setPitch(1.03f)
                engine.setSpeechRate(1.05f)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                        startWaveformSimulation()
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                        stopWaveformSimulation()
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        stopWaveformSimulation()
                    }
                })
                isTtsReady = true
            }
        }
    }

    fun speak(text: String, onDone: (() -> Unit)? = null) {
        if (tts == null) return
        val utteranceId = "FRIDAY_${System.currentTimeMillis()}"
        playChime()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
        stopWaveformSimulation()
    }

    private fun startWaveformSimulation() {
        amplitudeJob?.cancel()
        amplitudeJob = scope.launch {
            var step = 0
            while (isActive && _isSpeaking.value) {
                // Generate lively pseudo-waveform reacting to speech
                val wave = (sin(step * 0.4) * 0.4 + sin(step * 0.8) * 0.3 + 0.5).toFloat()
                _audioAmplitude.value = wave.coerceIn(0.15f, 1.0f)
                step++
                delay(40)
            }
            _audioAmplitude.value = 0f
        }
    }

    private fun stopWaveformSimulation() {
        amplitudeJob?.cancel()
        _audioAmplitude.value = 0f
    }

    // High-tech synthesized Stark Audio Chimes via AudioTrack (zero external asset dependency)
    fun playChime() {
        scope.launch(Dispatchers.IO) {
            try {
                generateBeep(freq1 = 880f, freq2 = 1320f, durationMs = 90)
            } catch (_: Exception) {}
        }
    }

    fun playAlertSound() {
        scope.launch(Dispatchers.IO) {
            try {
                generateBeep(freq1 = 440f, freq2 = 660f, durationMs = 180)
            } catch (_: Exception) {}
        }
    }

    fun playProtocolSound() {
        scope.launch(Dispatchers.IO) {
            try {
                generateBeep(freq1 = 1200f, freq2 = 1600f, durationMs = 120)
            } catch (_: Exception) {}
        }
    }

    private fun generateBeep(freq1: Float, freq2: Float, durationMs: Int) {
        val sampleRate = 22050
        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
        val generatedSnd = ByteArray(2 * numSamples)
        for (i in 0 until numSamples) {
            val progress = i.toDouble() / numSamples
            val currentFreq = freq1 + (freq2 - freq1) * progress
            val angle = 2.0 * Math.PI * i / (sampleRate / currentFreq)
            val envelope = (1.0 - progress) // fade out
            val sample = (sin(angle) * 32767 * 0.45 * envelope).toInt().toShort()
            generatedSnd[2 * i] = (sample.toInt() and 0x00ff).toByte()
            generatedSnd[2 * i + 1] = ((sample.toInt() and 0xff00) ushr 8).toByte()
        }

        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(generatedSnd.size)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        audioTrack.write(generatedSnd, 0, generatedSnd.size)
        audioTrack.play()
    }

    // Voice Input via Android SpeechRecognizer
    fun startListening(onResult: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onResult("Voice recognition is not available on this device.")
            return
        }

        onSpeechResultCallback = onResult
        stopSpeaking()

        scope.launch(Dispatchers.Main) {
            try {
                speechRecognizer?.destroy()
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            _isListening.value = true
                            _recognizedText.value = ""
                        }

                        override fun onBeginningOfSpeech() {
                            _isListening.value = true
                        }

                        override fun onRmsChanged(rmsdB: Float) {
                            // rmsdB usually between -2 to 10
                            val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                            _audioAmplitude.value = normalized
                        }

                        override fun onBufferReceived(buffer: ByteArray?) {}

                        override fun onEndOfSpeech() {
                            _isListening.value = false
                        }

                        override fun onError(error: Int) {
                            _isListening.value = false
                            _audioAmplitude.value = 0f
                        }

                        override fun onResults(results: Bundle?) {
                            _isListening.value = false
                            _audioAmplitude.value = 0f
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val recognized = matches?.firstOrNull().orEmpty()
                            if (recognized.isNotBlank()) {
                                _recognizedText.value = recognized
                                onSpeechResultCallback?.invoke(recognized)
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val partial = matches?.firstOrNull().orEmpty()
                            if (partial.isNotBlank()) {
                                _recognizedText.value = partial
                            }
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })
                }

                val intent = android.content.Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                }
                speechRecognizer?.startListening(intent)
            } catch (e: Exception) {
                _isListening.value = false
            }
        }
    }

    fun stopListening() {
        scope.launch(Dispatchers.Main) {
            try {
                speechRecognizer?.stopListening()
            } catch (_: Exception) {}
            _isListening.value = false
            _audioAmplitude.value = 0f
        }
    }

    fun destroy() {
        try {
            tts?.stop()
            tts?.shutdown()
            speechRecognizer?.destroy()
        } catch (_: Exception) {}
    }
}
