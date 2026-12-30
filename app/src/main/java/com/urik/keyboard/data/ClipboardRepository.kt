package com.urik.keyboard.data

import com.urik.keyboard.data.database.ClipboardDao
import com.urik.keyboard.data.database.ClipboardItem
import com.urik.keyboard.utils.ErrorLogger
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@Singleton
class ClipboardRepository
@Inject
constructor(private val clipboardDao: ClipboardDao) {
    private val _changes =
        MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** Emits when unpinned items are added or unpinned, so expiry can be rescheduled. */
    val changes: SharedFlow<Unit> = _changes.asSharedFlow()

    suspend fun addItem(content: String): Result<Unit> = try {
        val item =
            ClipboardItem(
                content = content,
                timestamp = System.currentTimeMillis()
            )
        clipboardDao.insert(item)

        val currentCount = clipboardDao.getUnpinnedCount()
        if (currentCount > com.urik.keyboard.KeyboardConstants.DatabaseConstants.MAX_CLIPBOARD_ITEMS) {
            clipboardDao.enforceMaxItems()
        }
        _changes.tryEmit(Unit)

        Result.success(Unit)
    } catch (e: Exception) {
        ErrorLogger.logException(
            component = "ClipboardRepository",
            severity = ErrorLogger.Severity.HIGH,
            exception = e,
            context = mapOf("operation" to "addItem")
        )
        Result.failure(e)
    }

    suspend fun getRecentItems(): Result<List<ClipboardItem>> = try {
        Result.success(clipboardDao.getRecentItems())
    } catch (e: Exception) {
        ErrorLogger.logException(
            component = "ClipboardRepository",
            severity = ErrorLogger.Severity.HIGH,
            exception = e,
            context = mapOf("operation" to "getRecentItems")
        )
        Result.success(emptyList())
    }

    suspend fun getPinnedItems(): Result<List<ClipboardItem>> = try {
        Result.success(clipboardDao.getPinnedItems())
    } catch (e: Exception) {
        ErrorLogger.logException(
            component = "ClipboardRepository",
            severity = ErrorLogger.Severity.HIGH,
            exception = e,
            context = mapOf("operation" to "getPinnedItems")
        )
        Result.success(emptyList())
    }

    suspend fun togglePin(id: Long, pinned: Boolean): Result<Unit> = try {
        if (pinned) {
            clipboardDao.updatePinned(id, true)
        } else {
            clipboardDao.unpinAndTouch(id, System.currentTimeMillis())
            _changes.tryEmit(Unit)
        }
        Result.success(Unit)
    } catch (e: Exception) {
        ErrorLogger.logException(
            component = "ClipboardRepository",
            severity = ErrorLogger.Severity.HIGH,
            exception = e,
            context = mapOf("operation" to "togglePin", "id" to id.toString())
        )
        Result.failure(e)
    }

    suspend fun deleteItem(id: Long): Result<Unit> = try {
        clipboardDao.delete(id)
        Result.success(Unit)
    } catch (e: Exception) {
        ErrorLogger.logException(
            component = "ClipboardRepository",
            severity = ErrorLogger.Severity.HIGH,
            exception = e,
            context = mapOf("operation" to "deleteItem", "id" to id.toString())
        )
        Result.failure(e)
    }

    suspend fun deleteAllUnpinned(): Result<Unit> = try {
        clipboardDao.deleteAllUnpinned()
        Result.success(Unit)
    } catch (e: Exception) {
        ErrorLogger.logException(
            component = "ClipboardRepository",
            severity = ErrorLogger.Severity.HIGH,
            exception = e,
            context = mapOf("operation" to "deleteAllUnpinned")
        )
        Result.failure(e)
    }

    /** Deletes unpinned items copied (or unpinned) before [cutoffTimestamp]. */
    suspend fun deleteUnpinnedOlderThan(cutoffTimestamp: Long): Result<Unit> = try {
        clipboardDao.deleteExpired(cutoffTimestamp)
        Result.success(Unit)
    } catch (e: Exception) {
        ErrorLogger.logException(
            component = "ClipboardRepository",
            severity = ErrorLogger.Severity.HIGH,
            exception = e,
            context = mapOf("operation" to "deleteUnpinnedOlderThan")
        )
        Result.failure(e)
    }

    suspend fun getOldestUnpinnedTimestamp(): Long? = try {
        clipboardDao.getOldestUnpinnedTimestamp()
    } catch (e: Exception) {
        ErrorLogger.logException(
            component = "ClipboardRepository",
            severity = ErrorLogger.Severity.LOW,
            exception = e,
            context = mapOf("operation" to "getOldestUnpinnedTimestamp")
        )
        null
    }

    /** Deletes the whole history, pinned items included. Used when clipboard history is off. */
    suspend fun deleteAll(): Result<Unit> = try {
        clipboardDao.deleteAll()
        Result.success(Unit)
    } catch (e: Exception) {
        ErrorLogger.logException(
            component = "ClipboardRepository",
            severity = ErrorLogger.Severity.HIGH,
            exception = e,
            context = mapOf("operation" to "deleteAll")
        )
        Result.failure(e)
    }
}
