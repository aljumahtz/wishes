package com.example.scene

import android.graphics.Paint
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.data.GiftStyle
import com.example.ui.palette
import com.example.ui.theme.AntlerTan
import com.example.ui.theme.BootDark
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CrimsonSleigh
import com.example.ui.theme.DeerBrown
import com.example.ui.theme.GoldStar
import com.example.ui.theme.HeartPink
import com.example.ui.theme.HillFarBlue
import com.example.ui.theme.MoonGlow
import com.example.ui.theme.NightShadow
import com.example.ui.theme.NightSkyBase
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.OrnamentBlue
import com.example.ui.theme.OrnamentRed
import com.example.ui.theme.PaperCream
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SackBrown
import com.example.ui.theme.SnowNear
import com.example.ui.theme.SparkMint
import com.example.ui.theme.TrunkBrown
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawAuroraAndStars(state: ChristmasSceneState, t: Float) {
    // Subtle shimmering winter aurora ribbons high in the sky
    val wave = if (state.animEnabled) sin(t * 0.45f) * 18f else 0f
    val auroraPath = Path().apply {
        moveTo(-400f, 150f + wave)
        quadraticTo(-80f, 80f - wave, 190f, 135f + wave * 0.6f)
        quadraticTo(450f, 185f - wave * 0.5f, 820f, 95f + wave)
        lineTo(820f, 220f)
        quadraticTo(440f, 260f - wave, 180f, 200f + wave)
        quadraticTo(-100f, 160f - wave, -400f, 235f)
        close()
    }
    drawPath(
        path = auroraPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                SparkMint.copy(alpha = 0.08f),
                OrnamentBlue.copy(alpha = 0.09f),
                Color.Transparent
            ),
            startY = 60f,
            endY = 260f
        )
    )

    // Twinkling starfield
    for (star in state.stars) {
        val alpha = if (star.twinkles && state.animEnabled) {
            0.25f + 0.75f * (0.5f + 0.5f * sin(t * 1.9f + star.phase))
        } else 0.9f
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = star.r,
            center = Offset(star.x, star.y)
        )
        if (star.r > 1.55f && alpha > 0.72f) {
            val glow = star.r * 3.1f
            drawLine(
                color = CreamWhite.copy(alpha = alpha * 0.45f),
                start = Offset(star.x - glow, star.y),
                end = Offset(star.x + glow, star.y),
                strokeWidth = 0.8f
            )
            drawLine(
                color = CreamWhite.copy(alpha = alpha * 0.45f),
                start = Offset(star.x, star.y - glow),
                end = Offset(star.x, star.y + glow),
                strokeWidth = 0.8f
            )
        }
    }
}

internal fun DrawScope.drawMoon(t: Float, animEnabled: Boolean) {
    val pulse = if (animEnabled) 1f + sin(t * 0.8f) * 0.06f else 1f
    val center = Offset(320f, 118f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                MoonGlow.copy(alpha = 0.30f),
                OrnamentBlue.copy(alpha = 0.08f),
                Color.Transparent
            ),
            center = center,
            radius = 92f * pulse
        ),
        radius = 92f * pulse,
        center = center
    )
    drawCircle(color = MoonGlow, radius = 33f, center = center)
    drawCircle(color = NightSkyBase.copy(alpha = 0.24f), radius = 29f, center = Offset(308f, 110f))
}

