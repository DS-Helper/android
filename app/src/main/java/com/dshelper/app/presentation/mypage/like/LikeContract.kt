package com.dshelper.app.presentation.mypage.like

import com.dshelper.app.domain.model.CommunityPost
import com.dshelper.app.presentation.base.MviEffect
import com.dshelper.app.presentation.base.MviEvent
import com.dshelper.app.presentation.base.MviState

interface LikeContract {

    data class UiState(
        val posts: List<CommunityPost> = emptyList(),
        val isLoading: Boolean = false
    ) : MviState

    sealed interface UiEvent : MviEvent {
        data class OnPostClick(val id: String) : UiEvent
    }

    sealed interface UiEffect : MviEffect {
        data class NavigateToDetail(val id: String) : UiEffect
        data class ShowSnackbar(val message: String) : UiEffect
    }
}
