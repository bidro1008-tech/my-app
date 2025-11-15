package com.badro.hayatiai.alarm

import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat

class AlarmActivity : ComponentActivity() {

    private lateinit var ringtone: Ringtone

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ جلب نغمة المنبه من الإعدادات
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val toneUriString = prefs.getString("alarm_tone", null)

        val toneUri = if (toneUriString != null) {
            Uri.parse(toneUriString)
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        }

        ringtone = RingtoneManager.getRingtone(applicationContext, toneUri)
        ringtone.play()

        // 🎨 عرض شاشة التنبيه
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                AlarmScreen(
                    onDismiss = {
                        ringtone.stop()
                        stopAlarm()
                    }
                )
            }
        }
    }

    private fun stopAlarm() {
        // 📴 إلغاء الإشعار المرتبط بالمنبه
        NotificationManagerCompat.from(this).cancel(AlarmReceiver.NOTIFICATION_ID)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            ringtone.stop()
        } catch (_: Exception) {}
    }
}

@Composable
fun AlarmScreen(onDismiss: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "⏰ وقت الروتين!",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "حان وقت تنفيذ روتينك المحدد 🎯",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("إيقاف المنبه")
        }
    }
}
