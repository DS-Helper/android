package com.dshelper.app.data.api.dto

data class CommunityWriteRequest(
    val category: String,
    val title: String,
    val content: String
)

data class CommunityUpdateRequest(
    val boardId: String,
    val title: String,
    val content: String,
    val keepImageUrls: List<String>
)

data class CommunityWriteResponse(
    val success: Boolean?,
    val code: CodeDto?,
    val message: String?,
    val data: CommunityDetailDto?
)