<div align="center">
  <img src="naklon_logo.png" alt="Naklon logo" width="120" />
  <h1>Naklon</h1>
  <p><strong>Free, open-source, ad-free student notepad for Android and Web.</strong><br/>Markdown, LaTeX math, unlimited local storage, and user-owned Google Drive sync.</p>

  <p>
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-F4F4F5?style=flat-square&labelColor=1A1A1D" alt="MIT License" /></a>
    <img src="https://img.shields.io/badge/Kotlin-2.1-F4F4F5?style=flat-square&labelColor=1A1A1D" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Jetpack_Compose-Material_3-F4F4F5?style=flat-square&labelColor=1A1A1D" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Open_Source-Yes-F4F4F5?style=flat-square&labelColor=1A1A1D" alt="Open Source" />
    <a href="https://naklon.pages.dev"><img src="https://img.shields.io/badge/Website-naklon.pages.dev-F4F4F5?style=flat-square&labelColor=1A1A1D" alt="Website" /></a>
    <a href="https://github.com/SpandanBiswaz/Naklon/releases/latest"><img src="https://img.shields.io/github/v/release/SpandanBiswaz/Naklon?style=flat-square&label=Release&color=F4F4F5&labelColor=1A1A1D" alt="Latest Release" /></a>
  </p>

  <p>
    <a href="https://github.com/SpandanBiswaz/Naklon/releases/latest"><strong>Download Latest APK</strong></a> ·
    <a href="https://naklon.pages.dev">Website</a> ·
    <a href="PRIVACY.md">Privacy Policy</a> ·
    <a href="SELF.md">Architecture</a>
  </p>
</div>

---

## Features

| Feature | Details |
| :--- | :--- |
| **Brutalist Dark-Slate UI** | Minimalist `#141414` background, `#1A1A1D` cards, `#2A2A2E` borders, strict dark-mode default. |
| **Local-First Unlimited Storage** | Room database (`Notebook`, `Note`, `Tag`, `NoteTagCrossRef`) with soft deletes (`isDeleted`) and `updatedAt` timestamps. |
| **WebP Attachment Compression** | Offline `assets/` directory with client-side resizing (max `1280px` width) and WebP compression (~75% quality). |
| **Markdown + LaTeX Editor** | Distraction-free editor with live preview toggle, checklists, code blocks, pinned notes, subject filters, instant fuzzy search, and `$...$` / `$$...$$` math. |
| **Google Sign-In + Local-Only** | Supabase Kotlin SDK 3.x + Android Credential Manager, plus instant offline **Skip for now / Local-only** mode. |
| **User-Owned Google Drive Sync** | Syncs Markdown notes and WebP assets to a `Naklon/` folder in the user's own Drive using only the non-sensitive `drive.file` scope. |
| **In-App GitHub Auto-Updater** | `GitHubUpdater.kt` checks `releases/latest` and installs APKs via `FileProvider`. |

## Tech Stack

- **Android (`android/`)**: Kotlin, Jetpack Compose, Material 3, Gradle Kotlin DSL (`minSdk 26`, `targetSdk 35`), Room, DataStore, OkHttp, Coil, Android Credential Manager, Supabase Kotlin SDK 3.x.
- **Auth Schema (`supabase/`)**: Postgres `public.profiles` table with Row-Level Security (RLS) and `on_auth_user_created` trigger.
- **Web & PWA (`web/`)**: Static HTML/CSS, PWA manifest, and service worker deployed to Cloudflare Pages (`naklon.pages.dev`).
- **CI/CD (`.github/workflows/`)**: Automated release APK builds on `v*` tags published directly to GitHub Releases.

## Setup

### 1. Supabase
1. Create a project in [Supabase](https://supabase.com).
2. Run [`supabase/schema.sql`](supabase/schema.sql) in the SQL Editor.
3. Enable **Google** under **Authentication → Providers** and paste your Web Client ID and Secret.

### 2. Google Cloud Console (`drive.file`)
1. Create an OAuth 2.0 **Web application** Client ID (used by Supabase & Credential Manager).
2. Create an OAuth 2.0 **Android** Client ID for package `com.spandan.naklon` with your signing SHA-1 fingerprint.
3. Enable the **Google Drive API** and configure only the non-sensitive scope:
   `https://www.googleapis.com/auth/drive.file`.
4. Set your privacy policy URL on the OAuth consent screen to `https://naklon.pages.dev/privacy.html`.

### 3. Android App (`android/`)
1. Copy `android/local.properties.example` to `android/local.properties` and fill in:
   ```properties
   SUPABASE_URL=https://YOUR_PROJECT_REF.supabase.co
   SUPABASE_ANON_KEY=YOUR_SUPABASE_ANON_KEY
   GOOGLE_WEB_CLIENT_ID=YOUR_WEB_CLIENT_ID.apps.googleusercontent.com
   ```
2. Optional splash video: drop your opening animation into `android/app/src/main/res/raw/splash.mp4`. If omitted, Naklon automatically plays its native Compose Canvas stroke-draw animation.
3. Open `android/` in Android Studio and run, or build via Gradle:
   ```bash
   cd android
   ./gradlew assembleDebug
   ```

### 4. Web & PWA (`web/`)
Deploy the `web/` directory directly on **Cloudflare Pages** (build command: none, output directory: `web`).

## Download

Grab the latest signed APK from [**GitHub Releases**](https://github.com/SpandanBiswaz/Naklon/releases/latest).

## License

MIT — see [LICENSE](LICENSE).
