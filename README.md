# Notepad C++ for Android

A standalone Android text/code editor with a phone-friendly interface inspired by the workflow of desktop code editors. This is an independent mobile implementation, not the official Notepad++ Windows application and not a port of its desktop binaries.

## Browser preview

A standalone, phone-friendly HTML version is available at the repository root as `index.html`. It can be tested directly in a browser and deployed with GitHub Pages using `.github/workflows/deploy-web.yml`.

To publish the preview:
1. Open **Settings → Pages** in this repository.
2. Under **Build and deployment**, choose **Deploy from a branch**.
3. Select branch **gh-pages** and folder **/(root)**, then press **Save**.
4. Wait for GitHub Pages to finish publishing, then open [Notepad C++ browser preview](https://rollyong0115-spec.github.io/NotepadCpp-Android/).

The deployment workflow creates or updates the `gh-pages` branch whenever `index.html` changes. If the link still shows a 404, check that Pages is set to the `gh-pages` branch and `/(root)`.

The browser preview supports tabs, local draft recovery, open/import, download/export, find and replace, copy line ranges, theme, line numbers, and font-size controls. It is an HTML editor preview, **not a C++ compiler**; it does not execute C++ code. The Android app remains a separate native build.

## Included in the Android version

- Dark-first editor interface with a light-theme option
- Multiple document tabs
- Open files using Android's document picker
- Save and Save As using Android's document picker
- Local draft recovery for the last edited document
- Line numbers with a show/hide option
- Monospace editor with basic syntax coloring
- Language selection and file-extension detection for Lua, C, C++, C#, Python, Java, JavaScript, JSON, HTML, CSS, XML, SQL, Shell, Markdown, and plain text
- Find, replace, and replace all
- Font-size control
- UTF-8 file reading and writing

## Build an APK with GitHub Actions

The workflow in `.github/workflows/build-apk.yml` builds a debug APK on every push to `main`, and can also be started manually from the Actions tab. Open the completed run, then use its **GitHub Release** link and download the `app-debug.apk` asset directly. No ZIP extraction is needed. This is a debug/testing build, not a Play Store production-signed release.

## App identity

- App label: `Notepad C++`
- Application ID: `com.notepadcpp.editor`
- Version: `1.0`
- Minimum Android version: Android 7.0 (API 24)

## Current scope

This is a useful first mobile editor, not a feature-for-feature desktop replacement. Advanced desktop features such as native plugin support, macro recording, full PCRE regex search, code execution, and complete lexer-level highlighting are not included in this first build.
