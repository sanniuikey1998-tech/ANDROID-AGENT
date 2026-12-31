package com.example.obsidian.model

import java.util.UUID

enum class ObsidianConnectionState(val displayName: String) {
    OBSIDIAN_NOT_INSTALLED("Obsidian Not Installed"),
    OBSIDIAN_INSTALLED("Obsidian Installed"),
    VAULT_NOT_CONFIGURED("Vault Not Configured"),
    VAULT_CONFIGURED("Vault Configured"),
    VAULT_CONNECTED("Vault Connected"),
    VAULT_PERMISSION_REQUIRED("Permission Required"),
    CONNECTION_ERROR("Connection Error"),
    SYNCING("Syncing With Vault"),
    SYNCED("Synchronized")
}

data class ObsidianFrontmatter(
    val id: String = UUID.randomUUID().toString(),
    val type: String = "memory", // memory, skill, knowledge, research, link, routine, project
    val category: String? = null,
    val importance: Float = 0.5f,
    val confidence: Float = 1.0f,
    val created: String? = null,
    val updated: String? = null,
    val source: String? = "conversation",
    val tags: List<String> = emptyList(),
    val status: String? = null, // verified, candidate, archived
    val version: Int = 1,
    val urls: List<String> = emptyList(),
    val related: List<String> = emptyList(),
    val customFields: Map<String, String> = emptyMap()
)

data class ObsidianNote(
    val relativePath: String,
    val title: String,
    val frontmatter: ObsidianFrontmatter,
    val body: String,
    val rawContent: String,
    val lastModified: Long = System.currentTimeMillis(),
    val fileHash: String = "",
    val wikilinks: List<String> = emptyList(),
    val tags: List<String> = emptyList()
)

data class ObsidianVaultStats(
    val totalNotes: Int = 0,
    val memoryNotes: Int = 0,
    val knowledgeNotes: Int = 0,
    val skillNotes: Int = 0,
    val linkNotes: Int = 0,
    val researchNotes: Int = 0,
    val lastSyncTime: Long? = null,
    val vaultName: String = "AI Knowledge",
    val vaultPath: String = "",
    val isConnected: Boolean = false
)

data class ObsidianSyncResult(
    val exportedCount: Int = 0,
    val importedCount: Int = 0,
    val conflictsCount: Int = 0,
    val isSuccess: Boolean = true,
    val errorMessage: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class SyncConflict(
    val notePath: String,
    val localTimestamp: Long,
    val remoteTimestamp: Long,
    val localContent: String,
    val remoteContent: String,
    val resolution: ConflictResolutionStrategy = ConflictResolutionStrategy.KEEP_NEWEST
)

enum class ConflictResolutionStrategy {
    KEEP_LOCAL,
    KEEP_REMOTE,
    KEEP_NEWEST,
    MERGE,
    ASK_USER
}
