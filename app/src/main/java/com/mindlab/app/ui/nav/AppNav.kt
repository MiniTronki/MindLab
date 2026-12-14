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
import com.mindlab.app.ui.achievements.AchievementsScreen
import com.mindlab.app.ui.coach.CoachScreen
import com.mindlab.app.ui.deduction.CaseListScreen
import com.mindlab.app.ui.deduction.CaseScreen
import com.mindlab.app.ui.home.HomeScreen
import com.mindlab.app.ui.module.ModuleScreen
import com.mindlab.app.ui.psychology.ConceptListScreen
import com.mindlab.app.ui.psychology.ConceptScreen
import com.mindlab.app.ui.session.SessionScreen
import com.mindlab.app.ui.settings.AboutScreen
import com.mindlab.app.ui.settings.PrivacyScreen
import com.mindlab.app.ui.settings.SettingsScreen
import com.mindlab.app.ui.stats.StatsScreen

object Routes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val PRIVACY = "privacy"
    const val ABOUT = "about"
    const val MODULE = "module/{module}"
    const val PLAY = "play/{type}"
    const val CASE = "case/{id}"
    const val CONCEPT = "concept/{id}"
    const val STATS = "stats"
    const val ACHIEVEMENTS = "achievements"
    const val COACH = "coach"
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
                onOpenModule = { module -> nav.navigate("module/${module.name}") },
                onOpenStats = { nav.navigate(Routes.STATS) },
                onOpenAchievements = { nav.navigate(Routes.ACHIEVEMENTS) },
                onOpenCoach = { nav.navigate(Routes.COACH) }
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
                when (module) {
                    TrainingModule.DEDUCTION -> CaseListScreen(
                        onBack = { nav.popBackStack() },
                        onOpenCase = { id -> nav.navigate("case/$id") }
                    )
                    TrainingModule.PSYCHOLOGY -> ConceptListScreen(
                        onBack = { nav.popBackStack() },
                        onOpen = { id -> nav.navigate("concept/$id") }
                    )
                    else -> ModuleScreen(
                        module = module,
                        onBack = { nav.popBackStack() },
                        onPlay = { type -> nav.navigate("play/${type.name}") }
                    )
                }
            }
        }
        composable(Routes.PLAY) { entry ->
            SessionScreen(
                typeId = entry.arguments?.getString("type") ?: "",
                onExit = { nav.popBackStack() }
            )
        }
        composable(Routes.CASE) { entry ->
            CaseScreen(
                caseId = entry.arguments?.getString("id") ?: "",
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.STATS) { StatsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.ACHIEVEMENTS) { AchievementsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.COACH) {
            CoachScreen(
                onBack = { nav.popBackStack() },
                onNavigate = { route -> nav.navigate(route) }
            )
        }
        composable(Routes.CONCEPT) { entry ->
            ConceptScreen(
                conceptId = entry.arguments?.getString("id") ?: "",
                onBack = { nav.popBackStack() }
            )
        }
    }
}
