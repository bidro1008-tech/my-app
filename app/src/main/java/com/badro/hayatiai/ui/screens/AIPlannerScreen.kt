package com.badro.hayatiai.ui.screens

import androidx.compose.ui.res.stringResource
import android.app.TimePickerDialog
import android.content.Context
import android.widget.TimePicker
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.badro.hayatiai.R
import com.badro.hayatiai.data.datastore.DataStoreHelper
import com.badro.hayatiai.api.OpenAIService
import kotlinx.coroutines.launch

@Composable
fun AIPlannerScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var startTime by remember { mutableStateOf(context.getString(R.string.select_time)) }
    var endTime by remember { mutableStateOf(context.getString(R.string.select_time)) }
    var aiResponse by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    var userInterests by remember { mutableStateOf("") }
    var isInputError by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(paddingValues),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.select_start_end_time),
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                showTimePicker(context) { hour, minute ->
                    startTime = formatTime(hour, minute)
                    coroutineScope.launch {
                        DataStoreHelper.saveRoutineTime(context, "start_time", startTime)
                    }
                }
            }) {
                Text(text = context.getString(R.string.start_time_label, startTime))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = {
                showTimePicker(context) { hour, minute ->
                    endTime = formatTime(hour, minute)
                    coroutineScope.launch {
                        DataStoreHelper.saveRoutineTime(context, "end_time", endTime)
                    }
                }
            }) {
                Text(text = context.getString(R.string.end_time_label, endTime))
            }

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = userInterests,
                onValueChange = {
                    userInterests = it
                    isInputError = it.isBlank()
                },
                label = { Text(stringResource(R.string.interests_label)) },
                placeholder = { Text(stringResource(R.string.interests_placeholder)) },
                isError = isInputError,
                modifier = Modifier.fillMaxWidth()
            )

            if (isInputError) {
                Text(
                    text = stringResource(R.string.interests_error),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(onClick = {
                isInputError = userInterests.isBlank()

                if (!isInputError) {
                    coroutineScope.launch {
                        try {
                            OpenAIService.generateRoutineFromInterest(userInterests) { result ->
                                if (result.startsWith("فشل") || result.startsWith("خطأ")) {
                                    errorMessage = result
                                } else {
                                    aiResponse = result
                                }
                            }
                        } catch (e: Exception) {
                            errorMessage = context.getString(R.string.connection_error, e.message ?: "")
                        }
                    }
                }
            }) {
                Text(text = stringResource(R.string.generate_routine_ai))
            }

            if (aiResponse.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(aiResponse)
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(onClick = {
                navController.navigate("next_screen")
            }) {
                Text(text = stringResource(R.string.continue_button))
            }
        }
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage.isNotEmpty()) {
            snackbarHostState.showSnackbar(errorMessage)
            errorMessage = ""
        }
    }
}

fun showTimePicker(context: Context, onTimeSelected: (Int, Int) -> Unit) {
    val timePickerDialog = TimePickerDialog(
        context,
        { _: TimePicker, hour: Int, minute: Int ->
            onTimeSelected(hour, minute)
        },
        12, 0, true
    )
    timePickerDialog.show()
}

fun formatTime(hour: Int, minute: Int): String {
    val hourFormatted = if (hour < 10) "0$hour" else "$hour"
    val minuteFormatted = if (minute < 10) "0$minute" else "$minute"
    return "$hourFormatted:$minuteFormatted"
}
