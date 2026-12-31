package cd.ensemble.katumbiquiz.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cd.ensemble.katumbiquiz.KatumbiApp
import cd.ensemble.katumbiquiz.domain.QuizConfig
import cd.ensemble.katumbiquiz.ui.about.AboutScreen
import cd.ensemble.katumbiquiz.ui.home.HomeScreen
import cd.ensemble.katumbiquiz.ui.quiz.QuizScreen
import cd.ensemble.katumbiquiz.ui.results.ResultsScreen
import cd.ensemble.katumbiquiz.ui.revision.RevisionScreen
import cd.ensemble.katumbiquiz.ui.settings.SettingsScreen
import cd.ensemble.katumbiquiz.ui.setup.SetupScreen
import cd.ensemble.katumbiquiz.ui.stats.StatsScreen

object Routes {
    const val HOME = "home"
    const val SETUP = "setup"
    const val QUIZ = "quiz"
    const val RESULTS = "results"
    const val STATS = "stats"
    const val REVISION = "revision"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
}

/** Starts a game with the given configuration (replaces any game screen already on the stack). */
fun NavHostController.startGame(app: KatumbiApp, cfg: QuizConfig) {
    app.pendingConfig = cfg
    navigate(Routes.QUIZ) {
        popUpTo(Routes.HOME)
        launchSingleTop = false
    }
}

@Composable
fun AppNavHost(app: KatumbiApp) {
    val nav = rememberNavController()
    NavHost(
        navController = nav, startDestination = Routes.HOME,
        enterTransition = { slideInHorizontally(tween(300)) { it / 4 } + fadeIn(tween(300)) },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(250)) },
        popExitTransition = { slideOutHorizontally(tween(250)) { it / 4 } + fadeOut(tween(250)) },
    ) {
        composable(Routes.HOME) { HomeScreen(app, nav) }
        composable(Routes.SETUP) { SetupScreen(app, nav) }
        composable(Routes.QUIZ) { QuizScreen(app, nav) }
        composable(Routes.RESULTS) { ResultsScreen(app, nav) }
        composable(Routes.STATS) { StatsScreen(app, nav) }
        composable(Routes.REVISION) { RevisionScreen(app, nav) }
        composable(Routes.SETTINGS) { SettingsScreen(app, nav) }
        composable(Routes.ABOUT) { AboutScreen(nav) }
    }
}
