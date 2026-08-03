package com.dshelper.app.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.ktx.analytics
import com.google.firebase.crashlytics.ktx.crashlytics
import com.google.firebase.ktx.Firebase
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsTracker @Inject constructor() {

    private val analytics: FirebaseAnalytics = Firebase.analytics
    private val crashlytics = Firebase.crashlytics

    // 화면 진입 이벤트
    fun logScreenView(screenName: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenName)
        }
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
    }

    // 커스텀 이벤트
    fun logEvent(eventName: String, params: Map<String, String> = emptyMap()) {
        val bundle = Bundle()
        params.forEach { (key, value) -> bundle.putString(key, value) }
        analytics.logEvent(eventName, bundle)
    }

    // 유저 ID 설정 (로그인 후 호출)
    fun setUserId(userId: String) {
        analytics.setUserId(userId.ifEmpty { null })
        crashlytics.setUserId(userId)
    }

    // Crashlytics 오류 로깅
    fun logError(tag: String, message: String, throwable: Throwable? = null) {
        crashlytics.log("[$tag] $message")
        throwable?.let { crashlytics.recordException(it) }
    }

    // Crashlytics 커스텀 키 설정
    fun setCustomKey(key: String, value: String) {
        crashlytics.setCustomKey(key, value)
    }
}
