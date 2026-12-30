package com.saralhome.launcher.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.telephony.TelephonyManager
import com.saralhome.launcher.MainActivity
import com.saralhome.launcher.data.LauncherPrefs

/**
 * Detects when a phone call ends (OFFHOOK -> IDLE) and automatically brings Saral Home
 * back to the front so elderly users never have to press Back.
 *
 * Only calls started from Saral Home are tracked: OFFHOOK marks the call active solely
 * while a short-lived "pending" window (set by ACTION_CALL) is open, and IDLE returns
 * Home only when such a call was actually active. Missed, rejected, failed or unrelated
 * calls therefore never hijack the screen.
 */
class CallStateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return
        val stateStr = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return
        val prefs = LauncherPrefs(context)

        if (!prefs.isAutoReturnAfterCallEnabled()) {
            prefs.clearCallTracking()
            return
        }

        when (stateStr) {
            TelephonyManager.EXTRA_STATE_OFFHOOK -> {
                // Confirm the call only if Saral Home placed it within the pending window.
                if (prefs.hasPendingSaralCall()) {
                    prefs.markSaralCallActive()
                }
            }
            TelephonyManager.EXTRA_STATE_IDLE -> {
                val shouldReturn = prefs.wasSaralCallActive()
                prefs.clearCallTracking()

                if (shouldReturn) {
                    val appContext = context.applicationContext
                    val pendingResult = goAsync()
                    Handler(Looper.getMainLooper()).postDelayed({
                        try {
                            bringHomeToFront(appContext)
                        } finally {
                            pendingResult.finish()
                        }
                    }, RETURN_DELAY_MS)
                }
            }
        }
    }

    companion object {
        private const val RETURN_DELAY_MS = 450L

        fun bringHomeToFront(context: Context) {
            val intent = Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_MAIN
                addCategory(Intent.CATEGORY_HOME)
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                )
            }
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                // Fallback without CATEGORY_HOME if launcher not yet set as default
                val fallback = Intent(context, MainActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    )
                }
                try {
                    context.startActivity(fallback)
                } catch (_: Exception) {
                }
            }
        }
    }
}
