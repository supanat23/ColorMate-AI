package com.example.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "ThaiVoiceAssistant"

class ThaiVoiceAssistant(context: Context) {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isThaiAvailable = MutableStateFlow(true)
    val isThaiAvailable: StateFlow<Boolean> = _isThaiAvailable.asStateFlow()

    private val _statusNote = MutableStateFlow<String?>(null)
    val statusNote: StateFlow<String?> = _statusNote.asStateFlow()

    private var pendingSpeech: Pair<String, Float>? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val thaiLocale = Locale.forLanguageTag("th-TH")
                val result = tts?.setLanguage(thaiLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    _isThaiAvailable.value = false
                    _statusNote.value = "อุปกรณ์ยังไม่มีชุดเสียงภาษาไทย ระบบจะใช้เสียงเริ่มต้นของเครื่องแทน"
                    tts?.language = Locale.getDefault()
                    Log.w(TAG, "Thai TTS data not available on device; using default locale")
                } else {
                    _isThaiAvailable.value = true
                    _statusNote.value = null
                }
                isInitialized = true
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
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

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        _isSpeaking.value = false
                    }
                })

                pendingSpeech?.let { (text, rate) ->
                    pendingSpeech = null
                    speak(text, rate)
                }
            } else {
                isInitialized = false
                _isThaiAvailable.value = false
                _statusNote.value = "ไม่สามารถเริ่มต้นระบบอ่านออกเสียงบนอุปกรณ์นี้ได้"
                Log.e(TAG, "TextToSpeech init failed with status=$status")
            }
        }
    }

    fun speak(text: String, speechRate: Float = 1.0f) {
        if (text.isBlank()) return
        if (!isInitialized) {
            pendingSpeech = text to speechRate
            return
        }
        val safeRate = speechRate.coerceIn(0.6f, 1.6f)
        tts?.setSpeechRate(safeRate)
        val utteranceId = "colormate_${System.currentTimeMillis()}"
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        pendingSpeech = null
        tts?.stop()
        _isSpeaking.value = false
    }

    fun shutdown() {
        pendingSpeech = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
        _isSpeaking.value = false
    }
}
