package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.util.FeedbackUtils
import com.example.util.FormatUtils
import kotlinx.coroutines.delay

@Composable
fun AnimatedSplashScreen(
    isDarkTheme: Boolean = true,
    accentTheme: com.example.ui.theme.AppThemePreset = com.example.ui.theme.ThemeCatalog.defaultTheme,
    onFinished: () -> Unit
) {
    val bgColor = if (isDarkTheme) Color(0xFF0E1720) else Color(0xFFF3F5F8)
    val titleColor = if (isDarkTheme) Color(0xFFFFFFFF) else Color(0xFF0C141E)
    val subtitleColor = if (isDarkTheme) Color(0xFF8EA3B8) else Color(0xFF526273)
    val footerColor = if (isDarkTheme) Color(0xFF647A91) else Color(0xFF7B8C9E)
    val trackColor = if (isDarkTheme) Color(0xFF1D2C3C) else Color(0xFFDCE3EB)
    val shadowColor = if (isDarkTheme) Color.Black else Color(0xFF1D2D3E)

    // Vertical drop position (in dp): starts high above (-240dp), drops & bounces twice!
    val dropOffsetY = remember { Animatable(-240f) }
    val squashX = remember { Animatable(0.92f) }
    val squashY = remember { Animatable(1.08f) }
    val emblemAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        emblemAlpha.animateTo(1f, tween(110))
    }

    // Exact double-bounce gravity choreography (Do baar tappa!)
    LaunchedEffect(Unit) {
        dropOffsetY.animateTo(
            targetValue = 0f,
            animationSpec = keyframes {
                durationMillis = 820
                -240f at 0 using FastOutLinearInEasing   // Accelerating free-fall from top
                0f at 260 using LinearOutSlowInEasing    // Hit #1
                -92f at 410 using FastOutLinearInEasing  // Bounce #1 peak (Pehla tappa)
                0f at 550 using LinearOutSlowInEasing    // Hit #2
                -30f at 660 using FastOutLinearInEasing  // Bounce #2 peak (Doosra tappa)
                0f at 760                                // Final soft landing
                0f at 820
            }
        )
    }

    // Matching squash-and-stretch at each impact so the bounce feels alive & elastic
    LaunchedEffect(Unit) {
        squashX.animateTo(
            targetValue = 1f,
            animationSpec = keyframes {
                durationMillis = 820
                0.90f at 0
                0.90f at 230
                1.24f at 270   // Impact #1 squash wide
                0.94f at 350   // Rebound stretch
                0.98f at 410
                1.13f at 555   // Impact #2 softer squash
                0.97f at 625
                1.04f at 765   // Final subtle settle
                1.0f at 820
            }
        )
    }

    LaunchedEffect(Unit) {
        squashY.animateTo(
            targetValue = 1f,
            animationSpec = keyframes {
                durationMillis = 820
                1.12f at 0
                1.12f at 230
                0.76f at 270   // Impact #1 squash flat
                1.08f at 350   // Rebound stretch tall
                1.02f at 410
                0.87f at 555   // Impact #2 softer squash
                1.04f at 625
                0.96f at 765   // Final subtle settle
                1.0f at 820
            }
        )
    }

    LaunchedEffect(Unit) {
        delay(270L) // Reveal title right on first impact
        textAlpha.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(1020, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(Unit) {
        delay(1100L)
        onFinished()
    }

    // Dynamic shadow factor: 0f when high in the air, 1f when touching the ground
    val groundProximity = (1f - ((-dropOffsetY.value) / 240f)).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            // 2x2 Keycap Emblem dropping from above and bouncing twice
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                // Dynamic ground shadow ellipse under the bouncing emblem
                Box(
                    modifier = Modifier
                        .width(92.dp)
                        .height(10.dp)
                        .graphicsLayer {
                            scaleX = 0.28f + (groundProximity * 0.78f)
                            scaleY = 0.45f + (groundProximity * 0.55f)
                            alpha = (if (isDarkTheme) 0.55f else 0.22f) * groundProximity
                        }
                        .clip(CircleShape)
                        .background(shadowColor)
                )

                // Dropping & squashing emblem anchored at bottom center
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .padding(bottom = 5.dp)
                        .graphicsLayer {
                            translationY = dropOffsetY.value * density
                            scaleX = squashX.value
                            scaleY = squashY.value
                            transformOrigin = TransformOrigin(0.5f, 1f)
                            alpha = emblemAlpha.value
                        }
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SplashKeyTile(
                            symbol = "+",
                            topColor = if (isDarkTheme) accentTheme.digitKeyTopDark else accentTheme.digitKeyTopLight,
                            bottomColor = if (isDarkTheme) accentTheme.digitKeyBottomDark else accentTheme.digitKeyBottomLight,
                            symbolColor = Color.White,
                            scaleValue = 1f
                        )
                        SplashKeyTile(
                            symbol = "−",
                            topColor = accentTheme.opKeyTop,
                            bottomColor = accentTheme.opKeyBottom,
                            symbolColor = accentTheme.opKeyText,
                            scaleValue = 1f
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SplashKeyTile(
                            symbol = "×",
                            topColor = accentTheme.opKeyTop,
                            bottomColor = accentTheme.opKeyBottom,
                            symbolColor = accentTheme.opKeyText,
                            scaleValue = 1f
                        )
                        SplashKeyTile(
                            symbol = "=",
                            topColor = accentTheme.eqKeyTop,
                            bottomColor = accentTheme.eqKeyBottom,
                            symbolColor = accentTheme.eqKeyText,
                            scaleValue = 1f
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Calculator Pro Max",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                letterSpacing = 0.2.sp,
                color = titleColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Smart Calculations. Powerful Results.",
                style = MaterialTheme.typography.bodySmall,
                color = subtitleColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Sleek thin animated loading bar
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(trackColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(accentTheme.opKeyTop, accentTheme.eqKeyTop)
                            )
                        )
                )
            }
        }

        Text(
            text = "POWERED BY AJIT TECHNOLOGIES",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = footerColor,
            letterSpacing = 1.4.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 34.dp)
                .alpha(textAlpha.value)
        )
    }
}