internal fun DrawScope.drawHills() {
    // Distant misty mountain range
    val distant = Path().apply {
        moveTo(-800f, 470f)
        quadraticTo(-350f, 390f, 20f, 465f)
        quadraticTo(240f, 495f, 480f, 445f)
        quadraticTo(760f, 385f, 1200f, 475f)
        lineTo(1200f, 1000f)
        lineTo(-800f, 1000f)
        close()
    }
    drawPath(
        distant,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF42598C), Color(0xFF283A6B)),
            startY = 390f,
            endY = 560f
        )
    )

    // Mid snowy hill
    val farHill = Path().apply {
        moveTo(-800f, 505f)
        quadraticTo(-200f, 452f, 95f, 504f)
        quadraticTo(295f, 526f, 520f, 484f)
        quadraticTo(780f, 438f, 1200f, 505f)
        lineTo(1200f, 1000f)
        lineTo(-800f, 1000f)
        close()
    }
    drawPath(
        farHill,
        brush = Brush.verticalGradient(
            colors = listOf(HillFarBlue.copy(alpha = 0.95f), Color(0xFF6B84BC)),
            startY = 450f,
            endY = 560f
        )
    )

    // Near snowy foreground ground with soft moonlight sheen
    val nearHill = Path().apply {
        moveTo(-800f, 532f)
        quadraticTo(10f, 508f, 205f, 536f)
        quadraticTo(600f, 558f, 1200f, 526f)
        lineTo(1200f, 1000f)
        lineTo(-800f, 1000f)
        close()
    }
    drawPath(
        nearHill,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFF3F7FF), SnowNear, Color(0xFFC8D7F5)),
            startY = 508f,
            endY = 640f
        )
    )

    // Warm golden ambient ground reflection under tree, gift & Neema portrait
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(GoldStar.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(ChristmasSceneState.TREE_X, ChristmasSceneState.TREE_Y + 6f),
            radius = 95f
        ),
        topLeft = Offset(ChristmasSceneState.TREE_X - 95f, ChristmasSceneState.TREE_Y - 12f),
        size = Size(190f, 38f)
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(GoldStar.copy(alpha = 0.24f), Color.Transparent),
            center = Offset(ChristmasSceneState.NEEMA_PHOTO_X, ChristmasSceneState.TREE_Y + 8f),
            radius = 74f
        ),
        topLeft = Offset(ChristmasSceneState.NEEMA_PHOTO_X - 74f, ChristmasSceneState.TREE_Y - 10f),
        size = Size(148f, 34f)
    )
}

