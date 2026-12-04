package com.Lokkizi4.Peqcub.presentation.app

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Lokkizi4.Peqcub.core.config.GameConfig
import com.Lokkizi4.Peqcub.core.di.ServiceLocator
import com.Lokkizi4.Peqcub.core.navigation.Screen
import com.Lokkizi4.Peqcub.core.theme.NeonBase
import com.Lokkizi4.Peqcub.presentation.game.GameRoute
import com.Lokkizi4.Peqcub.presentation.gameover.GameOverRoute
import com.Lokkizi4.Peqcub.presentation.menu.MenuRoute
import com.Lokkizi4.Peqcub.presentation.splash.SplashRoute
import com.Lokkizi4.Peqcub.presentation.storymap.StoryMapRoute

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.factory())
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val activity = LocalActivity.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            activity?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonBase)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                val target = targetState
                when (target) {
                    is Screen.Game -> (slideInHorizontally { it / 3 } + fadeIn(tween(300)))
                        .togetherWith(fadeOut(tween(200)))
                    is Screen.GameOver -> (fadeIn(tween(320)) + scaleIn(initialScale = 0.96f))
                        .togetherWith(fadeOut(tween(200)))
                    else -> fadeIn(tween(GameConfig.SCREEN_FADE_IN_MS))
                        .togetherWith(fadeOut(tween(GameConfig.SCREEN_FADE_OUT_MS)))
                }
            },
            label = "screen"
        ) { current ->
            when (current) {
                Screen.Splash -> SplashRoute(
                    onFinished = { appViewModel.showMenu() }
                )

                Screen.Menu -> MenuRoute(
                    onPlay = { node -> appViewModel.open(Screen.Game(node, 1)) },
                    onStoryMap = { appViewModel.open(Screen.StoryMap) }
                )

                is Screen.Game -> GameRoute(
                    nodeIndex = current.nodeIndex,
                    attempt = current.attempt,
                    onGameOver = { result -> appViewModel.replaceTop(Screen.GameOver(result)) },
                    onMenu = { appViewModel.showMenu() }
                )

                is Screen.GameOver -> GameOverRoute(
                    result = current.result,
                    onPlayAgain = {
                        appViewModel.replaceTop(
                            Screen.Game(current.result.nodeIndex, current.result.attempt + 1)
                        )
                    },
                    onStoryMap = { appViewModel.open(Screen.StoryMap) },
                    onMenu = { appViewModel.showMenu() }
                )

                Screen.StoryMap -> StoryMapRoute(
                    onPlayNode = { node -> appViewModel.open(Screen.Game(node, 1)) },
                    onBack = {
                        if (!appViewModel.back()) {
                            appViewModel.showMenu()
                        }
                    }
                )
            }
        }
    }
}
