package ir.wordpressdashboard.ui.salesengines

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import ir.wordpressdashboard.model.Products
import ir.wordpressdashboard.theme.LocalAppColors
import ir.wordpressdashboard.ui.util.AdManager

@Composable
fun SalesEnginesScreen(
    viewModel: SalesEnginesViewModel = hiltViewModel(),
    onEditProduct: (Products) -> Unit = {}
) {
    val colors = LocalAppColors.current
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    // تبلیغ تمام‌صفحه یک‌بار در هر بازدید از این تب — پیش‌بارگذاری هنگام ورود
    var adShown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { activity?.let { AdManager.preloadInterstitial(it) } }

    // نوار جستجو (پیش‌فرض بسته، با آیکون هدر باز/بسته می‌شود)
    var showSearch by remember { mutableStateOf(viewModel.searchQuery.isNotEmpty()) }
    val searchFocusRequester = remember { FocusRequester() }

    // باز کردن لینک؛ اولین بار در هر بازدید، ابتدا تبلیغ تمام‌صفحه نشان داده می‌شود
    val openUrl: (String) -> Unit = { url ->
        val act = activity
        if (act != null && !adShown) {
            adShown = true
            AdManager.showInterstitial(act) { runCatching { uriHandler.openUri(url) } }
        } else {
            runCatching { uriHandler.openUri(url) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // ── Top Bar ────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.topBar)
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "موتور فروش‌ها",
                    color = colors.onTopBar,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "مقایسه‌ی قیمت محصولات تو با کمترین قیمت بازار در ترب",
                    color = colors.onTopBar.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
            // آیکون جستجو — نوار جستجو را باز/بسته می‌کند
            Icon(
                imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                contentDescription = "جستجو",
                tint = colors.onTopBar,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp)
                    .size(24.dp)
                    .clickable {
                        showSearch = !showSearch
                        if (!showSearch) viewModel.onSearchQueryChange("")
                    }
            )
        }

        // نوار جستجو (فقط وقتی آیکون جستجو زده شود)
        AnimatedVisibility(visible = showSearch) {
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .focusRequester(searchFocusRequester),
                placeholder = { Text("جستجو بر اساس نام محصول", fontSize = 14.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = colors.primary
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.border
                )
            )
        }

        LaunchedEffect(showSearch) {
            if (showSearch) runCatching { searchFocusRequester.requestFocus() }
        }

        when {
            viewModel.isLoading && viewModel.products.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.primary)
                }
            }
            viewModel.error != null && viewModel.products.isEmpty() -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        viewModel.error ?: "",
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            viewModel.products.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("محصولی برای بررسی نیست", color = colors.textHint, fontSize = 13.sp)
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            "⚠️ قیمتِ درون‌اپ فقط از ترب است (API عمومی، تخمینی و بر اساس نام). برای ایمالز و جزئیات بیشتر، دکمه‌های «مشاهده در…» را بزنید.",
                            color = colors.textHint,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                    items(items = viewModel.displayedProducts, key = { it.id }) { product ->
                        SalesEngineProductCard(
                            product = product,
                            state = viewModel.priceStates[product.id],
                            onOpenUrl = openUrl,
                            onClick = { onEditProduct(product) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SalesEngineProductCard(
    product: Products,
    state: TorobPriceState?,
    onOpenUrl: (String) -> Unit,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val userPrice = product.price.substringBefore(".").filter { it.isDigit() }.toLongOrNull()
    val torobUrl = torobUrlFor(product, state)
    val emallsUrl = emallsSearchUrl(product.name)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        // ── ردیف بالا: تصویر + نام + قیمت تو ──
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val img = product.images.firstOrNull()?.src
            if (!img.isNullOrBlank()) {
                AsyncImage(
                    model = img,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Box(
                    Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) { Text("📦", fontSize = 22.sp) }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    product.name,
                    color = colors.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "قیمت تو: " + (userPrice?.let { formatToman(it) } ?: product.price),
                    color = colors.textSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.border)
        )
        Spacer(Modifier.height(10.dp))

        // ── وضعیت قیمت ترب ──
        when (state) {
            null, is TorobPriceState.Loading -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        color = colors.primary,
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp
                    )
                    Text("در حال بررسی قیمت در ترب...", color = colors.textHint, fontSize = 12.sp)
                }
            }
            is TorobPriceState.Error -> {
                Text("دریافت قیمت ترب ناموفق بود", color = Color(0xFFC62828), fontSize = 12.sp)
            }
            is TorobPriceState.Success -> {
                val info = state.info
                if (!info.found) {
                    Text("در ترب پیدا نشد", color = colors.textHint, fontSize = 12.sp)
                } else {
                    // تصویرِ محصولِ ترب + نام منطبق، برای بررسی چشمیِ درستیِ تطبیق
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!info.imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = info.imageUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                "کمترین قیمت ترب: " +
                                    (info.lowestPriceText ?: info.lowestPrice?.let { formatToman(it) } ?: "—") +
                                    (info.shopText?.let { "  ·  $it" } ?: ""),
                                color = colors.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            info.matchedName?.let {
                                Text(
                                    "منطبق با: $it",
                                    color = colors.textHint,
                                    fontSize = 10.sp,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (info.confident) {
                        val v = verdictFor(userPrice, info.lowestPrice)
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(v.bg)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(v.text, color = v.fg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFF3E0))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "⚠️ تطبیق نامطمئن — شاید کالای یکسان نباشد؛ با «مشاهده در ترب» بررسی کن",
                                color = Color(0xFFE65100),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // ── لینک مشاهده در ترب و ایمالز (همیشه، برای همه‌ی محصولات) ──
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EngineLink("مشاهده در ترب ↗", colors.primary, Modifier.weight(1f)) { onOpenUrl(torobUrl) }
            EngineLink("مشاهده در ایمالز ↗", Color(0xFF1565C0), Modifier.weight(1f)) { onOpenUrl(emallsUrl) }
        }
    }
}

private data class VerdictUi(val text: String, val fg: Color, val bg: Color)

private fun verdictFor(userPrice: Long?, market: Long?): VerdictUi {
    if (userPrice == null || market == null || market <= 0) {
        return VerdictUi("—", Color(0xFF888888), Color(0x14888888))
    }
    return if (userPrice <= market) {
        VerdictUi("✅ کمترین/برابر بازار", Color(0xFF2E7D32), Color(0xFFE8F5E9))
    } else {
        VerdictUi("گران‌تر از بازار (${formatToman(userPrice - market)} بیشتر)", Color(0xFFC62828), Color(0xFFFFEBEE))
    }
}

/** 1500000 -> «1,500,000 تومان» */
private fun formatToman(v: Long): String {
    val s = v.toString()
    val sb = StringBuilder()
    var count = 0
    for (i in s.length - 1 downTo 0) {
        sb.append(s[i])
        count++
        if (count % 3 == 0 && i != 0) sb.append(',')
    }
    return sb.reverse().toString() + " تومان"
}

// آدرسِ جستجوی سایت‌ها — اگر لینکی درست ننشست، فقط همین دو ثابت را عوض کن
private const val TOROB_SEARCH = "https://torob.com/search/?query="
private const val EMALLS_SEARCH = "https://emalls.ir/Search/"

/** لینک ترب: اگر API لینکِ دقیقِ محصول داد همان، وگرنه جستجوی نام در ترب. */
private fun torobUrlFor(product: Products, state: TorobPriceState?): String {
    val apiUrl = (state as? TorobPriceState.Success)?.info?.torobUrl
    return if (!apiUrl.isNullOrBlank()) apiUrl
    else TOROB_SEARCH + java.net.URLEncoder.encode(product.name.trim(), "UTF-8")
}

/** لینک ایمالز: جستجوی نام محصول (ایمالز API عمومیِ قیمت ندارد، پس فقط لینکِ جستجو). */
private fun emallsSearchUrl(name: String): String =
    EMALLS_SEARCH + java.net.URLEncoder.encode(name.trim(), "UTF-8").replace("+", "%20")

@Composable
private fun EngineLink(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

// یافتن Activity از روی Context (برای نمایش تبلیغ تمام‌صفحه)
private fun Context.findActivity(): Activity? {
    var ctx: Context = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
