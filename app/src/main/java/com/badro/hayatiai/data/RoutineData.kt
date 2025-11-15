package com.badro.hayatiai.data

data class RoutineItem(
    val title: String,
    val timeHour: Int,
    val timeMinute: Int
)

object DailyRoutineData {
    fun getTodayRoutines(): List<RoutineItem> {
        return listOf(
            RoutineItem("استيقظ مبكرًا 🌅", 7, 0),
            RoutineItem("مارس الرياضة 🏋️", 8, 30),
            RoutineItem("افطر طعام صحي 🥣", 9, 15),
            RoutineItem("ابدأ عملك 💻", 10, 0),
            RoutineItem("خذ استراحة ☕", 13, 0)
        )
    }
}


