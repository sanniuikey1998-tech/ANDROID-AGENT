package com.example.agents

import com.example.obsidian.model.ObsidianConnectionState
import com.example.obsidian.model.ObsidianNote
import com.example.obsidian.model.ObsidianVaultStats
import com.example.obsidian.vault.ObsidianVaultManager
import kotlinx.coroutines.flow.StateFlow

class ObsidianAgent(
    private val vaultManager: ObsidianVaultManager
) {

    val connectionState: StateFlow<ObsidianConnectionState> = vaultManager.connectionState
    val vaultStats: StateFlow<ObsidianVaultStats> = vaultManager.vaultStats

    fun isObsidianInstalled(): Boolean = vaultManager.isObsidianInstalled()

    fun connectVault() {
        vaultManager.setVaultEnabled(true)
    }

    fun disconnectVault() {
        vaultManager.disconnectVault()
    }

    fun configureCustomPath(path: String) {
        vaultManager.configureCustomVaultPath(path)
    }

    fun configureVaultPath(path: String) {
        vaultManager.configureCustomVaultPath(path)
    }

    suspend fun getAllNotes(): List<ObsidianNote> {
        return vaultManager.listAllNotes()
    }

    suspend fun saveNote(title: String, content: String, relativeCategory: String, tags: List<String> = emptyList()): Boolean {
        val fileName = title.replace(Regex("[^a-zA-Z0-9_\\- ]"), "").trim().replace(" ", "_")
        val path = if (relativeCategory.startsWith("AI Knowledge/")) {
            "$relativeCategory/$fileName.md"
        } else {
            "AI Knowledge/$relativeCategory/$fileName.md"
        }
        val formatted = com.example.obsidian.parser.ObsidianMarkdownParser.formatManualNote(title, content, tags)
        return vaultManager.writeNote(path, formatted)
    }

    suspend fun deleteNote(relativePath: String): Boolean {
        return vaultManager.deleteNote(relativePath)
    }

    suspend fun searchVault(query: String): List<ObsidianNote> {
        return vaultManager.searchNotes(query)
    }

    suspend fun readNote(relativePath: String): ObsidianNote? {
        return vaultManager.readNote(relativePath)
    }

    suspend fun listAllNotes(): List<ObsidianNote> {
        return vaultManager.listAllNotes()
    }

    suspend fun saveNoteDirectly(relativePath: String, content: String): Boolean {
        return vaultManager.writeNote(relativePath, content)
    }

    fun refreshStats() {
        vaultManager.refreshStats()
    }
}
