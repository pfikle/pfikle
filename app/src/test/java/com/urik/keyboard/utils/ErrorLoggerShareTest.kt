package com.urik.keyboard.utils

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.urik.keyboard.R
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.xmlpull.v1.XmlPullParser

@RunWith(RobolectricTestRunner::class)
class ErrorLoggerShareTest {
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        ErrorLogger.resetForTesting()
        ErrorLogger.init(context)
    }

    @Test
    fun `shared copy lives in the share folder and matches the log`() {
        val copy = ErrorLogger.exportLogForSharing(context.cacheDir)

        assertEquals(File(context.cacheDir, ErrorLogger.SHARE_DIR_NAME), copy.parentFile)
        assertEquals(ErrorLogger.exportLog().readText(), copy.readText())
    }

    @Test
    fun `share folder holds only the latest copy`() {
        val shareDir = File(context.cacheDir, ErrorLogger.SHARE_DIR_NAME).apply { mkdirs() }
        File(shareDir, "stale.txt").writeText("old")

        ErrorLogger.exportLogForSharing(context.cacheDir)

        assertEquals(1, shareDir.listFiles()!!.size)
    }

    @Test
    fun `file provider exposes only the share folder`() {
        val roots = mutableListOf<Triple<String, String?, String?>>()
        context.resources.getXml(R.xml.file_paths).use { parser ->
            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType == XmlPullParser.START_TAG && parser.name != "paths") {
                    roots += Triple(
                        parser.name,
                        parser.getAttributeValue(null, "name"),
                        parser.getAttributeValue(null, "path")
                    )
                }
            }
        }

        assertEquals(1, roots.size)
        assertEquals("cache-path", roots[0].first)
        assertEquals("${ErrorLogger.SHARE_DIR_NAME}/", roots[0].third)
    }
}
