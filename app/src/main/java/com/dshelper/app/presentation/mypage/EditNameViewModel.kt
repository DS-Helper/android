package com.dshelper.app.presentation.mypage

import androidx.lifecycle.viewModelScope
import com.dshelper.app.domain.model.UserInfo
import com.dshelper.app.domain.usecase.user.GetMyInfoUseCase
import com.dshelper.app.domain.usecase.user.UpdateNameUseCase
import com.dshelper.app.presentation.base.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditNameViewModel @Inject constructor(
    private val getMyInfoUseCase: GetMyInfoUseCase,
    private val updateNameUseCase: UpdateNameUseCase
) : MviViewModel<EditNameContract.UiEvent, EditNameContract.UiState, EditNameContract.UiEffect>(
    EditNameContract.UiState()
) {

    private var currentUserInfo: UserInfo? = null

    fun initName(name: String) {
        setState { copy(name = name) }
        loadMyInfo()
    }

    override fun onEvent(event: EditNameContract.UiEvent) {
        when (event) {
            is EditNameContract.UiEvent.OnNameChange ->
                setState { copy(name = event.name) }

            EditNameContract.UiEvent.OnConfirmClick -> {
                val info = currentUserInfo ?: return
                viewModelScope.launch {
                    setState { copy(isLoading = true) }
                    updateNameUseCase(info, state.value.name)
                        .onSuccess { sendEffect(EditNameContract.UiEffect.NavigateBack) }
                        .onFailure { error ->
                            sendEffect(EditNameContract.UiEffect.ShowSnackbar(error.message ?: "오류가 발생했습니다."))
                        }
                    setState { copy(isLoading = false) }
                }
            }
        }
    }

    private fun loadMyInfo() {
        viewModelScope.launch {
            getMyInfoUseCase()
                .onSuccess { userInfo ->
                    currentUserInfo = userInfo
                    setState { copy(name = userInfo.name) }
                }
        }
    }
}
