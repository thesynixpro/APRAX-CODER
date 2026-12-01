# APRAX CODER

Android mobile coding workspace built with Kotlin and Jetpack Compose.

- Application ID: `com.aprax.coder`
- APK filename: `apraxcoder.apk`
- Minimum Android: API 26
- JDK: 17
- Android compile SDK: 35

## Current implemented functionality

- Compose dark-themed dashboard and navigation.
- SAF workspace folder selection with persisted read/write access.
- Safe relative-path file reads/writes, directory creation and bounded tree listing.
- Basic source editor with load/save.
- HTML preview of current editor content in an isolated WebView (no file/content access).
- OpenAI-compatible chat completions client with project file-list context.
- API key encryption using AES-GCM and Android Keystore.
- Room database for recent workspaces.
- Optional explicit Termux RUN_COMMAND dispatch after user confirmation.
- GitHub Actions debug APK build and tag-based Release upload.

## Important scope notes

This is a functional first release foundation, not yet a full autonomous IDE matching every requested advanced feature. The AI screen currently sends project context and returns coding guidance; it does **not** autonomously invoke file tools or run builds. The editor is a functional text editor but does not yet embed CodeMirror syntax highlighting. Preview currently renders the editor's current HTML string; linked project assets and full local-site serving are not implemented. Termux dispatch is one-way and does not capture terminal output. Git clone/push, native language runtimes, and Android Gradle builds are not implemented in this release.

These limitations are disclosed in the UI/docs rather than represented as completed features.

## Build with GitHub Actions (phone-friendly)

1. Push to the `main` branch.
2. Open the repository's **Actions** tab and wait for **Android Build** to complete.
3. Download `apraxcoder` from the workflow Artifacts section.
4. To create a GitHub Release, create and push a tag such as `v1.0.0`; the workflow attaches `apraxcoder.apk` to the release.

The workflow uses Gradle 8.11.1, JDK 17 and Android SDK setup. It builds an unsigned debug APK; no signing secrets are needed.

## AI provider setup

Open Settings and enter:
- Base URL, e.g. `https://api.openai.com/v1`
- Model ID supported by your provider
- API key

The API key is encrypted with an AES-GCM key held in Android Keystore. The current client uses the OpenAI-compatible `/chat/completions` schema. Gemini and Anthropic require provider-specific adapters unless you use a compatible gateway such as OpenRouter.

Never commit API keys or put them in source code.

## Workspace and permissions

Use the folder icon to select a workspace through Android's Storage Access Framework. Grant access to a project folder. The app does not request broad storage permissions. Files are addressed relative to the selected tree URI and reject `..`, absolute paths and colon-containing path segments.

## Termux integration

Install Termux from a trusted source and enable its documented external-app command feature (`allow-external-apps=true`) if required by your Termux build. The app displays a confirmation dialog before dispatching a command through the explicit `com.termux.RUN_COMMAND` service intent. This basic bridge does not capture stdout/stderr or manage long-running process state. Do not send untrusted commands.

The app remains usable without Termux.

## Android builds

Building APKs from inside the phone requires a compatible JDK, Android SDK, Gradle, enough storage/RAM and a runtime backend. This release does not pretend to build Android projects locally. Use GitHub Actions or Android Studio.

## Security

- API keys encrypted using Android Keystore AES-GCM.
- HTTPS required for provider endpoints.
- No broad storage permission.
- Preview WebView disables file and content access.
- AI currently provides suggestions only; no silent model-directed file writes or shell execution.
- Debug APK is unsigned. For public production distribution, configure a signing workflow and protect keystore secrets.

## License

MIT. See `LICENSE`.
