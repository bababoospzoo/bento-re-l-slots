package com.Lokkizi4.Peqcub.domain.repository

import com.Lokkizi4.Peqcub.domain.model.PlayerProgress
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {
    val progress: StateFlow<PlayerProgress>
    fun save(progress: PlayerProgress)
}
