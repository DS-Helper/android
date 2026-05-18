package com.dshelper.app.data.api

import com.dshelper.app.data.api.dto.UserInfoDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.Part

data class MyIdentifierResponse(
    val userId: String,
    val userRole: String
)

interface UserApi {
    @GET("user/my-info")
    suspend fun getMyInfo(): UserInfoDto

    @GET("user/my-identifier")
    suspend fun getMyIdentifier(): MyIdentifierResponse

    @Multipart
    @PATCH("user/my-info")
    suspend fun updateUserInfo(
        @Part("dto") request: RequestBody,
        @Part profileImage: MultipartBody.Part?
    ): UserInfoDto

    @DELETE("user")
    suspend fun deleteAccount()
}
