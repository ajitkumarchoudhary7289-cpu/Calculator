package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CalcDisplayDark
import com.example.ui.theme.CalcDisplayLight
import com.example.ui.theme.CalcExprTextDark
import com.example.ui.theme.CalcExprTextLight
import com.example.ui.theme.CalcOperatorTextDark
import com.example.ui.theme.CalcOperatorTextLight
import com.example.ui.theme.CalcResultTextDark
import com.example.ui.theme.CalcResultTextLight
import com.example.ui.theme.CalcTopDividerDark
import com.example.ui.theme.CalcTopDividerLight
import com.example.ui.theme.CalcTrayDark
import com.example.ui.theme.CalcTrayLight
import com.example.ui.theme.KeyDigitBottomDark
import com.example.ui.theme.KeyDigitBottomLight
import com.example.ui.theme.KeyDigitShadowLight
import com.example.ui.theme.KeyDigitTopDark
import com.example.ui.theme.KeyDigitTopLight
import com.example.ui.theme.KeyEqualsBottom
import com.example.ui.theme.KeyEqualsInk
import com.example.ui.theme.KeyEqualsShadow
import com.example.ui.theme.KeyEqualsTop
import com.example.ui.theme.KeyHighlightLight
import com.example.ui.theme.KeyOpBottom
import com.example.ui.theme.KeyOpShadow
import com.example.ui.theme.KeyOpTop
import com.example.ui.theme.KeyShadeBorder
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.viewmodel.CalculatorUiState
import com.example.util.FeedbackUtils

