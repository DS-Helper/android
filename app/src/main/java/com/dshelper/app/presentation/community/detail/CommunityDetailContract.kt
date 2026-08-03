package com.dshelper.app.presentation.community.detail

import com.dshelper.app.domain.model.Comment
import com.dshelper.app.domain.model.CommunityPostDetail

data class CommunityDetailUiState(
    val post: CommunityPostDetail? = null,
    val comments: List<Comment> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmittingComment: Boolean = false,
    val replyToCommentId: String? = null,
    val currentUserId: String = "",
    val currentUserName: String = "",
    val editingComment: Comment? = null,
    val showDeleteConfirmDialog: Boolean = false
)

sealed interface CommunityDetailEvent {
    data object OnBackClick : CommunityDetailEvent
    data object OnLikeClick : CommunityDetailEvent
    data object OnScrapClick : CommunityDetailEvent
    data object OnShareClick : CommunityDetailEvent
    data object OnMoreClick : CommunityDetailEvent
    data class OnCommentSubmit(val content: String) : CommunityDetailEvent
    data class OnReplyClick(val commentId: String) : CommunityDetailEvent
    data object OnCancelReply : CommunityDetailEvent
    data class OnDeleteComment(val commentId: String) : CommunityDetailEvent
    data class OnEditCommentClick(val comment: Comment) : CommunityDetailEvent
    data class OnEditCommentSubmit(val commentId: String, val content: String) : CommunityDetailEvent
    data object OnDismissEditDialog : CommunityDetailEvent
    data object OnDeletePostClick : CommunityDetailEvent
    data object OnConfirmDeletePost : CommunityDetailEvent
    data object OnDismissDeleteDialog : CommunityDetailEvent
    data object OnEditPostClick : CommunityDetailEvent
    data object OnReportPostClick : CommunityDetailEvent
}

sealed interface CommunityDetailSideEffect {
    data object NavigateBack : CommunityDetailSideEffect
    data object NavigateToLogin : CommunityDetailSideEffect
    data object CommentSubmitted : CommunityDetailSideEffect
    data class ShowSnackbar(val message: String) : CommunityDetailSideEffect
    data class SharePost(val title: String, val content: String) : CommunityDetailSideEffect
    data class NavigateToEdit(val boardId: String) : CommunityDetailSideEffect
}
