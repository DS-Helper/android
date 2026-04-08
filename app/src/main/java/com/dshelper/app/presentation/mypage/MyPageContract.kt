package com.dshelper.app.presentation.mypage

import com.dshelper.app.domain.model.UserInfo

data class MyPageUiState(
    val userInfo: UserInfo? = null,
    val isLoading: Boolean = false
)

sealed interface MyPageEvent {
    data object OnProfileClick : MyPageEvent
    data object OnHelpHistoryClick : MyPageEvent
    data object OnInquiryClick : MyPageEvent
    data object OnLikeClick : MyPageEvent
    data object OnLogoutClick : MyPageEvent
}

sealed interface MyPageSideEffect {
    data object NavigateToProfile : MyPageSideEffect
    data object NavigateToHelpHistory : MyPageSideEffect
    data object NavigateToInquiry : MyPageSideEffect
    data object NavigateToLike : MyPageSideEffect
    data object Logout : MyPageSideEffect
    data class ShowSnackbar(val message: String) : MyPageSideEffect
}