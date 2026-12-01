package org.openfocus.app.admin

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

/**
 * Handles Device Admin events.
 * During an active strict-mode session the user cannot uninstall Open Focus
 * without first disabling Device Admin in Android Settings — matching Regain's
 * uninstall-prevention behaviour.
 */
class FocusDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        Toast.makeText(context, "Open Focus: uninstall protection enabled", Toast.LENGTH_SHORT).show()
    }

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        val prefs = context.getSharedPreferences("focus_timer_state", Context.MODE_PRIVATE)
        val isRunning = prefs.getBoolean("is_running", false)
        return if (isRunning) {
            "A strict focus session is active. Stop your session first before removing Open Focus protection."
        } else {
            "Disabling Device Admin will remove uninstall protection for Open Focus."
        }
    }

    override fun onDisabled(context: Context, intent: Intent) {
        Toast.makeText(context, "Open Focus: uninstall protection removed", Toast.LENGTH_SHORT).show()
    }
}
