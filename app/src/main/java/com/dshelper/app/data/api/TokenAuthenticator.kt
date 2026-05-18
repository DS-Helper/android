package com.dshelper.app.data.api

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
        if (response.priorResponse != null) return null

        val refreshToken = runBlocking { tokenDataStore.refreshToken.first() }
        if (refreshToken.isNullOrEmpty()) return null

        return runBlocking {
            runCatching {
                authApi.refreshToken(RefreshRequest(refreshToken))
            }.fold(
                onSuccess = { authResponse ->
                    if (authResponse.success) {
                        val newAccessToken = authResponse.data.accessToken
                        val newRefreshToken = authResponse.data.refreshToken
                        tokenDataStore.saveTokens(newAccessToken, newRefreshToken)
                        response.request.newBuilder()
                            .header("Authorization", "Bearer $newAccessToken")
                            .build()
                    } else {
                        tokenDataStore.clearTokens()
                        null
                    }
                },
                onFailure = {
                    tokenDataStore.clearTokens()
                    null
                }
            )
        }
    }
}