@Composable
fun MainCalculatorScreen(
    state: CalculatorUiState,
    isDarkTheme: Boolean,
    accentTheme: com.example.ui.theme.AppThemePreset,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    onToken: (String) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onUnary: (String) -> Unit,
    onEquals: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenScientific: () -> Unit,
    onOpenSmartText: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exprScroll = rememberScrollState()

    val displayBg = if (isDarkTheme) CalcDisplayDark else CalcDisplayLight
    val trayBg = if (isDarkTheme) CalcTrayDark else CalcTrayLight
    val exprColor = if (isDarkTheme) CalcExprTextDark else CalcExprTextLight
    val resultColor = if (isDarkTheme) CalcResultTextDark else CalcResultTextLight
    val opTextColor = if (isDarkTheme) accentTheme.operatorExprDark else accentTheme.operatorExprLight
    val topIconColor = if (isDarkTheme) CalcExprTextDark else CalcExprTextLight
    val trayTopBorder = if (isDarkTheme) CalcTopDividerDark else CalcTopDividerLight

    val digitTop = if (isDarkTheme) accentTheme.digitKeyTopDark else accentTheme.digitKeyTopLight
    val digitBottom = if (isDarkTheme) accentTheme.digitKeyBottomDark else accentTheme.digitKeyBottomLight
    val digitShadow = if (isDarkTheme) Color.Black.copy(alpha = 0.55f) else KeyDigitShadowLight
    val opTop = accentTheme.opKeyTop
    val opBottom = accentTheme.opKeyBottom
    val opShadow = accentTheme.opKeyShadow
    val opContent = accentTheme.opKeyText
    val eqTop = accentTheme.eqKeyTop
    val eqBottom = accentTheme.eqKeyBottom
    val eqShadow = accentTheme.eqKeyShadow
    val eqContent = accentTheme.eqKeyText

    // Determine what appears on the top expression line and big bold result line
    val topExpressionText = when {
        state.justEvaluated && state.lastEvaluatedExpression.isNotBlank() -> state.lastEvaluatedExpression
        state.previewResult.isNotBlank() -> state.expression
        else -> ""
    }

    val mainBoldText = when {
        state.justEvaluated -> state.expression.ifBlank { "0" }
        state.previewResult.isNotBlank() -> state.previewResult
        state.expression.isNotBlank() -> state.expression
        else -> "0"
    }

    LaunchedEffect(topExpressionText, mainBoldText) {
        exprScroll.scrollTo(exprScroll.maxValue)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(displayBg)
            .testTag("main_calculator_screen")
    ) {
        // Upper Airy Display Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.42f)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            // Minimal Top Bar matching reference design: Back/Tools on left, Sci + History clock on right
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onOpenTools,
                    modifier = Modifier.testTag("calc_tools_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "All Tools",
                        tint = topIconColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenSmartText,
                        modifier = Modifier.testTag("open_smart_text_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = "Smart Text Calculator",
                            tint = opTextColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenScientific,
                        modifier = Modifier.testTag("open_scientific_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Science,
                            contentDescription = "Scientific Calculator",
                            tint = topIconColor.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.testTag("calc_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = "Calculation History",
                            tint = topIconColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Right-aligned Expression & Bold Result Stack
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                if (topExpressionText.isNotBlank()) {
                    Box(
                        contentAlignment = Alignment.CenterEnd,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(exprScroll)
                    ) {
                        Text(
                            text = buildColoredExpression(
                                expression = topExpressionText,
                                numberColor = exprColor,
                                operatorColor = opTextColor
                            ),
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 27.sp,
                            letterSpacing = 0.5.sp,
                            maxLines = 1,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("calc_display_preview")
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                val resultFontSize = when {
                    mainBoldText.length <= 8 -> 50.sp
                    mainBoldText.length <= 12 -> 40.sp
                    mainBoldText.length <= 16 -> 32.sp
                    else -> 25.sp
                }

                Box(
                    contentAlignment = Alignment.CenterEnd,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .clickable {
                            if (state.expression.isNotBlank() || state.previewResult.isNotBlank()) {
                                FeedbackUtils.copyToClipboard(context, "Calculator Result", mainBoldText)
                            }
                        }
                ) {
                    if (topExpressionText.isBlank() && state.expression.isNotBlank()) {
                        Text(
                            text = buildColoredExpression(
                                expression = mainBoldText,
                                numberColor = resultColor,
                                operatorColor = opTextColor
                            ),
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = resultFontSize,
                            maxLines = 1,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("calc_display_expression")
                        )
                    } else {
                        Text(
                            text = mainBoldText,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = resultFontSize,
                            color = if (state.expression.isBlank() && state.previewResult.isBlank()) {
                                resultColor.copy(alpha = 0.55f)
                            } else {
                                resultColor
                            },
                            maxLines = 1,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("calc_display_expression")
                        )
                    }
                }

                if (state.errorMessage != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.errorMessage,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("calc_display_error")
                    )
                }
            }
        }

        // Bottom Rounded Tactile Keypad Tray (Exact 5 x 4 reference layout)
        Surface(
            color = trayBg,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            shadowElevation = if (isDarkTheme) 0.dp else 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.58f)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(trayTopBorder, Color.Transparent)
                    ),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                )
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                // Row 1: C  %  ⌫  ÷
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    Keycap3DButton(
                        label = "C",
                        topColor = opTop,
                        bottomColor = opBottom,
                        shadowColor = opShadow,
                        contentColor = opContent,
                        hapticsEnabled = hapticsEnabled,
                        soundEnabled = soundEnabled,
                        onClick = onClear,
                        testTag = "key_clear",
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                    Keycap3DButton(
                        label = "%",
                        topColor = opTop,
                        bottomColor = opBottom,
                        shadowColor = opShadow,
                        contentColor = opContent,
                        hapticsEnabled = hapticsEnabled,
                        soundEnabled = soundEnabled,
                        onClick = { onToken("%") },
                        testTag = "key_percent",
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                    Keycap3DButton(
                        label = "",
                        icon = Icons.Outlined.Backspace,
                        iconContentDescription = "Backspace",
                        topColor = opTop,
                        bottomColor = opBottom,
                        shadowColor = opShadow,
                        contentColor = opContent,
                        hapticsEnabled = hapticsEnabled,
                        soundEnabled = soundEnabled,
                        onClick = onBackspace,
                        testTag = "key_backspace",
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                    Keycap3DButton(
                        label = "÷",
                        topColor = opTop,
                        bottomColor = opBottom,
                        shadowColor = opShadow,
                        contentColor = opContent,
                        fontSize = 30,
                        hapticsEnabled = hapticsEnabled,
                        soundEnabled = soundEnabled,
                        onClick = { onToken("÷") },
                        testTag = "key_div",
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                }

                // Row 2: 7  8  9  ×
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    Keycap3DButton("7", digitTop, digitBottom, digitShadow, Color.White, hapticsEnabled, soundEnabled, { onToken("7") }, testTag = "key_7", modifier = Modifier.weight(1f).fillMaxSize())
                    Keycap3DButton("8", digitTop, digitBottom, digitShadow, Color.White, hapticsEnabled, soundEnabled, { onToken("8") }, testTag = "key_8", modifier = Modifier.weight(1f).fillMaxSize())
                    Keycap3DButton("9", digitTop, digitBottom, digitShadow, Color.White, hapticsEnabled, soundEnabled, { onToken("9") }, testTag = "key_9", modifier = Modifier.weight(1f).fillMaxSize())
                    Keycap3DButton("×", opTop, opBottom, opShadow, opContent, hapticsEnabled, soundEnabled, { onToken("×") }, fontSize = 30, testTag = "key_mul", modifier = Modifier.weight(1f).fillMaxSize())
                }

                // Row 3: 4  5  6  −
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    Keycap3DButton("4", digitTop, digitBottom, digitShadow, Color.White, hapticsEnabled, soundEnabled, { onToken("4") }, testTag = "key_4", modifier = Modifier.weight(1f).fillMaxSize())
                    Keycap3DButton("5", digitTop, digitBottom, digitShadow, Color.White, hapticsEnabled, soundEnabled, { onToken("5") }, testTag = "key_5", modifier = Modifier.weight(1f).fillMaxSize())
                    Keycap3DButton("6", digitTop, digitBottom, digitShadow, Color.White, hapticsEnabled, soundEnabled, { onToken("6") }, testTag = "key_6", modifier = Modifier.weight(1f).fillMaxSize())
                    Keycap3DButton("−", opTop, opBottom, opShadow, opContent, hapticsEnabled, soundEnabled, { onToken("-") }, fontSize = 32, testTag = "key_sub", modifier = Modifier.weight(1f).fillMaxSize())
                }

                // Row 4: 1  2  3  +
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    Keycap3DButton("1", digitTop, digitBottom, digitShadow, Color.White, hapticsEnabled, soundEnabled, { onToken("1") }, testTag = "key_1", modifier = Modifier.weight(1f).fillMaxSize())
                    Keycap3DButton("2", digitTop, digitBottom, digitShadow, Color.White, hapticsEnabled, soundEnabled, { onToken("2") }, testTag = "key_2", modifier = Modifier.weight(1f).fillMaxSize())
                    Keycap3DButton("3", digitTop, digitBottom, digitShadow, Color.White, hapticsEnabled, soundEnabled, { onToken("3") }, testTag = "key_3", modifier = Modifier.weight(1f).fillMaxSize())
                    Keycap3DButton("+", opTop, opBottom, opShadow, opContent, hapticsEnabled, soundEnabled, { onToken("+") }, fontSize = 30, testTag = "key_add", modifier = Modifier.weight(1f).fillMaxSize())
                }

                // Row 5: 00  0  .  =
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    Keycap3DButton("00", digitTop, digitBottom, digitShadow, Color.White, hapticsEnabled, soundEnabled, { onToken("00") }, fontSize = 23, testTag = "key_00", modifier = Modifier.weight(1f).fillMaxSize())
                    Keycap3DButton("0", digitTop, digitBottom, digitShadow, Color.White, hapticsEnabled, soundEnabled, { onToken("0") }, testTag = "key_0", modifier = Modifier.weight(1f).fillMaxSize())
                    Keycap3DButton(".", digitTop, digitBottom, digitShadow, Color.White, hapticsEnabled, soundEnabled, { onToken(".") }, fontSize = 30, testTag = "key_dot", modifier = Modifier.weight(1f).fillMaxSize())
                    Keycap3DButton(
                        label = "=",
                        topColor = eqTop,
                        bottomColor = eqBottom,
                        shadowColor = eqShadow,
                        contentColor = eqContent,
                        hapticsEnabled = hapticsEnabled,
                        soundEnabled = soundEnabled,
                        onClick = onEquals,
                        fontSize = 30,
                        testTag = "key_equals",
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                }
            }
        }
    }
}

