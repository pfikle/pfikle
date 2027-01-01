# pfikle.

**Privacy Focused Input Keyboard: Local Engine** (pronounced "fickle")

*Your words. Your device. Period.*

[![CI](https://github.com/pfikle/pfikle/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/pfikle/pfikle/actions/workflows/ci.yml)
[![License: GPL-3.0-only](https://img.shields.io/badge/License-GPL--3.0--only-blue.svg)](LICENSE)

pfikle is a privacy-focused Android keyboard with swipe typing, spell checking, multilingual layouts and password-manager autofill support. It has no network permission, no telemetry and no accounts, and it works entirely on your device.

> pfikle is an independent fork of [Urik](https://github.com/urikdev/Urik), a privacy-focused Android keyboard. We thank the original developers and contributors for the excellent foundation they created. Following Urik's announcement of an indefinite development hiatus, this project continues development under a separate identity. pfikle is independently maintained and is not affiliated with or endorsed by the Urik development team. Original copyright notices and source history are preserved.

## Status

pfikle is in **alpha**. The first release, [0.1.0-alpha](https://github.com/pfikle/pfikle/releases/tag/pfikle-v0.1.0-alpha), works for daily typing, but it has been tested mainly on a single phone running GrapheneOS and not yet on standard Android builds from phone makers. Expect rough edges, and keep another keyboard enabled.

- pfikle's application ID is **`org.pfikle.keyboard`**. It installs alongside Urik (`com.urik.keyboard`) and appears separately in Android's keyboard list.
- pfikle does not take over Urik's data. To bring your learned words or settings across, use Export in Urik (Settings → Privacy & Data) and Import in pfikle.
- Releases published by Urik are Urik's, not pfikle's.

## Installing

pfikle is published on [GitHub Releases](https://github.com/pfikle/pfikle/releases). It is not on Google Play or F-Droid yet.

**Directly:** download `pfikle-v<version>.apk` from the release and open it on your phone. Android asks you to allow installs from the app you opened it with (your browser or file manager).

**With [Obtainium](https://github.com/ImranR98/Obtainium)**, which checks for updates for you: add an app with the source URL `https://github.com/pfikle/pfikle`. pfikle's releases are currently marked as pre-releases, so turn on **Include prereleases** for it.

**Then switch it on:** Android Settings → System → Keyboard → On-screen keyboard → turn on **pfikle.**, and choose it as your keyboard. Android shows a standard warning that a keyboard can collect what you type; that warning appears for every third-party keyboard.

**Check that your copy is genuine** (optional): each release lists the SHA-256 of the APK, and every official APK is signed with the certificate in [docs/release-signing-certificate.txt](docs/release-signing-certificate.txt). Updates only install over a copy signed with the same certificate.

Installing apps from outside an app store depends on your phone. Some phones show extra warnings or restrict it, and the rules vary by manufacturer and Android version, so we can't promise that pfikle installs on every device.

## Principles

- **Private.** No telemetry, keystroke exfiltration, advertising, analytics or logging of what you type.
- **Local.** Spell checking, suggestions, gesture typing and language processing work offline.
- **Open.** Source code and build instructions are public, under the GPL.
- **Independent.** No accounts, cloud services or Google Play Services are needed to use the keyboard.
- **Yours.** Your layouts, languages and preferences stay on your device. Password managers work through Android's own autofill.

The keyboard delivers what you type to the app you are typing in. What that app does with it is up to the app.

## Features

These come from Urik and are unchanged unless [CHANGELOG.md](CHANGELOG.md) says otherwise.

**Input**
- Swipe typing with geometric path matching and vertex detection
- One-handed and split modes; adaptive layout for tablets and foldables
- Long-press for character variations and custom key mapping
- Spacebar swipe to move the cursor; backspace swipe to delete the previous word
- Optional number row; hardware keyboard detection
- QWERTY, QWERTZ, AZERTY, Dvorak, Colemak, Workman, BDS (Bulgarian) and HCESAR (Portuguese) layouts

**Language**
- 19 languages, with a language toggle key and a merged-dictionaries mode for multilingual typing
- On-device spell checking with a compact binary dictionary format (URIK) and Levenshtein automaton search
- Autocorrect with an optional pause on misspelled words; URLs, emails and punctuation are skipped
- Local next-word prediction from word pairs you type
- Word learning, stored in an encrypted database
- Japanese kana-to-kanji conversion
- Emoji search with keywords

**Integration**
- Inline autofill suggestions from password managers (Android 11+)
- Optional clipboard history: off until you opt in; encrypted on the device; unpinned items deleted after 1 hour by default and at every restart

**Customization**
- 15+ themes, including Material You dynamic colour (Android 12+)
- Adjustable key size, label size, spacebar size, haptics and cursor speed
- Browse, search and delete learned words

**Privacy**
- No `INTERNET` permission
- Encrypted local storage (SQLCipher, AES-256, key held in the Android Keystore)
- No learning, suggestions or caching in password fields
- No learning in private and incognito fields (when the app asks keyboards not to learn)
- Excluded from Android cloud backup and device-to-device transfer
- Learned words can be exported and imported; word-pair and frequency data never leave the device

[PRIVACY.md](PRIVACY.md) describes exactly what is stored and how to delete it.

## What pfikle has changed so far

pfikle diverges from Urik at commit [`d096280`](https://github.com/urikdev/Urik/commit/d096280c7e0d8b86d3b31e4ca433f44681b5c024), tagged `urik-base` (Urik 0.23.1-beta). The main changes since then:

- **Privacy:** clipboard history is opt-in and short-lived (1 hour by default, and cleared at every restart); clips that password managers mark as sensitive are never saved; nothing is learned in private and incognito fields; pfikle no longer asks Google Play Services for an emoji font; the error log is shared from its own folder only.
- **Typing:** faster word suggestions without multi-second freezes; spaces are no longer lost after a word paused as misspelled, and such words are no longer learned by accident.
- **Password managers:** inline autofill suggestions now appear and can be tapped, and come back when you empty a field.
- **Releases:** reproducible builds, signed by the maintainer outside CI, with a privacy check on every release APK.
- **A diagnostic build for developers**; see below.

[CHANGELOG.md](CHANGELOG.md) lists every change.

## Building from source

Requirements:

- JDK 21 (CI uses Eclipse Temurin 21)
- Android SDK with platform 36
- No Android Studio needed; the Gradle wrapper downloads Gradle itself

```bash
git clone https://github.com/pfikle/pfikle.git
cd pfikle
./gradlew assembleDebug        # app/build/outputs/apk/debug/
```

Checks that CI runs before a change is merged:

```bash
./gradlew ktlintCheck detekt test
./gradlew assembleRelease
bash scripts/verify-no-recorder.sh app/build/outputs/apk/release/app-release-unsigned.apk
./gradlew -q :app:dependencies --configuration releaseRuntimeClasspath > app/build/release-dependencies.txt
python3 scripts/verify-privacy.py app/build/outputs/apk/release/app-release-unsigned.apk --deps app/build/release-dependencies.txt
```

The release APK is always built unsigned (`app-release-unsigned.apk`); sign your own copy with any key you like. Official releases are signed afterwards by the maintainer, and the release key never enters the build. See [docs/RELEASING.md](docs/RELEASING.md).

### Build types

| Build type | Purpose |
|---|---|
| `debug` | Everyday development |
| `release` | What gets published. Minified with R8. |
| `diagnostic` | Developer testing only. Includes the typing recorder below. Never published. |

**About the diagnostic typing recorder.** Some bugs only happen with real typing on a real phone. The `diagnostic` build contains a recorder that writes what the keyboard does to a file on the device, so a developer can replay what happened. **Because it records the text being typed, it is built so it cannot reach normal users:**

- **What it records:** each edit the keyboard sends to the app (the text committed or being composed, and cursor moves), plus up to 20 characters before and after the cursor after each edit. That can include anything typed, and text already in the field, while it is on.
- It exists only in `app/src/diagnostic/`. The `debug` and `release` builds contain an empty stand-in.
- CI runs `scripts/verify-no-recorder.sh` on every release APK and fails the build if any trace of the recorder is present.
- It is always signed with a developer's own debug key, never the pfikle release key, so it cannot be installed as an update over a published pfikle.
- Even in the diagnostic build it is off until you switch it on in its own Diagnostics screen.
- It never records password or other secure fields.
- It keeps at most about 4 MB, in the app's private storage. After 4 hours it stops recording by itself but keeps the file so you can still export it; switching it off yourself deletes the recording. The only way to get the file off the phone is the Export button, which saves it wherever you choose; the app has no network permission.

## Known limitations

- Alpha: tested mainly on GrapheneOS so far; not yet on standard Android builds from phone makers.
- Switching languages is hard to discover: long-press Shift (or the language key on the Japanese layout) to switch.
- Not on F-Droid or Google Play yet.
- Store descriptions exist in English only.
- Internal names that users don't see (the Kotlin package `com.urik.keyboard`, the `.urik` dictionary format) are kept from Urik.

## Contributing and security

- [CONTRIBUTING.md](CONTRIBUTING.md) explains how to propose changes.
- [SECURITY.md](SECURITY.md) explains how to report a vulnerability privately.

## Licence and attribution

pfikle is free software under the **GNU General Public License, version 3 only** (GPL-3.0-only); see [LICENSE](LICENSE). It is a modified version of Urik, Copyright © 2025 Urik Development and contributors. [NOTICE](NOTICE) records the modification notice, the divergence commit and every bundled third-party component.

The pfikle. launcher icon is Copyright © 2026 pfikle contributors and is also licensed GPL-3.0-only.

### Data and libraries from others

| What | From | Licence |
|---|---|---|
| Spell-check word lists | [FrequencyWords](https://github.com/hermitdave/FrequencyWords) by Hermit Dave, from the OpenSubtitles corpus | CC BY-SA 4.0 |
| Japanese conversion data | [Mozc](https://github.com/google/mozc) open-source dictionary, based on IPAdic (NAIST) and ICOT data, plus the public-domain Okinawa dictionary | IPAdic/ICOT terms ([full text](third_party/licenses/mozc-LICENSE.txt)) |
| Emoji keywords | [Unicode CLDR](https://github.com/unicode-org/cldr-json) | Unicode License v3 |
| Encrypted database | [SQLCipher for Android](https://github.com/sqlcipher/sqlcipher-android), Zetetic LLC | BSD 3-Clause |
| Icons | [Material Symbols](https://github.com/google/material-design-icons), Google | Apache 2.0 |
| Libraries | AndroidX, Material Components, Dagger Hilt, Guava, Kotlin, kotlinx | Apache 2.0 |

Urik changed each dataset when building it into the app; NOTICE describes how.
