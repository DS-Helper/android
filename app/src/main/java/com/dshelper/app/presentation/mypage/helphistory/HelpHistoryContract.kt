package com.dshelper.app.presentation.mypage.helphistory

data class HelpHistoryUiState(
    val allItems: List<HelpHistoryItem> = emptyList(),
    val selectedTab: HelpHistoryTab = HelpHistoryTab.ALL,
    val selectedItem: HelpHistoryItem? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false
) {
    val filteredItems: List<HelpHistoryItem> get() = when (selectedTab) {
        HelpHistoryTab.ALL -> allItems
        HelpHistoryTab.SCHEDULED -> allItems.filter { it.type == HelpHistoryType.SCHEDULED }
        HelpHistoryTab.COMPLETED -> allItems.filter { it.type == HelpHistoryType.COMPLETED }
        HelpHistoryTab.CANCELLED -> allItems.filter { it.type == HelpHistoryType.CANCELLED }
    }
}

sealed interface HelpHistoryEvent {
    data class OnTabSelected(val tab: HelpHistoryTab) : HelpHistoryEvent
    data class OnDetailClick(val item: HelpHistoryItem) : HelpHistoryEvent
    data object OnDetailDismiss : HelpHistoryEvent
    data class OnCancelReservation(val id: String) : HelpHistoryEvent
    data object OnRefresh : HelpHistoryEvent
}

sealed interface HelpHistorySideEffect {
    data class ShowSnackbar(val message: String) : HelpHistorySideEffect
}
