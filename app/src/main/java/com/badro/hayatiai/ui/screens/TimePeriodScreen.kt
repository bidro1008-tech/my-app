package com.badro.hayatiai.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePeriodScreen(navController: NavHostController) {
    val options = listOf("يوم واحد", "أسبوع", "شهر", "مخصص")
    val icons = listOf("📅", "🗓️", "📆", "✍️")

    var selectedOption by remember { mutableStateOf<String?>(null) }
    var customDays by remember { mutableStateOf(TextFieldValue("")) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("⏰ اختر المدة الزمنية") }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "كم المدة اللي بدك تلتزم فيها بالروتين؟",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            // الخيارات الجاهزة
            options.forEachIndexed { index, option ->
                val isSelected = selectedOption == option
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.05f else 1f,
                    label = "cardScale"
                )

                Card(
                    onClick = { selectedOption = option },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .scale(scale),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = icons[index], style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(option, style = MaterialTheme.typography.bodyLarge)
                    }
                }

                // حقل الإدخال يظهر فقط إذا اختار "مخصص"
                AnimatedVisibility(
                    visible = selectedOption == "مخصص" && option == "مخصص",
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    OutlinedTextField(
                        value = customDays,
                        onValueChange = { customDays = it },
                        label = { Text("أدخل عدد الأيام (1-365)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val duration = when (selectedOption) {
                        "يوم واحد" -> 1
                        "أسبوع" -> 7
                        "شهر" -> 30
                        "مخصص" -> customDays.text.toIntOrNull() ?: 0
                        else -> 0
                    }

                    val isValidCustom = selectedOption != "مخصص" ||
                            (customDays.text.toIntOrNull()?.let { it in 1..365 } == true)

                    if (selectedOption != null && isValidCustom && duration > 0) {
                        navController.navigate("generate_routine/$duration")
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = "رجاءً أدخل عدد أيام صحيح بين 1 و 365"
                            )
                        }
                    }
                },
                enabled = selectedOption != null &&
                        (selectedOption != "مخصص" || customDays.text.isNotBlank()),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("🚀 متابعة")
            }
        }
    }
}

