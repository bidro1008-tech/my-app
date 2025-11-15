package com.badro.hayatiai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.badro.hayatiai.security.CryptoUtils

@Composable
fun RoutineScreen(
    navController: NavController,
    name: String,
    interests: List<String>
) {
    val context = LocalContext.current

    // ✅ توليد عناصر الروتين بناءً على الاهتمامات المختارة
    val routineItems = interests.mapNotNull { interest ->
        when (interest) {
            "تعلم" -> "⏰ قراءة"
            "رياضة" -> "🏋️‍♂️ تمرين"
            "صحة" -> "🥗 وجبة صحية"
            "عمل" -> "💼 مهام العمل"
            "تنمية ذاتية" -> "🧘‍♂️ تنمية ذاتية"
            else -> null
        }
    }.ifEmpty { listOf("✨ اختر اهتماماتك أولاً") }

    // ✅ واجهة المستخدم
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // عنوان الشاشة
        Text(
            text = "روتينك الذكي اليوم",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // عرض عناصر الروتين
        routineItems.forEach { item ->
            Text(
                text = "• $item",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // ✅ زر حفظ وإرسال الروتين المشفر
        Button(onClick = {
            val routineText = routineItems.joinToString("\n")
            val encryptedRoutine = CryptoUtils.encrypt(routineText)

            // حفظ الروتين المشفر في الـ SavedStateHandle
            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.set("routine_enc", encryptedRoutine)

            // الانتقال إلى صفحة التفاصيل
            navController.navigate("routine_detail")
        }) {
            Text("اعرض الروتين المشفر")
        }
    }
}
