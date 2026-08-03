package com.dshelper.app.presentation.mypage.deleteaccount

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dshelper.app.data.local.TokenDataStore
import com.dshelper.app.domain.usecase.user.DeleteAccountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DeleteAccountUiState(
    val isAgreed: Boolean = false,
    val isDeleting: Boolean = false,
    val showConfirmDialog: Boolean = false
)

sealed interface DeleteAccountEffect {
    data object DeleteSuccess : DeleteAccountEffect
    data class ShowError(val message: String) : DeleteAccountEffect
}

@HiltViewModel
class DeleteAccountViewModel @Inject constructor(
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val tokenDataStore: TokenDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeleteAccountUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<DeleteAccountEffect>()
    val effect = _effect.asSharedFlow()

    fun onAgreementToggle() = _uiState.update { it.copy(isAgreed = !it.isAgreed) }

    fun onDeleteClick() = _uiState.update { it.copy(showConfirmDialog = true) }

    fun onDismissDialog() = _uiState.update { it.copy(showConfirmDialog = false) }

    fun onConfirmDelete() {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, showConfirmDialog = false) }
            deleteAccountUseCase()
                .onSuccess {
                    tokenDataStore.clearTokens()
                    _effect.emit(DeleteAccountEffect.DeleteSuccess)
                }
                .onFailure { error ->
                    _effect.emit(DeleteAccountEffect.ShowError(error.message ?: "계정 삭제에 실패했습니다."))
                }
            _uiState.update { it.copy(isDeleting = false) }
        }
    }
}
