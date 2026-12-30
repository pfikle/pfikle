# Contributing to pfikle

Thanks for helping. pfikle is a small, independently maintained fork of Urik, so please read this before you start.

## What we accept

- Bug fixes
- Translation fixes and new languages
- Feature ideas, discussed in an issue first

Please don't open pull requests for features that haven't been agreed in an issue.

## Privacy rules

pfikle is a privacy-first keyboard. A pull request that breaks any of these will be declined:

- No network access of any kind. The app must not request `android.permission.INTERNET`.
- No analytics, telemetry, crash reporting services or advertising.
- No dependencies that contact a server at runtime.
- No new permissions, and no new components other apps can reach. `scripts/verify-privacy.py` checks the release APK's permissions, reachable components and dependencies against allowlists; changing an allowlist needs a reason in the pull request and in [PRIVACY.md](PRIVACY.md).
- Nothing typed is stored except what [PRIVACY.md](PRIVACY.md) documents, and nothing from password or other secure fields.
- Anything that records typed text for debugging must be opt-in, local only, and impossible in release builds. The diagnostic recorder in `app/src/diagnostic/` is the pattern to follow, and `scripts/verify-no-recorder.sh` must keep passing.

## How to contribute

1. Look for an existing issue. If there isn't one, open it and describe the bug or idea.
2. Fork the repository and create a branch from `main`, one branch per fix or feature.
3. Make the change. Add or update tests.
4. Run the same checks CI runs (JDK 21):

   ```bash
   ./gradlew ktlintCheck detekt test
   ./gradlew assembleRelease
   bash scripts/verify-no-recorder.sh app/build/outputs/apk/release/app-release-unsigned.apk
   ./gradlew -q :app:dependencies --configuration releaseRuntimeClasspath > app/build/release-dependencies.txt
   python3 scripts/verify-privacy.py app/build/outputs/apk/release/app-release-unsigned.apk --deps app/build/release-dependencies.txt
   ```

5. Open a pull request against `main`. Use `Fixes #N` to link the issue, and say how you tested it, including on a device if the change affects typing.

## Code standards

- ktlint and detekt must pass; CI enforces both.
- Existing tests must pass.
- Code must work on Android 8.0 (API 26) and later.

## Translations

- English: `app/src/main/res/values/strings.xml`
- Other languages: `app/src/main/res/values-<code>/strings.xml`

## Licence of contributions

pfikle is licensed under the GNU General Public License, version 3 only (GPL-3.0-only). By submitting a contribution you agree that it is licensed under the same terms. Keep existing copyright notices and attributions. If you add third-party code or data, its licence must be compatible with GPL-3.0-only, and you must add its notice to [NOTICE](NOTICE) and its licence text to `third_party/licenses/`.

## Security issues

Please don't report vulnerabilities in public issues. See [SECURITY.md](SECURITY.md).

## Conduct

Everyone taking part is expected to follow the [Code of Conduct](CODE_OF_CONDUCT.md).
