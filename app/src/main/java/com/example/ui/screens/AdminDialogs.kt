package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SsCategory
import com.example.ui.theme.DangerRust
import com.example.ui.theme.EmeraldStock
import com.example.ui.theme.SafetyAmber
import com.example.ui.theme.SafetyAmberSoft
import com.example.ui.theme.SpaceGrotesk

@Composable
fun AdminModeBanner(
    onOpenPanel: () -> Unit,
    onLockAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_mode_banner"),
        shape = RoundedCornerShape(14.dp),
        color = SafetyAmberSoft,
        border = BorderStroke(1.dp, SafetyAmber.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.AdminPanelSettings,
                    contentDescription = null,
                    tint = SafetyAmber,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "এডমিন মোড চালু",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF78350F)
                    )
                    Text(
                        text = "দাম বাড়াতে বা কমাতে পারবেন",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = Color(0xFF92400E)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    onClick = onOpenPanel,
                    shape = RoundedCornerShape(8.dp),
                    color = SafetyAmber,
                    modifier = Modifier.testTag("open_admin_panel_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "দাম নিয়ন্ত্রণ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
                Surface(
                    onClick = onLockAdmin,
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SafetyAmber.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("lock_admin_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "লক করুন",
                            tint = Color(0xFF78350F),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "লক",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF78350F)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPinLoginDialog(
    errorText: String?,
    onDismiss: () -> Unit,
    onUnlock: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Outlined.LockOpen,
                contentDescription = null,
                tint = SafetyAmber
            )
        },
        title = {
            Text(
                text = "এডমিন লগইন",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "দাম বাড়ানো/কমানো ও রেট পরিবর্তনের জন্য এডমিন পিন দিন।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "প্রথমবারের ডিফল্ট পিন: 1234 (ভিতরে গিয়ে বদলাতে পারবেন)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { input ->
                        if (input.length <= 8) pin = input.filter { it.isDigit() }
                    },
                    label = { Text("এডমিন পিন") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = errorText != null,
                    supportingText = errorText?.let { err -> { Text(err) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pin_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onUnlock(pin) },
                enabled = pin.length >= 4,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                modifier = Modifier.testTag("admin_unlock_btn")
            ) {
                Text("চালু করুন")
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
fun AdminPanelDialog(
    onDismiss: () -> Unit,
    onBulkAdjust: (categoryId: String?, isPercent: Boolean, delta: Double) -> Unit,
    onChangePin: (oldPin: String, newPin: String) -> Boolean,
    onLockAdmin: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<SsCategory?>(null) }
    var catExpanded by remember { mutableStateOf(false) }
    var isPercent by remember { mutableStateOf(true) }
    var amountText by remember { mutableStateOf("5") }

    var showPinChange by remember { mutableStateOf(false) }
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var pinFeedback by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AdminPanelSettings,
                    contentDescription = null,
                    tint = SafetyAmber
                )
                Text(
                    text = "এডমিন দাম নিয়ন্ত্রণ প্যানেল",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "এক ক্লিকে ক্যাটাগরি বা সব মালের দাম একসাথে বাড়ান বা কমান:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Category selector
                ExposedDropdownMenuBox(
                    expanded = catExpanded,
                    onExpandedChange = { catExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedCategory?.labelBn ?: "সব মাল (সকল ক্যাটাগরি)",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("কোন মালের দাম বদলাবেন?") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded)
                        },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = catExpanded,
                        onDismissRequest = { catExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("সব মাল (সকল ক্যাটাগরি)") },
                            onClick = {
                                selectedCategory = null
                                catExpanded = false
                            }
                        )
                        SsCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.labelBn) },
                                onClick = {
                                    selectedCategory = cat
                                    catExpanded = false
                                }
                            )
                        }
                    }
                }

                // % vs BDT chips
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isPercent,
                        onClick = { isPercent = true },
                        label = { Text("শতাংশ (%)") }
                    )
                    FilterChip(
                        selected = !isPercent,
                        onClick = { isPercent = false },
                        label = { Text("টাকা (৳)") }
                    )
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        amountText = input.filter { it.isDigit() || it == '.' }
                    },
                    label = {
                        Text(if (isPercent) "কত শতাংশ (%) বাড়বে/কমবে" else "কত টাকা (৳) বাড়বে/কমবে")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bulk_amount_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val v = amountText.toDoubleOrNull() ?: 0.0
                            if (v > 0.0) onBulkAdjust(selectedCategory?.id, isPercent, -v)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRust),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bulk_decrease_btn")
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("দাম কমান", fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            val v = amountText.toDoubleOrNull() ?: 0.0
                            if (v > 0.0) onBulkAdjust(selectedCategory?.id, isPercent, v)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldStock),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("bulk_increase_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("দাম বাড়ান", fontSize = 12.sp)
                    }
                }

                HorizontalDivider()

                OutlinedButton(
                    onClick = { showPinChange = !showPinChange },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (showPinChange) "পিন পরিবর্তন বন্ধ করুন" else "এডমিন পিন পরিবর্তন করুন")
                }

                if (showPinChange) {
                    OutlinedTextField(
                        value = oldPin,
                        onValueChange = { if (it.length <= 8) oldPin = it.filter(Char::isDigit) },
                        label = { Text("বর্তমান পিন") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { if (it.length <= 8) newPin = it.filter(Char::isDigit) },
                        label = { Text("নতুন পিন (কমপক্ষে ৪ সংখ্যা)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    pinFeedback?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (msg.contains("বদলানো")) EmeraldStock else DangerRust
                        )
                    }
                    Button(
                        onClick = {
                            if (newPin.length < 4) {
                                pinFeedback = "নতুন পিন কমপক্ষে ৪ সংখ্যার হতে হবে"
                            } else if (onChangePin(oldPin, newPin)) {
                                oldPin = ""
                                newPin = ""
                                pinFeedback = "পিন সফলভাবে বদলানো হয়েছে"
                            } else {
                                pinFeedback = "বর্তমান পিন ভুল হয়েছে"
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("নতুন পিন সেভ করুন")
                    }
                }

                TextButton(
                    onClick = onLockAdmin,
                    colors = ButtonDefaults.textButtonColors(contentColor = DangerRust),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("এডমিন মোড লক করুন")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("বন্ধ করুন")
            }
        }
    )
}
