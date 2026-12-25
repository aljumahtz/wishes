package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.Wish
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DancingScriptFont
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GreatVibesFont
import com.example.ui.theme.HeartPink
import com.example.ui.theme.InkMaroon
import com.example.ui.theme.InputBorder
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.NunitoFont
import com.example.ui.theme.OrnamentRed
import kotlinx.coroutines.delay
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import kotlinx.coroutines.launch

internal fun nightShadowStyle(blur: Float = 10f): Shadow = Shadow(
    color = NightSkyDeep,
    offset = Offset(0f, 3f),
    blurRadius = blur
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoveLetterOverlay(
    letterText: String,
    giftOriginInRoot: Offset,
    animEnabled: Boolean,
    revealTrigger: Int,
    onFlyHome: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    headerTitle: String? = null,
    headerSubtitle: String? = null,
    likeCount: Long? = null,
    onLike: (() -> Unit)? = null
) {
    BackHandler(onBack = onDismiss)

    val paragraphs = remember(letterText) {
        letterText.split("\n\n").map { para ->
            para.split("\n").map { line ->
                line.split(" ").filter { it.isNotEmpty() }
            }
        }
    }

    val totalWords = remember(paragraphs) {
        paragraphs.sumOf { p -> p.sumOf { l -> l.size } }
    }

    val wordProgress = remember(revealTrigger, totalWords) {
        List(totalWords) { Animatable(if (animEnabled) 0f else 1f) }
    }

    LaunchedEffect(revealTrigger, animEnabled) {
        if (!animEnabled) {
            wordProgress.forEach { it.snapTo(1f) }
        } else {
            val perWordDelay = if (totalWords > 45) 45L else 85L
            val dur = if (totalWords > 45) 900 else 1200
            wordProgress.forEachIndexed { idx, anim ->
                launch {
                    delay(idx * perWordDelay)
                    anim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = dur, easing = FastOutSlowInEasing)
                    )
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!headerTitle.isNullOrBlank()) {
                TypewriterText(
                    text = headerTitle,
                    animEnabled = animEnabled,
                    charDelayMs = 30L,
                    style = TextStyle(
                        fontFamily = GreatVibesFont,
                        fontSize = 38.sp,
                        lineHeight = 44.sp,
                        color = GoldStar,
                        textAlign = TextAlign.Center,
                        shadow = nightShadowStyle(12f)
                    )
                )
            }
            if (!headerSubtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                TypewriterText(
                    text = headerSubtitle,
                    animEnabled = animEnabled,
                    charDelayMs = 26L,
                    startDelayMs = 220L,
                    style = TextStyle(
                        fontFamily = DancingScriptFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = HeartPink,
                        textAlign = TextAlign.Center,
                        shadow = nightShadowStyle(10f)
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            var globalIdx = 0
            paragraphs.forEachIndexed { pIndex, lines ->
                lines.forEach { words ->
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(
                            space = 6.dp,
                            alignment = Alignment.CenterHorizontally
                        ),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        words.forEach { word ->
                            val myIdx = globalIdx++
                            val anim = wordProgress.getOrNull(myIdx)
                            var wordOrigin by remember { mutableStateOf(Offset.Zero) }
                            val u = anim?.value ?: 1f

                            val dx = giftOriginInRoot.x - wordOrigin.x
                            val dy = giftOriginInRoot.y - wordOrigin.y
                            val side = if (myIdx % 2 == 0) -65f else 65f

                            val tx: Float
                            val ty: Float
                            val sc: Float
                            val rotZ: Float
                            val col: Color
                            val alphaVal: Float

                            if (!animEnabled || u >= 0.999f) {
                                tx = 0f; ty = 0f; sc = 1f; rotZ = 0f
                                col = CreamWhite; alphaVal = 1f
                            } else if (u < 0.55f) {
                                val k = (u / 0.55f)
                                tx = dx + ((dx * 0.5f + side) - dx) * k
                                ty = dy + ((dy * 0.5f - 90f) - dy) * k
                                sc = 0.25f + (1.4f - 0.25f) * k
                                rotZ = (side * 1.4f) + ((side / 5f) - side * 1.4f) * k
                                col = lerp(GoldStar, HeartPink, k)
                                alphaVal = (u / 0.14f).coerceIn(0f, 1f)
                            } else {
                                val k = (u - 0.55f) / 0.45f
                                tx = (dx * 0.5f + side) * (1f - k)
                                ty = (dy * 0.5f - 90f) * (1f - k)
                                sc = 1.4f + (1f - 1.4f) * k
                                rotZ = (side / 5f) * (1f - k)
                                col = lerp(HeartPink, CreamWhite, k)
                                alphaVal = 1f
                            }

                            Text(
                                text = word,
                                style = TextStyle(
                                    fontFamily = GreatVibesFont,
                                    fontSize = 26.sp,
                                    lineHeight = 32.sp,
                                    color = col,
                                    shadow = nightShadowStyle(12f)
                                ),
                                modifier = Modifier
                                    .onGloballyPositioned { coords ->
                                        if (wordOrigin == Offset.Zero) {
                                            val pos = coords.positionInRoot()
                                            wordOrigin = Offset(
                                                pos.x + coords.size.width / 2f,
                                                pos.y + coords.size.height / 2f
                                            )
                                        }
                                    }
                                    .graphicsLayer {
                                        translationX = tx
                                        translationY = ty
                                        scaleX = sc
                                        scaleY = sc
                                        rotationZ = rotZ
                                        alpha = alphaVal
                                    }
                            )
                        }
                    }
                }
                if (pIndex < paragraphs.lastIndex) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (likeCount != null && onLike != null) {
                AnimatedLikeButton(
                    count = likeCount,
                    onLike = onLike,
                    modifier = Modifier.testTag("letter_like_button")
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onFlyHome,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = CreamWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("fly_home_button")
                ) {
                    Text(
                        text = stringResource(R.string.letter_fly_home),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamWhite),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("letter_close_button")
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

@Composable
fun ChristmasCardOverlay(
    typedText: String,
    isTyping: Boolean,
    animEnabled: Boolean,
    onLeaveWish: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TypewriterText(
                text = stringResource(R.string.card_heading),
                animEnabled = animEnabled,
                charDelayMs = 34L,
                style = TextStyle(
                    fontFamily = GreatVibesFont,
                    fontSize = 42.sp,
                    lineHeight = 48.sp,
                    color = GoldStar,
                    textAlign = TextAlign.Center,
                    shadow = nightShadowStyle(12f)
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isTyping && animEnabled) "$typedText│" else typedText,
                style = TextStyle(
                    fontFamily = GreatVibesFont,
                    fontSize = 27.sp,
                    lineHeight = 35.sp,
                    color = CreamWhite,
                    textAlign = TextAlign.Center,
                    shadow = nightShadowStyle(12f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 210.dp)
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onLeaveWish,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = CreamWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("card_leave_wish_button")
                ) {
                    Text(
                        text = stringResource(R.string.card_to_wish),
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
                        .testTag("card_close_button")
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

@Composable
fun StudyInspirationOverlay(
    animEnabled: Boolean,
    onCheer: () -> Unit,
    onLeaveWish: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val heading = stringResource(R.string.study_heading)
    val subtitle = stringResource(R.string.study_subtitle)
    val body = stringResource(R.string.study_message)

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TypewriterText(
                text = heading,
                animEnabled = animEnabled,
                charDelayMs = 30L,
                style = TextStyle(
                    fontFamily = GreatVibesFont,
                    fontSize = 40.sp,
                    lineHeight = 46.sp,
                    color = GoldStar,
                    textAlign = TextAlign.Center,
                    shadow = nightShadowStyle(12f)
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            TypewriterText(
                text = subtitle,
                animEnabled = animEnabled,
                charDelayMs = 28L,
                startDelayMs = 260L,
                style = TextStyle(
                    fontFamily = DancingScriptFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = HeartPink,
                    textAlign = TextAlign.Center,
                    shadow = nightShadowStyle(10f)
                )
            )
            Spacer(modifier = Modifier.height(14.dp))
            TypewriterText(
                text = body,
                animEnabled = animEnabled,
                charDelayMs = 22L,
                startDelayMs = 520L,
                style = TextStyle(
                    fontFamily = GreatVibesFont,
                    fontSize = 26.sp,
                    lineHeight = 34.sp,
                    color = CreamWhite,
                    textAlign = TextAlign.Center,
                    shadow = nightShadowStyle(12f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp)
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onCheer,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = CreamWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("study_cheer_button")
                ) {
                    Text(
                        text = stringResource(R.string.study_cheer_cta),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = onLeaveWish,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldStar),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("study_leave_wish_button")
                ) {
                    Text(
                        text = stringResource(R.string.card_to_wish),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = onClose,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamWhite),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("study_close_button")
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

@Composable
fun WishesOverlay(
    viewModel: WishesViewModel,
    animEnabled: Boolean,
    onLikeWish: (Wish) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val wishesState by viewModel.wishesState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val statusKind by viewModel.statusKind.collectAsStateWithLifecycle()

    var authorName by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val statusText = when (statusKind) {
        WishStatusKind.NONE -> null
        WishStatusKind.VALIDATION -> stringResource(R.string.wishes_validation)
        WishStatusKind.SAVED -> stringResource(R.string.wishes_saved)
        WishStatusKind.ERROR_SAVE -> stringResource(R.string.wishes_error_save)
    }

    val inputColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White.copy(alpha = 0.96f),
        unfocusedContainerColor = Color.White.copy(alpha = 0.92f),
        focusedTextColor = InkMaroon,
        unfocusedTextColor = InkMaroon,
        focusedBorderColor = GoldStar,
        unfocusedBorderColor = InputBorder,
        cursorColor = CrimsonPrimary,
        focusedPlaceholderColor = InkMaroon.copy(alpha = 0.55f),
        unfocusedPlaceholderColor = InkMaroon.copy(alpha = 0.55f)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TypewriterText(
                text = stringResource(R.string.wishes_heading),
                animEnabled = animEnabled,
                charDelayMs = 32L,
                style = TextStyle(
                    fontFamily = GreatVibesFont,
                    fontSize = 42.sp,
                    lineHeight = 46.sp,
                    color = GoldStar,
                    textAlign = TextAlign.Center,
                    shadow = nightShadowStyle(12f)
                )
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = authorName,
                onValueChange = { if (it.length <= Wish.MAX_NAME_LENGTH) authorName = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.wishes_name_hint),
                        fontFamily = NunitoFont
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = inputColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wish_name_input")
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = message,
                onValueChange = { if (it.length <= Wish.MAX_MESSAGE_LENGTH) message = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.wishes_message_hint),
                        fontFamily = NunitoFont
                    )
                },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(10.dp),
                colors = inputColors,
                supportingText = {
                    Text(
                        text = "${message.length}/${Wish.MAX_MESSAGE_LENGTH}",
                        color = CreamWhite.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            shadow = nightShadowStyle(6f)
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wish_message_input")
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        viewModel.submitWish(authorName, message) {
                            message = ""
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = CreamWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("wish_send_button")
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = CreamWhite,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.wishes_send),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                OutlinedButton(
                    onClick = onClose,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamWhite),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("wish_close_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (statusText != null) {
                Spacer(modifier = Modifier.height(6.dp))
                TypewriterText(
                    text = statusText,
                    animEnabled = animEnabled,
                    charDelayMs = 24L,
                    style = TextStyle(
                        fontFamily = DancingScriptFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = if (statusKind == WishStatusKind.ERROR_SAVE ||
                            statusKind == WishStatusKind.VALIDATION
                        ) OrnamentRed else GoldStar,
                        textAlign = TextAlign.Center,
                        shadow = nightShadowStyle(10f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (val ui = wishesState) {
                WishesUiState.Loading -> {
                    TypewriterText(
                        text = stringResource(R.string.wishes_loading),
                        animEnabled = animEnabled,
                        charDelayMs = 30L,
                        style = TextStyle(
                            fontFamily = DancingScriptFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = CreamWhite,
                            shadow = nightShadowStyle(10f)
                        )
                    )
                }
                is WishesUiState.Error -> {
                    Text(
                        text = ui.message,
                        style = TextStyle(
                            fontFamily = NunitoFont,
                            fontSize = 15.sp,
                            color = OrnamentRed,
                            textAlign = TextAlign.Center,
                            shadow = nightShadowStyle(10f)
                        )
                    )
                }
                is WishesUiState.Success -> {
                    if (ui.wishes.isEmpty()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 18.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MailOutline,
                                contentDescription = stringResource(R.string.cd_empty_wishes),
                                tint = GoldStar.copy(alpha = 0.85f),
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            TypewriterText(
                                text = stringResource(R.string.wishes_empty),
                                animEnabled = animEnabled,
                                charDelayMs = 28L,
                                style = TextStyle(
                                    fontFamily = DancingScriptFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = CreamWhite,
                                    textAlign = TextAlign.Center,
                                    shadow = nightShadowStyle(10f)
                                )
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(bottom = 12.dp)
                        ) {
                            items(
                                items = ui.wishes,
                                key = { it.id.ifBlank { it.hashCode().toString() } }
                            ) { wish ->
                                HorizontalDivider(color = GoldStar.copy(alpha = 0.35f))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.Start
                                    ) {
                                        Text(
                                            text = wish.authorName,
                                            style = TextStyle(
                                                fontFamily = DancingScriptFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 22.sp,
                                                color = GoldStar,
                                                shadow = nightShadowStyle(10f)
                                            )
                                        )
                                        TypewriterText(
                                            text = wish.message,
                                            animEnabled = animEnabled,
                                            charDelayMs = 22L,
                                            style = TextStyle(
                                                fontFamily = DancingScriptFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                lineHeight = 25.sp,
                                                color = CreamWhite,
                                                shadow = nightShadowStyle(10f)
                                            )
                                        )
                                    }
                                    AnimatedLikeButton(
                                        count = wish.likesCount,
                                        onLike = { onLikeWish(wish) },
                                        modifier = Modifier.testTag("like_wish_${wish.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
