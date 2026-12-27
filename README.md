<p align="center">
  <img src="assets/banner.svg" alt="BOLI: Hold. Speak. Let go." width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/platform-Windows%20%7C%20Android-EB253B?style=for-the-badge" alt="Windows and Android">
  <img src="https://img.shields.io/badge/version-1.2-161619?style=for-the-badge" alt="Version 1.2">
  <img src="https://img.shields.io/badge/license-MIT-161619?style=for-the-badge" alt="MIT license">
  <img src="https://img.shields.io/github/actions/workflow/status/theyogeshji/Boli/build-android.yml?branch=main&style=for-the-badge&label=APK%20Build" alt="Android APK Build">
</p>

<p align="center"><b>Free, native AI voice typing in English, Hindi and Hinglish — a lightweight Wispr Flow alternative for Windows and Android.</b></p>

<p align="center">
  <a href="https://github.com/theyogeshji/Boli/releases/latest">Download v1.2</a> ·
  <a href="#preview">Preview</a> ·
  <a href="#quick-start">Quick start</a> ·
  <a href="#build-from-source">Build from source</a> ·
  <a href="CHANGELOG.md">Changelog</a> ·
  <a href="PRIVACY.md">Privacy</a>
</p>

---

## Download (v1.2 — Redesign)

| Platform | File | Requirements |
|---|---|---|
| **Windows** | **[Download Boli.exe](https://github.com/theyogeshji/Boli/releases/latest/download/Boli.exe)** | Windows 10/11 (.NET Framework 4.x built in) |
| **Android** | **[Download Boli.apk](https://github.com/theyogeshji/Boli/releases/latest/download/Boli.apk)** | Android 7.0 or later |

Browse all versions on the [Releases page](https://github.com/theyogeshji/Boli/releases).

---

## Preview

### Rendered Windows UI & Floating LED Capsule
<p align="center">
  <img src="assets/preview.png" alt="Boli v1.2 Windows app and floating LED dot-matrix capsule" width="88%">
</p>

### Brand Identity — *Capsule to Text*
<p align="center">
  <img src="assets/brand-sheet.jpg" alt="Boli Capsule to Text icon brand identity sheet" width="88%">
</p>

### Design Blueprint — Windows & Android (*Tactile Signal Hardware*)
<p align="center">
  <img src="assets/ui-blueprint.jpg" alt="Boli Windows and Android Tactile Signal Hardware UI blueprint" width="88%">
</p>

---

## Why Boli
Speak naturally and get clean, punctuated text right where your cursor is. No web wrapper or Electron bloat — a single-file C# WinForms app on Windows and a pure Java voice keyboard with zero external libraries on Android.

| Feature | What it does |
|---|---|
| Three outputs | **English**, **Hindi (देवनागरी)**, **Hinglish (Roman letters)** |
| AI cleanup | Removes fillers (`um`, `uh`, `matlab`), keeps your self-corrections, fixes punctuation |
| Writing styles | **Clean**, **Formal**, **Off** |
| Special words | Spells your names, brands, and technical terms correctly |
| LED voice capsule | Tactile signal-red hold button & dot-matrix waveform while listening and processing |
| Inline controls | Switch language & style right on Windows **Home** or on the Android keyboard |

## Quick start
You need an internet connection and your own free [Groq API key](https://console.groq.com/keys). Groq's free tier has usage limits.

### Windows
1. Download **[Boli.exe](https://github.com/theyogeshji/Boli/releases/latest/download/Boli.exe)** and open it.
   - Because `Boli.exe` is an unsigned indie app, Windows SmartScreen may show a warning. If you trust this download, click **More info** → **Run anyway**.
2. Paste your Groq API key in **Settings** (it saves encrypted for your Windows account via DPAPI).
3. Click in any text box, hold **Right Ctrl**, speak, and release.

Good to know:
- Change the talk key in Settings (`R-Ctrl`, `F8`, `F9`, `ScrLk`, or `Pause`).
- Boli replaces your clipboard with the transcribed result, cannot paste into apps running as administrator, and records up to ~2 minutes per dictation.

### Android (7.0 and later)
1. Download **[Boli.apk](https://github.com/theyogeshji/Boli/releases/latest/download/Boli.apk)** and install it (allow *Install unknown apps* if prompted).
2. Open **Boli** and follow the 3-step checklist:
   - `01` Paste & save your **Groq API key** (encrypted with Android Keystore).
   - `02` Allow **Microphone** permission.
   - `03` **Enable** and **Select** the **Boli** voice keyboard.
3. Hold the circular red button / waveform bar, speak, and let go.

Good to know:
- Voice input is automatically disabled in password fields.
- Includes `ABC` (switch back to normal keyboard), `,`, `space`, `.`, delete, and enter keys.

## How it works
`Your voice` → `Groq Whisper (whisper-large-v3-turbo)` → `Groq gpt-oss-120b cleanup` → `Your cursor`

## Build from source

### Windows
1. Go to the `windows/` folder (`Boli.cs`, `build.bat`, `boli.ico`).
2. Double-click `build.bat` — compiles cleanly with Windows' built-in .NET Framework `csc.exe`.

### Android (GitHub Actions — no local SDK needed)
This repo includes [`.github/workflows/build-android.yml`](.github/workflows/build-android.yml), which builds, aligns, signs, and verifies `android/Boli.apk` automatically on every push to `main` touching `android/**` (or manually via the **Actions** tab).

To build from a fork, add two repository secrets:
- `BOLI_KEYSTORE_B64` — base64-encoded keystore file (never commit `.keystore` files!)
- `BOLI_KEYSTORE_PASS` — keystore password

Or build locally on Ubuntu:
```bash
sudo apt install -y default-jdk aapt apksigner zipalign dalvik-exchange android-sdk-platform-23
cd android && sh build.sh
```

## Project layout
```text
windows/    Windows app (single C# file, build.bat, multi-size boli.ico)
android/    Android voice keyboard (pure Java, zero external libraries)
firebase/   Firestore security rules (opt-in usage counts & update notices)
assets/     Banner, icon, brand sheet, UI blueprint, and rendered preview
.github/    Automated Android APK build workflow
```

If you fork Boli, replace the Firebase project ID and web key in `windows/Boli.cs` and `android/src/com/theyogeshji/boli/Stats.java` with your own.

## Checksums (SHA-256) — v1.2
Verify your downloads match the release binaries:
- `Boli.exe`: `A590EAEB98750F51133E0F1EC4F2A3785DBB48455C691A320F850B975B646B6E`
- `Boli.apk`: `230E90516B1D99CEF2B00D5E4F1DF5DB96CBCF2326B9A9FA3345589516086DB2`

## Privacy
See [PRIVACY.md](PRIVACY.md) for full details (voice/text goes to Groq using your own API key; optional anonymous usage counts are off unless you opt in).

## Developer
Built by **Yogesh**.

[![Instagram](https://img.shields.io/badge/Instagram-@theyogeshji-EB253B?style=for-the-badge&logo=instagram&logoColor=white)](https://www.instagram.com/theyogeshji/)
[![GitHub](https://img.shields.io/badge/GitHub-theyogeshji-161619?style=for-the-badge&logo=github)](https://github.com/theyogeshji)

Questions, bugs or ideas: message me on Instagram or [open an issue](https://github.com/theyogeshji/Boli/issues).

## License
[MIT](LICENSE) © 2026 Yogesh (`theyogeshji`)
