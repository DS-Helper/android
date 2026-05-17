package com.dshelper.app.data.repository

import android.util.Log
import com.dshelper.app.data.api.AuthApi
import com.dshelper.app.data.api.dto.SocialLoginRequest
import com.dshelper.app.data.local.TokenDataStore
import com.dshelper.app.domain.model.LoginType
import com.dshelper.app.domain.model.User
import com.dshelper.app.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "AuthRepository"

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenDataStore: TokenDataStore
) : AuthRepository {

    override suspend fun loginWithKakao(accessToken: String): Result<User> {
        Log.d(TAG, "카카오 로그인 요청 - accessToken: $accessToken")
        return runCatching {
            val response = authApi.loginWithKakao(SocialLoginRequest(LoginType.KAKAO.name, accessToken))
            logLoginResponse("KAKAO", response.success, response.code.toString(), response.message, response.data.accessToken, response.data.refreshToken)
            if (!response.success) throw Exception(response.message)
            tokenDataStore.saveTokens(
                accessToken = response.data.accessToken,
                refreshToken = response.data.refreshToken
            )
            User(id = "", name = "", email = "", loginType = LoginType.KAKAO)
        }.onFailure { Log.e(TAG, "카카오 로그인 실패: ${it.message}", it) }
    }

    override suspend fun loginWithNaver(accessToken: String): Result<User> {
        Log.d(TAG, "네이버 로그인 요청 - accessToken: $accessToken")
        return runCatching {
            val response = authApi.loginWithNaver(SocialLoginRequest(LoginType.NAVER.name, accessToken))
            logLoginResponse("NAVER", response.success, response.code.toString(), response.message, response.data.accessToken, response.data.refreshToken)
            if (!response.success) throw Exception(response.message)
            tokenDataStore.saveTokens(
                accessToken = response.data.accessToken,
                refreshToken = response.data.refreshToken
            )
            User(id = "", name = "", email = "", loginType = LoginType.NAVER)
        }.onFailure { Log.e(TAG, "네이버 로그인 실패: ${it.message}", it) }
    }

    override suspend fun loginWithGoogle(accessToken: String): Result<User> {
        Log.d(TAG, "구글 로그인 요청 - accessToken: $accessToken")
        return runCatching {
            val response = authApi.loginWithGoogle(SocialLoginRequest(LoginType.GOOGLE.name, accessToken))
            logLoginResponse("GOOGLE", response.success, response.code.toString(), response.message, response.data.accessToken, response.data.refreshToken)
            if (!response.success) throw Exception(response.message)
            tokenDataStore.saveTokens(
                accessToken = response.data.accessToken,
                refreshToken = response.data.refreshToken
            )
            User(id = "", name = "", email = "", loginType = LoginType.GOOGLE)
        }.onFailure { Log.e(TAG, "구글 로그인 실패: ${it.message}", it) }
    }

    private fun logLoginResponse(
        provider: String,
        success: Boolean,
        code: String,
        message: String,
        accessToken: String,
        refreshToken: String
    ) {
        Log.d(TAG, "========== $provider 로그인 응답 ==========")
        Log.d(TAG, "success      : $success")
        Log.d(TAG, "code         : $code")
        Log.d(TAG, "message      : $message")
        Log.d(TAG, "accessToken  : $accessToken")
        Log.d(TAG, "refreshToken : $refreshToken")
        Log.d(TAG, "==========================================")
    }
}
