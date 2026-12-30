package com.urik.keyboard.ui.keyboard.components

import com.urik.keyboard.utils.CacheMemoryManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class PunctuationLoaderTest {
    private lateinit var loader: PunctuationLoader

    private val context get() = RuntimeEnvironment.getApplication()

    @Before
    fun setup() {
        val cacheMemoryManager = CacheMemoryManager(context)
        loader = PunctuationLoader(context, cacheMemoryManager)
    }

    @Test
    fun `loadPunctuation returns non-empty list for valid language`() {
        val result = loader.loadPunctuation("en")
        assertTrue("Expected non-empty punctuation list", result.isNotEmpty())
    }

    @Test
    fun `loadPunctuation returns English fallback for unknown language`() {
        val englishPunctuation = loader.loadPunctuation("en")
        val result = loader.loadPunctuation("xx_nonexistent")
        assertEquals(englishPunctuation, result)
    }

    @Test
    fun `loadPunctuation caches results across calls`() {
        val first = loader.loadPunctuation("en")
        val second = loader.loadPunctuation("en")
        assertTrue("Cached result should be same instance", first === second)
    }

    @Test
    fun `cleanup invalidates cache without throwing`() {
        loader.loadPunctuation("en")
        loader.cleanup()
        // After cleanup, next call should reload (not crash)
        val result = loader.loadPunctuation("en")
        assertTrue(result.isNotEmpty())
    }

    @Test
    fun `DEFAULT_PUNCTUATION contains expected base punctuation`() {
        val defaults = PunctuationLoader.DEFAULT_PUNCTUATION
        assertTrue(defaults.contains("."))
        assertTrue(defaults.contains(","))
        assertTrue(defaults.contains("?"))
        assertTrue(defaults.contains("!"))
    }

    @Test
    fun `every dictionary language has its own punctuation file`() {
        val languages = context.assets.list("dictionaries")!!
            .filter { it.endsWith(".urik") }
            .map { it.removeSuffix(".urik") }
        val punctuationFiles = context.assets.list("punctuation")!!.toSet()

        val missing = languages.filterNot { "$it.json" in punctuationFiles }

        assertEquals(emptyList<String>(), missing)
    }

    @Test
    fun `Slovak uses low and high quotation marks`() {
        val result = loader.loadPunctuation("sk")

        assertTrue(result.contains("\u201E"))
        assertTrue(result.contains("\u201C"))
    }
}