internal fun DrawScope.drawChristmasTree(state: ChristmasSceneState, t: Float) {
    val animEnabled = state.animEnabled
    translate(left = ChristmasSceneState.TREE_X, top = ChristmasSceneState.TREE_Y) {
        // Tree ground shadow
        drawOval(
            color = NightShadow.copy(alpha = 0.22f),
            topLeft = Offset(-82f, -6f),
            size = Size(164f, 22f)
        )

        // Trunk with subtle bark highlight
        drawRect(color = TrunkBrown, topLeft = Offset(-12f, -32f), size = Size(24f, 34f))
        drawRect(color = Color(0xFF8B5836), topLeft = Offset(-4f, -32f), size = Size(6f, 34f))

        // Layered pine tiers for lush realistic depth
        val tierColors = listOf(Color(0xFF0E4F33), PineGreen, Color(0xFF1E8558))
        val backPine = Path().apply {
            moveTo(0f, -264f)
            lineTo(44f, -182f); lineTo(24f, -182f)
            lineTo(66f, -112f); lineTo(38f, -112f)
            lineTo(88f, -22f); lineTo(-88f, -22f)
            lineTo(-38f, -112f); lineTo(-66f, -112f)
            lineTo(-24f, -182f); lineTo(-44f, -182f)
            close()
        }
        drawPath(backPine, color = tierColors[0])

        val midPine = Path().apply {
            moveTo(0f, -258f)
            lineTo(38f, -186f); lineTo(20f, -186f)
            lineTo(58f, -118f); lineTo(32f, -118f)
            lineTo(78f, -28f); lineTo(-78f, -28f)
            lineTo(-32f, -118f); lineTo(-58f, -118f)
            lineTo(-20f, -186f); lineTo(-38f, -186f)
            close()
        }
        drawPath(midPine, color = tierColors[1])

        // Soft snow-dusted bough tips
        val snowTips = listOf(
            Offset(-38f, -184f), Offset(38f, -184f),
            Offset(-58f, -114f), Offset(58f, -114f),
            Offset(-78f, -25f), Offset(78f, -25f)
        )
        snowTips.forEach { tip ->
            drawOval(
                color = CreamWhite.copy(alpha = 0.72f),
                topLeft = Offset(tip.x - 10f, tip.y - 3f),
                size = Size(20f, 6f)
            )
        }

        // Golden tinsel garlands
        val garland = Path().apply {
            moveTo(-36f, -172f); quadraticTo(0f, -148f, 40f, -182f)
            moveTo(-54f, -104f); quadraticTo(0f, -74f, 56f, -116f)
            moveTo(-68f, -46f); quadraticTo(6f, -24f, 66f, -58f)
        }
        drawPath(garland, color = GoldStar.copy(alpha = 0.85f), style = Stroke(width = 2.8f, cap = StrokeCap.Round))

        // Animated glowing Christmas fairy lights fading smoothly in/out
        val fairyLights = listOf(
            Triple(-26f, -162f, GoldStar), Triple(-8f, -154f, OrnamentRed),
            Triple(12f, -159f, OrnamentBlue), Triple(29f, -170f, GoldStar),
            Triple(-42f, -94f, HeartPink), Triple(-18f, -84f, GoldStar),
            Triple(8f, -82f, SparkMint), Triple(32f, -92f, OrnamentRed),
            Triple(48f, -106f, GoldStar), Triple(-54f, -40f, OrnamentBlue),
            Triple(-26f, -34f, GoldStar), Triple(2f, -33f, HeartPink),
            Triple(28f, -40f, SparkMint), Triple(52f, -49f, GoldStar)
        )
        fairyLights.forEachIndexed { idx, (lx, ly, col) ->
            val glow = if (animEnabled) 0.35f + 0.65f * (0.5f + 0.5f * sin(t * 2.4f + idx * 0.9f)) else 0.9f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(col.copy(alpha = 0.65f * glow), Color.Transparent),
                    center = Offset(lx, ly),
                    radius = 12f
                ),
                radius = 12f,
                center = Offset(lx, ly)
            )
            drawCircle(color = col.copy(alpha = 0.6f + 0.4f * glow), radius = 2.6f, center = Offset(lx, ly))
        }

        // Clickable ornaments with bright specular shine and tap pulse!
        state.ornaments.forEach { orn ->
            val twinkle = if (animEnabled) 0.68f + 0.32f * (0.5f + 0.5f * sin(t * 2.2f + orn.phase)) else 0.95f
            val r = orn.radius * (1f + orn.pulse * 0.55f)
            val center = Offset(orn.relX, orn.relY)
            if (orn.pulse > 0.02f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orn.color.copy(alpha = 0.85f * orn.pulse), Color.Transparent),
                        center = center,
                        radius = r * 3.4f
                    ),
                    radius = r * 3.4f,
                    center = center
                )
            }
            drawCircle(
                color = orn.color.copy(alpha = (twinkle + orn.pulse * 0.3f).coerceAtMost(1f)),
                radius = r,
                center = center
            )
            drawCircle(
                color = CreamWhite.copy(alpha = 0.72f),
                radius = r * 0.32f,
                center = Offset(center.x - r * 0.32f, center.y - r * 0.32f)
            )
        }

        // Top star glow + slowly pulsing rays
        val starPulse = if (animEnabled) 0.78f + 0.22f * sin(t * 2.1f) else 1f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(GoldStar.copy(alpha = 0.72f * starPulse), Color.Transparent),
                center = Offset(0f, -264f),
                radius = 40f * starPulse
            ),
            radius = 40f * starPulse,
            center = Offset(0f, -264f)
        )
        rotate(degrees = if (animEnabled) sin(t * 1.4f) * 4f else 0f, pivot = Offset(0f, -264f)) {
            val starPath = Path().apply {
                moveTo(0f, -292f); lineTo(7f, -273f); lineTo(27f, -271f)
                lineTo(12f, -258f); lineTo(17f, -238f); lineTo(0f, -249f)
                lineTo(-17f, -238f); lineTo(-12f, -258f); lineTo(-27f, -271f)
                lineTo(-7f, -273f); close()
            }
            drawPath(starPath, color = GoldStar.copy(alpha = 0.8f + 0.2f * starPulse))
            drawCircle(color = CreamWhite, radius = 5f, center = Offset(0f, -264f))
        }
    }

    // Draw clickable wrapped presents around the base of the tree
    state.treePresents.forEach { box ->
        val bounceY = -sin(box.bounce * PI.toFloat()) * 14f
        translate(left = box.x, top = box.y + bounceY) {
            drawOval(
                color = NightShadow.copy(alpha = 0.24f),
                topLeft = Offset(-box.width * 0.52f, -3f),
                size = Size(box.width * 1.04f, 8f)
            )
            drawRoundRect(
                color = box.bodyColor,
                topLeft = Offset(-box.width / 2f, -box.height),
                size = Size(box.width, box.height),
                cornerRadius = CornerRadius(2.5f, 2.5f)
            )
            drawRect(
                color = box.ribbonColor,
                topLeft = Offset(-3f, -box.height),
                size = Size(6f, box.height)
            )
            drawRoundRect(
                color = box.lidColor,
                topLeft = Offset(-box.width / 2f - 2.5f, -box.height - 6f),
                size = Size(box.width + 5f, 8f),
                cornerRadius = CornerRadius(2.5f, 2.5f)
            )
            drawRect(
                color = box.ribbonColor,
                topLeft = Offset(-3f, -box.height - 6f),
                size = Size(6f, 8f)
            )
            val bow = Path().apply {
                moveTo(0f, -box.height - 6f)
                cubicTo(-12f, -box.height - 19f, -15f, -box.height - 6f, 0f, -box.height - 6f)
                cubicTo(15f, -box.height - 6f, 12f, -box.height - 19f, 0f, -box.height - 6f)
            }
            drawPath(bow, color = box.ribbonColor, style = Stroke(width = 2.6f, cap = StrokeCap.Round))
        }
    }
}

