package com.badro.hayatiai

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.badro.hayatiai.alarm.AlarmHelper
import com.badro.hayatiai.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.app_name), color = PrimaryColor)
                }
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.welcome_message),
                    color = OnBackgroundColor
                )

                Spacer(modifier = Modifier.height(20.dp))

                TextField(
                    value = text,
                    onValueChange = { text = it },
                    label = {
                        Text(
                            stringResource(R.string.enter_name),
                            color = TextSecondaryColor
                        )
                    } ,
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = OnBackgroundColor,
                        unfocusedTextColor = OnBackgroundColor,
                        cursorColor = PrimaryColor,
                        focusedLabelColor = PrimaryColor,
                        unfocusedLabelColor = TextSecondaryColor
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(onClick = {
                    Toast.makeText(context, context.getString(R.string.toast_started), Toast.LENGTH_SHORT).show()
                    val time = AlarmHelper.extractHourAndMinute("08:30")
                    time?.let {
                        val hour = it.first
                        val minute = it.second
                        AlarmHelper.setAlarm(context, hour, minute)
                    } ?: Toast.makeText(context, context.getString(R.string.toast_time_format_error), Toast.LENGTH_SHORT).show()
                }) {
                    Text(stringResource(R.string.start_now))
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(onClick = {
                    Toast.makeText(context, context.getString(R.string.toast_ai_running), Toast.LENGTH_SHORT).show()
                }) {
                    Text(stringResource(R.string.try_ai))
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = {
                    Toast.makeText(context, context.getString(R.string.toast_sharing_routine), Toast.LENGTH_SHORT).show()
                }) {
                    Text(stringResource(R.string.share_routine))
                }

                Spacer(modifier = Modifier.height(30.dp))

                Text(
                    text = stringResource(R.string.secondary_text_message),
                    color = TextSecondaryColor
                )

                Spacer(modifier = Modifier.height(10.dp))

                HorizontalDivider(
                    color = DividerColor,
                    thickness = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.warning_message),
                    color = WarningColor
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.error_message),
                    color = ErrorColor
                )
            }
        }
    )
}
