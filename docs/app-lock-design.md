# App lock

A local screen lock for Monogram, using the device's own authentication. Implemented in this batch;
this file describes what shipped, what it deliberately does not do, and what is next.

## What it is

A screen lock: when enabled, the app asks for the device credential (PIN, pattern, password, or the
biometric the device's own lock screen offers) before showing account content.

It is **not** encryption. Nothing is encrypted with a key derived from the credential, the app never
sees the credential, and the device does the matching. The app sandbox already protects app data at
rest; an attacker with root or ADB access is outside what this feature can do. The lock screen says
this in one line rather than letting the user assume more.

## What shipped

- `core/common/AppLockPolicy.kt`: `AppLockTimeout` and `shouldLock`, the decision as a pure function
  over monotonic time. Unit tested in `AppLockPolicyTest`.
- `core/ui/AppLockSettings.kt`: the two preferences, `enabled` and `timeout`, plus `canEnable`, which
  is false when the device has no secure lock screen.
- `core/ui/components/AppLockGate.kt`: the gate. While locked the content is **not composed**, so
  nothing behind it renders, is read by accessibility services, or refreshes on screen.
- `app/root/RootContent.kt`: the gate wraps the root playback content, above the navigation host.
- `feature/settings`: an App lock tile with a switch and a "lock after" selector.

Authentication uses `KeyguardManager.createConfirmDeviceCredentialIntent` through
`ActivityResultContracts.StartActivityForResult`: one code path on every supported API level, no new
dependency, and the confirmation screen is the system's own. The device credential screen already
offers biometric unlock where the device allows it.

## Authentication, and why not BiometricPrompt first

The design originally preferred `android.hardware.biometrics.BiometricPrompt` (API 28+) for
biometric-first authentication. It is still the right second step, and it fits this app without
changing the activity hierarchy, because the platform class takes a `Context` and does not need the
`FragmentActivity` the androidx wrapper requires. It did not ship first for two reasons:

- `setAllowedAuthenticators(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)` only exists from API 30, so it
  needs a per-level matrix (30+, 28-29 with biometrics only plus a keyguard fallback, 24-27 keyguard
  only) rather than one path.
- A wrong guess in that matrix fails at runtime on a device we cannot test, while the keyguard intent
  is one call that either works or returns null.

## Enabling it

- The switch refuses to turn on when `KeyguardManager.isDeviceSecure` is false, and says why. A lock
  that opens on a swipe would be worse than no lock.
- The timeout selector offers immediately, 30 s, 1 min, 5 min, 1 h, and "when the app is closed".
- Enabling it locks the app immediately, which is the safe direction.

## State

- `unlocked` and `leftForegroundAtElapsed` live in memory only. They are never written to
  preferences or saved state, so a restarted process always starts locked.
- Timestamps come from `SystemClock.elapsedRealtime`, so changing the wall clock cannot unlock the
  app; a timestamp from the future is treated as expired and locks.
- `ON_STOP` records when the app left the foreground. `ON_START` evaluates the policy and locks when
  the timeout has passed.

## Entry points

- `app/src/main/AndroidManifest.xml` declares exactly one exported activity, `MainActivity`, which
  carries the launcher filter, the `VIEW` deep links and `SEND`/`SEND_MULTIPLE`. Every way into the
  app therefore passes through the gate above the navigation host: launcher, a `tg://` link, a link
  from another app, a share from another app.
- **A new exported activity would bypass the gate.** Anything added later that can render account
  content must either live inside the gated activity or apply the gate itself.
- The signed-out state is not gated: there is no account content to hide, and asking for the lock
  before login would be noise.

## Limits, stated on the lock screen

- **Notification previews.** The shade is drawn by the system. If a preview is visible on the lock
  screen, this feature does not hide it; that belongs to notification settings.
- **Media controls.** `MonogramMediaSessionService` is exported for `MediaSessionService`, so playback
  metadata appears in the system media notification while the app is locked.

## Not included, and next

- **Recents thumbnail.** `FLAG_SECURE` and, on API 33+, snapshot suppression belong in the activity.
  They are not in this batch: the flag also blocks user screenshots, which is a product decision, and
  it needs a change in `MainActivity` rather than in the gate.
- **Biometric-first prompt** on API 30+ with the keyguard path as fallback.
- **Per-account locking.** The lock protects the app, not an account. Whether switching accounts
  should ask again is a product question.
