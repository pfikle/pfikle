# Changelog

Notable changes to pfikle. pfikle is a modified version of [Urik](https://github.com/urikdev/Urik); this file starts where pfikle diverges from it. Urik's own release history is in its [releases](https://github.com/urikdev/Urik/releases) and in this repository's git history up to the `urik-base` tag.

pfikle release tags will use the prefix `pfikle-v` (for example `pfikle-v0.1.0-alpha`) so they cannot be confused with Urik's `v0.x` and `0.x-beta` tags, which are kept as history.

## Unreleased

### Fixed

- **"Clear Learned Words" left next-word predictions behind** (2026-12-31, inherited from Urik). Settings → Privacy & Data → Clear Learned Words deleted learned words and word frequencies but kept the word pairs used for next-word prediction, and could write back the last few words typed just before. It now deletes the word pairs too and discards anything still queued. (Manage Learned Words → Delete All already deleted word pairs.)

### Documentation

- **Pre-public review of README, PRIVACY, SECURITY and the bug report template** (2026-12-31). PRIVACY now matches the app: it no longer mentions a "Clear All Data" button that doesn't exist, gives the right settings paths, explains that without a lock screen the whole database is unencrypted (clipboard included), describes pruning accurately, adds Japanese conversion choices and backups, and drops a promised in-app notice that doesn't exist. The README adds install instructions (direct and Obtainium) and says plainly what the diagnostic recorder records. SECURITY names the supported release and the signing certificate. Response times are now best effort.

### Changed

- **Release workflow action updated to run on Node 24** (2026-12-31). `softprops/action-gh-release` moves from v2.6.2 to v3.1.1 (still pinned to its exact commit); GitHub is retiring the Node 20 runtime it used. No change to what the workflow does.
- **Gradle updated from 9.5.1 to 9.9.4** (2026-12-31). The wrapper still pins the distribution's SHA-256, and the wrapper JAR matches Gradle's published checksum. The app built with 9.9.4 is byte-for-byte identical to the 0.1.0-alpha build.

## 0.1.0-alpha (2026-12-31)

First pfikle release (versionCode 1, tag `pfikle-v0.1.0-alpha`).

**This is an alpha.** It works for daily typing, but it has been tested mainly on a single phone running GrapheneOS, and not yet on standard Android builds from phone makers. Expect rough edges, and keep another keyboard enabled. Known issue:

- Switching languages is hard to discover: long-press Shift (or the language key on the Japanese layout) to switch.

Divergence point: Urik commit [`d096280`](https://github.com/urikdev/Urik/commit/d096280c7e0d8b86d3b31e4ca433f44681b5c024) ("Update readme (#858)"), tagged `urik-base`. Urik's version at that point was `0.23.1-beta` (versionCode 64), its last release. Everything below is new compared with Urik 0.23.1-beta, including one Urik fix that was merged after that release but never shipped in a Urik release.

### Fixed

- **Keyboard could size itself for the wrong orientation** (from Urik after 0.23.1-beta, [`0d3a9ac`](https://github.com/urikdev/Urik/commit/0d3a9ac), "Update posture detection handling", #843). Portrait or landscape was read from a cached system value that could be stale, for example after rotating the phone or on foldables. It is now worked out from the window's actual size and refreshed each time the keyboard opens.
- **Inline password-manager suggestions never appeared, or could not be tapped** (2026-07-20, `27f6660`). Suggestion views were inflated at a fixed 150×40 dp, which ignored each suggestion's `InlinePresentationSpec` size limits and made inflation fail silently; they were also added with `WRAP_CONTENT`, which collapsed them to zero width because their content is drawn by another process. Sizes are now clamped to each spec, and views get explicit layout parameters. Also submitted to Urik as pull request #850.
- **Faster word suggestions; no more multi-second typing freezes on long or fast-typed words** (2026-08-01, `baa56cc`). Suggestion requests piled up and each ran a full fuzzy dictionary search. The debounce is now 150 ms (was 10 ms), the search checks for cancellation every 512 nodes so superseded searches stop, and a redundant second "fat-finger" search was removed. Worst-case suggestion time in testing fell from 7,751 ms to 422 ms. Also submitted to Urik as pull request #854.
- **Crash when re-adding suggestion-bar indicator views after the bar was rebuilt** (2026-11-04, `05172c5`).
- **Password-manager autofill strip did not come back after a field was emptied** (2026-11-04, `a76d306`). After typing in a field and deleting everything, the strip stayed hidden. It now returns when the field is empty again.
- **In-app licence notices were incomplete** (2026-12-23). Settings → Open Source Licenses showed shortened licence summaries without copyright lines and omitted the Japanese dictionary data and the Material icons. It now shows each component's copyright, the full licence texts (copied at build time from `LICENSE`, `NOTICE` and `third_party/licenses/`) and the GPL notice. Dictionary Data now credits Mozc/IPAdic, and About now shows the modification notice and the no-warranty statement that GPLv3 asks for.
- **Copied passwords were saved in clipboard history** (2026-12-29). Password managers mark copied passwords and one-time codes as sensitive (Android 13+), but clipboard history stored them anyway. Clips marked sensitive are now skipped.
- **Words typed in private and incognito fields were learned** (2026-12-29). Apps such as private browser tabs, and messaging apps with an "incognito keyboard" option, ask keyboards not to learn (`IME_FLAG_NO_PERSONALIZED_LEARNING`), but the flag was ignored. In those fields pfikle no longer stores learned words, word frequencies, next-word pairs or Japanese conversion choices; suggestions still work.
- **pfikle asked Google Play Services for a newer emoji font at startup** (2026-12-29). Android's emoji library (EmojiCompat) starts itself automatically and requests a downloadable emoji font from the Google Play Services font provider where one is installed. That startup step is now removed, so pfikle makes no such request; emoji use the device's own fonts, and the emoji picker still hides emoji the device cannot draw.
- **Sharing the error log exposed more files than needed** (2026-12-29). The file-sharing setup behind Settings → Privacy & Data → Export error log covered the app's whole private files folder, although only the error log was ever shared. The log is now copied into its own folder, and only that folder can be shared.
- **Slovak had no punctuation set** (2026-12-29, inherited from Urik). Slovak fell back to English punctuation and logged an error each time. It now has its own set, with Slovak quotation marks („…“), and a test checks that every bundled language has one.
- **Emoji picked in private and incognito fields were saved to recent emoji** (2026-12-29). Recent-emoji history now pauses in fields that ask keyboards not to learn, like the rest of pfikle's learning.
- **Spaces were lost after a misspelled word, and misspellings were learned** (2026-12-30, inherited from Urik). With "Pause on misspelled word" on (the default), a space after a misspelled word only highlighted it; the next letter then joined it, so "teh quick" became "tehquick". Punctuation after a highlighted word added a stray space ("teh ,") and learned the word, and any misspelling followed directly by punctuation was learned too. Now the next letter keeps the highlighted word as typed and adds the space, punctuation attaches directly, and neither adds the word to learned words. Tapping inside a highlighted word to fix it now puts the typed letter where you tapped, instead of at the end of the word. Pressing space a second time on a highlighted word still adds it on purpose. Words already learned this way are not removed.

### Added

- **Privacy check for release builds** (2026-12-30). `scripts/verify-privacy.py` reads the release APK's manifest and the release dependency list, and fails if pfikle gains a permission (such as `INTERNET`), a component other apps can reach, backups, cleartext traffic, a debuggable flag, EmojiCompat's font-download initializer, or a networking, analytics, crash-reporting, advertising or Google Play Services library. CI runs it on every push to `main` and in the release workflow.
- **Diagnostic typing recorder for development** (2026-11-04, `e209219`; release stub committed 2026-12-15, `958e6be`). A separate `diagnostic` build type can record keyboard input events to a local file for debugging. It is off by default, skips secure fields, switches itself off after 4 hours, and is absent from `debug` and `release` builds; `scripts/verify-no-recorder.sh` checks every release APK in CI. See the README.

### Documentation

- New README, NOTICE (licence, modification notice, third-party attributions) and this changelog. Verbatim third-party licence texts added under `third_party/licenses/`.
- Corrected the licence of the Japanese conversion data: Mozc's dictionary data is under the IPAdic/NAIST and ICOT terms, not Mozc's BSD licence, and those terms must accompany every copy.
- CONTRIBUTING, SECURITY and PRIVACY updated for pfikle.
- NOTICE, the in-app licence screen and the README now also credit Guava (Apache 2.0), which the AndroidX emoji picker brings into the app.

### Changed

- **Line endings are fixed to LF on every machine** (2026-12-31). A new `.gitattributes` makes git check out text files with LF endings whatever the local settings, because files packed into the APK must be byte-identical for a local build of a release tag to match GitHub's. `scripts/sign-release.sh` also refuses to run if any file sits on disk with Windows (CRLF) endings.
- **Releases are signed on the maintainer's computer, not in CI** (2026-12-31). The build no longer reads a release key at all. GitHub Actions builds each release tag unsigned, runs the privacy checks and publishes the unsigned APK's checksum in a draft release; `scripts/sign-release.sh` rebuilds the tag locally, refuses to sign if it differs, then signs it and prepares the release files. See `docs/RELEASING.md`.
- **GitHub Actions are pinned to exact versions** (2026-12-31). Every workflow step names the exact commit of each action it uses, so a changed upstream action cannot silently alter CI or release builds.
- **Diagnostic builds are never signed with the release key** (2026-12-31). The diagnostic build, which contains the typing recorder, used the release key whenever one was configured. It now always uses the debug key, so a recorder build can never install as an update over a released pfikle.
- **New identity: pfikle.** (2026-12-23). The application ID is now `org.pfikle.keyboard`, so pfikle installs alongside Urik with its own separate data; nothing is migrated automatically. The launcher and keyboard-picker name is "pfikle." in every language. About shows "pfikle." with the version, leads its copyright block with pfikle's line (followed by Urik's, which is kept), and its links point to pfikle, including pfikle's own Buy Me a Coffee page in place of Urik's. Exported files are named `pfikle_dictionary_*.json` and `pfikle_settings_*.json`; the format is unchanged, so files exported from Urik can be imported. Versioning restarts at `0.1.0-alpha` (versionCode 1). Release tags use the `pfikle-v` prefix.
- **New launcher icon:** the pfikle. "pf." lettermark in D2 Teal, as an adaptive icon with a themed (monochrome) variant for Android 13+. The artwork is licensed GPL-3.0-only, like the code. Urik's launcher icon files are removed.
- Store metadata rewritten for pfikle (English only); Urik's translated descriptions and images removed.
- **Clipboard history is now opt-in, and short-lived by default** (2026-12-29). It used to be switched on from install, with a notice that only offered OK and an undocumented 30-day expiry. Now nothing is read from the clipboard until you choose **Turn on** on a screen that explains what is kept and who can see it. Unpinned items are deleted after 1 hour by default (24 hours, 7 days or restart-only can be chosen) and whenever the phone restarts; turning the feature off deletes the whole history. Earlier acceptances of the old notice are not carried over.
