package com.dshelper.app.data.api

import com.dshelper.app.data.api.dto.UserInfoResponse
import retrofit2.http.GET

interface UserApi {
    @GET("user/my-info")
    suspend fun getMyInfo(): UserInfoResponse
}