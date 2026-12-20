package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Window
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalculatorShape
import com.example.data.SsGrade
import com.example.ui.components.formatBdt
import com.example.ui.theme.SafetyAmber
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.SteelInk
import com.example.viewmodel.CalculatorMode
import com.example.viewmodel.CalculatorState
import com.example.viewmodel.DefaultThaiGlassPresets
import com.example.viewmodel.MdewUiState
import com.example.viewmodel.ThaiGlassCalcState

@Composable
fun CalculatorScreen(
    uiState: MdewUiState,
    onSelectMode: (CalculatorMode) -> Unit,
    onSelectShape: (CalculatorShape) -> Unit,
    onSelectGrade: (SsGrade) -> Unit,
    onUpdateSsField: (
        dimA: String?, dimB: String?, thickness: String?, length: String?,
        qty: String?, rate: String?, useFeet: Boolean?
    ) -> Unit,
    onAddSsToQuote: () -> Unit,
    onSelectGlassPreset: (Int) -> Unit,
    onUpdateGlassField: (
        widthFt: String?, heightFt: String?, qty: String?,
        glassRate: String?, frameRate: String?, fittingCharge: String?
    ) -> Unit,
    onAddGlassToQuote: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "হিসাব ও রেট ক্যালকুলেটর",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "এস এস মালের ওজন বের করুন অথবা থাই গ্লাসের নিজের রেট বসিয়ে বিল হিসাব করুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Mode Switcher
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                CalculatorMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = uiState.calculatorMode == mode,
                        onClick = { onSelectMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = CalculatorMode.entries.size
                        ),
                        icon = {
                            Icon(
                                imageVector = if (mode == CalculatorMode.SS_WEIGHT)
                                    Icons.Outlined.Scale else Icons.Outlined.Window,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("calc_mode_${mode.name}")
                    ) {
                        Text(mode.labelBn, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (uiState.calculatorMode == CalculatorMode.SS_WEIGHT) {
            item {
                SsWeightCalculatorSection(
                    calc = uiState.calculator,
                    onSelectShape = onSelectShape,
                    onSelectGrade = onSelectGrade,
                    onUpdateField = onUpdateSsField,
                    onAddToQuote = onAddSsToQuote
                )
            }
        } else {
            item {
                ThaiGlassRateCalculatorSection(
                    tg = uiState.thaiGlassCalc,
                    onSelectPreset = onSelectGlassPreset,
                    onUpdateField = onUpdateGlassField,
                    onAddToQuote = onAddGlassToQuote
                )
            }
        }
    }
}

@Composable
private fun SsWeightCalculatorSection(
    calc: CalculatorState,
    onSelectShape: (CalculatorShape) -> Unit,
    onSelectGrade: (SsGrade) -> Unit,
    onUpdateField: (String?, String?, String?, String?, String?, String?, Boolean?) -> Unit,
    onAddToQuote: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Shape chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(CalculatorShape.entries) { _, shape ->
                FilterChip(
                    selected = calc.shape == shape,
                    onClick = { onSelectShape(shape) },
                    label = { Text(shape.labelBn) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        // Inputs Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "গ্রেড:",
                        style = MaterialTheme.typography.titleSmall
                    )
                    SsGrade.entries.forEach { g ->
                        FilterChip(
                            selected = calc.grade == g,
                            onClick = { onSelectGrade(g) },
                            label = { Text(g.code, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }
                }

                when (calc.shape) {
                    CalculatorShape.ROUND_PIPE -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CalcNumberField("বাইরের মাপ / OD (mm)", calc.dimensionA, {
                                onUpdateField(it, null, null, null, null, null, null)
                            }, Modifier.weight(1f))
                            CalcNumberField("থিকনেস (mm)", calc.dimensionB, {
                                onUpdateField(null, it, null, null, null, null, null)
                            }, Modifier.weight(1f))
                        }
                    }
                    CalculatorShape.SQUARE_PIPE -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CalcNumberField("বাহুর মাপ (mm)", calc.dimensionA, {
                                onUpdateField(it, null, null, null, null, null, null)
                            }, Modifier.weight(1f))
                            CalcNumberField("থিকনেস (mm)", calc.dimensionB, {
                                onUpdateField(null, it, null, null, null, null, null)
                            }, Modifier.weight(1f))
                        }
                    }
                    CalculatorShape.SHEET -> {
                        val unitLbl = if (calc.useFeet) "ফুট" else "মিটার"
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CalcNumberField("প্রস্থ ($unitLbl)", calc.dimensionA, {
                                onUpdateField(it, null, null, null, null, null, null)
                            }, Modifier.weight(1f))
                            CalcNumberField("দৈর্ঘ্য ($unitLbl)", calc.dimensionB, {
                                onUpdateField(null, it, null, null, null, null, null)
                            }, Modifier.weight(1f))
                        }
                        CalcNumberField("থিকনেস (mm)", calc.thicknessMm, {
                            onUpdateField(null, null, it, null, null, null, null)
                        }, Modifier.fillMaxWidth())
                    }
                    CalculatorShape.SOLID_ROD -> {
                        CalcNumberField("ডায়ামিটার (mm)", calc.dimensionA, {
                            onUpdateField(it, null, null, null, null, null, null)
                        }, Modifier.fillMaxWidth())
                    }
                }

                if (calc.shape != CalculatorShape.SHEET) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalcNumberField(
                            label = if (calc.useFeet) "দৈর্ঘ্য (ফুট)" else "দৈর্ঘ্য (মিটার)",
                            value = calc.lengthValue,
                            onValueChange = { onUpdateField(null, null, null, it, null, null, null) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = calc.useFeet,
                            onClick = { onUpdateField(null, null, null, null, null, null, true) },
                            label = { Text("ফুট") }
                        )
                        FilterChip(
                            selected = !calc.useFeet,
                            onClick = { onUpdateField(null, null, null, null, null, null, false) },
                            label = { Text("মিটার") }
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = calc.useFeet,
                            onClick = { onUpdateField(null, null, null, null, null, null, true) },
                            label = { Text("ফুট (4×8ft)") }
                        )
                        FilterChip(
                            selected = !calc.useFeet,
                            onClick = { onUpdateField(null, null, null, null, null, null, false) },
                            label = { Text("মিটার") }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcNumberField("সংখ্যা (পিস)", calc.quantity, {
                        onUpdateField(null, null, null, null, it, null, null)
                    }, Modifier.weight(1f))
                    CalcNumberField("দর (৳ / কেজি)", calc.ratePerKg, {
                        onUpdateField(null, null, null, null, null, it, null)
                    }, Modifier.weight(1f))
                }
            }
        }

        // Result Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SteelInk
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "হিসাবের ফলাফল (${calc.grade.code})",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFFDE68A)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ResultMetric("প্রতি পিসের ওজন", "${"%.2f".format(calc.unitWeightKg)} kg", Color.White)
                    ResultMetric("মোট ওজন", "${"%.2f".format(calc.totalWeightKg)} kg", Color.White)
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "আনুমানিক মোট দাম",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1)
                        )
                        Text(
                            text = formatBdt(calc.totalPriceBdt),
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = Color(0xFFFDE68A)
                        )
                    }
                    Button(
                        onClick = onAddToQuote,
                        colors = ButtonDefaults.buttonColors(containerColor = SafetyAmber),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("ss_calc_add_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("তালিকায় যোগ")
                    }
                }
            }
        }
    }
}

