package com.dshelper.app.domain.repository

import android.net.Uri
import com.dshelper.app.domain.model.UserInfo
import kotlinx.coroutines.flow.StateFlow

interface UserRepository {
    fun observeUserInfo(): StateFlow<UserInfo?>
    suspend fun getMyInfo(): Result<UserInfo>
    suspend fun getMyUserId(): Result<String>
    suspend fun updateUserInfo(
        name: String,
        email: String,
        birthyear: String,
        gender: String,
        phoneNumber: String,
        removeProfileImage: Boolean
    ): Result<UserInfo>
    suspend fun updateProfileImage(uri: Uri, currentInfo: UserInfo): Result<UserInfo>
    fun clearUserInfo()
    suspend fun deleteAccount(): Result<Unit>
}