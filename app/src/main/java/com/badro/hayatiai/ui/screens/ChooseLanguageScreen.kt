package com.badro.hayatiai.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.badro.hayatiai.R
import com.badro.hayatiai.data.datastore.DataStoreHelper
import kotlinx.coroutines.launch

data class LanguageItem(val label: String, val tag: String)

@Composable
fun ChooseLanguageScreen(navController: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val languages = listOf(
        LanguageItem(stringResource(R.string.language_arabic), "ar"),
        LanguageItem(stringResource(R.string.language_english), "en"),
        LanguageItem(stringResource(R.string.language_french), "fr"),
        LanguageItem(stringResource(R.string.language_german), "de"),
        LanguageItem(stringResource(R.string.language_turkish), "tr"),
        LanguageItem(stringResource(R.string.language_dutch), "nl"),
        LanguageItem(stringResource(R.string.language_chinese), "zh"),
        LanguageItem(stringResource(R.string.language_russian), "ru"),
        LanguageItem(stringResource(R.string.language_italian), "it"),
        LanguageItem(stringResource(R.string.language_portuguese), "pt")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = stringResource(R.string.choose_language_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(languages) { languageItem ->
                Text(
                    text = languageItem.label,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .clickable {
                            scope.launch {
                                DataStoreHelper.setAppLocale(context, languageItem.tag)
                            }
                            navController.navigate("login") {
                                popUpTo("choose_language") { inclusive = true }
                            }
                        }
                )
                HorizontalDivider()
            }
        }
    }
}
