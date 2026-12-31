package com.example.errorboundary

import com.example.errorboundary.model.ErrorSeverity

object FriendlyErrorTranslator {

    /**
     * Translates raw technical errors and stack trace summaries into warm,
     * polite, user-friendly responses.
     */
    fun translateToFriendlyMessage(
        rawError: Throwable?,
        fallbackContext: String = ""
    ): String {
        if (rawError == null) {
            return "I couldn't complete that right now. I'm ready for your next request."
        }

        val msg = rawError.message ?: rawError.javaClass.simpleName
        val lower = msg.lowercase()

        return when {
            lower.contains("429") || lower.contains("resource_exhausted") || lower.contains("rate limit") ->
                "That AI service is temporarily busy. I'll switch to another available assistant."

            lower.contains("504") || lower.contains("timeoutexception") || lower.contains("timed out") || lower.contains("sockettimeout") ->
                "The server took a little too long to respond. I'm checking with a faster backup."

            lower.contains("500") || lower.contains("502") || lower.contains("503") || lower.contains("internal server error") ->
                "The primary cloud service had a brief hiccup. I'm switching over to local processing."

            lower.contains("401") || lower.contains("403") || lower.contains("unauthenticated") || lower.contains("permission_denied") ->
                "We need to refresh your security credentials. I will guide you when you're ready."

            lower.contains("econnreset") || lower.contains("connection refused") || lower.contains("no address associated") || lower.contains("unknownhost") ->
                "Your internet connection seems to be fluctuating. I'm using an offline cached answer for now."

            lower.contains("nullpointerexception") || lower.contains("json parse") || lower.contains("illegalstate") ->
                "I encountered a slight glitch processing the details, but I have recovered and am ready to proceed."

            lower.contains("modelnotfound") || lower.contains("model not found") ->
                "The requested model is taking a break. I've switched to a reliable fallback."

            else ->
                if (fallbackContext.isNotBlank()) {
                    "I couldn't complete $fallbackContext right now, but everything is back on track."
                } else {
                    "I couldn't complete that right now. The AI services aren't available, but I'm ready to try again."
                }
        }
    }

    /**
     * Determines whether an error should be presented to the user based on Policy:
     * SHOW_USER_ERROR = FALSE for recoverable internal errors
     * SHOW_USER_ERROR = TRUE only when user action, permissions, or security auth is required
     */
    fun shouldShowUserError(severity: ErrorSeverity, requiresUserAction: Boolean): Boolean {
        if (requiresUserAction) return true
        return when (severity) {
            ErrorSeverity.INFO -> false
            ErrorSeverity.WARNING -> false
            ErrorSeverity.RECOVERABLE -> false
            ErrorSeverity.TASK_FAILURE -> true
            ErrorSeverity.CRITICAL -> true
        }
    }
}
