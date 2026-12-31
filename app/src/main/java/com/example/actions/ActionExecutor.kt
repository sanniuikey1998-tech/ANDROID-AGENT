package com.example.actions

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.util.Log
import com.example.accessibility.AgentAccessibilityService
import com.example.accessibility.UIElementFinder
import com.example.data.model.ActionResult
import com.example.data.model.ActionType
import com.example.data.model.AgentAction
import com.example.data.model.ScreenState
import com.example.discovery.AppDiscoveryManager
import kotlinx.coroutines.delay

class ActionExecutor(
    private val context: Context,
    private val appDiscoveryManager: AppDiscoveryManager
) {

    suspend fun execute(action: AgentAction, currentScreen: ScreenState = ScreenState()): ActionResult {
        val startTime = System.currentTimeMillis()
        val accessibilityService = AgentAccessibilityService.instance

        Log.i(TAG, "Executing action: ${action.type}, target=${action.target}, pkg=${action.packageName}")

        return try {
            val success = when (action.type) {
                ActionType.OPEN_APP -> {
                    val pkg = action.packageName
                        ?: action.target?.text?.let { appDiscoveryManager.findPackageForQuery(it) }
                    if (!pkg.isNullOrBlank()) {
                        val launched = appDiscoveryManager.launchApp(pkg)
                        if (launched) {
                            if (accessibilityService != null) {
                                accessibilityService.awaitScreenChange(
                                    previousTimestamp = startTime,
                                    expectedPackage = pkg,
                                    timeoutMs = 1500L
                                )
                            } else {
                                delay(400)
                            }
                        }
                        launched
                    } else {
                        Log.w(TAG, "No package resolved for OPEN_APP: ${action.target}")
                        false
                    }
                }

                ActionType.TAP -> {
                    if (accessibilityService != null) {
                        val target = action.target
                        val tapped = if (target != null) {
                            accessibilityService.awaitAndClickTarget(
                                target = target,
                                timeoutMs = 1500L,
                                scanIntervalMs = 1L
                            )
                        } else {
                            false
                        }
                        if (tapped) {
                            true
                        } else {
                            val element = target?.let { UIElementFinder.findBestMatch(it, currentScreen.elements) }
                            if (element != null) {
                                accessibilityService.performTapGesture(
                                    element.bounds.centerX.toFloat(),
                                    element.bounds.centerY.toFloat()
                                )
                            } else {
                                false
                            }
                        }
                    } else {
                        false
                    }
                }

                ActionType.TYPE -> {
                    val textToType = action.text ?: ""
                    if (accessibilityService != null) {
                        accessibilityService.awaitAndTypeTarget(
                            textToType = textToType,
                            target = action.target,
                            timeoutMs = 1500L,
                            scanIntervalMs = 1L
                        )
                    } else {
                        false
                    }
                }

                ActionType.SCROLL, ActionType.SWIPE -> {
                    if (accessibilityService != null) {
                        val width = (currentScreen.screenWidth.takeIf { it > 0 } ?: 1080).toFloat()
                        val height = (currentScreen.screenHeight.takeIf { it > 0 } ?: 2400).toFloat()
                        val (startX, startY, endX, endY) = when (action.direction?.lowercase()) {
                            "up" -> listOf(width * 0.5f, height * 0.3f, width * 0.5f, height * 0.7f)
                            "left" -> listOf(width * 0.8f, height * 0.5f, width * 0.2f, height * 0.5f)
                            "right" -> listOf(width * 0.2f, height * 0.5f, width * 0.8f, height * 0.5f)
                            else -> listOf(width * 0.5f, height * 0.7f, width * 0.5f, height * 0.3f)
                        }
                        accessibilityService.performSwipeGesture(startX, startY, endX, endY, action.durationMs)
                    } else {
                        false
                    }
                }

                ActionType.BACK -> {
                    accessibilityService?.executeGlobal(AccessibilityService.GLOBAL_ACTION_BACK) ?: false
                }

                ActionType.HOME -> {
                    accessibilityService?.executeGlobal(AccessibilityService.GLOBAL_ACTION_HOME) ?: false
                }

                ActionType.RECENTS -> {
                    accessibilityService?.executeGlobal(AccessibilityService.GLOBAL_ACTION_RECENTS) ?: false
                }

                ActionType.WAIT -> {
                    delay(action.durationMs.coerceIn(100, 5000))
                    true
                }

                ActionType.LONG_PRESS -> {
                    if (accessibilityService != null && action.target != null) {
                        accessibilityService.awaitAndLongPressTarget(action.target)
                    } else {
                        false
                    }
                }

                ActionType.PASTE -> {
                    val pasteText = action.text ?: ""
                    if (accessibilityService != null && pasteText.isNotBlank()) {
                        accessibilityService.performPasteOnFocusedOrTarget(pasteText, action.target)
                    } else {
                        false
                    }
                }

                ActionType.PRESS_ENTER -> {
                    val sent = accessibilityService?.performImeEnter() ?: false
                    if (!sent) delay(200)
                    true
                }

                ActionType.READ_SCREEN, ActionType.NOTIFY_USER, ActionType.STOP -> {
                    true
                }

                else -> true
            }

            val elapsed = System.currentTimeMillis() - startTime
            ActionResult(
                actionId = action.id,
                success = success,
                message = if (success) "Executed ${action.type} successfully" else "Failed to execute ${action.type}",
                durationMs = elapsed
            )
        } catch (e: Exception) {
            Log.e(TAG, "Action execution failed: ${e.message}", e)
            ActionResult(
                actionId = action.id,
                success = false,
                message = "Exception during ${action.type}: ${e.localizedMessage}",
                durationMs = System.currentTimeMillis() - startTime
            )
        }
    }

    companion object {
        private const val TAG = "ActionExecutor"
    }
}
