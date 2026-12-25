# Security Policy

## Reporting a Vulnerability

If you discover a security vulnerability in **Naklon**, please report it privately via GitHub Security Advisories or by opening an issue with minimal public exposure details at:
https://github.com/SpandanBiswaz/Naklon/security

Please include:
- A concise description of the issue and potential impact.
- Steps to reproduce or a proof of concept.
- Affected app version or component (`android/`, `web/`, or `supabase/`).

## Privacy & Security Architecture

- **Local-First Storage**: Notes and WebP attachments stay on the user's device in Room and `filesDir/assets/`.
- **Minimal Auth Data**: Supabase `public.profiles` stores only basic sign-in metadata (email, display name, avatar URL) protected by Row-Level Security (RLS). No note content is ever sent to Supabase.
- **Scoped Google Drive Sync**: Sync uses strictly the non-sensitive `https://www.googleapis.com/auth/drive.file` scope, meaning Naklon can only access the `Naklon/` folder and files it creates itself.
- **APK Integrity**: Official Android builds are published through `.github/workflows/android-release.yml` on GitHub Releases.
