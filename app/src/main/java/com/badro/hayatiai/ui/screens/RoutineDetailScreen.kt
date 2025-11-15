package com.badro.hayatiai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.badro.hayatiai.security.CryptoUtils

@Composable
fun RoutineDetailScreen(navController: NavController, encryptedRoutine: String?) {
    // فك التشفير مع التعامل مع الخطأ
    val routineText = try {
        encryptedRoutine?.let { CryptoUtils.decrypt(it) } ?: "لا يوجد روتين"
    } catch (e: Exception) {
        "حدث خطأ أثناء فك التشفير"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()), // ✅ دعم التمرير للنص الطويل
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = "روتينك اليوم",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = routineText,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        // ✅ زر للرجوع للشاشة السابقة
        Button(onClick = { navController.popBackStack() }) {
            Text("رجوع")
        }
    }
}
