package com.example.obsidian.vault

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import com.example.obsidian.model.ObsidianConnectionState
import com.example.obsidian.model.ObsidianNote
import com.example.obsidian.model.ObsidianVaultStats
import com.example.obsidian.parser.ObsidianMarkdownParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ObsidianVaultManager(
    private val context: Context
) {
    companion object {
        private const val TAG = "ObsidianVaultManager"
        const val OBSIDIAN_PACKAGE = "md.obsidian"
        const val PREFS_NAME = "obsidian_vault_prefs"
        const val KEY_VAULT_URI = "vault_uri"
        const val KEY_VAULT_PATH = "vault_path"
        const val KEY_VAULT_ENABLED = "vault_enabled"
        const val KEY_LAST_SYNC = "last_sync_timestamp"

        val VAULT_DIRECTORIES = listOf(
            "AI Knowledge/00_Inbox",
            "AI Knowledge/01_Memory/Conversations",
            "AI Knowledge/01_Memory/Preferences",
            "AI Knowledge/01_Memory/Important_Facts",
            "AI Knowledge/01_Memory/Decisions",
            "AI Knowledge/02_Projects",
            "AI Knowledge/03_Knowledge",
            "AI Knowledge/04_Skills",
            "AI Knowledge/05_Research",
            "AI Knowledge/06_Links",
            "AI Knowledge/07_Tasks",
            "AI Knowledge/08_Routines",
            "AI Knowledge/09_Sources",
            "AI Knowledge/99_System"
        )
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _connectionState = MutableStateFlow(ObsidianConnectionState.VAULT_NOT_CONFIGURED)
    val connectionState: StateFlow<ObsidianConnectionState> = _connectionState.asStateFlow()

    private val _vaultStats = MutableStateFlow(ObsidianVaultStats())
    val vaultStats: StateFlow<ObsidianVaultStats> = _vaultStats.asStateFlow()

    private var rootVaultDir: File? = null
    private var rootTreeUri: Uri? = null

    init {
        checkInstallationAndInitialize()
    }

    fun isObsidianInstalled(): Boolean {
        return try {
            context.packageManager.getPackageInfo(OBSIDIAN_PACKAGE, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Initializes the default local vault directory or loads saved vault config.
     */
    fun checkInstallationAndInitialize() {
        val installed = isObsidianInstalled()
        val customPath = prefs.getString(KEY_VAULT_PATH, null)
        val customUriStr = prefs.getString(KEY_VAULT_URI, null)
        val isEnabled = prefs.getBoolean(KEY_VAULT_ENABLED, true)

        rootTreeUri = customUriStr?.let { runCatching { Uri.parse(it) }.getOrNull() }

        val vaultDir = if (customPath != null) {
            File(customPath)
        } else {
            // Default isolated internal/external storage vault for zero-friction local-first operation
            val extDir = context.getExternalFilesDir(null)
            if (extDir != null) {
                File(extDir, "Obsidian_Vault")
            } else {
                File(context.filesDir, "Obsidian_Vault")
            }
        }

        rootVaultDir = vaultDir
        if (rootTreeUri == null && !vaultDir.exists()) {
            vaultDir.mkdirs()
        }

        if (!isEnabled) {
            _connectionState.value = ObsidianConnectionState.VAULT_NOT_CONFIGURED
            _vaultStats.value = _vaultStats.value.copy(isConnected = false)
            return
        }

        try {
            ensureVaultStructure()
            _connectionState.value = if (installed) {
                ObsidianConnectionState.VAULT_CONNECTED
            } else {
                ObsidianConnectionState.VAULT_CONNECTED
            }
            refreshStats()
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing vault structure", e)
            _connectionState.value = ObsidianConnectionState.CONNECTION_ERROR
        }
    }

    fun setVaultEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VAULT_ENABLED, enabled).apply()
        checkInstallationAndInitialize()
    }

    fun configureCustomVaultPath(path: String) {
        prefs.edit().remove(KEY_VAULT_URI).putString(KEY_VAULT_PATH, path).putBoolean(KEY_VAULT_ENABLED, true).apply()
        checkInstallationAndInitialize()
    }

    fun configureCustomVaultUri(uri: Uri) {
        try {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        } catch (e: Exception) {
            Log.w(TAG, "Could not take persistable URI permission: ${e.message}")
        }
        prefs.edit().putString(KEY_VAULT_URI, uri.toString()).putBoolean(KEY_VAULT_ENABLED, true).apply()
        checkInstallationAndInitialize()
    }

    fun disconnectVault() {
        prefs.edit().putBoolean(KEY_VAULT_ENABLED, false).apply()
        _connectionState.value = ObsidianConnectionState.VAULT_NOT_CONFIGURED
        _vaultStats.value = ObsidianVaultStats(isConnected = false)
        Log.i(TAG, "Disconnected Obsidian vault")
    }

    /**
     * Initializes the standard AI Knowledge structure without touching any existing user files.
     */
    fun ensureVaultStructure() {
        val treeUri = rootTreeUri
        if (treeUri != null) {
            for (subDir in VAULT_DIRECTORIES) {
                ensureSafDirectory(treeUri, subDir)
            }
            return
        }
        val root = rootVaultDir ?: return
        for (subDir in VAULT_DIRECTORIES) {
            val dir = File(root, subDir)
            if (!dir.exists()) {
                dir.mkdirs()
            }
        }
        createInitialIndexIfMissing()
    }

    private fun createInitialIndexIfMissing() {
        val root = rootVaultDir ?: return
        val indexFile = File(root, "AI Knowledge/99_System/AI Memory Index.md")
        if (!indexFile.exists()) {
            val initialIndex = buildString {
                appendLine("---")
                appendLine("type: index")
                appendLine("title: \"AI Memory Index\"")
                appendLine("created: ${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}")
                appendLine("tags:")
                appendLine("  - ai_index")
                appendLine("  - system")
                appendLine("---")
                appendLine()
                appendLine("# AI Memory & Knowledge Index")
                appendLine()
                appendLine("Central knowledge index for Android Autonomous AI Agent.")
                appendLine()
                appendLine("## 🗂️ Core Categories")
                appendLine("- [[01_Memory/Important_Facts|Important Facts]]")
                appendLine("- [[02_Projects|Projects]]")
                appendLine("- [[03_Knowledge|Knowledge Base]]")
                appendLine("- [[04_Skills|Autonomous Skills]]")
                appendLine("- [[05_Research|Web Research]]")
                appendLine("- [[06_Links|Saved Links]]")
                appendLine("- [[08_Routines|Automated Routines]]")
                appendLine()
                appendLine("## 🔗 Key Knowledge Nodes")
                appendLine("- [[Android Autonomous Assistant]]")
                appendLine("- [[Gemini AI]]")
                appendLine("- [[Voice Control]]")
                appendLine("- [[Android Automation]]")
            }
            indexFile.parentFile?.mkdirs()
            indexFile.writeText(initialIndex, Charsets.UTF_8)
        }
    }

    suspend fun writeNote(relativePath: String, content: String): Boolean = withContext(Dispatchers.IO) {
        val treeUri = rootTreeUri
        if (treeUri != null) {
            return@withContext writeSafNote(treeUri, relativePath, content)
        }
        val root = rootVaultDir ?: return@withContext false
        try {
            val file = File(root, relativePath)
            file.parentFile?.mkdirs()
            file.writeText(content, Charsets.UTF_8)
            Log.d(TAG, "Successfully wrote Obsidian note: $relativePath")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed writing note $relativePath", e)
            false
        }
    }

    suspend fun readNote(relativePath: String): ObsidianNote? = withContext(Dispatchers.IO) {
        val treeUri = rootTreeUri
        if (treeUri != null) {
            return@withContext readSafNote(treeUri, relativePath)
        }
        val root = rootVaultDir ?: return@withContext null
        try {
            val file = File(root, relativePath)
            if (!file.exists() || !file.isFile) return@withContext null
            val content = file.readText(Charsets.UTF_8)
            ObsidianMarkdownParser.parseNote(relativePath, content, file.lastModified())
        } catch (e: Exception) {
            Log.e(TAG, "Failed reading note $relativePath", e)
            null
        }
    }

    suspend fun listAllNotes(): List<ObsidianNote> = withContext(Dispatchers.IO) {
        val treeUri = rootTreeUri
        if (treeUri != null) {
            return@withContext listSafNotes(treeUri)
        }
        val root = rootVaultDir ?: return@withContext emptyList()
        val aiKnowledgeDir = File(root, "AI Knowledge")
        if (!aiKnowledgeDir.exists()) return@withContext emptyList()

        val results = mutableListOf<ObsidianNote>()
        aiKnowledgeDir.walkTopDown().filter { it.isFile && it.extension.lowercase(Locale.ROOT) == "md" }.forEach { file ->
            try {
                val relPath = file.relativeTo(root).path
                val content = file.readText(Charsets.UTF_8)
                results.add(ObsidianMarkdownParser.parseNote(relPath, content, file.lastModified()))
            } catch (e: Exception) {
                Log.w(TAG, "Could not parse note: ${file.name}", e)
            }
        }
        results
    }

    suspend fun searchNotes(query: String): List<ObsidianNote> = withContext(Dispatchers.IO) {
        val allNotes = listAllNotes()
        val lowerQuery = query.lowercase(Locale.ROOT).trim()

        allNotes.filter { note ->
            note.title.lowercase(Locale.ROOT).contains(lowerQuery) ||
            note.body.lowercase(Locale.ROOT).contains(lowerQuery) ||
            note.tags.any { it.lowercase(Locale.ROOT).contains(lowerQuery) } ||
            note.wikilinks.any { it.lowercase(Locale.ROOT).contains(lowerQuery) }
        }
    }

    suspend fun deleteNote(relativePath: String): Boolean = withContext(Dispatchers.IO) {
        val treeUri = rootTreeUri
        if (treeUri != null) {
            return@withContext deleteSafNote(treeUri, relativePath)
        }
        val root = rootVaultDir ?: return@withContext false
        try {
            val file = File(root, relativePath)
            if (file.exists()) file.delete() else true
        } catch (e: Exception) {
            Log.e(TAG, "Failed deleting note $relativePath", e)
            false
        }
    }

    private fun ensureSafDirectory(treeUri: Uri, relativeDir: String): Uri? {
        var parentDocUri = DocumentsContract.buildDocumentUriUsingTree(
            treeUri,
            DocumentsContract.getTreeDocumentId(treeUri)
        )
        for (segment in relativeDir.split("/").filter { it.isNotBlank() }) {
            val existing = findSafChild(treeUri, parentDocUri, segment)
            parentDocUri = existing ?: DocumentsContract.createDocument(
                context.contentResolver,
                parentDocUri,
                DocumentsContract.Document.MIME_TYPE_DIR,
                segment
            ) ?: return null
        }
        return parentDocUri
    }

    private fun findSafChild(treeUri: Uri, parentDocUri: Uri, displayName: String): Uri? {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
            treeUri,
            DocumentsContract.getDocumentId(parentDocUri)
        )
        context.contentResolver.query(
            childrenUri,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME
            ),
            null,
            null,
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getString(0)
                val name = cursor.getString(1)
                if (name == displayName) {
                    return DocumentsContract.buildDocumentUriUsingTree(treeUri, id)
                }
            }
        }
        return null
    }

    private fun writeSafNote(treeUri: Uri, relativePath: String, content: String): Boolean {
        return try {
            val parts = relativePath.replace("\\", "/").split("/").filter { it.isNotBlank() }
            val fileName = parts.lastOrNull() ?: return false
            val parentDir = parts.dropLast(1).joinToString("/")
            val parentDocUri = if (parentDir.isNotBlank()) {
                ensureSafDirectory(treeUri, parentDir) ?: return false
            } else {
                DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri))
            }
            val fileUri = findSafChild(treeUri, parentDocUri, fileName)
                ?: DocumentsContract.createDocument(context.contentResolver, parentDocUri, "text/markdown", fileName)
                ?: return false
            context.contentResolver.openOutputStream(fileUri, "wt")?.use { out ->
                out.write(content.toByteArray(Charsets.UTF_8))
            } ?: return false
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed writing SAF note $relativePath", e)
            false
        }
    }

    private fun readSafNote(treeUri: Uri, relativePath: String): ObsidianNote? {
        return try {
            val parts = relativePath.replace("\\", "/").split("/").filter { it.isNotBlank() }
            var currentUri = DocumentsContract.buildDocumentUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri)
            )
            for (segment in parts) {
                currentUri = findSafChild(treeUri, currentUri, segment) ?: return null
            }
            val text = context.contentResolver.openInputStream(currentUri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
            } ?: return null
            ObsidianMarkdownParser.parseNote(relativePath, text, System.currentTimeMillis())
        } catch (e: Exception) {
            Log.e(TAG, "Failed reading SAF note $relativePath", e)
            null
        }
    }

    private fun listSafNotes(treeUri: Uri): List<ObsidianNote> {
        val results = mutableListOf<ObsidianNote>()
        val rootDocUri = DocumentsContract.buildDocumentUriUsingTree(
            treeUri,
            DocumentsContract.getTreeDocumentId(treeUri)
        )
        val aiKnowledgeUri = findSafChild(treeUri, rootDocUri, "AI Knowledge") ?: return emptyList()
        walkSafDirectory(treeUri, aiKnowledgeUri, "AI Knowledge", results)
        return results
    }

    private fun walkSafDirectory(
        treeUri: Uri,
        dirUri: Uri,
        currentRelPath: String,
        results: MutableList<ObsidianNote>
    ) {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
            treeUri,
            DocumentsContract.getDocumentId(dirUri)
        )
        context.contentResolver.query(
            childrenUri,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED
            ),
            null,
            null,
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getString(0)
                val name = cursor.getString(1) ?: continue
                val mime = cursor.getString(2)
                val lastMod = cursor.getLong(3)
                val childUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, id)
                val relPath = "$currentRelPath/$name"
                if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                    walkSafDirectory(treeUri, childUri, relPath, results)
                } else if (name.endsWith(".md", ignoreCase = true)) {
                    val content = context.contentResolver.openInputStream(childUri)
                        ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    if (content != null) {
                        results.add(ObsidianMarkdownParser.parseNote(relPath, content, lastMod))
                    }
                }
            }
        }
    }

    private fun deleteSafNote(treeUri: Uri, relativePath: String): Boolean {
        return try {
            val parts = relativePath.replace("\\", "/").split("/").filter { it.isNotBlank() }
            var currentUri = DocumentsContract.buildDocumentUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri)
            )
            for (segment in parts) {
                currentUri = findSafChild(treeUri, currentUri, segment) ?: return true
            }
            DocumentsContract.deleteDocument(context.contentResolver, currentUri)
        } catch (e: Exception) {
            Log.e(TAG, "Failed deleting SAF note $relativePath", e)
            false
        }
    }

    fun updateLastSyncTimestamp() {
        val now = System.currentTimeMillis()
        prefs.edit().putLong(KEY_LAST_SYNC, now).apply()
        refreshStats()
    }

    fun refreshStats() {
        val root = rootVaultDir ?: return
        val aiDir = File(root, "AI Knowledge")
        val isConn = _connectionState.value == ObsidianConnectionState.VAULT_CONNECTED ||
                     _connectionState.value == ObsidianConnectionState.SYNCED ||
                     _connectionState.value == ObsidianConnectionState.SYNCING

        if (!aiDir.exists()) {
            _vaultStats.value = ObsidianVaultStats(
                vaultName = root.name,
                vaultPath = root.absolutePath,
                isConnected = isConn
            )
            return
        }

        var total = 0
        var mem = 0
        var knowledge = 0
        var skills = 0
        var links = 0
        var research = 0

        aiDir.walkTopDown().filter { it.isFile && it.extension.lowercase(Locale.ROOT) == "md" }.forEach { file ->
            total++
            val path = file.absolutePath
            when {
                path.contains("/01_Memory") -> mem++
                path.contains("/03_Knowledge") -> knowledge++
                path.contains("/04_Skills") -> skills++
                path.contains("/06_Links") -> links++
                path.contains("/05_Research") -> research++
            }
        }

        val lastSync = prefs.getLong(KEY_LAST_SYNC, 0L).takeIf { it > 0L }

        _vaultStats.value = ObsidianVaultStats(
            totalNotes = total,
            memoryNotes = mem,
            knowledgeNotes = knowledge,
            skillNotes = skills,
            linkNotes = links,
            researchNotes = research,
            lastSyncTime = lastSync,
            vaultName = root.name,
            vaultPath = root.absolutePath,
            isConnected = isConn
        )
    }

    fun setConnectionState(state: ObsidianConnectionState) {
        _connectionState.value = state
        refreshStats()
    }
}
