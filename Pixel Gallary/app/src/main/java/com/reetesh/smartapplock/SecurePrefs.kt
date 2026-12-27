package com.reetesh.smartapplock

import android.content.Context

object SecurePrefs {
    private const val FILE = "smart_lock_settings"
    private fun prefs(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun lockedPackages(c: Context): MutableSet<String> =
        prefs(c).getStringSet("locked_packages", emptySet())?.toMutableSet() ?: mutableSetOf()

    fun savePackages(c: Context, values: Set<String>) {
        prefs(c).edit().putStringSet("locked_packages", values.toSet()).apply()
    }

    fun timeoutMs(c: Context): Long = prefs(c).getLong("timeout_ms", 15_000L)
    fun setTimeout(c: Context, ms: Long) { prefs(c).edit().putLong("timeout_ms", ms).apply() }

    fun customPin(c: Context): String? = prefs(c).getString("custom_pin", null)
    fun setPin(c: Context, pin: String) { prefs(c).edit().putString("custom_pin", pin).apply() }

    fun recoveryEmail(c: Context): String = prefs(c).getString("recovery_email", "") ?: ""
    fun setRecoveryEmail(c: Context, email: String) { prefs(c).edit().putString("recovery_email", email).apply() }

    fun unlockUntil(c: Context, packageName: String): Long =
        prefs(c).getLong("unlock_$packageName", 0L)
    fun setUnlockUntil(c: Context, packageName: String, until: Long) {
        prefs(c).edit().putLong("unlock_$packageName", until).apply()
    }

    fun attempts(c: Context): Int = prefs(c).getInt("failed_attempts", 0)
    fun incrementAttempts(c: Context): Int {
        val n = attempts(c) + 1
        prefs(c).edit().putInt("failed_attempts", n).apply()
        return n
    }
    fun resetAttempts(c: Context) { prefs(c).edit().putInt("failed_attempts", 0).apply() }
}
