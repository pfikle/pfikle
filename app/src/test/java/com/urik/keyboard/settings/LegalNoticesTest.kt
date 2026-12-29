package com.urik.keyboard.settings

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LegalNoticesTest {
    // Unit tests run with the app module as the working directory.
    private val repoRoot = File("..").canonicalFile

    private fun sourceFileFor(assetName: String): File = when (assetName) {
        "LICENSE", "NOTICE" -> File(repoRoot, assetName)
        else -> File(repoRoot, "third_party/licenses/$assetName")
    }

    @Test
    fun `every licence text shown in the app exists in the repository`() {
        LegalNotices.licenseTexts.forEach { text ->
            val file = sourceFileFor(text.assetName)
            assertTrue("Missing ${file.path}", file.isFile && file.length() > 0)
        }
    }

    @Test
    fun `every licence file in third_party is shown in the app`() {
        val shown = LegalNotices.licenseTexts.map { it.assetName }.toSet()
        File(repoRoot, "third_party/licenses")
            .listFiles { f -> f.extension == "txt" }
            .orEmpty()
            .forEach { assertTrue("${it.name} is not shown in the app", it.name in shown) }
    }

    @Test
    fun `page includes GPL notice, modification notice and each full licence text`() {
        val page = LegalNotices.build { name -> "<<text of $name>>" }

        assertTrue(page.contains("GPL-3.0-only"))
        assertTrue(page.contains("ABSOLUTELY NO WARRANTY"))
        assertTrue(page.contains("modified version of Urik"))
        LegalNotices.licenseTexts.forEach { assertTrue(page.contains("<<text of ${it.assetName}>>")) }
        LegalNotices.components.forEach { assertTrue(page.contains(it.name)) }
    }

    @Test
    fun `page names IPAdic copyright holder for the Japanese data`() {
        val page = LegalNotices.build { null }

        assertTrue(page.contains("Nara Institute of Science and Technology"))
    }

    @Test
    fun `missing asset is reported instead of failing`() {
        val page = LegalNotices.build { name -> if (name == "Apache-2.0.txt") null else "ok" }

        assertTrue(page.contains("Licence text not available in this build: licenses/Apache-2.0.txt"))
        assertFalse(page.contains("Licence text not available in this build: licenses/LICENSE"))
    }
}
