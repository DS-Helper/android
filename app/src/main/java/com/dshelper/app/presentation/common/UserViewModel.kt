package com.dshelper.app.presentation.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dshelper.app.analytics.AnalyticsTracker
import com.dshelper.app.data.local.TokenDataStore
import com.dshelper.app.domain.repository.UserRepository
import com.dshelper.app.domain.usecase.notification.RegisterPushTokenUseCase
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val tokenDataStore: TokenDataStore,
    private val userRepository: UserRepository,
    private val registerPushTokenUseCase: RegisterPushTokenUseCase,
    private val analyticsTracker: AnalyticsTracker
) : ViewModel() {

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    init {
        viewModelScope.launch {
            tokenDataStore.accessToken.collect { token ->
                val loggedIn = !token.isNullOrEmpty()
                if (loggedIn && !_isLoggedIn.value) {
                    registerFcmToken()
                    syncAnalyticsUserId()
                }
                if (!loggedIn && _isLoggedIn.value) {
                    analyticsTracker.setUserId("")
                }
                _isLoggedIn.value = loggedIn
            }
        }
    }

    private fun registerFcmToken() {
        viewModelScope.launch {
            try {
                val fcmToken = FirebaseMessaging.getInstance().token.await()
                registerPushTokenUseCase(fcmToken)
            } catch (e: Exception) {
                // Firebase 미설정 시 무시
            }
        }
    }

    private fun syncAnalyticsUserId() {
        viewModelScope.launch {
            userRepository.getMyInfo()
                .onSuccess { userInfo ->
                    analyticsTracker.setUserId(userInfo.id)
                    analyticsTracker.setCustomKey("user_name", userInfo.name)
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            analyticsTracker.setUserId("")
            userRepository.clearUserInfo()
            tokenDataStore.clearTokens()
        }
    }
}
