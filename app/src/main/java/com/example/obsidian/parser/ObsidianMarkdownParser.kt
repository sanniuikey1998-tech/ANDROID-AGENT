package com.example.obsidian.parser

import com.example.data.db.entities.RoutineEntity
import com.example.learning.model.Skill
import com.example.memory.model.Memory
import com.example.memory.model.MemorySource
import com.example.memory.model.MemorySourceType
import com.example.memory.model.MemoryType
import com.example.obsidian.model.ObsidianFrontmatter
import com.example.obsidian.model.ObsidianNote
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object ObsidianMarkdownParser {

    private val dateFormatThreadLocal: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    }
    private fun formatDate(date: Date): String = dateFormatThreadLocal.get()!!.format(date)
    private val wikilinkRegex = Regex("""\[\[(.*?)\]\]""")
    private val hashtagRegex = Regex("""(?<=\s|^)#([a-zA-Z0-9_\-]+)""")

    fun calculateSha256(content: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(content.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Parses a raw Markdown file content into an ObsidianNote structure.
     */
    fun parseNote(relativePath: String, rawContent: String, lastModified: Long = System.currentTimeMillis()): ObsidianNote {
        val trimmed = rawContent.trim()
        val fileHash = calculateSha256(rawContent)

        var frontmatter = ObsidianFrontmatter()
        var body = trimmed

        if (trimmed.startsWith("---")) {
            val secondDashIndex = trimmed.indexOf("---", 3)
            if (secondDashIndex != -1) {
                val frontmatterBlock = trimmed.substring(3, secondDashIndex).trim()
                frontmatter = parseYamlFrontmatter(frontmatterBlock)
                body = trimmed.substring(secondDashIndex + 3).trim()
            }
        }

        val title = extractTitle(body, relativePath)
        val wikilinks = extractWikilinks(body)
        val bodyTags = extractHashtags(body)
        val allTags = (frontmatter.tags + bodyTags).distinct()

        return ObsidianNote(
            relativePath = relativePath,
            title = title,
            frontmatter = frontmatter.copy(tags = allTags),
            body = body,
            rawContent = rawContent,
            lastModified = lastModified,
            fileHash = fileHash,
            wikilinks = wikilinks,
            tags = allTags
        )
    }

    private fun parseYamlFrontmatter(yaml: String): ObsidianFrontmatter {
        val lines = yaml.lines()
        var id = UUID.randomUUID().toString()
        var type = "memory"
        var category: String? = null
        var importance = 0.5f
        var confidence = 1.0f
        var created: String? = null
        var updated: String? = null
        var source: String? = "conversation"
        val tags = mutableListOf<String>()
        var status: String? = null
        var version = 1
        val urls = mutableListOf<String>()
        val related = mutableListOf<String>()
        val customFields = mutableMapOf<String, String>()

        var currentListKey: String? = null

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isBlank() || line.startsWith("#")) continue

            if (line.startsWith("- ")) {
                val item = line.substring(2).trim().trim('"', '\'')
                when (currentListKey) {
                    "tags" -> tags.add(item)
                    "urls" -> urls.add(item)
                    "related" -> related.add(item.removePrefix("[[").removeSuffix("]]"))
                }
                continue
            }

            val colonIndex = line.indexOf(':')
            if (colonIndex != -1) {
                val key = line.substring(0, colonIndex).trim().lowercase(Locale.ROOT)
                val value = line.substring(colonIndex + 1).trim().trim('"', '\'')

                currentListKey = if (value.isEmpty()) key else null

                when (key) {
                    "id", "memory_id", "skill_id" -> if (value.isNotEmpty()) id = value
                    "type" -> if (value.isNotEmpty()) type = value
                    "category" -> if (value.isNotEmpty()) category = value
                    "importance" -> value.toFloatOrNull()?.let { importance = it }
                    "confidence" -> value.toFloatOrNull()?.let { confidence = it }
                    "created", "date" -> if (value.isNotEmpty()) created = value
                    "updated" -> if (value.isNotEmpty()) updated = value
                    "source" -> if (value.isNotEmpty()) source = value
                    "status" -> if (value.isNotEmpty()) status = value
                    "version" -> value.toIntOrNull()?.let { version = it }
                    "tags" -> {
                        if (value.startsWith("[") && value.endsWith("]")) {
                            tags.addAll(value.removeSurrounding("[", "]").split(",").map { it.trim().trim('"', '\'') }.filter { it.isNotBlank() })
                        }
                    }
                    "urls" -> {
                        if (value.startsWith("[") && value.endsWith("]")) {
                            urls.addAll(value.removeSurrounding("[", "]").split(",").map { it.trim().trim('"', '\'') }.filter { it.isNotBlank() })
                        }
                    }
                    "related" -> {
                        if (value.startsWith("[") && value.endsWith("]")) {
                            related.addAll(value.removeSurrounding("[", "]").split(",").map { it.trim().trim('"', '\'').removePrefix("[[").removeSuffix("]]") }.filter { it.isNotBlank() })
                        }
                    }
                    else -> {
                        if (value.isNotEmpty()) customFields[key] = value
                    }
                }
            }
        }

        return ObsidianFrontmatter(
            id = id,
            type = type,
            category = category,
            importance = importance,
            confidence = confidence,
            created = created,
            updated = updated,
            source = source,
            tags = tags.distinct(),
            status = status,
            version = version,
            urls = urls,
            related = related,
            customFields = customFields
        )
    }

    private fun extractTitle(body: String, relativePath: String): String {
        for (line in body.lines()) {
            val trimmed = line.trim()
            if (trimmed.startsWith("# ")) {
                return trimmed.substring(2).trim()
            }
        }
        return relativePath.substringAfterLast("/").substringBeforeLast(".md")
    }

    fun extractWikilinks(content: String): List<String> {
        return wikilinkRegex.findAll(content).map { match ->
            val inside = match.groupValues[1]
            inside.substringBefore("|").trim()
        }.filter { it.isNotBlank() }.distinct().toList()
    }

    fun extractHashtags(content: String): List<String> {
        return hashtagRegex.findAll(content).map { it.groupValues[1].trim() }
            .filter { it.isNotBlank() && !it.startsWith(" ") }
            .distinct()
            .toList()
    }

    /**
     * Converts an Android AI Memory into an Obsidian Markdown Note.
     */
    fun formatMemoryNote(memory: Memory, relatedTitles: List<String> = emptyList()): String {
        val today = formatDate(Date(memory.createdAt))
        val updatedToday = formatDate(Date(memory.updatedAt))
        val typeStr = memory.type.name.lowercase(Locale.ROOT)

        val cleanTags = (memory.tags + listOf("ai_memory", typeStr)).distinct()

        return buildString {
            appendLine("---")
            appendLine("id: ${memory.id}")
            appendLine("type: memory")
            appendLine("category: $typeStr")
            appendLine("importance: ${"%.2f".format(Locale.US, memory.importance)}")
            appendLine("confidence: ${"%.2f".format(Locale.US, memory.confidence)}")
            appendLine("created: $today")
            appendLine("updated: $updatedToday")
            appendLine("source: ${memory.source.sourceType.name.lowercase(Locale.ROOT)}")
            if (memory.urls.isNotEmpty()) {
                appendLine("urls:")
                memory.urls.forEach { appendLine("  - \"$it\"") }
            }
            if (cleanTags.isNotEmpty()) {
                appendLine("tags:")
                cleanTags.forEach { appendLine("  - $it") }
            }
            if (relatedTitles.isNotEmpty()) {
                appendLine("related:")
                relatedTitles.forEach { appendLine("  - \"[[$it]]\"") }
            }
            appendLine("---")
            appendLine()
            appendLine("# ${memory.title}")
            appendLine()
            appendLine(memory.content)
            appendLine()
            if (!memory.summary.isNullOrBlank()) {
                appendLine("## Summary")
                appendLine(memory.summary)
                appendLine()
            }
            if (memory.urls.isNotEmpty()) {
                appendLine("## Source References")
                memory.urls.forEach { appendLine("- [$it]($it)") }
                appendLine()
            }
            if (relatedTitles.isNotEmpty()) {
                appendLine("## Related")
                relatedTitles.forEach { appendLine("- [[$it]]") }
                appendLine()
            }
        }
    }

    /**
     * Converts a learned Skill into an Obsidian Skill Note.
     */
    fun formatSkillNote(skill: Skill): String {
        val today = formatDate(Date(skill.createdAt))
        val updatedToday = formatDate(Date(skill.updatedAt))

        return buildString {
            appendLine("---")
            appendLine("id: ${skill.id}")
            appendLine("type: skill")
            appendLine("version: ${skill.version}")
            appendLine("status: ${skill.verificationStatus.name.lowercase(Locale.ROOT)}")
            appendLine("confidence: ${"%.2f".format(Locale.US, skill.confidence)}")
            appendLine("created: $today")
            appendLine("updated: $updatedToday")
            appendLine("domain: \"${skill.domain}\"")
            appendLine("tags:")
            appendLine("  - skill")
            appendLine("  - ${skill.domain.lowercase(Locale.ROOT).replace(" ", "_")}")
            appendLine("  - ${skill.verificationStatus.name.lowercase(Locale.ROOT)}")
            if (skill.sourceUrls.isNotEmpty()) {
                appendLine("urls:")
                skill.sourceUrls.forEach { appendLine("  - \"$it\"") }
            }
            appendLine("---")
            appendLine()
            appendLine("# ${skill.name}")
            appendLine()
            appendLine("## Purpose")
            appendLine(skill.description)
            appendLine()
            appendLine("## Knowledge")
            appendLine(skill.description)
            appendLine()
            appendLine("## Inputs")
            appendLine("- User Intent / Goal Expression")
            appendLine()
            appendLine("## Outputs")
            appendLine("- Automated OS-Level Verification & Execution")
            appendLine()
            appendLine("## Procedure")
            if (skill.procedures.isEmpty()) {
                appendLine("- Automated contextual execution workflow")
            } else {
                skill.procedures.forEachIndexed { idx, step ->
                    appendLine("${idx + 1}. **${step.actionType}** on `${step.target ?: "screen"}`: ${step.description}")
                }
            }
            appendLine()
            appendLine("## Verification")
            appendLine("- Status: `${skill.verificationStatus.displayName}` (Execution count: ${skill.executionCount}, Success rate: ${(skill.successRate * 100).toInt()}%)")
            appendLine()
            if (skill.sourceUrls.isNotEmpty()) {
                appendLine("## Sources")
                skill.sourceUrls.forEach { appendLine("- [$it]($it)") }
                appendLine()
            }
            appendLine("## Related")
            appendLine("- [[AI Memory Index]]")
            appendLine("- [[Android Automation]]")
        }
    }

    /**
     * Converts a Saved Link into an Obsidian Note.
     */
    fun formatLinkNote(title: String, url: String, description: String, tags: List<String>): String {
        val today = formatDate(Date())
        return buildString {
            appendLine("---")
            appendLine("type: link")
            appendLine("importance: 0.85")
            appendLine("confidence: 1.00")
            appendLine("created: $today")
            appendLine("source: web")
            appendLine("urls:")
            appendLine("  - \"$url\"")
            appendLine("tags:")
            appendLine("  - saved_link")
            tags.forEach { appendLine("  - $it") }
            appendLine("---")
            appendLine()
            appendLine("# Saved Link: $title")
            appendLine()
            appendLine("URL: [$url]($url)")
            appendLine()
            appendLine("## Description")
            appendLine(description)
            appendLine()
            appendLine("## Related")
            appendLine("- [[AI Memory Index]]")
        }
    }

    /**
     * Converts a Routine into an Obsidian Routine Note.
     */
    fun formatRoutineNote(routine: RoutineEntity): String {
        val today = formatDate(Date(routine.createdAt))
        return buildString {
            appendLine("---")
            appendLine("id: ${routine.id}")
            appendLine("type: routine")
            appendLine("trigger_type: \"${routine.triggerType}\"")
            appendLine("trigger_value: \"${routine.triggerValue}\"")
            appendLine("is_enabled: ${routine.isEnabled}")
            appendLine("execution_count: ${routine.executionCount}")
            appendLine("created: $today")
            appendLine("tags:")
            appendLine("  - routine")
            appendLine("  - automation")
            appendLine("---")
            appendLine()
            appendLine("# Routine: ${routine.name}")
            appendLine()
            appendLine("## Trigger")
            appendLine("- **Type**: `${routine.triggerType}`")
            appendLine("- **Trigger Value**: `${routine.triggerValue}`")
            appendLine()
            appendLine("## Goal Instruction")
            appendLine("> ${routine.goalInstruction}")
            appendLine()
            appendLine("## Description")
            appendLine(routine.description)
            appendLine()
            appendLine("## Related")
            appendLine("- [[AI Memory Index]]")
        }
    }

    /**
     * Formats a user-created note with standard YAML frontmatter.
     */
    fun formatManualNote(title: String, content: String, tags: List<String> = emptyList()): String {
        val today = formatDate(Date())
        val id = UUID.randomUUID().toString()

        return buildString {
            appendLine("---")
            appendLine("id: $id")
            appendLine("type: fact")
            appendLine("category: important_facts")
            appendLine("importance: 0.8")
            appendLine("confidence: 0.9")
            appendLine("created: $today")
            appendLine("updated: $today")
            appendLine("tags:")
            appendLine("  - user_note")
            tags.forEach { appendLine("  - $it") }
            appendLine("---")
            appendLine()
            appendLine("# $title")
            appendLine()
            appendLine(content)
            appendLine()
            appendLine("## Related")
            appendLine("- [[AI Memory Index]]")
        }
    }

    /**
     * Converts an Obsidian Note back into a Memory domain object for AI indexation.
     */
    fun noteToMemory(note: ObsidianNote): Memory {
        val fm = note.frontmatter
        val memType = when (fm.type.lowercase(Locale.ROOT)) {
            "skill" -> MemoryType.NOTE
            "link" -> MemoryType.LINK
            "project" -> MemoryType.PROJECT
            "preference" -> MemoryType.PREFERENCE
            "decision" -> MemoryType.DECISION
            "task" -> MemoryType.TASK
            "fact" -> MemoryType.FACT
            else -> MemoryType.fromString(fm.category ?: "fact")
        }

        return Memory(
            id = fm.id,
            type = memType,
            title = note.title,
            content = note.body.take(2000),
            summary = "Imported from Obsidian Vault note: ${note.relativePath}",
            tags = (note.tags + listOf("obsidian_sync", fm.type)).distinct(),
            urls = fm.urls,
            source = MemorySource(
                sourceType = MemorySourceType.FILE,
                sourceReference = note.relativePath,
                url = fm.urls.firstOrNull(),
                title = note.title,
                confidence = fm.confidence
            ),
            importance = fm.importance,
            confidence = fm.confidence,
            createdAt = note.lastModified,
            updatedAt = System.currentTimeMillis()
        )
    }
}
