package com.dshelper.app.domain.repository

import com.dshelper.app.domain.model.UserInfo

interface UserRepository {
    suspend fun getMyInfo(): Result<UserInfo>
}