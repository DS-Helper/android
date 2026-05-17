package com.dshelper.app.domain.repository

import android.net.Uri
import com.dshelper.app.data.api.dto.CreateCommentDataDto
import com.dshelper.app.domain.model.Comment
import com.dshelper.app.domain.model.CommunityPost
import com.dshelper.app.domain.model.CommunityPostDetail

interface CommunityRepository {
    suspend fun getBoards(
        category: String = "전체",
        page: Int = 0,
        size: Int = 10,
        sort: String = "desc",
        sortBy: String = "createdAt",
        keyword: String? = null
    ): Result<List<CommunityPost>>

    suspend fun getBoardDetail(boardId: String): Result<CommunityPostDetail>

    suspend fun writeBoard(
        category: String,
        title: String,
        content: String,
        images: List<Uri>
    ): Result<Unit>

    suspend fun updateBoard(
        boardId: String,
        title: String,
        content: String,
        keepImageUrls: List<String>,
        images: List<Uri>
    ): Result<Unit>

    suspend fun deleteBoard(boardId: String): Result<Unit>

    suspend fun getScrapBoards(
        page: Int = 0,
        size: Int = 10,
        sort: String = "desc",
        sortBy: String = "createdAt"
    ): Result<List<CommunityPost>>

    suspend fun getComments(
        boardId: String,
        cursorTime: String? = null,
        cursorId: String? = null,
        size: Int = 20
    ): Result<List<Comment>>

    suspend fun getChildComments(
        parentId: String,
        cursorTime: String? = null,
        cursorId: String? = null,
        size: Int = 20
    ): Result<List<Comment>>

    suspend fun createComment(
        boardId: String,
        content: String,
        parentId: String? = null
    ): Result<CreateCommentDataDto>

    suspend fun toggleLike(boardId: String): Result<Boolean>
    suspend fun getLikeCount(boardId: String): Result<Int>
    suspend fun toggleScrap(boardId: String): Result<Boolean>
    suspend fun getScrapCount(boardId: String): Result<Int>
    suspend fun deleteComment(commentId: String): Result<Unit>
    suspend fun updateComment(commentId: String, content: String): Result<Unit>
}