/**
 * Renders Neema's EXACT original uploaded photograph inside an illuminated golden winter frame
 * on the right side of the snowy stage so Santa walks toward her and offers her gift!
 */
internal fun DrawScope.drawNeemaPortrait(
    photo: ImageBitmap?,
    t: Float,
    animEnabled: Boolean,
    labelPaint: Paint
) {
    val cx = ChristmasSceneState.NEEMA_PHOTO_X
    val cy = ChristmasSceneState.NEEMA_PHOTO_Y
    val w = ChristmasSceneState.NEEMA_PHOTO_W
    val h = ChristmasSceneState.NEEMA_PHOTO_H
    val glow = if (animEnabled) 0.72f + 0.28f * sin(t * 2.2f) else 0.9f

    translate(left = cx, top = cy) {
        // Warm golden aura around Neema's portrait
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(GoldStar.copy(alpha = 0.34f * glow), HeartPink.copy(alpha = 0.14f), Color.Transparent),
                center = Offset.Zero,
                radius = 78f
            ),
            radius = 78f,
            center = Offset.Zero
        )

        // Small snowy pedestal stand
        drawRoundRect(
            color = NightSkyBase.copy(alpha = 0.55f),
            topLeft = Offset(-w / 2f - 4f, h / 2f - 2f),
            size = Size(w + 8f, 14f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawOval(
            color = CreamWhite.copy(alpha = 0.8f),
            topLeft = Offset(-w / 2f - 8f, h / 2f + 6f),
            size = Size(w + 16f, 10f)
        )

        // Outer golden decorative frame
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(GoldStar, Color(0xFFD99E26), CreamWhite, GoldStar),
                start = Offset(-w / 2f, -h / 2f),
                end = Offset(w / 2f, h / 2f)
            ),
            topLeft = Offset(-w / 2f - 5f, -h / 2f - 5f),
            size = Size(w + 10f, h + 10f),
            cornerRadius = CornerRadius(12f, 12f)
        )

        // Original photo clipped inside rounded frame (center-crop preserving aspect ratio)
        val photoClip = Path().apply {
            addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    rect = Rect(-w / 2f, -h / 2f, w / 2f, h / 2f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            )
        }
        clipPath(photoClip) {
            if (photo != null) {
                val srcW = photo.width
                val srcH = photo.height
                val targetRatio = w / h
                val srcRatio = srcW.toFloat() / srcH.toFloat().coerceAtLeast(1f)
                val cropW: Int
                val cropH: Int
                val cropX: Int
                val cropY: Int
                if (srcRatio > targetRatio) {
                    cropH = srcH
                    cropW = (srcH * targetRatio).toInt()
                    cropX = (srcW - cropW) / 2
                    cropY = 0
                } else {
                    cropW = srcW
                    cropH = (srcW / targetRatio).toInt()
                    cropX = 0
                    // Bias slightly upward to keep her head & expression framed cleanly
                    cropY = ((srcH - cropH) * 0.15f).toInt().coerceAtLeast(0)
                }
                drawImage(
                    image = photo,
                    srcOffset = IntOffset(cropX, cropY),
                    srcSize = IntSize(cropW, cropH),
                    dstOffset = IntOffset((-w / 2f).toInt(), (-h / 2f).toInt()),
                    dstSize = IntSize(w.toInt(), h.toInt())
                )
            } else {
                drawRect(color = CrimsonPrimary, topLeft = Offset(-w / 2f, -h / 2f), size = Size(w, h))
            }
        }

        // Inner thin crimson accent border
        drawRoundRect(
            color = CrimsonPrimary,
            topLeft = Offset(-w / 2f, -h / 2f),
            size = Size(w, h),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(width = 1.6f)
        )

        // Festive red bow accent on top of her portrait frame
        val bow = Path().apply {
            moveTo(0f, -h / 2f - 5f)
            cubicTo(-16f, -h / 2f - 18f, -18f, -h / 2f - 2f, 0f, -h / 2f - 5f)
            cubicTo(18f, -h / 2f - 2f, 16f, -h / 2f - 18f, 0f, -h / 2f - 5f)
        }
        drawPath(bow, color = CrimsonBright, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        drawCircle(color = GoldStar, radius = 3.2f, center = Offset(0f, -h / 2f - 5f))

        // Crisp nameplate badge
        drawRoundRect(
            color = NightSkyDeep.copy(alpha = 0.85f),
            topLeft = Offset(-32f, h / 2f - 14f),
            size = Size(64f, 18f),
            cornerRadius = CornerRadius(9f, 9f)
        )
        drawRoundRect(
            color = GoldStar,
            topLeft = Offset(-32f, h / 2f - 14f),
            size = Size(64f, 18f),
            cornerRadius = CornerRadius(9f, 9f),
            style = Stroke(width = 1.2f)
        )
        drawContext.canvas.nativeCanvas.drawText("Neema ♥", 0f, h / 2f - 1f, labelPaint)
    }
}

