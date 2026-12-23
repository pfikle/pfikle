# Security policy

## Supported versions

pfikle has not published a release yet. Once it does, only the latest release is supported.

Urik releases, and builds installed as `com.urik.keyboard` from Urik's GitHub or F-Droid, are not maintained by pfikle. Report issues in them to the Urik project.

## Reporting a vulnerability

**Please don't open a public issue for a security problem.**

Report it privately through GitHub: on the [pfikle repository](https://github.com/pfikle/pfikle), open the **Security** tab and choose **Report a vulnerability**.

Please include:

- What the problem is and what it could expose
- Steps to reproduce
- The version or commit affected, and your Android version
- A suggested fix, if you have one

pfikle is maintained by volunteers. We aim to acknowledge reports within 7 days and will keep you updated while we work on a fix. We're happy to credit you in the release notes if you'd like.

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
