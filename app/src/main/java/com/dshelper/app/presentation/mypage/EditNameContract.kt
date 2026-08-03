package com.dshelper.app.presentation.mypage

import com.dshelper.app.presentation.base.MviEffect
import com.dshelper.app.presentation.base.MviEvent
import com.dshelper.app.presentation.base.MviState

interface EditNameContract {

    data class UiState(
        val name: String = "",
        val isLoading: Boolean = false
    ) : MviState

    sealed interface UiEvent : MviEvent {
        data class OnNameChange(val name: String) : UiEvent
        data object OnConfirmClick : UiEvent
    }

    sealed interface UiEffect : MviEffect {
        data object NavigateBack : UiEffect
        data class ShowSnackbar(val message: String) : UiEffect
    }
}
