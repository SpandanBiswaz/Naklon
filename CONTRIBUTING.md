# Contributing to Naklon

Thank you for helping make **Naklon** better for students everywhere!

## Reporting Issues

- Check existing issues before opening a new one.
- For bugs, include your Android version, app version (`Settings → Updates`), and steps to reproduce.
- For feature requests, explain how the idea keeps Naklon fast, minimal, and student-focused.

## Local Setup

1. Fork and clone `https://github.com/SpandanBiswaz/Naklon`.
2. Copy `android/local.properties.example` to `android/local.properties`.
   - You can leave the keys blank to develop in **Local-only** mode.
   - To test Google Sign-In & Drive sync, configure Supabase (`supabase/schema.sql`) and a Google Cloud OAuth Client ID with the `drive.file` scope.
3. Open `android/` in Android Studio (JDK 17, Android SDK 35) and run the app.

## Pull Requests

- Keep changes focused and aligned with the brutalist dark-slate aesthetic (`#141414` background, `#1A1A1D` surface, `#2A2A2E` border, `#F4F4F5` text).
- Never commit secrets, `local.properties`, keystores, or build outputs (`*.apk`, `build/`).
- Never add ads, analytics trackers, or broad Google Drive scopes.
- Run a debug build before submitting your PR.
