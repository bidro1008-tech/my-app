package com.badro.hayatiai.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.badro.hayatiai.data.DailyRoutineData
import com.badro.hayatiai.notifications.RoutineNotificationReceiver
import java.util.Calendar

object RoutineScheduler {

    fun scheduleDailyRoutines(context: Context) {
        val routines = DailyRoutineData.getTodayRoutines()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        for (routine in routines) {
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, routine.timeHour)
                set(Calendar.MINUTE, routine.timeMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (before(Calendar.getInstance())) add(Calendar.DAY_OF_YEAR, 1)
            }

            val intent = Intent(context, RoutineNotificationReceiver::class.java).apply {
                putExtra("title", routine.title)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                routine.title.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }
}


