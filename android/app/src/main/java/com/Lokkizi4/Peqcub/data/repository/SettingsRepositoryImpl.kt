package com.Lokkizi4.Peqcub.data.repository

import com.Lokkizi4.Peqcub.data.local.AppPreferences
import com.Lokkizi4.Peqcub.domain.model.GameSettings
import com.Lokkizi4.Peqcub.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepositoryImpl(
    private val preferences: AppPreferences
) : SettingsRepository {

    private val state = MutableStateFlow(preferences.readSettings())

    override val settings: StateFlow<GameSettings> = state.asStateFlow()

    override fun save(settings: GameSettings) {
        preferences.writeSettings(settings)
        state.value = settings
    }
}
