package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.DoorSliding
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Fence
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.HorizontalRule
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Plumbing
import androidx.compose.material.icons.outlined.ViewColumn
import androidx.compose.material.icons.outlined.Window
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.SsCategory
import com.example.data.SsGrade
import com.example.data.SsProductEntity
import com.example.ui.theme.CobaltSteel
import com.example.ui.theme.CobaltSteelSoft
import com.example.ui.theme.EmeraldStock
import com.example.ui.theme.EmeraldStockSoft
import com.example.ui.theme.LowStockAmber
import com.example.ui.theme.LowStockSoft
import com.example.ui.theme.SafetyAmber
import com.example.ui.theme.SafetyAmberSoft
import com.example.ui.theme.SpaceGrotesk
import java.text.NumberFormat
import java.util.Locale

data class ShopContact(
    val nameBn: String,
    val phone: String,
    val roleBn: String
)

object MdewContacts {
    val all = listOf(
        ShopContact("ফারুক", "01627016260", "অর্ডার ও সরবরাহ"),
        ShopContact("হাসান", "01967275389", "রেট ও ডিজাইন পরামর্শ")
    )

    fun dial(context: Context, phone: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
            context.startActivity(intent)
        }
    }

    fun openWhatsApp(context: Context, phone: String, message: String = "আসসালামু আলাইকুম, mdew অ্যাপ থেকে এস এস / থাই গ্লাস সম্পর্কে জানতে চাই।") {
        val bdPhone = if (phone.startsWith("0")) "88$phone" else phone
        val encoded = Uri.encode(message)
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$bdPhone?text=$encoded"))
            context.startActivity(intent)
        }.onFailure {
            dial(context, phone)
        }
    }
}

