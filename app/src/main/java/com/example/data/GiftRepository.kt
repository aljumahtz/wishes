package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GiftRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    fun observeGifts(): Flow<List<Gift>> =
        db.collection(COLLECTION_GIFTS)
            .whereEqualTo("visibility", Gift.VISIBILITY_PUBLIC)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    Gift::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, COLLECTION_GIFTS)
                }
                throw error
            }

    suspend fun sendGift(
        senderName: String,
        title: String,
        message: String,
        style: GiftStyle
    ): Result<Unit> {
        var docPath = COLLECTION_GIFTS
        return try {
            val cleanSender = senderName.trim()
            val cleanTitle = title.trim()
            val cleanMessage = message.trim()
            require(cleanSender.length in 1..Gift.MAX_NAME_LENGTH) {
                "Sender name must be 1 to ${Gift.MAX_NAME_LENGTH} characters."
            }
            require(cleanTitle.length in 1..Gift.MAX_TITLE_LENGTH) {
                "Gift title must be 1 to ${Gift.MAX_TITLE_LENGTH} characters."
            }
            require(cleanMessage.length in 1..Gift.MAX_MESSAGE_LENGTH) {
                "Gift message must be 1 to ${Gift.MAX_MESSAGE_LENGTH} characters."
            }
            val docRef = db.collection(COLLECTION_GIFTS).document()
            docPath = docRef.path
            val payload = mapOf(
                "senderName" to cleanSender,
                "title" to cleanTitle,
                "message" to cleanMessage,
                "giftStyle" to style.wireName,
                "likesCount" to 0L,
                "visibility" to Gift.VISIBILITY_PUBLIC,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun likeGift(giftId: String): Result<Unit> {
        val docPath = "$COLLECTION_GIFTS/$giftId"
        return try {
            require(giftId.isNotBlank()) { "Gift ID must not be blank." }
            db.collection(COLLECTION_GIFTS).document(giftId).update(
                mapOf(
                    "likesCount" to FieldValue.increment(1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val COLLECTION_GIFTS = "gifts"
    }
}
