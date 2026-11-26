package ir.wordpressdashboard

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.wordpressdashboard.theme.ThemeMode
import javax.inject.Inject

/** نگهدارنده‌ی حالت تم (روشن/تیره/سیستم) با ذخیره‌سازی دائمی. */
@HiltViewModel
class MainViewModel @Inject constructor(
    @ApplicationContext context: Context,
) : ViewModel() {

    private val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    var themeMode by mutableStateOf(loadTheme())
        private set

    fun updateThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        themeMode = mode
    }

    private fun loadTheme(): ThemeMode =
        runCatching { ThemeMode.valueOf(prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name)!!) }
            .getOrDefault(ThemeMode.SYSTEM)

    companion object {
        private const val KEY_THEME = "theme_mode"
    }
}
