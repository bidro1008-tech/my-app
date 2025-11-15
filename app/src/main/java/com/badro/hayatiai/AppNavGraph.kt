package com.badro.hayatiai

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.badro.hayatiai.navigation.Routes
import com.badro.hayatiai.ui.ColorsPreviewScreen
import com.badro.hayatiai.ui.screens.AIPlannerScreen
import com.badro.hayatiai.ui.screens.ChooseLanguageScreen
import com.badro.hayatiai.ui.screens.GoalsScreen
import com.badro.hayatiai.ui.screens.RoutineDetailScreen
import com.badro.hayatiai.ui.screens.RoutineScreen
import com.badro.hayatiai.ui.screens.WelcomeScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    name: String = "زائر", // ✅ قيمة افتراضية
    interests: List<String> = emptyList(), // ✅ قيمة افتراضية
    encryptedRoutine: String? = null // ✅ قيمة افتراضية
) {
    NavHost(
        navController = navController,
        startDestination = Routes.ChooseLanguage.route
    ) {
        composable(Routes.ChooseLanguage.route) {
            ChooseLanguageScreen(navController)
        }

        composable(Routes.Welcome.route) {
            WelcomeScreen(navController)
        }

        composable(Routes.Goals.route) {
            GoalsScreen()
        }

        composable(Routes.AIPlanner.route) {
            AIPlannerScreen(navController)
        }

        composable(Routes.Main.route) {
            MainScreen()
        }

        composable(Routes.ColorsPreview.route) {
            ColorsPreviewScreen()
        }

        composable(Routes.RoutineScreen.route) {
            RoutineScreen(navController = navController, name = name, interests = interests)
        }

        composable(Routes.RoutineDetail.route) {
            RoutineDetailScreen(navController = navController, encryptedRoutine = encryptedRoutine)
        }
    }
}
