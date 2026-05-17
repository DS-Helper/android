package com.dshelper.app.domain.model

data class CommunityPostDetail(
    val id: String,
    val category: String,
    val title: String,
    val content: String,
    val writerName: String,
    val writerProfileImageUrl: String,
    val viewCount: Int,
    val likeCount: Int,
    val commentCount: Int,
    val isLiked: Boolean,
    val isScrapped: Boolean,
    val imageUrls: List<String>,
    val createdAt: String
)
