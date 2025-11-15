package com.badro.hayatiai.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.badro.hayatiai.R
import com.badro.hayatiai.data.datastore.DataStoreHelper
import com.badro.hayatiai.i18n.LocaleUtils
import kotlinx.coroutines.launch

data class LanguageOption(val tag: String, val labelResId: Int) // ✅ استخدم resource ID بدل Hardcoded

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val languages = listOf(
        LanguageOption("ar", R.string.language_arabic),
        LanguageOption("en", R.string.language_english),
        LanguageOption("fr", R.string.language_french),
        LanguageOption("tr", R.string.language_turkish),
        LanguageOption("de", R.string.language_german),
        LanguageOption("it", R.string.language_italian),
        LanguageOption("ru", R.string.language_russian),
        LanguageOption("nl", R.string.language_dutch),
        LanguageOption("pt", R.string.language_portuguese),
        LanguageOption("zh", R.string.language_chinese)
    )

    var currentTag by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        currentTag = DataStoreHelper.getAppLocale(context) ?: "ar"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.language),
            style = MaterialTheme.typography.headlineMedium
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            val currentLabel = languages.firstOrNull { it.tag == currentTag }?.labelResId?.let {
                stringResource(it)
            } ?: "—"

            OutlinedTextField(
                value = currentLabel,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.select_language)) },
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                languages.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(stringResource(option.labelResId)) },
                        onClick = {
                            expanded = false
                            currentTag = option.tag
                            LocaleUtils.applyAppLocale(context, option.tag)
                            scope.launch {
                                DataStoreHelper.setAppLocale(context, option.tag)
                            }
                        }
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.language_change_hint),
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = { navController.navigate("welcome") }) {
            Text(stringResource(R.string.back_to_welcome))
        }
    }
}
