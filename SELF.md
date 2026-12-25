# SELF.md — Naklon Identity & Architecture

## Why Naklon Exists

Students deserve a fast, distraction-free notepad that respects their time, storage, and privacy. Too many note apps lock basic features behind subscriptions, clutter the UI with ads, or hold student notes hostage inside proprietary clouds.

**Naklon** is built to be the opposite: free, open-source, ad-free, local-first, and owned entirely by the student.

## Core Principles

1. **Free, Open-Source, Ad-Free**: MIT licensed, zero telemetry trackers, zero ads, zero paywalls.
2. **Local-First Unlimited Storage**: Notes live in an on-device Room database and attachments live in the app's local `assets/` directory. Writing always works offline.
3. **User-Owned Cloud Sync**: Optional Google Drive sync writes standard Markdown notes and compressed WebP images into a `Naklon/` folder inside the user's own Drive using the non-sensitive `drive.file` scope.
4. **Brutalist Dark-Slate Minimalism**: Crisp `#141414` canvas, `#1A1A1D` cards, `#2A2A2E` borders, `#F4F4F5` text, zero visual noise. High contrast and comfortable for late-night study sessions.
5. **No Lock-In**: Standard `.md` Markdown files with LaTeX math (`$...$` / `$$...$$`) and open WebP images ensure notes remain readable decades from now.

## Target Audience

High school, university, and self-taught students studying STEM, computer science, and humanities who want fast Markdown + math note-taking without paying for bloated productivity suites.

## Architecture Overview

```text
User Device (Android / PWA)
├── Room DB (Notebook, Note, Tag, NoteTagCrossRef)  ← Source of truth (soft deletes + updatedAt)
├── Local assets/ (WebP compressed ≤1280px, ~75%)   ← Unlimited offline attachments
├── Optional Auth (Supabase Auth + Credential Mgr)  ← Minimal profile only (public.profiles)
└── Optional Sync (Google Drive REST API v3)        ← Naklon/ folder via drive.file scope
```

## Roadmap Milestones

- **v1.0.0** — Core Android app (Compose + Room + Markdown/LaTeX preview + WebP compression + Supabase Auth + Drive sync + GitHub Auto-Updater), Supabase schema, Cloudflare Pages landing site & PWA shell, CI/CD APK release pipeline.
- **v1.1.0** — Full notebook & tag management UI, background `WorkManager` periodic Drive sync, asset thumbnail rendering inside Markdown preview.
- **v1.2.0** — KaTeX-quality math rendering engine, PDF/Markdown export, and interactive Web/Windows PWA editor backed by IndexedDB + Google Drive sync.
