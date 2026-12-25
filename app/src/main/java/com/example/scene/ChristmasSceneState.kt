package com.example.scene

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.audio.ChristmasSoundEngine
import com.example.audio.ChristmasVoiceEngine
import com.example.audio.WaveType
import com.example.data.Gift
import com.example.data.GiftStyle
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonLid
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldStar
import com.example.ui.theme.HeartPink
import com.example.ui.theme.OrnamentBlue
import com.example.ui.theme.OrnamentRed
import com.example.ui.theme.PineGreen
import com.example.ui.theme.SparkMint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class ChristmasSceneState(
    private val scope: CoroutineScope,
    val soundEngine: ChristmasSoundEngine,
    val voiceEngine: ChristmasVoiceEngine,
    initialAnimEnabled: Boolean = true
) {
    companion object {
        const val STAGE_WIDTH = 400f
        const val STAGE_HEIGHT = 600f

        // Harmonious cinematic layout
        const val TREE_X = 94f
        const val TREE_Y = 532f
        const val NEEMA_PHOTO_X = 320f
        const val NEEMA_PHOTO_Y = 474f
        const val NEEMA_PHOTO_W = 78f
        const val NEEMA_PHOTO_H = 104f
        const val GIFT_X = 226f
        const val GIFT_Y = 542f
        const val CARD_X = 56f
        const val CARD_Y = 576f
        const val SANTA_GROUND_Y = 546f

        val FIREWORK_COLORS = listOf(GoldStar, HeartPink, OrnamentBlue, SparkMint, CreamWhite)
    }

    // Frame tick driving smooth 60fps Canvas redraws
    var frameTick by mutableIntStateOf(0)
        private set
    var timeSec by mutableFloatStateOf(0f)
        private set

    // Santa transform & pose
    var santaX by mutableFloatStateOf(-80f)
    var santaY by mutableFloatStateOf(SANTA_GROUND_Y)
    var santaDir by mutableFloatStateOf(1f)
    var santaAlpha by mutableFloatStateOf(1f)
    var santaMode by mutableStateOf(SantaMode.IDLE)
    var holdingGift by mutableStateOf(false)

    // Current smoothed joint pose
    var curAL by mutableFloatStateOf(8f)
    var curEL by mutableFloatStateOf(0f)
    var curAR by mutableFloatStateOf(-8f)
    var curER by mutableFloatStateOf(0f)
    var curLL by mutableFloatStateOf(0f)
    var curLR by mutableFloatStateOf(0f)
    var curH by mutableFloatStateOf(0f)
    var curB by mutableFloatStateOf(0f)
    var curLean by mutableFloatStateOf(0f)
    var curKneel by mutableFloatStateOf(0f)

    // Special Gift cinematic state
    var giftStage by mutableStateOf(GiftStage.HIDDEN)
    var giftVisible by mutableStateOf(false)
    var giftOpen by mutableStateOf(false)
    var giftGlowing by mutableStateOf(false)
    var ribbonUntieProgress by mutableFloatStateOf(0f)
    var bowFlyProgress by mutableFloatStateOf(0f)
    var giftLidProgress by mutableFloatStateOf(0f)
    var giftLightBeamProgress by mutableFloatStateOf(0f)
    var giftFloatOffset by mutableFloatStateOf(0f)
    var activeGiftStyle by mutableStateOf(GiftStyle.CRIMSON)
    var openedGift by mutableStateOf<Gift?>(null)

    // Sleigh state
    var sleighVisible by mutableStateOf(false)
    var sleighProgress by mutableFloatStateOf(0f)
    var sleighY by mutableFloatStateOf(215f)
    var sleighHearts by mutableStateOf(false)

    // Banner message
    var messageTitle by mutableStateOf("")
    var messageSub by mutableStateOf("")

    // UI toggles & overlays
    var hasStarted by mutableStateOf(false)
    var animEnabled by mutableStateOf(initialAnimEnabled)
    var soundEnabled by mutableStateOf(true)
    var isFullscreen by mutableStateOf(false)
    var activeOverlay by mutableStateOf(ActiveOverlay.NONE)
    var letterRevealTrigger by mutableIntStateOf(0)
        private set
    var cardTypedLength by mutableIntStateOf(0)
        private set

    // Screen mapping updated by Canvas draw
    @Volatile
    var stageScale: Float = 1f
    @Volatile
    var stageOffsetX: Float = 0f
    @Volatile
    var stageOffsetY: Float = 0f
    @Volatile
    var canvasWidth: Float = 400f
    @Volatile
    var canvasHeight: Float = 600f

    // Decorative stars, realistic snowfall, sparkles, ornaments & wrapped presents
    val stars: List<StarDot> = List(95) { i ->
        StarDot(
            x = rand(-360f, 760f),
            y = rand(-120f, 405f),
            r = rand(0.6f, 2.0f),
            twinkles = i % 2 == 0,
            phase = rand(0f, (PI * 2).toFloat())
        )
    }

    val flakes: List<SnowFlake> = List(88) { i ->
        val isBig = i % 7 == 0
        SnowFlake(
            x = Random.nextFloat(),
            y = Random.nextFloat(),
            vxDrift = rand(-0.012f, 0.012f),
            r = if (isBig) rand(3.6f, 5.2f) else rand(1.1f, 3.0f),
            speed = if (isBig) rand(0.032f, 0.06f) else rand(0.018f, 0.055f),
            alpha = if (isBig) 0.90f else rand(0.45f, 0.85f),
            isCrystal = isBig
        )
    }

    val ornaments: List<TreeOrnament> = listOf(
        TreeOrnament(-22f, -206f, 6.2f, OrnamentRed, 0.0f),
        TreeOrnament(20f, -195f, 5.8f, OrnamentBlue, 1.1f),
        TreeOrnament(-34f, -142f, 6.4f, GoldStar, 2.2f),
        TreeOrnament(34f, -135f, 6.2f, HeartPink, 3.0f),
        TreeOrnament(-52f, -72f, 6.6f, OrnamentBlue, 4.1f),
        TreeOrnament(10f, -92f, 6.0f, OrnamentRed, 5.0f),
        TreeOrnament(50f, -64f, 6.4f, GoldStar, 5.7f)
    )

    val treePresents: List<WrappedPresent> = listOf(
        WrappedPresent(
            x = TREE_X - 48f, y = TREE_Y + 6f, width = 30f, height = 22f,
            bodyColor = PineGreen, lidColor = Color(0xFF219663), ribbonColor = GoldStar
        ),
        WrappedPresent(
            x = TREE_X + 26f, y = TREE_Y + 10f, width = 34f, height = 24f,
            bodyColor = Color(0xFFD9A227), lidColor = GoldStar, ribbonColor = CrimsonPrimary
        ),
        WrappedPresent(
            x = TREE_X + 58f, y = TREE_Y + 4f, width = 26f, height = 20f,
            bodyColor = Color(0xFFD94A6E), lidColor = HeartPink, ribbonColor = CreamWhite
        )
    )

    val particles: MutableList<Particle> = mutableListOf()

    private var actionJob: Job? = null
    private var cardTypeJob: Job? = null
    private var runId: Int = 0
    private var lastTrailSpawnTime: Float = 0f

    // Localized copy injected by UI
    var msgDeliverTitle: String = "Ho Ho Ho! Merry Christmas, Neema! 🎅"
    var msgDeliverSub: String = "Tap the glowing gift"
    var msgPresentTitle: String = "A special gift for you, Neema! 🎁"
    var msgPresentSub: String = "Neema, I have something very special for you this Christmas!"
    var msgWave: String = "Santa says hello, Neema 👋"
    var msgDance: String = "Christmas dance! 🎶"
    var msgSit: String = "Santa is resting by the tree"
    var msgFly: String = "Look up, Neema! 🛷"
    var msgFinaleTitle: String = "Ho Ho Ho! Merry Christmas, My Dearest Neema! ❤️"
    var msgFinaleSub: String = "May your Christmas be magical and your 2027 be filled with love, happiness and beautiful memories."
    var msgGiftArrivedTitle: String = "A new gift arrived for Neema! 🎁"
    var msgGiftArrivedSub: String = "Tap Gifts to unwrap the words inside"
    var msgStudyTitle: String = "All the best in your studies, Neema! 📚✨"
    var msgStudySub: String = "You've got this — keep shining bright"
    var msgOrnamentTap: String = "Twinkle chime! ✨"
    var msgSnowflakeTap: String = "Snowflake sparkle! ❄️"
    var msgUnderTreePresent: String = "Merry Christmas, Neema! Another tiny surprise under the tree 🎁"
    var voiceArriveLine: String = "Ho! Ho! Ho! Merry Christmas, Neema!"
    var voicePresentLine: String = "Neema, I have something very special for you this Christmas!"
    var voiceOpenedLine: String = "Merry Christmas, Neema! May your New Year be filled with happiness and beautiful memories!"
    var cardFullText: String = ""

    fun previewIdleWave() {
        santaX = 148f
        santaDir = 1f
        santaAlpha = 1f
        santaMode = SantaMode.WAVE
        giftVisible = true
        giftGlowing = true
        giftOpen = false
        giftStage = GiftStage.PRESENTED
    }

    fun stageToScreen(x: Float, y: Float): Offset =
        Offset(stageOffsetX + x * stageScale, stageOffsetY + y * stageScale)

    fun screenToStage(x: Float, y: Float): Offset {
        val s = if (stageScale > 0.001f) stageScale else 1f
        return Offset((x - stageOffsetX) / s, (y - stageOffsetY) / s)
    }

    fun giftTopCenterScreen(): Offset = stageToScreen(GIFT_X, GIFT_Y - 46f)

    fun toggleAnimation() {
        animEnabled = !animEnabled
        if (!animEnabled) {
            sleighVisible = false
            giftLidProgress = if (giftOpen) 1f else 0f
            ribbonUntieProgress = if (giftOpen) 1f else 0f
            bowFlyProgress = if (giftOpen) 1f else 0f
            giftLightBeamProgress = if (giftOpen) 0.5f else 0f
            giftFloatOffset = 0f
        }
    }

    fun toggleSound() {
        soundEnabled = !soundEnabled
        soundEngine.soundEnabled = soundEnabled
        voiceEngine.voiceEnabled = soundEnabled
        if (!soundEnabled) {
            soundEngine.pauseMusic()
            voiceEngine.stop()
        }
    }

    fun toggleMusic() {
        if (!soundEnabled) {
            soundEnabled = true
            soundEngine.soundEnabled = true
            voiceEngine.voiceEnabled = true
        }
        soundEngine.toggleMusic()
    }

    fun toggleFullscreen() {
        isFullscreen = !isFullscreen
    }

    fun replayVoice() {
        if (!soundEnabled) {
            soundEnabled = true
            soundEngine.soundEnabled = true
            voiceEngine.voiceEnabled = true
        }
        if (voiceEngine.lastSpokenLine.isBlank()) {
            voiceEngine.speak(voiceArriveLine)
        } else {
            voiceEngine.replayLast()
        }
    }

    fun stepFrame(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0f, 0.05f)
        timeSec += dt

        val target = if (animEnabled) computePose(timeSec) else ScenePose(aL = 10f, aR = -10f)
        val lerp = min(1f, dt * 12f)
        curAL += (target.aL - curAL) * lerp
        curEL += (target.eL - curEL) * lerp
        curAR += (target.aR - curAR) * lerp
        curER += (target.eR - curER) * lerp
        curLL += (target.lL - curLL) * lerp
        curLR += (target.lR - curLR) * lerp
        curH += (target.h - curH) * lerp
        curB += (target.b - curB) * lerp
        curLean += (target.lean - curLean) * lerp
        curKneel += (target.kneel - curKneel) * lerp

        // Gentle magical float when gift is presented
        giftFloatOffset = if (giftStage == GiftStage.PRESENTED && animEnabled) {
            -6f + sin(timeSec * 2.8f) * 5f
        } else {
            giftFloatOffset * (1f - min(1f, dt * 8f))
        }

        // Decay ornament pulses & wrapped present bounces
        for (o in ornaments) {
            if (o.pulse > 0f) o.pulse = (o.pulse - dt * 1.9f).coerceAtLeast(0f)
        }
        for (p in treePresents) {
            if (p.bounce > 0f) p.bounce = (p.bounce - dt * 2.6f).coerceAtLeast(0f)
        }

        // Ambient golden shimmer around floating presented gift
        if (giftStage == GiftStage.PRESENTED && animEnabled && Random.nextFloat() < 0.25f) {
            burstStage(
                stageX = GIFT_X + rand(-28f, 28f),
                stageY = GIFT_Y - rand(10f, 44f) + giftFloatOffset,
                count = 1,
                isHeart = false,
                spread = 28f,
                color = GoldStar,
                isStar = true
            )
        }

        // Sleigh ride
        if (sleighVisible) {
            sleighProgress += dt / 6.2f
            val u = sleighProgress
            val sx = -270f + u * 760f
            val sy = sleighY - sin(u * PI.toFloat()) * 50f + sin(timeSec * 4f) * 7f
            if (Random.nextFloat() < 0.78f) {
                burstStage(sx, sy + 18f, 1, isHeart = false, spread = 20f, color = GoldStar, isStar = true)
                burstStage(sx, sy + 24f, 1, isHeart = false, spread = 15f, color = CreamWhite)
            }
            if (sleighHearts && Random.nextFloat() < 0.28f) {
                burstStage(sx, sy, 1, isHeart = true, spread = 24f, color = HeartPink)
            }
            if (u >= 1f) {
                sleighVisible = false
            }
        }

        // Snowfall with realistic gentle wind sway
        if (animEnabled) {
            for (f in flakes) {
                f.y += f.speed * dt
                f.x += (f.vxDrift + sin(timeSec * 0.9f + f.y * 8f) * 0.008f) * dt
                if (f.y > 1.02f) {
                    f.y = -0.02f
                    f.x = Random.nextFloat()
                }
                if (f.x < -0.03f) f.x = 1.03f
                if (f.x > 1.03f) f.x = -0.03f
            }
        }

        // Burst particles update (screen space)
        var idx = particles.size - 1
        while (idx >= 0) {
            val p = particles[idx]
            p.life -= dt
            if (p.life <= 0f) {
                particles.removeAt(idx)
            } else {
                p.x += p.vx * dt
                p.y += p.vy * dt
                p.vy += p.gravity * dt
                p.vx *= 0.975f
            }
            idx--
        }

        frameTick++
    }

    private fun computePose(t: Float): ScenePose {
        var aL = 10f
        var eL = -5f
        var aR = -10f
        var eR = 5f
        var lL = 0f
        var lR = 0f
        var h = 0f
        var b = sin(t * 2f) * 1.6f
        var lean = 0f
        var kneel = 0f

        when (santaMode) {
            SantaMode.IDLE -> Unit
            SantaMode.WALK -> {
                val k = sin(t * 7.2f)
                lL = k * 27f
                lR = -k * 27f
                aL = 16f + k * 20f
                aR = -16f + k * 20f
                b = -abs(cos(t * 7.2f)) * 5.5f
                h = k * 2.5f
            }
            SantaMode.CARRY_WALK -> {
                val k = sin(t * 6.8f)
                lL = k * 24f
                lR = -k * 24f
                // Both arms curved forward holding the large Christmas gift box!
                aL = -46f + k * 3f
                eL = -24f
                aR = -56f - k * 3f
                eR = -20f
                b = -abs(cos(t * 6.8f)) * 4.5f
                lean = 5f
                h = k * 2.5f
            }
            SantaMode.KNEEL_OFFER -> {
                // Bend gently toward Neema while extending both hands to present the gift
                kneel = 1f
                lL = -26f
                lR = 32f
                b = 18f
                lean = 18f
                aL = -68f
                eL = -12f
                aR = -76f
                eR = -8f
                h = -10f
            }
            SantaMode.RELEASE_GIFT -> {
                kneel = 0.5f
                lL = -12f
                lR = 14f
                b = 8f
                lean = 10f
                aL = -84f
                eL = -4f
                aR = -92f
                eR = -2f
                h = -6f
            }
            SantaMode.WAVE -> {
                aR = -126f
                eR = -35f + sin(t * 11f) * 30f
                h = 5f
            }
            SantaMode.NOD -> {
                h = sin(t * 9f) * 11f
            }
            SantaMode.KISS -> {
                aR = -30f
                eR = 164f
                h = -6f
            }
            SantaMode.BLOW -> {
                aR = -95f
                eR = 8f
                h = 7f
            }
            SantaMode.DANCE -> {
                val k = sin(t * 8f)
                aL = 110f + k * 40f
                eL = 30f
                aR = -110f + k * 40f
                eR = -30f
                lL = maxOf(0f, k) * 40f
                lR = -maxOf(0f, -k) * 40f
                b = -abs(k) * 16f
                h = k * 12f
                lean = k * 7f
            }
            SantaMode.SIT -> {
                lL = -78f
                lR = -88f
                b = 34f
                aL = 35f
                aR = -35f
                h = sin(t * 2f) * 4f
            }
            SantaMode.POINT -> {
                aR = -62f + sin(t * 7f) * 4f
                eR = -4f
                h = 6f
            }
            SantaMode.BAG -> {
                aL = 55f
                eL = 60f
                aR = 45f
                eR = 30f
                h = -8f
            }
            SantaMode.PLACE -> {
                aR = -40f
                eR = -10f
                lean = 28f
                b = 14f
                lL = -12f
                lR = 12f
            }
            SantaMode.THROW -> {
                aR = -170f + sin(t * 9f) * 65f
                eR = -20f
                lean = sin(t * 9f) * 6f
            }
        }
        return ScenePose(aL, eL, aR, eR, lL, lR, h, b, lean, kneel)
    }

    fun burstStage(
        stageX: Float,
        stageY: Float,
        count: Int,
        isHeart: Boolean,
        spread: Float = 180f,
        color: Color = GoldStar,
        isStar: Boolean = false
    ) {
        val origin = stageToScreen(stageX, stageY)
        burstScreen(origin, count, isHeart, spread, color, isStar)
    }

    fun burstScreen(
        origin: Offset,
        count: Int,
        isHeart: Boolean,
        spread: Float = 160f,
        color: Color = GoldStar,
        isStar: Boolean = false
    ) {
        val vScale = (stageScale.coerceIn(0.9f, 3.2f)) * 0.72f
        repeat(count) {
            if (particles.size > 520) return
            val angle = rand(0f, (PI * 2).toFloat())
            val speed = rand(18f, spread) * vScale
            val maxLife = rand(0.75f, 1.95f)
            particles.add(
                Particle(
                    x = origin.x,
                    y = origin.y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    life = maxLife,
                    maxLife = maxLife,
                    isHeart = isHeart,
                    isStar = isStar,
                    color = if (isHeart) HeartPink else color,
                    gravity = (if (isHeart) -34f else 62f) * vScale,
                    r = rand(2.2f, 4.4f) * stageScale.coerceIn(1.2f, 2.8f) * 0.65f
                )
            )
        }
    }

    fun emitTouchTrail(screenOffset: Offset) {
        if (!animEnabled || activeOverlay != ActiveOverlay.NONE) return
        if (timeSec - lastTrailSpawnTime < 0.025f) return
        lastTrailSpawnTime = timeSec
        val col = if (Random.nextFloat() < 0.6f) GoldStar else if (Random.nextFloat() < 0.5f) HeartPink else CreamWhite
        burstScreen(
            origin = screenOffset,
            count = 2,
            isHeart = Random.nextFloat() < 0.18f,
            spread = 52f,
            color = col,
            isStar = Random.nextFloat() < 0.65f
        )
    }

    private fun startNewRun(): Int {
        runId++
        actionJob?.cancel()
        cardTypeJob?.cancel()
        closeOverlays()
        holdingGift = false
        santaMode = SantaMode.IDLE
        santaDir = 1f
        sleighVisible = false
        return runId
    }

    fun closeOverlays() {
        cardTypeJob?.cancel()
        activeOverlay = ActiveOverlay.NONE
    }

    fun startSurprise() {
        hasStarted = true
        if (soundEnabled) {
            soundEngine.startMusic()
        }
        playAction(SantaAction.INTRO)
    }

    fun restartExperience() {
        hasStarted = true
        activeOverlay = ActiveOverlay.NONE
        openedGift = null
        activeGiftStyle = GiftStyle.CRIMSON
        resetGiftState()
        playAction(SantaAction.INTRO)
    }

    private fun resetGiftState() {
        giftStage = GiftStage.HIDDEN
        giftVisible = false
        giftOpen = false
        giftGlowing = false
        ribbonUntieProgress = 0f
        bowFlyProgress = 0f
        giftLidProgress = 0f
        giftLightBeamProgress = 0f
        giftFloatOffset = 0f
    }

    fun playAction(action: SantaAction) {
        val id = startNewRun()
        actionJob = scope.launch {
            when (action) {
                SantaAction.INTRO -> runCinematicIntro(id)
                SantaAction.DELIVER -> runCinematicDeliver(id)
                SantaAction.WAVE -> {
                    ensureSanta(id)
                    say(msgWave)
                    voiceEngine.speak(voiceArriveLine)
                    act(id, SantaMode.WAVE, 2600L)
                }
                SantaAction.DANCE -> {
                    ensureSanta(id)
                    say(msgDance)
                    soundEngine.playBells()
                    act(id, SantaMode.DANCE, 4800L)
                }
                SantaAction.KISS -> {
                    ensureSanta(id)
                    act(id, SantaMode.KISS, 850L)
                    santaMode = SantaMode.BLOW
                    burstStage(santaX + 55f, santaY - 135f, 16, isHeart = true, spread = 85f)
                    soundEngine.playSnowSparkle()
                    tween(id, 1300L)
                    santaMode = SantaMode.IDLE
                }
                SantaAction.SIT -> {
                    ensureSanta(id)
                    walk(id, 152f, carry = false)
                    santaMode = SantaMode.SIT
                    say(msgSit)
                }
                SantaAction.STROLL -> {
                    ensureSanta(id)
                    walk(id, 268f, carry = false)
                    walk(id, 52f, carry = false)
                    walk(id, 145f, carry = false)
                }
                SantaAction.FLY -> {
                    say(msgFly)
                    launchSleigh(hearts = false)
                }
                SantaAction.FINALE -> runFinale(id)
            }
        }
    }

    private suspend fun runCinematicIntro(id: Int) {
        resetGiftState()
        activeGiftStyle = GiftStyle.CRIMSON
        santaX = -80f
        santaAlpha = 1f
        say("")
        launchSleigh(hearts = false)
        tween(id, 1100L)
        // Santa enters carrying the big Christmas gift box!
        holdingGift = true
        giftStage = GiftStage.CARRIED
        walk(id, 88f, carry = true)
        say(msgDeliverTitle)
        voiceEngine.speak(voiceArriveLine)
        soundEngine.playHoho()
        act(id, SantaMode.WAVE, 1450L)
        act(id, SantaMode.NOD, 650L)
        runCinematicDeliverFromHere(id)
    }

    private suspend fun runCinematicDeliver(id: Int) {
        resetGiftState()
        activeGiftStyle = GiftStyle.CRIMSON
        ensureSanta(id)
        holdingGift = true
        giftStage = GiftStage.CARRIED
        runCinematicDeliverFromHere(id)
    }

    private suspend fun runCinematicDeliverFromHere(id: Int) {
        // Walk toward Neema's photograph
        walk(id, 174f, carry = true)
        // Kneel / bend gently and extend hands to offer the gift
        say(msgPresentTitle, msgPresentSub)
        voiceEngine.speak(voicePresentLine)
        act(id, SantaMode.KNEEL_OFFER, 1450L)
        // Smooth hand movement releasing the gift onto its floating spot
        act(id, SantaMode.RELEASE_GIFT, 700L)
        holdingGift = false
        giftVisible = true
        giftOpen = false
        giftGlowing = true
        giftStage = GiftStage.PRESENTED
        burstStage(GIFT_X, GIFT_Y - 24f, 45, isHeart = false, spread = 120f, color = GoldStar, isStar = true)
        burstStage(GIFT_X, GIFT_Y - 30f, 14, isHeart = true, spread = 90f, color = HeartPink)
        soundEngine.playGiftOpenMagic()
        // Step back smoothly, smile and wave
        walk(id, 134f, carry = false)
        santaMode = SantaMode.WAVE
        tween(id, 1600L)
        if (id == runId) {
            santaMode = SantaMode.POINT
        }
    }

    private suspend fun runFinale(id: Int) {
        ensureSanta(id)
        say("")
        act(id, SantaMode.DANCE, 1900L)
        act(id, SantaMode.WAVE, 1500L)
        burstStage(santaX, santaY - 90f, 110, isHeart = false, spread = 200f, color = GoldStar, isStar = true)
        soundEngine.playTone(1568.0, 0.8)
        tween(id, 900L) { u -> santaAlpha = 1f - u }
        say(msgFinaleTitle)
        voiceEngine.speak(voiceOpenedLine)
        launchSleigh(hearts = true)
        tween(id, 2800L)
        say(msgFinaleTitle, msgFinaleSub)
        soundEngine.playHoho()
        tween(id, 3000L)
        burstStage(320f, 160f, 80, isHeart = false, spread = 160f, color = GoldStar, isStar = true)
    }

    /**
     * Multi-step interactive special gift opening:
     * 1. Ribbon unties
     * 2. Animated red bow moves away
     * 3. Gift box lid opens
     * 4. Golden particles & light beam emerge
     * 5. Original photograph appears inside the gift with personalized gift tag
     * 6. Santa speaks post-open greeting & plays celebration melody
     */
    fun openGift() {
        if (!giftVisible && giftStage != GiftStage.OPENED && giftStage != GiftStage.OPENING) return
        val id = startNewRun()
        openedGift = null
        activeGiftStyle = GiftStyle.CRIMSON
        giftVisible = true
        giftGlowing = false
        giftStage = GiftStage.OPENING
        santaMode = SantaMode.DANCE
        say("")
        soundEngine.playGiftOpenMagic()

        actionJob = scope.launch {
            // Phase 1: Golden ribbon unties
            tween(id, 520L) { u ->
                ribbonUntieProgress = u
            }
            // Phase 2: Red bow floats & flies away realistically
            burstStage(GIFT_X, GIFT_Y - 46f, 28, isHeart = false, spread = 110f, color = GoldStar, isStar = true)
            tween(id, 540L) { u ->
                bowFlyProgress = u
            }
            // Phase 3: Gift lid swings open & golden light beam bursts skyward!
            giftOpen = true
            soundEngine.playBells()
            burstStage(GIFT_X, GIFT_Y - 26f, 95, isHeart = false, spread = 210f, color = GoldStar, isStar = true)
            burstStage(GIFT_X, GIFT_Y - 28f, 28, isHeart = true, spread = 140f, color = HeartPink)
            tween(id, 780L) { u ->
                giftLidProgress = u
                giftLightBeamProgress = u
            }
            if (id != runId) return@launch
            giftStage = GiftStage.OPENED
            activeOverlay = ActiveOverlay.GIFT_PHOTO_TAG
            voiceEngine.speak(voiceOpenedLine)
            soundEngine.playCelebrationMelody()

            // Continuous celebratory golden fireworks & hearts
            repeat(6) { k ->
                if (id != runId) return@launch
                burstStage(
                    stageX = rand(55f, 345f),
                    stageY = rand(105f, 290f),
                    count = 48,
                    isHeart = k % 2 == 1,
                    spread = 155f,
                    color = FIREWORK_COLORS[k % FIREWORK_COLORS.size],
                    isStar = k % 2 == 0
                )
                tween(id, 760L)
            }
            if (id == runId) santaMode = SantaMode.WAVE
        }
    }

    fun openPhotoRevealFullscreen() {
        closeOverlays()
        activeOverlay = ActiveOverlay.PHOTO_REVEAL
        burstStage(200f, 250f, 45, isHeart = true, spread = 165f, color = HeartPink)
        burstStage(200f, 230f, 55, isHeart = false, spread = 180f, color = GoldStar, isStar = true)
        soundEngine.playSnowSparkle()
    }

    fun openLoveLetterFromGift() {
        closeOverlays()
        openedGift = null
        activeOverlay = ActiveOverlay.LETTER
        letterRevealTrigger++
        burstStage(GIFT_X, GIFT_Y - 30f, 50, isHeart = false, spread = 180f, color = GoldStar, isStar = true)
        soundEngine.playBells()
    }

    fun openCommunityGift(gift: Gift) {
        val id = startNewRun()
        openedGift = gift
        activeGiftStyle = gift.style
        giftVisible = true
        giftOpen = true
        giftLidProgress = 1f
        ribbonUntieProgress = 1f
        bowFlyProgress = 1f
        giftLightBeamProgress = 0.8f
        giftStage = GiftStage.OPENED
        giftGlowing = false
        santaMode = SantaMode.DANCE
        say("")
        burstStage(GIFT_X, GIFT_Y - 26f, 95, isHeart = false, spread = 220f, color = GoldStar, isStar = true)
        burstStage(GIFT_X, GIFT_Y - 28f, 30, isHeart = true, spread = 130f, color = HeartPink)
        soundEngine.playGiftOpenMagic()

        actionJob = scope.launch {
            tween(id, 650L)
            if (id != runId) return@launch
            santaMode = SantaMode.IDLE
            activeOverlay = ActiveOverlay.LETTER
            letterRevealTrigger++

            repeat(6) { k ->
                if (id != runId) return@launch
                burstStage(
                    stageX = rand(50f, 350f),
                    stageY = rand(100f, 300f),
                    count = 50,
                    isHeart = k % 2 == 1,
                    spread = 160f,
                    color = FIREWORK_COLORS[k % FIREWORK_COLORS.size],
                    isStar = k % 2 == 0
                )
                soundEngine.playTone(
                    freqHz = rand(220f, 540f).toDouble(),
                    durationSec = 0.28,
                    delaySec = 0.0,
                    type = WaveType.TRIANGLE,
                    volume = 0.055
                )
                tween(id, 650L)
            }
        }
    }

    fun celebrateGiftSent(style: GiftStyle) {
        activeGiftStyle = style
        giftVisible = true
        giftOpen = false
        ribbonUntieProgress = 0f
        bowFlyProgress = 0f
        giftLidProgress = 0f
        giftLightBeamProgress = 0f
        giftStage = GiftStage.PRESENTED
        giftGlowing = true
        say(msgGiftArrivedTitle, msgGiftArrivedSub)
        burstStage(GIFT_X, GIFT_Y - 28f, 65, isHeart = false, spread = 160f, color = GoldStar, isStar = true)
        burstStage(GIFT_X, GIFT_Y - 36f, 22, isHeart = true, spread = 120f, color = HeartPink)
        soundEngine.playBells()
    }

    fun triggerLikeBurst() {
        burstStage(rand(110f, 290f), rand(180f, 380f), 16, isHeart = true, spread = 115f, color = HeartPink)
        soundEngine.playTone(1319.0, 0.14, type = WaveType.SINE, volume = 0.06)
    }

    fun openSendGift() {
        closeOverlays()
        activeOverlay = ActiveOverlay.SEND_GIFT
    }

    fun openGiftsWall() {
        closeOverlays()
        activeOverlay = ActiveOverlay.GIFTS
    }

    fun openStudyInspiration() {
        closeOverlays()
        activeOverlay = ActiveOverlay.STUDY
        say(msgStudyTitle, msgStudySub)
        santaMode = SantaMode.WAVE
        burstStage(200f, 220f, 45, isHeart = false, spread = 160f, color = GoldStar, isStar = true)
        burstStage(200f, 240f, 18, isHeart = true, spread = 110f, color = HeartPink)
        soundEngine.playTone(1047.0, 0.25, delaySec = 0.0, type = WaveType.SINE, volume = 0.06)
        soundEngine.playTone(1319.0, 0.28, delaySec = 0.14, type = WaveType.SINE, volume = 0.06)
        soundEngine.playTone(1568.0, 0.42, delaySec = 0.28, type = WaveType.SINE, volume = 0.07)
    }

    fun celebrateStudyCheer() {
        santaMode = SantaMode.DANCE
        burstStage(rand(90f, 310f), rand(140f, 320f), 42, isHeart = false, spread = 160f, color = GoldStar, isStar = true)
        burstStage(rand(90f, 310f), rand(160f, 340f), 20, isHeart = true, spread = 120f, color = HeartPink)
        soundEngine.playTone(1568.0, 0.22, type = WaveType.TRIANGLE, volume = 0.06)
    }

    fun openCard() {
        closeOverlays()
        activeOverlay = ActiveOverlay.CARD
        cardTypedLength = 0
        burstStage(CARD_X, 550f, 30, isHeart = true, spread = 100f)
        soundEngine.playTone(1047.0, 0.4)
        val total = cardFullText.length
        cardTypeJob = scope.launch {
            while (cardTypedLength < total && isActive) {
                cardTypedLength++
                delay(40L)
            }
        }
    }

    fun openWishes() {
        closeOverlays()
        activeOverlay = ActiveOverlay.WISHES
    }

    fun handleStageTap(screenOffset: Offset) {
        if (!hasStarted || activeOverlay != ActiveOverlay.NONE) return
        val p = screenToStage(screenOffset.x, screenOffset.y)

        // 1. Special gift hitbox (generous for mobile touch!)
        if (giftVisible && p.x in (GIFT_X - 48f)..(GIFT_X + 48f) && p.y in (GIFT_Y - 76f)..(GIFT_Y + 18f)) {
            openGift()
            return
        }

        // 2. Neema's portrait pedestal -> expand full-screen photo reveal!
        if (p.x in (NEEMA_PHOTO_X - NEEMA_PHOTO_W / 2f - 10f)..(NEEMA_PHOTO_X + NEEMA_PHOTO_W / 2f + 10f) &&
            p.y in (NEEMA_PHOTO_Y - NEEMA_PHOTO_H / 2f - 12f)..(NEEMA_PHOTO_Y + NEEMA_PHOTO_H / 2f + 12f)
        ) {
            openPhotoRevealFullscreen()
            return
        }

        // 3. Card hitbox
        if (p.x in (CARD_X - 50f)..(CARD_X + 50f) && p.y in (CARD_Y - 40f)..(CARD_Y + 38f)) {
            openCard()
            return
        }

        // 4. Clickable Christmas tree ornaments
        ornaments.forEachIndexed { idx, orn ->
            val ox = TREE_X + orn.relX
            val oy = TREE_Y + orn.relY
            if (hypot(p.x - ox, p.y - oy) <= orn.radius + 16f) {
                orn.pulse = 1f
                burstStage(ox, oy, 22, isHeart = false, spread = 95f, color = orn.color, isStar = true)
                soundEngine.playOrnamentChime(idx)
                say(msgOrnamentTap)
                return
            }
        }

        // 5. Clickable wrapped presents under the tree
        treePresents.forEachIndexed { idx, box ->
            if (p.x in (box.x - box.width / 2f - 10f)..(box.x + box.width / 2f + 10f) &&
                p.y in (box.y - box.height - 14f)..(box.y + 8f)
            ) {
                box.bounce = 1f
                burstStage(box.x, box.y - box.height, 26, isHeart = idx == 2, spread = 110f, color = box.ribbonColor, isStar = true)
                soundEngine.playOrnamentChime(idx + 3)
                say(msgUnderTreePresent)
                return
            }
        }

        // 6. Clickable snowflakes anywhere in the night sky!
        val normX = (screenOffset.x / canvasWidth.coerceAtLeast(1f)).coerceIn(0f, 1f)
        val normY = (screenOffset.y / canvasHeight.coerceAtLeast(1f)).coerceIn(0f, 1f)
        var hitSnow = false
        for (f in flakes) {
            val dx = (f.x - normX) * canvasWidth
            val dy = (f.y - normY) * canvasHeight
            if (hypot(dx, dy) <= 44f) {
                burstScreen(
                    origin = Offset(f.x * canvasWidth, f.y * canvasHeight),
                    count = 16,
                    isHeart = false,
                    spread = 95f,
                    color = CreamWhite,
                    isStar = true
                )
                f.y = -0.04f
                f.x = Random.nextFloat()
                hitSnow = true
                break
            }
        }
        if (hitSnow) {
            soundEngine.playSnowSparkle()
            say(msgSnowflakeTap)
        } else {
            // Subtle touch magic sparkle on empty sky taps
            burstScreen(screenOffset, 10, isHeart = false, spread = 75f, color = GoldStar, isStar = true)
            soundEngine.playSnowSparkle()
        }
    }

    private fun launchSleigh(hearts: Boolean) {
        if (!animEnabled) return
        sleighProgress = 0f
        sleighY = 205f
        sleighHearts = hearts
        sleighVisible = true
        soundEngine.playBells()
    }

    private fun say(title: String, sub: String = "") {
        messageTitle = title
        messageSub = sub
    }

    private suspend fun ensureSanta(id: Int) {
        if (santaAlpha < 1f || santaX < -20f) {
            santaAlpha = 1f
            santaX = -80f
            walk(id, 128f, carry = false)
        }
    }

    private suspend fun act(id: Int, mode: SantaMode, durationMs: Long) {
        santaMode = mode
        tween(id, durationMs)
        if (id == runId) santaMode = SantaMode.IDLE
    }

    private suspend fun walk(id: Int, targetX: Float, carry: Boolean = false) {
        val from = santaX
        santaDir = if (targetX >= from) 1f else -1f
        santaMode = if (carry) SantaMode.CARRY_WALK else SantaMode.WALK
        val dur = (abs(targetX - from) * 10.5f).toLong().coerceAtLeast(16L)
        tween(id, dur) { u -> santaX = from + (targetX - from) * u }
        if (id == runId) {
            santaMode = SantaMode.IDLE
            santaDir = 1f
        }
    }

    private suspend fun tween(id: Int, durationMs: Long, onProgress: ((Float) -> Unit)? = null) {
        val actualMs = if (animEnabled) durationMs else minOf(durationMs, 140L)
        val startMs = System.nanoTime() / 1_000_000L
        while (true) {
            if (id != runId) throw CancellationException("Action replaced")
            val elapsed = (System.nanoTime() / 1_000_000L) - startMs
            val u = (elapsed.toFloat() / actualMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
            onProgress?.invoke(u)
            if (u >= 1f) break
            delay(16L)
        }
    }

    private fun rand(min: Float, max: Float): Float = min + Random.nextFloat() * (max - min)
}
