package com.dshelper.app.domain.model

data class UserInfo(
    val id: String,
    val name: String,
    val email: String,
    val birthYear: String,
    val gender: String,
    val phoneNumber: String,
    val profileImageUrl: String
)