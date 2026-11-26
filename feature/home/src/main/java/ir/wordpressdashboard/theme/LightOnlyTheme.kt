package ir.wordpressdashboard.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

/**
 * برای صفحه‌هایی که هنوز با رنگ‌های روشنِ ثابت طراحی شده‌اند (ایجاد/ویرایش محصول، پست‌ها، رسانه و …).
 * در تم تیره رنگ متنِ فیلدها و متن‌های بدون رنگ از تم تیره (یعنی روشن) می‌آمد و روی زمینه‌ی
 * سفیدِ این صفحه‌ها دیده نمی‌شد؛ این پوسته آن‌ها را در هر تمی روشن و خوانا نگه می‌دارد.
 * در تم روشن هیچ تفاوتی ایجاد نمی‌کند (همان رنگ‌های طرح روشن برنامه).
 */
@Composable
fun LightOnlyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightOnlyColorScheme) {
        CompositionLocalProvider(
            LocalAppColors provides LightAppColors,
            LocalContentColor provides LightOnlyColorScheme.onBackground,
            content = content,
        )
    }
}

// همان رنگ‌های LightColorScheme در ماژول app (Purple40, PurpleGrey40, Pink40)
private val LightOnlyColorScheme = lightColorScheme(
    primary = Color(0xFF6650A4),
    secondary = Color(0xFF625B71),
    tertiary = Color(0xFF7D5260),
)
