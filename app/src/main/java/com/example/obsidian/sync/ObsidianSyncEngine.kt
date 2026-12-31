package com.example.obsidian.sync

import android.util.Log
import com.example.data.repository.AgentRepository
import com.example.learning.SkillRegistry
import com.example.memory.MemoryManager
import com.example.memory.model.Memory
import com.example.memory.model.MemoryType
import com.example.obsidian.model.ConflictResolutionStrategy
import com.example.obsidian.model.ObsidianConnectionState
import com.example.obsidian.model.ObsidianSyncResult
import com.example.obsidian.model.SyncConflict
import com.example.obsidian.parser.ObsidianMarkdownParser
import com.example.obsidian.vault.ObsidianVaultManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

class ObsidianSyncEngine(
    private val vaultManager: ObsidianVaultManager,
    private val memoryManager: MemoryManager,
    private val repository: AgentRepository,
    private val skillRegistry: SkillRegistry
) {
    companion object {
        private const val TAG = "ObsidianSyncEngine"
    }

    private val noteHashCache = ConcurrentHashMap<String, String>()
    private val pendingLocalSyncQueue = ConcurrentHashMap<String, Memory>()

    suspend fun performFullSync(): ObsidianSyncResult = withContext(Dispatchers.IO) {
        val currentState = vaultManager.connectionState.value
        if (currentState == ObsidianConnectionState.VAULT_NOT_CONFIGURED) {
            return@withContext ObsidianSyncResult(
                isSuccess = false,
                errorMessage = "Vault is not configured"
            )
        }

        vaultManager.setConnectionState(ObsidianConnectionState.SYNCING)
        Log.i(TAG, "Starting bidirectional incremental sync with Obsidian vault...")

        var exportedCount = 0
        var importedCount = 0
        var conflictsCount = 0
        val errors = mutableListOf<String>()

        try {
            // 1. Export local memories to Obsidian
            val localMemories = memoryManager.getAllMemories()
            for (mem in localMemories) {
                val exported = exportMemoryToObsidian(mem)
                if (exported) exportedCount++
            }

            // 2. Export local skills to Obsidian
            val localSkills = skillRegistry.getAllSkills()
            for (skill in localSkills) {
                val exported = exportSkillToObsidian(skill)
                if (exported) exportedCount++
            }

            // 3. Export local routines to Obsidian
            val localRoutines = repository.getEnabledRoutines()
            for (routine in localRoutines) {
                val path = "AI Knowledge/08_Routines/${sanitizeFileName(routine.name)}.md"
                val content = ObsidianMarkdownParser.formatRoutineNote(routine)
                if (writeIfChanged(path, content)) exportedCount++
            }

            // 4. Import modified / new notes from Obsidian into local DB
            val vaultNotes = vaultManager.listAllNotes()
            for (note in vaultNotes) {
                if (note.relativePath.contains("99_System")) continue // Skip internal index files

                val prevHash = noteHashCache[note.relativePath]
                if (prevHash != note.fileHash) {
                    // Note was created or edited in Obsidian
                    val localMatch = localMemories.firstOrNull { it.id == note.frontmatter.id }
                    if (localMatch != null && localMatch.updatedAt > note.lastModified) {
                        // Conflict: preserve remote Obsidian edit as a conflict copy so no edits are lost
                        conflictsCount++
                        val conflictPath = note.relativePath.removeSuffix(".md") + "_conflict_${System.currentTimeMillis()}.md"
                        vaultManager.writeNote(conflictPath, note.rawContent)
                        noteHashCache[note.relativePath] = note.fileHash
                        Log.w(TAG, "Sync Conflict on ${note.relativePath}: preserved conflict copy at $conflictPath")
                    } else {
                        val importedMem = ObsidianMarkdownParser.noteToMemory(note)
                        memoryManager.remember(importedMem)
                        noteHashCache[note.relativePath] = note.fileHash
                        importedCount++
                    }
                }
            }

            // 5. Update Central AI Memory Index
            updateAiMemoryIndex(localMemories.map { it.title }, localSkills.map { it.name })

            vaultManager.updateLastSyncTimestamp()
            vaultManager.setConnectionState(ObsidianConnectionState.SYNCED)

            repository.log(
                level = "INFO",
                title = "Obsidian Sync Complete",
                message = "Exported: $exportedCount, Imported: $importedCount, Conflicts: $conflictsCount"
            )

            ObsidianSyncResult(
                exportedCount = exportedCount,
                importedCount = importedCount,
                conflictsCount = conflictsCount,
                isSuccess = true,
                timestamp = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error during Obsidian sync", e)
            vaultManager.setConnectionState(ObsidianConnectionState.CONNECTION_ERROR)
            repository.log("ERROR", "Obsidian Sync Failed", e.message ?: "Unknown error")
            ObsidianSyncResult(
                exportedCount = exportedCount,
                importedCount = importedCount,
                conflictsCount = conflictsCount,
                isSuccess = false,
                errorMessage = e.message
            )
        }
    }

    suspend fun exportMemoryToObsidian(memory: Memory): Boolean {
        val subDir = when (memory.type) {
            MemoryType.PROJECT -> "02_Projects"
            MemoryType.PREFERENCE -> "01_Memory/Preferences"
            MemoryType.DECISION -> "01_Memory/Decisions"
            MemoryType.LINK -> "06_Links"
            MemoryType.CONVERSATION -> "01_Memory/Conversations"
            else -> "01_Memory/Important_Facts"
        }

        val fileName = sanitizeFileName(memory.title)
        val relativePath = "AI Knowledge/$subDir/$fileName.md"

        val relationships = memoryManager.getRelationships(memory.id)
        val relatedIds = relationships.map { it.targetId }
        val allLocal = memoryManager.getAllMemories()
        val relatedTitles = allLocal.filter { relatedIds.contains(it.id) }.map { it.title }

        val markdown = ObsidianMarkdownParser.formatMemoryNote(memory, relatedTitles)
        return writeIfChanged(relativePath, markdown)
    }

    suspend fun exportSkillToObsidian(skill: com.example.learning.model.Skill): Boolean {
        val fileName = sanitizeFileName(skill.name)
        val relativePath = "AI Knowledge/04_Skills/$fileName.md"
        val markdown = ObsidianMarkdownParser.formatSkillNote(skill)
        return writeIfChanged(relativePath, markdown)
    }

    private suspend fun writeIfChanged(relativePath: String, content: String): Boolean {
        val hash = ObsidianMarkdownParser.calculateSha256(content)
        val existingHash = noteHashCache[relativePath]

        if (existingHash == hash) {
            return false // Already in sync
        }

        val success = vaultManager.writeNote(relativePath, content)
        if (success) {
            noteHashCache[relativePath] = hash
        }
        return success
    }

    private suspend fun updateAiMemoryIndex(memoryTitles: List<String>, skillTitles: List<String>) {
        val indexContent = buildString {
            appendLine("---")
            appendLine("type: index")
            appendLine("title: \"AI Memory Index\"")
            appendLine("updated: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(java.util.Date())}")
            appendLine("tags:")
            appendLine("  - ai_index")
            appendLine("  - system")
            appendLine("---")
            appendLine()
            appendLine("# AI Memory & Knowledge Index")
            appendLine()
            appendLine("Master navigation index for all on-device AI memories, autonomous skills, and research notes.")
            appendLine()
            appendLine("## 🧠 Active Memories (${memoryTitles.size})")
            if (memoryTitles.isEmpty()) {
                appendLine("- *No memories recorded yet.*")
            } else {
                memoryTitles.take(25).forEach { title ->
                    appendLine("- [[$title]]")
                }
            }
            appendLine()
            appendLine("## ⚡ Reusable Skills (${skillTitles.size})")
            if (skillTitles.isEmpty()) {
                appendLine("- *No skills synthesized yet.*")
            } else {
                skillTitles.forEach { name ->
                    appendLine("- [[$name]]")
                }
            }
            appendLine()
            appendLine("## 🔍 Quick Links")
            appendLine("- [[01_Memory/Important_Facts|Important Facts]]")
            appendLine("- [[02_Projects|Projects]]")
            appendLine("- [[04_Skills|Skills Registry]]")
            appendLine("- [[06_Links|Saved URLs]]")
            appendLine("- [[08_Routines|Automated Routines]]")
        }

        vaultManager.writeNote("AI Knowledge/99_System/AI Memory Index.md", indexContent)
    }

    private fun sanitizeFileName(name: String): String {
        return name.replace(Regex("""[\\/:*?"<>|]"""), "_").trim().take(60).ifEmpty { "untitled_note" }
    }
}
