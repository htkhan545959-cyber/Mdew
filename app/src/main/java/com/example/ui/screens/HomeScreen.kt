package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Window
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GalleryCategory
import com.example.data.GalleryPhotoItem
import com.example.data.SsCategory
import com.example.data.SsProductEntity
import com.example.ui.components.ContactSupportCard
import com.example.ui.components.MdewWordmark
import com.example.ui.components.SsProductCard
import com.example.ui.components.categoryIcon
import com.example.ui.components.productImageRes
import com.example.ui.theme.SafetyAmber
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.SteelInk
import com.example.viewmodel.MdewUiState

@Composable
fun HomeScreen(
    uiState: MdewUiState,
    onSearchClick: () -> Unit,
    onCategoryClick: (String?) -> Unit,
    onGradeClick: (String?) -> Unit,
    onOpenGallery: (GalleryCategory) -> Unit,
    onGalleryPhotoClick: (GalleryPhotoItem) -> Unit,
    onOpenWeightCalculator: () -> Unit,
    onOpenThaiGlassCalculator: () -> Unit,
    onProductClick: (SsProductEntity) -> Unit,
    onToggleFavorite: (SsProductEntity) -> Unit,
    onQuickAdd: (SsProductEntity) -> Unit,
    onAdminButtonClick: () -> Unit,
    onLockAdmin: () -> Unit,
    onAdminPriceStep: (SsProductEntity, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top Brand Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MdewWordmark()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.testTag("home_search_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "খুঁজুন",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(
                        onClick = onAdminButtonClick,
                        modifier = Modifier.testTag("home_admin_btn")
                    ) {
                        Icon(
                            imageVector = if (uiState.isAdminMode) Icons.Filled.AdminPanelSettings else Icons.Outlined.AdminPanelSettings,
                            contentDescription = "এডমিন মোড",
                            tint = if (uiState.isAdminMode) SafetyAmber else MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Surface(
                        onClick = { onOpenGallery(GalleryCategory.ALL) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoLibrary,
                                contentDescription = "গ্যালারি",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "ছবি",
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        if (uiState.isAdminMode) {
            item {
                AdminModeBanner(
                    onOpenPanel = onAdminButtonClick,
                    onLockAdmin = onLockAdmin,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Photographic Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(216.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(SteelInk)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_steel),
                    contentDescription = "স্টেইনলেস স্টিলের গুদাম ব্যানার",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xEE101824),
                                    Color(0xCC18222F),
                                    Color(0x4418222F)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SafetyAmber.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, SafetyAmber.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = "SS 201/304/316 • THAI GLASS • ALUMINIUM",
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color(0xFFFDE68A),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "সকল ধরনের এস এস, থাই গ্লাস\nও এলুমিনিয়াম এক ঠিকানায়",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            lineHeight = 28.sp
                        )
                        Text(
                            text = "গেইটের ছবি, গ্লাস ডিজাইন, লাইভ ওজন ও নিজের রেট বসানোর হিসাব।",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD5DCE4),
                            maxLines = 2
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenThaiGlassCalculator,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SafetyAmber,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("hero_thai_rate_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Window,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("গ্লাস রেট বসান", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onOpenWeightCalculator,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("hero_weight_calc_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Calculate,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ওজন হিসাব", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Quick Stats Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    value = "${uiState.allProducts.size}+",
                    label = "মালের আইটেম",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = "${uiState.galleryPhotos.size}",
                    label = "গেইট ও গ্লাস ছবি",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = "${SsCategory.entries.size}",
                    label = "ক্যাটাগরি",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Contact & Order Card (Faruk & Hasan)
        item {
            ContactSupportCard(
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Categories Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "মালের ধরন",
                    actionLabel = "সব দেখুন",
                    onAction = { onCategoryClick(null) }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(SsCategory.entries) { category ->
                        val count = uiState.categoryCounts[category.id] ?: 0
                        Surface(
                            onClick = { onCategoryClick(category.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .width(114.dp)
                                .testTag("home_cat_${category.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (category == SsCategory.THAI_GLASS || category == SsCategory.SS_GATES || category == SsCategory.HARDWARE)
                                        MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = categoryIcon(category),
                                            contentDescription = category.labelBn,
                                            tint = if (category == SsCategory.THAI_GLASS || category == SsCategory.SS_GATES || category == SsCategory.HARDWARE)
                                                MaterialTheme.colorScheme.secondary
                                            else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = category.labelBn,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$count আইটেম",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Thai Glass & SS Gate Photo Gallery Highlight Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "গেইট, থাই গ্লাস ও হার্ডওয়্যার ছবি",
                    actionLabel = "সব ছবি",
                    onAction = { onOpenGallery(GalleryCategory.ALL) }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.galleryPhotos, key = { it.id }) { photo ->
                        Surface(
                            onClick = { onGalleryPhotoClick(photo) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .width(232.dp)
                                .testTag("home_photo_${photo.id}")
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(138.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = productImageRes(photo.imageKey)),
                                        contentDescription = photo.titleBn,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = SteelInk.copy(alpha = 0.85f),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            text = photo.specBadge,
                                            fontFamily = SpaceGrotesk,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = photo.titleBn,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = photo.priceHintBn,
                                        fontFamily = SpaceGrotesk,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Grade / Material Filter Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "গ্রেড ও ম্যাটেরিয়াল অনুযায়ী বাছাই",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                val quickGrades = listOf(
                    "SS 304" to "বেস্ট কোয়ালিটি",
                    "SS 201" to "সাশ্রয়ী রেট",
                    "SS 316" to "মেরিন গ্রেড",
                    "Glass" to "থাই গ্লাস",
                    "AL 6063" to "এলুমিনিয়াম"
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickGrades) { (code, sub) ->
                        Surface(
                            onClick = { onGradeClick(code) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = if (code == "Glass") "THAI GLASS" else code,
                                    fontFamily = SpaceGrotesk,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Popular Materials
        item {
            SectionHeader(
                title = "জনপ্রিয় মাল ও বর্তমান রেট",
                actionLabel = "ক্যাটালগ",
                onAction = { onCategoryClick(null) }
            )
        }

        items(uiState.popularProducts.take(6), key = { "pop_${it.id}" }) { product ->
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SsProductCard(
                    product = product,
                    onClick = { onProductClick(product) },
                    onToggleFavorite = { onToggleFavorite(product) },
                    onQuickAdd = { onQuickAdd(product) },
                    isAdminMode = uiState.isAdminMode,
                    onAdminPriceStep = { dir -> onAdminPriceStep(product, dir) }
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Surface(
            onClick = onAction,
            color = Color.Transparent,
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
