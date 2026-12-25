# Privacy Policy — Naklon

*Effective date: December 25, 2026 · App: Naklon (`com.spandan.naklon`)*

Naklon is a free, open-source, ad-free student notepad built with a **local-first** architecture. Your notes, notebooks, and attachments are stored on your device by default and are never sold, shared with advertisers, or used for tracking.

*(The hosted web version of this policy lives at [naklon.pages.dev/privacy.html](https://naklon.pages.dev/privacy.html).)*

## 1. Local-Only Mode

You can use Naklon completely offline without signing in or creating an account. In Local-only mode, no personal data leaves your device.

## 2. Google Sign-In & Supabase Auth

If you choose to sign in with Google, Naklon uses Supabase Auth to store only minimal account metadata in `public.profiles`:

- Email address
- Display name (optional, provided by Google)
- Avatar URL (optional, provided by Google)
- Account creation timestamp and optional update preference

Row-Level Security (RLS) restricts profile access strictly to the authenticated user. Naklon **never** stores note contents or attachments in Supabase.

## 3. Google Drive API Access (`drive.file`)

To sync notes across your devices, Naklon requests only the non-sensitive `https://www.googleapis.com/auth/drive.file` OAuth scope. This grants access **exclusively** to the `Naklon/` folder and files created by Naklon itself in your personal Google Drive. Naklon cannot view, modify, or delete any other files in your Google Drive.

## 4. Data Deletion

You can delete your local notes anytime in the app, remove the `Naklon/` folder from your Google Drive, or revoke Naklon's access from your Google Account security settings.

## 5. Contact & Source Code

Naklon is open-source under the MIT License. Review the code or open an issue at [github.com/SpandanBiswaz/Naklon](https://github.com/SpandanBiswaz/Naklon).
