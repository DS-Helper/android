package com.dshelper.app.presentation.mypage

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dshelper.app.domain.usecase.user.GetMyInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyPageViewModel @Inject constructor(
    private val getMyInfoUseCase: GetMyInfoUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyPageUiState())
    val uiState = _uiState.asStateFlow()

    private val _sideEffect = MutableSharedFlow<MyPageSideEffect>()
    val sideEffect = _sideEffect.asSharedFlow()

    init {
        loadMyInfo()
    }

    fun onEvent(event: MyPageEvent) {
        when (event) {
            is MyPageEvent.OnProfileClick -> {
                viewModelScope.launch {
                    _sideEffect.emit(MyPageSideEffect.NavigateToProfile)
                }
            }
            is MyPageEvent.OnHelpHistoryClick -> {
                viewModelScope.launch {
                    _sideEffect.emit(MyPageSideEffect.NavigateToHelpHistory)
                }
            }
            is MyPageEvent.OnInquiryClick -> {
                viewModelScope.launch {
                    _sideEffect.emit(MyPageSideEffect.NavigateToInquiry)
                }
            }
            is MyPageEvent.OnLikeClick -> {
                viewModelScope.launch {
                    _sideEffect.emit(MyPageSideEffect.NavigateToLike)
                }
            }
            is MyPageEvent.OnLogoutClick -> {
                viewModelScope.launch {
                    _sideEffect.emit(MyPageSideEffect.Logout)
                }
            }
        }
    }

    private fun loadMyInfo() {
        viewModelScope.launch {
            Log.d("MYPAGE", "loadMyInfo 호출됨")
            _uiState.update { it.copy(isLoading = true) }
            getMyInfoUseCase()
                .onSuccess { userInfo ->
                    Log.d("MYPAGE", "name: ${userInfo.name}")
                    Log.d("MYPAGE", "userInfo: ${userInfo}")
                    _uiState.update { it.copy(userInfo = userInfo) }
                }
                .onFailure { error ->
                    Log.e("MYPAGE", "유저 정보 실패: ${error.message}")
                    _sideEffect.emit(MyPageSideEffect.ShowSnackbar(error.message ?: "정보를 불러올 수 없습니다."))
                }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}