package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.security.MessageDigest
import com.example.data.CalculatorShape
import com.example.data.CartItemEntity
import com.example.data.GalleryCategory
import com.example.data.GalleryPhotoItem
import com.example.data.MdewDatabase
import com.example.data.MdewRepository
import com.example.data.SsCatalogSeed
import com.example.data.SsCategory
import com.example.data.SsGrade
import com.example.data.SsProductEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.max

enum class AppTab(val route: String) {
    HOME("home"),
    CATALOG("catalog"),
    GALLERY("gallery"),
    CALCULATOR("calculator"),
    QUOTE("quote")
}

enum class SortOption(val labelBn: String) {
    POPULAR("জনপ্রিয়"),
    PRICE_LOW("কম দাম"),
    PRICE_HIGH("বেশি দাম")
}

data class CalculatorState(
    val shape: CalculatorShape = CalculatorShape.ROUND_PIPE,
    val grade: SsGrade = SsGrade.SS_304,
    val dimensionA: String = "25.4",
    val dimensionB: String = "1.2",
    val thicknessMm: String = "1.2",
    val lengthValue: String = "20",
    val useFeet: Boolean = true,
    val quantity: String = "1",
    val ratePerKg: String = "370",
    val presetLabel: String? = null
) {
    val unitWeightKg: Double
        get() {
            val a = dimensionA.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val b = dimensionB.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val t = thicknessMm.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val rawLen = lengthValue.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val lenMeters = if (useFeet) rawLen * 0.3048 else rawLen
            val density = grade.densityGcm3

            return when (shape) {
                CalculatorShape.ROUND_PIPE -> {
                    if (a <= 0.0 || b <= 0.0 || b * 2 >= a) 0.0
                    else PI * (a - b) * b * lenMeters * density / 1000.0
                }
                CalculatorShape.SQUARE_PIPE -> {
                    if (a <= 0.0 || b <= 0.0 || b * 2 >= a) 0.0
                    else 4.0 * (a - b) * b * lenMeters * density / 1000.0
                }
                CalculatorShape.SHEET -> {
                    val widthM = if (useFeet) a * 0.3048 else a
                    val lengthM = if (useFeet) b * 0.3048 else b
                    if (widthM <= 0.0 || lengthM <= 0.0 || t <= 0.0) 0.0
                    else widthM * lengthM * t * density
                }
                CalculatorShape.SOLID_ROD -> {
                    if (a <= 0.0 || lenMeters <= 0.0) 0.0
                    else (PI * a * a / 4.0) * lenMeters * density / 1000.0
                }
            }
        }

    val qtyInt: Int get() = max(1, quantity.toIntOrNull() ?: 1)
    val totalWeightKg: Double get() = unitWeightKg * qtyInt
    val unitPriceBdt: Int
        get() = (unitWeightKg * (ratePerKg.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0)).toInt()
    val totalPriceBdt: Int
        get() = (totalWeightKg * (ratePerKg.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0)).toInt()
}

enum class CalculatorMode(val labelBn: String) {
    SS_WEIGHT("এস এস ওজন"),
    THAI_GLASS_RATE("থাই গ্লাস রেট")
}

data class ThaiGlassPreset(
    val labelBn: String,
    val thicknessSpec: String,
    val defaultGlassRate: String,
    val defaultFrameRate: String
)

val DefaultThaiGlassPresets = listOf(
    ThaiGlassPreset("ব্লু রিফ্লেক্টিভ ৫মিমি", "5mm Blue Reflective", "190", "390"),
    ThaiGlassPreset("ক্লিয়ার গ্লাস ৫মিমি", "5mm Clear", "110", "380"),
    ThaiGlassPreset("ফ্রস্টেড গ্লাস ৫মিমি", "5mm Frosted", "165", "380"),
    ThaiGlassPreset("স্মোকড ব্রোঞ্জ ৬মিমি", "6mm Bronze Tinted", "210", "410"),
    ThaiGlassPreset("টেম্পার্ড ১০মিমি", "10mm Tempered", "380", "310")
)

