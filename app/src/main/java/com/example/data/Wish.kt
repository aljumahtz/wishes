package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class Wish(
    @DocumentId val id: String = "",
    val authorName: String = "",
    val message: String = "",
    val visibility: String = VISIBILITY_PUBLIC,
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val VISIBILITY_PUBLIC = "public"
        const val MAX_NAME_LENGTH = 40
        const val MAX_MESSAGE_LENGTH = 300
    }
}
