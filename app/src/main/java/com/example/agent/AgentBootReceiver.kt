package com.example.agent

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Restarts the AgentForegroundService after device reboot so scheduled routines
 * and background monitoring remain active.
 */
class AgentBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.i("AgentBootReceiver", "Device boot completed; starting AgentForegroundService.")
            try {
                AgentForegroundService.start(context)
            } catch (e: Exception) {
                Log.w("AgentBootReceiver", "Unable to start foreground service on boot: ${e.message}")
            }
        }
    }
}
