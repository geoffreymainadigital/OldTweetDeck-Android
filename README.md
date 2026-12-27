<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" width="96" height="96" alt="OldTweetDeck Android Icon" />
</p>

<h1 align="center">OldTweetDeck Android</h1>

<p align="center">
  <strong>The classic TweetDeck multi-column experience on Android phones, powered by OldTweetDeck v4.4.1 with a permanent Glassmorphism UI.</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Kotlin-1.9%20%7C%20SDK%2034-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin SDK 34" />
  <img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="MIT License" />
</p>

---

## Screenshots

Captured directly on a **Samsung Galaxy A25 (`SM-A256E`)**:

<p align="center">
  <img src="docs/screenshots/home-dark.png" width="260" alt="Home Timeline (Dark Theme)" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/followers-light.png" width="260" alt="Sidebar & Column View (Light Theme)" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/add-column-dark.png" width="260" alt="Add Column Modal (Dark Theme)" />
</p>

---

## Features

- **Permanent Glassmorphism UI:** Coherent Dark and Light Themes across timelines, sidebar, composer, notifications, messages, search, settings, and modals.
- **Phone-First `52px` Sidebar:** Scrollable multi-column rail supporting 10+ columns, centered navigation icons and profile avatar, and a single separated Add Column (`+`) control.
- **Swipe-Snap Columns:** Full-width mobile columns with smooth horizontal snapping, Home default landing on fresh login, and last-column restoration on restarts.
- **Full-Screen Settings & About:** Sticky 4-tab Settings screen (`General`, `Link Shortening`, `Mute`, `About`) with a fixed `Done` footer, MIT licence details, and built-in open-source licence viewer.
- **Direct Messages:** Inbox loading and background polling routed through X's `/i/api/1.1/dm/inbox_initial_state.json` endpoint with a 12-second stuck-loading Retry safeguard (two-account send/receive verified).
- **In-WebView Authentication & Safe External Links:** X login (username/password + Authenticator 2FA) and Edit Profile stay inside the authenticated WebView while outbound links open in Chrome Custom Tabs.
- **Media Support:** Gallery media uploads (`onShowFileChooser`), media downloads (`DownloadManager`), and fullscreen video playback (`onShowCustomView`).

---

## Android Compatibility

- **Package ID:** `com.oltd.android` (Debug: `com.oltd.android.debug`)
- **Minimum Android Version:** Android 8.0 Oreo (API 26)
- **Target / Compile SDK:** Android 14 (API 34)
- **Form Factor:** Android phones

---

## Download & Installation

1. Download `app-release.apk` from the latest GitHub Release.
2. Verify the SHA-256 checksum listed in the release notes.
3. Install the APK on your Android device (enable *Install unknown apps* if prompted).
4. Sign in with your X username, password, and Authenticator 2FA code.

> Existing `v4.4.1-mobile.1` users can install `v4.4.1-mobile.2` directly as an in-place upgrade without losing their session.

---

## Build from Source

```powershell
# Run JVM unit tests
.\gradlew.bat testDebugUnitTest

# Build Debug APK (app/build/outputs/apk/debug/app-debug.apk)
.\gradlew.bat assembleDebug

# Build Release APK (requires local keystore.properties; not tracked in Git)
.\gradlew.bat assembleRelease
```

---

## Architecture Overview

- **`OtdAssetServer`**: Intercepts `https://x.com/i/tweetdeck` when an `auth_token` cookie is present and serves the local `index.html` shell plus allowlisted scripts and styles on `https://x.com/__otd_assets__/`.
- **`OtdUrlRouter`**: Pure-Kotlin `URI`-based classifier keeping X auth/OAuth flows and Edit Profile inside the WebView while routing outbound links (`t.co`, external websites, `mailto:`, `intent:`) to Chrome Custom Tabs or system apps.
- **`mobile.css` & `android-ui.js`**: Enforce the permanent phone layout, Glassmorphism Dark/Light Themes, full-screen Settings/About UI, initial Home column landing guard, and DM polling safeguards.
- **`MainActivity`**: Coordinates WebView lifecycle, Android Chrome-compatible login user-agent, media uploads/downloads, fullscreen video, smart Back navigation, and session-expiry recovery.

---

## Security & Privacy

- `android:allowBackup="false"` prevents ADB or cloud backup extraction of WebView cookies and IndexedDB storage.
- `onReceivedSslError` always cancels invalid SSL handshakes.
- WebView remote debugging and verbose console logging are strictly gated behind `BuildConfig.DEBUG`.
- All authentication happens directly with `x.com` inside the local Android WebView; no third-party proxy or telemetry server is used.

---

## Known Limitations

- **Passkey Sign-In:** Android WebView restricts WebAuthn/Passkey assertions to browsers and apps listed in `x.com`'s Digital Asset Links (`assetlinks.json`). Use username/password with an Authenticator app (6-digit 2FA) to sign in.
- **Edit Profile Saving:** Opening Edit Profile loads `https://x.com/settings/profile` inside the authenticated WebView, but saving changes may be restricted by X's account verification prompts.
- **Upstream X API Changes:** Private likes and retired legacy Activity APIs are unavailable on X's backend. Bundled OldTweetDeck assets may require updates if X rotates GraphQL hashes or challenge scripts.
- **Unofficial Client:** Not affiliated with or endorsed by X Corp.

---

## Credits & License

- **Android App Developer & Maintainer:** GMD ([@geoffreymainadigital](https://github.com/geoffreymainadigital))
- **Original Upstream Project:** [dimdenGD/OldTweetDeck](https://github.com/dimdenGD/OldTweetDeck) by **dimdenGD**
- **License:** Released under the [MIT License](LICENSE).
