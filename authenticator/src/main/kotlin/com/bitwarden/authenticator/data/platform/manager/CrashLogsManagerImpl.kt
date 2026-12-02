package com.bitwarden.authenticator.data.platform.manager

import com.bitwarden.authenticator.data.platform.repository.SettingsRepository

/**
 * CrashLogsManager implementation with crash collection disabled.
 */
class CrashLogsManagerImpl(
    settingsRepository: SettingsRepository,
) : CrashLogsManager {
    override var isEnabled: Boolean = false
}
