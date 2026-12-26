# Manual Device-Testing Checklist — OldTweetDeck Android (Samsung Galaxy A25)

Use this checklist when installing `OldTweetDeck-v4.4.1-mobile.1.apk` (release, `com.oltd.android`) or `app-debug.apk` (`com.oltd.android.debug`) on your Samsung Galaxy A25.

Mark each item **PASS**, **PARTIAL**, or **FAIL** and note any visible errors.

---

## 1. Install, Launch & Authentication
- [ ] **Install:** APK installs cleanly without signature or parse errors.
- [ ] **Cold Launch:** App launches without crashing and displays either login or OldTweetDeck shell.
- [ ] **Login & 2FA:** Signing in to X (including 2FA if enabled) completes and redirects automatically to OldTweetDeck.
- [ ] **Session Persistence:** Force-close the app from Recents and reopen; verify you stay logged in without re-authenticating.

## 2. Read-Only Timelines & Columns
- [ ] **Home Timeline:** Home column loads real tweets, avatars, timestamps, and media thumbnails.
- [ ] **Manual & Auto Refresh:** Pull/wait for new tweets or tap **⚙️ Settings → Reload TweetDeck**; verify tweets refresh cleanly.
- [ ] **Tweet Detail & Replies:** Tap a tweet to open its conversation view and verify replies load.
- [ ] **Notifications Column:** Notifications load and display likes/replies/reposts.
- [ ] **Messages (DMs) Column:** Messages list loads; open a conversation and verify message history displays.
- [ ] **Trending / Search:** Open Search, run a query, and verify real X search results appear.

## 3. Write Actions (Confirm on X)
- [ ] **Like & Unlike:** Like a tweet, confirm the heart stays active (and reflects on X), then unlike it.
- [ ] **Repost & Undo Repost:** Repost a tweet, confirm on X, then undo the repost.
- [ ] **Publish Text Tweet:** Open Compose, publish a short test tweet, confirm it appears on X (delete afterward if desired).
- [ ] **Reply to a Tweet:** Reply to a test tweet and confirm the reply posts on X.
- [ ] **Send Direct Message:** Send a test DM in an existing thread and confirm delivery.

## 4. Navigation, Columns & Android UI Features
- [ ] **Sidebar Icons:** Tap Home, Notifications, Messages, Trending — verify **no floating hover flyout** (`3 Messages @...`) sticks over the column.
- [ ] **Add / Remove / Rearrange Columns:** Add a new column (e.g., Search or Likes), reorder or remove it, and confirm state persists across reload.
- [ ] **⚙️ Settings Menu:** Open TweetDeck's bottom-left ⚙️ Settings icon and verify only the 2 Android items appear at the bottom (and that Classic UI and Desktop/Mobile layout toggles are absent):
  - `Reload TweetDeck`
  - `Sign Out / Reset Session`
- [ ] **Permanent Glass UI & Light/Dark Themes:** Open TweetDeck **Settings** and switch between Dark and Light themes; verify consistent Glass UI styling across Home, Notifications, Settings, and the sidebar with no mismatched dark/white patches.
- [ ] **Permanent Phone Layout & Sidebar Alignment:** Verify single full-width swipe-snap columns and uniform `52px` sidebar icon alignment at top, middle, and bottom scroll positions on Home and Notifications.
- [ ] **External Links:** Tap a `t.co` or external web link in a tweet; verify it opens in Chrome Custom Tabs without losing TweetDeck state.
- [ ] **Back Button:** Open a modal/drawer/tweet detail and press Android Back; verify it closes the overlay before exiting the app.
- [ ] **Sign Out / Reset Session:** *(Optional, test last)* Tap **Sign Out / Reset Session** in ⚙️ Settings and verify cookies/storage clear and return to X login.
