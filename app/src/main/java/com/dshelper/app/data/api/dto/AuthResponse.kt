package com.dshelper.app.data.api.dto

data class AuthResponse(
    val success: Boolean,
    val code: CodeDto,
    val message: String,
    val data: TokenDto
)


data class TokenDto(
    val accessToken: String,
    val refreshToken: String
)
