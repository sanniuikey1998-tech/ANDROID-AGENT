package com.example

import com.example.ai.PromptManager
import com.example.data.model.ScreenState
import com.example.language.LanguageDetectionResult
import com.example.personality.ConversationContextManager
import com.example.personality.PersonalityStyle
import com.example.personality.ResponseLength
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PersonalityUnitTest {

    @Test
    fun testInterruptionDetection() {
        val manager = ConversationContextManager()

        assertTrue(manager.isInterruption("ruko"))
        assertTrue(manager.isInterruption("ruk jao"))
        assertTrue(manager.isInterruption("stop"))
        assertTrue(manager.isInterruption("cancel"))
        assertTrue(manager.isInterruption("chup"))
        assertTrue(manager.isInterruption("bas"))
        assertTrue(manager.isInterruption("wait"))
        assertTrue(manager.isInterruption("ruko ek minute"))

        assertFalse(manager.isInterruption("YouTube kholo"))
        assertFalse(manager.isInterruption("Search Bitcoin"))
    }

    @Test
    fun testToneDetection() {
        val manager = ConversationContextManager()

        assertEquals("FRUSTRATED", manager.detectUserTone("kuch nahi ho raha bhai"))
        assertEquals("HAPPY", manager.detectUserTone("shabash badiya kaam kiya"))
        assertEquals("CONFUSED", manager.detectUserTone("mujhe samajh nahi aa raha"))
        assertEquals("NEUTRAL", manager.detectUserTone("YouTube kholo"))
    }

    @Test
    fun testNaturalAcknowledgementsByStyle() {
        val manager = ConversationContextManager()

        // Friendly Style
        manager.setPersonality(PersonalityStyle.FRIENDLY)
        val ackFriendly = manager.getStartingAcknowledgement("YouTube kholo", "hi-en")
        assertTrue(ackFriendly.contains("Haan") || ackFriendly.contains("theek"))

        // Minimal Style
        manager.setPersonality(PersonalityStyle.MINIMAL)
        val ackMinimal = manager.getStartingAcknowledgement("YouTube kholo", "hi-en")
        assertEquals("Haan.", ackMinimal)

        // Energetic Style
        manager.setPersonality(PersonalityStyle.ENERGETIC)
        val ackEnergetic = manager.getStartingAcknowledgement("YouTube kholo", "hi-en")
        assertTrue(ackEnergetic.contains("Bilkul") || ackEnergetic.contains("abhi"))
    }

    @Test
    fun testConversationTurnsTracking() {
        val manager = ConversationContextManager()

        manager.recordUserTurn("YouTube kholo")
        manager.recordAssistantTurn("Haan, YouTube khol raha hoon.", appOpened = "YouTube")
        manager.recordUserTurn("Bitcoin search karo")

        val turns = manager.getRecentTurns()
        assertEquals(3, turns.size)
        assertEquals("YouTube", manager.lastOpenedApp)
        assertEquals("Bitcoin search karo", turns.last().text)
    }

    @Test
    fun testPromptManagerIncludesPersonalityAndContext() {
        val prompt = PromptManager.buildPrompt(
            goal = "Bitcoin search karo",
            currentPackage = "com.android.chrome",
            screenState = ScreenState(activityName = "ChromeMainActivity"),
            installedApps = listOf("Chrome", "YouTube", "Settings"),
            languageContext = LanguageDetectionResult("hi-en", "Hinglish", "Latin", 0.95f, true),
            personalityStyle = PersonalityStyle.FRIENDLY,
            responseLength = ResponseLength.SHORT,
            lastOpenedApp = "Chrome"
        )

        assertTrue(prompt.contains("Friendly"))
        assertTrue(prompt.contains("Short"))
        assertTrue(prompt.contains("LAST OPENED APP: Chrome"))
        assertTrue(prompt.contains("USER GOAL / SPEECH: \"Bitcoin search karo\""))
    }
}
