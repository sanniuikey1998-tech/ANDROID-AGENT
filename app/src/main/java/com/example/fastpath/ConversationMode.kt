package com.example.fastpath

import com.example.fastpath.model.ClassifiedRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ConversationMode(
    private val fastPathEngine: FastPathEngine,
    private val classifier: RequestClassifier
) {
    private val _isFastModeActive = MutableStateFlow(true)
    val isFastModeActive: StateFlow<Boolean> = _isFastModeActive.asStateFlow()

    private val _lastClassification = MutableStateFlow<ClassifiedRequest?>(null)
    val lastClassification: StateFlow<ClassifiedRequest?> = _lastClassification.asStateFlow()

    fun setFastModeActive(active: Boolean) {
        _isFastModeActive.value = active
    }

    /**
     * Handles an incoming utterance in fast conversational mode.
     * Returns true if handled by Fast Path, false if routed to heavy agent pipeline.
     */
    suspend fun handleUtterance(
        text: String,
        onDirectResponse: suspend (String) -> Unit
    ): Boolean {
        if (!_isFastModeActive.value) return false

        val classification = classifier.classify(text)
        _lastClassification.value = classification

        if (classification.isFastPathEligible) {
            return fastPathEngine.executeFastPath(classification, onDirectResponse)
        }

        return false
    }
}
