package com.dshelper.app.presentation.community.detail

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dshelper.app.domain.repository.UserRepository
import com.dshelper.app.domain.usecase.community.CreateCommentUseCase
import com.dshelper.app.domain.usecase.community.DeleteBoardUseCase
import com.dshelper.app.domain.usecase.community.DeleteCommentUseCase
import com.dshelper.app.domain.usecase.community.GetBoardDetailUseCase
import com.dshelper.app.domain.usecase.community.GetChildCommentsUseCase
import com.dshelper.app.domain.usecase.community.GetCommentsUseCase
import com.dshelper.app.domain.usecase.community.GetLikeCountUseCase
import com.dshelper.app.domain.usecase.community.GetScrapCountUseCase
import com.dshelper.app.domain.usecase.community.ToggleLikeUseCase
import com.dshelper.app.domain.usecase.community.ToggleScrapUseCase
import com.dshelper.app.domain.usecase.community.UpdateCommentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "CommunityDetailVM"

@HiltViewModel
class CommunityDetailViewModel @Inject constructor(
    private val getBoardDetailUseCase: GetBoardDetailUseCase,
    private val getCommentsUseCase: GetCommentsUseCase,
    private val getChildCommentsUseCase: GetChildCommentsUseCase,
    private val createCommentUseCase: CreateCommentUseCase,
    private val deleteCommentUseCase: DeleteCommentUseCase,
    private val updateCommentUseCase: UpdateCommentUseCase,
    private val deleteBoardUseCase: DeleteBoardUseCase,
    private val toggleLikeUseCase: ToggleLikeUseCase,
    private val getLikeCountUseCase: GetLikeCountUseCase,
    private val toggleScrapUseCase: ToggleScrapUseCase,
    private val getScrapCountUseCase: GetScrapCountUseCase,
    private val userRepository: UserRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val boardId: String = checkNotNull(savedStateHandle["boardId"])

    private val _uiState = MutableStateFlow(CommunityDetailUiState())
    val uiState = _uiState.asStateFlow()

    private val _sideEffect = MutableSharedFlow<CommunityDetailSideEffect>()
    val sideEffect = _sideEffect.asSharedFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            userRepository.observeUserInfo().value?.let { user ->
                _uiState.update { it.copy(currentUserId = user.id, currentUserName = user.name) }
            }
            val boardDetailDeferred = async { loadBoardDetail() }
            val commentsDeferred = async { loadComments() }
            boardDetailDeferred.await()
            commentsDeferred.await()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onEvent(event: CommunityDetailEvent) {
        when (event) {
            is CommunityDetailEvent.OnBackClick -> {
                viewModelScope.launch {
                    _sideEffect.emit(CommunityDetailSideEffect.NavigateBack)
                }
            }
            is CommunityDetailEvent.OnLikeClick -> toggleLike()
            is CommunityDetailEvent.OnScrapClick -> toggleScrap()
            is CommunityDetailEvent.OnShareClick -> {
                viewModelScope.launch {
                    val post = _uiState.value.post ?: return@launch
                    _sideEffect.emit(CommunityDetailSideEffect.SharePost(post.title, post.content))
                }
            }
            is CommunityDetailEvent.OnMoreClick -> { /* 추후 구현 */ }
            is CommunityDetailEvent.OnCommentSubmit -> submitComment(event.content)
            is CommunityDetailEvent.OnReplyClick -> {
                _uiState.update { it.copy(replyToCommentId = event.commentId) }
            }
            is CommunityDetailEvent.OnCancelReply -> {
                _uiState.update { it.copy(replyToCommentId = null) }
            }
            is CommunityDetailEvent.OnDeleteComment -> deleteComment(event.commentId)
            is CommunityDetailEvent.OnEditCommentClick -> {
                _uiState.update { it.copy(editingComment = event.comment) }
            }
            is CommunityDetailEvent.OnEditCommentSubmit -> updateComment(event.commentId, event.content)
            is CommunityDetailEvent.OnDismissEditDialog -> {
                _uiState.update { it.copy(editingComment = null) }
            }
            is CommunityDetailEvent.OnDeletePostClick -> {
                _uiState.update { it.copy(showDeleteConfirmDialog = true) }
            }
            is CommunityDetailEvent.OnConfirmDeletePost -> deletePost()
            is CommunityDetailEvent.OnDismissDeleteDialog -> {
                _uiState.update { it.copy(showDeleteConfirmDialog = false) }
            }
            is CommunityDetailEvent.OnEditPostClick -> {
                viewModelScope.launch {
                    _sideEffect.emit(CommunityDetailSideEffect.NavigateToEdit(boardId))
                }
            }
            is CommunityDetailEvent.OnReportPostClick -> { /* 추후 구현 */ }
        }
    }

    private fun deletePost() {
        viewModelScope.launch {
            _uiState.update { it.copy(showDeleteConfirmDialog = false) }
            deleteBoardUseCase(boardId)
                .onSuccess {
                    _sideEffect.emit(CommunityDetailSideEffect.NavigateBack)
                }
                .onFailure { error ->
                    _sideEffect.emit(CommunityDetailSideEffect.ShowSnackbar(error.message ?: "게시글 삭제에 실패했습니다."))
                }
        }
    }

    private fun deleteComment(commentId: String) {
        viewModelScope.launch {
            deleteCommentUseCase(commentId)
                .onSuccess {
                    val commentsDeferred = async { loadComments() }
                    val detailDeferred = async { loadBoardDetail() }
                    commentsDeferred.await()
                    detailDeferred.await()
                }
                .onFailure { error ->
                    Log.e(TAG, "댓글 삭제 실패: ${error.message}", error)
                    _sideEffect.emit(CommunityDetailSideEffect.ShowSnackbar(error.message ?: "댓글 삭제에 실패했습니다."))
                }
        }
    }

    private fun updateComment(commentId: String, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            updateCommentUseCase(commentId, content)
                .onSuccess {
                    _uiState.update { it.copy(editingComment = null) }
                    loadComments()
                }
                .onFailure { error ->
                    Log.e(TAG, "댓글 수정 실패: ${error.message}", error)
                    _sideEffect.emit(CommunityDetailSideEffect.ShowSnackbar(error.message ?: "댓글 수정에 실패했습니다."))
                }
        }
    }

    private fun toggleLike() {
        viewModelScope.launch {
            toggleLikeUseCase(boardId)
                .onSuccess { isLiked ->
                    getLikeCountUseCase(boardId)
                        .onSuccess { count ->
                            _uiState.update { state ->
                                state.copy(post = state.post?.copy(likeCount = count, isLiked = isLiked))
                            }
                        }
                        .onFailure { error ->
                            Log.e(TAG, "좋아요 수 조회 실패: ${error.message}", error)
                            _uiState.update { state ->
                                state.copy(post = state.post?.copy(isLiked = isLiked))
                            }
                        }
                }
                .onFailure { error ->
                    Log.e(TAG, "좋아요 토글 실패: ${error.message}", error)
                    if (error is retrofit2.HttpException && error.code() == 401) {
                        _sideEffect.emit(CommunityDetailSideEffect.NavigateToLogin)
                    } else {
                        _sideEffect.emit(CommunityDetailSideEffect.ShowSnackbar(error.message ?: "좋아요 처리에 실패했습니다."))
                    }
                }
        }
    }

    private fun toggleScrap() {
        viewModelScope.launch {
            toggleScrapUseCase(boardId)
                .onSuccess { isScrapped ->
                    getScrapCountUseCase(boardId)
                        .onSuccess { _ ->
                            _uiState.update { state ->
                                state.copy(post = state.post?.copy(isScrapped = isScrapped))
                            }
                        }
                        .onFailure { error ->
                            Log.e(TAG, "스크랩 수 조회 실패: ${error.message}", error)
                            _uiState.update { state ->
                                state.copy(post = state.post?.copy(isScrapped = isScrapped))
                            }
                        }
                }
                .onFailure { error ->
                    Log.e(TAG, "스크랩 토글 실패: ${error.message}", error)
                    if (error is retrofit2.HttpException && error.code() == 401) {
                        _sideEffect.emit(CommunityDetailSideEffect.NavigateToLogin)
                    } else {
                        _sideEffect.emit(CommunityDetailSideEffect.ShowSnackbar(error.message ?: "스크랩 처리에 실패했습니다."))
                    }
                }
        }
    }

    private fun submitComment(content: String) {
        if (content.isBlank()) return
        val parentId = _uiState.value.replyToCommentId
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingComment = true) }
            createCommentUseCase(boardId = boardId, content = content, parentId = parentId)
                .onSuccess {
                    _uiState.update { it.copy(replyToCommentId = null) }
                    _sideEffect.emit(CommunityDetailSideEffect.CommentSubmitted)
                    val commentsDeferred = async { loadComments() }
                    val detailDeferred = async { loadBoardDetail() }
                    commentsDeferred.await()
                    detailDeferred.await()
                }
                .onFailure { error ->
                    Log.e(TAG, "댓글 작성 실패: ${error.message}", error)
                    _sideEffect.emit(CommunityDetailSideEffect.ShowSnackbar(error.message ?: "댓글 작성에 실패했습니다."))
                }
            _uiState.update { it.copy(isSubmittingComment = false) }
        }
    }

    private suspend fun loadComments() {
        getCommentsUseCase(boardId = boardId)
            .onSuccess { parentComments ->
                Log.d(TAG, "부모 댓글 수: ${parentComments.size}")
                val allComments = mutableListOf<com.dshelper.app.domain.model.Comment>()
                parentComments.forEach { parent ->
                    allComments.add(parent)
                    getChildCommentsUseCase(parentId = parent.commentId)
                        .onSuccess { children ->
                            Log.d(TAG, "대댓글 수 [${parent.commentId}]: ${children.size}")
                            allComments.addAll(children.map { child ->
                                if (child.parentId == null) child.copy(parentId = parent.commentId) else child
                            })
                        }
                        .onFailure { error ->
                            Log.e(TAG, "대댓글 조회 실패 [${parent.commentId}]: ${error.message}", error)
                        }
                }
                _uiState.update { it.copy(comments = allComments) }
            }
            .onFailure { error ->
                Log.e(TAG, "댓글 조회 실패: ${error.message}", error)
            }
    }

    private suspend fun loadBoardDetail() {
        getBoardDetailUseCase(boardId)
            .onSuccess { post ->
                _uiState.update { it.copy(post = post) }
            }
            .onFailure { error ->
                _sideEffect.emit(CommunityDetailSideEffect.ShowSnackbar(error.message ?: "불러오기 실패"))
            }
    }
}
