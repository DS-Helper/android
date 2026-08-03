package com.dshelper.app.data.api.dto

data class UpdateUserInfoRequest(
    val name: String,
    val email: String,
    val birthyear: String,
    val gender: String,
    val phoneNumber: String,
    val removeProfileImage: Boolean = false
)
