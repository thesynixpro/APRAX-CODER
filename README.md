# Aprax Code

A native Android code editor by **Aprax** (Shanto), built with **Kotlin +
Jetpack Compose (Material 3)**.

Pick **any folder on your phone**, browse and edit the code inside it, and
use your **own custom OpenAI-compatible AI provider** to explain, fix and
generate code — right from your phone.

## Download

Every push to `main` builds the app with GitHub Actions and publishes it to
the **latest GitHub Release**:

1. Open this repository's **Releases** page.
2. Open the release marked **Latest**.
3. Download **`ApraxCode.apk`** and install it.

The APK is debug-signed so it can be sideloaded directly. Android may ask
you to allow installation from your browser or files app the first time.

**Compatibility:** Android 7.0 (API 24) and newer. The app is pure Kotlin
with no native libraries and no Google Play Services dependency, so the
same APK installs on 32-bit and 64-bit ARM phones and on x86 devices.

## Features

- **Any folder, via Android's folder picker (Storage Access Framework).**
  No broad storage permission. The app remembers your last folder and
  re-asks politely if access is revoked or the folder moves.
- **File browser** with breadcrumb navigation, file-type vector icons,
  create file/folder, rename, and delete (with confirmation).
- **Code editor** with tabs for multiple open files, line numbers,
  monospace font, syntax highlighting (keywords, strings, comments,
  numbers, types), unsaved-changes indicator, and save back to the exact
  file you opened. Large files (over 2 MB) and binary files are refused
  with a clear message instead of freezing the phone; highlighting turns
  itself off for very large files to keep typing smooth on low-end devices.
- **AI assistant** using your own provider:
  - Quick actions: **Explain code**, **Fix / improve**, **Add comments**,
    **Generate code**.
  - Optionally includes the current file (name, language and content) as
    context.
  - If the reply contains a code block, one tap to **Apply to editor**
    (with confirmation), **Insert at cursor**, or **Copy code**.
- **Editor tools**: find & replace (match count, next/previous, replace,
  replace all, case toggle), undo/redo, go to line, share file, and
  persisted editor settings (font size, word wrap, line numbers,
  autosave).
- **File tools**: sorting (name/size/date/type), recursive search in the
  folder by name and content, recent files, new projects from templates
  (HTML, Python, Node.js, Markdown notes), and ZIP export/import with
  zip-slip protection (existing files are never overwritten on import).
- **AI extras**: one-tap provider presets (OpenAI, OpenRouter, Groq,
  DeepSeek, Together, Mistral, xAI, Cerebras, Fireworks, local Ollama /
  LM Studio), an optional fallback model that is retried automatically
  when the main model fails, chat sessions with history, and chat
  export/import (Markdown/JSON/text). The current chat is kept across
  restarts.
- **Multi API key pool**: add several keys for one provider; when a key
  hits its rate limit/quota (HTTP 429/402/401/403) Aprax automatically
  switches to the next key mid-request and keeps working. Keys are shown
  masked, stored encrypted, with per-key cooldown/status and reset.
- **MCP servers**: connect remote MCP (Model Context Protocol) servers
  over Streamable HTTP; their tools are offered to your model during
  chat, executed in an agent loop (max 8 rounds), and each tool call is
  shown live in the AI activity timeline. (stdio/local MCP servers are
  not supported on Android.)
- **In-app browser** tab for docs while you code: address/search bar,
  back/forward/reload/stop, loading progress, desktop-mode toggle.
- **Warm cream/rust UI** (Clozed-style Chats home with searchable session
  cards, serif headings, floating New session pill), matching warm dark
  variant, 8 more developer theme presets + custom accent, dark/light/
  system modes, vector icons only, lightweight animations that
  respect the system "remove animations" setting, and a responsive layout:
  bottom navigation on phones, side-by-side files + editor on tablets,
  foldables and landscape.

## Set up your AI provider

Open the app → **Settings** and enter:

| Field | Example |
| --- | --- |
| Base URL | `https://api.openai.com/v1` |
| API key | your provider key |
| Model | `gpt-4o-mini` (or tap **Fetch models** to pick from the list) |
| Temperature | 0 = precise, 2 = creative (default 0.7) |

Base URL rules — all of these work:

- `https://api.openai.com` → the app adds `/v1` automatically.
- `https://api.openai.com/v1` → used as-is.
- `https://your-host/custom/path` → custom path kept as-is.
- `https://your-host/v1/chat/completions` → the suffix is stripped.

Any OpenAI-compatible endpoint should work: OpenAI, OpenRouter, Groq,
Together, DeepSeek, or a local **Ollama / LM Studio** server, e.g.
`http://192.168.1.10:11434/v1` (cleartext HTTP is allowed for local
providers). Use **Test connection** to verify before chatting.

