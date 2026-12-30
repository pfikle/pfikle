#!/usr/bin/env python3
"""Fail the build if a release APK loses one of pfikle's privacy guarantees.

Checks the APK's compiled manifest (read with aapt2) and, optionally, the
release runtime dependency list:

  * permissions: only the ones in ALLOWED_PERMISSIONS (so no INTERNET);
  * components other apps can reach: only the ones in ALLOWED_EXPORTED, each
    guarded by the expected permission;
  * the application: backups off, cleartext traffic not allowed, not debuggable;
  * EmojiCompat's startup initializer stays removed (it asks the Google Play
    Services font provider for a downloadable emoji font);
  * dependencies: no networking, analytics, crash-reporting, advertising or
    Google Play Services libraries.

Usage:
  scripts/verify-privacy.py <release.apk> [--deps <dependencies.txt>]

<dependencies.txt> is the output of
  ./gradlew -q :app:dependencies --configuration releaseRuntimeClasspath

aapt2 is found through ANDROID_HOME, ANDROID_SDK_ROOT or LOCALAPPDATA, or set
AAPT2 to its path. Changing an allowlist here is a privacy decision: say why
in the commit message and in PRIVACY.md.
"""

import glob
import os
import re
import subprocess
import sys

# "{pkg}" is replaced with the APK's package name.
ALLOWED_PERMISSIONS = {
    "android.permission.VIBRATE",
    "android.permission.USE_BIOMETRIC",
    "android.permission.USE_FINGERPRINT",
    # Signature-level permission AndroidX defines to keep runtime receivers private.
    "{pkg}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
}

# Component class -> permission another app must hold to reach it (None: anyone).
ALLOWED_EXPORTED = {
    "com.urik.keyboard.MainActivity": None,  # launcher icon
    "com.urik.keyboard.UrikInputMethodService": "android.permission.BIND_INPUT_METHOD",
    "androidx.profileinstaller.ProfileInstallReceiver": "android.permission.DUMP",
}

FORBIDDEN_META_DATA = {
    "androidx.emoji2.text.EmojiCompatInitializer",
}

# Matched against "group:artifact" in the dependency tree.
FORBIDDEN_DEPENDENCIES = [
    r"^com\.squareup\.okhttp",
    r"^com\.squareup\.retrofit",
    r"^io\.ktor:ktor-client",
    r"^com\.android\.volley",
    r"^org\.chromium\.net",
    r"^com\.google\.android\.gms",
    r"^com\.google\.firebase",
    r"^com\.google\.android\.play",
    r"^com\.google\.android\.ump",
    r"^com\.crashlytics",
    r"^io\.sentry",
    r"^ch\.acra",
    r"^com\.bugsnag",
    r"^com\.microsoft\.appcenter",
    r"^com\.mixpanel",
    r"^com\.amplitude",
    r"^com\.segment",
    r"^com\.flurry",
    r"^com\.appsflyer",
    r"^com\.adjust",
    r"^com\.facebook\.android",
]

COMPONENT_TAGS = {"activity", "activity-alias", "service", "receiver", "provider"}


class Element:
    def __init__(self, tag, parent):
        self.tag = tag
        self.parent = parent
        self.attrs = {}
        self.children = []

    def walk(self):
        yield self
        for child in self.children:
            yield from child.walk()


def find_aapt2():
    if os.environ.get("AAPT2"):
        return os.environ["AAPT2"]
    for var in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        if os.environ.get(var):
            sdk = os.environ[var]
            break
    else:
        sdk = os.path.join(os.environ.get("LOCALAPPDATA", ""), "Android", "Sdk")
    found = sorted(glob.glob(os.path.join(sdk, "build-tools", "*", "aapt2*")))
    found = [f for f in found if os.path.basename(f) in ("aapt2", "aapt2.exe")]
    if not found:
        sys.exit("verify-privacy: aapt2 not found; set ANDROID_HOME or AAPT2")
    return found[-1]


