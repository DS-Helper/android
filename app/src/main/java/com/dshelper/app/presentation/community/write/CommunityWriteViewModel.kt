package com.dshelper.app.presentation.community.write

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dshelper.app.domain.usecase.community.GetBoardDetailUseCase
import com.dshelper.app.presentation.community.CommunityCategory
import com.dshelper.app.domain.usecase.community.UpdateBoardUseCase
import com.dshelper.app.domain.usecase.community.WriteBoardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@HiltViewModel
class CommunityWriteViewModel @Inject constructor(
    private val writeBoardUseCase: WriteBoardUseCase,
    private val updateBoardUseCase: UpdateBoardUseCase,
    private val getBoardDetailUseCase: GetBoardDetailUseCase,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val boardId: String? = savedStateHandle["boardId"]

    private val _uiState = MutableStateFlow(CommunityWriteUiState())
    val uiState = _uiState.asStateFlow()

    private val _sideEffect = MutableSharedFlow<CommunityWriteSideEffect>()
    val sideEffect = _sideEffect.asSharedFlow()

    init {
        if (boardId != null) {
            loadBoardForEdit(boardId)
        }
    }

    private fun loadBoardForEdit(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getBoardDetailUseCase(id)
                .onSuccess { post ->
                    val categoryLabel = CommunityCategory.entries
                        .find { it.name == post.category || it.label == post.category }
                        ?.label ?: ""
                    _uiState.update {
                        it.copy(
                            boardId = id,
                            isEditMode = true,
                            selectedCategory = categoryLabel,
                            title = post.title,
                            content = post.content,
                            keepImageUrls = post.imageUrls,
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    _sideEffect.emit(CommunityWriteSideEffect.ShowSnackbar(error.message ?: "불러오기 실패"))
                }
        }
    }

    fun onEvent(event: CommunityWriteEvent) {
        when (event) {
            is CommunityWriteEvent.OnCategoryChange -> {
                _uiState.update { it.copy(selectedCategory = event.category) }
            }
            is CommunityWriteEvent.OnTitleChange -> {
                _uiState.update { it.copy(title = event.title) }
            }
            is CommunityWriteEvent.OnContentChange -> {
                _uiState.update { it.copy(content = event.content) }
            }
            is CommunityWriteEvent.OnImagesSelected -> handleImagesSelected(event.uris)
            is CommunityWriteEvent.OnImageRemove -> {
                _uiState.update {
                    it.copy(selectedImages = it.selectedImages.toMutableList().also { list ->
                        list.removeAt(event.index)
                    })
                }
            }
            is CommunityWriteEvent.OnSubmitClick -> submit()
        }
    }

    private fun handleImagesSelected(uris: List<Uri>) {
        val current = _uiState.value.selectedImages
        val remaining = 2 - current.size
        if (remaining <= 0) {
            viewModelScope.launch {
                _sideEffect.emit(CommunityWriteSideEffect.ShowSnackbar("이미지는 최대 2개까지 첨부할 수 있습니다"))
            }
            return
        }
        val toAdd = uris.take(remaining)
        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingImages = true) }
            val processed = toAdd.map { processImage(it) }
            _uiState.update {
                it.copy(
                    selectedImages = it.selectedImages + processed,
                    isProcessingImages = false
                )
            }
        }
    }

    private suspend fun processImage(uri: Uri): Uri = withContext(Dispatchers.IO) {
        try {
            val mimeType = context.contentResolver.getType(uri)
            if (mimeType == "image/png") {
                val bitmap = BitmapFactory.decodeStream(
                    context.contentResolver.openInputStream(uri)
                ) ?: return@withContext copyToCache(uri, "jpg")
                val outputFile = File(context.cacheDir, "img_${System.currentTimeMillis()}.webp")
                FileOutputStream(outputFile).use { out ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, 85, out)
                    } else {
                        @Suppress("DEPRECATION")
                        bitmap.compress(Bitmap.CompressFormat.WEBP, 85, out)
                    }
                }
                bitmap.recycle()
                Uri.fromFile(outputFile)
            } else {
                copyToCache(uri, mimeType?.substringAfter("/") ?: "jpg")
            }
        } catch (e: Exception) {
            uri
        }
    }

    private fun copyToCache(uri: Uri, extension: String): Uri {
        val outputFile = File(context.cacheDir, "img_${System.currentTimeMillis()}.$extension")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outputFile).use { output -> input.copyTo(output) }
        }
        return Uri.fromFile(outputFile)
    }

    private fun submit() {
        if (_uiState.value.isLoading) return
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            if (state.isEditMode && state.boardId != null) {
                updateBoardUseCase(
                    boardId = state.boardId,
                    title = state.title,
                    content = state.content,
                    keepImageUrls = state.keepImageUrls,
                    images = state.selectedImages
                ).onSuccess {
                    _sideEffect.emit(CommunityWriteSideEffect.NavigateBack)
                }.onFailure { error ->
                    _sideEffect.emit(
                        CommunityWriteSideEffect.ShowSnackbar(error.message ?: "게시글 수정 실패")
                    )
                }
            } else {
                writeBoardUseCase(
                    category = state.selectedCategory,
                    title = state.title,
                    content = state.content,
                    images = state.selectedImages
                ).onSuccess {
                    _sideEffect.emit(CommunityWriteSideEffect.NavigateBack)
                }.onFailure { error ->
                    _sideEffect.emit(
                        CommunityWriteSideEffect.ShowSnackbar(error.message ?: "게시글 작성 실패")
                    )
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
