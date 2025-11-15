package com.badro.hayatiai.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import java.util.Calendar

object AlarmHelper {

    fun extractHourAndMinute(timeString: String): Pair<Int, Int>? {
        return try {
            val parts = timeString.trim().split(":")
            if (parts.size != 2) return null
            val hour = parts[0].toInt()
            val minute = parts[1].toInt()
            if (hour !in 0..23 || minute !in 0..59) return null
            Pair(hour, minute)
        } catch (e: Exception) {
            Log.e("AlarmHelper", "Bad time: $timeString", e)
            null
        }
    }

    fun setAlarm(context: Context, hour: Int, minute: Int) {
        val cal = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        setAlarmAtMillis(context, cal.timeInMillis)
    }

    fun setAlarmAfterMinutes(context: Context, minutes: Int) {
        val triggerAtMillis = System.currentTimeMillis() + minutes * 60_000L
        setAlarmAtMillis(context, triggerAtMillis)
    }

    private fun setAlarmAtMillis(context: Context, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        // Android 12+ فقط (مطلوب)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.w("AlarmHelper", "⚠️ Exact alarms not permitted")
                return
            }
        }

        // ✅ شرط M غير ضروري → احذف الشرط واستخدم مباشرة:
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }
}