private fun buildColoredExpression(
    expression: String,
    numberColor: Color,
    operatorColor: Color
): AnnotatedString {
    val operators = setOf('+', '-', '−', '×', '÷', '%', '^', '(', ')')
    return buildAnnotatedString {
        expression.forEach { ch ->
            if (ch in operators) {
                withStyle(SpanStyle(color = operatorColor, fontWeight = FontWeight.SemiBold)) {
                    append(if (ch == '×' || ch == '÷' || ch == '+' || ch == '-' || ch == '−') " $ch " else "$ch")
                }
            } else {
                withStyle(SpanStyle(color = numberColor)) {
                    append(ch)
                }
            }
        }
    }
}

@Composable
private fun Keycap3DButton(
    label: String,
    topColor: Color,
    bottomColor: Color,
    shadowColor: Color,
    contentColor: Color,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: Int = 25,
    icon: ImageVector? = null,
    iconContentDescription: String? = null,
    testTag: String? = null
) {
    val view = LocalView.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scaleAnim = remember { Animatable(1f) }
    val pressOverlayAlpha = remember { Animatable(0f) }

    val latestOnClick = rememberUpdatedState(onClick)
    val latestHaptics = rememberUpdatedState(hapticsEnabled)
    val latestSound = rememberUpdatedState(soundEnabled)

    val shape = remember { RoundedCornerShape(16.dp) }
    val bodyBrush = remember(topColor, bottomColor) {
        Brush.verticalGradient(colors = listOf(topColor, bottomColor))
    }
    val borderBrush = remember {
        Brush.verticalGradient(colors = listOf(KeyHighlightLight, KeyShadeBorder))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
            }
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .background(bodyBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .semantics {
                role = Role.Button
                onClick {
                    FeedbackUtils.performTapFeedback(view, context, latestHaptics.value, latestSound.value)
                    latestOnClick.value()
                    true
                }
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    // Trigger INSTANTLY on finger contact (zero wait for finger release!)
                    FeedbackUtils.performTapFeedback(view, context, latestHaptics.value, latestSound.value)
                    latestOnClick.value()
                    scope.launch {
                        scaleAnim.snapTo(0.93f)
                        pressOverlayAlpha.snapTo(0.18f)
                    }
                    waitForUpOrCancellation()
                    scope.launch {
                        scaleAnim.animateTo(1f, animationSpec = tween(durationMillis = 90))
                    }
                    scope.launch {
                        pressOverlayAlpha.animateTo(0f, animationSpec = tween(durationMillis = 120))
                    }
                }
            }
    ) {
        // GPU-only subtle flash overlay on tap (zero relayout)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = pressOverlayAlpha.value }
                .background(Color.White)
        )
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = iconContentDescription,
                tint = contentColor,
                modifier = Modifier.size(26.dp)
            )
        } else {
            Text(
                text = label,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = fontSize.sp,
                color = contentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
