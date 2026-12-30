package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.TactileCalcKey
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KeyDanger
import com.example.ui.viewmodel.CalculatorUiState
import com.example.util.FeedbackUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScientificCalculatorScreen(
    state: CalculatorUiState,
    useDegrees: Boolean,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    onToggleDegrees: (Boolean) -> Unit,
    onToken: (String) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onUnary: (String) -> Unit,
    onEquals: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isInverse by remember { mutableStateOf(false) }
    val exprScroll = rememberScrollState()

    LaunchedEffect(state.expression) {
        exprScroll.scrollTo(exprScroll.maxValue)
    }

    val digitBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val digitFg = MaterialTheme.colorScheme.onSurface
    val fnBg = MaterialTheme.colorScheme.surfaceContainer
    val fnFg = MaterialTheme.colorScheme.secondary
    val fnBorder = MaterialTheme.colorScheme.outlineVariant
    val opBg = MaterialTheme.colorScheme.primaryContainer
    val opFg = MaterialTheme.colorScheme.primary

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scientific Calculator") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("sci_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val v = state.previewResult.ifBlank { state.expression }
                            if (v.isNotBlank()) FeedbackUtils.copyToClipboard(context, "Scientific", v)
                        }
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy result")
                    }
                    IconButton(
                        onClick = {
                            val text = if (state.lastEvaluatedExpression.isNotBlank()) {
                                "${state.lastEvaluatedExpression} = ${state.expression}"
                            } else state.expression
                            if (text.isNotBlank()) FeedbackUtils.shareText(context, "Scientific Result", text)
                        }
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share result")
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
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("scientific_calculator_screen")
        ) {
            // Mode pills: DEG / RAD & INV
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = useDegrees,
                    onClick = { onToggleDegrees(true) },
                    label = { Text("DEG") },
                    modifier = Modifier.testTag("sci_mode_deg")
                )
                FilterChip(
                    selected = !useDegrees,
                    onClick = { onToggleDegrees(false) },
                    label = { Text("RAD") },
                    modifier = Modifier.testTag("sci_mode_rad")
                )
                Spacer(modifier = Modifier.weight(1f))
                FilterChip(
                    selected = isInverse,
                    onClick = { isInverse = !isInverse },
                    label = { Text(if (isInverse) "INV ON" else "INV") },
                    modifier = Modifier.testTag("sci_mode_inv")
                )
            }

            // Display Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.24f)
            ) {
                Column(
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    if (state.lastEvaluatedExpression.isNotBlank()) {
                        Text(
                            text = state.lastEvaluatedExpression,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        contentAlignment = Alignment.CenterEnd,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(exprScroll)
                    ) {
                        val txt = state.expression.ifBlank { "0" }
                        Text(
                            text = txt,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (txt.length > 14) 24.sp else 34.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("sci_display_expression")
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    when {
                        state.errorMessage != null -> Text(
                            text = state.errorMessage,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        state.previewResult.isNotBlank() -> Text(
                            text = "= ${state.previewResult}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        else -> Text(" ", fontSize = 20.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Scientific Functions + Numeric Keypad (8 rows total, compact & responsive)
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.76f)
            ) {
                // Row 1: trig & log
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(0.88f).fillMaxWidth()
                ) {
                    TactileCalcKey(
                        label = if (isInverse) "sin⁻¹" else "sin",
                        containerColor = fnBg, contentColor = fnFg,
                        hapticsEnabled = hapticsEnabled, soundEnabled = soundEnabled,
                        onClick = { onToken(if (isInverse) "sin⁻¹(" else "sin(") },
                        fontSize = 14.sp, borderColor = fnBorder,
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                    TactileCalcKey(
                        label = if (isInverse) "cos⁻¹" else "cos",
                        containerColor = fnBg, contentColor = fnFg,
                        hapticsEnabled = hapticsEnabled, soundEnabled = soundEnabled,
                        onClick = { onToken(if (isInverse) "cos⁻¹(" else "cos(") },
                        fontSize = 14.sp, borderColor = fnBorder,
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                    TactileCalcKey(
                        label = if (isInverse) "tan⁻¹" else "tan",
                        containerColor = fnBg, contentColor = fnFg,
                        hapticsEnabled = hapticsEnabled, soundEnabled = soundEnabled,
                        onClick = { onToken(if (isInverse) "tan⁻¹(" else "tan(") },
                        fontSize = 14.sp, borderColor = fnBorder,
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                    TactileCalcKey(
                        label = if (isInverse) "10ˣ" else "log",
                        containerColor = fnBg, contentColor = fnFg,
                        hapticsEnabled = hapticsEnabled, soundEnabled = soundEnabled,
                        onClick = { onToken(if (isInverse) "10^(" else "log(") },
                        fontSize = 14.sp, borderColor = fnBorder,
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                    TactileCalcKey(
                        label = if (isInverse) "eˣ" else "ln",
                        containerColor = fnBg, contentColor = fnFg,
                        hapticsEnabled = hapticsEnabled, soundEnabled = soundEnabled,
                        onClick = { onToken(if (isInverse) "exp(" else "ln(") },
                        fontSize = 14.sp, borderColor = fnBorder,
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                }

                // Row 2: roots, powers, constants
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(0.88f).fillMaxWidth()
                ) {
                    TactileCalcKey("√", fnBg, fnFg, hapticsEnabled, soundEnabled, { onToken("√(") }, fontSize = 16.sp, borderColor = fnBorder, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("∛", fnBg, fnFg, hapticsEnabled, soundEnabled, { onToken("∛(") }, fontSize = 16.sp, borderColor = fnBorder, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("xʸ", fnBg, fnFg, hapticsEnabled, soundEnabled, { onToken("^") }, fontSize = 15.sp, borderColor = fnBorder, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("x²", fnBg, fnFg, hapticsEnabled, soundEnabled, { onUnary("square") }, fontSize = 15.sp, borderColor = fnBorder, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("n!", fnBg, fnFg, hapticsEnabled, soundEnabled, { onToken("!") }, fontSize = 15.sp, borderColor = fnBorder, modifier = Modifier.weight(1f).fillMaxSize())
                }

                // Row 3: constants & brackets
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(0.88f).fillMaxWidth()
                ) {
                    TactileCalcKey("π", fnBg, fnFg, hapticsEnabled, soundEnabled, { onToken("π") }, fontSize = 16.sp, borderColor = fnBorder, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("e", fnBg, fnFg, hapticsEnabled, soundEnabled, { onToken("e") }, fontSize = 16.sp, borderColor = fnBorder, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("(", fnBg, fnFg, hapticsEnabled, soundEnabled, { onToken("(") }, fontSize = 16.sp, borderColor = fnBorder, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey(")", fnBg, fnFg, hapticsEnabled, soundEnabled, { onToken(")") }, fontSize = 16.sp, borderColor = fnBorder, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("1/x", fnBg, fnFg, hapticsEnabled, soundEnabled, { onUnary("reciprocal") }, fontSize = 14.sp, borderColor = fnBorder, modifier = Modifier.weight(1f).fillMaxSize())
                }

                // Numeric rows
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    TactileCalcKey("C", KeyDanger.copy(alpha = 0.16f), KeyDanger, hapticsEnabled, soundEnabled, onClear, fontSize = 19.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("⌫", fnBg, digitFg, hapticsEnabled, soundEnabled, onBackspace, fontSize = 19.sp, borderColor = fnBorder, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("%", opBg, opFg, hapticsEnabled, soundEnabled, { onToken("%") }, fontSize = 19.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("÷", opBg, opFg, hapticsEnabled, soundEnabled, { onToken("÷") }, fontSize = 23.sp, modifier = Modifier.weight(1f).fillMaxSize())
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    TactileCalcKey("7", digitBg, digitFg, hapticsEnabled, soundEnabled, { onToken("7") }, fontSize = 20.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("8", digitBg, digitFg, hapticsEnabled, soundEnabled, { onToken("8") }, fontSize = 20.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("9", digitBg, digitFg, hapticsEnabled, soundEnabled, { onToken("9") }, fontSize = 20.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("×", opBg, opFg, hapticsEnabled, soundEnabled, { onToken("×") }, fontSize = 23.sp, modifier = Modifier.weight(1f).fillMaxSize())
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    TactileCalcKey("4", digitBg, digitFg, hapticsEnabled, soundEnabled, { onToken("4") }, fontSize = 20.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("5", digitBg, digitFg, hapticsEnabled, soundEnabled, { onToken("5") }, fontSize = 20.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("6", digitBg, digitFg, hapticsEnabled, soundEnabled, { onToken("6") }, fontSize = 20.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("-", opBg, opFg, hapticsEnabled, soundEnabled, { onToken("-") }, fontSize = 25.sp, modifier = Modifier.weight(1f).fillMaxSize())
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    TactileCalcKey("1", digitBg, digitFg, hapticsEnabled, soundEnabled, { onToken("1") }, fontSize = 20.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("2", digitBg, digitFg, hapticsEnabled, soundEnabled, { onToken("2") }, fontSize = 20.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("3", digitBg, digitFg, hapticsEnabled, soundEnabled, { onToken("3") }, fontSize = 20.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("+", opBg, opFg, hapticsEnabled, soundEnabled, { onToken("+") }, fontSize = 23.sp, modifier = Modifier.weight(1f).fillMaxSize())
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    TactileCalcKey("±", digitBg, digitFg, hapticsEnabled, soundEnabled, { onUnary("negate") }, fontSize = 20.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("0", digitBg, digitFg, hapticsEnabled, soundEnabled, { onToken("0") }, fontSize = 20.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey(".", digitBg, digitFg, hapticsEnabled, soundEnabled, { onToken(".") }, fontSize = 20.sp, modifier = Modifier.weight(1f).fillMaxSize())
                    TactileCalcKey("=", MaterialTheme.colorScheme.primary, Color.White, hapticsEnabled, soundEnabled, onEquals, fontSize = 24.sp, modifier = Modifier.weight(1f).fillMaxSize())
                }
            }
        }
    }
}
