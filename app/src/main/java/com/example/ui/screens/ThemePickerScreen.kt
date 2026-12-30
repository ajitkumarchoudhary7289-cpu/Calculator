package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemePreset
import com.example.ui.theme.CalcDisplayDark
import com.example.ui.theme.CalcDisplayLight
import com.example.ui.theme.CalcExprTextDark
import com.example.ui.theme.CalcExprTextLight
import com.example.ui.theme.CalcResultTextDark
import com.example.ui.theme.CalcResultTextLight
import com.example.ui.theme.CalcTrayDark
import com.example.ui.theme.CalcTrayLight
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.ThemeCatalog
import com.example.ui.theme.ThemeCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerScreen(
    activeTheme: AppThemePreset,
    isDarkTheme: Boolean,
    onSelectTheme: (AppThemePreset) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ThemeCategory?>(null) }

    val filteredThemes = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        ThemeCatalog.allThemes.filter { preset ->
            val matchCat = selectedCategory == null || preset.category == selectedCategory
            val matchQuery = q.isEmpty() ||
                preset.name.lowercase().contains(q) ||
                preset.category.label.lowercase().contains(q)
            matchCat && matchQuery
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("100 Custom Themes")
                        Text(
                            text = "Active: ${activeTheme.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("themes_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("theme_picker_screen")
        ) {
            // Live Mini Calculator Preview of Active Theme
            MiniCalculatorThemePreview(
                theme = activeTheme,
                isDarkTheme = isDarkTheme,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search ${ThemeCatalog.allThemes.size} themes...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search themes") },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("theme_search_input")
            )

            // Category Filter Chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All (${ThemeCatalog.allThemes.size})") },
                    modifier = Modifier.testTag("theme_cat_all")
                )
                ThemeCategory.entries.forEach { category ->
                    val count = ThemeCatalog.allThemes.count { it.category == category }
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text("${category.label} ($count)") },
                        modifier = Modifier.testTag("theme_cat_${category.name.lowercase()}")
                    )
                }
            }

            // 2-Column Theme Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(filteredThemes, key = { it.id }) { preset ->
                    ThemePresetCard(
                        preset = preset,
                        isSelected = preset.id == activeTheme.id,
                        isDarkTheme = isDarkTheme,
                        onClick = { onSelectTheme(preset) }
                    )
                }
            }
        }
    }
}

@Composable
fun MiniCalculatorThemePreview(
    theme: AppThemePreset,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val displayBg = if (isDarkTheme) CalcDisplayDark else CalcDisplayLight
    val trayBg = if (isDarkTheme) CalcTrayDark else CalcTrayLight
    val exprColor = if (isDarkTheme) CalcExprTextDark else CalcExprTextLight
    val resultColor = if (isDarkTheme) CalcResultTextDark else CalcResultTextLight
    val opExprColor = if (isDarkTheme) theme.operatorExprDark else theme.operatorExprLight
    val digitTop = if (isDarkTheme) theme.digitKeyTopDark else theme.digitKeyTopLight
    val digitBottom = if (isDarkTheme) theme.digitKeyBottomDark else theme.digitKeyBottomLight

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = displayBg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = theme.name,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = resultColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("15 ", color = exprColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("×", color = opExprColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(" 26 = ", color = exprColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("390", color = resultColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Mini 4-key live palette strip matching the calculator keys
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = trayBg,
                modifier = Modifier.padding(start = 12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(6.dp)
                ) {
                    PreviewMiniKey("7", digitTop, digitBottom, Color.White)
                    PreviewMiniKey("C", theme.opKeyTop, theme.opKeyBottom, theme.opKeyText)
                    PreviewMiniKey("+", theme.opKeyTop, theme.opKeyBottom, theme.opKeyText)
                    PreviewMiniKey("=", theme.eqKeyTop, theme.eqKeyBottom, theme.eqKeyText)
                }
            }
        }
    }
}

@Composable
private fun PreviewMiniKey(
    label: String,
    top: Color,
    bottom: Color,
    ink: Color
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Brush.verticalGradient(listOf(top, bottom)))
    ) {
        Text(
            text = label,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = ink
        )
    }
}

@Composable
private fun ThemePresetCard(
    preset: AppThemePreset,
    isSelected: Boolean,
    isDarkTheme: Boolean,
    onClick: () -> Unit
) {
    val digitTop = if (isDarkTheme) preset.digitKeyTopDark else preset.digitKeyTopLight
    val digitBottom = if (isDarkTheme) preset.digitKeyBottomDark else preset.digitKeyBottomLight

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            }
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) preset.swatch else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("theme_card_${preset.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // 3-tile mini swatch representing Digit / Operator / Equals
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Brush.verticalGradient(listOf(digitTop, digitBottom)))
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Brush.verticalGradient(listOf(preset.opKeyTop, preset.opKeyBottom)))
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Brush.verticalGradient(listOf(preset.eqKeyTop, preset.eqKeyBottom)))
                    )
                }

                if (isSelected) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(preset.swatch)
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Applied",
                            tint = preset.opKeyText,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = preset.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = preset.category.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
