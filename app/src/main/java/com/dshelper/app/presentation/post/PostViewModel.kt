package com.dshelper.app.presentation.post

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dshelper.app.domain.usecase.post.GetPostsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostViewModel @Inject constructor(
    private val getPostsUseCase: GetPostsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostUiState())
    val uiState = _uiState.asStateFlow()

    private val _sideEffect = MutableSharedFlow<PostSideEffect>()
    val sideEffect = _sideEffect.asSharedFlow()

    private val searchQueryFlow = MutableStateFlow("")
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            searchQueryFlow
                .drop(1)
                .debounce(500L)
                .collect {
                    _uiState.update { it.copy(currentPage = 0, posts = emptyList()) }
                    loadPosts(cancelPrevious = true)
                }
        }
        loadPosts()
    }

    fun onEvent(event: PostEvent) {
        when (event) {
            is PostEvent.OnSearchQueryChange -> {
                _uiState.update { it.copy(searchQuery = event.query) }
                searchQueryFlow.value = event.query
            }
            is PostEvent.OnSortChange -> {
                _uiState.update { it.copy(selectedSort = event.sort, currentPage = 0, posts = emptyList()) }
                loadPosts(cancelPrevious = true)
            }
            is PostEvent.OnPostClick -> {
                viewModelScope.launch {
                    _sideEffect.emit(PostSideEffect.NavigateToDetail(event.id))
                }
            }
            is PostEvent.OnLoadMore -> {
                if (!_uiState.value.hasNext || _uiState.value.isLoading) return
                loadPosts()
            }
        }
    }

    private fun loadPosts(cancelPrevious: Boolean = false) {
        if (!cancelPrevious && _uiState.value.isLoading) return
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val state = _uiState.value
            getPostsUseCase(
                page = state.currentPage,
                sort = state.selectedSort.sort,
                sortBy = state.selectedSort.sortBy,
                keyword = state.searchQuery.takeIf { it.isNotBlank() }
            ).onSuccess { result ->
                _uiState.update {
                    it.copy(
                        posts = it.posts + result.posts,
                        hasNext = result.hasNext,
                        currentPage = it.currentPage + 1
                    )
                }
            }.onFailure { error ->
                _sideEffect.emit(PostSideEffect.ShowSnackbar(error.message ?: "불러오기 실패"))
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
