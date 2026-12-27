package com.reetesh.smartapplock

import android.content.Context
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

object RecoveryClient {
    // Set this to your HTTPS backend URL before release. Never embed SMTP credentials in the APK.
    private const val ENDPOINT = "https://YOUR_BACKEND_HOST.example/api/security-event"
    private val client = OkHttpClient()

    fun sendAttempt(context: Context, targetPackage: String, count: Int) {
        val email = SecurePrefs.recoveryEmail(context)
        if (email.isBlank() || ENDPOINT.contains("YOUR_BACKEND_HOST")) return
        Thread {
            try {
                val json = JSONObject().apply {
                    put("recoveryEmail", email)
                    put("event", "four_or_more_custom_pin_failures")
                    put("targetPackage", targetPackage)
                    put("failedAttemptCount", count)
                    put("occurredAtUtc", java.time.Instant.now().toString())
                }
                val body = json.toString().toRequestBody("application/json".toMediaType())
                val request = Request.Builder().url(ENDPOINT).post(body).build()
                client.newCall(request).execute().use { /* response handled by backend logs */ }
            } catch (_: Exception) { }
        }.start()
    }
}
