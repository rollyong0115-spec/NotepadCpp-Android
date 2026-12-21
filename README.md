# Notepad C++ for Android

A standalone Android text/code editor with a phone-friendly interface inspired by the workflow of desktop code editors. This is an independent mobile implementation, not the official Notepad++ Windows application and not a port of its desktop binaries.

## Included in this first version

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

The workflow in `.github/workflows/build-apk.yml` builds a debug APK on every push to `main`, and can also be started manually from the Actions tab. Download the `Notepad-Cpp-Android-APK` artifact from a completed workflow run, extract it, and install `app-debug.apk` on your Android phone.

## App identity

- App label: `Notepad C++`
- Application ID: `com.notepadcpp.editor`
- Version: `1.0`
- Minimum Android version: Android 7.0 (API 24)

## Current scope

This is a useful first mobile editor, not a feature-for-feature desktop replacement. Advanced desktop features such as native plugin support, macro recording, full PCRE regex search, code execution, and complete lexer-level highlighting are not included in this first build.
