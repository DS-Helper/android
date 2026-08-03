package com.dshelper.app.presentation.mypage.inquiry

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dshelper.app.domain.model.Inquiry
import com.dshelper.app.domain.usecase.inquiry.CreateInquiryUseCase
import com.dshelper.app.domain.usecase.inquiry.GetInquiriesUseCase
import com.dshelper.app.domain.usecase.inquiry.GetInquiryDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InquiryRegisterUiState(
    val selectedType: String = "",
    val content: String = "",
    val imageUri: Uri? = null,
    val isSubmitting: Boolean = false
) {
    val isSubmittable get() = selectedType.isNotEmpty() && content.isNotBlank() && !isSubmitting
}

data class InquiryHistoryUiState(
    val inquiries: List<Inquiry> = emptyList(),
    val isLoading: Boolean = false,
    val replyContent: String? = null,
    val isLoadingReply: Boolean = false
)

sealed interface InquiryEffect {
    data object SubmitSuccess : InquiryEffect
    data class ShowError(val message: String) : InquiryEffect
}

@HiltViewModel
class InquiryViewModel @Inject constructor(
    private val createInquiryUseCase: CreateInquiryUseCase,
    private val getInquiriesUseCase: GetInquiriesUseCase,
    private val getInquiryDetailUseCase: GetInquiryDetailUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(InquiryRegisterUiState())
    val uiState = _uiState.asStateFlow()

    private val _historyState = MutableStateFlow(InquiryHistoryUiState())
    val historyState = _historyState.asStateFlow()

    private val _effect = MutableSharedFlow<InquiryEffect>()
    val effect = _effect.asSharedFlow()

    init {
        loadInquiries()
    }

    fun loadInquiries() {
        viewModelScope.launch {
            _historyState.update { it.copy(isLoading = true) }
            getInquiriesUseCase()
                .onSuccess { inquiries ->
                    _historyState.update { it.copy(inquiries = inquiries, isLoading = false) }
                }
                .onFailure {
                    _historyState.update { it.copy(isLoading = false) }
                }
        }
    }

    fun loadReplyContent(inquiryId: String) {
        viewModelScope.launch {
            _historyState.update { it.copy(isLoadingReply = true) }
            getInquiryDetailUseCase(inquiryId)
                .onSuccess { content ->
                    _historyState.update { it.copy(replyContent = content, isLoadingReply = false) }
                }
                .onFailure { error ->
                    _historyState.update { it.copy(isLoadingReply = false) }
                    _effect.emit(InquiryEffect.ShowError(error.message ?: "답변 조회에 실패했습니다."))
                }
        }
    }

    fun dismissReplySheet() {
        _historyState.update { it.copy(replyContent = null) }
    }

    fun onTypeChange(type: String) = _uiState.update { it.copy(selectedType = type) }
    fun onContentChange(content: String) = _uiState.update { it.copy(content = content) }
    fun onImageSelected(uri: Uri?) = _uiState.update { it.copy(imageUri = uri) }

    fun submit() {
        val state = _uiState.value
        if (!state.isSubmittable) return
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            createInquiryUseCase(state.selectedType, state.content, state.imageUri)
                .onSuccess {
                    _uiState.update { InquiryRegisterUiState() }
                    _effect.emit(InquiryEffect.SubmitSuccess)
                    loadInquiries()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isSubmitting = false) }
                    _effect.emit(InquiryEffect.ShowError(error.message ?: "문의 등록에 실패했습니다."))
                }
        }
    }
}
