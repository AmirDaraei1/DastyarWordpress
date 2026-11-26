package ir.wordpressdashboard.i18n

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

enum class AppLanguage(val code: String, val isRtl: Boolean) {
    ENGLISH("en", isRtl = false),
    PERSIAN("fa", isRtl = true),
    KURDISH_SORANI("ckb", isRtl = true);

    companion object {
        fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

@Singleton
class LanguageManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("language_prefs", Context.MODE_PRIVATE)

    fun hasLanguageBeenSelected(): Boolean = prefs.contains(KEY_LANGUAGE)

    fun getSelectedLanguage(): AppLanguage {
        val lang = prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.name) ?: AppLanguage.ENGLISH.name
        return AppLanguage.entries.firstOrNull { it.name == lang } ?: AppLanguage.ENGLISH
    }

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
    }

    fun getStrings(language: AppLanguage = getSelectedLanguage()): AppStrings = when (language) {
        AppLanguage.ENGLISH -> EnglishStrings
        AppLanguage.PERSIAN -> PersianStrings
        AppLanguage.KURDISH_SORANI -> KurdishSoraniStrings
    }

    companion object {
        private const val KEY_LANGUAGE = "selected_language"
    }
}
