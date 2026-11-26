package ir.wordpressdashboard.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.wordpressdashboard.i18n.LocalStrings
import ir.wordpressdashboard.theme.LocalAppColors
import ir.wordpressdashboard.theme.ThemeMode

/**
 * صفحه‌ی تنظیمات: تغییر زبان (فارسی/انگلیسی/کردی سورانی) و تم (روشن/تیره/سیستم).
 * رنگ‌ها از LocalAppColors می‌آیند تا در حالت تیره درست دیده شود.
 */
@Composable
fun SettingsScreen(
    languageCode: String,
    onLanguageChange: (languageCode: String) -> Unit,
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    onBack: () -> Unit,
) {
    val strings = LocalStrings.current
    val colors = LocalAppColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // ── Top Bar ───────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.topBar)
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = strings.back,
                tint = colors.onTopBar,
                modifier = Modifier
                    .size(26.dp)
                    .clickable { onBack() }
            )
            Text(
                text = strings.settings,
                color = colors.onTopBar,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(20.dp))

        // ── بخش زبان ──────────────────────────────────────────────────────
        SectionLabel(strings.language)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingOption("فارسی", selected = languageCode == "fa") { onLanguageChange("fa") }
            SettingOption("English", selected = languageCode == "en") { onLanguageChange("en") }
            SettingOption("کوردی (سۆرانی)", selected = languageCode == "ckb") { onLanguageChange("ckb") }
        }

        Spacer(Modifier.height(24.dp))

        // ── بخش تم ────────────────────────────────────────────────────────
        SectionLabel(strings.theme)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingOption(strings.themeLight, selected = themeMode == ThemeMode.LIGHT) {
                onThemeChange(ThemeMode.LIGHT)
            }
            SettingOption(strings.themeDark, selected = themeMode == ThemeMode.DARK) {
                onThemeChange(ThemeMode.DARK)
            }
            SettingOption(strings.themeSystem, selected = themeMode == ThemeMode.SYSTEM) {
                onThemeChange(ThemeMode.SYSTEM)
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    val colors = LocalAppColors.current
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = colors.textSecondary,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
    )
}

@Composable
private fun SettingOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) colors.primary else colors.border,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) colors.primary else colors.textPrimary
        )
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
