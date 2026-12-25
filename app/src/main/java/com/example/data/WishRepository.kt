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

class WishRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    fun observeWishes(): Flow<List<Wish>> =
        db.collection(COLLECTION_WISHES)
            .whereEqualTo("visibility", Wish.VISIBILITY_PUBLIC)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    Wish::class.java,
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
                    handleFirestoreError(exceptionToLog, OperationType.LIST, COLLECTION_WISHES)
                }
                throw error
            }

    suspend fun addWish(authorName: String, message: String): Result<Unit> {
        var docPath = COLLECTION_WISHES
        return try {
            val trimmedName = authorName.trim()
            val trimmedMessage = message.trim()
            require(trimmedName.length in 1..Wish.MAX_NAME_LENGTH) {
                "Name must be 1 to ${Wish.MAX_NAME_LENGTH} characters."
            }
            require(trimmedMessage.length in 1..Wish.MAX_MESSAGE_LENGTH) {
                "Wish must be 1 to ${Wish.MAX_MESSAGE_LENGTH} characters."
            }
            val docRef = db.collection(COLLECTION_WISHES).document()
            docPath = docRef.path
            val payload = mapOf(
                "authorName" to trimmedName,
                "message" to trimmedMessage,
                "visibility" to Wish.VISIBILITY_PUBLIC,
                "likesCount" to 0L,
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

    suspend fun likeWish(wishId: String): Result<Unit> {
        val docPath = "$COLLECTION_WISHES/$wishId"
        return try {
            require(wishId.isNotBlank()) { "Wish ID must not be blank." }
            db.collection(COLLECTION_WISHES).document(wishId).update(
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
        const val COLLECTION_WISHES = "wishes"
    }
}
