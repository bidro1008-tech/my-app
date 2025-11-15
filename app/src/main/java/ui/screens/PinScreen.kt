package ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun PinScreen(onPinVerified: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pinInput by remember { mutableStateOf("") }
    var savedPin by remember { mutableStateOf<String?>(null) }
    var isPinWrong by remember { mutableStateOf(false) }
    var isCreatingNewPin by remember { mutableStateOf(false) }

    // تحميل القفل الحالي من PinManager
    LaunchedEffect(Unit) {
        savedPin = PinManager.getSavedPin(context)
        if (savedPin == null) {
            isCreatingNewPin = true // أول مرة
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            if (isCreatingNewPin) "أنشئ رمز قفل مكون من 4 أرقام"
            else "أدخل رمز القفل",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = pinInput,
            onValueChange = {
                if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                    pinInput = it
                    isPinWrong = false
                }
            },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword
            ),
            singleLine = true,
            isError = isPinWrong
        )

        if (isPinWrong) {
            Text(
                text = "رمز خاطئ، حاول مرة أخرى",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            enabled = pinInput.length == 4,
            onClick = {
                scope.launch {
                    if (isCreatingNewPin) {
                        // حفظ القفل الجديد
                        PinManager.savePin(context, pinInput)
                        Toast.makeText(context, "تم حفظ القفل بنجاح 🔒", Toast.LENGTH_SHORT).show()
                        onPinVerified()
                    } else {
                        // تحقق من القفل
                        val valid = PinManager.verifyPin(context, pinInput)
                        if (valid) {
                            onPinVerified()
                        } else {
                            isPinWrong = true
                            Toast.makeText(context, "رمز خاطئ!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        ) {
            Text(if (isCreatingNewPin) "حفظ القفل" else "فتح التطبيق")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!isCreatingNewPin) {
            TextButton(onClick = {
                scope.launch {
                    PinManager.clearPin(context)
                    isCreatingNewPin = true
                    pinInput = ""
                    Toast.makeText(context, "تم حذف القفل — يمكنك إنشاء جديد الآن", Toast.LENGTH_SHORT).show()
                }
            }) {
                Text("نسيت القفل؟")
            }
        }
    }
}
