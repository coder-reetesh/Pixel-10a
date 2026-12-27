package com.reetesh.smartapplock

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class AppMonitorService : AccessibilityService() {
    private var lastPromptedPackage: String? = null

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName) {
            lastPromptedPackage = null
            return
        }
        if (pkg !in SecurePrefs.lockedPackages(this)) {
            lastPromptedPackage = null
            return
        }
        if (SecurePrefs.unlockUntil(this, pkg) > System.currentTimeMillis()) return
        if (lastPromptedPackage == pkg) return
        lastPromptedPackage = pkg
        val intent = Intent(this, LockActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(LockActivity.EXTRA_TARGET_PACKAGE, pkg)
        }
        try { startActivity(intent) } catch (_: Exception) { lastPromptedPackage = null }
    }

    override fun onInterrupt() { lastPromptedPackage = null }
}
