package com.example.agent

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Floating HUD overlay (`SYSTEM_ALERT_WINDOW`) that shows live agent status over other apps
 * and provides a 1-tap Emergency Stop button.
 */
class AgentOverlayManager(
    private val context: Context,
    private val onStopClicked: () -> Unit
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var overlayView: LinearLayout? = null
    private var statusTextView: TextView? = null

    fun show(initialStatus: String = "Agent Active") {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
            return
        }
        mainHandler.post {
            if (overlayView != null) {
                updateStatus(initialStatus)
                return@post
            }
            try {
                val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    @Suppress("DEPRECATION")
                    WindowManager.LayoutParams.TYPE_PHONE
                }

                val params = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    layoutType,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                    x = 32
                    y = 140
                }

                val container = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(28, 16, 20, 16)
                    background = GradientDrawable().apply {
                        setColor(Color.parseColor("#E6121826"))
                        cornerRadius = 48f
                        setStroke(2, Color.parseColor("#00E5FF"))
                    }
                }

                val statusTv = TextView(context).apply {
                    text = initialStatus
                    setTextColor(Color.WHITE)
                    textSize = 12f
                    setPadding(0, 0, 20, 0)
                }

                val stopBtn = Button(context).apply {
                    text = "STOP"
                    textSize = 11f
                    setTextColor(Color.WHITE)
                    setPadding(18, 6, 18, 6)
                    minWidth = 0
                    minHeight = 0
                    background = GradientDrawable().apply {
                        setColor(Color.parseColor("#E53935"))
                        cornerRadius = 32f
                    }
                    setOnClickListener {
                        onStopClicked()
                    }
                }

                container.addView(statusTv)
                container.addView(stopBtn)

                var initialX = 0
                var initialY = 0
                var initialTouchX = 0f
                var initialTouchY = 0f

                container.setOnTouchListener { _, event ->
                    when (event.action) {
                        MotionEvent.ACTION_DOWN -> {
                            initialX = params.x
                            initialY = params.y
                            initialTouchX = event.rawX
                            initialTouchY = event.rawY
                            true
                        }
                        MotionEvent.ACTION_MOVE -> {
                            params.x = initialX + (event.rawX - initialTouchX).toInt()
                            params.y = initialY + (event.rawY - initialTouchY).toInt()
                            windowManager?.updateViewLayout(container, params)
                            true
                        }
                        else -> false
                    }
                }

                windowManager?.addView(container, params)
                overlayView = container
                statusTextView = statusTv
            } catch (e: Exception) {
                Log.w(TAG, "Failed to show floating HUD overlay: ${e.message}")
            }
        }
    }

    fun updateStatus(status: String) {
        mainHandler.post {
            statusTextView?.text = status
        }
    }

    fun hide() {
        mainHandler.post {
            val view: View = overlayView ?: return@post
            try {
                windowManager?.removeView(view)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to remove floating HUD overlay: ${e.message}")
            } finally {
                overlayView = null
                statusTextView = null
            }
        }
    }

    companion object {
        private const val TAG = "AgentOverlayManager"
    }
}
