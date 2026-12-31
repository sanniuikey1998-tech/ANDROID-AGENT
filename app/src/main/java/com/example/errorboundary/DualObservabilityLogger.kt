package com.example.errorboundary

import android.util.Log
import com.example.errorboundary.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.PrintWriter
import java.io.StringWriter
import java.util.UUID

class DualObservabilityLogger {

    private val _userLogs = MutableStateFlow<List<UserLogEntry>>(emptyList())
    val userLogs: StateFlow<List<UserLogEntry>> = _userLogs.asStateFlow()

    private val _developerLogs = MutableStateFlow<List<DeveloperDiagnosticLogEntry>>(emptyList())
    val developerLogs: StateFlow<List<DeveloperDiagnosticLogEntry>> = _developerLogs.asStateFlow()

    init {
        logUserEvent("Assistant online and ready.", category = "System")
        logDeveloperEvent(
            domain = SubsystemDomain.UI,
            technicalError = "Observability engine initialized successfully",
            severity = ErrorSeverity.INFO,
            recoveryAttempted = "None (Nominal startup)"
        )
    }

    /**
     * Records clean, human-friendly events for normal users.
     */
    fun logUserEvent(
        message: String,
        isActionItem: Boolean = false,
        category: String = "General"
    ) {
        val entry = UserLogEntry(
            id = UUID.randomUUID().toString().take(8),
            message = message,
            isActionItem = isActionItem,
            category = category
        )
        _userLogs.update { (it + entry).takeLast(100) }
        Log.i("USER_LOG", "[${entry.category}] ${entry.message}")
    }

    /**
     * Records detailed technical diagnostics with full stack traces, latency,
     * and subsystem domain for developers/AI self-healing.
     */
    fun logDeveloperEvent(
        domain: SubsystemDomain,
        technicalError: String,
        severity: ErrorSeverity,
        throwable: Throwable? = null,
        recoveryAttempted: String = "Auto-fallback",
        wasSilentRecovery: Boolean = true,
        latencyMs: Long = 0L
    ) {
        val stackTrace = if (throwable != null) {
            val sw = StringWriter()
            throwable.printStackTrace(PrintWriter(sw))
            sw.toString().take(400)
        } else {
            ""
        }

        val entry = DeveloperDiagnosticLogEntry(
            id = UUID.randomUUID().toString().take(8),
            domain = domain,
            technicalError = technicalError,
            stackTrace = stackTrace,
            severity = severity,
            recoveryAttempted = recoveryAttempted,
            wasSilentRecovery = wasSilentRecovery,
            latencyMs = latencyMs
        )

        _developerLogs.update { (it + entry).takeLast(150) }
        Log.d("DEV_DIAG_LOG", "[${domain.name}] ($severity) $technicalError | Recovery: $recoveryAttempted")
    }

    fun clearUserLogs() {
        _userLogs.value = emptyList()
    }

    fun clearDeveloperLogs() {
        _developerLogs.value = emptyList()
    }
}
