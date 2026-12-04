package com.Lokkizi4.Peqcub.data.repository

import com.Lokkizi4.Peqcub.data.local.AppPreferences
import com.Lokkizi4.Peqcub.domain.model.PlayerProgress
import com.Lokkizi4.Peqcub.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProgressRepositoryImpl(
    private val preferences: AppPreferences
) : ProgressRepository {

    private val state = MutableStateFlow(preferences.readProgress())

    override val progress: StateFlow<PlayerProgress> = state.asStateFlow()

    override fun save(progress: PlayerProgress) {
        preferences.writeProgress(progress)
        state.value = progress
    }
}
