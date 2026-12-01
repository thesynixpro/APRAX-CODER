package com.aprax.coder.terminal

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

/**
 * Optional Termux:Tasker RUN_COMMAND bridge.
 * Requires Termux installed, allow-external-apps=true, and Termux:Tasker where applicable.
 * The app asks the user to review a command before dispatching it.
 */
class TermuxBridge(private val context: Context) {
    fun isInstalled(): Boolean = try {
        context.packageManager.getPackageInfo("com.termux", 0); true
    } catch (_: PackageManager.NameNotFoundException) { false }

    fun dispatchReviewedCommand(command: String) {
        require(command.isNotBlank() && command.length <= 2000)
        val intent = Intent("com.termux.RUN_COMMAND").apply {
            setClassName("com.termux", "com.termux.app.RunCommandService")
            putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/usr/bin/bash")
            putExtra("com.termux.RUN_COMMAND_ARGUMENTS", arrayOf("-lc", command))
            putExtra("com.termux.RUN_COMMAND_WORKDIR", "/data/data/com.termux/files/home")
            putExtra("com.termux.RUN_COMMAND_BACKGROUND", false)
        }
        context.startForegroundService(intent)
    }
}
