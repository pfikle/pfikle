package com.urik.keyboard.settings

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.urik.keyboard.data.WordFrequencyRepository
import com.urik.keyboard.data.database.KeyboardDatabase
import com.urik.keyboard.data.database.LearnedWord
import com.urik.keyboard.utils.CacheMemoryManager
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsRepositoryClearLearnedWordsTest {
    private lateinit var database: KeyboardDatabase
    private lateinit var wordFrequencyRepository: WordFrequencyRepository
    private lateinit var repository: SettingsRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database =
            Room
                .inMemoryDatabaseBuilder(context, KeyboardDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        wordFrequencyRepository = mock()
        repository = SettingsRepository(context, database, mock<CacheMemoryManager>(), wordFrequencyRepository)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `clearLearnedWords deletes learned words, frequencies and word pairs`() = runTest {
        val now = System.currentTimeMillis()
        database.learnedWordDao().insertWord(
            LearnedWord(word = "pfikle", wordNormalized = "pfikle", languageTag = "en", characterCount = 6)
        )
        database.userWordFrequencyDao().incrementFrequency("en", "hello", now)
        database.userWordBigramDao().incrementBigram("en", "thank", "you", now)
        database.userWordBigramDao().incrementBigram("de", "guten", "tag", now)

        val result = repository.clearLearnedWords()

        assertTrue(result.isSuccess)
        assertTrue(database.learnedWordDao().getAllLearnedWords().isEmpty())
        assertEquals(0, database.userWordFrequencyDao().getTotalCount())
        assertEquals(0, database.userWordBigramDao().getTotalCount())
    }

    @Test
    fun `clearLearnedWords discards queued writes instead of flushing them`() = runTest {
        repository.clearLearnedWords()

        verify(wordFrequencyRepository, times(2)).discardPendingAndClearCache()
        verify(wordFrequencyRepository, never()).clearCache()
    }
}
