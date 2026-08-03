package com.dshelper.app.presentation.home

import com.dshelper.app.presentation.base.MviEffect
import com.dshelper.app.presentation.base.MviEvent
import com.dshelper.app.presentation.base.MviState

interface HomeContract {

    data class UiState(
        val isLoading: Boolean = false
    ) : MviState

    sealed interface UiEvent : MviEvent {
        data object OnRequestHelpClick : UiEvent
        data object OnFindTrashcanClick : UiEvent
        data object OnBenefitsClick : UiEvent
        data object OnNotificationClick : UiEvent
        data object OnLoginClick : UiEvent
    }

    sealed interface UiEffect : MviEffect {
        data object NavigateToHelpNotice : UiEffect
        data object NavigateToLogin : UiEffect
        data object ShowNotificationSheet : UiEffect
        data class ShowSnackbar(val message: String) : UiEffect
    }
}
