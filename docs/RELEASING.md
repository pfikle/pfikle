# Releasing pfikle

How a pfikle release is built, signed and published. The short version: GitHub Actions builds every release unsigned and publishes its checksum; the maintainer rebuilds the same tag locally, checks the result is identical, and signs it with the release key. The release key never leaves the maintainer's computer and password manager.

Nothing here makes anything public until the last step, which is a deliberate click on "Publish release".

## Why it works this way

- **The key stays off GitHub.** Anyone who has the release key can publish an update that every pfikle user's phone will accept. Keeping it out of CI secrets removes one place it could leak from.
- **Builds are reproducible.** Building the same tag twice gives a byte-for-byte identical unsigned APK. (The APK records the commit it was built from, so only builds of the same commit match.) That lets anyone check that a published APK was built from the published source, and it is what F-Droid needs to ship our signed APK instead of signing its own copy (see [F-Droid](#f-droid) below).
- **Debug and diagnostic builds never use the release key.** The diagnostic build contains the typing recorder; it is always signed with a developer's debug key, so it can never install as an update over a release.

## One-time setup: the release key

Do this once, on the maintainer's own computer.

1. In a folder **outside the repository and outside any cloud-synced folder**, create the key with the JDK's `keytool`:

   ```bash
   keytool -genkeypair -v -storetype PKCS12 -keystore pfikle-release.p12 \
     -alias pfikle -keyalg RSA -keysize 4096 -validity 12000 -dname "CN=pfikle"
   ```

   `keytool` asks for a password. Use a long, generated one. The certificate name is just `CN=pfikle`, with no personal details, because anyone can read it from the APK. The key is valid for about 33 years.

2. Store **both** the file `pfikle-release.p12` and its password in the password manager. Make an **offline backup** too (for example an encrypted USB stick kept somewhere safe). If the key is lost, no one can ever publish an update that installs over existing pfikle installs again; users would have to uninstall and lose their data.

3. Print the certificate's fingerprint:

   ```bash
   keytool -list -v -keystore pfikle-release.p12 -alias pfikle
   ```

   Copy the `SHA256:` line into [`docs/release-signing-certificate.txt`](release-signing-certificate.txt) as `SHA-256: AB:CD:…` and commit it. The fingerprint is public information: it lets users and `scripts/sign-release.sh` check that an APK was signed with the real pfikle key.

4. Delete the local copy of `pfikle-release.p12`. Fetch it from the password manager when you sign a release, and delete it again afterwards.

Never commit the key, never put its password on a command line or in an environment variable, and never paste either into an issue, chat or log.

## Making a release

1. **Prepare.** On a branch from `main`: raise `versionCode` by exactly 1 (never reuse a number) and set `versionName` in `app/build.gradle.kts`, and move the CHANGELOG's "Unreleased" entries under the new version. Run the usual checks (see [CONTRIBUTING](../CONTRIBUTING.md)) and merge into `main`.

2. **Tag.** Tags are named `pfikle-v<versionName>`, for example `pfikle-v0.1.0-alpha`:

   ```bash
   git tag -a pfikle-v0.1.0-alpha -m "pfikle 0.1.0-alpha"
   git push origin pfikle-v0.1.0-alpha
   ```

3. **Let GitHub build it.** The Release workflow builds the tag unsigned, runs `verify-no-recorder.sh` and `verify-privacy.py`, keeps the unsigned APK as a workflow artifact for 30 days, and creates a **draft** release whose description includes the unsigned APK's SHA-256. Drafts are visible only to maintainers.

4. **Rebuild and sign locally.** Check out the tag on a clean tree, fetch the key from the password manager, and run the signing script with the checksum from the draft release:

   ```bash
   git fetch --tags
   git switch --detach pfikle-v0.1.0-alpha
   scripts/sign-release.sh pfikle-v0.1.0-alpha /path/to/pfikle-release.p12 --expect <unsigned SHA-256 from the draft>
   ```

   The script rebuilds from clean, runs both privacy checks, refuses to continue if any file has Windows (CRLF) line endings on disk or if the unsigned APK differs from GitHub's, signs it (`apksigner` asks for the password), checks the signature against `docs/release-signing-certificate.txt`, makes a source archive of the tag and writes `SHA256SUMS.txt`. Everything lands in `dist/<tag>/`. Delete your local copy of the key when it finishes.

   If the checksums differ, do not sign. Find out why first: a difference means the two builds did not use exactly the same inputs.

5. **Upload to the draft.** The script prints the command, for example:

   ```bash
   gh release upload pfikle-v0.1.0-alpha dist/pfikle-v0.1.0-alpha/pfikle-v0.1.0-alpha.apk \
     dist/pfikle-v0.1.0-alpha/pfikle-v0.1.0-alpha-source.tar.gz dist/pfikle-v0.1.0-alpha/SHA256SUMS.txt -R pfikle/pfikle
   ```

6. **Check, then publish.** Install the signed APK over the previous release on a test phone and confirm it updates in place and keeps its data. Edit the draft's notes from the CHANGELOG, mark alpha releases as pre-releases, and work through the checklist in [SOURCE_AND_RELEASES.md](SOURCE_AND_RELEASES.md#checklist-before-publishing-a-release). Only then click **Publish release**.

## Checking a downloaded APK

Anyone can check a pfikle APK:

```bash
sha256sum -c SHA256SUMS.txt
apksigner verify --print-certs pfikle-v0.1.0-alpha.apk
```

The `Signer #1 certificate SHA-256 digest` must match [`docs/release-signing-certificate.txt`](release-signing-certificate.txt). To check it was built from the published source, build the tag yourself (`./gradlew assembleRelease`) and compare your unsigned APK's SHA-256 with the one in the release description.

## F-Droid

F-Droid normally builds apps itself and signs them with its own key. An app signed by F-Droid cannot update one signed by us (or the other way round) without uninstalling, which deletes the keyboard's data. F-Droid can instead publish the developer's signed APK when its own build of the same source is identical. pfikle aims for that, so the F-Droid and GitHub versions can update each other. Applying to F-Droid is a later step.
