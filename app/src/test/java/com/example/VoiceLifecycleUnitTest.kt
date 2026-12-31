package com.example

import com.example.voice.MicState
import com.example.voice.VoiceMode
import com.example.voice.VoiceRestartManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class VoiceLifecycleUnitTest {

    @Test
    fun testVoiceRestartManager_respectsVoiceModeOn() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        var restartTriggeredCount = 0
        var isVoiceModeActive = true

        val restartManager = VoiceRestartManager(
            scope = testScope,
            isVoiceModeActive = { isVoiceModeActive },
            onExecuteRestart = { restartTriggeredCount++ }
        )

        // Schedule restart
        restartManager.scheduleRestart(delayMs = 200L, reason = "TTS_FINISHED")
        testScheduler.advanceTimeBy(250L)

        assertEquals(1, restartTriggeredCount)

        // Now test when voice mode is OFF
        isVoiceModeActive = false
        restartManager.scheduleRestart(delayMs = 200L, reason = "TTS_FINISHED")
        testScheduler.advanceTimeBy(250L)

        // Should still be 1 (did not trigger again)
        assertEquals(1, restartTriggeredCount)
    }

    @Test
    fun testVoiceRestartManager_cancelsDuplicateRestartStorms() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        var restartTriggeredCount = 0
        val restartManager = VoiceRestartManager(
            scope = testScope,
            isVoiceModeActive = { true },
            onExecuteRestart = { restartTriggeredCount++ }
        )

        // Rapidly schedule multiple restarts
        restartManager.scheduleRestart(delayMs = 300L, reason = "RETRY_1")
        testScheduler.advanceTimeBy(100L)
        restartManager.scheduleRestart(delayMs = 300L, reason = "RETRY_2")
        testScheduler.advanceTimeBy(100L)
        restartManager.scheduleRestart(delayMs = 300L, reason = "RETRY_3")

        testScheduler.advanceTimeBy(350L)

        // Only the latest debounced restart should fire
        assertEquals(1, restartTriggeredCount)
    }

    @Test
    fun testVoiceRestartManager_cancelPendingRestart() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        var restartTriggeredCount = 0
        val restartManager = VoiceRestartManager(
            scope = testScope,
            isVoiceModeActive = { true },
            onExecuteRestart = { restartTriggeredCount++ }
        )

        restartManager.scheduleRestart(delayMs = 300L, reason = "USER_WAIT")
        assertTrue(restartManager.hasPendingRestart())

        restartManager.cancelPendingRestart()
        assertFalse(restartManager.hasPendingRestart())

        testScheduler.advanceTimeBy(350L)
        assertEquals(0, restartTriggeredCount)
    }
}
