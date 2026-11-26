package ir.wordpressdashboard.ui.product

import ir.wordpressdashboard.ui.navigation.BottomNavItem
import ir.wordpressdashboard.ui.navigation.label
import ir.wordpressdashboard.ui.create_product.CreateProductScreen
import ir.wordpressdashboard.ui.salesengines.SalesEnginesScreen
import ir.wordpressdashboard.ui.media.MediaListScreen
import ir.wordpressdashboard.ui.post.PostsListScreen
import ir.wordpressdashboard.ui.edit_product.EditProductScreen
import ir.wordpressdashboard.ui.post.CreatePostScreen
import ir.wordpressdashboard.ui.post.PostDetailScreen
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.activity.compose.BackHandler
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import ir.wordpressdashboard.i18n.AppStrings
import ir.wordpressdashboard.i18n.LocalStrings
import ir.wordpressdashboard.theme.LightOnlyTheme
import ir.wordpressdashboard.theme.LocalAppColors
import ir.wordpressdashboard.theme.ThemeMode
import ir.wordpressdashboard.i18n.isEnglish
import ir.wordpressdashboard.i18n.resolve
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import ir.wordpressdashboard.model.ProductImage
import ir.wordpressdashboard.model.Products
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HomeRoute(
    languageCode: String = "fa",
    onLanguageChange: (String) -> Unit = {},
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeChange: (ThemeMode) -> Unit = {},
) {
    val strings = LocalStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var backPressedOnce by remember { mutableStateOf(false) }

    BackHandler {
        if (backPressedOnce) {
            // دومین بار - خروج از اپ
            android.os.Process.killProcess(android.os.Process.myPid())
        } else {
            backPressedOnce = true
            coroutineScope.launch {
                snackbarHostState.showSnackbar(strings.pressAgainToExit)
                backPressedOnce = false
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HomeScreen(
            languageCode = languageCode,
            onLanguageChange = onLanguageChange,
            themeMode = themeMode,
            onThemeChange = onThemeChange,
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun HomeScreen(
    viewModel: ProductsViewModel = hiltViewModel(),
    languageCode: String = "fa",
    onLanguageChange: (String) -> Unit = {},
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeChange: (ThemeMode) -> Unit = {},
) {
    val strings = LocalStrings.current
    val currentLayoutDirection = LocalLayoutDirection.current
    val products = viewModel.products
    val isLoading = viewModel.isLoading
    val isLoadingMore = viewModel.isLoadingMore
    val hasMore = viewModel.hasMoreProducts
    val isOffline = viewModel.isOffline
    val isShowingCachedData = viewModel.isShowingCachedData
    val isRefreshing = viewModel.isRefreshing

    var selectedTab by remember { mutableStateOf(BottomNavItem.CreateProduct) }
    var selectedProduct by remember { mutableStateOf<Products?>(null) }
    var editingProduct by remember { mutableStateOf<Products?>(null) }
    var copyingProduct by remember { mutableStateOf<Products?>(null) }
    var productToDelete by remember { mutableStateOf<Products?>(null) }
    var selectedPost by remember { mutableStateOf<ir.wordpressdashboard.model.Post?>(null) }
    var isCreatingPost by remember { mutableStateOf(false) }
    var postRefreshTrigger by remember { mutableStateOf(0) }
    var mediaRefreshTrigger by remember { mutableStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadProducts()
    }

    // وقتی تب عوض می‌شه، لیست اون تب رو refresh کن
    LaunchedEffect(selectedTab) {
        when (selectedTab) {
            BottomNavItem.Products -> viewModel.refreshProducts()
            BottomNavItem.Posts -> postRefreshTrigger++
            BottomNavItem.Media -> mediaRefreshTrigger++
            else -> Unit
        }
    }

    // صفحه ویرایش محصول
    if (editingProduct != null) {
        CompositionLocalProvider(LocalLayoutDirection provides currentLayoutDirection) {
            LightOnlyTheme {
                EditProductScreen(
                    product = editingProduct!!,
                    onBack = { editingProduct = null },
                    onProductUpdated = { updated ->
                        viewModel.updateProductInList(updated)
                        editingProduct = null
                    }
                )
            }
        }
        return
    }

    // صفحه کپی محصول — فرم ایجاد که با اطلاعات محصول مبدأ از پیش پر شده است
    if (copyingProduct != null) {
        CompositionLocalProvider(LocalLayoutDirection provides currentLayoutDirection) {
            LightOnlyTheme {
                CreateProductScreen(
                    template = copyingProduct,
                    onBack = { copyingProduct = null },
                    onProductCreated = { viewModel.refreshProducts() }
                )
            }
        }
        return
    }

    // صفحه جزئیات محصول
    if (selectedProduct != null) {
        CompositionLocalProvider(LocalLayoutDirection provides currentLayoutDirection) {
            LightOnlyTheme {
                ProductDetailScreen(
                    product = selectedProduct!!,
                    onBack = { selectedProduct = null }
                )
            }
        }
        return
    }

    // صفحه جزئیات / ویرایش پست
    if (selectedPost != null) {
        CompositionLocalProvider(LocalLayoutDirection provides currentLayoutDirection) {
            LightOnlyTheme {
                PostDetailScreen(
                    post = selectedPost!!,
                    onBack = { selectedPost = null },
                    onPostUpdated = { updated -> selectedPost = updated }
                )
            }
        }
        return
    }

    // صفحه ایجاد پست جدید
    if (isCreatingPost) {
        CompositionLocalProvider(LocalLayoutDirection provides currentLayoutDirection) {
            LightOnlyTheme {
                CreatePostScreen(
                    onBack = { isCreatingPost = false },
                    onPostCreated = {
                        isCreatingPost = false
                        postRefreshTrigger++
                    }
                )
            }
        }
        return
    }

    // صفحه تنظیمات (تغییر زبان)
    if (showSettings) {
        CompositionLocalProvider(LocalLayoutDirection provides currentLayoutDirection) {
            ir.wordpressdashboard.ui.settings.SettingsScreen(
                languageCode = languageCode,
                onLanguageChange = onLanguageChange,
                themeMode = themeMode,
                onThemeChange = onThemeChange,
                onBack = { showSettings = false }
            )
        }
        return
    }

    // دیالوگ تأیید حذف
    if (productToDelete != null) {
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = {
                Text(
                    text = strings.resolve("حذف محصول"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = strings.deleteProductConfirm(productToDelete!!.name.ifEmpty { strings.untitled }),
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteProduct(productToDelete!!.id)
                        productToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Text(strings.yesDelete, color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { productToDelete = null }) {
                    Text(strings.cancel)
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides currentLayoutDirection) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                AppBottomNavigationBar(
                    selectedItem = selectedTab,
                    onItemSelected = { selectedTab = it }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    BottomNavItem.Products -> HomeScreenContent(
                        products = viewModel.displayedProducts,
                        isLoading = isLoading,
                        isLoadingMore = isLoadingMore,
                        hasMore = hasMore,
                        isOffline = isOffline,
                        isShowingCachedData = isShowingCachedData,
                        isRefreshing = isRefreshing,
                        searchQuery = viewModel.searchQuery,
                        onSearchChange = viewModel::onSearchQueryChange,
                        onOpenSettings = { showSettings = true },
                        onLoadMore = { viewModel.loadNextPage() },
                        onProductClick = { selectedProduct = it },
                        onRetry = { viewModel.refreshProducts() },
                        onRefresh = { viewModel.refreshProducts() },
                        onDeleteProduct = { product -> productToDelete = product },
                        onEditProduct = { product -> editingProduct = product },
                        onCopyProduct = { product -> copyingProduct = product }
                    )
                    BottomNavItem.CreateProduct -> LightOnlyTheme { CreateProductScreen() }
                    BottomNavItem.Media -> LightOnlyTheme { MediaListScreen(refreshTrigger = mediaRefreshTrigger) }
                    BottomNavItem.Posts -> Box(modifier = Modifier.fillMaxSize()) {
                        LightOnlyTheme {
                            PostsListScreen(
                                onPostClick = { selectedPost = it },
                                refreshTrigger = postRefreshTrigger
                            )
                        }
                        FloatingActionButton(
                            onClick = { isCreatingPost = true },
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            containerColor = Color(0xFF6251A6),
                            contentColor = Color.White
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = strings.createNewPostTitle
                            )
                        }
                    }
                    BottomNavItem.SalesEngines -> SalesEnginesScreen(
                        onEditProduct = { editingProduct = it }
                    )
                }
            }
        }
    }
}

@Composable
fun AppBottomNavigationBar(
    selectedItem: BottomNavItem,
    onItemSelected: (BottomNavItem) -> Unit
) {
    val strings = LocalStrings.current
    val colors = LocalAppColors.current
    val purple = colors.primary
    val items = BottomNavItem.entries

    CompositionLocalProvider(
        LocalLayoutDirection provides if (strings.isEnglish) LayoutDirection.Ltr else LayoutDirection.Rtl
    ) {
        NavigationBar(
            containerColor = colors.surface,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth(),
            windowInsets = WindowInsets(0)
        ) {
            items.forEach { item ->
            val isSelected = item == selectedItem
            NavigationBarItem(
                selected = isSelected,
                onClick = { onItemSelected(item) },
                alwaysShowLabel = true,
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label(strings),
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label(strings),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.onPrimary,
                    unselectedIconColor = colors.textHint,
                    selectedTextColor = purple,
                    unselectedTextColor = colors.textHint,
                    indicatorColor = purple
                )
            )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    products: List<Products>,
    isLoading: Boolean,
    isLoadingMore: Boolean = false,
    hasMore: Boolean = false,
    isOffline: Boolean = false,
    isShowingCachedData: Boolean = false,
    isRefreshing: Boolean = false,
    searchQuery: String = "",
    onSearchChange: (String) -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onLoadMore: () -> Unit = {},
    onProductClick: (Products) -> Unit = {},
    onRetry: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onDeleteProduct: (Products) -> Unit = {},
    onEditProduct: (Products) -> Unit = {},
    onCopyProduct: (Products) -> Unit = {}
) {
    val strings = LocalStrings.current
    val colors = LocalAppColors.current
    val listState = rememberLazyListState()

    // نوار جستجو پیش‌فرض بسته است و با آیکون جستجو در هدر باز/بسته می‌شود.
    // اگر از قبل متن جستجویی وجود داشته باشد (مثلاً بعد از بازگشت از ویرایش)، باز می‌ماند.
    var showSearch by remember { mutableStateOf(searchQuery.isNotEmpty()) }
    val searchFocusRequester = remember { FocusRequester() }

    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = listState.layoutInfo.totalItemsCount
            lastVisible >= totalItems - 3 && totalItems > 0
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && !isLoadingMore && hasMore && !isOffline) {
            onLoadMore()
        }
    }

    SwipeRefresh(
        state = rememberSwipeRefreshState(isRefreshing = isRefreshing),
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Top Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.topBar)
                .statusBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.productsTitle,
                    color = colors.onTopBar,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            // آیکون‌های جستجو و تنظیمات در سمت انتهای هدر
            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // دکمه جستجو — نوار جستجو را باز/بسته می‌کند
                Icon(
                    imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = strings.search,
                    tint = colors.onTopBar,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable {
                            showSearch = !showSearch
                            if (!showSearch) onSearchChange("")
                        }
                )
                // دکمه تنظیمات (زبان و تم)
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = strings.settings,
                    tint = colors.onTopBar,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onOpenSettings() }
                )
            }
        }

        // ── نوار جستجو (فقط وقتی آیکون جستجو در هدر زده شود باز می‌شود) ──────
        AnimatedVisibility(visible = showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .focusRequester(searchFocusRequester),
                placeholder = { Text(strings.searchByTitle, fontSize = 14.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = colors.primary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }

        // وقتی جستجو باز می‌شود، فوکوس و کیبورد را روی فیلد بیاور
        LaunchedEffect(showSearch) {
            if (showSearch) runCatching { searchFocusRequester.requestFocus() }
        }

        // ── بنر آفلاین ────────────────────────────────────────────────────
        AnimatedVisibility(visible = isOffline) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF3E0))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "📡", fontSize = 18.sp)
                Text(
                    text = if (isShowingCachedData) strings.offlineCachedData else strings.noInternet,
                    fontSize = 13.sp,
                    color = Color(0xFFE65100),
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF6251A6))
                }
            }
            // آفلاین و هیچ cache‌ای موجود نیست
            isOffline && products.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Text(text = "📵", fontSize = 64.sp)
                        Text(
                            text = strings.noInternet,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF444444)
                        )
                        Text(
                            text = strings.checkInternetAndRetry,
                            fontSize = 14.sp,
                            color = Color(0xFF888888),
                            textAlign = TextAlign.Center
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF6251A6))
                                .clickable { onRetry() }
                                .padding(horizontal = 32.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = strings.retry,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            products.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.resolve("محصولی یافت نشد"),
                        color = colors.textHint,
                        fontSize = 16.sp
                    )
                }
            }
            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = products, key = { "product_${it.id}" }) { product ->
                        SwipeActionsRow(
                            onEdit = { onEditProduct(product) },
                            onCopy = { onCopyProduct(product) },
                            onDelete = { onDeleteProduct(product) }
                        ) {
                            ProductCard(
                                product = product,
                                onClick = { onProductClick(product) }
                            )
                        }
                    }
                    if (isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = Color(0xFF6251A6),
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 3.dp
                                )
                            }
                        }
                    }
                    if (!hasMore && products.isNotEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.allProductsLoaded,
                                    color = Color(0xFFBBBBBB),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    } // end SwipeRefresh
}

