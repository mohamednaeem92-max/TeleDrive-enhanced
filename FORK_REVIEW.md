# TeleDrive fork review

Reviewed against the fork's current code. Telegram is the shared source of file metadata; local Room databases are indexes. Folder metadata is kept in a separate channel document, and conflict resolution uses a per-field baseline. A sync is not a replacement for an independent backup.

## Priority recommendations

1. **Background catch-up.** Android previously had no periodic index sync and closing the desktop window stopped the process. This branch adds a best-effort Android WorkManager scan (approximately every six hours when connected) and a 15-minute desktop scan while the app runs. Desktop can optionally stay open in the system tray; the setting defaults off and closing quits normally if the system tray is unavailable. Android can defer work or stop it, including after force-stop; it is not instantaneous. Neither mechanism turns the desktop app on after logout or reboot.
2. **Device visibility.** There is currently no trusted device list or cross-device last-sync screen. Implement per-installation records that do not overwrite concurrent updates, define cleanup and privacy behavior, and test offline and simultaneous writes before exposing a Devices screen.
3. **Offline pins.** Pin flags are currently local-only. Syncing them requires compatibility-aware three-way merging of both file and folder flags, and a separate per-device download policy. In particular, do not silently publish a default false value over pins from a newer device. Test conflicting changes and old manifests before enabling this feature.
4. **Desktop maintenance and login.** Trash cleanup and cache maintenance are not scheduled when the desktop app is closed. Add optional Linux autostart with a correct packaged launcher path and explicit user control, and test on Mint with and without a system tray.
5. **Identity and updates.** This fork retains the upstream application ID (`com.drdisagree.teledrive`) and upstream update checker (`Mahmud0808/TeleDrive`) as requested. A debug-signed fork APK will not update an upstream APK signed with a different key: uninstall it first and preserve any needed local data/keys. The update checker can advertise upstream releases, not this fork's builds. The Debian package also keeps the upstream maintainer metadata.
6. **Packaging.** The Debian package declares `libssl3t64`, appropriate for Mint 22.x / Ubuntu 24.04, but not generally Mint 21.x. Verify on a clean target system. Release workflow signing requires secrets; the Build workflow falls back to Android's debug key when signing secrets are absent and is not suitable for production distribution or long-term upgrade guarantees.
7. **Scheduling.** `WorkPublishScheduler.kick()` waits on WorkManager via a blocking `get()`. Consider moving that work off caller threads and adding coverage for failures and process interruption.

## Status and verification

The device screen, cross-device offline pins, and desktop login autostart are **not implemented** in this branch. Do not assume a locally pinned file will be pinned or downloaded on another device. Background syncing and packaging changes need CI and real-device validation, including two-device edits, offline recovery, conflicts, sleep, and app lifecycle. See the GitHub Actions Build run for actual build/test results; source changes alone do not establish that an APK or Debian package was produced.
