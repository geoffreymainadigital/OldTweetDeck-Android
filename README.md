<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="96" height="96" alt="OldTweetDeck Android" />
</p>

<h1 align="center">OldTweetDeck Android</h1>

<p align="center">
  OldTweetDeck is an unofficial Android app based on OldTweetDeck. It brings the familiar TweetDeck-style experience to your phone, with multiple columns, timelines and a clean glass-style interface.
</p>

<p align="center">
  <a href="https://github.com/geoffreymainadigital/OldTweetDeck-Android/releases/tag/v4.4.1-mobile.3">
    <img src="https://img.shields.io/badge/Latest-v4.4.1--mobile.3-1D9BF0?style=flat-square" alt="Latest Release v4.4.1-mobile.3" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-64748B?style=flat-square" alt="MIT License" />
  </a>
</p>

<p align="center">
  <a href="https://github.com/geoffreymainadigital/OldTweetDeck-Android/releases/download/v4.4.1-mobile.3/app-release.apk"><strong>Download APK (v4.4.1-mobile.3)</strong></a>
  &nbsp;·&nbsp;
  <a href="https://github.com/geoffreymainadigital/OldTweetDeck-Android/releases/tag/v4.4.1-mobile.3">Release Notes</a>
  &nbsp;·&nbsp;
  <a href="https://ko-fi.com/gmdke">Buy Me a Coffee</a>
</p>

---

## Features

- **Multiple columns:** Browse Home, Notifications, Direct Messages, Trending, Search, and custom columns on your phone.
- **Saved columns:** Columns you add stay saved when you close and reopen the app.
- **Notifications & Direct Messages:** Check replies, mentions, likes, and DMs in dedicated columns.
- **Light & dark themes:** Switch between light and dark themes anytime in Settings.
- **Mobile-friendly Glass UI:** Clean, translucent design tailored for Android phones.

---

## App Preview (AI-Generated Mockups)

> *These AI-generated mockups are illustrative representations of the OldTweetDeck Android interface. They are not actual application screenshots.*

<p align="center">
  <img src="docs/screenshots/overview.png" width="100%" alt="OldTweetDeck Android overview (AI-generated mockup)" />
</p>

| Home (Dark) | Home (Light) | About (Dark) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/timeline-dark.png" width="240" alt="Home timeline in Dark Theme (AI-generated mockup)" /> | <img src="docs/screenshots/timeline-light.png" width="240" alt="Home timeline in Light Theme (AI-generated mockup)" /> | <img src="docs/screenshots/about.png" width="240" alt="About page in Dark Theme (AI-generated mockup)" /> |

---

## Download & Install

- **Latest version:** [`v4.4.1-mobile.3`](https://github.com/geoffreymainadigital/OldTweetDeck-Android/releases/tag/v4.4.1-mobile.3)
- **Download:** [`app-release.apk`](https://github.com/geoffreymainadigital/OldTweetDeck-Android/releases/download/v4.4.1-mobile.3/app-release.apk)
- **Requires:** Android 8.0 or newer
- **SHA-256:** `61FDADC3ED5878CDCA1C921A35123A507E03EAB0A09A8D77E5B5770A35CD20F2`

### How to install

1. Download [`app-release.apk`](https://github.com/geoffreymainadigital/OldTweetDeck-Android/releases/download/v4.4.1-mobile.3/app-release.apk) on your Android phone.
2. Open the file. If Android asks, allow installing apps from your browser or file manager.
3. Tap **Install**, then open **OldTweetDeck**.
4. Sign in with your X username, password, and 6-digit authenticator code (if you use two-factor authentication).

Compatible previous production versions (`v4.4.1-mobile.1` and `v4.4.1-mobile.2`) can be upgraded in place without losing your login or saved columns.

---

## Known Limitations

- **Passkey sign-in:** Android does not allow third-party apps to use X passkeys inside an embedded browser. Sign in with your username, password, and authenticator app instead.
- **Edit Profile:** You can open Edit Profile inside the app, but saving profile changes may be blocked by X's verification prompts.
- **X platform changes:** Some older X features (such as private likes) are no longer available on X. Future X changes may require an app update.
- **Unofficial app:** This project is not affiliated with or endorsed by X Corp.

---

## Privacy

Your login session and column settings stay locally on your device. This Android wrapper does not include analytics or tracking SDKs; all network requests go directly to X and are subject to X's privacy policy.

---

## Build from Source

Requires JDK 17 and Android SDK 34.

```bash
./gradlew testDebugUnitTest   # Run unit tests
./gradlew assembleDebug       # Build debug APK
./gradlew assembleRelease     # Build release APK (needs local keystore.properties)
```

On Windows PowerShell, use `.\gradlew.bat` instead of `./gradlew`.

---

## Credits & License

- **Android app:** Built and maintained by GMD ([@geoffreymainadigital](https://github.com/geoffreymainadigital))
- **Original project:** Based on [OldTweetDeck](https://github.com/dimdenGD/OldTweetDeck) by **dimdenGD**
- **License:** [MIT License](LICENSE)

---

## Support

If you enjoy using OldTweetDeck Android, you can support the project here:

- [Buy Me a Coffee](https://ko-fi.com/gmdke)
