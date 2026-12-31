package com.example.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Path
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.data.model.ActionTarget
import com.example.data.model.Bounds
import com.example.data.model.ScreenState
import com.example.data.model.UIElement
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayOutputStream
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

class AgentAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var scanJob: Job? = null
    private val isScanInFlight = AtomicBoolean(false)

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        _isServiceActive.value = true
        startHighFrequencyScan(scanIntervalMs.value)
        Log.i(TAG, "AgentAccessibilityService connected (high-frequency scan active at ${scanIntervalMs.value}ms).")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString()
        if (!pkg.isNullOrBlank() && pkg != currentPackage.value) {
            _currentPackage.value = pkg
        }
        if (_isHighFrequencyScanEnabled.value) {
            scanAndPublishScreenState()
        }
    }

    override fun onInterrupt() {
        Log.w(TAG, "Accessibility Service interrupted.")
    }

    override fun onUnbind(intent: Intent?): Boolean {
        stopHighFrequencyScan()
        serviceScope.cancel()
        instance = null
        _isServiceActive.value = false
        Log.i(TAG, "AgentAccessibilityService unbound.")
        return super.onUnbind(intent)
    }

    @Synchronized
    fun startHighFrequencyScan(intervalMs: Long = 1L) {
        val clampedInterval = intervalMs.coerceAtLeast(1L)
        _scanIntervalMs.value = clampedInterval
        _isHighFrequencyScanEnabled.value = true
        scanJob?.cancel()
        scanJob = serviceScope.launch {
            while (isActive && _isHighFrequencyScanEnabled.value) {
                scanAndPublishScreenState()
                delay(_scanIntervalMs.value.coerceAtLeast(1L))
            }
        }
        Log.i(TAG, "Started high-frequency screen scan every ${clampedInterval}ms")
    }

    @Synchronized
    fun stopHighFrequencyScan() {
        _isHighFrequencyScanEnabled.value = false
        scanJob?.cancel()
        scanJob = null
    }

    private fun scanAndPublishScreenState() {
        if (!isScanInFlight.compareAndSet(false, true)) return
        try {
            val state = captureLiveScreenState()
            if (state.elements.isNotEmpty() || state.packageName.isNotBlank()) {
                _liveScreenState.value = state
            }
        } finally {
            isScanInFlight.set(false)
        }
    }

    /**
     * Continuously scans the live screen at millisecond intervals until the target button/element
     * appears, then immediately presses it via AccessibilityNodeInfo action or tap gesture.
     */
    suspend fun awaitAndClickTarget(
        target: ActionTarget,
        timeoutMs: Long = 1500L,
        scanIntervalMs: Long = _scanIntervalMs.value
    ): Boolean {
        val interval = scanIntervalMs.coerceAtLeast(1L)
        val deadline = System.currentTimeMillis() + timeoutMs.coerceAtLeast(1L)

        while (System.currentTimeMillis() <= deadline) {
            if (findAndClickElement(target.text, target.contentDescription, target.resourceId)) {
                return true
            }

            val liveScreen = captureLiveScreenState()
            _liveScreenState.value = liveScreen
            val match = UIElementFinder.findBestMatch(target, liveScreen.elements)
            if (match != null) {
                val tapped = performTapGesture(
                    match.bounds.centerX.toFloat(),
                    match.bounds.centerY.toFloat()
                )
                if (tapped) return true
            }

            delay(interval)
        }

        if (target.x != null && target.y != null) {
            return performTapGesture(target.x, target.y)
        }
        return false
    }

    /**
     * Waits reactively for a new screen state (or target package launch) instead of a fixed sleep.
     */
    suspend fun awaitScreenChange(
        previousTimestamp: Long,
        expectedPackage: String? = null,
        timeoutMs: Long = 800L
    ): ScreenState {
        val observed = withTimeoutOrNull(timeoutMs.coerceAtLeast(1L)) {
            liveScreenState.first { state ->
                val packageMatched = expectedPackage.isNullOrBlank() ||
                    state.packageName.equals(expectedPackage, ignoreCase = true)
                state.timestamp > previousTimestamp && packageMatched && state.elements.isNotEmpty()
            }
        }
        return observed ?: captureLiveScreenState().also { _liveScreenState.value = it }
    }

    /**
     * Captures a compressed JPEG Base64 screenshot (API 30+) for multimodal visual grounding.
     */
    suspend fun captureScreenshotBase64(maxWidth: Int = 720, quality: Int = 60): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return suspendCancellableCoroutine { continuation ->
            try {
                takeScreenshot(
                    Display.DEFAULT_DISPLAY,
                    mainExecutor,
                    object : TakeScreenshotCallback {
                        override fun onSuccess(screenshot: ScreenshotResult) {
                            val hardwareBuffer = screenshot.hardwareBuffer
                            var rawBitmap: Bitmap? = null
                            var scaledBitmap: Bitmap? = null
                            try {
                                rawBitmap = Bitmap.wrapHardwareBuffer(hardwareBuffer, screenshot.colorSpace)
                                if (rawBitmap == null) {
                                    continuation.resume(null)
                                    return
                                }
                                val softBitmap = rawBitmap.copy(Bitmap.Config.ARGB_8888, false)
                                rawBitmap.recycle()
                                rawBitmap = softBitmap

                                val finalBitmap = if (softBitmap.width > maxWidth) {
                                    val ratio = maxWidth.toFloat() / softBitmap.width.toFloat()
                                    val targetH = (softBitmap.height * ratio).toInt().coerceAtLeast(1)
                                    Bitmap.createScaledBitmap(softBitmap, maxWidth, targetH, true).also {
                                        scaledBitmap = it
                                    }
                                } else {
                                    softBitmap
                                }

                                val out = ByteArrayOutputStream()
                                finalBitmap.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(20, 95), out)
                                continuation.resume(Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP))
                            } catch (e: Exception) {
                                Log.w(TAG, "Screenshot encoding failed: ${e.message}")
                                continuation.resume(null)
                            } finally {
                                scaledBitmap?.recycle()
                                rawBitmap?.recycle()
                                hardwareBuffer.close()
                            }
                        }

                        override fun onFailure(errorCode: Int) {
                            Log.w(TAG, "takeScreenshot failed with errorCode=$errorCode")
                            continuation.resume(null)
                        }
                    }
                )
            } catch (e: Exception) {
                Log.w(TAG, "takeScreenshot exception: ${e.message}")
                continuation.resume(null)
            }
        }
    }

    /**
     * Continuously scans the live screen at millisecond intervals until the target input field
     * appears, focuses it if needed, and types the requested text.
     */
    suspend fun awaitAndTypeTarget(
        textToType: String,
        target: ActionTarget?,
        timeoutMs: Long = 1500L,
        scanIntervalMs: Long = _scanIntervalMs.value
    ): Boolean {
        val interval = scanIntervalMs.coerceAtLeast(1L)
        val deadline = System.currentTimeMillis() + timeoutMs.coerceAtLeast(1L)

        while (System.currentTimeMillis() <= deadline) {
            if (findAndTypeText(textToType, target?.text, target?.contentDescription, target?.resourceId)) {
                return true
            }

            if (target != null) {
                val liveScreen = captureLiveScreenState()
                _liveScreenState.value = liveScreen
                val match = UIElementFinder.findBestMatch(target, liveScreen.elements)
                if (match != null) {
                    performTapGesture(
                        match.bounds.centerX.toFloat(),
                        match.bounds.centerY.toFloat()
                    )
                    delay(150)
                    if (findAndTypeText(textToType, target.text, target.contentDescription, target.resourceId) ||
                        findAndTypeText(textToType)
                    ) {
                        return true
                    }
                }
            }

            delay(interval)
        }
        return false
    }

    /**
     * Waits reactively for a new screen state (or target package launch) instead of a fixed sleep.
     */
    suspend fun awaitScreenChange(
        previousTimestamp: Long,
        expectedPackage: String? = null,
        timeoutMs: Long = 800L
    ): ScreenState {
        val observed = withTimeoutOrNull(timeoutMs.coerceAtLeast(1L)) {
            liveScreenState.first { state ->
                val packageMatched = expectedPackage.isNullOrBlank() ||
                    state.packageName.equals(expectedPackage, ignoreCase = true)
                state.timestamp > previousTimestamp && packageMatched && state.elements.isNotEmpty()
            }
        }
        return observed ?: captureLiveScreenState().also { _liveScreenState.value = it }
    }

    /**
     * Captures a compressed JPEG Base64 screenshot (API 30+) for multimodal visual grounding.
     */
    suspend fun captureScreenshotBase64(maxWidth: Int = 720, quality: Int = 60): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return suspendCancellableCoroutine { continuation ->
            try {
                takeScreenshot(
                    Display.DEFAULT_DISPLAY,
                    mainExecutor,
                    object : TakeScreenshotCallback {
                        override fun onSuccess(screenshot: ScreenshotResult) {
                            val hardwareBuffer = screenshot.hardwareBuffer
                            var rawBitmap: Bitmap? = null
                            var scaledBitmap: Bitmap? = null
                            try {
                                rawBitmap = Bitmap.wrapHardwareBuffer(hardwareBuffer, screenshot.colorSpace)
                                if (rawBitmap == null) {
                                    continuation.resume(null)
                                    return
                                }
                                val softBitmap = rawBitmap.copy(Bitmap.Config.ARGB_8888, false)
                                rawBitmap.recycle()
                                rawBitmap = softBitmap

                                val finalBitmap = if (softBitmap.width > maxWidth) {
                                    val ratio = maxWidth.toFloat() / softBitmap.width.toFloat()
                                    val targetH = (softBitmap.height * ratio).toInt().coerceAtLeast(1)
                                    Bitmap.createScaledBitmap(softBitmap, maxWidth, targetH, true).also {
                                        scaledBitmap = it
                                    }
                                } else {
                                    softBitmap
                                }

                                val out = ByteArrayOutputStream()
                                finalBitmap.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(20, 95), out)
                                continuation.resume(Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP))
                            } catch (e: Exception) {
                                Log.w(TAG, "Screenshot encoding failed: ${e.message}")
                                continuation.resume(null)
                            } finally {
                                scaledBitmap?.recycle()
                                rawBitmap?.recycle()
                                hardwareBuffer.close()
                            }
                        }

                        override fun onFailure(errorCode: Int) {
                            Log.w(TAG, "takeScreenshot failed with errorCode=$errorCode")
                            continuation.resume(null)
                        }
                    }
                )
            } catch (e: Exception) {
                Log.w(TAG, "takeScreenshot exception: ${e.message}")
                continuation.resume(null)
            }
        }
    }

    fun captureLiveScreenState(): ScreenState {
        val rootNode = rootInActiveWindow ?: return ScreenState()
        return try {
            val elements = mutableListOf<UIElement>()
            traverseNode(rootNode, elements)
            val pkg = rootNode.packageName?.toString() ?: _currentPackage.value

            val displayMetrics = resources.displayMetrics
            ScreenState(
                packageName = pkg,
                activityName = "",
                elements = elements,
                screenWidth = displayMetrics.widthPixels,
                screenHeight = displayMetrics.heightPixels,
                timestamp = System.currentTimeMillis()
            )
        } finally {
            rootNode.recycle()
        }
    }

    private fun traverseNode(node: AccessibilityNodeInfo, list: MutableList<UIElement>) {
        val rect = Rect()
        node.getBoundsInScreen(rect)

        val text = node.text?.toString() ?: ""
        val contentDesc = node.contentDescription?.toString() ?: ""
        val viewId = node.viewIdResourceName ?: ""
        val className = node.className?.toString() ?: ""

        if (text.isNotBlank() || contentDesc.isNotBlank() || node.isClickable || node.isEditable) {
            list.add(
                UIElement(
                    id = "el_${list.size}",
                    text = text,
                    contentDescription = contentDesc,
                    resourceId = viewId,
                    className = className,
                    packageName = node.packageName?.toString() ?: "",
                    bounds = Bounds(rect.left, rect.top, rect.right, rect.bottom),
                    isClickable = node.isClickable,
                    isEditable = node.isEditable,
                    isScrollable = node.isScrollable,
                    isFocused = node.isFocused,
                    isSelected = node.isSelected,
                    isEnabled = node.isEnabled
                )
            )
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            traverseNode(child, list)
            child.recycle()
        }
    }

    suspend fun performTapGesture(x: Float, y: Float, holdDurationMs: Long = 80L): Boolean =
        suspendCancellableCoroutine { continuation ->
            val path = Path().apply {
                moveTo(x, y)
            }
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, holdDurationMs.coerceIn(50L, 2000L)))
                .build()

            val callback = object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    continuation.resume(true)
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    continuation.resume(false)
                }
            }
            val dispatched = dispatchGesture(gesture, callback, null)
            if (!dispatched) {
                continuation.resume(false)
            }
        }

    suspend fun performLongPressGesture(x: Float, y: Float, durationMs: Long = 650L): Boolean {
        return performTapGesture(x, y, holdDurationMs = durationMs.coerceAtLeast(500L))
    }

    suspend fun awaitAndLongPressTarget(
        target: ActionTarget,
        timeoutMs: Long = 1500L,
        scanIntervalMs: Long = _scanIntervalMs.value
    ): Boolean {
        val interval = scanIntervalMs.coerceAtLeast(1L)
        val deadline = System.currentTimeMillis() + timeoutMs.coerceAtLeast(1L)
        while (System.currentTimeMillis() <= deadline) {
            val liveScreen = captureLiveScreenState()
            _liveScreenState.value = liveScreen
            val match = UIElementFinder.findBestMatch(target, liveScreen.elements)
            if (match != null) {
                return performLongPressGesture(match.bounds.centerX.toFloat(), match.bounds.centerY.toFloat())
            }
            delay(interval)
        }
        return if (target.x != null && target.y != null) {
            performLongPressGesture(target.x, target.y)
        } else {
            false
        }
    }

    fun performPasteOnFocusedOrTarget(
        textToPaste: String,
        target: ActionTarget? = null
    ): Boolean {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as? android.content.ClipboardManager ?: return false
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("agent_paste", textToPaste))
        val root = rootInActiveWindow ?: return false
        var node: AccessibilityNodeInfo? = null
        return try {
            node = if (target != null) {
                findMatchingNode(root, target.text, target.contentDescription, target.resourceId)
            } else null
            if (node == null) {
                node = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
            }
            node?.performAction(AccessibilityNodeInfo.ACTION_PASTE) ?: false
        } finally {
            if (node != null && node !== root) node.recycle()
            root.recycle()
        }
    }

    fun performImeEnter(): Boolean {
        val root = rootInActiveWindow ?: return false
        val focused = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
        return try {
            if (focused != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                focused.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.id)
            } else {
                false
            }
        } finally {
            focused?.recycle()
            root.recycle()
        }
    }

    suspend fun performSwipeGesture(startX: Float, startY: Float, endX: Float, endY: Float, durationMs: Long): Boolean =
        suspendCancellableCoroutine { continuation ->
            val path = Path().apply {
                moveTo(startX, startY)
                lineTo(endX, endY)
            }
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs.coerceIn(100, 1000)))
                .build()

            val callback = object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    continuation.resume(true)
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    continuation.resume(false)
                }
            }
            val dispatched = dispatchGesture(gesture, callback, null)
            if (!dispatched) {
                continuation.resume(false)
            }
        }

    fun findAndClickElement(
        targetText: String? = null,
        targetDesc: String? = null,
        targetResId: String? = null
    ): Boolean {
        val root = rootInActiveWindow ?: return false
        var node: AccessibilityNodeInfo? = null
        return try {
            node = findMatchingNode(root, targetText, targetDesc, targetResId)
            if (node != null) {
                clickNodeOrParent(node)
            } else {
                false
            }
        } finally {
            if (node != null && node !== root) {
                node.recycle()
            }
            root.recycle()
        }
    }

    fun findAndTypeText(
        textToType: String,
        targetText: String? = null,
        targetDesc: String? = null,
        targetResId: String? = null
    ): Boolean {
        val root = rootInActiveWindow ?: return false
        var node: AccessibilityNodeInfo? = null
        return try {
            node = findMatchingNode(root, targetText, targetDesc, targetResId)
                ?: root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
            if (node != null) {
                val arguments = Bundle().apply {
                    putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, textToType)
                }
                node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)
            } else {
                false
            }
        } finally {
            if (node != null && node !== root) {
                node.recycle()
            }
            root.recycle()
        }
    }

    private fun clickNodeOrParent(node: AccessibilityNodeInfo): Boolean {
        var current: AccessibilityNodeInfo? = node
        while (current != null) {
            if (current.isClickable) {
                val result = current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                if (current !== node) current.recycle()
                return result
            }
            val next = current.parent
            if (current !== node) current.recycle()
            current = next
        }
        return node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun findMatchingNode(
        root: AccessibilityNodeInfo,
        text: String?,
        desc: String?,
        resId: String?
    ): AccessibilityNodeInfo? {
        if (!text.isNullOrBlank()) {
            val matches = root.findAccessibilityNodeInfosByText(text)
            if (matches.isNotEmpty()) {
                for (i in 1 until matches.size) {
                    matches[i].recycle()
                }
                return matches[0]
            }
        }
        if (!resId.isNullOrBlank()) {
            val matches = root.findAccessibilityNodeInfosByViewId(resId)
            if (matches.isNotEmpty()) {
                for (i in 1 until matches.size) {
                    matches[i].recycle()
                }
                return matches[0]
            }
        }
        // Fallback DFS match
        return dfsMatch(root, text, desc, resId)
    }

    private fun dfsMatch(
        node: AccessibilityNodeInfo,
        text: String?,
        desc: String?,
        resId: String?
    ): AccessibilityNodeInfo? {
        val nodeText = node.text?.toString() ?: ""
        val nodeDesc = node.contentDescription?.toString() ?: ""
        val nodeRes = node.viewIdResourceName ?: ""

        if (text != null && nodeText.contains(text, ignoreCase = true)) return node
        if (desc != null && nodeDesc.contains(desc, ignoreCase = true)) return node
        if (resId != null && nodeRes.contains(resId, ignoreCase = true)) return node

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val match = dfsMatch(child, text, desc, resId)
            if (match != null) {
                if (match !== child) child.recycle()
                return match
            }
            child.recycle()
        }
        return null
    }

    fun executeGlobal(action: Int): Boolean {
        return performGlobalAction(action)
    }

    companion object {
        private const val TAG = "AgentAccessibility"
        var instance: AgentAccessibilityService? = null
            private set

        private val _isServiceActive = MutableStateFlow(false)
        val isServiceActive: StateFlow<Boolean> = _isServiceActive.asStateFlow()

        private val _currentPackage = MutableStateFlow("")
        val currentPackage: StateFlow<String> = _currentPackage.asStateFlow()

        private val _liveScreenState = MutableStateFlow(ScreenState())
        val liveScreenState: StateFlow<ScreenState> = _liveScreenState.asStateFlow()

        private val _isHighFrequencyScanEnabled = MutableStateFlow(true)
        val isHighFrequencyScanEnabled: StateFlow<Boolean> = _isHighFrequencyScanEnabled.asStateFlow()

        private val _scanIntervalMs = MutableStateFlow(1L)
        val scanIntervalMs: StateFlow<Long> = _scanIntervalMs.asStateFlow()
    }
}
