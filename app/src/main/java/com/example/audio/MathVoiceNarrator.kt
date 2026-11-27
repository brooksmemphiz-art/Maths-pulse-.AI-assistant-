package com.example.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.curriculum.SolutionStep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import java.util.UUID

private const val TAG = "MathVoiceNarrator"

data class VoiceNarratorState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val activeTag: String? = null,
    val activeStepIndex: Int? = null,
    val speechRate: Float = 1.0f,
    val statusMessage: String? = null
)

class MathVoiceNarrator(context: Context) {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var stepQueue: List<Pair<Int, String>> = emptyList()
    private var queueCursor: Int = 0

    private val _state = MutableStateFlow(VoiceNarratorState())
    val state: StateFlow<VoiceNarratorState> = _state.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val langResult = tts?.setLanguage(Locale.US)
                val supported = langResult != TextToSpeech.LANG_MISSING_DATA &&
                    langResult != TextToSpeech.LANG_NOT_SUPPORTED
                if (supported) {
                    tts?.setSpeechRate(_state.value.speechRate)
                    attachListener()
                    _state.update { it.copy(isReady = true, statusMessage = null) }
                } else {
                    _state.update {
                        it.copy(
                            isReady = false,
                            statusMessage = "English TTS voice data is unavailable on this device."
                        )
                    }
                }
            } else {
                Log.w(TAG, "TextToSpeech init failed with status=$status")
                _state.update {
                    it.copy(
                        isReady = false,
                        statusMessage = "Voice engine unavailable on this device."
                    )
                }
            }
        }
    }

    private fun attachListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _state.update { it.copy(isSpeaking = true) }
            }

            override fun onDone(utteranceId: String?) {
                if (stepQueue.isNotEmpty() && queueCursor + 1 < stepQueue.size) {
                    queueCursor += 1
                    speakNextInQueue()
                } else {
                    stepQueue = emptyList()
                    queueCursor = 0
                    _state.update {
                        it.copy(
                            isSpeaking = false,
                            activeTag = null,
                            activeStepIndex = null
                        )
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                stepQueue = emptyList()
                queueCursor = 0
                _state.update {
                    it.copy(
                        isSpeaking = false,
                        activeTag = null,
                        activeStepIndex = null
                    )
                }
            }
        })
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.75f, 1.5f)
        tts?.setSpeechRate(clamped)
        _state.update { it.copy(speechRate = clamped) }
    }

    fun speakSteps(tag: String, steps: List<SolutionStep>, summary: String? = null) {
        if (!_state.value.isReady) {
            _state.update { it.copy(statusMessage = "Voice engine not ready yet.") }
            return
        }
        stop()
        val items = steps.mapIndexed { idx, step ->
            val spoken = buildString {
                append("Step ${step.stepNumber}: ${step.title}. ")
                append(normalizeMathForSpeech(step.expression))
                append(". ")
                append(normalizeMathForSpeech(step.explanation))
            }
            idx to spoken
        }.toMutableList()

        if (!summary.isNullOrBlank()) {
            items.add((steps.size) to "Key takeaway: ${normalizeMathForSpeech(summary)}")
        }

        stepQueue = items
        queueCursor = 0
        _state.update { it.copy(activeTag = tag, isSpeaking = true) }
        speakNextInQueue()
    }

    fun speakText(tag: String, rawText: String) {
        if (!_state.value.isReady) {
            _state.update { it.copy(statusMessage = "Voice engine not ready yet.") }
            return
        }
        stop()
        val clean = normalizeMathForSpeech(rawText)
        stepQueue = listOf(0 to clean)
        queueCursor = 0
        _state.update { it.copy(activeTag = tag, activeStepIndex = null, isSpeaking = true) }
        speakNextInQueue()
    }

    private fun speakNextInQueue() {
        val current = stepQueue.getOrNull(queueCursor) ?: return
        val stepIndex = current.first
        val phrase = current.second
        _state.update { it.copy(activeStepIndex = stepIndex, isSpeaking = true) }
        val params = Bundle()
        val utteranceId = UUID.randomUUID().toString()
        tts?.speak(phrase, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    fun stop() {
        stepQueue = emptyList()
        queueCursor = 0
        tts?.stop()
        _state.update {
            it.copy(
                isSpeaking = false,
                activeTag = null,
                activeStepIndex = null
            )
        }
    }

    fun shutdown() {
        stop()
        tts?.shutdown()
        tts = null
    }

    companion object {
        fun normalizeMathForSpeech(text: String): String {
            return text
                .replace("²", " squared ")
                .replace("³", " cubed ")
                .replace("√", " square root of ")
                .replace("∫", " integral of ")
                .replace("∑", " sum of ")
                .replace("π", " pi ")
                .replace("θ", " theta ")
                .replace("λ", " lambda ")
                .replace("μ", " mu ")
                .replace("σ", " sigma ")
                .replace("Δ", " delta ")
                .replace("±", " plus or minus ")
                .replace("×", " times ")
                .replace("·", " times ")
                .replace("÷", " divided by ")
                .replace("≠", " not equal to ")
                .replace("≤", " less than or equal to ")
                .replace("≥", " greater than or equal to ")
                .replace("≈", " approximately equals ")
                .replace("≡", " congruent to ")
                .replace("⇒", " implies ")
                .replace("→", " approaches ")
                .replace("⇔", " if and only if ")
                .replace("°", " degrees ")
                .replace("*", "")
                .replace("#", "")
                .replace("`", "")
                .replace(Regex("\\s+"), " ")
                .trim()
        }
    }
}
