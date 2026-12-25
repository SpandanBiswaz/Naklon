# AGENTS.md — Coding Agent Instructions for Naklon

This file gives AI coding agents (e.g., Antigravity/Agy) the conventions and guardrails required when working in **Naklon** (`com.spandan.naklon`).

## Project Structure

- `android/` — Kotlin + Jetpack Compose + Material 3 app (Gradle Kotlin DSL, `minSdk 26`, `targetSdk 35`).
- `web/` — Static dark-slate landing page, privacy policy, and PWA foundation for Cloudflare Pages (`naklon.pages.dev`).
- `supabase/` — Postgres schema (`schema.sql`) with `public.profiles`, RLS policies, and `on_auth_user_created` trigger.
- `.github/workflows/` — CI/CD release pipeline (`android-release.yml`) triggered by `v*` tags.
- `naklon_logo.png` — Source brand mark in repo root (also copied to `web/naklon_logo.png`).

## Core Rules & Guardrails

1. **Strict Dark Mode Default**
   - Always keep `NaklonTheme(darkTheme = true)` as the default regardless of system theme.
   - Keep `windowSplashScreenBackground`, `ic_launcher_background`, and Web `<html>`/`<body>` backgrounds set to `#141414` (or `#000000` for the opening splash video screen).
   - Keep status bar and navigation bar icons light (`isAppearanceLightStatusBars = false`).

2. **Brutalist Dark-Slate Design Tokens**
   - Background: `#141414`
   - Surface cards: `#1A1A1D`
   - Subtle borders: `#2A2A2E`
   - Primary text: `#F4F4F5`
   - Muted text: `#A1A1AA`
   - Pure splash backdrop: `#000000`

3. **Local-First & Privacy Rules**
   - Never store note contents or attachments in Supabase. Only minimal profile metadata lives in `public.profiles`.
   - Use **only** the non-sensitive Google Drive scope `https://www.googleapis.com/auth/drive.file`. Never request broad `drive` scopes.
   - Always preserve **Skip for now / Local-only** mode so students can use Naklon offline without signing in.
   - Use Room soft deletes (`isDeleted: Boolean`) and `updatedAt: Long` epoch timestamps for conflict resolution.
   - Never commit `local.properties`, API keys, service-account keys, or keystores.

4. **Splash Screen Asset Handling**
   - `SplashScreen.kt` checks for `res/raw/splash.mp4` at runtime. If present, it plays muted once over `#000000` with a slight crop (`1.08x`). If absent, it falls back cleanly to the native Compose Canvas stroke-draw animation.

5. **Build & Test Commands**
   - Debug build: `gradle -p android assembleDebug` (or `./gradlew assembleDebug` when wrapper is installed).
   - Release build: `gradle -p android assembleRelease`.
   - Unit tests: `gradle -p android testDebugUnitTest`.

6. **Commit & PR Conventions**
   - Use concise imperative commit messages (e.g., `feat: add notebook tag filtering`, `fix: handle offline Drive sync error`).
   - Keep PRs focused, update `UPDATE.md` for user-facing changes, and never commit build outputs (`*.apk`, `*.aab`, `build/`).
