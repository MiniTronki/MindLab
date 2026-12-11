package com.mindlab.app.ui.nav

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mindlab.app.domain.TrainingModule
import com.mindlab.app.ui.home.HomeScreen
import com.mindlab.app.ui.module.ModuleScreen
import com.mindlab.app.ui.session.SessionScreen
import com.mindlab.app.ui.settings.AboutScreen
import com.mindlab.app.ui.settings.PrivacyScreen
import com.mindlab.app.ui.settings.SettingsScreen

object Routes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val PRIVACY = "privacy"
    const val ABOUT = "about"
    const val MODULE = "module/{module}"
    const val PLAY = "play/{type}"
}

@Composable
fun AppNav() {
    val nav = rememberNavController()
    NavHost(
        navController = nav,
        startDestination = Routes.HOME,
        enterTransition = { fadeIn(tween(250)) + slideInHorizontally(tween(250)) { it / 10 } },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(250)) },
        popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(250)) { it / 10 } }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onOpenSettings = { nav.navigate(Routes.SETTINGS) },
                onOpenModule = { module -> nav.navigate("module/${module.name}") }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { nav.popBackStack() },
                onOpenPrivacy = { nav.navigate(Routes.PRIVACY) },
                onOpenAbout = { nav.navigate(Routes.ABOUT) }
            )
        }
        composable(Routes.PRIVACY) { PrivacyScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.ABOUT) { AboutScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.MODULE) { entry ->
            val name = entry.arguments?.getString("module")
            val module = TrainingModule.values().firstOrNull { it.name == name }
            if (module != null) {
                ModuleScreen(
                    module = module,
                    onBack = { nav.popBackStack() },
                    onPlay = { type -> nav.navigate("play/${type.name}") }
                )
            }
        }
        composable(Routes.PLAY) { entry ->
            SessionScreen(
                typeId = entry.arguments?.getString("type") ?: "",
                onExit = { nav.popBackStack() }
            )
        }
    }
}
