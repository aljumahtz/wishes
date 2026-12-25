package com.example.scene

import androidx.compose.ui.graphics.Color

enum class SantaMode {
    IDLE, WALK, WAVE, NOD, KISS, BLOW, DANCE, SIT, POINT, BAG, PLACE, THROW, KNEEL_OFFER, CARRY_WALK, RELEASE_GIFT
}

enum class GiftStage {
    HIDDEN, CARRIED, PRESENTED, OPENING, OPENED
}

enum class ActiveOverlay {
    NONE, LETTER, CARD, WISHES, SEND_GIFT, GIFTS, STUDY, GIFT_PHOTO_TAG, PHOTO_REVEAL
}

enum class SantaAction {
    INTRO, DELIVER, WAVE, DANCE, KISS, SIT, STROLL, FLY, FINALE
}

data class StarDot(
    val x: Float,
    val y: Float,
    val r: Float,
    val twinkles: Boolean,
    val phase: Float
)

data class SnowFlake(
    var x: Float,
    var y: Float,
    var vxDrift: Float,
    val r: Float,
    val speed: Float,
    val alpha: Float,
    val isCrystal: Boolean
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val isHeart: Boolean,
    val isStar: Boolean,
    val color: Color,
    val gravity: Float,
    val r: Float
)

data class TreeOrnament(
    val relX: Float,
    val relY: Float,
    val radius: Float,
    val color: Color,
    val phase: Float,
    var pulse: Float = 0f
)

data class WrappedPresent(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val bodyColor: Color,
    val lidColor: Color,
    val ribbonColor: Color,
    var bounce: Float = 0f
)

data class ScenePose(
    val aL: Float = 8f,
    val eL: Float = 0f,
    val aR: Float = -8f,
    val eR: Float = 0f,
    val lL: Float = 0f,
    val lR: Float = 0f,
    val h: Float = 0f,
    val b: Float = 0f,
    val lean: Float = 0f,
    val kneel: Float = 0f
)
