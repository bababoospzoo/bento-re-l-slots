package com.Lokkizi4.Peqcub.domain.repository

import com.Lokkizi4.Peqcub.domain.model.GameSettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<GameSettings>
    fun save(settings: GameSettings)
}
