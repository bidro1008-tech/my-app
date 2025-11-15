package com.badro.hayatiai.navigation

sealed class Routes(val route: String) {
    object ChooseLanguage : Routes("choose_language")
    object Welcome : Routes("welcome")
    object Goals : Routes("goals")
    object AIPlanner : Routes("ai_planner")
    object Main : Routes("main")
    object ColorsPreview : Routes("colors_preview")
    object RoutineScreen : Routes("routine_screen")
    object RoutineDetail : Routes("routine_detail")
}
