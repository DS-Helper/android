package com.dshelper.app.presentation.community

import com.dshelper.app.domain.model.CommunityPost

enum class CommunityCategory(val label: String) {
    ALL("전체"),
    DAILY("일상"),
    HEALTH("건강"),
    PARENTING("육아"),
    EDUCATION("교육"),
    COMMERCE("상권"),
    CULTURE("문화/여가"),
    ETC("기타")
}

data class CommunityUiState(
    val posts: List<CommunityPost> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: CommunityCategory = CommunityCategory.ALL,
    val isLoading: Boolean = false
)

sealed interface CommunityEvent {
    data class OnSearchQueryChange(val query: String) : CommunityEvent
    data class OnPostClick(val id: String) : CommunityEvent
    data class OnCategorySelect(val category: CommunityCategory) : CommunityEvent
    data object OnRefresh : CommunityEvent
}

sealed interface CommunityEffect {
    data class NavigateToDetail(val id: String) : CommunityEffect
    data class ShowSnackbar(val message: String) : CommunityEffect
}
