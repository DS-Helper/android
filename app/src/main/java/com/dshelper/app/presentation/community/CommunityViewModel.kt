package com.dshelper.app.presentation.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dshelper.app.domain.usecase.community.GetBoardsUseCase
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
class CommunityViewModel @Inject constructor(
    private val getBoardsUseCase: GetBoardsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CommunityUiState())
    val uiState = _uiState.asStateFlow()

    private val _sideEffect = MutableSharedFlow<CommunityEffect>()
    val sideEffect = _sideEffect.asSharedFlow()

    private val searchQueryFlow = MutableStateFlow("")
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            searchQueryFlow
                .drop(1)
                .debounce(500L)
                .collect {
                    loadBoards()
                }
        }
        loadBoards()
    }

    fun onEvent(event: CommunityEvent) {
        when (event) {
            is CommunityEvent.OnRefresh -> loadBoards()
            is CommunityEvent.OnSearchQueryChange -> {
                _uiState.update { it.copy(searchQuery = event.query) }
                searchQueryFlow.value = event.query
            }
            is CommunityEvent.OnPostClick -> {
                viewModelScope.launch {
                    _sideEffect.emit(CommunityEffect.NavigateToDetail(event.id))
                }
            }
            is CommunityEvent.OnCategorySelect -> {
                _uiState.update { it.copy(selectedCategory = event.category) }
                loadBoards()
            }
        }
    }

    private fun loadBoards() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val state = _uiState.value
            getBoardsUseCase(
                category = state.selectedCategory.label,
                keyword = state.searchQuery.takeIf { it.isNotBlank() }
            ).onSuccess { posts ->
                _uiState.update { it.copy(posts = posts) }
            }.onFailure { error ->
                _sideEffect.emit(CommunityEffect.ShowSnackbar(error.message ?: "불러오기 실패"))
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
