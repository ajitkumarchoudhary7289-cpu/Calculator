package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.ExpressionEvaluator
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import com.example.domain.UnitDef
import com.example.ui.components.DeveloperFooterBanner
import com.example.ui.components.FinanceInputField
import com.example.ui.components.ResultActionRow
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.ConverterUiState
import com.example.util.FeedbackUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen(
    state: ConverterUiState,
    onSelectCategory: (UnitCategory) -> Unit,
    onInputChange: (String) -> Unit,
    onSelectFrom: (UnitDef) -> Unit,
    onSelectTo: (UnitDef) -> Unit,
    onSwap: () -> Unit,
    onSaveHistory: (category: String, title: String, expression: String, result: String, details: String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val converted = state.convertedValue
    val convertedFormatted = converted?.let { ExpressionEvaluator.formatResult(it) } ?: "—"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Unit Converter") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("converter_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("unit_converter_screen")
        ) {
            // 8 Category Chips
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    UnitCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = state.category == cat,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(cat.label) },
                            modifier = Modifier.testTag("converter_cat_${cat.name.lowercase()}")
                        )
                    }
                }
            }

            // Converter Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        UnitSelectorDropdown(
                            label = "From Unit",
                            selected = state.fromUnit,
                            units = state.category.units,
                            onSelect = onSelectFrom
                        )
                        FinanceInputField(
                            label = "Value (${state.fromUnit.symbol})",
                            value = state.inputValue,
                            onValueChange = onInputChange,
                            suffix = state.fromUnit.symbol,
                            testTag = "converter_value_input"
                        )

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilledTonalIconButton(
                                onClick = onSwap,
                                modifier = Modifier.testTag("converter_swap_button")
                            ) {
                                Icon(Icons.Rounded.SwapVert, contentDescription = "Swap units")
                            }
                        }

                        UnitSelectorDropdown(
                            label = "To Unit",
                            selected = state.toUnit,
                            units = state.category.units,
                            onSelect = onSelectTo
                        )
                    }
                }
            }

            // Result Hero Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "${state.inputValue.ifBlank { "0" }} ${state.fromUnit.name} =",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$convertedFormatted ${state.toUnit.symbol}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("converter_result_value")
                        )
                    }
                }
            }

            item {
                val summary = "${state.inputValue} ${state.fromUnit.symbol} = $convertedFormatted ${state.toUnit.symbol} (${state.category.label})"
                ResultActionRow(
                    onReset = { onInputChange("1") },
                    onCopy = { FeedbackUtils.copyToClipboard(context, "Unit Conversion", summary) },
                    onShare = { FeedbackUtils.shareText(context, "Unit Conversion", summary) },
                    onSave = {
                        if (converted != null) {
                            onSaveHistory(
                                "Converter",
                                "${state.category.label} Conversion",
                                "${state.inputValue} ${state.fromUnit.symbol} → ${state.toUnit.symbol}",
                                "$convertedFormatted ${state.toUnit.symbol}",
                                ""
                            )
                            Toast.makeText(context, "Saved to History", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            // All Units Quick Reference Table
            val numericInput = state.inputValue.toDoubleOrNull()
            if (numericInput != null) {
                item {
                    Text(
                        text = "All ${state.category.label} Equivalents",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(state.category.units, key = { it.symbol }) { target ->
                    val valConverted = UnitConverterEngine.convert(
                        state.category,
                        numericInput,
                        state.fromUnit,
                        target
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (target.symbol == state.toUnit.symbol) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = "${target.name} (${target.symbol})",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ExpressionEvaluator.formatResult(valConverted),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item { DeveloperFooterBanner() }
        }
    }
}

@Composable
private fun UnitSelectorDropdown(
    label: String,
    selected: UnitDef,
    units: List<UnitDef>,
    onSelect: (UnitDef) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { expanded = true },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${selected.name} (${selected.symbol})",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Choose unit")
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                units.forEach { unit ->
                    DropdownMenuItem(
                        text = { Text("${unit.name} (${unit.symbol})") },
                        onClick = {
                            onSelect(unit)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
