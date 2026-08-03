package com.dshelper.app.domain.model

data class CommunityPost(
    val id: String,
    val title: String,
    val content: String,
    val writerName: String,
    val writerProfileImageUrl: String,
    val likeCount: Int,
    val commentCount: Int,
    val imageUrl: String?  // thumbNailUrl → imageUrl
)