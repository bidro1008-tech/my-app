package com.badro.hayatiai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.badro.hayatiai.util.logRoutineAdded
import com.badro.hayatiai.util.sendNonFatalTestException
import androidx.compose.ui.platform.LocalContext

@Composable
fun TestScreen() {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = {
            logRoutineAdded(context, "Morning routine from Compose Test")
        }) {
            Text("📊 سجّل حدث Analytics")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = {
            sendNonFatalTestException()
        }) {
            Text("💥 أرسل خطأ Crashlytics")
        }
    }
}

