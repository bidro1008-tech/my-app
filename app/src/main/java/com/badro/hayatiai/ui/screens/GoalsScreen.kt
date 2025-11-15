package com.badro.hayatiai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class Goal(
    val title: String,
    val isWeekly: Boolean,
    var isCompleted: Boolean = false
)

@Composable
fun GoalsScreen() {
    var goalText by remember { mutableStateOf("") }
    var isWeekly by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val goals = remember { mutableStateListOf<Goal>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("🎯 أضف هدفك", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(16.dp))

        // ✅ حقل الإدخال مع التحقق من الأخطاء
        OutlinedTextField(
            value = goalText,
            onValueChange = {
                goalText = it
                errorMessage = "" // نمسح رسالة الخطأ إذا عدل المستخدم
            },
            label = { Text("اكتب هدفك هنا") },
            isError = errorMessage.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        )

        // ✅ عرض رسالة الخطأ (إن وُجدت)
        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Checkbox(checked = isWeekly, onCheckedChange = { isWeekly = it })
            Text("هدف أسبوعي؟")
        }

        // ✅ زر الحفظ مع التحقق من النص
        Button(
            onClick = {
                when {
                    goalText.isBlank() -> {
                        errorMessage = "⚠️ الرجاء إدخال هدف صالح"
                    }

                    !goalText.matches("^[a-zA-Z0-9\\sء-ي]+$".toRegex()) -> {
                        errorMessage = "⚠️ الهدف يحتوي على رموز غير مسموحة"
                    }

                    else -> {
                        goals.add(Goal(goalText, isWeekly))
                        goalText = ""
                        isWeekly = false
                        errorMessage = "" // امسح رسالة الخطأ بعد الإضافة
                    }
                }
            },
            modifier = Modifier.padding(top = 12.dp)
        ) {
            Text("➕ إضافة الهدف")
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (goals.isNotEmpty()) {
            Text("📋 أهدافك:", style = MaterialTheme.typography.titleMedium)

            Spacer(modifier = Modifier.height(8.dp))

            for (goal in goals) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = goal.title)
                        Text(
                            text = if (goal.isWeekly) "📆 هدف أسبوعي" else "🕒 هدف يومي",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Row {
                        Button(onClick = { goal.isCompleted = true }) {
                            Text("✅ تم")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = { goal.isCompleted = false }) {
                            Text("❌ أجلته")
                        }
                    }
                }
            }
        }
    }
}