ATTR_RE = re.compile(r'^A: (?:.*:)?([\w-]+)(?:\(0x[0-9a-f]+\))?=(.*)$')


def parse_manifest(apk):
    out = subprocess.run(
        [find_aapt2(), "dump", "xmltree", "--file", "AndroidManifest.xml", apk],
        check=True, capture_output=True, text=True,
    ).stdout
    root = Element("#root", None)
    stack = [(-1, root)]
    for line in out.splitlines():
        indent = len(line) - len(line.lstrip())
        text = line.strip()
        if text.startswith("E: "):
            while stack[-1][0] >= indent:
                stack.pop()
            tag = text[3:].split(" ", 1)[0]
            element = Element(tag, stack[-1][1])
            stack[-1][1].children.append(element)
            stack.append((indent, element))
        elif text.startswith("A: "):
            match = ATTR_RE.match(text)
            if match:
                name, value = match.groups()
                quoted = re.match(r'^"(.*?)"', value)
                stack[-1][1].attrs[name] = quoted.group(1) if quoted else value.split(" ")[0]
    return root


def is_true(value):
    return value is not None and value.lower() in ("true", "0xffffffff", "-1")


def check_manifest(root):
    errors = []
    manifest = next(e for e in root.walk() if e.tag == "manifest")
    pkg = manifest.attrs.get("package", "")
    allowed_permissions = {p.replace("{pkg}", pkg) for p in ALLOWED_PERMISSIONS}

    for element in root.walk():
        name = element.attrs.get("name")
        if element.tag in ("uses-permission", "uses-permission-sdk-23"):
            if name not in allowed_permissions:
                errors.append(f"permission not on the allowlist: {name}")

        elif element.tag == "application":
            if is_true(element.attrs.get("allowBackup", "true")):
                errors.append("android:allowBackup is not false")
            if is_true(element.attrs.get("usesCleartextTraffic")):
                errors.append("android:usesCleartextTraffic is true")
            if is_true(element.attrs.get("debuggable")):
                errors.append("android:debuggable is true")

        elif element.tag == "meta-data" and name in FORBIDDEN_META_DATA:
            errors.append(f"forbidden manifest entry present: {name}")

        elif element.tag in COMPONENT_TAGS:
            exported = element.attrs.get("exported")
            has_filter = any(c.tag == "intent-filter" for c in element.children)
            if not (is_true(exported) if exported is not None else has_filter):
                continue
            if name not in ALLOWED_EXPORTED:
                errors.append(f"{element.tag} reachable by other apps, not on the allowlist: {name}")
                continue
            expected = ALLOWED_EXPORTED[name]
            actual = element.attrs.get("permission")
            if expected is not None and actual != expected:
                errors.append(f"{name} must require {expected}, requires {actual}")
    return errors


def check_dependencies(path):
    errors = []
    with open(path, encoding="utf-8") as f:
        text = f.read()
    if "releaseRuntimeClasspath" not in text:
        errors.append(f"{path} does not look like the releaseRuntimeClasspath dependency tree")
    coordinates = set(re.findall(r"[+\\]--- ([\w.\-]+:[\w.\-]+)", text))
    if not coordinates:
        errors.append(f"no dependencies found in {path}")
    for coordinate in sorted(coordinates):
        if any(re.search(p, coordinate) for p in FORBIDDEN_DEPENDENCIES):
            errors.append(f"forbidden dependency: {coordinate}")
    return errors, len(coordinates)


def main(argv):
    if len(argv) not in (2, 4) or (len(argv) == 4 and argv[2] != "--deps"):
        sys.exit(__doc__)
    apk = argv[1]
    errors = check_manifest(parse_manifest(apk))
    summary = f"manifest of {apk}"
    if len(argv) == 4:
        dep_errors, count = check_dependencies(argv[3])
        errors += dep_errors
        summary += f" and {count} release dependencies"
    if errors:
        print(f"FAIL: privacy check found {len(errors)} problem(s) in {summary}:")
        for error in errors:
            print(f"  - {error}")
        return 1
    print(f"OK: privacy check passed for {summary}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
