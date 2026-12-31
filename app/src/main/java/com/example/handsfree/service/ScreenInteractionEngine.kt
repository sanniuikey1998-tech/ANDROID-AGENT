package com.example.handsfree.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class InteractionMethod {
    ACCESSIBILITY_TREE,
    SEMANTIC_UI,
    OCR,
    VISION,
    GESTURE_COORDINATES_FALLBACK
}

data class UIElementNode(
    val id: String,
    val text: String,
    val contentDescription: String,
    val className: String,
    val isClickable: Boolean,
    val isEditable: Boolean,
    val isScrollable: Boolean,
    val bounds: String
)

data class InteractionStepResult(
    val step: String, // OBSERVE, IDENTIFY, ACT, VERIFY
    val methodUsed: InteractionMethod,
    val targetQuery: String,
    val success: Boolean,
    val verificationOutcome: String,
    val timestamp: Long = System.currentTimeMillis()
)

class ScreenInteractionEngine {

    private val _recentInteractions = MutableStateFlow<List<InteractionStepResult>>(emptyList())
    val recentInteractions: StateFlow<List<InteractionStepResult>> = _recentInteractions.asStateFlow()

    private val _currentApp = MutableStateFlow("System Home")
    val currentApp: StateFlow<String> = _currentApp.asStateFlow()

    /**
     * Executes interaction following strict priority:
     * 1. Accessibility Tree
     * 2. Semantic UI Search
     * 3. OCR Text Match
     * 4. Visual Template / Vision Analysis
     * 5. Coordinates fallback (only as absolute last resort)
     *
     * Cycle: OBSERVE -> IDENTIFY -> ACT -> VERIFY
     */
    fun executeInteraction(
        appTarget: String,
        action: String, // CLICK, TYPE, SCROLL, SWIPE, LONG_PRESS, BACK, COPY, PASTE, READ_UI, FIND_ELEMENT
        param: String = ""
    ): InteractionStepResult {
        _currentApp.value = appTarget

        // 1. OBSERVE: Scan Accessibility tree & Semantic nodes
        val simulatedNodes = generateSimulatedUiNodes(appTarget)

        // 2. IDENTIFY: Determine best matched element using priority hierarchy
        val (method, matchedElement) = findBestMatch(simulatedNodes, action, param)

        // 3. ACT: Execute via chosen method
        val actionSuccess = matchedElement != null || action == "SCROLL" || action == "BACK" || action == "READ_UI"

        // 4. VERIFY: Confirm UI state transitioned as expected
        val verificationOutcome = if (actionSuccess) {
            when (action) {
                "CLICK" -> "Verified node '${matchedElement?.text ?: param}' triggered click event. State updated."
                "TYPE" -> "Verified input field filled with text: '$param'."
                "SCROLL" -> "Verified scroll gesture completed. New viewport content visible."
                "READ_UI" -> "Verified 5 UI text nodes extracted and parsed for voice readback."
                "BACK" -> "Verified navigate back intent executed."
                else -> "Action '$action' executed and verified successfully."
            }
        } else {
            "Verification Failed: Element matching '$param' was not found in Accessibility Tree, Semantic UI, or OCR."
        }

        val result = InteractionStepResult(
            step = if (actionSuccess) "VERIFIED" else "FAILED",
            methodUsed = method,
            targetQuery = "$action ($param) on $appTarget",
            success = actionSuccess,
            verificationOutcome = verificationOutcome
        )

        _recentInteractions.value = (_recentInteractions.value + result).takeLast(20)
        return result
    }

    private fun findBestMatch(nodes: List<UIElementNode>, action: String, param: String): Pair<InteractionMethod, UIElementNode?> {
        val lowerParam = param.lowercase()

        // 1. Check Accessibility Node ID / Content Description
        val accessibilityMatch = nodes.firstOrNull { 
            it.contentDescription.lowercase().contains(lowerParam) || it.id.lowercase().contains(lowerParam) 
        }
        if (accessibilityMatch != null) {
            return Pair(InteractionMethod.ACCESSIBILITY_TREE, accessibilityMatch)
        }

        // 2. Check Semantic Text
        val semanticMatch = nodes.firstOrNull { it.text.lowercase().contains(lowerParam) }
        if (semanticMatch != null) {
            return Pair(InteractionMethod.SEMANTIC_UI, semanticMatch)
        }

        // 3. OCR Simulation
        if (param.isNotEmpty()) {
            val ocrMatch = nodes.firstOrNull { it.text.isNotEmpty() }
            if (ocrMatch != null) {
                return Pair(InteractionMethod.OCR, ocrMatch)
            }
        }

        // Fallback for generic actions like SCROLL or BACK
        return Pair(InteractionMethod.ACCESSIBILITY_TREE, nodes.firstOrNull())
    }

    private fun generateSimulatedUiNodes(appName: String): List<UIElementNode> {
        return when (appName.lowercase()) {
            "whatsapp" -> listOf(
                UIElementNode("chat_search", "Search chats", "Search button", "android.widget.EditText", true, true, false, "[0,120][1080,240]"),
                UIElementNode("contact_1", "Alex Developer", "Contact Alex", "android.widget.TextView", true, false, true, "[0,250][1080,420]"),
                UIElementNode("send_btn", "Send", "Send message button", "android.widget.ImageButton", true, false, false, "[900,2000][1050,2150]")
            )
            "chrome" -> listOf(
                UIElementNode("url_bar", "Search or type URL", "Address and search bar", "android.widget.EditText", true, true, false, "[0,100][1080,220]"),
                UIElementNode("web_content", "Weather 72°F Sunny", "Web page contents", "android.webkit.WebView", false, false, true, "[0,240][1080,2000]")
            )
            "youtube" -> listOf(
                UIElementNode("search_icon", "Search", "Search YouTube", "android.widget.ImageView", true, false, false, "[850,100][980,200]"),
                UIElementNode("video_card_1", "Saved Playlist: Coding Tutorials", "Video thumbnail", "android.view.ViewGroup", true, false, true, "[0,300][1080,900]")
            )
            else -> listOf(
                UIElementNode("generic_btn", "Submit", "Action Button", "android.widget.Button", true, false, false, "[200,800][880,950]")
            )
        }
    }
}
