package com.dshelper.app.presentation.community.write

import android.net.Uri

data class CommunityWriteUiState(
    val boardId: String? = null,
    val isEditMode: Boolean = false,
    val selectedCategory: String = "",
    val title: String = "",
    val content: String = "",
    val selectedImages: List<Uri> = emptyList(),
    val keepImageUrls: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val isProcessingImages: Boolean = false
) {
    val isSubmittable: Boolean
        get() = selectedCategory.isNotBlank() &&
                title.isNotBlank() &&
                (content.isNotBlank() || selectedImages.isNotEmpty()) &&
                !isLoading
}

sealed interface CommunityWriteEvent {
    data class OnCategoryChange(val category: String) : CommunityWriteEvent
    data class OnTitleChange(val title: String) : CommunityWriteEvent
    data class OnContentChange(val content: String) : CommunityWriteEvent
    data class OnImagesSelected(val uris: List<Uri>) : CommunityWriteEvent
    data class OnImageRemove(val index: Int) : CommunityWriteEvent
    data object OnSubmitClick : CommunityWriteEvent
}

sealed interface CommunityWriteSideEffect {
    data object NavigateBack : CommunityWriteSideEffect
    data class ShowSnackbar(val message: String) : CommunityWriteSideEffect
}
