package com.example.errorboundary

import com.example.errorboundary.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ErrorBoundary(
    private val observabilityLogger: DualObservabilityLogger
) {
    private val _domainStates = MutableStateFlow<Map<SubsystemDomain, SubsystemHealthState>>(
        SubsystemDomain.values().associateWith { SubsystemHealthState(it, SubsystemStatus.ONLINE) }
    )
    val domainStates: StateFlow<Map<SubsystemDomain, SubsystemHealthState>> = _domainStates.asStateFlow()

    /**
     * Executes an operation inside an isolated Subsystem Error Boundary.
     * Prevents failures from cascading across the system, attempts fallback,
     * updates subsystem health, and logs silently to developer diagnostics.
     */
    suspend fun <T> runIsolated(
        domain: SubsystemDomain,
        operationName: String,
        fallbackAction: (suspend (Throwable) -> T)? = null,
        defaultOnFailure: T? = null,
        block: suspend () -> T
    ): T {
        val startTime = System.currentTimeMillis()
        return try {
            val result = block()
            // Mark domain healthy on successful execution
            markDomainHealthy(domain)
            result
        } catch (e: Throwable) {
            if (e is CancellationException) throw e
            val duration = System.currentTimeMillis() - startTime
            val friendlyMsg = FriendlyErrorTranslator.translateToFriendlyMessage(e, operationName)

            // Record technical error in Developer Diagnostic Log
            observabilityLogger.logDeveloperEvent(
                domain = domain,
                technicalError = "Error in $operationName: ${e.message ?: e.javaClass.simpleName}",
                severity = ErrorSeverity.RECOVERABLE,
                throwable = e,
                recoveryAttempted = if (fallbackAction != null) "Invoked domain fallback" else "Safe default returned",
                wasSilentRecovery = true,
                latencyMs = duration
            )

            // Mark partial degradation on domain
            markDomainDegraded(domain, e.message ?: e.javaClass.simpleName)

            // Execute isolated domain fallback if provided
            if (fallbackAction != null) {
                try {
                    fallbackAction(e)
                } catch (fallbackError: Throwable) {
                    observabilityLogger.logDeveloperEvent(
                        domain = domain,
                        technicalError = "Fallback failed in $operationName: ${fallbackError.message}",
                        severity = ErrorSeverity.WARNING,
                        throwable = fallbackError,
                        recoveryAttempted = "Default null/safe value",
                        wasSilentRecovery = true
                    )
                    defaultOnFailure ?: throw fallbackError
                }
            } else if (defaultOnFailure != null) {
                defaultOnFailure
            } else {
                throw e
            }
        }
    }

    private fun markDomainHealthy(domain: SubsystemDomain) {
        _domainStates.update { states ->
            val current = states[domain] ?: SubsystemHealthState(domain)
            if (current.status != SubsystemStatus.ONLINE || current.consecutiveFailures > 0) {
                val updated = current.copy(
                    status = SubsystemStatus.ONLINE,
                    lastError = null,
                    consecutiveFailures = 0
                )
                states + (domain to updated)
            } else {
                states
            }
        }
    }

    private fun markDomainDegraded(domain: SubsystemDomain, error: String) {
        _domainStates.update { states ->
            val current = states[domain] ?: SubsystemHealthState(domain)
            val failures = current.consecutiveFailures + 1
            val newStatus = if (failures >= 3) SubsystemStatus.OFFLINE else SubsystemStatus.DEGRADED

            val updated = current.copy(
                status = newStatus,
                lastError = error,
                lastRecoveryTime = System.currentTimeMillis(),
                consecutiveFailures = failures
            )
            states + (domain to updated)
        }
    }

    fun isDomainOperational(domain: SubsystemDomain): Boolean {
        val state = _domainStates.value[domain]
        return state == null || state.status != SubsystemStatus.OFFLINE
    }
}
