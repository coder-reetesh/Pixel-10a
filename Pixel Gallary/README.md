# Smart App Lock — Pixel 10a

**Developed by Reetesh Mahapatra**

A Kotlin Android starter project designed to build in GitHub Actions without Android Studio. It follows the system light/dark theme.

## Included in this MVP

- Accessibility-service foreground app detection (user must explicitly enable it).
- Protected package list entered by package name.
- AndroidX BiometricPrompt using enrolled strong biometric and device credential fallback.
- Custom 4–8 digit PIN fallback.
- Automatic relock timeout options: 5, 15, 30, 60 seconds.
- Four failed custom-PIN entries trigger a front-camera capture activity, if the user grants camera permission and the device camera permits it.
- Captured photo is saved to `Pictures/SmartAppLock` with a timestamp in its filename.
- Recovery-event HTTPS client scaffold; configure your own backend endpoint.
- Secure-window flag on the lock screen to discourage screenshots.

## Build APK using GitHub (no Android Studio)

1. Create/sign in to a GitHub account.
2. Create a new **public or private** repository named `PixelSmartAppLock`.
3. Upload the contents of this project ZIP to the repository root (not the ZIP itself).
4. Open the repository's **Actions** tab and enable GitHub Actions if asked.
5. Select **Build Android APK** and choose **Run workflow**.
6. Wait for the workflow to finish successfully.
7. Open the completed workflow run, scroll to **Artifacts**, and download `smart-app-lock-debug-apk`.
8. Extract the artifact ZIP and copy `app-debug.apk` to your Pixel 10a.
9. Open the APK on the phone and allow installation from that source when Android asks.

The APK is a debug-signed test build. For public distribution, create a release keystore and configure signing secrets in GitHub. Never commit the keystore or passwords.

## First-time setup on Pixel

1. Install and open Smart App Lock.
2. Add target apps by package name. Example: WhatsApp is commonly `com.whatsapp`; verify package names for your installed apps.
3. Set your custom PIN and recovery email.
4. Choose the relock delay.
5. Open Android Settings → Accessibility → Downloaded apps / Installed apps → Smart App Lock → Allow.
6. Grant camera permission when the intruder-capture screen requests it.
7. Test with a non-critical app first.

## Important Android limitations

- **Device authentication:** The app invokes Android BiometricPrompt. It never reads, stores, or learns the device PIN, password, pattern, or fingerprint data. Android chooses which enrolled methods are available.
- **App monitoring:** Android does not provide an ordinary third-party app with a guaranteed, tamper-proof app-lock API. This MVP uses an AccessibilityService to observe window/package changes. The user must explicitly enable it. OEM and Android background-start restrictions can interrupt the lock overlay. It is not equivalent to a privileged/system app.
- **Lock-screen coverage:** There can be a short transition before the lock activity appears. Some system, split-screen, picture-in-picture, work-profile, or OEM flows may not be covered.
- **Notification privacy:** This MVP does not hide other apps' notifications. Notification-listener access is separate, sensitive, and cannot guarantee suppression of every heads-up, lock-screen, wearable, or system notification. Configure Android's own notification privacy settings for sensitive apps.
- **Failed fingerprint attempts:** Android does not disclose every failed system biometric attempt to third-party apps. Only custom PIN failures inside this app are counted.
- **Photo capture:** Capture is attempted from a visible activity after four custom-PIN failures, with explicit camera permission. Android may deny camera access, the front camera may be absent/in use, or the activity may be interrupted. No silent/background camera capture is attempted. Timestamp is embedded in the filename; MediaStore maintains its own date metadata.
- **Recovery email:** The included client is a placeholder until you deploy and configure a trusted HTTPS backend. Do not put SMTP passwords or private API secrets in the APK. The example backend is not included as a production-ready identity system. For production use Firebase Authentication + App Check or an equivalent authenticated backend, rate limits, verified-email enrollment, abuse controls, and signed requests.
- **PIN storage:** This starter stores the custom PIN in app-private SharedPreferences for demonstration. Before production, replace it with a salted, memory-hard password hash (Argon2id/scrypt/PBKDF2 with suitable parameters) and Android Keystore-protected key material. Do not use this MVP to protect high-value data.
- **Android 17+:** The project currently compiles against Android SDK 35 and targets API 35. This is a baseline, not a certification for Android 17. When Android 17 SDK is installed/available in GitHub's runner, update `compileSdk` and `targetSdk`, then test all permission and background-launch behavior on the actual OS.
- **No uninstall protection:** A user with device access can disable Accessibility, force-stop, or uninstall this app. Do not rely on it as enterprise-grade device security.

## Recovery backend configuration

In `RecoveryClient.kt`, replace `ENDPOINT` with your HTTPS endpoint. The backend must accept JSON fields:
- `recoveryEmail`
- `event`
- `targetPackage`
- `failedAttemptCount`
- `occurredAtUtc`

Verify the email address before sending alerts. Add authentication, rate limiting, validation, abuse detection, and a privacy policy before real use. The current app deliberately sends no email until you configure a real endpoint.

## Package details

- Application ID: `com.reetesh.smartapplock`
- Min SDK: 26
- Compile / target SDK: 35
- Language: Kotlin
- Build: Gradle / GitHub Actions
