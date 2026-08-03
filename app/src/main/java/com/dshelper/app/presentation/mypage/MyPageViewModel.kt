package com.dshelper.app.presentation.mypage

import androidx.lifecycle.viewModelScope
import com.dshelper.app.domain.usecase.user.GetMyInfoUseCase
import com.dshelper.app.domain.usecase.user.ObserveUserInfoUseCase
import com.dshelper.app.domain.usecase.user.UpdateProfileImageUseCase
import com.dshelper.app.presentation.base.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyPageViewModel @Inject constructor(
    private val getMyInfoUseCase: GetMyInfoUseCase,
    private val observeUserInfoUseCase: ObserveUserInfoUseCase,
    private val updateProfileImageUseCase: UpdateProfileImageUseCase,
) : MviViewModel<MyPageContract.UiEvent, MyPageContract.UiState, MyPageContract.UiEffect>(
    MyPageContract.UiState()
) {

    init {
        observeUserInfo()
        loadMyInfo()
    }

    override fun onEvent(event: MyPageContract.UiEvent) {
        when (event) {
            MyPageContract.UiEvent.OnProfileClick ->
                sendEffect(MyPageContract.UiEffect.NavigateToProfile)
            MyPageContract.UiEvent.OnHelpHistoryClick ->
                sendEffect(MyPageContract.UiEffect.NavigateToHelpHistory)
            MyPageContract.UiEvent.OnInquiryClick ->
                sendEffect(MyPageContract.UiEffect.NavigateToInquiry)
            MyPageContract.UiEvent.OnScrapClick ->
                sendEffect(MyPageContract.UiEffect.NavigateToScrap)
            MyPageContract.UiEvent.OnLogoutClick ->
                sendEffect(MyPageContract.UiEffect.Logout)
            MyPageContract.UiEvent.OnDeleteAccountClick ->
                sendEffect(MyPageContract.UiEffect.NavigateToDeleteAccount)
            MyPageContract.UiEvent.OnLoginStateChanged ->
                loadMyInfo()
            MyPageContract.UiEvent.OnLoggedOut ->
                setState { copy(userInfo = null) }
            is MyPageContract.UiEvent.OnProfileImageSelected ->
                uploadProfileImage(event.uri)
        }
    }

    private fun observeUserInfo() {
        viewModelScope.launch {
            observeUserInfoUseCase().collect { userInfo ->
                if (userInfo != null) setState { copy(userInfo = userInfo) }
            }
        }
    }

    private fun uploadProfileImage(uri: android.net.Uri) {
        val currentInfo = state.value.userInfo ?: return
        viewModelScope.launch {
            setState { copy(isImageUploading = true) }
            updateProfileImageUseCase(uri, currentInfo)
                .onSuccess { updatedInfo ->
                    setState { copy(userInfo = updatedInfo) }
                }
                .onFailure { error ->
                    sendEffect(MyPageContract.UiEffect.ShowSnackbar(error.message ?: "이미지 업로드에 실패했습니다."))
                }
            setState { copy(isImageUploading = false) }
        }
    }

    private fun loadMyInfo() {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            getMyInfoUseCase()
                .onSuccess { userInfo -> setState { copy(userInfo = userInfo) } }
                .onFailure { error ->
                    sendEffect(MyPageContract.UiEffect.ShowSnackbar(error.message ?: "정보를 불러올 수 없습니다."))
                }
            setState { copy(isLoading = false) }
        }
    }
}
