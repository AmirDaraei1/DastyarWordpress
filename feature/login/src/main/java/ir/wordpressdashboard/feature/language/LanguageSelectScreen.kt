package ir.wordpressdashboard.feature.language

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.wordpressdashboard.i18n.AppStrings
import ir.wordpressdashboard.i18n.EnglishStrings
import ir.wordpressdashboard.i18n.KurdishSoraniStrings
import ir.wordpressdashboard.i18n.PersianStrings
import java.util.Locale

private data class LanguageChoice(
    val strings: AppStrings,
    val badge: String,
    val title: String,
    val subtitle: String,
)

// به‌جای پرچم از نشانِ زبان استفاده می‌شود (زبان ≠ کشور؛ کردی سورانی پرچمِ بی‌طرف ندارد).
private val languageChoices = listOf(
    LanguageChoice(EnglishStrings, badge = "EN", title = "English", subtitle = "English"),
    LanguageChoice(PersianStrings, badge = "فا", title = "فارسی", subtitle = "Persian"),
    LanguageChoice(KurdishSoraniStrings, badge = "کو", title = "کوردی (سۆرانی)", subtitle = "Kurdish (Sorani)"),
)

/** زبانِ پیش‌فرض بر اساس زبانِ گوشی: فارسی، کردی یا انگلیسی. */
private fun defaultLanguageCode(): String = when (Locale.getDefault().language) {
    "fa" -> PersianStrings.code
    "ckb", "ku" -> KurdishSoraniStrings.code
    else -> EnglishStrings.code
}

@Composable
fun LanguageSelectScreen(
    onLanguageSelected: (languageCode: String) -> Unit,
) {
    var selectedCode by rememberSaveable { mutableStateOf(defaultLanguageCode()) }
    val selected = languageChoices.firstOrNull { it.strings.code == selectedCode } ?: languageChoices.first()
    val gradient = Brush.verticalGradient(colors = listOf(Color(0xFF4E54C8), Color(0xFF8F94FB)))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(32.dp),
        ) {
            Text(text = "🌐", fontSize = 56.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = EnglishStrings.selectLanguage,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${PersianStrings.selectLanguage}  •  ${KurdishSoraniStrings.selectLanguage}",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(40.dp))

            languageChoices.forEachIndexed { index, choice ->
                if (index > 0) Spacer(modifier = Modifier.height(16.dp))
                LanguageOption(
                    badge = choice.badge,
                    title = choice.title,
                    subtitle = choice.subtitle,
                    isSelected = choice.strings.code == selected.strings.code,
                    onClick = { selectedCode = choice.strings.code },
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = { onLanguageSelected(selected.strings.code) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(
                    text = selected.strings.continueBtn,
                    color = Color(0xFF4E54C8),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun LanguageOption(
    badge: String,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) Color.White.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.1f))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = if (isSelected) 0.35f else 0.2f)),
            ) {
                Text(
                    text = badge,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewLanguageSelectScreen() {
    LanguageSelectScreen(onLanguageSelected = {})
}
