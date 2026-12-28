package com.eartrainer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.eartrainer.EarTrainerApp
import com.eartrainer.ui.exercise.ExerciseScreen
import com.eartrainer.ui.levels.LevelsScreen
import com.eartrainer.ui.results.ResultsHolder
import com.eartrainer.ui.results.ResultsScreen

object Routes {
    const val LEVELS = "levels"
    const val EXERCISE = "exercise"
    const val RESULTS = "results"
    fun exercise(levelId: Int) = "$EXERCISE/$levelId"
    const val EXERCISE_ARG = "levelId"
    val EXERCISE_ROUTE = "$EXERCISE/{$EXERCISE_ARG}"
}

@Composable
fun EarTrainerNavHost(app: EarTrainerApp) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.LEVELS) {
        composable(Routes.LEVELS) {
            LevelsScreen(
                app = app,
                onLevelClick = { id -> nav.navigate(Routes.exercise(id)) },
            )
        }
        composable(
            route = Routes.EXERCISE_ROUTE,
            arguments = listOf(navArgument(Routes.EXERCISE_ARG) { type = NavType.IntType }),
        ) { backStack ->
            val levelId = backStack.arguments?.getInt(Routes.EXERCISE_ARG) ?: 1
            ExerciseScreen(
                app = app,
                levelId = levelId,
                onBack = { nav.popBackStack() },
                onFinish = { summary ->
                    ResultsHolder.last = summary
                    nav.navigate(Routes.RESULTS) {
                        popUpTo(Routes.LEVELS) // убрать экран упражнения из стека
                    }
                },
            )
        }
        composable(Routes.RESULTS) {
            ResultsScreen(
                onRetry = { id ->
                    nav.navigate(Routes.exercise(id)) {
                        popUpTo(Routes.RESULTS) { inclusive = true }
                    }
                },
                onDone = {
                    nav.popBackStack(Routes.LEVELS, inclusive = false)
                },
            )
        }
    }
}
