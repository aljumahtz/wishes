package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GiftStyle
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonLid
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldStar
import com.example.ui.theme.HeartPink
import com.example.ui.theme.NightButton
import com.example.ui.theme.PineGreen
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

data class GiftPalette(
    val body: Color,
    val lid: Color,
    val ribbon: Color,
    val glow: Color
)

fun GiftStyle.palette(): GiftPalette = when (this) {
    GiftStyle.CRIMSON -> GiftPalette(
        body = CrimsonBright,
        lid = CrimsonLid,
        ribbon = GoldStar,
        glow = GoldStar
    )
    GiftStyle.GOLD -> GiftPalette(
        body = Color(0xFFD9A227),
        lid = GoldStar,
        ribbon = CrimsonPrimary,
        glow = GoldStar
    )
    GiftStyle.EMERALD -> GiftPalette(
        body = PineGreen,
        lid = Color(0xFF219663),
        ribbon = GoldStar,
        glow = Color(0xFF9DFF9D)
    )
    GiftStyle.ROSE -> GiftPalette(
        body = Color(0xFFD94A6E),
        lid = HeartPink,
        ribbon = CreamWhite,
        glow = HeartPink
    )
}

@Composable
fun MiniGiftBoxIcon(
    style: GiftStyle,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    selected: Boolean = false
) {
    val pal = style.palette()
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f

        if (selected) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(pal.glow.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(cx, h * 0.52f),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(cx, h * 0.52f)
            )
            drawCircle(
                color = GoldStar,
                radius = w * 0.46f,
                center = Offset(cx, h * 0.52f),
                style = Stroke(width = w * 0.055f)
            )
        }

        // Box body
        val bodyW = w * 0.56f
        val bodyH = h * 0.40f
        val bodyLeft = cx - bodyW / 2f
        val bodyTop = h * 0.44f
        drawRoundRect(
            color = pal.body,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRect(
            color = pal.ribbon,
            topLeft = Offset(cx - w * 0.06f, bodyTop),
            size = Size(w * 0.12f, bodyH)
        )

        // Box lid
        val lidW = w * 0.66f
        val lidH = h * 0.15f
        val lidLeft = cx - lidW / 2f
        val lidTop = bodyTop - lidH * 0.72f
        drawRoundRect(
            color = pal.lid,
            topLeft = Offset(lidLeft, lidTop),
            size = Size(lidW, lidH),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRect(
            color = pal.ribbon,
            topLeft = Offset(cx - w * 0.06f, lidTop),
            size = Size(w * 0.12f, lidH)
        )

        // Bow loops
        val bow = Path().apply {
            moveTo(cx, lidTop)
            cubicTo(cx - w * 0.24f, lidTop - h * 0.24f, cx - w * 0.26f, lidTop, cx, lidTop)
            cubicTo(cx + w * 0.26f, lidTop, cx + w * 0.24f, lidTop - h * 0.24f, cx, lidTop)
        }
        drawPath(
            path = bow,
            color = pal.ribbon,
            style = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun AnimatedLikeButton(
    count: Long,
    onLike: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val scaleAnim = remember { Animatable(1f) }
    val rotAnim = remember { Animatable(0f) }
    val burstAnim = remember { Animatable(0f) }
    var burstSeed by remember { mutableIntStateOf(0) }
    var locallyLiked by remember { mutableStateOf(false) }

    val heartPaint = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = android.graphics.Paint.Align.CENTER
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        // Rising heart particle burst drawn behind/around the pill
        if (burstAnim.value > 0.001f && burstAnim.value < 0.999f) {
            Canvas(modifier = Modifier.size(72.dp)) {
                val p = burstAnim.value
                val cx = size.width / 2f
                val cy = size.height / 2f
                val angles = listOf(-135.0, -108.0, -90.0, -72.0, -45.0, -155.0)
                angles.forEachIndexed { i, deg ->
                    val rad = Math.toRadians(deg + (burstSeed % 5) * 3.0)
                    val dist = p * (22f + (i % 3) * 8f) * density
                    val hx = cx + cos(rad).toFloat() * dist
                    val hy = cy + sin(rad).toFloat() * dist - p * 10f * density
                    val alpha = (1f - p).coerceIn(0f, 1f)
                    heartPaint.color = (if (i % 2 == 0) HeartPink else GoldStar)
                        .copy(alpha = alpha)
                        .toArgb()
                    heartPaint.textSize = (11f + (1f - p) * 5f) * density
                    drawContext.canvas.nativeCanvas.drawText("♥", hx, hy, heartPaint)
                }
            }
        }

        Surface(
            color = if (locallyLiked) CrimsonPrimary.copy(alpha = 0.85f) else NightButton.copy(alpha = 0.88f),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clickable {
                    locallyLiked = true
                    burstSeed++
                    onLike()
                    scope.launch {
                        scaleAnim.snapTo(1f)
                        scaleAnim.animateTo(
                            targetValue = 1.42f,
                            animationSpec = tween(durationMillis = 120)
                        )
                        scaleAnim.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                    scope.launch {
                        rotAnim.snapTo(0f)
                        rotAnim.animateTo(-16f, tween(80))
                        rotAnim.animateTo(12f, tween(90))
                        rotAnim.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                    }
                    scope.launch {
                        burstAnim.snapTo(0f)
                        burstAnim.animateTo(1f, tween(durationMillis = 680))
                        burstAnim.snapTo(0f)
                    }
                }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = if (locallyLiked || count > 0L) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_like_button),
                    tint = if (locallyLiked || count > 0L) HeartPink else CreamWhite,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            scaleX = scaleAnim.value
                            scaleY = scaleAnim.value
                            rotationZ = rotAnim.value
                        }
                )
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = CreamWhite,
                        fontSize = 14.sp
                    )
                )
            }
        }
    }
}

@Composable
fun TypewriterText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier,
    animEnabled: Boolean = true,
    charDelayMs: Long = 28L,
    startDelayMs: Long = 0L,
    showCursor: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    overflow: androidx.compose.ui.text.style.TextOverflow = androidx.compose.ui.text.style.TextOverflow.Clip
) {
    var visibleCount by remember(text, animEnabled) {
        mutableIntStateOf(if (animEnabled) 0 else text.length)
    }
    var cursorVisible by remember { mutableStateOf(true) }

    androidx.compose.runtime.LaunchedEffect(text, animEnabled, charDelayMs, startDelayMs) {
        if (!animEnabled || text.isEmpty()) {
            visibleCount = text.length
            return@LaunchedEffect
        }
        visibleCount = 0
        if (startDelayMs > 0L) kotlinx.coroutines.delay(startDelayMs)
        val step = if (text.length > 260) 2 else 1
        while (visibleCount < text.length) {
            visibleCount = (visibleCount + step).coerceAtMost(text.length)
            kotlinx.coroutines.delay(charDelayMs)
        }
    }

    val isTyping = animEnabled && visibleCount < text.length
    androidx.compose.runtime.LaunchedEffect(isTyping, showCursor) {
        if (!isTyping || !showCursor) {
            cursorVisible = false
            return@LaunchedEffect
        }
        while (true) {
            cursorVisible = true
            kotlinx.coroutines.delay(380L)
            cursorVisible = false
            kotlinx.coroutines.delay(320L)
        }
    }

    val shown = if (visibleCount >= text.length) {
        text
    } else {
        text.substring(0, visibleCount) + if (showCursor && cursorVisible) "│" else ""
    }

    Text(
        text = shown,
        style = style,
        modifier = modifier,
        maxLines = maxLines,
        overflow = overflow
    )
}