data class ThaiGlassCalcState(
    val selectedPresetIndex: Int = 0,
    val widthFt: String = "5",
    val heightFt: String = "4",
    val quantity: String = "1",
    val glassRatePerSqft: String = "190",
    val frameRatePerSqft: String = "390",
    val fittingChargeBdt: String = "0"
) {
    val qtyInt: Int get() = max(1, quantity.toIntOrNull() ?: 1)
    val unitSqft: Double
        get() = (widthFt.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0) *
            (heightFt.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0)
    val totalSqft: Double get() = unitSqft * qtyInt
    val glassCostBdt: Int
        get() = (totalSqft * (glassRatePerSqft.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0)).toInt()
    val frameCostBdt: Int
        get() = (totalSqft * (frameRatePerSqft.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0)).toInt()
    val fittingCostBdt: Int
        get() = fittingChargeBdt.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val totalPriceBdt: Int get() = glassCostBdt + frameCostBdt + fittingCostBdt
    val unitPriceBdt: Int get() = if (qtyInt > 0) totalPriceBdt / qtyInt else totalPriceBdt
    val activePreset: ThaiGlassPreset
        get() = DefaultThaiGlassPresets.getOrElse(selectedPresetIndex) { DefaultThaiGlassPresets.first() }
}

data class CatalogFilterState(
    val searchQuery: String = "",
    val selectedCategoryId: String? = null,
    val selectedGrade: String? = null,
    val favoritesOnly: Boolean = false,
    val sortOption: SortOption = SortOption.POPULAR
)

data class MdewUiState(
    val currentTab: AppTab = AppTab.HOME,
    val allProducts: List<SsProductEntity> = emptyList(),
    val filteredProducts: List<SsProductEntity> = emptyList(),
    val popularProducts: List<SsProductEntity> = emptyList(),
    val galleryPhotos: List<GalleryPhotoItem> = SsCatalogSeed.galleryPhotos(),
    val selectedGalleryCategory: GalleryCategory = GalleryCategory.ALL,
    val activeGalleryPhoto: GalleryPhotoItem? = null,
    val cartItems: List<CartItemEntity> = emptyList(),
    val filter: CatalogFilterState = CatalogFilterState(),
    val calculatorMode: CalculatorMode = CalculatorMode.SS_WEIGHT,
    val calculator: CalculatorState = CalculatorState(),
    val thaiGlassCalc: ThaiGlassCalcState = ThaiGlassCalcState(),
    val selectedProduct: SsProductEntity? = null,
    val showAddCustomDialog: Boolean = false,
    val isAdminMode: Boolean = false,
    val showAdminLoginDialog: Boolean = false,
    val showAdminPanelDialog: Boolean = false,
    val adminPinError: String? = null
) {
    val cartTotalCount: Int get() = cartItems.sumOf { it.quantity }
    val cartTotalWeightKg: Double get() = cartItems.sumOf { it.unitWeightKg * it.quantity }
    val cartTotalPriceBdt: Int get() = cartItems.sumOf { it.unitPriceBdt * it.quantity }
    val categoryCounts: Map<String, Int>
        get() = allProducts.groupingBy { it.categoryId }.eachCount()
    val filteredGalleryPhotos: List<GalleryPhotoItem>
        get() = if (selectedGalleryCategory == GalleryCategory.ALL) galleryPhotos
        else galleryPhotos.filter { it.category == selectedGalleryCategory }
}

class MdewViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MdewRepository(MdewDatabase.getInstance(application))

    private val adminPrefs = application.getSharedPreferences("mdew_admin_prefs", Context.MODE_PRIVATE)

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    private val _filter = MutableStateFlow(CatalogFilterState())
    private val _calculatorMode = MutableStateFlow(CalculatorMode.SS_WEIGHT)
    private val _calculator = MutableStateFlow(CalculatorState())
    private val _thaiGlassCalc = MutableStateFlow(ThaiGlassCalcState())
    private val _selectedProduct = MutableStateFlow<SsProductEntity?>(null)
    private val _showAddCustomDialog = MutableStateFlow(false)
    private val _galleryCategory = MutableStateFlow(GalleryCategory.ALL)
    private val _activeGalleryPhoto = MutableStateFlow<GalleryPhotoItem?>(null)
    private val _isAdminMode = MutableStateFlow(false)
    private val _showAdminLogin = MutableStateFlow(false)
    private val _showAdminPanel = MutableStateFlow(false)
    private val _adminPinError = MutableStateFlow<String?>(null)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private data class AdminUiState(
        val isAdmin: Boolean,
        val showLogin: Boolean,
        val showPanel: Boolean,
        val pinError: String?
    )

    private data class OverlayState(
        val selectedProduct: SsProductEntity?,
        val showAddCustom: Boolean,
        val galleryCategory: GalleryCategory,
        val activeGalleryPhoto: GalleryPhotoItem?,
        val calcMode: CalculatorMode,
        val thaiGlass: ThaiGlassCalcState,
        val admin: AdminUiState
    )

    val uiState: StateFlow<MdewUiState> = combine(
        _currentTab,
        repository.products,
        repository.cartItems,
        _filter,
        _calculator
    ) { tab, products, cart, filter, calc ->
        val filtered = applyFilter(products, filter)
        val popular = products.filter { it.isPopular }.ifEmpty { products.take(6) }
        MdewUiState(
            currentTab = tab,
            allProducts = products,
            filteredProducts = filtered,
            popularProducts = popular,
            cartItems = cart,
            filter = filter,
            calculator = calc
        )
    }.combine(
        combine(
            combine(_selectedProduct, _showAddCustomDialog) { sel, show -> sel to show },
            combine(_galleryCategory, _activeGalleryPhoto) { gCat, gPhoto -> gCat to gPhoto },
            combine(_calculatorMode, _thaiGlassCalc) { mode, tg -> mode to tg },
            combine(_isAdminMode, _showAdminLogin, _showAdminPanel, _adminPinError) { a, l, p, e ->
                AdminUiState(a, l, p, e)
            }
        ) { (sel, showAdd), (gCat, gPhoto), (mode, tg), admin ->
            OverlayState(sel, showAdd, gCat, gPhoto, mode, tg, admin)
        }
    ) { base, overlay ->
        val refreshedSelected = overlay.selectedProduct?.let { cur ->
            base.allProducts.firstOrNull { it.id == cur.id } ?: cur
        }
        base.copy(
            selectedProduct = refreshedSelected,
            showAddCustomDialog = overlay.showAddCustom,
            selectedGalleryCategory = overlay.galleryCategory,
            activeGalleryPhoto = overlay.activeGalleryPhoto,
            calculatorMode = overlay.calcMode,
            thaiGlassCalc = overlay.thaiGlass,
            isAdminMode = overlay.admin.isAdmin,
            showAdminLoginDialog = overlay.admin.showLogin,
            showAdminPanelDialog = overlay.admin.showPanel,
            adminPinError = overlay.admin.pinError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MdewUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private fun applyFilter(
        products: List<SsProductEntity>,
        filter: CatalogFilterState
    ): List<SsProductEntity> {
        val q = filter.searchQuery.trim().lowercase()
        val matched = products.filter { p ->
            val catOk = filter.selectedCategoryId == null || p.categoryId == filter.selectedCategoryId
            val gradeOk = filter.selectedGrade == null || p.grade.equals(filter.selectedGrade, ignoreCase = true) ||
                (filter.selectedGrade == "Glass" && p.grade.contains("Glass", ignoreCase = true))
            val favOk = !filter.favoritesOnly || p.isFavorite
            val searchOk = q.isEmpty() ||
                p.nameBn.lowercase().contains(q) ||
                p.nameEn.lowercase().contains(q) ||
                p.grade.lowercase().contains(q) ||
                p.sizeSpec.lowercase().contains(q) ||
                p.finish.lowercase().contains(q) ||
                SsCategory.fromId(p.categoryId).labelBn.lowercase().contains(q)
            catOk && gradeOk && favOk && searchOk
        }
        return when (filter.sortOption) {
            SortOption.POPULAR -> matched.sortedWith(
                compareByDescending<SsProductEntity> { it.isCustom }
                    .thenByDescending { it.isPopular }
                    .thenBy { it.id }
            )
            SortOption.PRICE_LOW -> matched.sortedBy { it.priceBdt }
            SortOption.PRICE_HIGH -> matched.sortedByDescending { it.priceBdt }
        }
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun openCatalogForCategory(categoryId: String?) {
        _filter.update {
            it.copy(selectedCategoryId = categoryId, selectedGrade = null, favoritesOnly = false)
        }
        _currentTab.value = AppTab.CATALOG
    }

    fun openCatalogForGrade(grade: String?) {
        _filter.update {
            it.copy(selectedGrade = grade, selectedCategoryId = null, favoritesOnly = false)
        }
        _currentTab.value = AppTab.CATALOG
    }

    fun openGalleryForCategory(category: GalleryCategory) {
        _galleryCategory.value = category
        _currentTab.value = AppTab.GALLERY
    }

    fun selectGalleryCategory(category: GalleryCategory) {
        _galleryCategory.value = category
    }

    fun openGalleryPhoto(photo: GalleryPhotoItem) {
        _activeGalleryPhoto.value = photo
    }

    fun closeGalleryPhoto() {
        _activeGalleryPhoto.value = null
    }

    fun updateSearch(query: String) {
        _filter.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(categoryId: String?) {
        _filter.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun selectGrade(grade: String?) {
        _filter.update { it.copy(selectedGrade = grade) }
    }

    fun toggleFavoritesOnly() {
        _filter.update { it.copy(favoritesOnly = !it.favoritesOnly) }
    }

    fun selectSort(sortOption: SortOption) {
        _filter.update { it.copy(sortOption = sortOption) }
    }

    fun resetFilters() {
        _filter.value = CatalogFilterState()
    }

    fun openProductDetail(product: SsProductEntity) {
        _selectedProduct.value = product
    }

    fun closeProductDetail() {
        _selectedProduct.value = null
    }

    fun setShowAddCustomDialog(show: Boolean) {
        _showAddCustomDialog.value = show
    }

    fun toggleFavorite(product: SsProductEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(product)
        }
    }

    fun updateProductRate(product: SsProductEntity, newPriceBdt: Int, stockStatus: String) {
        if (!_isAdminMode.value) {
            _showAdminLogin.value = true
            return
        }
        viewModelScope.launch {
            repository.updateProductRate(product.id, newPriceBdt, stockStatus)
            _messages.tryEmit("“${product.nameBn}” এর নতুন রেট ৳$newPriceBdt সেভ হয়েছে")
        }
    }

    fun onAdminButtonClick() {
        if (_isAdminMode.value) {
            _showAdminPanel.value = true
        } else {
            _adminPinError.value = null
            _showAdminLogin.value = true
        }
    }

    fun dismissAdminLogin() {
        _showAdminLogin.value = false
        _adminPinError.value = null
    }

    fun openAdminPanel() {
        if (_isAdminMode.value) _showAdminPanel.value = true
        else _showAdminLogin.value = true
    }

    fun dismissAdminPanel() {
        _showAdminPanel.value = false
    }

    fun tryUnlockAdmin(pin: String) {
        val savedHash = adminPrefs.getString("pin_hash", null) ?: sha256("1234")
        if (sha256(pin) == savedHash) {
            _isAdminMode.value = true
            _showAdminLogin.value = false
            _adminPinError.value = null
            _messages.tryEmit("এডমিন মোড চালু হয়েছে — এখন দাম বাড়াতে বা কমাতে পারবেন")
        } else {
            _adminPinError.value = "পিন সঠিক নয়! আবার চেষ্টা করুন।"
        }
    }

    fun lockAdmin() {
        _isAdminMode.value = false
        _showAdminPanel.value = false
        _messages.tryEmit("এডমিন মোড লক করা হয়েছে")
    }

    fun changeAdminPin(oldPin: String, newPin: String): Boolean {
        val savedHash = adminPrefs.getString("pin_hash", null) ?: sha256("1234")
        if (sha256(oldPin) != savedHash || newPin.length < 4) return false
        adminPrefs.edit().putString("pin_hash", sha256(newPin)).apply()
        _messages.tryEmit("এডমিন পিন সফলভাবে পরিবর্তন হয়েছে")
        return true
    }

    fun adjustProductPriceStep(product: SsProductEntity, direction: Int) {
        if (!_isAdminMode.value) {
            _showAdminLogin.value = true
            return
        }
        val step = when {
            product.priceBdt >= 5000 -> 100
            product.priceBdt >= 500 -> 50
            else -> 10
        }
        val updated = (product.priceBdt + step * direction).coerceAtLeast(1)
        viewModelScope.launch {
            repository.updatePriceOnly(product.id, updated)
        }
    }

    fun bulkAdjustPrices(categoryId: String?, isPercent: Boolean, delta: Double) {
        if (!_isAdminMode.value) return
        viewModelScope.launch {
            val count = repository.bulkAdjustPrices(categoryId, isPercent, delta)
            val action = if (delta >= 0) "বাড়ানো" else "কমানো"
            val unitText = if (isPercent) "${kotlin.math.abs(delta)}%" else "৳${kotlin.math.abs(delta).toInt()}"
            _messages.tryEmit("$count টি মালের দাম $unitText $action হয়েছে")
        }
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun addProductToQuote(product: SsProductEntity, quantity: Int = 1) {
        viewModelScope.launch {
            repository.addProductToQuote(product, quantity)
            _messages.tryEmit("“${product.nameBn}” তালিকায় যোগ হয়েছে")
        }
    }

    fun addCustomProduct(
        nameBn: String,
        category: SsCategory,
        grade: SsGrade,
        sizeSpec: String,
        unit: String,
        weightKg: Double,
        priceBdt: Int,
        addToQuoteImmediately: Boolean
    ) {
        val cleanName = nameBn.trim()
        if (cleanName.isEmpty()) return
        val imageKey = when (category) {
            SsCategory.PIPES -> "pipes"
            SsCategory.SHEETS, SsCategory.RODS -> "sheets"
            SsCategory.SS_GATES -> "ss_gate_main"
            SsCategory.THAI_GLASS -> "thai_glass_sliding"
            SsCategory.ALUMINIUM -> "aluminium"
            SsCategory.HARDWARE -> "ss_locks"
            SsCategory.RAILINGS, SsCategory.FITTINGS, SsCategory.ACCESSORIES -> "fittings"
        }
        val gradeLabel = when (category) {
            SsCategory.THAI_GLASS -> "5mm Glass"
            SsCategory.ALUMINIUM -> "AL 6063"
            else -> grade.code
        }
        val entity = SsProductEntity(
            nameBn = cleanName,
            nameEn = "Custom Material",
            categoryId = category.id,
            grade = gradeLabel,
            sizeSpec = sizeSpec.trim().ifEmpty { "কাস্টম সাইজ" },
            thicknessMm = 1.2,
            lengthFt = 20.0,
            finish = "স্ট্যান্ডার্ড",
            unit = unit.trim().ifEmpty { "পিস" },
            weightKg = weightKg.coerceAtLeast(0.0),
            priceBdt = priceBdt.coerceAtLeast(0),
            stockStatus = "স্টকে আছে",
            usageBn = "ব্যবহারকারীর যোগ করা কাস্টম আইটেম।",
            imageKey = imageKey,
            isPopular = false,
            isCustom = true
        )
        viewModelScope.launch {
            repository.addCustomProduct(entity)
            if (addToQuoteImmediately) {
                repository.addCalculatedItemToQuote(
                    nameBn = entity.nameBn,
                    grade = entity.grade,
                    specLine = entity.sizeSpec,
                    unitWeightKg = entity.weightKg,
                    unitPriceBdt = entity.priceBdt,
                    quantity = 1,
                    imageKey = entity.imageKey
                )
            }
            _showAddCustomDialog.value = false
            _messages.tryEmit("নতুন মাল “$cleanName” সংরক্ষিত হয়েছে")
        }
    }

    fun deleteCustomProduct(product: SsProductEntity) {
        if (!product.isCustom) return
        viewModelScope.launch {
            repository.deleteCustomProduct(product.id)
            _selectedProduct.value = null
            _messages.tryEmit("কাস্টম আইটেম মুছে ফেলা হয়েছে")
        }
    }

    fun sendProductToCalculator(product: SsProductEntity) {
        val shape = CalculatorShape.entries.firstOrNull { it.name == product.calcShape }
            ?: CalculatorShape.ROUND_PIPE
        val grade = SsGrade.fromCode(product.grade)
        val defaultRate = when (grade) {
            SsGrade.SS_201 -> "285"
            SsGrade.SS_304 -> "370"
            SsGrade.SS_316 -> "510"
        }
        _calculator.value = when (shape) {
            CalculatorShape.SHEET -> CalculatorState(
                shape = CalculatorShape.SHEET,
                grade = grade,
                dimensionA = "4",
                dimensionB = "8",
                thicknessMm = formatPlain(product.thicknessMm.coerceAtLeast(0.5)),
                lengthValue = "8",
                useFeet = true,
                quantity = "1",
                ratePerKg = defaultRate,
                presetLabel = product.nameBn
            )
            CalculatorShape.SOLID_ROD -> CalculatorState(
                shape = CalculatorShape.SOLID_ROD,
                grade = grade,
                dimensionA = formatPlain(product.calcDimA),
                dimensionB = "0",
                thicknessMm = "0",
                lengthValue = formatPlain(product.lengthFt),
                useFeet = true,
                quantity = "1",
                ratePerKg = defaultRate,
                presetLabel = product.nameBn
            )
            else -> CalculatorState(
                shape = shape,
                grade = grade,
                dimensionA = formatPlain(product.calcDimA),
                dimensionB = formatPlain(product.thicknessMm),
                thicknessMm = formatPlain(product.thicknessMm),
                lengthValue = formatPlain(product.lengthFt),
                useFeet = true,
                quantity = "1",
                ratePerKg = defaultRate,
                presetLabel = product.nameBn
            )
        }
        _selectedProduct.value = null
        if (product.categoryId == SsCategory.THAI_GLASS.id) {
            _thaiGlassCalc.update {
                it.copy(
                    glassRatePerSqft = product.priceBdt.toString(),
                    frameRatePerSqft = if (product.sizeSpec.contains("ফ্রেম")) "390" else "0"
                )
            }
            _calculatorMode.value = CalculatorMode.THAI_GLASS_RATE
        } else {
            _calculatorMode.value = CalculatorMode.SS_WEIGHT
        }
        _currentTab.value = AppTab.CALCULATOR
    }

    fun selectCalculatorMode(mode: CalculatorMode) {
        _calculatorMode.value = mode
    }

    fun openThaiGlassRateCalculator() {
        _calculatorMode.value = CalculatorMode.THAI_GLASS_RATE
        _currentTab.value = AppTab.CALCULATOR
    }

    fun selectThaiGlassPreset(index: Int) {
        val preset = DefaultThaiGlassPresets.getOrElse(index) { return }
        _thaiGlassCalc.update {
            it.copy(
                selectedPresetIndex = index,
                glassRatePerSqft = preset.defaultGlassRate,
                frameRatePerSqft = preset.defaultFrameRate
            )
        }
    }

    fun updateThaiGlassField(
        widthFt: String? = null,
        heightFt: String? = null,
        qty: String? = null,
        glassRate: String? = null,
        frameRate: String? = null,
        fittingCharge: String? = null
    ) {
        _thaiGlassCalc.update { cur ->
            cur.copy(
                widthFt = widthFt?.filterNumeric(true) ?: cur.widthFt,
                heightFt = heightFt?.filterNumeric(true) ?: cur.heightFt,
                quantity = qty?.filterNumeric(false) ?: cur.quantity,
                glassRatePerSqft = glassRate?.filterNumeric(true) ?: cur.glassRatePerSqft,
                frameRatePerSqft = frameRate?.filterNumeric(true) ?: cur.frameRatePerSqft,
                fittingChargeBdt = fittingCharge?.filterNumeric(false) ?: cur.fittingChargeBdt
            )
        }
    }

    fun addThaiGlassCalculationToQuote() {
        val tg = _thaiGlassCalc.value
        if (tg.totalSqft <= 0.0) {
            _messages.tryEmit("সঠিক প্রস্থ ও উচ্চতা (ফুট) দিন")
            return
        }
        val preset = tg.activePreset
        val spec = "${tg.widthFt}×${tg.heightFt}ft • গ্লাস ৳${tg.glassRatePerSqft}/sqft" +
            if ((tg.frameRatePerSqft.toDoubleOrNull() ?: 0.0) > 0) " • ফ্রেম ৳${tg.frameRatePerSqft}/sqft" else ""
        viewModelScope.launch {
            repository.addCalculatedItemToQuote(
                nameBn = "থাই গ্লাস (${preset.labelBn})",
                grade = preset.thicknessSpec,
                specLine = spec,
                unitWeightKg = tg.unitSqft * 0.55,
                unitPriceBdt = tg.unitPriceBdt,
                quantity = tg.qtyInt,
                imageKey = "thai_glass_sliding"
            )
            _messages.tryEmit("থাই গ্লাস হিসাব তালিকায় যোগ হয়েছে")
        }
    }

    fun updateCalcShape(shape: CalculatorShape) {
        _calculator.update { cur ->
            when (shape) {
                CalculatorShape.ROUND_PIPE -> cur.copy(
                    shape = shape, dimensionA = "25.4", dimensionB = "1.2",
                    lengthValue = "20", useFeet = true, presetLabel = null
                )
                CalculatorShape.SQUARE_PIPE -> cur.copy(
                    shape = shape, dimensionA = "25", dimensionB = "1.2",
                    lengthValue = "20", useFeet = true, presetLabel = null
                )
                CalculatorShape.SHEET -> cur.copy(
                    shape = shape, dimensionA = "4", dimensionB = "8",
                    thicknessMm = "1.2", useFeet = true, presetLabel = null
                )
                CalculatorShape.SOLID_ROD -> cur.copy(
                    shape = shape, dimensionA = "12", lengthValue = "12",
                    useFeet = true, presetLabel = null
                )
            }
        }
    }

    fun updateCalcGrade(grade: SsGrade) {
        val suggestedRate = when (grade) {
            SsGrade.SS_201 -> "285"
            SsGrade.SS_304 -> "370"
            SsGrade.SS_316 -> "510"
        }
        _calculator.update { it.copy(grade = grade, ratePerKg = suggestedRate) }
    }

    fun updateCalcField(
        dimA: String? = null,
        dimB: String? = null,
        thickness: String? = null,
        length: String? = null,
        qty: String? = null,
        rate: String? = null,
        useFeet: Boolean? = null
    ) {
        _calculator.update { cur ->
            cur.copy(
                dimensionA = dimA?.filterNumeric(true) ?: cur.dimensionA,
                dimensionB = dimB?.filterNumeric(true) ?: cur.dimensionB,
                thicknessMm = thickness?.filterNumeric(true) ?: cur.thicknessMm,
                lengthValue = length?.filterNumeric(true) ?: cur.lengthValue,
                quantity = qty?.filterNumeric(false) ?: cur.quantity,
                ratePerKg = rate?.filterNumeric(true) ?: cur.ratePerKg,
                useFeet = useFeet ?: cur.useFeet
            )
        }
    }

    fun addCalculationToQuote() {
        val c = _calculator.value
        val weight = c.unitWeightKg
        if (weight <= 0.0) {
            _messages.tryEmit("সঠিক সাইজ ও থিকনেস দিন")
            return
        }
        val unitLabel = if (c.useFeet) "ft" else "m"
        val spec = when (c.shape) {
            CalculatorShape.ROUND_PIPE -> "${c.dimensionA}mm OD × ${c.dimensionB}mm × ${c.lengthValue}$unitLabel"
            CalculatorShape.SQUARE_PIPE -> "${c.dimensionA}×${c.dimensionA}mm × ${c.dimensionB}mm × ${c.lengthValue}$unitLabel"
            CalculatorShape.SHEET -> "${c.dimensionA}$unitLabel × ${c.dimensionB}$unitLabel × ${c.thicknessMm}mm"
            CalculatorShape.SOLID_ROD -> "${c.dimensionA}mm Dia × ${c.lengthValue}$unitLabel"
        }
        val imageKey = if (c.shape == CalculatorShape.SHEET) "sheets" else "pipes"
        val name = c.presetLabel ?: "কাস্টম ${c.shape.labelBn}"
        viewModelScope.launch {
            repository.addCalculatedItemToQuote(
                nameBn = name,
                grade = c.grade.code,
                specLine = spec,
                unitWeightKg = weight,
                unitPriceBdt = c.unitPriceBdt,
                quantity = c.qtyInt,
                imageKey = imageKey
            )
            _messages.tryEmit("ক্যালকুলেশন তালিকায় যোগ হয়েছে")
        }
    }

    fun updateCartQuantity(item: CartItemEntity, delta: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(item, item.quantity + delta)
        }
    }

    fun removeCartItem(itemId: Int) {
        viewModelScope.launch {
            repository.removeCartItem(itemId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
            _messages.tryEmit("তালিকা পরিষ্কার করা হয়েছে")
        }
    }

    fun buildShareableQuoteText(items: List<CartItemEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("mdew — এস এস, থাই গ্লাস ও এলুমিনিয়াম কোটেশন")
        sb.appendLine("─────────────────────────────────")
        items.forEachIndexed { idx, item ->
            val linePrice = item.unitPriceBdt * item.quantity
            val lineWeight = item.unitWeightKg * item.quantity
            sb.appendLine("${idx + 1}. ${item.nameBn} (${item.grade})")
            sb.appendLine("   সাইজ: ${item.specLine}")
            sb.appendLine("   পরিমাণ: ${item.quantity} ${item.unit} | ওজন: ${"%.2f".format(lineWeight)} কেজি | মূল্য: ৳$linePrice")
        }
        sb.appendLine("─────────────────────────────────")
        val totalQty = items.sumOf { it.quantity }
        val totalWt = items.sumOf { it.unitWeightKg * it.quantity }
        val totalAmt = items.sumOf { it.unitPriceBdt * it.quantity }
        sb.appendLine("মোট সংখ্যা: $totalQty")
        sb.appendLine("আনুমানিক মোট ওজন: ${"%.2f".format(totalWt)} কেজি")
        sb.appendLine("আনুমানিক সর্বমোট: ৳$totalAmt")
        sb.appendLine()
        sb.appendLine("যোগাযোগ:")
        sb.appendLine("• ফারুক: 01627016260")
        sb.appendLine("• হাসান: 01967275389")
        sb.append("mdew অ্যাপ থেকে তৈরি কোটেশন")
        return sb.toString()
    }

    private fun String.filterNumeric(allowDot: Boolean): String {
        var dotSeen = false
        return buildString {
            for (ch in this@filterNumeric) {
                if (ch.isDigit()) append(ch)
                else if (allowDot && ch == '.' && !dotSeen) {
                    append(ch)
                    dotSeen = true
                }
            }
        }
    }

    private fun formatPlain(v: Double): String {
        return if (v == v.toLong().toDouble()) v.toLong().toString()
        else "%.2f".format(v).trimEnd('0').trimEnd('.')
    }
}
