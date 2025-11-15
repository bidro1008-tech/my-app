package com.badro.hayatiai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.badro.hayatiai.ui.theme.HayatiaiTheme

@Composable
fun ColorsPreviewScreen() {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 🔹 الأساسيات
        ColorBox("Primary", colors.primary)
        ColorBox("On Primary", colors.onPrimary)
        ColorBox("Secondary", colors.secondary)
        ColorBox("On Secondary", colors.onSecondary)
        ColorBox("Tertiary", colors.tertiary)
        ColorBox("On Tertiary", colors.onTertiary)

        Spacer(Modifier.height(16.dp))

        // 🔹 الخلفيات والسطحيات
        ColorBox("Background", colors.background)
        ColorBox("On Background", colors.onBackground)
        ColorBox("Surface", colors.surface)
        ColorBox("On Surface", colors.onSurface)
        ColorBox("Surface Variant", colors.surfaceVariant)
        ColorBox("Outline", colors.outline)

        Spacer(Modifier.height(16.dp))

        // 🔹 الحالات الخاصة
        ColorBox("Error", colors.error)
        ColorBox("On Error", colors.onError)

        // ألوان إضافية مخصصة
        ColorBox("Success", Color(0xFF4CAF50))   // أخضر نجاح
        ColorBox("Warning", Color(0xFFFFC107))   // أصفر تحذير
        ColorBox("Info", Color(0xFF2196F3))      // أزرق معلومات

        Spacer(Modifier.height(16.dp))

        // 🔹 ألوان محايدة
        ColorBox("Neutral Light", Color(0xFFBDBDBD))
        ColorBox("Neutral Dark", Color(0xFF424242))
    }
}

@Composable
fun ColorBox(name: String, color: Color) {
    val textColor = contentColorFor(color)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$name (${color.toHex()})",
            fontSize = 14.sp,
            color = textColor
        )
    }
}

// 🔹 تحويل اللون إلى HEX لعرضه تحت الاسم
private fun Color.toHex(): String {
    val r = (red * 255).toInt().toString(16).padStart(2, '0')
    val g = (green * 255).toInt().toString(16).padStart(2, '0')
    val b = (blue * 255).toInt().toString(16).padStart(2, '0')
    return "#${r}${g}${b}".uppercase()
}

@Preview(showBackground = true)
@Composable
fun ColorsPreviewScreenLight() {
    HayatiaiTheme(darkTheme = false) {
        ColorsPreviewScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun ColorsPreviewScreenDark() {
    HayatiaiTheme(darkTheme = true) {
        ColorsPreviewScreen()
    }
}
