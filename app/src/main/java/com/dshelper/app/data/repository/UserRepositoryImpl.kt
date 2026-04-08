package com.dshelper.app.data.repository

import com.dshelper.app.data.api.UserApi
import com.dshelper.app.data.api.dto.UserInfoDto
import com.dshelper.app.domain.model.UserInfo
import com.dshelper.app.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi
) : UserRepository {

    override suspend fun getMyInfo(): Result<UserInfo> {
        return runCatching {
            val response = userApi.getMyInfo()
            if (!response.success || response.data == null) {
                throw Exception(response.message)
            }
            response.data.toDomain()
        }
    }
}

fun UserInfoDto.toDomain() = UserInfo(
    name = name ?: "",
    email = email ?: "",
    birthYear = birthyear ?: "",
    gender = gender ?: "",
    phoneNumber = phoneNumber ?: "",
    profileImageUrl = profileImageUrl ?: ""
)