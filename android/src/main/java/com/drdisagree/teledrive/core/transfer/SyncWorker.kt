package com.drdisagree.teledrive.core.transfer

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.drdisagree.teledrive.core.common.AppResult
import com.drdisagree.teledrive.core.telegram.TelegramSession
import com.drdisagree.teledrive.domain.repository.SettingsRepository
import com.drdisagree.teledrive.domain.repository.SyncRepository
import kotlinx.coroutines.flow.first

/** Best-effort catch-up; Android can delay periodic work for battery or connectivity reasons. */
class SyncWorker(
    context: Context,
    params: WorkerParameters,
    private val settingsRepository: SettingsRepository,
    private val telegramSession: TelegramSession,
    private val syncRepository: SyncRepository
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val prefs = settingsRepository.preferences.first()
        if (!prefs.backgroundSyncEnabled || !prefs.onboardingComplete || prefs.storageChatId == null) {
            return Result.success()
        }
        if (!telegramSession.ensureReady()) return Result.retry()
        return when (syncRepository.catchUpWithRemote()) {
            is AppResult.Failure -> Result.retry()
            else -> Result.success() // null means a sync is already running or was recent
        }
    }

    companion object {
        const val UNIQUE_NAME = "background-sync"
    }
}
