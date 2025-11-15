package com.badro.hayatiai.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.badro.hayatiai.auth.GoogleSignInManager
import kotlinx.coroutines.launch

@Composable
fun WelcomeScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val googleManager = remember { GoogleSignInManager(context) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // عنوان ترحيبي
            Text(
                text = "أهلاً بك في تطبيقك 🚀",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            // زر تسجيل الدخول
            Button(
                onClick = {
                    scope.launch {
                        googleManager.signInWithGoogle(
                            onSuccess = {
                                Toast.makeText(
                                    context,
                                    "تم تسجيل الدخول بنجاح ✅",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navController.navigate("dashboard") {
                                    popUpTo("welcome") { inclusive = true }
                                }
                            },
                            onFailure = { error ->
                                Toast.makeText(context, "خطأ: $error", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("تسجيل الدخول باستخدام Google")
            }
        }
    }
}
