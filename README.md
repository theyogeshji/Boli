<p align="center">
  <img src="assets/banner.svg" alt="Boli: hold, speak, let go" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/platform-Windows%20%7C%20Android-CE1630?style=for-the-badge" alt="Windows and Android">
  <img src="https://img.shields.io/badge/version-1.1-252529?style=for-the-badge" alt="Version 1.1">
  <img src="https://img.shields.io/badge/price-Free-252529?style=for-the-badge" alt="Free to use">
</p>

<p align="center"><b>Free voice typing in English, Hindi and Hinglish — an alternative to Wispr Flow for Windows and Android.</b></p>

<p align="center">
  <a href="https://github.com/theyogeshji/Boli/releases/latest">Download</a> ·
  <a href="#quick-start">Quick start</a> ·
  <a href="CHANGELOG.md">Changelog</a> ·
  <a href="PRIVACY.md">Privacy</a> ·
  <a href="#developer">Contact</a>
</p>

---

## Download (v1.1)

| Platform | File | Requirements |
|---|---|---|
| **Windows** | **[Download Boli.exe](https://github.com/theyogeshji/Boli/releases/latest/download/Boli.exe)** | Windows with .NET Framework 4.x (built into Windows 10/11) |
| **Android** | **[Download Boli.apk](https://github.com/theyogeshji/Boli/releases/latest/download/Boli.apk)** | Android 7.0 or later |

You can also browse all versions on the [Releases page](https://github.com/theyogeshji/Boli/releases).

<p align="center">
  <img src="assets/preview.png" alt="Boli voice capsule and navigation bar preview" width="460">
</p>

## Why Boli
Speak naturally and get clean text right where your cursor is. Lightweight native apps — a small Windows desktop app and a dedicated voice keyboard for Android.

| Feature | What it does |
|---|---|
| Three outputs | English, Hindi (Devanagari), Hinglish (Roman letters) |
| AI cleanup | Removes fillers, keeps your corrections, fixes punctuation |
| Writing styles | Clean, Formal, Off |
| Special words | Spells your names and brands correctly |
| Voice capsule | A live waveform while you speak |

## Quick start
You need an internet connection and your own free [Groq API key](https://console.groq.com/keys). Groq's free tier has usage limits.

### Windows
1. Download **[Boli.exe](https://github.com/theyogeshji/Boli/releases/latest/download/Boli.exe)** and open it.
   - Because `Boli.exe` is an unsigned indie app, Windows SmartScreen may show a warning. If you trust this download, click **More info** → **Run anyway**.
2. Paste your Groq API key in **Settings** and save.
3. Click in any text box, hold **Right Ctrl**, speak, and release.

Good to know:
- You can change the talk key in Settings (`Right Ctrl`, `F8`, `F9`, `Scroll Lock`, or `Pause`).
- Boli replaces your clipboard with the transcribed result, cannot paste into apps running as administrator, and records up to about 2 minutes per dictation.
- Your API key is stored locally and encrypted for your Windows account.

### Android (7.0 and later)
1. Download **[Boli.apk](https://github.com/theyogeshji/Boli/releases/latest/download/Boli.apk)** and install it (allow "Install unknown apps" for your browser or file manager if prompted).
2. Open **Boli**, paste your Groq API key, save it, and grant **Microphone** permission.
3. Enable **Boli** in your phone's keyboard settings and switch to the **Boli** keyboard when you want to dictate.
4. Hold the voice capsule, speak, and let go.

Good to know:
- Your API key is encrypted with Android Keystore.
- Voice input is disabled in password fields.
- Includes space, delete, enter, punctuation, and a button to switch back to your normal keyboard.

## How it works
`Your voice` → `Groq Whisper (whisper-large-v3-turbo)` → `Groq gpt-oss-120b cleanup` → `Your cursor`

## Checksums (SHA-256)
Verify your downloads match the release files:
- `Boli.exe`: `4AE9D857224BB55F1369257C70F8CEDB45E4E4F47C29B167F8E07D2979662344`
- `Boli.apk`: `F533772C90D9247AF6EEE43F4B701DEA19EB8CE37631FF7F2F54613402D7DA92`

## Status
Android 1.0 is confirmed working on a Realme P4x. Version 1.1 (opt-in usage counts and update pop-up) is currently in testing.

## Privacy
See [PRIVACY.md](PRIVACY.md) for full details on what data is sent (your voice/text goes to Groq using your own API key; optional anonymous usage counts are off unless you agree).

## Developer
Built by **Yogesh**.

[![Instagram](https://img.shields.io/badge/Instagram-@theyogeshji-CE1630?style=for-the-badge&logo=instagram&logoColor=white)](https://www.instagram.com/theyogeshji/)
[![GitHub](https://img.shields.io/badge/GitHub-theyogeshji-252529?style=for-the-badge&logo=github)](https://github.com/theyogeshji)

Questions, bugs or ideas: message me on Instagram or [open an issue](https://github.com/theyogeshji/Boli/issues).

## Terms
Boli is free to download and use. This repository distributes the compiled apps only — the source code is proprietary and not open source.

© 2026 Yogesh (theyogeshji). All rights reserved.
