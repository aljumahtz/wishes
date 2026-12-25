package com.example.ui

import android.graphics.Paint
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DancingScriptFont
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GreatVibesFont
import com.example.ui.theme.HeartPink
import com.example.ui.theme.InkMaroon
import com.example.ui.theme.NightSkyBase
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.NunitoFont
import com.example.ui.theme.PaperCream
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Shown when Santa's special gift box opens:
 * displays Neema's exact original uploaded photograph inside a glowing red-and-gold frame
 * alongside her personalized Christmas gift tag.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GiftPhotoTagOverlay(
    animEnabled: Boolean,
    onExpandPhoto: () -> Unit,
    onReadLetter: () -> Unit,
    onReplayVoice: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val scaleAnim = remember { Animatable(if (animEnabled) 0.35f else 1f) }
    val alphaAnim = remember { Animatable(if (animEnabled) 0f else 1f) }

    LaunchedEffect(animEnabled) {
        if (animEnabled) {
            alphaAnim.animateTo(1f, tween(380))
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        } else {
            alphaAnim.snapTo(1f)
            scaleAnim.snapTo(1f)
        }
    }

    val infinite = rememberInfiniteTransition(label = "gift_tag_glow")
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NightSkyDeep.copy(alpha = 0.56f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 390.dp)
                .verticalScroll(rememberScrollState())
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    alpha = alphaAnim.value
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Original uploaded photograph inside golden frame (tap to expand!)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .aspectRatio(0.78f)
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = GoldStar.copy(alpha = if (animEnabled) glowAlpha else 0.7f),
                        spotColor = GoldStar.copy(alpha = if (animEnabled) glowAlpha else 0.7f)
                    )
                    .border(
                        width = 4.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(GoldStar, CreamWhite, Color(0xFFD99E26), GoldStar)
                        ),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onExpandPhoto)
                    .testTag("gift_revealed_photo")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.neema_photo),
                    contentDescription = stringResource(R.string.cd_neema_photo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Subtle expand chip at bottom-right
                Surface(
                    color = NightSkyDeep.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ZoomIn,
                        contentDescription = stringResource(R.string.gift_expand_photo_cta),
                        tint = GoldStar,
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.gift_photo_tap_hint),
                style = TextStyle(
                    fontFamily = NunitoFont,
                    fontSize = 13.sp,
                    color = GoldStar,
                    textAlign = TextAlign.Center,
                    shadow = nightShadowStyle(8f)
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Personalized Christmas gift tag parchment card
            Surface(
                color = PaperCream.copy(alpha = 0.96f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 2.5.dp,
                        color = CrimsonPrimary,
                        shape = RoundedCornerShape(14.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TypewriterText(
                        text = stringResource(R.string.gift_tag_text),
                        animEnabled = animEnabled,
                        charDelayMs = 24L,
                        style = TextStyle(
                            fontFamily = DancingScriptFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            lineHeight = 29.sp,
                            color = InkMaroon,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onExpandPhoto,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = CreamWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gift_expand_photo_button")
                ) {
                    Text(
                        text = stringResource(R.string.gift_expand_photo_cta),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onReadLetter,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldStar),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gift_read_letter_button")
                ) {
                    Text(
                        text = stringResource(R.string.gift_read_letter_cta),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onReplayVoice,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamWhite),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gift_replay_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = stringResource(R.string.photo_reveal_replay_voice),
                        tint = CreamWhite
                    )
                }

                OutlinedButton(
                    onClick = onClose,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamWhite),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gift_tag_close_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

private data class RevealFlake(
    val x: Float,
    val yOffset: Float,
    val speed: Float,
    val radius: Float,
    val isHeart: Boolean,
    val phase: Float
)

/**
 * Full-screen cinematic photo reveal with smooth zoom-in & fade,
 * pulsing glowing golden frame, floating hearts & crystal snowflakes,
 * typewriter message, and Santa voice replay.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotoRevealOverlay(
    animEnabled: Boolean,
    onReplayVoice: () -> Unit,
    onReplayGift: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val fadeAnim = remember { Animatable(if (animEnabled) 0f else 1f) }
    val zoomAnim = remember { Animatable(if (animEnabled) 0.72f else 1f) }

    LaunchedEffect(animEnabled) {
        if (animEnabled) {
            fadeAnim.animateTo(1f, tween(450))
            zoomAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
            )
        } else {
            fadeAnim.snapTo(1f)
            zoomAnim.snapTo(1f)
        }
    }

    val infinite = rememberInfiniteTransition(label = "photo_reveal_fx")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "frame_glow"
    )
    val driftPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_drift"
    )

    val ambientParticles = remember {
        List(36) { i ->
            RevealFlake(
                x = Random.nextFloat(),
                yOffset = Random.nextFloat(),
                speed = 0.5f + Random.nextFloat() * 0.9f,
                radius = 3f + Random.nextFloat() * 5f,
                isHeart = i % 3 == 0,
                phase = Random.nextFloat() * (PI * 2).toFloat()
            )
        }
    }

    val heartPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = fadeAnim.value }
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        NightSkyDeep.copy(alpha = 0.96f),
                        NightSkyBase.copy(alpha = 0.94f),
                        Color(0xFF1A1038).copy(alpha = 0.96f)
                    )
                )
            )
    ) {
        // Floating hearts & falling crystal snowflakes layer
        if (animEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (p in ambientParticles) {
                    val progress = (p.yOffset + driftPhase * p.speed) % 1f
                    val px = p.x * size.width + sin(driftPhase * PI.toFloat() * 4f + p.phase) * 18f
                    val py = if (p.isHeart) (1f - progress) * size.height else progress * size.height
                    val alpha = sin(progress * PI.toFloat()).coerceIn(0f, 1f) * 0.78f
                    if (p.isHeart) {
                        heartPaint.color = HeartPink.copy(alpha = alpha).toArgb()
                        heartPaint.textSize = p.radius * 4.6f
                        drawContext.canvas.nativeCanvas.drawText("♥", px, py, heartPaint)
                    } else {
                        val arm = p.radius * 1.4f
                        val col = CreamWhite.copy(alpha = alpha)
                        drawLine(col, Offset(px - arm, py), Offset(px + arm, py), strokeWidth = 1.6f, cap = StrokeCap.Round)
                        drawLine(col, Offset(px, py - arm), Offset(px, py + arm), strokeWidth = 1.6f, cap = StrokeCap.Round)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Glowing golden framed original photograph
            Box(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth(0.84f)
                    .aspectRatio(0.76f)
                    .graphicsLayer {
                        scaleX = zoomAnim.value
                        scaleY = zoomAnim.value
                    }
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = GoldStar.copy(alpha = glowPulse),
                        spotColor = GoldStar.copy(alpha = glowPulse)
                    )
                    .border(
                        width = 5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(GoldStar, CreamWhite, Color(0xFFD99E26), GoldStar)
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.neema_photo),
                    contentDescription = stringResource(R.string.cd_neema_photo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Heartfelt typewriter Christmas message
            TypewriterText(
                text = stringResource(R.string.photo_reveal_message),
                animEnabled = animEnabled,
                charDelayMs = 24L,
                startDelayMs = 350L,
                style = TextStyle(
                    fontFamily = GreatVibesFont,
                    fontSize = 27.sp,
                    lineHeight = 35.sp,
                    color = CreamWhite,
                    textAlign = TextAlign.Center,
                    shadow = nightShadowStyle(12f)
                ),
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .heightIn(min = 240.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onReplayVoice,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = CreamWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("photo_reveal_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text(
                        text = stringResource(R.string.photo_reveal_replay_voice),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onReplayGift,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldStar),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("photo_reveal_replay_gift_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text(
                        text = stringResource(R.string.photo_reveal_replay_gift),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onClose,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamWhite),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("photo_reveal_close_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
