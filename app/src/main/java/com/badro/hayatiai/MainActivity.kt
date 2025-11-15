package com.badro.hayatiai

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.badro.hayatiai.alarm.RoutineScheduler
import com.badro.hayatiai.data.DatabaseProvider
import com.badro.hayatiai.data.model.Routine
import com.badro.hayatiai.models.UserType
import com.badro.hayatiai.notifications.NotificationHelper
import com.badro.hayatiai.ui.screens.DashboardScreen
import com.badro.hayatiai.ui.screens.OnboardingScreen
import com.badro.hayatiai.ui.screens.TestScreen
import ui.screens.PinScreen
import kotlinx.coroutines.launch
import net.sqlcipher.database.SQLiteDatabase
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var encryptedDataStoreManager: EncryptedDataStoreManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ فحص صلاحية التنبيهات الدقيقة (Android 12+)
        val canUseExactAlarms = checkExactAlarmPermission()

        // ✅ إنشاء قناة الإشعارات
        NotificationHelper.createNotificationChannel(this)

        // ✅ جدولة إشعارات الروتين اليومية إذا كان الإذن متاح
        if (canUseExactAlarms) {
            RoutineScheduler.scheduleDailyRoutines(this)
        } else {
            Toast.makeText(
                this,
                "⚡ يا بطل! لتعمل الروتينات السحرية يومياً وتستفيد من كل الميزات ✨\n" +
                        "تفعيل المنبهات الدقيقة ضروري 🕰️",
                Toast.LENGTH_LONG
            ).show()
        }

        // ✅ تجربة DataStore مشفر
        encryptedDataStoreManager = EncryptedDataStoreManager(this)
        lifecycleScope.launch {
            encryptedDataStoreManager.saveUserToken("my_secret_token_123")
            val token = encryptedDataStoreManager.readUserToken()
            Log.d("EncryptedDataStore", "Decrypted token = $token")
        }

        // ✅ تجربة قاعدة بيانات Room (SQLCipher)
        lifecycleScope.launch {
            try {
                val passphrase = SQLiteDatabase.getBytes("my_secure_passphrase".toCharArray())
                val db = DatabaseProvider.getDatabase(this@MainActivity, passphrase)
                val routineDao = db.routineDao()

                val newRoutine = Routine(
                    interests = "برمجة، قراءة",
                    dailyRoutine = "قراءة صباحية وتمارين",
                    weeklyRoutine = "لقاء أصدقاء",
                    monthlyRoutine = "تخطيط للأهداف"
                )
                routineDao.insertRoutine(newRoutine)

                val count = routineDao.count()
                Log.d("RoomTest", "📌 عدد الروتينات = $count")

                val singleRoutine = routineDao.getSingleRoutine().value
                Log.d("RoomTest", "📌 روتين واحد = $singleRoutine")
            } catch (e: Exception) {
                Log.e("RoomTest", "❌ خطأ في قاعدة البيانات: ${e.message}")
            }
        }

        // ✅ واجهة Compose
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    var showOnboarding by remember { mutableStateOf(true) }
                    var userType by remember { mutableStateOf(UserType.GUEST) }
                    var pinUnlocked by remember { mutableStateOf(false) }

                    NavHost(
                        navController = navController,
                        startDestination = when {
                            showOnboarding -> "onboarding"
                            !pinUnlocked -> "pin"
                            else -> "dashboard"
                        }
                    ) {
                        composable("onboarding") {
                            OnboardingScreen(
                                onFinished = { selectedUserType ->
                                    userType = selectedUserType
                                    showOnboarding = false
                                    navController.navigate("pin") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("pin") {
                            PinScreen(
                                onPinVerified = {
                                    pinUnlocked = true
                                    navController.navigate("dashboard") {
                                        popUpTo("pin") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("dashboard") {
                            DashboardScreen(navController = navController, userType = userType)
                        }
                        composable("test") {
                            TestScreen()
                        }
                    }
                }
            }
        }
    }

    // 🔒 فحص صلاحية استخدام التنبيهات الدقيقة (Android 12 وما بعده)
    private fun checkExactAlarmPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
                return false // الإذن غير متوفر
            }
        }
        return true // الإذن متوفر
    }
}