/**
 * Large red & gold special gift box with golden ribbon untie animation,
 * animated red bow flying off, hinging lid, and golden skyward light beam!
 */
internal fun DrawScope.drawGiftBox(
    state: ChristmasSceneState,
    photo: ImageBitmap?,
    t: Float
) {
    val pal = state.activeGiftStyle.palette()
    val floatY = state.giftFloatOffset
    translate(left = ChristmasSceneState.GIFT_X, top = ChristmasSceneState.GIFT_Y + floatY) {
        // Ground shadow (softens gently while floating)
        drawOval(
            color = NightShadow.copy(alpha = (0.28f + floatY * 0.01f).coerceIn(0.10f, 0.30f)),
            topLeft = Offset(-32f, -4f - floatY * 0.7f),
            size = Size(64f, 12f)
        )

        // Magical glowing aura pulse while presented
        if (state.giftGlowing) {
            val glow = if (state.animEnabled) 0.5f + 0.5f * sin(t * 3.1f) else 0.8f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(pal.glow.copy(alpha = 0.42f + 0.45f * glow), Color.Transparent),
                    center = Offset(0f, -26f),
                    radius = 58f + 18f * glow
                ),
                radius = 58f + 18f * glow,
                center = Offset(0f, -26f)
            )
        }

        // Golden light beam emerging from opened box
        val beam = state.giftLightBeamProgress
        if (beam > 0.02f) {
            val beamPath = Path().apply {
                moveTo(-24f, -38f)
                lineTo(-78f * beam, -240f * beam)
                lineTo(78f * beam, -240f * beam)
                lineTo(24f, -38f)
                close()
            }
            drawPath(
                path = beamPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        GoldStar.copy(alpha = 0.25f * beam),
                        CreamWhite.copy(alpha = 0.65f * beam)
                    ),
                    startY = -240f * beam,
                    endY = -38f
                )
            )
        }

        // Box body (red & gold festive wrapping)
        val bw = 58f
        val bh = 40f
        drawRoundRect(
            color = pal.body,
            topLeft = Offset(-bw / 2f, -bh),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Subtle gold diagonal sheen stripes
        drawLine(
            color = GoldStar.copy(alpha = 0.22f),
            start = Offset(-bw / 2f + 6f, -bh),
            end = Offset(-bw / 2f + 18f, 0f),
            strokeWidth = 3f
        )
        drawLine(
            color = GoldStar.copy(alpha = 0.22f),
            start = Offset(bw / 2f - 18f, -bh),
            end = Offset(bw / 2f - 6f, 0f),
            strokeWidth = 3f
        )

        // Vertical golden ribbon (untying smoothly)
        val untie = state.ribbonUntieProgress
        if (untie < 0.99f) {
            val ribAlpha = (1f - untie * 0.7f).coerceIn(0f, 1f)
            drawRect(
                color = pal.ribbon.copy(alpha = ribAlpha),
                topLeft = Offset(-6f - untie * 18f, -bh + untie * 14f),
                size = Size(6f, bh * (1f - untie * 0.45f))
            )
            drawRect(
                color = pal.ribbon.copy(alpha = ribAlpha),
                topLeft = Offset(0f + untie * 18f, -bh + untie * 14f),
                size = Size(6f, bh * (1f - untie * 0.45f))
            )
        }

        // Original photo peeking right out of the open box!
        if (state.giftLidProgress > 0.15f && photo != null) {
            val rise = ((state.giftLidProgress - 0.15f) / 0.85f).coerceIn(0f, 1f)
            val pw = 36f
            val ph = 46f
            val py = -bh + 12f - rise * 44f
            drawRoundRect(
                color = GoldStar,
                topLeft = Offset(-pw / 2f - 2.5f, py - 2.5f),
                size = Size(pw + 5f, ph + 5f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawImage(
                image = photo,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(photo.width, photo.height),
                dstOffset = IntOffset((-pw / 2f).toInt(), py.toInt()),
                dstSize = IntSize(pw.toInt(), ph.toInt())
            )
        }

        // Animated lid
        val p = state.giftLidProgress
        withTransform({
            translate(left = -30f * p, top = -48f * p)
            rotate(degrees = -42f * p, pivot = Offset(-bw / 2f, -bh))
        }) {
            drawRoundRect(
                color = pal.lid,
                topLeft = Offset(-bw / 2f - 4f, -bh - 12f),
                size = Size(bw + 8f, 14f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRect(
                color = pal.ribbon.copy(alpha = (1f - untie * 0.8f).coerceIn(0f, 1f)),
                topLeft = Offset(-6f, -bh - 12f),
                size = Size(12f, 14f)
            )
        }

        // Animated red bow (flies & spins away realistically!)
        val bf = state.bowFlyProgress
        val bowColor = if (state.activeGiftStyle == GiftStyle.CRIMSON) Color(0xFFFF2442) else pal.ribbon
        val bowAlpha = (1f - bf * 0.92f).coerceIn(0f, 1f)
        if (bowAlpha > 0.02f) {
            withTransform({
                translate(left = bf * 48f, top = -bf * 95f - untie * 10f)
                rotate(degrees = bf * 145f, pivot = Offset(0f, -bh - 12f))
                scale(scaleX = 1f + bf * 0.15f, scaleY = 1f + bf * 0.15f, pivot = Offset(0f, -bh - 12f))
            }) {
                val bow = Path().apply {
                    moveTo(0f, -bh - 12f)
                    cubicTo(-26f, -bh - 38f, -34f, -bh - 12f, 0f, -bh - 12f)
                    cubicTo(34f, -bh - 12f, 26f, -bh - 38f, 0f, -bh - 12f)
                }
                drawPath(bow, color = bowColor.copy(alpha = bowAlpha), style = Stroke(width = 6f, cap = StrokeCap.Round))
                // Center knot
                drawCircle(color = GoldStar.copy(alpha = bowAlpha), radius = 5f, center = Offset(0f, -bh - 12f))
                // Streaming ribbon tails
                val tails = Path().apply {
                    moveTo(-3f, -bh - 10f); quadraticTo(-14f, -bh - 2f - untie * 8f, -20f - untie * 10f, -bh + 4f)
                    moveTo(3f, -bh - 10f); quadraticTo(14f, -bh - 2f - untie * 8f, 20f + untie * 10f, -bh + 4f)
                }
                drawPath(tails, color = bowColor.copy(alpha = bowAlpha), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
            }
        }
    }
}

internal fun DrawScope.drawCard(
    title: String,
    textPaint: Paint,
    heartPaint: Paint
) {
    withTransform({
        translate(left = ChristmasSceneState.CARD_X, top = ChristmasSceneState.CARD_Y)
        rotate(degrees = -7f, pivot = Offset.Zero)
    }) {
        drawRoundRect(
            color = PaperCream,
            topLeft = Offset(-40f, -27f),
            size = Size(80f, 52f),
            cornerRadius = CornerRadius(5f, 5f)
        )
        drawRoundRect(
            color = CrimsonPrimary,
            topLeft = Offset(-40f, -27f),
            size = Size(80f, 52f),
            cornerRadius = CornerRadius(5f, 5f),
            style = Stroke(width = 3.8f)
        )
        drawContext.canvas.nativeCanvas.drawText(title, 0f, -5f, textPaint)
        drawContext.canvas.nativeCanvas.drawText("♥", 0f, 16f, heartPaint)
    }
}

internal fun DrawScope.drawSleigh(state: ChristmasSceneState, t: Float) {
    val u = state.sleighProgress
    val x = -270f + u * 760f
    val y = state.sleighY - sin(u * PI.toFloat()) * 52f + sin(t * 4f) * 7f
    val angle = -cos(u * PI.toFloat()) * 8f

    withTransform({
        translate(left = x, top = y)
        rotate(degrees = angle, pivot = Offset.Zero)
        scale(scaleX = 0.85f, scaleY = 0.85f, pivot = Offset.Zero)
    }) {
        drawReindeer(150f, 8f, t, 0)
        drawReindeer(215f, -8f, t, 4)

        val reins = Path().apply {
            moveTo(75f, -22f)
            quadraticTo(150f, 8f + sin(t * 9f) * 9f, 240f, -25f)
        }
        drawPath(reins, color = GoldStar, style = Stroke(width = 2f))
        drawCircle(color = SackBrown, radius = 23f, center = Offset(18f, -38f))

        val santaSeat = Path().apply {
            moveTo(36f, -28f); lineTo(72f, -28f); lineTo(80f, 2f); lineTo(30f, 2f); close()
        }
        drawPath(santaSeat, color = CrimsonBright)
        withTransform({
            translate(left = 52f, top = 66f)
            scale(scaleX = 0.7f, scaleY = 0.7f, pivot = Offset.Zero)
        }) {
            drawSantaHead(1f, t, SantaMode.IDLE)
        }
        withTransform({
            translate(left = 68f, top = -22f)
            rotate(degrees = sin(t * 9f) * 35f, pivot = Offset.Zero)
        }) {
            drawRoundRect(
                color = CrimsonBright,
                topLeft = Offset(-5f, -30f),
                size = Size(10f, 32f),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawCircle(color = BootDark, radius = 7f, center = Offset(0f, -32f))
        }

        val body = Path().apply {
            moveTo(0f, -30f); quadraticTo(5f, 8f, 30f, 5f); lineTo(90f, 5f)
            quadraticTo(110f, -5f, 100f, -30f); quadraticTo(92f, -8f, 70f, -8f); close()
        }
        drawPath(body, color = CrimsonSleigh)
        drawPath(body, color = GoldStar, style = Stroke(width = 3f))

        val runners = Path().apply {
            moveTo(0f, 28f); lineTo(95f, 28f); quadraticTo(115f, 26f, 113f, 10f)
            moveTo(25f, 5f); lineTo(25f, 28f); moveTo(75f, 5f); lineTo(75f, 28f)
        }
        drawPath(runners, color = GoldStar, style = Stroke(width = 4f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawReindeer(x: Float, y: Float, t: Float, legOffset: Int) {
    translate(left = x, top = y) {
        val legs = listOf(-18f, -10f, 12f, 20f)
        legs.forEachIndexed { i, lx ->
            withTransform({
                translate(left = lx, top = -8f)
                rotate(degrees = sin(t * 13f + (legOffset + i) * 1.7f) * 42f, pivot = Offset.Zero)
            }) {
                val leg = Path().apply { moveTo(0f, 0f); lineTo(4f, 14f); lineTo(0f, 28f) }
                drawPath(leg, color = TrunkBrown, style = Stroke(width = 5f, cap = StrokeCap.Round))
            }
        }
        drawOval(color = DeerBrown, topLeft = Offset(-28f, -28f), size = Size(56f, 28f))
        val neck = Path().apply {
            moveTo(17f, -18f); lineTo(30f, -42f); lineTo(44f, -36f); lineTo(30f, -14f); close()
        }
        drawPath(neck, color = DeerBrown)
        drawOval(color = DeerBrown, topLeft = Offset(25f, -51f), size = Size(26f, 18f))

        val antlers = Path().apply {
            moveTo(32f, -49f); lineTo(26f, -69f); moveTo(29f, -59f); lineTo(19f, -63f)
            moveTo(39f, -50f); lineTo(47f, -68f); moveTo(44f, -59f); lineTo(55f, -61f)
        }
        drawPath(antlers, color = AntlerTan, style = Stroke(width = 3f, cap = StrokeCap.Round))
        drawCircle(color = Color(0xFFEE3333), radius = 4f, center = Offset(50f, -40f))
        drawCircle(color = Color.Black, radius = 2f, center = Offset(40f, -45f))
    }
}

internal fun DrawScope.drawSnowflakes(state: ChristmasSceneState, t: Float) {
    val scaleFactor = state.stageScale.coerceIn(0.8f, 3f) * 0.62f
    for (f in state.flakes) {
        val sx = f.x * size.width + sin(t * 1.1f + f.y * 18f) * 8f * scaleFactor
        val sy = f.y * size.height
        val r = f.r * scaleFactor
        if (f.isCrystal) {
            // Soft crystal snowflake arms
            val arm = r * 1.45f
            val col = CreamWhite.copy(alpha = f.alpha)
            drawLine(col, Offset(sx - arm, sy), Offset(sx + arm, sy), strokeWidth = 1.6f, cap = StrokeCap.Round)
            drawLine(col, Offset(sx, sy - arm), Offset(sx, sy + arm), strokeWidth = 1.6f, cap = StrokeCap.Round)
            val d = arm * 0.72f
            drawLine(col, Offset(sx - d, sy - d), Offset(sx + d, sy + d), strokeWidth = 1.3f, cap = StrokeCap.Round)
            drawLine(col, Offset(sx - d, sy + d), Offset(sx + d, sy - d), strokeWidth = 1.3f, cap = StrokeCap.Round)
        } else {
            drawCircle(
                color = CreamWhite.copy(alpha = f.alpha),
                radius = r,
                center = Offset(sx, sy)
            )
        }
    }
}

internal fun DrawScope.drawParticles(state: ChristmasSceneState, heartPaint: Paint) {
    for (q in state.particles) {
        val alpha = (q.life / q.maxLife.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
        if (q.isHeart) {
            heartPaint.color = HeartPink.copy(alpha = alpha).toArgb()
            heartPaint.textSize = q.r * 7.2f
            drawContext.canvas.nativeCanvas.drawText("♥", q.x, q.y, heartPaint)
        } else if (q.isStar) {
            val sr = q.r * 1.8f
            val col = q.color.copy(alpha = alpha)
            drawLine(col, Offset(q.x - sr, q.y), Offset(q.x + sr, q.y), strokeWidth = 1.8f, cap = StrokeCap.Round)
            drawLine(col, Offset(q.x, q.y - sr), Offset(q.x, q.y + sr), strokeWidth = 1.8f, cap = StrokeCap.Round)
            drawCircle(color = CreamWhite.copy(alpha = alpha * 0.9f), radius = q.r * 0.55f, center = Offset(q.x, q.y))
        } else {
            drawCircle(
                color = q.color.copy(alpha = alpha),
                radius = q.r,
                center = Offset(q.x, q.y)
            )
        }
    }
}
