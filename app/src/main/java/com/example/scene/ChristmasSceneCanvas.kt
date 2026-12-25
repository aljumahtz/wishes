package com.example.scene

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldStar
import com.example.ui.theme.HeartPink
import com.example.ui.theme.NightSkyBase
import com.example.ui.theme.NightSkyDeep
import kotlin.math.min

@Composable
fun ChristmasSceneCanvas(
    state: ChristmasSceneState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cardTitle = stringResource(R.string.canvas_card_title)
    val sceneDesc = stringResource(R.string.cd_scene)

    // Load the user's exact original uploaded photograph (never AI-replaced)
    val neemaPhoto: ImageBitmap? = remember(context) {
        try {
            ImageBitmap.imageResource(context.resources, R.drawable.neema_photo)
        } catch (_: Throwable) {
            null
        }
    }

    val christmasTypeface = remember(context) {
        try {
            ResourcesCompat.getFont(context, R.font.mountains_of_christmas) ?: Typeface.SERIF
        } catch (_: Exception) {
            Typeface.SERIF
        }
    }

    val cardTextPaint = remember(christmasTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = CrimsonPrimary.toArgb()
            textSize = 15.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(christmasTypeface, Typeface.BOLD)
        }
    }

    val labelPaint = remember(christmasTypeface) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = GoldStar.toArgb()
            textSize = 11.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(christmasTypeface, Typeface.BOLD)
        }
    }

    val cardHeartPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = CrimsonPrimary.toArgb()
            textSize = 18f
            textAlign = Paint.Align.CENTER
        }
    }

    val particleHeartPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = HeartPink.toArgb()
            textAlign = Paint.Align.CENTER
        }
    }

    // Continuous vsync frame loop driving animation, snowfall, sleigh, and particles
    LaunchedEffect(state) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = (nanos - lastNanos) / 1_000_000_000f
                    state.stepFrame(dt)
                }
                lastNanos = nanos
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = sceneDesc }
            .pointerInput(state) {
                detectTapGestures { offset ->
                    state.handleStageTap(offset)
                }
            }
            .pointerInput(state) {
                detectDragGestures { change, _ ->
                    state.emitTouchTrail(change.position)
                }
            }
    ) {
        val tick = state.frameTick
        val t = state.timeSec
        if (tick < 0) return@Canvas

        // Deep winter midnight sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(NightSkyDeep, NightSkyBase, Color(0xFF15265E))
            )
        )

        val stageW = ChristmasSceneState.STAGE_WIDTH
        val stageH = ChristmasSceneState.STAGE_HEIGHT
        val s = min(size.width / stageW, size.height / stageH)
        val ox = (size.width - stageW * s) / 2f
        val oy = size.height - stageH * s

        state.stageScale = s
        state.stageOffsetX = ox
        state.stageOffsetY = oy
        state.canvasWidth = size.width
        state.canvasHeight = size.height

        withTransform({
            translate(left = ox, top = oy)
            scale(scaleX = s, scaleY = s, pivot = Offset.Zero)
        }) {
            drawAuroraAndStars(state, t)
            drawMoon(t, state.animEnabled)
            drawHills()
            drawChristmasTree(state, t)
            drawNeemaPortrait(neemaPhoto, t, state.animEnabled, labelPaint)
            if (state.giftVisible) {
                drawGiftBox(state, neemaPhoto, t)
            }
            drawCard(cardTitle, cardTextPaint, cardHeartPaint)
            if (state.santaAlpha > 0.01f) {
                drawSanta(state, t)
            }
            if (state.sleighVisible) {
                drawSleigh(state, t)
            }
        }

        // Screen-space falling crystal snow & magical sparkles/hearts
        drawSnowflakes(state, t)
        drawParticles(state, particleHeartPaint)
    }
}
