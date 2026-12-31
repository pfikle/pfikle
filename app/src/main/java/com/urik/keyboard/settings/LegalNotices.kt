package com.urik.keyboard.settings

/**
 * Text of the in-app "Open Source Licenses" screen.
 *
 * The full licence texts are not duplicated here: the `copyLegalNotices` Gradle task copies the
 * repository's LICENSE, NOTICE and third_party/licenses/\*.txt into assets/licenses/, and
 * [build] reads them through [readAsset]. Keep [components] in step with NOTICE.
 */
object LegalNotices {
    const val ASSET_DIR = "licenses"

    data class Component(val name: String, val copyright: String, val url: String, val license: String)

    data class LicenseText(val title: String, val assetName: String)

    val components =
        listOf(
            Component(
                "Mozc open-source dictionary (Japanese conversion data)",
                "Based on IPAdic, Copyright 2000, 2001, 2002, 2003 Nara Institute of Science and " +
                    "Technology, with entries from ICOT Free Software and the public-domain " +
                    "Okinawa dictionary. Mozc: Copyright 2010-2018, Google Inc.",
                "https://github.com/google/mozc",
                "IPAdic / ICOT terms; Mozc BSD 3-Clause"
            ),
            Component(
                "FrequencyWords (spell-check word lists)",
                "Hermit Dave, derived from the OpenSubtitles corpus",
                "https://github.com/hermitdave/FrequencyWords",
                "CC BY-SA 4.0 (see Dictionary Data)"
            ),
            Component(
                "Unicode CLDR emoji annotations",
                "Copyright © 1991-2026 Unicode, Inc.",
                "https://github.com/unicode-org/cldr-json",
                "Unicode License v3"
            ),
            Component(
                "SQLCipher for Android",
                "Copyright (c) 2008-2023, ZETETIC LLC. Includes SQLite and LibTomCrypt (public domain).",
                "https://github.com/sqlcipher/sqlcipher-android",
                "BSD 3-Clause"
            ),
            Component(
                "AndroidX libraries",
                "The Android Open Source Project",
                "https://developer.android.com/jetpack/androidx",
                "Apache License 2.0"
            ),
            Component(
                "Material Components for Android",
                "Google LLC",
                "https://github.com/material-components/material-components-android",
                "Apache License 2.0"
            ),
            Component(
                "Material Symbols icons",
                "Google LLC",
                "https://github.com/google/material-design-icons",
                "Apache License 2.0"
            ),
            Component("Dagger Hilt", "The Dagger Authors", "https://github.com/google/dagger", "Apache License 2.0"),
            Component("Guava", "The Guava Authors", "https://github.com/google/guava", "Apache License 2.0"),
            Component(
                "Kotlin standard library, kotlinx.coroutines, kotlinx.serialization",
                "JetBrains s.r.o. and Kotlin Programming Language contributors",
                "https://kotlinlang.org",
                "Apache License 2.0"
            )
        )

    val licenseTexts =
        listOf(
            LicenseText("Mozc and IPAdic / ICOT licence", "mozc-LICENSE.txt"),
            LicenseText("SQLCipher for Android licence", "sqlcipher-android-LICENSE.txt"),
            LicenseText("Unicode License v3", "Unicode-License-v3.txt"),
            LicenseText("Apache License 2.0", "Apache-2.0.txt"),
            LicenseText("GNU General Public License, version 3", "LICENSE")
        )

    @Suppress("StringShouldBeRawString")
    private const val SEPARATOR = "\n\n─────────────────────────────────────\n\n"

    /**
     * @param readAsset returns the text of `assets/licenses/<name>`, or null if it can't be read.
     */
    fun build(readAsset: (String) -> String?): String = buildString {
        append("LICENCE\n\n")
        append(
            "This app is free software, licensed under the GNU General Public License, version 3 " +
                "only (GPL-3.0-only). It comes with ABSOLUTELY NO WARRANTY. The full licence " +
                "text is at the end of this page.\n\n"
        )
        append(
            "It is a modified version of Urik (https://github.com/urikdev/Urik), " +
                "Copyright © 2025 Urik Development and contributors. Modifications Copyright © " +
                "2026 pfikle contributors (https://github.com/pfikle/pfikle).\n"
        )

        append(SEPARATOR)
        append("THIRD-PARTY COMPONENTS\n\n")
        components.forEach { c ->
            append("• ${c.name}\n")
            append("  ${c.copyright}\n")
            append("  ${c.url}\n")
            append("  License: ${c.license}\n\n")
        }

        licenseTexts.forEach { t ->
            append(SEPARATOR)
            append(t.title.uppercase())
            append("\n\n")
            append(
                readAsset(t.assetName)?.trim()
                    ?: "Licence text not available in this build: $ASSET_DIR/${t.assetName}"
            )
            append("\n")
        }
    }
}
