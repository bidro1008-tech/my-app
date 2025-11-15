package com.badro.hayatiai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.badro.hayatiai.R
import com.badro.hayatiai.data.datastore.DataStoreHelper
import com.badro.hayatiai.logic.RoutineGenerator
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterestsScreen(navController: NavHostController) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var input by remember { mutableStateOf("") }
    var selectedInterests by remember { mutableStateOf(listOf<String>()) }

    val suggestedInterests = listOf(
        "📚 " + stringResource(R.string.reading_time),
        "💪 " + stringResource(R.string.home_workout),
        stringResource(R.string.music),
        stringResource(R.string.coffee),
        "🍳 " + stringResource(R.string.healthy_meal),
        stringResource(R.string.travel),
        stringResource(R.string.games),
        "💻 " + stringResource(R.string.work_tasks),
        stringResource(R.string.art),
        "🧘‍♂️ " + stringResource(R.string.meditation_time)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.select_interests_title)) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            // 🔹 إدخال يدوي
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text(stringResource(R.string.add_interest_hint)) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (input.isNotBlank() && input !in selectedInterests) {
                        selectedInterests = selectedInterests + input
                        input = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.add_button))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 🔹 الاهتمامات المختارة
            if (selectedInterests.isNotEmpty()) {
                Text(stringResource(R.string.selected_interests_label), style = MaterialTheme.typography.titleMedium)
                LazyRow(
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    items(selectedInterests) { interest ->
                        AssistChip(
                            onClick = { /* ممكن فتح تفاصيل لاحقاً */ },
                            label = { Text(interest) },
                            trailingIcon = {
                                IconButton(onClick = {
                                    selectedInterests = selectedInterests - interest
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.delete))
                                }
                            },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // 🔹 المقترحات
            Text(stringResource(R.string.suggested_interests_label), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestedInterests.forEach { interest ->
                    FilterChip(
                        selected = interest in selectedInterests,
                        onClick = {
                            selectedInterests =
                                if (interest in selectedInterests)
                                    selectedInterests - interest
                                else
                                    selectedInterests + interest
                        },
                        label = { Text(interest) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 🔹 زر المتابعة
            Button(
                onClick = {
                    val routine = RoutineGenerator.generateRoutine(selectedInterests)
                    scope.launch {
                        DataStoreHelper.saveRoutineTime(
                            context,
                            "routine",
                            routine.toString()
                        )
                        navController.navigate("routine_display")
                    }
                },
                enabled = selectedInterests.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.continue_button))
            }
        }
    }
}
