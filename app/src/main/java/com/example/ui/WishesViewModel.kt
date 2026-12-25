package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Wish
import com.example.data.WishRepository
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

sealed interface WishesUiState {
    data object Loading : WishesUiState
    data class Success(val wishes: List<Wish>) : WishesUiState
    data class Error(val message: String) : WishesUiState
}

enum class WishStatusKind {
    NONE, VALIDATION, SAVED, ERROR_SAVE
}

class WishesViewModel(
    private val repository: WishRepository
) : ViewModel() {

    val wishesState: StateFlow<WishesUiState> = repository.observeWishes()
        .map<List<Wish>, WishesUiState> { WishesUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing wishes", rootError)
            emit(WishesUiState.Error(rootError.message ?: "Unable to load wishes right now."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = WishesUiState.Loading
        )

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _statusKind = MutableStateFlow(WishStatusKind.NONE)
    val statusKind: StateFlow<WishStatusKind> = _statusKind.asStateFlow()

    fun submitWish(
        authorName: String,
        message: String,
        onSuccess: () -> Unit
    ) {
        val name = authorName.trim()
        val msg = message.trim()
        if (name.isEmpty() || msg.isEmpty() ||
            name.length > Wish.MAX_NAME_LENGTH ||
            msg.length > Wish.MAX_MESSAGE_LENGTH
        ) {
            _statusKind.value = WishStatusKind.VALIDATION
            return
        }

        _isSubmitting.value = true
        _statusKind.value = WishStatusKind.NONE

        viewModelScope.launch {
            val result = repository.addWish(name, msg)
            _isSubmitting.value = false
            result.onSuccess {
                _statusKind.value = WishStatusKind.SAVED
                onSuccess()
            }.onFailure {
                _statusKind.value = WishStatusKind.ERROR_SAVE
            }
        }
    }

    fun likeWish(wishId: String) {
        if (wishId.isBlank()) return
        viewModelScope.launch {
            repository.likeWish(wishId)
        }
    }

    companion object {
        private const val TAG = "WishesVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
