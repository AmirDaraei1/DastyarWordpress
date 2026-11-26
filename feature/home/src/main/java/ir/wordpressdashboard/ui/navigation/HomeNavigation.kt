package ir.wordpressdashboard.ui.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import ir.wordpressdashboard.theme.ThemeMode
import ir.wordpressdashboard.ui.product.HomeRoute
import kotlinx.serialization.Serializable

@Serializable
object Home

fun NavController.navigateToHome(navOptions: NavOptions? = null) {
    navigate(Home, navOptions)
}

fun NavGraphBuilder.homeScreen(
    languageCode: String = "fa",
    onLanguageChange: (String) -> Unit = {},
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeChange: (ThemeMode) -> Unit = {},
) {
    composable<Home> {
        HomeRoute(
            languageCode = languageCode,
            onLanguageChange = onLanguageChange,
            themeMode = themeMode,
            onThemeChange = onThemeChange,
        )
    }
}
