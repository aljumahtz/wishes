package com.example.scene

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.ui.theme.BootDark
import com.example.ui.theme.BootLight
import com.example.ui.theme.CrimsonArmL
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonLid
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldStar
import com.example.ui.theme.MustacheTint
import com.example.ui.theme.NightShadow
import com.example.ui.theme.SackBrown
import com.example.ui.theme.SantaCheek
import com.example.ui.theme.SantaEyes
import com.example.ui.theme.SantaMouth
import com.example.ui.theme.SantaNose
import com.example.ui.theme.SantaSkin
import kotlin.math.sin

internal fun DrawScope.drawSanta(state: ChristmasSceneState, t: Float) {
    val alpha = state.santaAlpha.coerceIn(0f, 1f)
    withTransform({
        translate(left = state.santaX, top = state.santaY)
        scale(scaleX = state.santaDir * 1.05f, scaleY = 1.05f, pivot = Offset.Zero)
    }) {
        // Ground shadow
        drawOval(
            color = NightShadow.copy(alpha = 0.28f * alpha),
            topLeft = Offset(-50f, -6f),
            size = Size(100f, 15f)
        )

        withTransform({
            translate(left = 0f, top = state.curB)
            rotate(degrees = state.curLean, pivot = Offset(0f, -50f))
        }) {
            // Gift sack behind Santa
            val sackAngle = if ((state.santaMode == SantaMode.WALK || state.santaMode == SantaMode.CARRY_WALK) && state.animEnabled) {
                sin(t * 7f) * 7f
            } else 0f
            rotate(degrees = sackAngle, pivot = Offset(-30f, -110f)) {
                val sack = Path().apply {
                    moveTo(-30f, -110f)
                    cubicTo(-85f, -115f, -90f, -35f, -50f, -35f)
                    cubicTo(-15f, -35f, -10f, -80f, -30f, -110f)
                    close()
                }
                drawPath(sack, color = SackBrown.copy(alpha = alpha))
                drawLine(
                    color = GoldStar.copy(alpha = alpha),
                    start = Offset(-42f, -108f),
                    end = Offset(-18f, -118f),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
            }

            // Left Leg
            rotate(degrees = state.curLL, pivot = Offset(-13f, -45f)) {
                drawRoundRect(
                    color = CrimsonDark.copy(alpha = alpha),
                    topLeft = Offset(-23f, -48f),
                    size = Size(19f, 40f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                val bootL = Path().apply {
                    moveTo(-25f, -16f); lineTo(-3f, -16f); lineTo(-3f, -6f)
                    quadraticTo(11f, -6f, 11f, 2f); lineTo(-25f, 2f); close()
                }
                drawPath(bootL, color = BootDark.copy(alpha = alpha))
            }

            // Right Leg
            rotate(degrees = state.curLR, pivot = Offset(13f, -45f)) {
                drawRoundRect(
                    color = CrimsonPrimary.copy(alpha = alpha),
                    topLeft = Offset(4f, -48f),
                    size = Size(19f, 40f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                val bootR = Path().apply {
                    moveTo(2f, -16f); lineTo(24f, -16f); lineTo(24f, -6f)
                    quadraticTo(38f, -6f, 38f, 2f); lineTo(2f, 2f); close()
                }
                drawPath(bootR, color = BootLight.copy(alpha = alpha))
            }

            // Coat torso
            val coat = Path().apply {
                moveTo(-30f, -118f); quadraticTo(0f, -132f, 30f, -118f)
                quadraticTo(48f, -75f, 38f, -40f); lineTo(-38f, -40f)
                quadraticTo(-48f, -75f, -30f, -118f); close()
            }
            drawPath(coat, color = CrimsonBright.copy(alpha = alpha))
            drawRect(color = Color.White.copy(alpha = alpha), topLeft = Offset(-6f, -118f), size = Size(12f, 78f))
            drawRect(color = BootDark.copy(alpha = alpha), topLeft = Offset(-41f, -67f), size = Size(82f, 13f))
            drawRect(
                color = GoldStar.copy(alpha = alpha),
                topLeft = Offset(-9f, -70f),
                size = Size(18f, 19f),
                style = Stroke(width = 4f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = alpha),
                topLeft = Offset(-42f, -45f),
                size = Size(84f, 12f),
                cornerRadius = CornerRadius(6f, 6f)
            )

            // Head
            rotate(degrees = state.curH, pivot = Offset(0f, -118f)) {
                drawSantaHead(alpha, t, state.santaMode)
            }

            // Left Arm (behind gift when carrying)
            withTransform({
                translate(left = -27f, top = -110f)
                rotate(degrees = state.curAL, pivot = Offset.Zero)
            }) {
                drawRoundRect(
                    color = CrimsonArmL.copy(alpha = alpha),
                    topLeft = Offset(-8f, -4f),
                    size = Size(16f, 35f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                rotate(degrees = state.curEL, pivot = Offset(0f, 28f)) {
                    drawRoundRect(
                        color = CrimsonArmL.copy(alpha = alpha),
                        topLeft = Offset(-7f, -4f),
                        size = Size(14f, 28f),
                        cornerRadius = CornerRadius(7f, 7f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = alpha),
                        topLeft = Offset(-9f, 18f),
                        size = Size(18f, 8f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawCircle(color = BootDark.copy(alpha = alpha), radius = 9f, center = Offset(0f, 31f))
                }
            }

            // Right Arm
            withTransform({
                translate(left = 27f, top = -110f)
                rotate(degrees = state.curAR, pivot = Offset.Zero)
            }) {
                drawRoundRect(
                    color = CrimsonBright.copy(alpha = alpha),
                    topLeft = Offset(-8f, -4f),
                    size = Size(16f, 35f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                rotate(degrees = state.curER, pivot = Offset(0f, 28f)) {
                    drawRoundRect(
                        color = CrimsonBright.copy(alpha = alpha),
                        topLeft = Offset(-7f, -4f),
                        size = Size(14f, 28f),
                        cornerRadius = CornerRadius(7f, 7f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = alpha),
                        topLeft = Offset(-9f, 18f),
                        size = Size(18f, 8f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawCircle(color = BootLight.copy(alpha = alpha), radius = 9f, center = Offset(0f, 31f))
                }
            }

            // Large carried Christmas gift box positioned smoothly in Santa's offering hands!
            if (state.holdingGift) {
                val gx = if (state.santaMode == SantaMode.KNEEL_OFFER) 54f else 42f
                val gy = if (state.santaMode == SantaMode.KNEEL_OFFER) -76f else -86f
                val tilt = if (state.santaMode == SantaMode.CARRY_WALK && state.animEnabled) sin(t * 6.8f) * 3.5f else 0f
                withTransform({
                    translate(left = gx, top = gy)
                    rotate(degrees = tilt, pivot = Offset.Zero)
                }) {
                    drawRoundRect(
                        color = CrimsonBright.copy(alpha = alpha),
                        topLeft = Offset(-22f, -18f),
                        size = Size(44f, 32f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    drawRect(
                        color = GoldStar.copy(alpha = alpha),
                        topLeft = Offset(-4.5f, -18f),
                        size = Size(9f, 32f)
                    )
                    drawRoundRect(
                        color = CrimsonLid.copy(alpha = alpha),
                        topLeft = Offset(-25f, -26f),
                        size = Size(50f, 10f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    drawRect(
                        color = GoldStar.copy(alpha = alpha),
                        topLeft = Offset(-4.5f, -26f),
                        size = Size(9f, 10f)
                    )
                    val bow = Path().apply {
                        moveTo(0f, -26f)
                        cubicTo(-18f, -44f, -24f, -26f, 0f, -26f)
                        cubicTo(24f, -26f, 18f, -44f, 0f, -26f)
                    }
                    drawPath(bow, color = Color(0xFFFF2442).copy(alpha = alpha), style = Stroke(width = 4.2f, cap = StrokeCap.Round))
                    drawCircle(color = GoldStar.copy(alpha = alpha), radius = 3.6f, center = Offset(0f, -26f))
                }
            }
        }
    }
}

internal fun DrawScope.drawSantaHead(alpha: Float, t: Float, mode: SantaMode) {
    drawCircle(color = SantaSkin.copy(alpha = alpha), radius = 25f, center = Offset(0f, -142f))

    val beard = Path().apply {
        moveTo(-25f, -140f)
        quadraticTo(-36f, -105f, -14f, -101f)
        quadraticTo(-9f, -85f, 4f, -92f)
        quadraticTo(20f, -86f, 19f, -103f)
        quadraticTo(38f, -108f, 25f, -140f)
        quadraticTo(14f, -122f, 0f, -130f)
        quadraticTo(-14f, -122f, -25f, -140f)
        close()
    }
    drawPath(beard, color = Color.White.copy(alpha = alpha))

    val eyeScaleY = when {
        t % 3.2f < 0.14f -> 0.1f
        mode == SantaMode.NOD || mode == SantaMode.DANCE || mode == SantaMode.WAVE -> 0.55f
        else -> 1f
    }
    scale(scaleX = 1f, scaleY = eyeScaleY, pivot = Offset(0f, -148f)) {
        drawOval(color = SantaEyes.copy(alpha = alpha), topLeft = Offset(-10.8f, -151.5f), size = Size(5.6f, 7f))
        drawOval(color = SantaEyes.copy(alpha = alpha), topLeft = Offset(8.2f, -151.5f), size = Size(5.6f, 7f))
    }

    val brows = Path().apply {
        moveTo(-15f, -155f); quadraticTo(-8f, -161f, -2f, -155f)
        moveTo(5f, -155f); quadraticTo(12f, -161f, 19f, -155f)
    }
    drawPath(brows, color = Color.White.copy(alpha = alpha), style = Stroke(width = 4f, cap = StrokeCap.Round))

    drawCircle(color = SantaCheek.copy(alpha = 0.72f * alpha), radius = 5f, center = Offset(-15f, -138f))
    drawCircle(color = SantaCheek.copy(alpha = 0.72f * alpha), radius = 5f, center = Offset(19f, -138f))

    // Warm cheerful smile
    val mouth = Path().apply {
        moveTo(-7f, -127f); quadraticTo(2f, -118f, 11f, -127f); close()
    }
    drawPath(mouth, color = SantaMouth.copy(alpha = alpha))

    val mustache = Path().apply {
        moveTo(2f, -133f); quadraticTo(-12f, -120f, -20f, -132f)
        quadraticTo(-6f, -142f, 2f, -133f); quadraticTo(10f, -142f, 24f, -132f)
        quadraticTo(16f, -120f, 2f, -133f); close()
    }
    drawPath(mustache, color = MustacheTint.copy(alpha = alpha))
    drawCircle(color = SantaNose.copy(alpha = alpha), radius = 6f, center = Offset(2f, -139f))

    val hatBounce = sin(t * 5f) * 3.2f
    val hat = Path().apply {
        moveTo(-27f, -160f)
        quadraticTo(-10f, -205f, 22f, -188f)
        quadraticTo(42f, -180f, 42f, -150f + hatBounce)
        lineTo(26f, -163f); close()
    }
    drawPath(hat, color = CrimsonBright.copy(alpha = alpha))
    drawRoundRect(
        color = Color.White.copy(alpha = alpha),
        topLeft = Offset(-29f, -168f),
        size = Size(58f, 12f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawCircle(color = Color.White.copy(alpha = alpha), radius = 8f, center = Offset(42f, -148f + hatBounce))
}
