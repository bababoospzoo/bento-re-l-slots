package com.Lokkizi4.Peqcub.core.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.Lokkizi4.Peqcub.data.local.AppPreferences
import com.Lokkizi4.Peqcub.data.repository.ProgressRepositoryImpl
import com.Lokkizi4.Peqcub.data.repository.SettingsRepositoryImpl
import com.Lokkizi4.Peqcub.domain.model.RoundResult
import com.Lokkizi4.Peqcub.domain.repository.ProgressRepository
import com.Lokkizi4.Peqcub.domain.repository.SettingsRepository

object ServiceLocator {

    private var progress: ProgressRepository? = null
    private var settings: SettingsRepository? = null

    fun init(context: Context) {
        if (progress != null && settings != null) return
        val preferences = AppPreferences(context.applicationContext)
        progress = ProgressRepositoryImpl(preferences)
        settings = SettingsRepositoryImpl(preferences)
    }

    fun factory(
        nodeIndex: Int = 0,
        attempt: Int = 1,
        roundResult: RoundResult = RoundResult()
    ): ViewModelProvider.Factory {
        val progressSource = progress
        val settingsSource = settings
        check(progressSource != null && settingsSource != null) { NOT_READY }
        return AppViewModelFactory(
            progressRepository = progressSource,
            settingsRepository = settingsSource,
            nodeIndex = nodeIndex,
            attempt = attempt,
            roundResult = roundResult
        )
    }

    private const val NOT_READY = "ServiceLocator.init must run before any ViewModel is created"
}
