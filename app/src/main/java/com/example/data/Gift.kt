package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class GiftStyle(val wireName: String) {
    CRIMSON("crimson"),
    GOLD("gold"),
    EMERALD("emerald"),
    ROSE("rose");

    companion object {
        fun fromWire(raw: String): GiftStyle =
            entries.firstOrNull { it.wireName == raw } ?: CRIMSON
    }
}

@Keep
@IgnoreExtraProperties
data class Gift(
    @DocumentId val id: String = "",
    val senderName: String = "",
    val title: String = "",
    val message: String = "",
    val giftStyle: String = GiftStyle.CRIMSON.wireName,
    val likesCount: Long = 0L,
    val visibility: String = VISIBILITY_PUBLIC,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val style: GiftStyle
        get() = GiftStyle.fromWire(giftStyle)

    val wordCount: Int
        get() = message.trim().split(Regex("\\s+")).count { it.isNotEmpty() }

    companion object {
        const val VISIBILITY_PUBLIC = "public"
        const val MAX_NAME_LENGTH = 40
        const val MAX_TITLE_LENGTH = 60
        const val MAX_MESSAGE_LENGTH = 1000
    }
}
