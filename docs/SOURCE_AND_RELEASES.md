# Corresponding source for pfikle releases

pfikle is licensed under GPL-3.0-only. Section 6 of the GPL says that anyone who distributes the app in binary form (an APK) must also make the matching source code available. This page says how pfikle does that. It applies from the first pfikle release; there are no releases yet.

## What we publish for every release

Every APK we distribute will be built from a tag in the public repository, and the GitHub release page for that tag will offer:

1. **The APK** and its SHA-256 checksum.
2. **The tag**, named `pfikle-v<version>` (for example `pfikle-v0.1.0-alpha`). It points at the exact commit the APK was built from.
3. **A source archive** of that tag. GitHub generates these automatically, and we also attach our own copy to the release so it doesn't depend on GitHub's archive service.
4. **Release notes** taken from [CHANGELOG.md](../CHANGELOG.md).

The source, the binary and the instructions sit together in the same place, at no charge. That is the method described in GPLv3 section 6(d).

## What "corresponding source" includes

Everything needed to build, install and run the same app from source:

- All Kotlin source code, resources and bundled assets (dictionaries, layouts, emoji data)
- The Gradle build scripts, the Gradle wrapper and the dependency version catalog (`gradle/libs.versions.toml`)
- `scripts/verify-no-recorder.sh`, `scripts/verify-privacy.py`, `scripts/sign-release.sh` and the CI workflows that build releases ([docs/RELEASING.md](RELEASING.md) describes the process)
- The build instructions in the [README](../README.md)
- [LICENSE](../LICENSE), [NOTICE](../NOTICE) and `third_party/licenses/`

Dependencies are downloaded from public Maven repositories during the build. They are system libraries or separately published libraries, and are identified by exact version in the version catalog.

The release signing key and its passwords are **not** part of the corresponding source. They identify who published an APK; they are not needed to build, install or run your own copy. Anyone can build an APK from source and sign it with their own key.

## Installation information (GPLv3 section 6, "User Products")

Phones count as "User Products" under the GPL. pfikle adds nothing that stops you installing a modified version: no lock to our signing key, no licence check, no hardware binding. To install your own build:

- Uninstall the pfikle build signed by us first, because Android only accepts an update signed with the same key. Uninstalling deletes the keyboard's local data, so export your learned words first (Settings → Privacy & Data → Export Dictionary).
- Then install your own build, signed with any key you like.

Some Android versions and vendors restrict installing apps from outside an app store. Those restrictions come from the operating system, not from pfikle.

## How long the source stays available

The source for a version stays available for at least as long as we offer its APK, as section 6(d) requires. We intend to keep every release tag and source archive permanently. If the project ever moves away from GitHub, the tags and source archives move with it.

## Checklist before publishing a release

- [ ] The release is built from a clean checkout of the tag, with no local changes.
- [ ] `./gradlew ktlintCheck detekt test assembleRelease` passes.
- [ ] `scripts/verify-no-recorder.sh` passes on the release APK.
- [ ] `scripts/verify-privacy.py` passes on the release APK with its dependency list.
- [ ] The unsigned APK built locally matches the GitHub Actions build of the tag (`scripts/sign-release.sh --expect`).
- [ ] The APK's package ID, version and signing certificate are what we intended; the certificate matches `docs/release-signing-certificate.txt`.
- [ ] The signed APK installs as an update over the previous release and keeps its data.
- [ ] The source archive is attached and opens cleanly.
- [ ] NOTICE and `third_party/licenses/` are current for the dependencies in this release.
- [ ] CHANGELOG.md has an entry for the version.
