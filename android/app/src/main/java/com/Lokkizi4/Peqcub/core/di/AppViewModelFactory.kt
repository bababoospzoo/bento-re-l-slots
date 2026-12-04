package com.Lokkizi4.Peqcub.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Lokkizi4.Peqcub.domain.model.RoundResult
import com.Lokkizi4.Peqcub.domain.repository.ProgressRepository
import com.Lokkizi4.Peqcub.domain.repository.SettingsRepository
import com.Lokkizi4.Peqcub.presentation.app.AppViewModel
import com.Lokkizi4.Peqcub.presentation.game.GameViewModel
import com.Lokkizi4.Peqcub.presentation.gameover.GameOverViewModel
import com.Lokkizi4.Peqcub.presentation.menu.MenuViewModel
import com.Lokkizi4.Peqcub.presentation.splash.SplashViewModel
import com.Lokkizi4.Peqcub.presentation.storymap.StoryMapViewModel

class AppViewModelFactory(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val nodeIndex: Int = 0,
    private val attempt: Int = 1,
    private val roundResult: RoundResult = RoundResult()
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(progressRepository, settingsRepository)
            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(progressRepository, settingsRepository, nodeIndex, attempt)
            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(progressRepository, roundResult)
            modelClass.isAssignableFrom(StoryMapViewModel::class.java) ->
                StoryMapViewModel(progressRepository, settingsRepository)
            else -> throw IllegalArgumentException(modelClass.name)
        }
        return created as T
    }
}
