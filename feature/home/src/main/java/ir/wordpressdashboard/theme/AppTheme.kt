package ir.wordpressdashboard.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** حالت تم برنامه. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * رنگ‌های معنایی برنامه که بین تم روشن و تیره جابه‌جا می‌شوند.
 * به‌جای رنگ‌های هاردکد، صفحه‌ها از این توکن‌ها استفاده می‌کنند تا تم تاریک واقعاً کار کند.
 */
data class AppColors(
    val isDark: Boolean,
    val background: Color,   // پس‌زمینه‌ی صفحه
    val surface: Color,      // کارت‌ها، شیت‌ها، نوار پایین
    val surfaceVariant: Color, // پس‌زمینه‌ی تصویر/چیپ/فیلد
    val textPrimary: Color,
    val textSecondary: Color,
    val textHint: Color,
    val border: Color,
    val primary: Color,      // رنگ برند (بنفش)
    val onPrimary: Color,
    val topBar: Color,       // نوار بالای صفحه
    val onTopBar: Color,
)

val LightAppColors = AppColors(
    isDark = false,
    background = Color(0xFFF5F5F5),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEEEEEE),
    textPrimary = Color(0xFF222222),
    textSecondary = Color(0xFF666666),
    textHint = Color(0xFF999999),
    border = Color(0xFFE0E0E0),
    primary = Color(0xFF6251A6),
    onPrimary = Color(0xFFFFFFFF),
    topBar = Color(0xFF6251A6),
    onTopBar = Color(0xFFFFFFFF),
)

val DarkAppColors = AppColors(
    isDark = true,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    surfaceVariant = Color(0xFF2A2A2A),
    textPrimary = Color(0xFFEDEDED),
    textSecondary = Color(0xFFB0B0B0),
    textHint = Color(0xFF808080),
    border = Color(0xFF333333),
    primary = Color(0xFF8B7BC7),
    onPrimary = Color(0xFFFFFFFF),
    topBar = Color(0xFF2A2350),
    onTopBar = Color(0xFFFFFFFF),
)

/** از طریق StarterTheme مقداردهی می‌شود. پیش‌فرض روشن. */
val LocalAppColors = staticCompositionLocalOf { LightAppColors }
