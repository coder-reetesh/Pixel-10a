package com.reetesh.smartapplock

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var packageInput: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
        }
        root.addView(TextView(this).apply {
            text = "Smart App Lock\nDeveloped by Reetesh Mahapatra"
            textSize = 23f
        })
        root.addView(TextView(this).apply {
            text = "Add apps by Android package name (example: com.whatsapp). Enable the monitor below."
            textSize = 14f
            setPadding(0, 18, 0, 12)
        })
        packageInput = EditText(this).apply { hint = "App package name" }
        root.addView(packageInput)
        root.addView(Button(this).apply {
            text = "Add app to lock list"
            setOnClickListener {
                val value = packageInput.text.toString().trim()
                if (value.isNotBlank() && value != packageName) {
                    val set = SecurePrefs.lockedPackages(this@MainActivity)
                    set.add(value)
                    SecurePrefs.savePackages(this@MainActivity, set)
                    refresh()
                    packageInput.text.clear()
                } else toast("Enter a valid package name")
            }
        })
        root.addView(Button(this).apply {
            text = "Open Accessibility permission settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "Set automatic relock time"
            setOnClickListener { chooseTimeout() }
        })
        root.addView(Button(this).apply {
            text = "Set / change custom PIN"
            setOnClickListener { setPinDialog() }
        })
        val email = EditText(this).apply {
            hint = "Recovery email address"
            setText(SecurePrefs.recoveryEmail(this@MainActivity))
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        }
        root.addView(email)
        root.addView(Button(this).apply {
            text = "Save recovery email"
            setOnClickListener {
                SecurePrefs.setRecoveryEmail(this@MainActivity, email.text.toString().trim())
                toast("Recovery email saved on this device")
            }
        })
        status = TextView(this).apply { setPadding(0, 20, 0, 0) }
        root.addView(status)
        setContentView(ScrollView(this).apply { addView(root) })
        refresh()
    }

    private fun refresh() {
        val apps = SecurePrefs.lockedPackages(this)
        status.text = "Protected packages:\n" + if (apps.isEmpty()) "None yet" else apps.joinToString("\n")
        status.append("\n\nRelock delay: ${SecurePrefs.timeoutMs(this) / 1000} seconds")
        status.append("\nCustom PIN: " + if (SecurePrefs.customPin(this) == null) "Not set" else "Configured")
    }

    private fun chooseTimeout() {
        val options = arrayOf("5 seconds", "15 seconds", "30 seconds", "1 minute")
        val values = longArrayOf(5_000, 15_000, 30_000, 60_000)
        android.app.AlertDialog.Builder(this).setTitle("Automatic relock")
            .setItems(options) { _, which -> SecurePrefs.setTimeout(this, values[which]); refresh() }
            .show()
    }

    private fun setPinDialog() {
        val input = EditText(this).apply {
            hint = "Choose a new 4–8 digit PIN"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        android.app.AlertDialog.Builder(this).setTitle("Set custom PIN").setView(input)
            .setPositiveButton("Save") { _, _ ->
                val pin = input.text.toString()
                if (pin.length in 4..8) {
                    SecurePrefs.setPin(this, pin)
                    refresh()
                    toast("PIN saved")
                } else toast("PIN must contain 4–8 digits")
            }.setNegativeButton("Cancel", null).show()
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
}
