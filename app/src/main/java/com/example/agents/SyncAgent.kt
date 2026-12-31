package com.example.agents

import com.example.obsidian.model.ObsidianSyncResult
import com.example.obsidian.sync.ObsidianSyncEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SyncAgent(
    private val syncEngine: ObsidianSyncEngine,
    private val scope: CoroutineScope
) {

    private val _lastSyncResult = MutableStateFlow<ObsidianSyncResult?>(null)
    val lastSyncResult: StateFlow<ObsidianSyncResult?> = _lastSyncResult.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    suspend fun syncNow(): ObsidianSyncResult {
        if (!_isSyncing.compareAndSet(expect = false, update = true)) {
            return _lastSyncResult.value ?: ObsidianSyncResult(isSuccess = false, errorMessage = "Sync already in progress")
        }
        return try {
            val result = syncEngine.performFullSync()
            _lastSyncResult.value = result
            result
        } finally {
            _isSyncing.value = false
        }
    }

    fun triggerBackgroundSync() {
        if (_isSyncing.value) return
        scope.launch(Dispatchers.IO) {
            syncNow()
        }
    }
}
