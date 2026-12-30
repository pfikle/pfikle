package com.urik.keyboard.service

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.urik.keyboard.data.ClipboardRepository
import com.urik.keyboard.settings.ClipboardRetention
import com.urik.keyboard.settings.KeyboardSettings
import com.urik.keyboard.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner

/**
 * Tests [ClipboardRetentionManager]: clearing unpinned items after a restart and once they
 * reach the user's chosen age.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ClipboardRetentionManagerTest {
    private lateinit var context: Context
    private lateinit var repo: ClipboardRepository
    private lateinit var settingsRepo: SettingsRepository
    private lateinit var settingsFlow: MutableStateFlow<KeyboardSettings>
    private lateinit var scope: CoroutineScope
    private lateinit var manager: ClipboardRetentionManager

    private var bootId = "count:1"
    private val now = 10_000_000L

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("clipboard_retention", Context.MODE_PRIVATE).edit().clear().commit()
        repo = mock()
        settingsRepo = mock()
        settingsFlow = MutableStateFlow(
            KeyboardSettings(clipboardEnabled = true, clipboardOptedIn = true)
        )
        whenever(settingsRepo.settings).thenReturn(settingsFlow)
        whenever(repo.changes).thenReturn(MutableSharedFlow())
        runBlocking {
            whenever(repo.deleteAllUnpinned()).thenReturn(Result.success(Unit))
            whenever(repo.deleteUnpinnedOlderThan(any())).thenReturn(Result.success(Unit))
            whenever(repo.getOldestUnpinnedTimestamp()).thenReturn(null)
        }
        scope = CoroutineScope(UnconfinedTestDispatcher())
        manager = ClipboardRetentionManager(context, repo, settingsRepo, scope).apply {
            clock = { now }
            bootIdProvider = { bootId }
        }
    }

    @After
    fun tearDown() {
        scope.cancel()
    }

    @Test
    fun `first run clears unpinned items`() = runTest {
        manager.clearIfRebooted()

        verify(repo, times(1)).deleteAllUnpinned()
    }

    @Test
    fun `same boot does not clear again`() = runTest {
        manager.clearIfRebooted()
        manager.clearIfRebooted()

        verify(repo, times(1)).deleteAllUnpinned()
    }

    @Test
    fun `restart clears unpinned items again`() = runTest {
        manager.clearIfRebooted()
        bootId = "count:2"
        manager.clearIfRebooted()

        verify(repo, times(2)).deleteAllUnpinned()
    }

    @Test
    fun `failed clear is retried on the next check`() = runTest {
        whenever(repo.deleteAllUnpinned()).thenReturn(Result.failure(IllegalStateException("db closed")))
        manager.clearIfRebooted()
        whenever(repo.deleteAllUnpinned()).thenReturn(Result.success(Unit))
        manager.clearIfRebooted()
        manager.clearIfRebooted()

        verify(repo, times(2)).deleteAllUnpinned()
    }

    @Test
    fun `purgeExpired deletes unpinned items older than one hour by default`() = runTest {
        manager.purgeExpired()

        verify(repo).deleteUnpinnedOlderThan(now - 60L * 60 * 1000)
    }

    @Test
    fun `purgeExpired uses the chosen retention`() = runTest {
        settingsFlow.value = settingsFlow.value.copy(clipboardRetention = ClipboardRetention.SEVEN_DAYS)

        manager.purgeExpired()

        verify(repo).deleteUnpinnedOlderThan(now - 7L * 24 * 60 * 60 * 1000)
    }

    @Test
    fun `purgeExpired keeps items when only a restart clears them`() = runTest {
        settingsFlow.value = settingsFlow.value.copy(clipboardRetention = ClipboardRetention.RESTART_ONLY)

        manager.purgeExpired()

        verify(repo, never()).deleteUnpinnedOlderThan(any())
    }

    @Test
    fun `start clears after restart and purges expired items while active`() = runTest {
        manager.start()

        verify(repo).deleteAllUnpinned()
        verify(repo).deleteUnpinnedOlderThan(now - 60L * 60 * 1000)
    }

    @Test
    fun `expiry timer does nothing while clipboard history is off`() = runTest {
        settingsFlow.value = KeyboardSettings(clipboardEnabled = true, clipboardOptedIn = false)

        manager.start()

        verify(repo, never()).deleteUnpinnedOlderThan(any())
    }
}
