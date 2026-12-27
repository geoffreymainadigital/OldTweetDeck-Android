<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" width="96" height="96" alt="OldTweetDeck Android" />
</p>

<h1 align="center">OldTweetDeck Android</h1>

<p align="center">
  An unofficial native Android client for the classic <strong>OldTweetDeck</strong> multi-column experience, designed for phones with a permanent Glassmorphism UI.
</p>

<p align="center">
  <a href="https://github.com/geoffreymainadigital/OldTweetDeck-Android/releases/tag/v4.4.1-mobile.2">
    <img src="https://img.shields.io/badge/Release-v4.4.1--mobile.2-1D9BF0?style=flat-square" alt="Latest Release v4.4.1-mobile.2" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-64748B?style=flat-square" alt="MIT License" />
  </a>
</p>

<p align="center">
  <a href="https://github.com/geoffreymainadigital/OldTweetDeck-Android/releases/download/v4.4.1-mobile.2/app-release.apk"><strong>Download APK (v4.4.1-mobile.2)</strong></a>
  &nbsp;·&nbsp;
  <a href="https://github.com/geoffreymainadigital/OldTweetDeck-Android/releases/tag/v4.4.1-mobile.2">Release Notes</a>
  &nbsp;·&nbsp;
  <a href="https://ko-fi.com/gmdke">Buy Me a Coffee</a>
</p>

---

## Screenshots

Captured on a Samsung Galaxy A25 (`SM-A256E`):

| Home Timeline (Dark) | Sidebar & Columns (Light) | Add Column (Dark) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/home-dark.png" width="240" alt="Home Timeline in Dark Theme" /> | <img src="docs/screenshots/followers-light.png" width="240" alt="Sidebar and Column in Light Theme" /> | <img src="docs/screenshots/add-column-dark.png" width="240" alt="Add Column Modal in Dark Theme" /> |

---

## Download

- **Latest Production Release:** [`v4.4.1-mobile.2`](https://github.com/geoffreymainadigital/OldTweetDeck-Android/releases/tag/v4.4.1-mobile.2) (`versionCode = 4`, package `com.oltd.android`)
- **Direct APK Download:** [`app-release.apk`](https://github.com/geoffreymainadigital/OldTweetDeck-Android/releases/download/v4.4.1-mobile.2/app-release.apk)
- **SHA-256:** `45CB65444CABD2A0B36BFBE286F6BB5A1FC16B786023A1F7304307860299916D`
- **Requirements:** Android 8.0 Oreo (API 26) or newer (Target SDK 34).

Existing `v4.4.1-mobile.1` users can install `v4.4.1-mobile.2` directly as an in-place upgrade.

---

## Features

- **Glass UI:** Permanent translucent glassmorphism design across timelines, sidebar, headers, composer, settings, and dialogs.
- **Light & Dark Themes:** Consistent global Light and Dark Theme support with pre-paint startup splash matching your selected theme.
- **Multi-Column Timeline:** Full-width swipe-snap columns with a compact `52px` scrollable sidebar supporting 10+ columns.
- **Core X Workflows:** Home timeline, Notifications, Direct Messages (inbox loading and background polling), Search, Likes, Retweets, posting, and media uploads/downloads.
- **Persistent Columns:** Fresh logins open directly on Home, manual Add Column focuses the newly added column, and added columns persist across cold restarts.
- **Native Android Experience:** Full-screen 4-tab Settings (`General`, `Link Shortening`, `Mute`, `About`), Chrome Custom Tabs for outbound links, fullscreen video playback, and smart Back navigation.

---

## Installation

1. Download [`app-release.apk`](https://github.com/geoffreymainadigital/OldTweetDeck-Android/releases/download/v4.4.1-mobile.2/app-release.apk) on your Android phone.
2. If Android prompts you, allow installing unknown apps from your browser or file manager.
3. Open the downloaded APK and tap **Install**.
4. Launch **OldTweetDeck** and sign in using your X username, password, and **Authenticator app 6-digit 2FA** code (if two-factor authentication is enabled on your account).

---

## Known Limitations

- **Passkey Sign-In:** Android WebView restricts WebAuthn/Passkey assertions to browsers and apps listed in `x.com`'s Digital Asset Links (`assetlinks.json`). Sign in using username/password and an Authenticator app (6-digit 2FA) instead.
- **Edit Profile Persistence:** Navigating to Edit Profile opens `https://x.com/settings/profile` inside the authenticated WebView, but saving profile changes remains unverified due to X's account verification prompts.
- **Upstream X API Constraints:** Private likes and retired legacy Activity APIs are unavailable on X's backend. Bundled OldTweetDeck assets may require updates if X rotates GraphQL hashes or challenge scripts.
- **Unofficial Client:** This project is unofficial and is not affiliated with, endorsed by, or sponsored by X Corp.

---

## Build from Source

**Prerequisites:** JDK 17 and Android SDK (Compile SDK 34, Min SDK 26).

```bash
# Run JVM unit tests
./gradlew testDebugUnitTest

# Build Debug APK (app/build/outputs/apk/debug/app-debug.apk)
./gradlew assembleDebug

# Build Release APK (requires a local keystore.properties; not tracked in Git)
./gradlew assembleRelease
```

On Windows PowerShell, use `.\gradlew.bat` in place of `./gradlew`.

---

## Credits & Licensing

- **Developer & Maintainer:** GMD ([@geoffreymainadigital](https://github.com/geoffreymainadigital))
- **Upstream Project:** Based on [dimdenGD/OldTweetDeck](https://github.com/dimdenGD/OldTweetDeck) by **dimdenGD**
- **License:** Released under the [MIT License](LICENSE). Third-party open-source licences are included in the repository and viewable inside the app's **About** screen.

---

## Support

If you find OldTweetDeck Android useful, you can support its continued maintenance:

- [Buy Me a Coffee](https://ko-fi.com/gmdke)
