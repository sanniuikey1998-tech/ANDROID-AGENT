package com.example.security

object SensitiveDataFilter {

    private val creditCardRegex = Regex("""\b(?:\d[ -]*?){13,16}\b""")
    private val ssnRegex = Regex("""\b\d{3}-\d{2}-\d{4}\b""")
    private val passwordFieldRegex = Regex("""(?i)(password|pin|cvv|otp|secret)[:=]\s*(\S+)""")

    fun redactText(input: String): String {
        var result = input
        result = creditCardRegex.replace(result, "[REDACTED_CARD]")
        result = ssnRegex.replace(result, "[REDACTED_SSN]")
        result = passwordFieldRegex.replace(result, "$1: [REDACTED_SECRET]")
        return result
    }

    fun maskIfSensitive(input: String): String = redactText(input)
}
