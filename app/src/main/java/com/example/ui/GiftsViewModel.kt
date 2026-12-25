package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Gift
import com.example.data.GiftRepository
import com.example.data.GiftStyle
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface GiftsUiState {
    data object Loading : GiftsUiState
    data class Success(val gifts: List<Gift>) : GiftsUiState
    data class Error(val message: String) : GiftsUiState
}

enum class GiftStatusKind {
    NONE, VALIDATION, SENT, ERROR_SEND
}

class GiftsViewModel(
    private val repository: GiftRepository
) : ViewModel() {

    val giftsState: StateFlow<GiftsUiState> = repository.observeGifts()
        .map<List<Gift>, GiftsUiState> { GiftsUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing gifts", rootError)
            emit(GiftsUiState.Error(rootError.message ?: "Unable to load gifts right now."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = GiftsUiState.Loading
        )

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _statusKind = MutableStateFlow(GiftStatusKind.NONE)
    val statusKind: StateFlow<GiftStatusKind> = _statusKind.asStateFlow()

    fun sendGift(
        senderName: String,
        title: String,
        message: String,
        style: GiftStyle,
        onSuccess: () -> Unit
    ) {
        val cleanSender = senderName.trim()
        val cleanTitle = title.trim()
        val cleanMessage = message.trim()
        if (cleanSender.isEmpty() || cleanTitle.isEmpty() || cleanMessage.isEmpty() ||
            cleanSender.length > Gift.MAX_NAME_LENGTH ||
            cleanTitle.length > Gift.MAX_TITLE_LENGTH ||
            cleanMessage.length > Gift.MAX_MESSAGE_LENGTH
        ) {
            _statusKind.value = GiftStatusKind.VALIDATION
            return
        }

        _isSending.value = true
        _statusKind.value = GiftStatusKind.NONE

        viewModelScope.launch {
            val result = repository.sendGift(cleanSender, cleanTitle, cleanMessage, style)
            _isSending.value = false
            result.onSuccess {
                _statusKind.value = GiftStatusKind.SENT
                onSuccess()
            }.onFailure {
                _statusKind.value = GiftStatusKind.ERROR_SEND
            }
        }
    }

    fun clearStatus() {
        _statusKind.value = GiftStatusKind.NONE
    }

    fun likeGift(giftId: String) {
        if (giftId.isBlank()) return
        viewModelScope.launch {
            repository.likeGift(giftId)
        }
    }

    companion object {
        private const val TAG = "GiftsVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
