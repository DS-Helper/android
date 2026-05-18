package com.dshelper.app.data.api.dto

data class CommunityListResponse(
    val success: Boolean,
    val code: CodeDto,
    val message: String,
    val data: CommunityDataDto?
)

data class CommunityDataDto(
    val boards: List<BoardDto>,
    val page: PageDto
)

data class BoardDto(
    val id: String,
    val title: String?,          // ✅ nullable
    val content: String?,        // ✅ nullable
    val writerName: String?,     // ✅ nullable
    val writerProfileImageUrl: String?,
    val likeCount: Int,
    val commentCount: Int,
    val thumbNailUrl: String?

)

data class CommunityDetailResponse(
    val success: Boolean,
    val code: CodeDto,
    val message: String,
    val data: CommunityDetailDto?
)

data class CommunityDetailDto(
    val id: String?,
    val category: String?,
    val title: String?,
    val content: String?,
    val writerName: String?,
    val writerProfileImageUrl: String?,
    val viewCount: Int?,
    val likeCount: Int?,
    val commentCount: Int?,
    val isLiked: Boolean?,
    val isScrapped: Boolean?,
    val imageUrls: List<String>?,
    val createdAt: String?
)

data class CommentsResponse(
    val success: Boolean,
    val code: CodeDto,
    val message: String,
    val data: CommentsDataDto?
)

data class CommentsDataDto(
    val content: List<CommentItemDto>,
    val cursorTime: String?,
    val cursorId: String?,
    val hasNext: Boolean
)

data class CommentItemDto(
    val id: String?,
    val commentId: String?,
    val content: String?,
    val userName: String?,
    val writerName: String?,
    val writerId: String?,
    val userId: String?,
    val userProfileImageUrl: String?,
    val writerProfileImageUrl: String?,
    val createdAt: String?
)

data class CreateCommentRequest(
    val boardId: String,
    val parentId: String?,
    val content: String
)

data class CreateCommentResponse(
    val success: Boolean,
    val code: CodeDto,
    val message: String,
    val data: CreateCommentDataDto?
)

data class CreateCommentDataDto(
    val commentId: String,
    val parentId: String?,
    val content: String,
    val writerName: String,
    val createdAt: String
)