@Composable
fun ProductCard(
    product: Products,
    onClick: () -> Unit = {}
) {
    val strings = LocalStrings.current
    val colors = LocalAppColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            // Product image — loaded via Coil (auto disk+memory cached)
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                val imageUrl = product.images.firstOrNull()?.src
                if (!imageUrl.isNullOrBlank()) {
                    val context = LocalContext.current
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = Color(0xFF6251A6),
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        },
                        error = {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "📦", fontSize = 28.sp)
                            }
                        }
                    )
                } else {
                    Text(text = "📦", fontSize = 28.sp)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Product info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = product.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(8.dp))

                val (statusText, statusColor) = when (product.stock_status) {
                    "instock" -> "✓ ${strings.inStock}" to Color(0xFF4CAF50)
                    "onbackorder" -> "⏳ ${strings.onBackorder}" to Color(0xFFE65100)
                    else -> "✗ ${strings.outOfStock}" to Color(0xFFE53935)
                }
                Text(
                    text = statusText,
                    fontSize = 11.sp,
                    color = statusColor,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (product.price.isNotEmpty()) {
                    Text(
                        text = "${formatPrice(product.price, strings)} ${strings.priceUnit}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                } else {
                    Text(
                        text = strings.contactForPrice,
                        fontSize = 13.sp,
                        color = colors.textHint
                    )
                }
            }
        }
    }
}

