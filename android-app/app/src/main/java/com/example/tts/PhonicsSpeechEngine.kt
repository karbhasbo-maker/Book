package com.example.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.model.LanguageMode
import com.example.model.PhonicsItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class PhonicsSpeechEngine(
    context: Context,
    private val scope: CoroutineScope
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady

    private val _isHindiSupported = MutableStateFlow(true)
    val isHindiSupported: StateFlow<Boolean> = _isHindiSupported

    private val _activeItemId = MutableStateFlow<String?>(null)
    val activeItemId: StateFlow<String?> = _activeItemId

    private var currentSpeakId: Long = 0L

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val resultEn = tts?.setLanguage(Locale.US)
            val resultHi = tts?.setLanguage(Locale("hi", "IN"))

            _isHindiSupported.value = !(resultHi == TextToSpeech.LANG_MISSING_DATA || resultHi == TextToSpeech.LANG_NOT_SUPPORTED)
            _isReady.value = true

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    // Speech started
                }

                override fun onDone(utteranceId: String?) {
                    scope.launch(Dispatchers.Main) {
                        if (utteranceId?.startsWith("done_") == true) {
                            val id = utteranceId.removePrefix("done_")
                            if (_activeItemId.value == id) {
                                _activeItemId.value = null
                            }
                        }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    scope.launch(Dispatchers.Main) {
                        _activeItemId.value = null
                    }
                }
            })
        } else {
            Log.e("PhonicsTTS", "TextToSpeech Initialization failed")
            _isReady.value = false
        }
    }

    fun speakItem(item: PhonicsItem, mode: LanguageMode) {
        if (tts == null || !_isReady.value) return

        val speakRequestId = ++currentSpeakId
        _activeItemId.value = item.id

        tts?.stop()

        when (mode) {
            LanguageMode.ENGLISH -> {
                tts?.language = Locale.US
                tts?.setSpeechRate(0.85f)
                tts?.setPitch(1.15f)
                val params = android.os.Bundle()
                val utteranceId = "done_${item.id}"
                tts?.speak(item.pronounce, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            }
            LanguageMode.HINDI -> {
                val localeHi = Locale("hi", "IN")
                val res = tts?.setLanguage(localeHi)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.language = Locale.US
                }
                tts?.setSpeechRate(0.85f)
                tts?.setPitch(1.15f)
                val params = android.os.Bundle()
                val utteranceId = "done_${item.id}"
                tts?.speak(item.hi, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            }
            LanguageMode.BOTH -> {
                tts?.language = Locale.US
                tts?.setSpeechRate(0.85f)
                tts?.setPitch(1.15f)

                val paramsEn = android.os.Bundle()
                tts?.speak(item.pronounce, TextToSpeech.QUEUE_FLUSH, paramsEn, "step1_${item.id}")

                val localeHi = Locale("hi", "IN")
                val res = tts?.setLanguage(localeHi)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.language = Locale.US
                }
                val paramsHi = android.os.Bundle()
                val utteranceId = "done_${item.id}"
                tts?.speak(item.hi, TextToSpeech.QUEUE_ADD, paramsHi, utteranceId)
            }
        }
    }

    fun stop() {
        tts?.stop()
        _activeItemId.value = null
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