@Composable
private fun ThaiGlassRateCalculatorSection(
    tg: ThaiGlassCalcState,
    onSelectPreset: (Int) -> Unit,
    onUpdateField: (String?, String?, String?, String?, String?, String?) -> Unit,
    onAddToQuote: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "গ্লাসের ধরন বাছাই করুন (নিচে নিজের রেট বসাতে পারবেন)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(DefaultThaiGlassPresets) { idx, preset ->
                FilterChip(
                    selected = tg.selectedPresetIndex == idx,
                    onClick = { onSelectPreset(idx) },
                    label = { Text(preset.labelBn, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcNumberField(
                        label = "প্রস্থ (ফুট)",
                        value = tg.widthFt,
                        onValueChange = { onUpdateField(it, null, null, null, null, null) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("thai_width_input")
                    )
                    CalcNumberField(
                        label = "উচ্চতা (ফুট)",
                        value = tg.heightFt,
                        onValueChange = { onUpdateField(null, it, null, null, null, null) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("thai_height_input")
                    )
                }

                CalcNumberField(
                    label = "থাই গ্লাস রেট (৳ / বর্গফুট) — নিজের রেট লিখুন",
                    value = tg.glassRatePerSqft,
                    onValueChange = { onUpdateField(null, null, null, it, null, null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("thai_glass_rate_input")
                )

                CalcNumberField(
                    label = "থাই এলুমিনিয়াম ফ্রেম রেট (৳ / বর্গফুট, না লাগলে 0)",
                    value = tg.frameRatePerSqft,
                    onValueChange = { onUpdateField(null, null, null, null, it, null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("thai_frame_rate_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcNumberField(
                        label = "সংখ্যা (পিস)",
                        value = tg.quantity,
                        onValueChange = { onUpdateField(null, null, it, null, null, null) },
                        modifier = Modifier.weight(1f)
                    )
                    CalcNumberField(
                        label = "ফিটিং / মজুরি (৳)",
                        value = tg.fittingChargeBdt,
                        onValueChange = { onUpdateField(null, null, null, null, null, it) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SteelInk
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "থাই গ্লাস বিল হিসাব (${tg.activePreset.labelBn})",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFFDE68A)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ResultMetric("মোট এরিয়া", "${"%.2f".format(tg.totalSqft)} sq.ft", Color.White)
                    ResultMetric("গ্লাসের দাম", formatBdt(tg.glassCostBdt), Color.White)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ResultMetric("ফ্রেম খরচ", formatBdt(tg.frameCostBdt), Color(0xFFCBD5E1))
                    ResultMetric("ফিটিং / মজুরি", formatBdt(tg.fittingCostBdt), Color(0xFFCBD5E1))
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "সর্বমোট বিল",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1)
                        )
                        Text(
                            text = formatBdt(tg.totalPriceBdt),
                            fontFamily = SpaceGrotesk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = Color(0xFFFDE68A)
                        )
                    }
                    Button(
                        onClick = onAddToQuote,
                        colors = ButtonDefaults.buttonColors(containerColor = SafetyAmber),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("thai_calc_add_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("তালিকায় যোগ")
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    )
}

@Composable
private fun ResultMetric(
    label: String,
    value: String,
    valueColor: Color
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF94A3B8)
        )
        Text(
            text = value,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = valueColor
        )
    }
}
