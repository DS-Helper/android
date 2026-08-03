package com.dshelper.app.presentation.mypage

import android.net.Uri
import com.dshelper.app.domain.model.UserInfo
import com.dshelper.app.presentation.base.MviEffect
import com.dshelper.app.presentation.base.MviEvent
import com.dshelper.app.presentation.base.MviState

interface MyPageContract {

    data class UiState(
        val userInfo: UserInfo? = null,
        val isLoading: Boolean = false,
        val isImageUploading: Boolean = false
    ) : MviState

    sealed interface UiEvent : MviEvent {
        data object OnProfileClick : UiEvent
        data object OnHelpHistoryClick : UiEvent
        data object OnInquiryClick : UiEvent
        data object OnScrapClick : UiEvent
        data object OnLogoutClick : UiEvent
        data object OnDeleteAccountClick : UiEvent
        data object OnLoginStateChanged : UiEvent
        data object OnLoggedOut : UiEvent
        data class OnProfileImageSelected(val uri: Uri) : UiEvent
    }

    sealed interface UiEffect : MviEffect {
        data object NavigateToProfile : UiEffect
        data object NavigateToHelpHistory : UiEffect
        data object NavigateToInquiry : UiEffect
        data object NavigateToScrap : UiEffect
        data object Logout : UiEffect
        data object NavigateToDeleteAccount : UiEffect
        data class ShowSnackbar(val message: String) : UiEffect
    }
}
