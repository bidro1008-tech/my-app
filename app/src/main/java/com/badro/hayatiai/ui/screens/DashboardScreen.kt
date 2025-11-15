package com.badro.hayatiai.ui.screens

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.badro.hayatiai.R
import com.badro.hayatiai.alarm.AlarmHelper
import com.badro.hayatiai.models.UserType
import java.util.*

@Composable
fun DashboardScreen(
    navController: NavController,
    userType: UserType
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ✅ رسالة الترحيب حسب نوع المستخدم
        if (userType == UserType.GUEST) {
            Text(
                text = "أهلاً بك كزائر 👋 (مميزات محدودة)",
                style = MaterialTheme.typography.headlineMedium
            )
        } else {
            Text(
                text = stringResource(R.string.dashboard_welcome),
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(onClick = { navController.navigate("profile") }) {
                Text(text = stringResource(R.string.dashboard_profile))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(onClick = { navController.navigate("settings") }) {
                Text(text = stringResource(R.string.dashboard_settings))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // ✅ زر توليد روتين
        Button(
            onClick = {
                if (userType == UserType.GUEST) {
                    Toast.makeText(
                        context,
                        "سجّل دخول لتستخدم هذه الميزة 🔒",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    navController.navigate("routine")
                }
            }
        ) {
            Text(
                text = if (userType == UserType.GUEST)
                    "🔒 توليد روتين (مغلق)"
                else
                    "توليد روتين"
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ✅ زر اختبار التنبيه بعد دقيقة
        Button(onClick = {
            val calendar = Calendar.getInstance().apply {
                add(Calendar.MINUTE, 1)
            }

            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            AlarmHelper.setAlarm(context, hour, minute)

            Toast.makeText(context, "🚨 تم ضبط التنبيه بعد دقيقة", Toast.LENGTH_SHORT).show()
        }) {
            Text("اختبار التنبيه بعد دقيقة")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ✅ زر اختيار نغمة منبه
        Button(onClick = {
            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "اختر نغمة المنبه")
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
            }
            (context as? Activity)?.startActivityForResult(intent, 999)
        }) {
            Text("🔊 اختر نغمة المنبه")
        }
    }
}