@Composable
fun ContactSupportCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "সরাসরি যোগাযোগ ও অর্ডার",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EmeraldStockSoft
                ) {
                    Text(
                        text = "কল / হোয়াটসঅ্যাপ",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldStock,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            MdewContacts.all.forEach { contact ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = contact.nameBn,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = contact.phone,
                                fontFamily = SpaceGrotesk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = contact.roleBn,
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                onClick = { MdewContacts.openWhatsApp(context, contact.phone) },
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldStockSoft,
                                modifier = Modifier.testTag("whatsapp_${contact.phone}")
                            ) {
                                Box(
                                    modifier = Modifier.size(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Chat,
                                        contentDescription = "${contact.nameBn} হোয়াটসঅ্যাপ",
                                        tint = EmeraldStock,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = { MdewContacts.dial(context, contact.phone) },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("call_${contact.phone}")
                            ) {
                                Box(
                                    modifier = Modifier.size(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = "${contact.nameBn} কল করুন",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickContactChipsRow(
    message: String = "আসসালামু আলাইকুম, mdew অ্যাপ থেকে অর্ডার করতে চাই।",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MdewContacts.all.forEach { contact ->
            Surface(
                onClick = { MdewContacts.dial(context, contact.phone) },
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(1f)
                    .testTag("quick_call_${contact.phone}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = null,
                        tint = EmeraldStock,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = contact.nameBn,
                            style = MaterialTheme.typography.titleSmall,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                        Text(
                            text = contact.phone,
                            fontFamily = SpaceGrotesk,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

fun productImageRes(imageKey: String): Int = when (imageKey) {
    "pipes" -> R.drawable.img_ss_pipes
    "sheets" -> R.drawable.img_ss_sheets
    "fittings" -> R.drawable.img_ss_fittings
    "thai_glass_sliding" -> R.drawable.img_thai_glass_sliding
    "thai_glass_partition" -> R.drawable.img_thai_glass_partition
    "thai_glass_types" -> R.drawable.img_thai_glass_types
    "ss_gate_main" -> R.drawable.img_ss_gate_main
    "ss_gate_balcony" -> R.drawable.img_ss_gate_balcony
    "ss_gate_stair" -> R.drawable.img_ss_gate_stair
    "aluminium" -> R.drawable.img_aluminium_sections
    "ss_locks" -> R.drawable.img_ss_locks_handles
    "ss_fasteners" -> R.drawable.img_ss_fasteners
    "ss_kitchen_hw" -> R.drawable.img_ss_kitchen_hardware
    "ss_wheels" -> R.drawable.img_ss_wheels_gate_hw
    else -> R.drawable.img_ss_pipes
}

fun categoryIcon(category: SsCategory): ImageVector = when (category) {
    SsCategory.PIPES -> Icons.Outlined.Plumbing
    SsCategory.SHEETS -> Icons.Outlined.Layers
    SsCategory.RODS -> Icons.Outlined.HorizontalRule
    SsCategory.SS_GATES -> Icons.Outlined.Fence
    SsCategory.RAILINGS -> Icons.Outlined.Architecture
    SsCategory.THAI_GLASS -> Icons.Outlined.Window
    SsCategory.ALUMINIUM -> Icons.Outlined.ViewColumn
    SsCategory.HARDWARE -> Icons.Outlined.Build
    SsCategory.FITTINGS -> Icons.Outlined.GridView
    SsCategory.ACCESSORIES -> Icons.Outlined.DoorSliding
}

fun formatBdt(amount: Int): String {
    val nf = NumberFormat.getNumberInstance(Locale.US)
    return "৳${nf.format(amount)}"
}

fun formatWeight(kg: Double): String = "%.2f কেজি".format(kg)

@Composable
fun MdewWordmark(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "M",
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(SafetyAmber)
                )
            }
        }
        Column {
            Text(
                text = "mdew",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "SS • গ্লাস • এলুমিনিয়াম",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun GradePill(grade: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when {
        grade.contains("316") -> Color(0xFF1E293B) to Color(0xFFF8FAFC)
        grade.contains("304") -> CobaltSteelSoft to CobaltSteel
        grade.contains("Glass", ignoreCase = true) -> Color(0xFFDBEAFE) to Color(0xFF1D4ED8)
        grade.contains("AL", ignoreCase = true) -> SafetyAmberSoft to Color(0xFF92400E)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = grade,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}

@Composable
fun StockPill(stockStatus: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when {
        stockStatus.contains("সীমিত") -> LowStockSoft to LowStockAmber
        stockStatus.contains("অর্ডার") -> CobaltSteelSoft to CobaltSteel
        else -> EmeraldStockSoft to EmeraldStock
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = stockStatus,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            maxLines = 1
        )
    }
}

@Composable
fun SsProductCard(
    product: SsProductEntity,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier,
    isAdminMode: Boolean = false,
    onAdminPriceStep: ((Int) -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Image(
                    painter = painterResource(id = productImageRes(product.imageKey)),
                    contentDescription = product.nameBn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                GradePill(
                    grade = product.grade,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = product.nameBn,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("fav_btn_${product.id}")
                    ) {
                        Icon(
                            imageVector = if (product.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "পছন্দে যোগ বা বাদ দিন",
                            tint = if (product.isFavorite) SafetyAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = "${product.sizeSpec} • ${product.finish}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StockPill(stockStatus = product.stockStatus)
                    Text(
                        text = "• ${product.unit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatBdt(product.priceBdt),
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Surface(
                        onClick = onQuickAdd,
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("quick_add_${product.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "তালিকায় যোগ করুন",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "যোগ",
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }

                if (isAdminMode && onAdminPriceStep != null) {
                    val step = when {
                        product.priceBdt >= 5000 -> 100
                        product.priceBdt >= 500 -> 50
                        else -> 10
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { onAdminPriceStep(-1) },
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFEE2E2),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_minus_${product.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Remove,
                                    contentDescription = "দাম কমান",
                                    tint = Color(0xFFB91C1C),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "৳$step",
                                    fontFamily = SpaceGrotesk,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color(0xFFB91C1C)
                                )
                            }
                        }
                        Surface(
                            onClick = { onAdminPriceStep(+1) },
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldStockSoft,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_plus_${product.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "দাম বাড়ান",
                                    tint = EmeraldStock,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "৳$step",
                                    fontFamily = SpaceGrotesk,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = EmeraldStock
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditRateDialog(
    product: SsProductEntity,
    onDismiss: () -> Unit,
    onSave: (Int, String) -> Unit
) {
    var priceText by remember(product.id) { mutableStateOf(product.priceBdt.toString()) }
    var stockStatus by remember(product.id) { mutableStateOf(product.stockStatus) }
    val options = listOf("স্টকে আছে", "সীমিত স্টক", "অর্ডার ভিত্তিক")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "রেট / দাম পরিবর্তন করুন",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "${product.nameBn} (${product.unit})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { input -> priceText = input.filter { it.isDigit() } },
                    label = { Text("নতুন রেট (৳ / ${product.unit})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_rate_input")
                )
                Text(
                    text = "স্টকের অবস্থা",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    options.forEach { opt ->
                        FilterChip(
                            selected = stockStatus == opt,
                            onClick = { stockStatus = opt },
                            label = {
                                Text(
                                    text = opt,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val newPrice = priceText.toIntOrNull() ?: product.priceBdt
                    onSave(newPrice, stockStatus)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                modifier = Modifier.testTag("save_rate_button")
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCustomMaterialDialog(
    onDismiss: () -> Unit,
    onAdd: (String, SsCategory, SsGrade, String, String, Double, Int, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(SsCategory.THAI_GLASS) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var grade by remember { mutableStateOf(SsGrade.SS_304) }
    var sizeSpec by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("বর্গফুট") }
    var weight by remember { mutableStateOf("0") }
    var price by remember { mutableStateOf("") }
    var addToQuote by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "নতুন মাল / রেট যোগ করুন",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("মালের নাম (যেমন: ৫মিমি থাই গ্লাস)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_name_input")
                )

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = category.labelBn,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("ক্যাটাগরি") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                        },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        SsCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.labelBn) },
                                onClick = {
                                    category = cat
                                    unit = when (cat) {
                                        SsCategory.THAI_GLASS, SsCategory.SS_GATES -> "বর্গফুট"
                                        SsCategory.ALUMINIUM -> "কেজি"
                                        SsCategory.SHEETS -> "শিট"
                                        else -> "পিস"
                                    }
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                if (category != SsCategory.THAI_GLASS && category != SsCategory.ALUMINIUM) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SsGrade.entries.forEach { g ->
                            FilterChip(
                                selected = grade == g,
                                onClick = { grade = g },
                                label = { Text(g.code, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = sizeSpec,
                    onValueChange = { sizeSpec = it },
                    label = { Text("সাইজ / থিকনেস (যেমন: 5mm Blue)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("একক") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { input -> weight = input.filter { it.isDigit() || it == '.' } },
                        label = { Text("ওজন (কেজি)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = price,
                    onValueChange = { input -> price = input.filter { it.isDigit() } },
                    label = { Text("দাম / রেট (৳ প্রতি একক)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_price_input")
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { addToQuote = !addToQuote }
                ) {
                    Checkbox(checked = addToQuote, onCheckedChange = { addToQuote = it })
                    Text("সরাসরি তালিকায়ও যোগ করুন", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(
                            name,
                            category,
                            grade,
                            sizeSpec,
                            unit,
                            weight.toDoubleOrNull() ?: 0.0,
                            price.toIntOrNull() ?: 0,
                            addToQuote
                        )
                    }
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                modifier = Modifier.testTag("custom_save_btn")
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}
