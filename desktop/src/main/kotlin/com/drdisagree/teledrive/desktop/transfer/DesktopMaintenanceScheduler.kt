package com.drdisagree.teledrive.desktop.transfer

import com.drdisagree.teledrive.core.common.SafeLog
import com.drdisagree.teledrive.core.dispatchers.DispatcherProvider
import com.drdisagree.teledrive.core.transfer.MaintenanceScheduler
import com.drdisagree.teledrive.domain.model.BackupTrigger
import com.drdisagree.teledrive.domain.repository.BackupRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class DesktopMaintenanceScheduler(
    private val backupRepository: BackupRepository,
    dispatchers: DispatcherProvider
) : MaintenanceScheduler {

    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private var scheduledBackup: Job? = null

    override fun scheduleUpdateCheck(enabled: Boolean) {
    }

    override fun scheduleAll(
        backupEnabled: Boolean,
        backupIntervalHours: Int,
        wifiOnly: Boolean,
        chargingOnly: Boolean,
        instantBackup: Boolean,
        updateChecks: Boolean
    ) {
        scheduledBackup?.cancel()
        scheduledBackup = null
        if (!backupEnabled || backupIntervalHours <= 0) return

        val intervalMillis = backupIntervalHours.coerceAtLeast(1).toLong() * MILLIS_PER_HOUR
        scheduledBackup = scope.launch {
            while (isActive) {
                delay(intervalMillis)
                runScheduledBackup()
            }
        }
    }

    private suspend fun runScheduledBackup() {
        try {
            backupRepository.startBackup(BackupTrigger.SCHEDULED)
        } catch (e: Exception) {
            SafeLog.w(TAG, "Scheduled desktop backup failed", e)
        }
    }

    fun close() {
        scope.cancel()
    }

    private companion object {
        const val TAG = "DesktopMaintenanceScheduler"
        const val MILLIS_PER_HOUR = 60L * 60L * 1000L
    }
}
