package com.spandan.naklon.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.spandan.naklon.AppContainer
import com.spandan.naklon.data.local.UserPrefs
import com.spandan.naklon.ui.screens.LoginScreen
import com.spandan.naklon.ui.screens.NoteEditorScreen
import com.spandan.naklon.ui.screens.NotesListScreen
import com.spandan.naklon.ui.screens.SettingsScreen
import com.spandan.naklon.ui.screens.SplashScreen

private object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val NOTES = "notes"
    const val EDITOR = "editor/{noteId}"
    const val SETTINGS = "settings"
}

@Composable
fun NaklonNavGraph(container: AppContainer) {
    val navController = rememberNavController()
    val prefs by container.preferences.prefs.collectAsState(initial = UserPrefs())

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        enterTransition = { fadeIn(animationSpec = tween(260)) },
        exitTransition = { fadeOut(animationSpec = tween(220)) }
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = {
                    val destination = if (prefs.localOnlyMode || prefs.userEmail != null) {
                        Routes.NOTES
                    } else {
                        Routes.LOGIN
                    }
                    navController.navigate(destination) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                authRepository = container.authRepository,
                onAuthenticated = {
                    navController.navigate(Routes.NOTES) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onSkipLocalOnly = {
                    navController.navigate(Routes.NOTES) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.NOTES) {
            NotesListScreen(
                container = container,
                onOpenNote = { noteId -> navController.navigate("editor/$noteId") },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(
            route = Routes.EDITOR,
            arguments = listOf(navArgument("noteId") { type = NavType.StringType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId") ?: return@composable
            NoteEditorScreen(
                noteId = noteId,
                container = container,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onSignOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.NOTES) { inclusive = true }
                    }
                }
            )
        }
    }
}