The app calls `POST {base}/chat/completions` (non-streaming) and
`GET {base}/models`, with `Authorization: Bearer <your key>`.

## Privacy

- Your **API key stays on your phone**, encrypted with an AES/GCM key held
  in the Android Keystore. It is only ever sent to the provider you
  configured.
- Your **code is only sent to your own provider, only when you ask the
  AI** (and only the current file, if that toggle is on).
- Folder access uses Android's picker — the app has **no storage
  permission** and can only touch the folder you chose. Its only
  permissions are Internet / network state, for talking to your provider.

## How the build & release works

`.github/workflows/build.yml` runs on every push to `main` (and on manual
dispatch / `v*` tags):

1. Checks out the source on `ubuntu-latest`.
2. Installs Temurin JDK 17 and Gradle 8.9
   (`gradle/actions/setup-gradle`, so no binary wrapper jar is committed).
3. Runs `gradle assembleDebug`.
4. Renames the output to `ApraxCode.apk`, uploads it as a workflow
   artifact, and publishes a new GitHub Release
   (`v1.0.<run number>`, marked **latest**) with the APK attached.

## Build it yourself

**Android Studio:** open this folder, let it sync (JDK 17), then Run, or
Build → Build APK(s). Android Studio will generate `local.properties` and
the Gradle wrapper for you.

**Command line** (with JDK 17 and the Android SDK installed):

```bash
gradle assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

A release build type is also configured (minified, resource-shrunk,
signed with the debug key for sideloading). For Play Store distribution,
replace the signing config with your own release keystore.

## Tech

- Kotlin 2.0.20, Jetpack Compose (BOM 2024.09.00), Material 3
- Android Gradle Plugin 8.5.2, Gradle 8.9, compile/target SDK 35, min SDK 24
- Networking: built-in `HttpURLConnection` + `org.json` (no extra HTTP
  library), coroutines for background work
- Package: `cyou.shanto.apraxcode`

## Contact

Aprax — my@shanto.cyou

## v1.7 — Clozed-style full UI

- Chats home, New session dialog (project folder + name + copy from
  another session), chat empty state with suggestion rows, Studio chip,
  and a pill composer with + attach/context and up-arrow send.
- Grouped Settings with sub-screens: AI models & providers, Skills /
  commands & MCP, Browser, Appearance, Editor, Permissions &
  background, Connection & about.
- **Multi-provider management**: provider cards with per-provider key
  pools, catalog bottom sheet, custom endpoint dialog (Chat / Responses
  / Anthropic API styles), fetch models, export/share/import backup
  (contains keys — keep private).
- **Auto-switch**: when a limit is reached, remaining keys are tried,
  then the fallback provider/model order; reasoning effort
  Auto/Low/Medium/High plus `/effort` in chat.
- **Slash commands**: built-in `/init`, `/explain`, `/fix`, `/tests`,
  custom commands with `$ARGUMENTS` / `$1` substitution, and
  `.aprax/commands/*.md` from the project folder.
- **MCP presets** (verified public endpoints): Context7 Docs (own API
  key), DeepWiki, GitMCP, Microsoft Learn, Cloudflare Docs, AWS
  Knowledge, plus your own remote HTTP servers.
- File manager media filter chips (Images/Audio/Videos/Documents),
  "FILES IN <FOLDER>" label and list/grid toggle.
- Browser fix: address bar always visible, empty state follows the
  theme (no black void in light mode).

## v1.8 — Agent file tools

- AI activity card removed; AI creates/edits files in the project folder
  automatically (no permission prompts), with compact result notes.

## v1.9 — In-place updates

- **In-app updater**: Settings -> Connection & about -> Check for
  updates. Downloads the latest GitHub Release APK with progress and
  installs it over the current version — no uninstall, data preserved.
  Optional once-a-day auto-check shows a banner on the Chats screen.
- **Consistent signing**: CI signs every build with a stable keystore
  provided via GitHub Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`,
  `KEY_ALIAS`, `KEY_PASSWORD`); `app/build.gradle.kts` reads
  `KEYSTORE_PATH` + those env vars and signs both debug and release
  builds with it, falling back to debug signing locally.
- **Version scheme**: CI versionCode = 1000 + GitHub run number
  (versionName 1.9.<run>), always increasing, matching release tags
  `v1.0.<run>`. Every push therefore produces an APK Android accepts
  as an update of the previous one.
- **One-time transition**: builds before stable signing used a
  throwaway debug key, so the first stable-signed APK requires one
  last uninstall of the old app. After that, all updates install in
  place.