fun formatPrice(price: String, strings: AppStrings): String {
    return try {
        val number = price.toBigDecimal().toLong()
        val locale = when (strings.code) {
            "en" -> Locale.US
            "ckb" -> Locale("ckb", "IQ") // کردی سورانی: ارقام عربی-هندی (١٢٣)
            else -> Locale("fa", "IR")
        }
        NumberFormat.getNumberInstance(locale).format(number)
    } catch (_: Exception) {
        price
    }
}

@Composable
@Preview(showBackground = true)
fun HomeScreenPreview() {
    HomeScreenContent(
        products = listOf(
            Products(
                id = 1,
                name = "کفش ورزشی نایک مدل ایر مکس پلاس",
                price = "2500000",
                description = "",
                permalink = "",
                images = listOf(ProductImage(1, "")),
                stock_status = "instock"
            ),
            Products(
                id = 2,
                name = "تیشرت مردانه آدیداس",
                price = "850000",
                description = "",
                permalink = "",
                images = emptyList(),
                stock_status = "outofstock"
            )
        ),
        isLoading = false
    )
}

@Composable
@Preview(showBackground = true, name = "Loading State")
fun HomeScreenLoadingPreview() {
    HomeScreenContent(products = emptyList(), isLoading = true)
}

@Composable
fun SwipeActionsRow(
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    val strings = LocalStrings.current
    val actionWidth = 210.dp   // total width of the three buttons revealed (70dp each)
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }

    Box(modifier = Modifier.fillMaxWidth()) {
        // ── Action buttons (revealed behind the card) ──────────────────
        Row(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(12.dp)),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Edit button
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .fillMaxSize()
                    .background(Color(0xFF1976D2))
                    .clickable {
                        scope.launch {
                            offsetX.animateTo(0f, tween(300))
                        }
                        onEdit()
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = strings.edit,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(strings.edit, color = Color.White, fontSize = 11.sp)
                }
            }
            // Copy button
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .fillMaxSize()
                    .background(Color(0xFF00897B))
                    .clickable {
                        scope.launch {
                            offsetX.animateTo(0f, tween(300))
                        }
                        onCopy()
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📋", fontSize = 22.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(strings.copy, color = Color.White, fontSize = 11.sp)
                }
            }
            // Delete button
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .fillMaxSize()
                    .background(Color(0xFFE53935))
                    .clickable {
                        scope.launch {
                            offsetX.animateTo(0f, tween(300))
                        }
                        onDelete()
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = strings.delete,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(strings.delete, color = Color.White, fontSize = 11.sp)
                }
            }
        }

        // ── Draggable card ─────────────────────────────────────────────
        val actionWidthPx = with(LocalDensity.current) { actionWidth.toPx() }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.toInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            scope.launch {
                                if (offsetX.value < -actionWidthPx / 2) {
                                    offsetX.animateTo(-actionWidthPx, tween(300))
                                } else {
                                    offsetX.animateTo(0f, tween(300))
                                }
                            }
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch {
                                val newValue = (offsetX.value + dragAmount).coerceIn(-actionWidthPx, 0f)
                                offsetX.snapTo(newValue)
                            }
                        }
                    )
                }
        ) {
            content()
        }
    }
}
