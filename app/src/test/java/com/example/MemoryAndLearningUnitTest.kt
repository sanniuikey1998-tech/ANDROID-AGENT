package com.example

import com.example.learning.model.Skill
import com.example.learning.model.SkillProcedureStep
import com.example.learning.model.VerificationStatus
import com.example.memory.embedding.LocalSemanticVectorizer
import com.example.memory.model.Memory
import com.example.memory.model.MemorySource
import com.example.memory.model.MemorySourceType
import com.example.memory.model.MemoryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoryAndLearningUnitTest {

    @Test
    fun testLocalSemanticVectorizer() {
        val text1 = "Android Jetpack Compose UI development tutorial"
        val text2 = "Jetpack Compose tutorial for Android"
        val text3 = "Baking chocolate cookies in the kitchen"

        val vec1 = LocalSemanticVectorizer.vectorize(text1)
        val vec2 = LocalSemanticVectorizer.vectorize(text2)
        val vec3 = LocalSemanticVectorizer.vectorize(text3)

        val sim12 = LocalSemanticVectorizer.cosineSimilarity(vec1, vec2)
        val sim13 = LocalSemanticVectorizer.cosineSimilarity(vec1, vec3)

        // Related texts should have high similarity; unrelated texts should have low similarity
        assertTrue("Similar texts should have high cosine similarity (was $sim12)", sim12 > 0.6f)
        assertTrue("Unrelated texts should have low cosine similarity (was $sim13)", sim13 < sim12)
    }

    @Test
    fun testKeywordAndUrlExtraction() {
        val input = "Remember this website for Android: https://developer.android.com/reference and check Compose!"
        val urls = LocalSemanticVectorizer.extractUrls(input)
        val keywords = LocalSemanticVectorizer.extractKeywords(input)

        assertEquals(1, urls.size)
        assertEquals("https://developer.android.com/reference", urls.first())
        assertTrue("Keywords should contain 'android'", keywords.contains("android"))
    }

    @Test
    fun testMemoryModelCreation() {
        val memory = Memory(
            type = MemoryType.LINK,
            title = "Android Documentation",
            content = "Official guides and references for Jetpack Compose.",
            urls = listOf("https://developer.android.com"),
            tags = listOf("android", "documentation", "compose"),
            source = MemorySource(MemorySourceType.WEB, url = "https://developer.android.com"),
            importance = 0.9f
        )

        assertNotNull(memory.id)
        assertEquals(MemoryType.LINK, memory.type)
        assertEquals(1, memory.urls.size)
        assertEquals(0.9f, memory.importance, 0.01f)
    }

    @Test
    fun testSkillModelAndProcedureSteps() {
        val step1 = SkillProcedureStep(
            stepIndex = 1,
            description = "Launch YouTube App",
            actionType = "OPEN_APP",
            target = "com.google.android.youtube"
        )
        val step2 = SkillProcedureStep(
            stepIndex = 2,
            description = "Search for query",
            actionType = "TYPE",
            target = "Search"
        )

        val skill = Skill(
            name = "YouTube Video Search",
            description = "Searches and plays videos on YouTube",
            domain = "Media Automation",
            version = 1,
            procedures = listOf(step1, step2),
            verificationStatus = VerificationStatus.VERIFIED
        )

        assertEquals(1, skill.version)
        assertEquals(2, skill.procedures.size)
        assertEquals(VerificationStatus.VERIFIED, skill.verificationStatus)
        assertEquals("OPEN_APP", skill.procedures.first().actionType)
    }
}
