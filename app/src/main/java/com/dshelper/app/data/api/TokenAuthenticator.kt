package com.dshelper.app.data.api

import android.util.Log
import com.dshelper.app.data.api.dto.RefreshRequest
import com.dshelper.app.data.local.TokenDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val tokenDataStore: TokenDataStore,
    private val authApi: AuthApi
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // 이미 재시도한 요청이면 중단 (무한루프 방지)
        if (response.priorResponse != null) {
            Log.w(TAG, "토큰 갱신 재시도 중단 — 이미 재시도한 요청")
            return null
        }

        val refreshToken = runBlocking { tokenDataStore.refreshToken.first() }
        if (refreshToken.isNullOrEmpty()) {
            Log.w(TAG, "Refresh 토큰 없음 — 갱신 불가")
            return null
        }

        Log.d(TAG, "401 수신 → Refresh 토큰으로 갱신 시도")

        return runBlocking {
            runCatching {
                authApi.refreshToken(RefreshRequest(refreshToken))
            }.fold(
                onSuccess = { authResponse ->
                    if (authResponse.success) {
                        val newAccessToken = authResponse.data.accessToken
                        val newRefreshToken = authResponse.data.refreshToken
                        tokenDataStore.saveTokens(newAccessToken, newRefreshToken)
                        Log.d(TAG, "토큰 갱신 성공 → 원래 요청 재시도")
                        response.request.newBuilder()
                            .header("Authorization", "Bearer $newAccessToken")
                            .build()
                    } else {
                        Log.e(TAG, "토큰 갱신 실패 — 서버 응답: ${authResponse.message}")
                        tokenDataStore.clearTokens()
                        null
                    }
                },
                onFailure = { error ->
                    Log.e(TAG, "토큰 갱신 요청 오류: ${error.message}", error)
                    tokenDataStore.clearTokens()
                    null
                }
            )
        }
    }

    companion object {
        private const val TAG = "TokenAuthenticator"
    }
}
