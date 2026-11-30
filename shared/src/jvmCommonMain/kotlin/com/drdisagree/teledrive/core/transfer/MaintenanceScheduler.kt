package com.drdisagree.teledrive.core.transfer

interface MaintenanceScheduler {

    fun scheduleUpdateCheck(enabled: Boolean)

    fun scheduleAll(
        backupEnabled: Boolean,
        backupIntervalHours: Int,
        wifiOnly: Boolean,
        chargingOnly: Boolean,
        instantBackup: Boolean = false,
        updateChecks: Boolean = true
    )

    /**
     * Catch up with the other devices while the app is closed. Only a platform with a background
     * scheduler (Android WorkManager) does anything; the desktop ticker lives in the app itself.
     */
    fun scheduleBackgroundSync(enabled: Boolean) {
    }
}
