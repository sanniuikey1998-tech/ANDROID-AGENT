package com.example.voice

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.language.SupportedLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

class TextToSpeechManager(
    private val context: Context,
    private val onTtsStarted: ((String) -> Unit)? = null,
    private val onTtsFinished: ((String, Boolean) -> Unit)? = null
) {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var focusRequest: AudioFocusRequest? = null
    private val pendingDoneActions = ConcurrentHashMap<String, () -> Unit>()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _currentTTSLanguage = MutableStateFlow("en")
    val currentTTSLanguage: StateFlow<String> = _currentTTSLanguage.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                tts?.language = Locale.US
                tts?.setSpeechRate(1.0f)
                tts?.setPitch(1.0f)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        val id = utteranceId ?: ""
                        Log.d(TAG, "VOICE_DEBUG: TTS_STARTED utteranceId=$id")
                        _isSpeaking.value = true
                        onTtsStarted?.invoke(id)
                    }

                    override fun onDone(utteranceId: String?) {
                        val id = utteranceId ?: ""
                        Log.d(TAG, "VOICE_DEBUG: TTS_FINISHED utteranceId=$id")
                        _isSpeaking.value = false
                        releaseAudioFocus()
                        pendingDoneActions.remove(id)?.invoke()
                        onTtsFinished?.invoke(id, true)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        val id = utteranceId ?: ""
                        Log.w(TAG, "VOICE_DEBUG: TTS_ERROR utteranceId=$id")
                        _isSpeaking.value = false
                        releaseAudioFocus()
                        pendingDoneActions.remove(id)?.invoke()
                        onTtsFinished?.invoke(id, false)
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        val id = utteranceId ?: ""
                        Log.w(TAG, "VOICE_DEBUG: TTS_ERROR utteranceId=$id errorCode=$errorCode")
                        _isSpeaking.value = false
                        releaseAudioFocus()
                        pendingDoneActions.remove(id)?.invoke()
                        onTtsFinished?.invoke(id, false)
                    }
                })
                Log.i(TAG, "VOICE_DEBUG: TTS_INITIALIZED successfully")
            } else {
                Log.e(TAG, "VOICE_DEBUG: TTS_INIT_FAILED status=$status")
            }
        }
    }

    private fun requestAudioFocus() {
        try {
            releaseAudioFocus()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val playbackAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()

                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(playbackAttributes)
                    .setAcceptsDelayedFocusGain(true)
                    .setOnAudioFocusChangeListener { focusChange ->
                        Log.d(TAG, "VOICE_DEBUG: Audio focus changed: $focusChange")
                    }
                    .build()
                focusRequest = req
                audioManager?.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                audioManager?.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error requesting audio focus", e)
        }
    }

    private fun releaseAudioFocus() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { audioManager?.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                audioManager?.abandonAudioFocus(null)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error releasing audio focus", e)
        }
    }

    /**
     * Synthesize speech using detected language with fallback hierarchy.
     * Detected Language -> Available TTS Voice -> Preferred Fallback -> Safe Output.
     */
    fun speak(text: String, languageCode: String = "en", onDoneAction: (() -> Unit)? = null) {
        if (!isInitialized || text.isBlank()) {
            onDoneAction?.invoke()
            return
        }
        try {
            val supported = SupportedLanguage.fromCode(languageCode)
            val selectedLocale = resolveBestLocale(supported)
            tts?.language = selectedLocale
            _currentTTSLanguage.value = supported.code

            requestAudioFocus()
            val utteranceId = "agent_utterance_${System.currentTimeMillis()}"
            if (onDoneAction != null) {
                pendingDoneActions[utteranceId] = onDoneAction
            }
            Log.d(TAG, "VOICE_DEBUG: TTS_SPEAKING text=\"${text.take(40)}...\" language=${supported.code} locale=$selectedLocale id=$utteranceId")
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        } catch (e: Exception) {
            Log.e(TAG, "VOICE_DEBUG: Error during TTS speak", e)
            releaseAudioFocus()
            _isSpeaking.value = false
            onDoneAction?.invoke()
            onTtsFinished?.invoke("error_fallback", false)
        }
    }

    private fun resolveBestLocale(language: SupportedLanguage): Locale {
        val engine = tts ?: return language.primaryLocale

        val primaryStatus = engine.isLanguageAvailable(language.primaryLocale)
        if (primaryStatus >= TextToSpeech.LANG_AVAILABLE) {
            return language.primaryLocale
        }

        for (fallback in language.fallbackLocales) {
            val status = engine.isLanguageAvailable(fallback)
            if (status >= TextToSpeech.LANG_AVAILABLE) {
                Log.i(TAG, "VOICE_DEBUG: TTS falling back from ${language.primaryLocale} to $fallback")
                return fallback
            }
        }

        return Locale.US
    }

    fun setSpeed(rate: Float) {
        tts?.setSpeechRate(rate.coerceIn(0.5f, 2.0f))
    }

    fun setSpeechRate(rate: Float) = setSpeed(rate)

    fun stop() {
        Log.d(TAG, "VOICE_DEBUG: TTS_STOPPED")
        tts?.stop()
        _isSpeaking.value = false
        releaseAudioFocus()
    }

    fun shutdown() {
        try {
            stop()
            tts?.shutdown()
            tts = null
        } catch (e: Exception) {
            Log.e(TAG, "Error shutting down TTS", e)
        }
    }

    companion object {
        private const val TAG = "TextToSpeechMgr"
    }
}
