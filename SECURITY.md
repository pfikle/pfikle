# Security policy

## Supported versions

Only the latest pfikle release is supported. Fixes go into a new release rather than into older ones.

Official pfikle APKs are published only on [GitHub Releases](https://github.com/pfikle/pfikle/releases) and are signed with the certificate in [docs/release-signing-certificate.txt](docs/release-signing-certificate.txt). A copy signed with any other certificate is not ours.

Urik releases, and builds installed as `com.urik.keyboard` from Urik's GitHub or F-Droid, are not maintained by pfikle. Report issues in them to the Urik project.

## Reporting a vulnerability

**Please don't open a public issue for a security problem.**

Report it privately by email to **admin@pfikle.org**.

Please include:

- What the problem is and what it could expose
- Steps to reproduce
- The version or commit affected, and your Android version
- A suggested fix, if you have one

pfikle is maintained by volunteers. We acknowledge reports as soon as we can and will keep you updated while we work on a fix. We're happy to credit you in the release notes if you'd like.

Never include real passwords or other real personal data in a report. Use made-up test data.

## Scope

pfikle's design goals are: no network access, local encrypted storage (SQLCipher), no analytics or telemetry, and no cloud sync.

**In scope**

- Typed text leaking anywhere other than the app being typed into: logs, files, IPC, broadcasts, backups or the clipboard
- Secure-field handling: anything learned, cached or recorded from password fields
- Weaknesses in how local data is encrypted
- Exported components or permissions that other apps could abuse
- Any network-capable code or dependency
- Any path by which the diagnostic recorder could end up in a release build

**Out of scope**

- Attacks that need full file-system access on an already compromised or rooted device
- Social engineering
- Bugs in third-party libraries that pfikle uses correctly (please report those upstream; tell us too if pfikle is affected)
- What the app you type into does with the text you give it
