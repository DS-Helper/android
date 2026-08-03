package com.dshelper.app.presentation.auth.login

import com.dshelper.app.domain.model.LoginType
import com.dshelper.app.presentation.base.MviEffect
import com.dshelper.app.presentation.base.MviEvent
import com.dshelper.app.presentation.base.MviState

interface LoginContract {

    data class UiState(
        val isLoading: Boolean = false
    ) : MviState

    sealed interface UiEvent : MviEvent {
        data class OnSocialLoginClick(val type: LoginType) : UiEvent
        data class OnSocialLoginSuccess(val type: LoginType, val accessToken: String) : UiEvent
        data class OnSocialLoginFailure(val type: LoginType, val error: Throwable) : UiEvent
        data object OnOrganizationLoginClick : UiEvent
    }

    sealed interface UiEffect : MviEffect {
        data class ShowSnackbar(val message: String) : UiEffect
        data class RequestSocialLogin(val type: LoginType) : UiEffect
    }
}
