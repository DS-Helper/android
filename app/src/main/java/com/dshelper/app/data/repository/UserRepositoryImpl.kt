package com.dshelper.app.data.repository

import android.content.Context
import android.net.Uri
import com.dshelper.app.data.api.UserApi
import com.dshelper.app.data.api.dto.UpdateUserInfoRequest
import com.dshelper.app.data.api.dto.UserInfoDto
import com.dshelper.app.domain.model.UserInfo
import com.dshelper.app.domain.repository.UserRepository
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi,
    @ApplicationContext private val context: Context
) : UserRepository {

    private val _userInfoCache = MutableStateFlow<UserInfo?>(null)

    override fun observeUserInfo(): StateFlow<UserInfo?> = _userInfoCache.asStateFlow()

    override fun clearUserInfo() {
        _userInfoCache.value = null
    }

    override suspend fun deleteAccount(): Result<Unit> {
        return runCatching {
            userApi.deleteAccount()
            _userInfoCache.value = null
        }
    }

    override suspend fun getMyUserId(): Result<String> =
        runCatching { userApi.getMyIdentifier().userId }

    override suspend fun getMyInfo(): Result<UserInfo> {
        return runCatching {
            val response = userApi.getMyInfo()
            response.toDomain().also { _userInfoCache.value = it }
        }
    }

    override suspend fun updateUserInfo(
        name: String,
        email: String,
        birthyear: String,
        gender: String,
        phoneNumber: String,
        removeProfileImage: Boolean
    ): Result<UserInfo> {
        return runCatching {
            val dto = UpdateUserInfoRequest(
                name = name,
                email = email,
                birthyear = birthyear,
                gender = gender,
                phoneNumber = phoneNumber,
                removeProfileImage = removeProfileImage
            )
            val requestBody = Gson().toJson(dto)
                .toRequestBody("application/json".toMediaTypeOrNull())
            userApi.updateUserInfo(requestBody, null).toDomain().also { _userInfoCache.value = it }
        }
    }

    override suspend fun updateProfileImage(uri: Uri, currentInfo: UserInfo): Result<UserInfo> {
        return runCatching {
            val dto = UpdateUserInfoRequest(
                name = currentInfo.name,
                email = currentInfo.email,
                birthyear = currentInfo.birthYear,
                gender = currentInfo.gender,
                phoneNumber = currentInfo.phoneNumber,
                removeProfileImage = false
            )
            val requestBody = Gson().toJson(dto).toRequestBody("application/json".toMediaTypeOrNull())

            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
            val imagePart = context.contentResolver.openInputStream(uri)?.use { stream ->
                val bytes = stream.readBytes()
                val imageRequestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
                MultipartBody.Part.createFormData("profileImage", "profile.jpg", imageRequestBody)
            }

            userApi.updateUserInfo(requestBody, imagePart)
                .toDomain()
                .also { _userInfoCache.value = it }
        }
    }
}

fun UserInfoDto.toDomain() = UserInfo(
    id = id ?: "",
    name = name ?: "",
    email = email ?: "",
    birthYear = birthyear ?: "",
    gender = gender ?: "",
    phoneNumber = phoneNumber ?: "",
    profileImageUrl = profileImageUrl ?: ""
)
