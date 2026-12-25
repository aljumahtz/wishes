package com.example.ui

import android.app.Activity
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.audio.ChristmasSoundEngine
import com.example.audio.ChristmasVoiceEngine
import com.example.data.GiftRepository
import com.example.data.WishRepository
import com.example.scene.ActiveOverlay
import com.example.scene.ChristmasSceneCanvas
import com.example.scene.ChristmasSceneState
import com.example.scene.GiftStage
import com.example.scene.SantaAction
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldStar
import com.example.ui.theme.MountainsOfChristmasFont
import com.example.ui.theme.NightButton
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.NightSkyNav
import com.example.ui.theme.NunitoFont
import com.google.firebase.firestore.FirebaseFirestore

private data class NavPillItem(
    val tag: String,
    val label: String,
    val highlighted: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun ChristmasAppScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val wishesViewModel: WishesViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                WishesViewModel(WishRepository(db))
            }
        }
    )

    val giftsViewModel: GiftsViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GiftsViewModel(GiftRepository(db))
            }
        }
    )

    val giftsState by giftsViewModel.giftsState.collectAsStateWithLifecycle()

    // Respect system reduced-motion setting on startup
    val systemAnimEnabled = remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        } catch (_: Throwable) {
            true
        }
    }

    val soundEngine = remember { ChristmasSoundEngine() }
    val voiceEngine = remember(context) { ChristmasVoiceEngine(context) }
    val sceneState = remember {
        ChristmasSceneState(scope, soundEngine, voiceEngine, initialAnimEnabled = systemAnimEnabled)
    }

    // Genuine Android immersive full-screen toggle
    LaunchedEffect(sceneState.isFullscreen) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (sceneState.isFullscreen) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    val msgDeliverTitle = stringResource(R.string.msg_deliver_title)
    val msgDeliverSub = stringResource(R.string.msg_deliver_sub)
    val msgPresentTitle = stringResource(R.string.msg_present_title)
    val msgPresentSub = stringResource(R.string.msg_present_sub)
    val msgWave = stringResource(R.string.msg_wave)
    val msgDance = stringResource(R.string.msg_dance)
    val msgSit = stringResource(R.string.msg_sit)
    val msgFly = stringResource(R.string.msg_fly)
    val msgFinaleTitle = stringResource(R.string.msg_finale_title)
    val msgFinaleSub = stringResource(R.string.msg_finale_sub)
    val msgGiftArrivedTitle = stringResource(R.string.gifts_banner_sent_title)
    val msgGiftArrivedSub = stringResource(R.string.gifts_banner_sent_sub)
    val msgStudyTitle = stringResource(R.string.study_banner_title)
    val msgStudySub = stringResource(R.string.study_banner_sub)
    val msgOrnamentTap = stringResource(R.string.msg_ornament_tap)
    val msgSnowflakeTap = stringResource(R.string.msg_snowflake_tap)
    val msgUnderTreePresent = stringResource(R.string.msg_under_tree_present)
    val voiceArrive = stringResource(R.string.santa_voice_arrive)
    val voicePresent = stringResource(R.string.santa_voice_present)
    val voiceOpened = stringResource(R.string.santa_voice_opened)
    val letterBody = stringResource(R.string.letter_body)
    val cardBody = stringResource(R.string.card_body)

    LaunchedEffect(sceneState) {
        sceneState.msgDeliverTitle = msgDeliverTitle
        sceneState.msgDeliverSub = msgDeliverSub
        sceneState.msgPresentTitle = msgPresentTitle
        sceneState.msgPresentSub = msgPresentSub
        sceneState.msgWave = msgWave
        sceneState.msgDance = msgDance
        sceneState.msgSit = msgSit
        sceneState.msgFly = msgFly
        sceneState.msgFinaleTitle = msgFinaleTitle
        sceneState.msgFinaleSub = msgFinaleSub
        sceneState.msgGiftArrivedTitle = msgGiftArrivedTitle
        sceneState.msgGiftArrivedSub = msgGiftArrivedSub
        sceneState.msgStudyTitle = msgStudyTitle
        sceneState.msgStudySub = msgStudySub
        sceneState.msgOrnamentTap = msgOrnamentTap
        sceneState.msgSnowflakeTap = msgSnowflakeTap
        sceneState.msgUnderTreePresent = msgUnderTreePresent
        sceneState.voiceArriveLine = voiceArrive
        sceneState.voicePresentLine = voicePresent
        sceneState.voiceOpenedLine = voiceOpened
        sceneState.cardFullText = cardBody
    }

    DisposableEffect(Unit) {
        onDispose {
            soundEngine.release()
            voiceEngine.release()
        }
    }

    val navPhoto = stringResource(R.string.nav_photo)
    val navCard = stringResource(R.string.nav_card)
    val navStudy = stringResource(R.string.nav_study)
    val navSendGift = stringResource(R.string.nav_send_gift)
    val navGifts = stringResource(R.string.nav_gifts)
    val navWishes = stringResource(R.string.nav_wishes)
    val navIntro = stringResource(R.string.nav_intro)
    val navWave = stringResource(R.string.nav_wave)
    val navDance = stringResource(R.string.nav_dance)
    val navKiss = stringResource(R.string.nav_kiss)
    val navDeliver = stringResource(R.string.nav_deliver)
    val navSit = stringResource(R.string.nav_sit)
    val navStroll = stringResource(R.string.nav_stroll)
    val navFly = stringResource(R.string.nav_fly)
    val navFinale = stringResource(R.string.nav_finale)
    val navRestart = stringResource(R.string.nav_restart)
    val navMusicLabel = stringResource(
        if (soundEngine.isMusicPlaying) R.string.nav_music_pause else R.string.nav_music_play
    )
    val navAnimLabel = stringResource(
        if (sceneState.animEnabled) R.string.nav_anim_on else R.string.nav_anim_off
    )
    val navSoundLabel = stringResource(
        if (sceneState.soundEnabled) R.string.nav_sound_on else R.string.nav_sound_off
    )
    val navFullLabel = stringResource(
        if (sceneState.isFullscreen) R.string.nav_fullscreen_exit else R.string.nav_fullscreen_enter
    )

    val pills = listOf(
        NavPillItem("nav_photo", navPhoto, highlighted = true) { sceneState.openPhotoRevealFullscreen() },
        NavPillItem("nav_card", navCard) { sceneState.openCard() },
        NavPillItem("nav_study", navStudy, highlighted = true) { sceneState.openStudyInspiration() },
        NavPillItem("nav_send_gift", navSendGift, highlighted = true) {
            giftsViewModel.clearStatus()
            sceneState.openSendGift()
        },
        NavPillItem("nav_gifts", navGifts) { sceneState.openGiftsWall() },
        NavPillItem("nav_wishes", navWishes) { sceneState.openWishes() },
        NavPillItem("nav_intro", navIntro) { sceneState.playAction(SantaAction.INTRO) },
        NavPillItem("nav_wave", navWave) { sceneState.playAction(SantaAction.WAVE) },
        NavPillItem("nav_dance", navDance) { sceneState.playAction(SantaAction.DANCE) },
        NavPillItem("nav_kiss", navKiss) { sceneState.playAction(SantaAction.KISS) },
        NavPillItem("nav_deliver", navDeliver) { sceneState.playAction(SantaAction.DELIVER) },
        NavPillItem("nav_sit", navSit) { sceneState.playAction(SantaAction.SIT) },
        NavPillItem("nav_stroll", navStroll) { sceneState.playAction(SantaAction.STROLL) },
        NavPillItem("nav_fly", navFly) { sceneState.playAction(SantaAction.FLY) },
        NavPillItem("nav_finale", navFinale) { sceneState.playAction(SantaAction.FINALE) },
        NavPillItem("nav_music", navMusicLabel, highlighted = soundEngine.isMusicPlaying) {
            sceneState.toggleMusic()
        },
        NavPillItem("nav_anim", navAnimLabel, highlighted = sceneState.animEnabled) {
            sceneState.toggleAnimation()
        },
        NavPillItem("nav_sound", navSoundLabel, highlighted = sceneState.soundEnabled) {
            sceneState.toggleSound()
        },
        NavPillItem("nav_restart", navRestart) { sceneState.restartExperience() },
        NavPillItem("nav_fullscreen", navFullLabel) { sceneState.toggleFullscreen() }
    )

    // Subtle pulsing animation for the primary "OPEN YOUR SPECIAL GIFT 🎁" button
    val infinite = rememberInfiniteTransition(label = "cta_pulse")
    val ctaScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cta_scale"
    )

    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            ChristmasSceneCanvas(state = sceneState)

            // Typewriter festive banner positioned neatly below top controls
            if (sceneState.activeOverlay == ActiveOverlay.NONE && sceneState.messageTitle.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 56.dp, start = 16.dp, end = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TypewriterText(
                        text = sceneState.messageTitle,
                        animEnabled = sceneState.animEnabled,
                        charDelayMs = 26L,
                        style = TextStyle(
                            fontFamily = MountainsOfChristmasFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            lineHeight = 34.sp,
                            color = CreamWhite,
                            textAlign = TextAlign.Center,
                            shadow = nightShadowStyle(12f)
                        )
                    )
                    if (sceneState.messageSub.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(5.dp))
                        TypewriterText(
                            text = sceneState.messageSub,
                            animEnabled = sceneState.animEnabled,
                            charDelayMs = 22L,
                            startDelayMs = 360L,
                            style = TextStyle(
                                fontFamily = NunitoFont,
                                fontSize = 15.sp,
                                lineHeight = 20.sp,
                                color = CreamWhite,
                                textAlign = TextAlign.Center,
                                shadow = nightShadowStyle(10f)
                            )
                        )
                    }
                }
            }

            // Compact top-right media, voice, restart & full-screen toolbar (always >= 48dp touch target)
            if (sceneState.hasStarted && sceneState.activeOverlay == ActiveOverlay.NONE) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 4.dp, end = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = NightSkyDeep.copy(alpha = 0.56f),
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = { sceneState.toggleMusic() },
                            modifier = Modifier.testTag("toolbar_music_button")
                        ) {
                            Icon(
                                imageVector = if (soundEngine.isMusicPlaying) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                contentDescription = stringResource(R.string.cd_music_toggle),
                                tint = if (soundEngine.isMusicPlaying) GoldStar else CreamWhite
                            )
                        }
                    }
                    Surface(
                        color = NightSkyDeep.copy(alpha = 0.56f),
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = { sceneState.toggleSound() },
                            modifier = Modifier.testTag("toolbar_sound_button")
                        ) {
                            Icon(
                                imageVector = if (sceneState.soundEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = stringResource(R.string.cd_sound),
                                tint = if (sceneState.soundEnabled) CreamWhite else CreamWhite.copy(alpha = 0.55f)
                            )
                        }
                    }
                    Surface(
                        color = NightSkyDeep.copy(alpha = 0.56f),
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = { sceneState.replayVoice() },
                            modifier = Modifier.testTag("toolbar_voice_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RecordVoiceOver,
                                contentDescription = stringResource(R.string.cd_voice_replay),
                                tint = if (voiceEngine.isSpeaking) GoldStar else CreamWhite
                            )
                        }
                    }
                    Surface(
                        color = NightSkyDeep.copy(alpha = 0.56f),
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = { sceneState.restartExperience() },
                            modifier = Modifier.testTag("toolbar_restart_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = stringResource(R.string.cd_restart_movie),
                                tint = CreamWhite
                            )
                        }
                    }
                    Surface(
                        color = NightSkyDeep.copy(alpha = 0.56f),
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = { sceneState.toggleFullscreen() },
                            modifier = Modifier.testTag("toolbar_fullscreen_button")
                        ) {
                            Icon(
                                imageVector = if (sceneState.isFullscreen) {
                                    Icons.Rounded.FullscreenExit
                                } else {
                                    Icons.Rounded.Fullscreen
                                },
                                contentDescription = stringResource(R.string.cd_fullscreen_toggle),
                                tint = CreamWhite
                            )
                        }
                    }
                }
            }

            // Prominent interactive "OPEN YOUR SPECIAL GIFT 🎁" CTA when Santa presents the gift
            androidx.compose.animation.AnimatedVisibility(
                visible = sceneState.hasStarted &&
                    sceneState.giftStage == GiftStage.PRESENTED &&
                    sceneState.activeOverlay == ActiveOverlay.NONE,
                enter = fadeIn(tween(350)) + scaleIn(initialScale = 0.8f),
                exit = fadeOut(tween(200)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp, start = 20.dp, end = 20.dp)
            ) {
                Button(
                    onClick = { sceneState.openGift() },
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = CreamWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .graphicsLayer {
                            val sc = if (sceneState.animEnabled) ctaScale else 1f
                            scaleX = sc
                            scaleY = sc
                        }
                        .shadow(14.dp, RoundedCornerShape(30.dp), ambientColor = GoldStar, spotColor = GoldStar)
                        .border(2.dp, GoldStar, RoundedCornerShape(30.dp))
                        .testTag("open_special_gift_button")
                ) {
                    Text(
                        text = stringResource(R.string.open_special_gift_cta),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    )
                }
            }

            // Overlays
            when (sceneState.activeOverlay) {
                ActiveOverlay.NONE -> Unit
                ActiveOverlay.GIFT_PHOTO_TAG -> {
                    GiftPhotoTagOverlay(
                        animEnabled = sceneState.animEnabled,
                        onExpandPhoto = { sceneState.openPhotoRevealFullscreen() },
                        onReadLetter = { sceneState.openLoveLetterFromGift() },
                        onReplayVoice = { sceneState.replayVoice() },
                        onClose = { sceneState.closeOverlays() }
                    )
                }
                ActiveOverlay.PHOTO_REVEAL -> {
                    PhotoRevealOverlay(
                        animEnabled = sceneState.animEnabled,
                        onReplayVoice = { sceneState.replayVoice() },
                        onReplayGift = { sceneState.restartExperience() },
                        onClose = { sceneState.closeOverlays() }
                    )
                }
                ActiveOverlay.LETTER -> {
                    val activeGift = sceneState.openedGift
                    val liveGift = if (activeGift != null) {
                        (giftsState as? GiftsUiState.Success)
                            ?.gifts
                            ?.firstOrNull { it.id == activeGift.id }
                            ?: activeGift
                    } else null

                    LoveLetterOverlay(
                        letterText = liveGift?.message ?: letterBody,
                        giftOriginInRoot = sceneState.giftTopCenterScreen(),
                        animEnabled = sceneState.animEnabled,
                        revealTrigger = sceneState.letterRevealTrigger,
                        headerTitle = liveGift?.title,
                        headerSubtitle = liveGift?.let {
                            stringResource(R.string.gifts_from_fmt, it.senderName)
                        },
                        likeCount = liveGift?.likesCount,
                        onLike = if (liveGift != null) {
                            {
                                sceneState.triggerLikeBurst()
                                giftsViewModel.likeGift(liveGift.id)
                            }
                        } else null,
                        onFlyHome = { sceneState.playAction(SantaAction.FINALE) },
                        onDismiss = { sceneState.closeOverlays() }
                    )
                }
                ActiveOverlay.CARD -> {
                    val typed = cardBody.take(sceneState.cardTypedLength)
                    ChristmasCardOverlay(
                        typedText = typed,
                        isTyping = sceneState.cardTypedLength < cardBody.length,
                        animEnabled = sceneState.animEnabled,
                        onLeaveWish = { sceneState.openWishes() },
                        onClose = { sceneState.closeOverlays() }
                    )
                }
                ActiveOverlay.WISHES -> {
                    WishesOverlay(
                        viewModel = wishesViewModel,
                        animEnabled = sceneState.animEnabled,
                        onLikeWish = { wish ->
                            sceneState.triggerLikeBurst()
                            wishesViewModel.likeWish(wish.id)
                        },
                        onClose = { sceneState.closeOverlays() }
                    )
                }
                ActiveOverlay.SEND_GIFT -> {
                    SendGiftOverlay(
                        viewModel = giftsViewModel,
                        animEnabled = sceneState.animEnabled,
                        onGiftSent = { style -> sceneState.celebrateGiftSent(style) },
                        onOpenGiftsWall = { sceneState.openGiftsWall() },
                        onClose = { sceneState.closeOverlays() }
                    )
                }
                ActiveOverlay.GIFTS -> {
                    GiftsWallOverlay(
                        viewModel = giftsViewModel,
                        animEnabled = sceneState.animEnabled,
                        onOpenGift = { gift -> sceneState.openCommunityGift(gift) },
                        onLikeGift = { gift ->
                            sceneState.triggerLikeBurst()
                            giftsViewModel.likeGift(gift.id)
                        },
                        onSendNewGift = {
                            giftsViewModel.clearStatus()
                            sceneState.openSendGift()
                        },
                        onClose = { sceneState.closeOverlays() }
                    )
                }
                ActiveOverlay.STUDY -> {
                    StudyInspirationOverlay(
                        animEnabled = sceneState.animEnabled,
                        onCheer = { sceneState.celebrateStudyCheer() },
                        onLeaveWish = { sceneState.openWishes() },
                        onClose = { sceneState.closeOverlays() }
                    )
                }
            }

            // Initial "Neema, open your surprise 🎁" veil (starts audio only after click!)
            if (!sceneState.hasStarted) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NightSkyDeep.copy(alpha = 0.84f)),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = { sceneState.startSurprise() },
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CrimsonPrimary,
                            contentColor = CreamWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
                        modifier = Modifier
                            .heightIn(min = 56.dp)
                            .border(2.dp, GoldStar.copy(alpha = 0.85f), RoundedCornerShape(28.dp))
                            .testTag("start_surprise_button")
                    ) {
                        Text(
                            text = stringResource(R.string.start_surprise_cta),
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp)
                        )
                    }
                }
            }
        }

        // Scrollable bottom control bar (hidden automatically when immersive full screen is active)
        if (!sceneState.isFullscreen) {
            Surface(
                color = NightSkyNav,
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(items = pills, key = { it.tag }) { item ->
                        Button(
                            onClick = item.onClick,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (item.highlighted) NightButton.copy(alpha = 0.98f) else NightButton,
                                contentColor = if (item.highlighted) GoldStar else CreamWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag(item.tag)
                        ) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
