package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AddCustomMaterialDialog
import com.example.ui.screens.AdminPanelDialog
import com.example.ui.screens.AdminPinLoginDialog
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.FullscreenPhotoLightbox
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductDetailSheet
import com.example.ui.screens.QuoteScreen
import com.example.ui.theme.MdewTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.MdewViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MdewTheme {
                MdewApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun MdewApp(viewModel: MdewViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (uiState.currentTab != AppTab.HOME) {
        BackHandler {
            viewModel.selectTab(AppTab.HOME)
        }
    }

    val destinations = remember {
        listOf(
            NavDestination(AppTab.HOME, "হোম", Icons.Filled.Home, Icons.Outlined.Home),
            NavDestination(AppTab.CATALOG, "ক্যাটালগ", Icons.Filled.Category, Icons.Outlined.Category),
            NavDestination(AppTab.GALLERY, "গ্যালারি", Icons.Filled.PhotoLibrary, Icons.Outlined.PhotoLibrary),
            NavDestination(AppTab.CALCULATOR, "হিসাব", Icons.Filled.Calculate, Icons.Outlined.Calculate),
            NavDestination(AppTab.QUOTE, "তালিকা", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong)
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                destinations.forEach { dest ->
                    val selected = uiState.currentTab == dest.tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(dest.tab) },
                        icon = {
                            if (dest.tab == AppTab.QUOTE && uiState.cartTotalCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                            Text(
                                                text = if (uiState.cartTotalCount > 99) "99+" else "${uiState.cartTotalCount}",
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            }
                        },
                        label = { Text(dest.label, fontSize = 11.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_${dest.tab.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.currentTab) {
                AppTab.HOME -> HomeScreen(
                    uiState = uiState,
                    onSearchClick = { viewModel.selectTab(AppTab.CATALOG) },
                    onCategoryClick = { viewModel.openCatalogForCategory(it) },
                    onGradeClick = { viewModel.openCatalogForGrade(it) },
                    onOpenGallery = { viewModel.openGalleryForCategory(it) },
                    onGalleryPhotoClick = { viewModel.openGalleryPhoto(it) },
                    onOpenWeightCalculator = {
                        viewModel.selectCalculatorMode(com.example.viewmodel.CalculatorMode.SS_WEIGHT)
                        viewModel.selectTab(AppTab.CALCULATOR)
                    },
                    onOpenThaiGlassCalculator = { viewModel.openThaiGlassRateCalculator() },
                    onProductClick = { viewModel.openProductDetail(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onQuickAdd = { viewModel.addProductToQuote(it) },
                    onAdminButtonClick = { viewModel.onAdminButtonClick() },
                    onLockAdmin = { viewModel.lockAdmin() },
                    onAdminPriceStep = { p, dir -> viewModel.adjustProductPriceStep(p, dir) }
                )

                AppTab.CATALOG -> CatalogScreen(
                    uiState = uiState,
                    onSearchChange = { viewModel.updateSearch(it) },
                    onSelectCategory = { viewModel.selectCategory(it) },
                    onSelectGrade = { viewModel.selectGrade(it) },
                    onToggleFavoritesOnly = { viewModel.toggleFavoritesOnly() },
                    onSelectSort = { viewModel.selectSort(it) },
                    onResetFilters = { viewModel.resetFilters() },
                    onProductClick = { viewModel.openProductDetail(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onQuickAdd = { viewModel.addProductToQuote(it) },
                    onAddCustomClick = { viewModel.setShowAddCustomDialog(true) },
                    onAdminButtonClick = { viewModel.onAdminButtonClick() },
                    onLockAdmin = { viewModel.lockAdmin() },
                    onAdminPriceStep = { p, dir -> viewModel.adjustProductPriceStep(p, dir) }
                )

                AppTab.GALLERY -> GalleryScreen(
                    uiState = uiState,
                    onSelectCategory = { viewModel.selectGalleryCategory(it) },
                    onPhotoClick = { viewModel.openGalleryPhoto(it) },
                    onViewRelatedCategory = { viewModel.openCatalogForCategory(it) },
                    onOpenThaiGlassRate = { viewModel.openThaiGlassRateCalculator() }
                )

                AppTab.CALCULATOR -> CalculatorScreen(
                    uiState = uiState,
                    onSelectMode = { viewModel.selectCalculatorMode(it) },
                    onSelectShape = { viewModel.updateCalcShape(it) },
                    onSelectGrade = { viewModel.updateCalcGrade(it) },
                    onUpdateSsField = { a, b, t, l, q, r, ft ->
                        viewModel.updateCalcField(a, b, t, l, q, r, ft)
                    },
                    onAddSsToQuote = { viewModel.addCalculationToQuote() },
                    onSelectGlassPreset = { viewModel.selectThaiGlassPreset(it) },
                    onUpdateGlassField = { w, h, q, gr, fr, fit ->
                        viewModel.updateThaiGlassField(w, h, q, gr, fr, fit)
                    },
                    onAddGlassToQuote = { viewModel.addThaiGlassCalculationToQuote() }
                )

                AppTab.QUOTE -> QuoteScreen(
                    uiState = uiState,
                    onUpdateQty = { item, delta -> viewModel.updateCartQuantity(item, delta) },
                    onRemoveItem = { viewModel.removeCartItem(it) },
                    onClearCart = { viewModel.clearCart() },
                    onBrowseCatalog = { viewModel.selectTab(AppTab.CATALOG) },
                    buildShareText = { viewModel.buildShareableQuoteText(it) }
                )
            }
        }
    }

    // Product Detail Modal Sheet
    uiState.selectedProduct?.let { product ->
        ProductDetailSheet(
            product = product,
            isAdminMode = uiState.isAdminMode,
            onDismiss = { viewModel.closeProductDetail() },
            onToggleFavorite = { viewModel.toggleFavorite(product) },
            onAddToQuote = { qty -> viewModel.addProductToQuote(product, qty) },
            onOpenCalculator = { viewModel.sendProductToCalculator(product) },
            onUpdateRate = { price, stock -> viewModel.updateProductRate(product, price, stock) },
            onRequestAdminUnlock = { viewModel.onAdminButtonClick() },
            onDeleteCustom = { viewModel.deleteCustomProduct(product) }
        )
    }

    // Admin PIN Login Dialog
    if (uiState.showAdminLoginDialog) {
        AdminPinLoginDialog(
            errorText = uiState.adminPinError,
            onDismiss = { viewModel.dismissAdminLogin() },
            onUnlock = { pin -> viewModel.tryUnlockAdmin(pin) }
        )
    }

    // Admin Bulk Price & Settings Panel
    if (uiState.showAdminPanelDialog) {
        AdminPanelDialog(
            onDismiss = { viewModel.dismissAdminPanel() },
            onBulkAdjust = { catId, isPct, delta ->
                viewModel.bulkAdjustPrices(catId, isPct, delta)
            },
            onChangePin = { oldPin, newPin -> viewModel.changeAdminPin(oldPin, newPin) },
            onLockAdmin = { viewModel.lockAdmin() }
        )
    }

    // Full-screen zoomable Gallery Lightbox
    uiState.activeGalleryPhoto?.let { photo ->
        FullscreenPhotoLightbox(
            photo = photo,
            onDismiss = { viewModel.closeGalleryPhoto() },
            onViewRelatedCategory = { catId -> viewModel.openCatalogForCategory(catId) }
        )
    }

    // Add Custom Material Dialog
    if (uiState.showAddCustomDialog) {
        AddCustomMaterialDialog(
            onDismiss = { viewModel.setShowAddCustomDialog(false) },
            onAdd = { name, cat, grade, spec, unit, wt, price, addToQuote ->
                viewModel.addCustomProduct(name, cat, grade, spec, unit, wt, price, addToQuote)
            }
        )
    }
}