@Composable
private fun SplashKeyTile(
    symbol: String,
    topColor: Color,
    bottomColor: Color,
    symbolColor: Color,
    scaleValue: Float
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .scale(scaleValue.coerceIn(0f, 1.15f))
            .size(44.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.22f),
                shape = shape
            )
    ) {
        Text(
            text = symbol,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = symbolColor
        )
    }
}

@Composable
fun TactileCalcKey(
    label: String,
    containerColor: Color,
    contentColor: Color,
    hapticsEnabled: Boolean,
    soundEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 22.sp,
    useMonospace: Boolean = true,
    borderColor: Color? = null,
    testTag: String? = null
) {
    val view = LocalView.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scaleAnim = remember { Animatable(1f) }
    val latestOnClick = rememberUpdatedState(onClick)
    val latestHaptics = rememberUpdatedState(hapticsEnabled)
    val latestSound = rememberUpdatedState(soundEnabled)

    val shape = remember { RoundedCornerShape(18.dp) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
            }
            .clip(shape)
            .background(containerColor)
            .then(
                if (borderColor != null) Modifier.border(1.dp, borderColor, shape) else Modifier
            )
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
                    FeedbackUtils.performTapFeedback(view, context, latestHaptics.value, latestSound.value)
                    latestOnClick.value()
                    scope.launch { scaleAnim.snapTo(0.93f) }
                    waitForUpOrCancellation()
                    scope.launch { scaleAnim.animateTo(1f, tween(85)) }
                }
            }
            .padding(4.dp)
    ) {
        Text(
            text = label,
            fontFamily = if (useMonospace) JetBrainsMonoFontFamily else SpaceGroteskFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize,
            color = contentColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun FinanceInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    prefix: String? = null,
    suffix: String? = null,
    errorText: String? = null,
    testTag: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = { incoming ->
            val filtered = incoming.filter { it.isDigit() || it == '.' || it == '-' }
            if (filtered.count { it == '.' } <= 1 && filtered.count { it == '-' } <= 1) {
                onValueChange(filtered)
            }
        },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        prefix = prefix?.let { { Text(it, fontFamily = JetBrainsMonoFontFamily) } },
        suffix = suffix?.let { { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) } },
        isError = errorText != null,
        supportingText = errorText?.let { { Text(it) } },
        singleLine = true,
        textStyle = MaterialTheme.typography.titleMedium.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    )
}

@Composable
fun BreakdownDonutCard(
    title: String,
    primaryLabel: String,
    primaryAmount: Double,
    primaryColor: Color,
    secondaryLabel: String,
    secondaryAmount: Double,
    secondaryColor: Color,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val total = (primaryAmount + secondaryAmount).coerceAtLeast(0.0001)
    val primaryFraction by animateFloatAsState(
        targetValue = (primaryAmount / total).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "donut_sweep"
    )
    val secondaryPct = ((secondaryAmount / total) * 100.0).coerceIn(0.0, 100.0)
    val primaryPct = 100.0 - secondaryPct

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(124.dp)
                ) {
                    val trackColor = MaterialTheme.colorScheme.outlineVariant
                    Canvas(modifier = Modifier.size(116.dp)) {
                        val strokeWidth = 18.dp.toPx()
                        val diameter = size.minDimension - strokeWidth
                        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                        val arcSize = Size(diameter, diameter)

                        // Track
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth)
                        )
                        // Primary slice
                        drawArc(
                            color = primaryColor,
                            startAngle = -90f,
                            sweepAngle = primaryFraction * 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                        // Secondary slice
                        drawArc(
                            color = secondaryColor,
                            startAngle = -90f + primaryFraction * 360f,
                            sweepAngle = (1f - primaryFraction) * 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${primaryPct.toInt()}%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = primaryColor
                        )
                        Text(
                            text = primaryLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(20.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    LegendRow(
                        color = primaryColor,
                        label = "$primaryLabel (${FormatUtils.formatDecimal(primaryPct, 1)}%)",
                        value = FormatUtils.formatMoney(primaryAmount, currencySymbol)
                    )
                    LegendRow(
                        color = secondaryColor,
                        label = "$secondaryLabel (${FormatUtils.formatDecimal(secondaryPct, 1)}%)",
                        value = FormatUtils.formatMoney(secondaryAmount, currencySymbol)
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendRow(color: Color, label: String, value: String) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 18.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ResultMetricRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    isBold: Boolean = false
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = if (isBold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (isBold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = if (isBold) 16.sp else 14.sp,
            color = valueColor,
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun ResultActionRow(
    onReset: (() -> Unit)? = null,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onSave: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        if (onReset != null) {
            OutlinedButton(
                onClick = onReset,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("reset_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reset", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset", maxLines = 1)
            }
        }
        FilledTonalButton(
            onClick = onCopy,
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("copy_button")
        ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Copy", maxLines = 1)
        }
        FilledTonalButton(
            onClick = onShare,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("share_button")
        ) {
            Icon(Icons.Rounded.Share, contentDescription = "Share", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Share", maxLines = 1)
        }
    }
    if (onSave != null) {
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onSave,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_history_button")
        ) {
            Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save to History", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save to History")
        }
    }
}

@Composable
fun DeveloperFooterBanner() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = "POWERED BY AJIT TECHNOLOGIES",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
            letterSpacing = 1.2.sp
        )
    }
}
