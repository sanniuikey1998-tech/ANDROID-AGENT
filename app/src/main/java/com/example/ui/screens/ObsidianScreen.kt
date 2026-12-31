package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SyncDisabled
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.obsidian.model.ObsidianConnectionState
import com.example.obsidian.model.ObsidianNote
import com.example.obsidian.model.ObsidianSyncResult
import com.example.obsidian.model.ObsidianVaultStats
import com.example.ui.theme.CardBackground
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.ElegantLavender
import com.example.ui.theme.ElegantLavenderDark
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonOrange
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ObsidianScreen(
    connectionState: ObsidianConnectionState,
    vaultStats: ObsidianVaultStats,
    lastSyncResult: ObsidianSyncResult?,
    isSyncing: Boolean,
    notes: List<ObsidianNote>,
    onSyncNow: () -> Unit,
    onConnectVault: () -> Unit,
    onDisconnectVault: () -> Unit,
    onConfigurePath: (String) -> Unit,
    onSearchNotes: (String) -> Unit,
    onSaveNote: (title: String, content: String, category: String) -> Unit,
    onDeleteNote: (relativePath: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    var selectedNoteForDetail by remember { mutableStateOf<ObsidianNote?>(null) }
    var showNewNoteDialog by remember { mutableStateOf(false) }
    var showConfigurePathDialog by remember { mutableStateOf(false) }
    var customPathInput by remember { mutableStateOf(vaultStats.vaultPath) }

    val categories = listOf("All", "Memory", "Skills", "Knowledge", "Links", "Routines", "System")

    val filteredNotes = remember(notes, searchQuery, selectedCategoryIndex) {
        notes.filter { note ->
            val matchesCategory = when (selectedCategoryIndex) {
                1 -> note.relativePath.contains("01_Memory")
                2 -> note.relativePath.contains("04_Skills")
                3 -> note.relativePath.contains("03_Knowledge")
                4 -> note.relativePath.contains("06_Links")
                5 -> note.relativePath.contains("08_Routines")
                6 -> note.relativePath.contains("99_System")
                else -> true
            }

            val matchesSearch = if (searchQuery.isBlank()) true else {
                val q = searchQuery.lowercase(Locale.ROOT)
                note.title.lowercase(Locale.ROOT).contains(q) ||
                note.body.lowercase(Locale.ROOT).contains(q) ||
                note.tags.any { it.lowercase(Locale.ROOT).contains(q) } ||
                note.wikilinks.any { it.lowercase(Locale.ROOT).contains(q) }
            }

            matchesCategory && matchesSearch
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Obsidian AI Memory",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "Human-readable Markdown knowledge layer & bidirectional sync",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                }

                Button(
                    onClick = onSyncNow,
                    enabled = !isSyncing && connectionState != ObsidianConnectionState.VAULT_NOT_CONFIGURED,
                    colors = ButtonDefaults.buttonColors(containerColor = ElegantLavenderDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("obsidian_sync_now_button")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Syncing...", color = Color.White, fontSize = 12.sp)
                    } else {
                        Icon(Icons.Default.Sync, contentDescription = "Sync", modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sync Now", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Obsidian Status Card
        item {
            ObsidianStatusDashboardCard(
                connectionState = connectionState,
                stats = vaultStats,
                lastSyncResult = lastSyncResult,
                onConnect = onConnectVault,
                onDisconnect = onDisconnectVault,
                onChangePath = { showConfigurePathDialog = true }
            )
        }

        // Vault Metrics Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricMiniCard("Memory", "${vaultStats.memoryNotes}", Icons.Default.Psychology, NeonCyan, Modifier.weight(1f))
                MetricMiniCard("Skills", "${vaultStats.skillNotes}", Icons.Default.Article, ElegantLavender, Modifier.weight(1f))
                MetricMiniCard("Knowledge", "${vaultStats.knowledgeNotes}", Icons.Default.Folder, NeonOrange, Modifier.weight(1f))
                MetricMiniCard("Links", "${vaultStats.linkNotes}", Icons.Default.Link, NeonGreen, Modifier.weight(1f))
            }
        }

        // Search & Category Filter Bar
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                onSearchNotes(it)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("obsidian_search_input"),
                            placeholder = { Text("Search vault notes, tags, [[wikilinks]]...", color = TextMuted, fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = TextMuted) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = ""; onSearchNotes("") }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElegantLavender,
                                unfocusedBorderColor = DarkSurfaceBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            )
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = { showNewNoteDialog = true },
                            modifier = Modifier
                                .background(ElegantLavenderDark.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .border(1.dp, ElegantLavenderDark.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .testTag("obsidian_add_note_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Create Note", tint = ElegantLavender)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ScrollableTabRow(
                        selectedTabIndex = selectedCategoryIndex,
                        containerColor = Color.Transparent,
                        contentColor = TextPrimary,
                        edgePadding = 0.dp,
                        divider = {}
                    ) {
                        categories.forEachIndexed { idx, cat ->
                            val isSelected = selectedCategoryIndex == idx
                            Tab(
                                selected = isSelected,
                                onClick = { selectedCategoryIndex = idx },
                                text = {
                                    Text(
                                        text = cat,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) ElegantLavender else TextMuted
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        // Notes List Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Vault Notes (${filteredNotes.size})",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Text(
                    text = "Tap to inspect YAML & Markdown",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }
        }

        // Note Cards
        if (filteredNotes.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.FolderOpen, contentDescription = "Empty", tint = TextMuted, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No notes match \"$searchQuery\"" else "No notes in this category yet",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(filteredNotes, key = { it.relativePath }) { note ->
                ObsidianNoteItemCard(
                    note = note,
                    onClick = { selectedNoteForDetail = note },
                    onDelete = { onDeleteNote(note.relativePath) }
                )
            }
        }
    }

    // Detail Dialog
    if (selectedNoteForDetail != null) {
        val note = selectedNoteForDetail!!
        AlertDialog(
            onDismissRequest = { selectedNoteForDetail = null },
            title = {
                Text(
                    text = note.title,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = "Path: ${note.relativePath}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = NeonCyan
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (note.wikilinks.isNotEmpty()) {
                        Text("Wikilinks:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ElegantLavender)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            note.wikilinks.forEach { link ->
                                Box(
                                    modifier = Modifier
                                        .background(DarkSurfaceElevated, RoundedCornerShape(6.dp))
                                        .border(1.dp, ElegantLavender.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("[[$link]]", fontSize = 11.sp, color = ElegantLavender)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Text("Markdown Content:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .background(DarkBackground, RoundedCornerShape(8.dp))
                            .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        LazyColumn {
                            item {
                                Text(
                                    text = note.rawContent,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = TextPrimary,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedNoteForDetail = null },
                    colors = ButtonDefaults.buttonColors(containerColor = ElegantLavenderDark)
                ) {
                    Text("Close", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onDeleteNote(note.relativePath)
                        selectedNoteForDetail = null
                    }
                ) {
                    Text("Delete Note", color = NeonRed)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // New Note Dialog
    if (showNewNoteDialog) {
        var noteTitle by remember { mutableStateOf("") }
        var noteContent by remember { mutableStateOf("") }
        var noteCategory by remember { mutableStateOf("01_Memory/Important_Facts") }

        AlertDialog(
            onDismissRequest = { showNewNoteDialog = false },
            title = { Text("Create Obsidian Note", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = { Text("Note Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElegantLavender,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = noteContent,
                        onValueChange = { noteContent = it },
                        label = { Text("Markdown Body") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElegantLavender,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (noteTitle.isNotBlank()) {
                            onSaveNote(noteTitle, noteContent, noteCategory)
                            showNewNoteDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElegantLavenderDark)
                ) {
                    Text("Save Note", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewNoteDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Change Path Dialog
    if (showConfigurePathDialog) {
        AlertDialog(
            onDismissRequest = { showConfigurePathDialog = false },
            title = { Text("Configure Vault Path", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Set custom directory path for Obsidian vault:",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customPathInput,
                        onValueChange = { customPathInput = it },
                        label = { Text("Vault Directory Path") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElegantLavender,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customPathInput.isNotBlank()) {
                            onConfigurePath(customPathInput)
                            showConfigurePathDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElegantLavenderDark)
                ) {
                    Text("Apply Path", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfigurePathDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun ObsidianStatusDashboardCard(
    connectionState: ObsidianConnectionState,
    stats: ObsidianVaultStats,
    lastSyncResult: ObsidianSyncResult?,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onChangePath: () -> Unit
) {
    val statusColor = when (connectionState) {
        ObsidianConnectionState.SYNCED, ObsidianConnectionState.VAULT_CONNECTED -> NeonGreen
        ObsidianConnectionState.SYNCING -> ElegantLavender
        ObsidianConnectionState.VAULT_CONFIGURED, ObsidianConnectionState.OBSIDIAN_INSTALLED -> NeonCyan
        ObsidianConnectionState.CONNECTION_ERROR -> NeonRed
        else -> NeonOrange
    }

    val statusIcon = when (connectionState) {
        ObsidianConnectionState.SYNCED -> Icons.Default.CloudDone
        ObsidianConnectionState.SYNCING -> Icons.Default.CloudSync
        ObsidianConnectionState.CONNECTION_ERROR -> Icons.Default.Error
        ObsidianConnectionState.VAULT_NOT_CONFIGURED -> Icons.Default.SyncDisabled
        else -> Icons.Default.Folder
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(statusColor.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Vault: ${stats.vaultName}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(statusColor, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = connectionState.displayName,
                                style = MaterialTheme.typography.bodySmall.copy(color = statusColor, fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }

                if (stats.isConnected) {
                    OutlinedButton(
                        onClick = onDisconnect,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Disconnect", fontSize = 11.sp, color = TextMuted)
                    }
                } else {
                    Button(
                        onClick = onConnect,
                        colors = ButtonDefaults.buttonColors(containerColor = ElegantLavenderDark),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Text("Connect", fontSize = 11.sp, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Details info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkBackground.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Connection Method:", fontSize = 11.sp, color = TextMuted)
                    Text("Isolated AI-Managed Layer", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Last Sync:", fontSize = 11.sp, color = TextMuted)
                    val lastSyncStr = stats.lastSyncTime?.let {
                        SimpleDateFormat("hh:mm a, dd MMM", Locale.getDefault()).format(Date(it))
                    } ?: "Not synced yet"
                    Text(lastSyncStr, fontSize = 11.sp, color = if (stats.lastSyncTime != null) NeonGreen else TextMuted)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Vault Path:", fontSize = 11.sp, color = TextMuted)
                    Text(
                        text = stats.vaultPath.takeLast(35),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun MetricMiniCard(
    label: String,
    count: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = count, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(text = label, fontSize = 10.sp, color = TextMuted)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ObsidianNoteItemCard(
    note: ObsidianNote,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val categoryColor = when {
        note.relativePath.contains("01_Memory") -> NeonCyan
        note.relativePath.contains("04_Skills") -> ElegantLavender
        note.relativePath.contains("03_Knowledge") -> NeonOrange
        note.relativePath.contains("06_Links") -> NeonGreen
        note.relativePath.contains("99_System") -> Color.Gray
        else -> TextPrimary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkSurfaceBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(categoryColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(note.lastModified)),
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = note.body.take(120).replace("\n", " "),
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (note.tags.isNotEmpty() || note.wikilinks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    note.wikilinks.take(3).forEach { link ->
                        Box(
                            modifier = Modifier
                                .background(ElegantLavenderDark.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .border(1.dp, ElegantLavender.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("[[$link]]", fontSize = 10.sp, color = ElegantLavender)
                        }
                    }
                    note.tags.take(3).forEach { tag ->
                        Box(
                            modifier = Modifier
                                .background(DarkSurfaceElevated, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("#$tag", fontSize = 10.sp, color = TextMuted)
                        }
                    }
                }
            }
        }
    }
}
