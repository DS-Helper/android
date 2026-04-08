package com.dshelper.app.data.api.dto

data class UserInfoResponse(
    val success: Boolean,
    val code: CodeDto,
    val message: String,
    val data: UserInfoDto?
)
data class UserInfoDto(
    val name: String?,
    val email: String?,
    val birthyear: String?,
    val gender: String?,
    val phoneNumber: String?,
    val profileImageUrl: String?
)