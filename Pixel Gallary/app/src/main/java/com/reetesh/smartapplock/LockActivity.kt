package com.reetesh.smartapplock

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat

class LockActivity : AppCompatActivity() {
    companion object { const val EXTRA_TARGET_PACKAGE = "target_package" }
    private lateinit var target: String
    private lateinit var pin: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        target = intent.getStringExtra(EXTRA_TARGET_PACKAGE) ?: run { finish(); return }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }
        root.addView(TextView(this).apply {
            text = "App locked\nDeveloped by Reetesh Mahapatra"
            textSize = 23f
            gravity = Gravity.CENTER
        })
        root.addView(Button(this).apply {
            text = "Unlock with fingerprint / device credential"
            setOnClickListener { authenticate() }
        })
        pin = EditText(this).apply {
            hint = "Custom PIN"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        root.addView(pin)
        root.addView(Button(this).apply {
            text = "Unlock with custom PIN"
            setOnClickListener { checkPin() }
        })
        root.addView(TextView(this).apply {
            text = "After 4 incorrect custom PIN attempts, the app will offer an intruder-photo capture flow, subject to camera permission."
            textSize = 12f
            gravity = Gravity.CENTER
        })
        setContentView(root)
        if (BiometricManager.from(this).canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
            ) == BiometricManager.BIOMETRIC_SUCCESS) authenticate()
    }

    private fun authenticate() {
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = unlock()
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                // Keep the custom PIN fallback visible.
            }
        })
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock protected app")
            .setSubtitle("Verify using your phone's enrolled biometric or device credential")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
            ).build()
        try { prompt.authenticate(info) } catch (_: Exception) { }
    }

    private fun checkPin() {
        val saved = SecurePrefs.customPin(this)
        if (saved != null && pin.text.toString() == saved) {
            SecurePrefs.resetAttempts(this)
            unlock()
        } else {
            val count = SecurePrefs.incrementAttempts(this)
            Toast.makeText(this, "Incorrect PIN ($count failed attempt(s))", Toast.LENGTH_SHORT).show()
            if (count >= 4) {
                startActivity(Intent(this, IntruderCaptureActivity::class.java))
                RecoveryClient.sendAttempt(this, target, count)
            }
        }
    }

    private fun unlock() {
        SecurePrefs.setUnlockUntil(this, target, System.currentTimeMillis() + SecurePrefs.timeoutMs(this))
        finish()
    }
}
