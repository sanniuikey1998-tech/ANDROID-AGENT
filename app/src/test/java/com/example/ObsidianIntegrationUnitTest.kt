package com.example

import com.example.memory.model.Memory
import com.example.memory.model.MemoryType
import com.example.obsidian.model.ObsidianFrontmatter
import com.example.obsidian.model.ObsidianNote
import com.example.obsidian.parser.ObsidianMarkdownParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ObsidianIntegrationUnitTest {

    @Test
    fun testFormatAndParseMemoryNote() {
        val memory = Memory(
            id = "mem_test_123",
            type = MemoryType.FACT,
            title = "Android Jetpack Compose Guidelines",
            content = "Always use remember and derivedStateOf for reactive performance optimization.",
            tags = listOf("android", "compose", "best_practices"),
            importance = 0.9f,
            confidence = 0.95f
        )

        val markdown = ObsidianMarkdownParser.formatMemoryNote(memory, listOf("State Management", "Performance"))
        assertTrue(markdown.contains("id: mem_test_123"))
        assertTrue(markdown.contains("type: memory"))
        assertTrue(markdown.contains("[[State Management]]"))
        assertTrue(markdown.contains("[[Performance]]"))

        val parsedNote = ObsidianMarkdownParser.parseNote("AI Knowledge/01_Memory/Important_Facts/Compose.md", markdown)
        assertEquals("mem_test_123", parsedNote.frontmatter.id)
        assertEquals("memory", parsedNote.frontmatter.type)
        assertTrue(parsedNote.frontmatter.tags.contains("android"))
    }

    @Test
    fun testNoteToMemoryConversion() {
        val rawMarkdown = """
            ---
            id: note_obsidian_999
            type: project
            importance: 0.85
            confidence: 0.9
            tags:
              - ai_agent
              - mobile
            urls:
              - https://developer.android.com
            ---
            
            # Obsidian Sync Project
            
            Autonomous agent synchronization with local Obsidian vault.
            
            ## Tasks
            - [x] Create markdown parser
            - [ ] Test bidirectional sync
        """.trimIndent()

        val note = ObsidianMarkdownParser.parseNote("AI Knowledge/02_Projects/Obsidian_Sync_Project.md", rawMarkdown)
        assertEquals("Obsidian Sync Project", note.title)
        assertTrue(note.frontmatter.tags.contains("ai_agent"))

        val convertedMemory = ObsidianMarkdownParser.noteToMemory(note)
        assertEquals("note_obsidian_999", convertedMemory.id)
        assertEquals(MemoryType.PROJECT, convertedMemory.type)
        assertEquals("Obsidian Sync Project", convertedMemory.title)
        assertTrue(convertedMemory.content.contains("Autonomous agent synchronization"))
        assertTrue(convertedMemory.urls.contains("https://developer.android.com"))
    }

    @Test
    fun testSha256Hashing() {
        val content1 = "Hello Obsidian Vault"
        val content2 = "Hello Obsidian Vault"
        val content3 = "Modified Obsidian Vault"

        val hash1 = ObsidianMarkdownParser.calculateSha256(content1)
        val hash2 = ObsidianMarkdownParser.calculateSha256(content2)
        val hash3 = ObsidianMarkdownParser.calculateSha256(content3)

        assertEquals(hash1, hash2)
        org.junit.Assert.assertNotEquals(hash1, hash3)
        assertEquals(64, hash1.length) // 256 bits = 64 hex characters
    }

    @Test
    fun testManualNoteFormatting() {
        val title = "Quick User Note"
        val content = "Meeting notes regarding agent architecture"
        val tags = listOf("work", "meeting")

        val noteMarkdown = ObsidianMarkdownParser.formatManualNote(title, content, tags)
        val parsedNote = ObsidianMarkdownParser.parseNote("AI Knowledge/01_Memory/Important_Facts/Quick_User_Note.md", noteMarkdown)

        assertNotNull(parsedNote.frontmatter.id)
        assertEquals("fact", parsedNote.frontmatter.type)
        assertTrue(parsedNote.frontmatter.tags.contains("user_note"))
        assertTrue(parsedNote.frontmatter.tags.contains("work"))
        assertTrue(noteMarkdown.contains("# Quick User Note"))
        assertTrue(noteMarkdown.contains("Meeting notes regarding agent architecture"))
    }
}
