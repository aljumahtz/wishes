package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.Gift
import com.example.data.GiftStyle
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.DancingScriptFont
import com.example.ui.theme.GoldStar
import com.example.ui.theme.GreatVibesFont
import com.example.ui.theme.InkMaroon
import com.example.ui.theme.InputBorder
import com.example.ui.theme.NightSkyNav
import com.example.ui.theme.NunitoFont
import com.example.ui.theme.OrnamentRed

@Composable
fun SendGiftOverlay(
    viewModel: GiftsViewModel,
    animEnabled: Boolean,
    onGiftSent: (GiftStyle) -> Unit,
    onOpenGiftsWall: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val isSending by viewModel.isSending.collectAsStateWithLifecycle()
    val statusKind by viewModel.statusKind.collectAsStateWithLifecycle()

    var senderName by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf(GiftStyle.CRIMSON) }

    val wordCount = remember(message) {
        message.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
    }

    val statusText = when (statusKind) {
        GiftStatusKind.NONE -> null
        GiftStatusKind.VALIDATION -> stringResource(R.string.send_gift_validation)
        GiftStatusKind.SENT -> stringResource(R.string.send_gift_sent)
        GiftStatusKind.ERROR_SEND -> stringResource(R.string.send_gift_error)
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
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TypewriterText(
                text = stringResource(R.string.send_gift_heading),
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
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = senderName,
                onValueChange = { if (it.length <= Gift.MAX_NAME_LENGTH) senderName = it },
                placeholder = { Text(stringResource(R.string.send_gift_from_hint), fontFamily = NunitoFont) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = inputColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gift_sender_input")
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= Gift.MAX_TITLE_LENGTH) title = it },
                placeholder = { Text(stringResource(R.string.send_gift_title_hint), fontFamily = NunitoFont) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = inputColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gift_title_input")
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = message,
                onValueChange = { if (it.length <= Gift.MAX_MESSAGE_LENGTH) message = it },
                placeholder = { Text(stringResource(R.string.send_gift_message_hint), fontFamily = NunitoFont) },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(10.dp),
                colors = inputColors,
                supportingText = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.gifts_words_fmt, wordCount),
                            color = GoldStar,
                            style = MaterialTheme.typography.bodyMedium.copy(shadow = nightShadowStyle(6f))
                        )
                        Text(
                            text = "${message.length}/${Gift.MAX_MESSAGE_LENGTH}",
                            color = CreamWhite.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodyMedium.copy(shadow = nightShadowStyle(6f))
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gift_message_input")
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.send_gift_style_label),
                style = MaterialTheme.typography.labelLarge.copy(
                    color = CreamWhite,
                    shadow = nightShadowStyle(8f)
                )
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GiftStyle.entries.forEach { style ->
                    val label = when (style) {
                        GiftStyle.CRIMSON -> stringResource(R.string.style_crimson)
                        GiftStyle.GOLD -> stringResource(R.string.style_gold)
                        GiftStyle.EMERALD -> stringResource(R.string.style_emerald)
                        GiftStyle.ROSE -> stringResource(R.string.style_rose)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { selectedStyle = style }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("gift_style_${style.wireName}")
                    ) {
                        MiniGiftBoxIcon(
                            style = style,
                            size = 48.dp,
                            selected = selectedStyle == style
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 12.sp,
                                color = if (selectedStyle == style) GoldStar else CreamWhite,
                                shadow = nightShadowStyle(6f)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        val chosenStyle = selectedStyle
                        viewModel.sendGift(senderName, title, message, chosenStyle) {
                            title = ""
                            message = ""
                            onGiftSent(chosenStyle)
                        }
                    },
                    enabled = !isSending,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = CreamWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("send_gift_submit_button")
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = CreamWhite,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.send_gift_wrap_cta),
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
                        .testTag("send_gift_close_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (statusText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                TypewriterText(
                    text = statusText,
                    animEnabled = animEnabled,
                    charDelayMs = 24L,
                    style = TextStyle(
                        fontFamily = DancingScriptFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = if (statusKind == GiftStatusKind.SENT) GoldStar else OrnamentRed,
                        textAlign = TextAlign.Center,
                        shadow = nightShadowStyle(10f)
                    )
                )
                if (statusKind == GiftStatusKind.SENT) {
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onOpenGiftsWall,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldStar),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.nav_gifts),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GiftsWallOverlay(
    viewModel: GiftsViewModel,
    animEnabled: Boolean,
    onOpenGift: (Gift) -> Unit,
    onLikeGift: (Gift) -> Unit,
    onSendNewGift: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val giftsState by viewModel.giftsState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TypewriterText(
                text = stringResource(R.string.gifts_heading),
                animEnabled = animEnabled,
                charDelayMs = 30L,
                style = TextStyle(
                    fontFamily = GreatVibesFont,
                    fontSize = 42.sp,
                    lineHeight = 46.sp,
                    color = GoldStar,
                    textAlign = TextAlign.Center,
                    shadow = nightShadowStyle(12f)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onSendNewGift,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = CreamWhite
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gifts_wall_send_new_button")
                ) {
                    Text(
                        text = stringResource(R.string.nav_send_gift),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                OutlinedButton(
                    onClick = onClose,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamWhite),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gifts_wall_close_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (val ui = giftsState) {
                GiftsUiState.Loading -> {
                    Text(
                        text = stringResource(R.string.gifts_loading),
                        style = TextStyle(
                            fontFamily = DancingScriptFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = CreamWhite,
                            shadow = nightShadowStyle(10f)
                        )
                    )
                }
                is GiftsUiState.Error -> {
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
                is GiftsUiState.Success -> {
                    if (ui.gifts.isEmpty()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CardGiftcard,
                                contentDescription = stringResource(R.string.gifts_empty),
                                tint = GoldStar.copy(alpha = 0.85f),
                                modifier = Modifier.size(38.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.gifts_empty),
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
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 12.dp)
                        ) {
                            items(
                                items = ui.gifts,
                                key = { it.id.ifBlank { it.hashCode().toString() } }
                            ) { gift ->
                                Surface(
                                    color = NightSkyNav.copy(alpha = 0.72f),
                                    shape = RoundedCornerShape(16.dp),
                                    tonalElevation = 4.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenGift(gift) }
                                        .testTag("gift_card_${gift.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        MiniGiftBoxIcon(
                                            style = gift.style,
                                            size = 52.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            TypewriterText(
                                                text = gift.title,
                                                animEnabled = animEnabled,
                                                charDelayMs = 26L,
                                                style = TextStyle(
                                                    fontFamily = DancingScriptFont,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 22.sp,
                                                    color = GoldStar
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = stringResource(R.string.gifts_from_fmt, gift.senderName) +
                                                    " • " +
                                                    stringResource(R.string.gifts_words_fmt, gift.wordCount),
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = CreamWhite.copy(alpha = 0.85f)
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = { onOpenGift(gift) },
                                                    shape = RoundedCornerShape(20.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = CrimsonPrimary,
                                                        contentColor = CreamWhite
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("open_gift_${gift.id}")
                                                ) {
                                                    Text(
                                                        text = stringResource(R.string.gifts_open_cta),
                                                        style = MaterialTheme.typography.labelLarge
                                                    )
                                                }

                                                AnimatedLikeButton(
                                                    count = gift.likesCount,
                                                    onLike = { onLikeGift(gift) },
                                                    modifier = Modifier.testTag("like_gift_${gift.id}")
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
        }
    }
}
