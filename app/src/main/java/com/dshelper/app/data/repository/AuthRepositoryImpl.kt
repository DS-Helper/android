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
        Log.d(TAG, "[KAKAO] 로그인 요청")
        return runCatching {
            val response = authApi.loginWithKakao(SocialLoginRequest(LoginType.KAKAO.name, accessToken))
            Log.d(TAG, "[KAKAO] success=${response.success}, message=${response.message}")
            if (!response.success) throw Exception(response.message)
            tokenDataStore.saveTokens(
                accessToken = response.data.accessToken,
                refreshToken = response.data.refreshToken
            )
            Log.d(TAG, "[KAKAO] 토큰 저장 완료")
            User(id = "", name = "", email = "", loginType = LoginType.KAKAO)
        }.onFailure { Log.e(TAG, "[KAKAO] 로그인 실패: ${it.message}", it) }
    }

    override suspend fun loginWithNaver(accessToken: String): Result<User> {
        Log.d(TAG, "[NAVER] 로그인 요청 token=${accessToken.take(20)}...")
        return runCatching {
            val response = authApi.loginWithNaver(SocialLoginRequest(LoginType.NAVER.name, accessToken))
            Log.d(TAG, "[NAVER] success=${response.success}, message=${response.message}")
            if (!response.success) throw Exception(response.message)
            tokenDataStore.saveTokens(
                accessToken = response.data.accessToken,
                refreshToken = response.data.refreshToken
            )
            Log.d(TAG, "[NAVER] 토큰 저장 완료")
            User(id = "", name = "", email = "", loginType = LoginType.NAVER)
        }.onFailure { Log.e(TAG, "[NAVER] 로그인 실패: ${it.message}", it) }
    }

    override suspend fun loginWithGoogle(accessToken: String): Result<User> {
        Log.d(TAG, "[GOOGLE] 로그인 요청")
        return runCatching {
            val response = authApi.loginWithGoogle(SocialLoginRequest(LoginType.GOOGLE.name, accessToken))
            Log.d(TAG, "[GOOGLE] success=${response.success}, message=${response.message}")
            if (!response.success) throw Exception(response.message)
            tokenDataStore.saveTokens(
                accessToken = response.data.accessToken,
                refreshToken = response.data.refreshToken
            )
            Log.d(TAG, "[GOOGLE] 토큰 저장 완료")
            User(id = "", name = "", email = "", loginType = LoginType.GOOGLE)
        }.onFailure { Log.e(TAG, "[GOOGLE] 로그인 실패: ${it.message}", it) }
    }
}
