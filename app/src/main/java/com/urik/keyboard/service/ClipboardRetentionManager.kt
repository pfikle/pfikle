package com.urik.keyboard.service

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import androidx.annotation.VisibleForTesting
import androidx.core.content.edit
import com.urik.keyboard.data.ClipboardRepository
import com.urik.keyboard.di.ApplicationScope
import com.urik.keyboard.settings.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Deletes unpinned clipboard items when the phone restarts and when they reach the age the
 * user chose ([com.urik.keyboard.settings.ClipboardRetention]). Pinned items are kept.
 *
 * No scheduled jobs or extra permissions: a restart is detected on the first run afterwards
 * by comparing Android's boot count, and expiry runs as a timer while the keyboard process
 * is alive. If the phone sleeps through an expiry time, the item is deleted at the next
 * opportunity, and always before the clipboard panel shows anything.
 */
@Singleton
class ClipboardRetentionManager
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val clipboardRepository: ClipboardRepository,
    private val settingsRepository: SettingsRepository,
    @ApplicationScope private val applicationScope: CoroutineScope
) {
    private val rebootCheckLock = Mutex()

    @VisibleForTesting
    internal var clock: () -> Long = System::currentTimeMillis

    @VisibleForTesting
    internal var bootIdProvider: () -> String = ::currentBootId

    fun start() {
        applicationScope.launch {
            clearIfRebooted()
            runExpiryTimer()
        }
    }

    /** Deletes unpinned items if the phone has restarted since this last ran. */
    suspend fun clearIfRebooted() {
        rebootCheckLock.withLock {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val currentBootId = bootIdProvider()
            if (prefs.getString(KEY_BOOT_ID, null) == currentBootId) return
            if (clipboardRepository.deleteAllUnpinned().isSuccess) {
                prefs.edit { putString(KEY_BOOT_ID, currentBootId) }
            }
        }
    }

    /** Deletes unpinned items older than the user's chosen retention time. */
    suspend fun purgeExpired() {
        val maxAgeMs = settingsRepository.settings.first().clipboardRetention.maxAgeMs ?: return
        clipboardRepository.deleteUnpinnedOlderThan(clock() - maxAgeMs)
    }

    private suspend fun runExpiryTimer() {
        combine(
            settingsRepository.settings
                .map { it.isClipboardFullyActive to it.clipboardRetention.maxAgeMs }
                .distinctUntilChanged(),
            clipboardRepository.changes.onStart { emit(Unit) }
        ) { activeAndMaxAge, _ -> activeAndMaxAge }
            .collectLatest { (active, maxAgeMs) ->
                if (!active || maxAgeMs == null) return@collectLatest
                while (true) {
                    clipboardRepository.deleteUnpinnedOlderThan(clock() - maxAgeMs)
                    val oldest = clipboardRepository.getOldestUnpinnedTimestamp() ?: break
                    delay((oldest + maxAgeMs - clock()).coerceAtLeast(MIN_WAIT_MS))
                }
            }
    }

    private fun currentBootId(): String {
        val bootCount = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)
        if (bootCount >= 0) return "count:$bootCount"
        val bootTimeMinutes = (System.currentTimeMillis() - SystemClock.elapsedRealtime()) / MS_PER_MINUTE
        return "time:$bootTimeMinutes"
    }

    private companion object {
        const val PREFS_NAME = "clipboard_retention"
        const val KEY_BOOT_ID = "last_boot_id"
        const val MIN_WAIT_MS = 1_000L
        const val MS_PER_MINUTE = 60_000L
    }
}
