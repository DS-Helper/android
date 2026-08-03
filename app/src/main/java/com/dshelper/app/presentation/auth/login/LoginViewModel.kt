package com.dshelper.app.presentation.auth.login

import androidx.lifecycle.viewModelScope
import com.dshelper.app.domain.model.LoginType
import com.dshelper.app.domain.usecase.auth.LoginUseCase
import com.dshelper.app.presentation.base.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : MviViewModel<LoginContract.UiEvent, LoginContract.UiState, LoginContract.UiEffect>(
    LoginContract.UiState()
) {

    override fun onEvent(event: LoginContract.UiEvent) {
        when (event) {
            is LoginContract.UiEvent.OnSocialLoginClick ->
                sendEffect(LoginContract.UiEffect.RequestSocialLogin(event.type))

            is LoginContract.UiEvent.OnSocialLoginSuccess ->
                login(event.type, event.accessToken)

            is LoginContract.UiEvent.OnSocialLoginFailure ->
                sendEffect(LoginContract.UiEffect.ShowSnackbar(event.error.message ?: "로그인 실패"))

            LoginContract.UiEvent.OnOrganizationLoginClick ->
                sendEffect(LoginContract.UiEffect.ShowSnackbar("추후 업데이트 예정입니다"))
        }
    }

    private fun login(type: LoginType, accessToken: String) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            loginUseCase(type, accessToken)
                .onFailure { error ->
                    sendEffect(LoginContract.UiEffect.ShowSnackbar(error.message ?: "로그인 실패"))
                }
            setState { copy(isLoading = false) }
        }
    }


}
