package com.dshelper.app.presentation.mypage.like

import androidx.lifecycle.viewModelScope
import com.dshelper.app.domain.usecase.community.GetScrapBoardsUseCase
import com.dshelper.app.presentation.base.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LikeViewModel @Inject constructor(
    private val getScrapBoardsUseCase: GetScrapBoardsUseCase
) : MviViewModel<LikeContract.UiEvent, LikeContract.UiState, LikeContract.UiEffect>(
    LikeContract.UiState()
) {

    init {
        loadScrapBoards()
    }

    override fun onEvent(event: LikeContract.UiEvent) {
        when (event) {
            is LikeContract.UiEvent.OnPostClick ->
                sendEffect(LikeContract.UiEffect.NavigateToDetail(event.id))
        }
    }

    private fun loadScrapBoards() {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            getScrapBoardsUseCase()
                .onSuccess { posts ->
                    setState { copy(posts = posts, isLoading = false) }
                }
                .onFailure { error ->
                    setState { copy(isLoading = false) }
                    sendEffect(LikeContract.UiEffect.ShowSnackbar(error.message ?: "불러오기 실패"))
                }
        }
    }
}
