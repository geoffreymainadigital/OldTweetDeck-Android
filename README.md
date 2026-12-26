# OldTweetDeck Android Application

Native Android WebView wrapper providing access to the classic **OldTweetDeck** interface (based on [dimdenGD/OldTweetDeck](https://github.com/dimdenGD/OldTweetDeck) v4.4.1), tuned for Android phones.

---

## 1. Architecture & Phone Features

* **Application ID:** `com.oltd.android` (Debug suffix: `com.oltd.android.debug`)
* **Platform:** Kotlin, Gradle 8.7, Android SDK 34 (Compile & Target), Android 8.0+ (Min SDK 26).
* **How it works:**
  * [`OtdAssetServer`](app/src/main/java/com/oltd/android/OtdAssetServer.kt) intercepts `https://x.com/i/tweetdeck` (when an `auth_token` cookie is present) via `WebViewClient.shouldInterceptRequest` and serves the classic `index.html` shell alongside allowlisted local scripts/styles on `https://x.com/__otd_assets__/`.
  * [`OtdUrlRouter`](app/src/main/java/com/oltd/android/OtdUrlRouter.kt) classifies URLs and cookies strictly via `URI` parsing—keeping login/OAuth flows and Edit Profile (`https://x.com/settings/profile`) inside the authenticated WebView while opening outbound tweet links (`t.co`, external sites, `mailto:`, `intent:`) in Chrome Custom Tabs or system apps so TweetDeck’s state is preserved.
  * [`mobile.css`](app/src/main/assets/mobile.css) and [`android-ui.js`](app/src/main/assets/android-ui.js) enforce a permanent Android phone layout and full-app Glassmorphism UI across Light and Dark themes: compact `52px` sidebar, full-width swipe-snap columns, branded Glass UI startup screen, mobile-sized composer/modals, and a full-screen **Settings** experience with sticky 4-tab navigation (**General**, **Link Shortening**, **Mute**, **About OldTweetDeck**). The bottom-left **⚙️ Settings** dropdown includes Android actions to reload TweetDeck or sign out.
  * [`MainActivity`](app/src/main/java/com/oltd/android/MainActivity.kt) wires up gallery media uploads (`onShowFileChooser`), media downloads (`DownloadManager`), fullscreen video (`onShowCustomView`), SPA post-login redirection (`doUpdateVisitedHistory`), smart Back navigation (closes modals/drawers first), and automatic session-expiry recovery.

---

## 2. Known Limitations & Trade-offs

1. **Local Challenge Solver (`challenge.js` + `solver.html`):** The challenge solver runs locally via `https://x.com/__otd_assets__/solver.html` (no external third-party solver host required), but it still depends on X's web challenge script format.
2. **Upstream X API Changes:** Assets are bundled in the APK (`app/src/main/assets/`). When X rotates GraphQL hashes or challenge code, assets must be refreshed from upstream OldTweetDeck and rebuilt.
3. **X API Constraints & Messages Polling:** Private likes and retired legacy Activity APIs are unavailable on X’s backend. Initial Direct Messages inbox conversations load, but X's background DM polling endpoint (`GET /1.1/dm/user_updates.json`) returns `HTTP 404` (upstream X API limitation); a 12-second stuck-loading safeguard with a Retry action is included. Multi-account cookie mirroring to `.twitter.com` is not implemented.
4. **Unofficial Port:** This is an unofficial Android wrapper based on [dimdenGD/OldTweetDeck](https://github.com/dimdenGD/OldTweetDeck) and is not affiliated with or endorsed by X Corp.

---

## 3. Build, Test & Install

### Run Unit Tests:
```powershell
cd OldTweetDeck-App
.\gradlew.bat testDebugUnitTest
```

### Build Debug APK:
```powershell
.\gradlew.bat assembleDebug
```
* **Output:** `app/build/outputs/apk/debug/app-debug.apk`

### Install & Launch via ADB:
```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.oltd.android.debug/com.oltd.android.MainActivity
```

---

## 4. Security & Privacy
* `android:allowBackup="false"` prevents ADB/cloud backup extraction of WebView cookies and IndexedDB data.
* `onReceivedSslError` always cancels invalid SSL handshakes (only interrupting the UI if the main frame itself fails validation).
* Debug logging and WebView remote debugging are gated behind `BuildConfig.DEBUG`.
