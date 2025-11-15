package ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 🎨 ألوان الوضع الفاتح (Light)
private val LightColors = lightColorScheme(
    primary = Color(0xFF1877F2),      // أزرق فيسبوك
    onPrimary = Color.White,
    background = Color(0xFFFFFFFF),   // أبيض ناصع
    onBackground = Color(0xFF050505), // نص داكن جداً
    surface = Color(0xFFE4E6EB),      // ثانوي / بطاقات خفيفة
    onSurface = Color(0xFF050505)
)

// 🌙 ألوان الوضع الداكن (Dark)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF2374E1),      // أزرق داكن للنقاط الفعّالة
    onPrimary = Color.White,
    background = Color(0xFF18191A),   // خلفية مظلمة
    onBackground = Color(0xFFE4E6EB), // نص فاتح
    surface = Color(0xFF242526),
    onSurface = Color(0xFFE4E6EB)
)

/**
 * HayatiaiTheme - ملف الثيم الرئيسي.
 * يختار تلقائياً الوضع الداكن إذا نظام الجهاز مظلم.
 */
@Composable
fun HayatiaiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors: ColorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography = Typography(), // يمكنك تخصيص التيبوغرافي لاحقًا
        content = content
    )
}
