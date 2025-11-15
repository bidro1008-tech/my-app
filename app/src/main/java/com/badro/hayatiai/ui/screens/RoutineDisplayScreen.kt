package com.badro.hayatiai.ui.screens

import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.badro.hayatiai.data.datastore.DataStoreHelper
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.badro.hayatiai.R
import kotlinx.coroutines.launch

@Composable
fun RoutineDisplayScreen() {
    val context = LocalContext.current
    var routineText by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            routineText = DataStoreHelper.getRoutineTime(context, "routine")
        }
    }

    if (routineText == null) {
        Text(stringResource(R.string.no_routine_saved))
    } else {
        val currentRoutineTitle = stringResource(R.string.current_routine_title)
        val shareRoutineLabel = stringResource(R.string.share_routine_button)
        val shareViaLabel = stringResource(R.string.share_routine_via)

        Column(modifier = Modifier.padding(24.dp)) {
            Text(currentRoutineTitle, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Text(routineText ?: "")
            Spacer(modifier = Modifier.height(24.dp))

            Button(onClick = {
                val message = """
                    ${context.getString(R.string.current_routine_title)}
                    $routineText
                """.trimIndent()

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                }

                val chooser = Intent.createChooser(intent, shareViaLabel)
                context.startActivity(chooser)
            }) {
                Text(shareRoutineLabel)
            }
        }
    }
}
