# UPDATE.md — Release, Auto-Update & Changelog Guide

## How Android Updates Work (`GitHubUpdater.kt`)

Naklon ships directly via GitHub Releases with zero app-store lock-in:

1. `GitHubUpdater.checkForUpdate()` fetches `https://api.github.com/repos/SpandanBiswaz/Naklon/releases/latest`.
2. It compares the remote `tag_name` (e.g., `v1.1.0`) against `BuildConfig.VERSION_NAME` using semantic version comparison.
3. If a newer version exists, Naklon displays a brutalist dark-slate `UpdateDialog` showing the release notes.
4. When the user taps **Download & Install**:
   - Naklon verifies `REQUEST_INSTALL_PACKAGES` permission (`canRequestPackageInstalls()`), opening system settings if needed.
   - Downloads the `.apk` asset into `cacheDir/updates/`.
   - Launches the Android package installer via `FileProvider` (`${applicationId}.fileprovider`).

## How to Cut a New Android Release

1. Bump `versionCode` and `versionName` in `android/app/build.gradle.kts`.
2. Add a release entry to the **Changelog** below.
3. Commit to `main`, then create and push a `v*` tag:
   ```bash
   git tag v1.0.1
   git push origin main v1.0.1
   ```
4. GitHub Actions (`.github/workflows/android-release.yml`) automatically:
   - Generates `android/local.properties` from repository secrets (`SUPABASE_URL`, `SUPABASE_ANON_KEY`, `GOOGLE_WEB_CLIENT_ID`).
   - Builds the release APK (signed if `RELEASE_KEYSTORE_*` secrets are configured).
   - Attaches `naklon-vX.Y.Z.apk` to the matching GitHub Release with generated release notes.

## How Web & PWA Updates Work (`naklon.pages.dev`)

- Cloudflare Pages tracks the `main` branch of `SpandanBiswaz/Naklon`.
- Output directory: `web/` (no build step required).
- Every push to `main` automatically deploys the updated landing page, privacy policy, and PWA assets.
- Bump `CACHE_NAME` in `web/sw.js` when updating cached static files.

---

## Changelog

### v1.0.0 — 2026-12-25
- Initial open-source release of **Naklon** (`com.spandan.naklon`).
- Brutalist dark-slate Jetpack Compose UI (`#141414` / `#1A1A1D` / `#2A2A2E` / `#F4F4F5`).
- Opening Splash Screen supporting `res/raw/splash.mp4` muted playback with a native Compose Canvas stroke-draw fallback animation.
- Local-first Room database (`Notebook`, `Note`, `Tag`, `NoteTagCrossRef`) with soft deletes and `updatedAt` timestamps.
- Unlimited offline `assets/` image storage with WebP compression (max width `1280px`, ~75% quality).
- Distraction-free Markdown + LaTeX editor with live preview toggle, checklists, code blocks, pinned notes, subject notebook filtering, and instant fuzzy search.
- Supabase Kotlin SDK 3.x + Android Credential Manager Google Sign-In, plus offline **Skip for now / Local-only** mode.
- Google Drive REST API v3 sync using the non-sensitive `drive.file` scope (`Naklon/` folder).
- In-app GitHub Releases auto-updater (`GitHubUpdater.kt`) with `FileProvider` APK installation.
- Supabase SQL schema (`supabase/schema.sql`) with RLS and `on_auth_user_created` trigger.
- Cloudflare Pages landing page, privacy policy, and PWA foundation (`web/`).
- Automated GitHub Actions release workflow (`.github/workflows/android-release.yml`).
