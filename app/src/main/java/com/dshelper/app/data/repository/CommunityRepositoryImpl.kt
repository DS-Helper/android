package com.dshelper.app.data.repository

import android.net.Uri
import com.dshelper.app.data.api.AuthCommunityApi
import com.dshelper.app.data.api.DeleteCommentRequest
import com.dshelper.app.data.api.PublicCommunityApi
import com.dshelper.app.data.api.UpdateCommentRequest
import com.dshelper.app.data.api.dto.BoardDto
import com.dshelper.app.data.api.dto.CommentItemDto
import com.dshelper.app.data.api.dto.CreateCommentDataDto
import com.dshelper.app.data.api.dto.CreateCommentRequest
import com.dshelper.app.data.api.dto.CommunityDetailDto
import com.dshelper.app.data.api.dto.CommunityUpdateRequest
import com.dshelper.app.data.api.dto.CommunityWriteRequest
import com.dshelper.app.domain.model.Comment
import com.dshelper.app.domain.model.CommunityPost
import com.dshelper.app.domain.model.CommunityPostDetail
import com.dshelper.app.domain.repository.CommunityRepository
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommunityRepositoryImpl @Inject constructor(
    private val publicCommunityApi: PublicCommunityApi,
    private val authCommunityApi: AuthCommunityApi
) : CommunityRepository {

    override suspend fun getBoards(
        category: String,
        page: Int,
        size: Int,
        sort: String,
        sortBy: String,
        keyword: String?
    ): Result<List<CommunityPost>> {
        return runCatching {
            val response = publicCommunityApi.getBoards(category, page, size, sort, sortBy, keyword)
            if (!response.success || response.data == null) throw Exception(response.message)
            response.data.boards.map { it.toDomain() }
        }
    }

    override suspend fun getBoardDetail(boardId: String): Result<CommunityPostDetail> {
        return runCatching {
            val response = authCommunityApi.getBoardDetail(boardId)
            if (!response.success || response.data == null) throw Exception(response.message)
            response.data.toDomain()
        }
    }

    override suspend fun writeBoard(
        category: String,
        title: String,
        content: String,
        images: List<Uri>
    ): Result<Unit> {
        return runCatching {
            val dtoJson = Gson().toJson(CommunityWriteRequest(category = category, title = title, content = content))
            val dtoBody = dtoJson.toRequestBody("application/json".toMediaTypeOrNull())
            val imageParts = images.mapIndexed { index, uri ->
                val file = File(uri.path ?: "")
                val requestBody = file.readBytes().toRequestBody("image/*".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("images", "image_$index.jpg", requestBody)
            }
            val response = authCommunityApi.writeBoard(dtoBody, imageParts)
            if (response.success != true || response.data == null) {
                throw Exception(response.message ?: "게시글 작성 실패")
            }
        }
    }

    override suspend fun getComments(
        boardId: String,
        cursorTime: String?,
        cursorId: String?,
        size: Int
    ): Result<List<Comment>> {
        return runCatching {
            val response = publicCommunityApi.getComments(boardId, cursorTime, cursorId, size)
            if (!response.success || response.data == null) throw Exception(response.message)
            response.data.content.map { it.toDomain() }
        }
    }

    override suspend fun getChildComments(
        parentId: String,
        cursorTime: String?,
        cursorId: String?,
        size: Int
    ): Result<List<Comment>> {
        return runCatching {
            val response = publicCommunityApi.getChildComments(parentId, cursorTime, cursorId, size)
            if (!response.success || response.data == null) throw Exception(response.message)
            response.data.content.map { it.toDomain(parentId = parentId) }
        }
    }

    override suspend fun createComment(
        boardId: String,
        content: String,
        parentId: String?
    ): Result<CreateCommentDataDto> {
        return runCatching {
            val request = CreateCommentRequest(boardId = boardId, parentId = parentId, content = content)
            val response = authCommunityApi.createComment(request)
            if (!response.success || response.data == null) throw Exception(response.message)
            response.data
        }
    }

    override suspend fun toggleLike(boardId: String): Result<Boolean> =
        runCatching { authCommunityApi.toggleLike(boardId).data }

    override suspend fun getLikeCount(boardId: String): Result<Int> =
        runCatching { authCommunityApi.getLikeCount(boardId).data }

    override suspend fun toggleScrap(boardId: String): Result<Boolean> =
        runCatching { authCommunityApi.toggleScrap(boardId).data }

    override suspend fun getScrapCount(boardId: String): Result<Int> =
        runCatching { authCommunityApi.getScrapCount(boardId).data }

    override suspend fun updateBoard(
        boardId: String,
        title: String,
        content: String,
        keepImageUrls: List<String>,
        images: List<Uri>
    ): Result<Unit> {
        return runCatching {
            val dtoJson = Gson().toJson(CommunityUpdateRequest(boardId, title, content, keepImageUrls))
            val dtoBody = dtoJson.toRequestBody("application/json".toMediaTypeOrNull())
            val imageParts = images.mapIndexed { index, uri ->
                val file = File(uri.path ?: "")
                val requestBody = file.readBytes().toRequestBody("image/*".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("images", "image_$index.jpg", requestBody)
            }
            val response = authCommunityApi.updateBoard(dtoBody, imageParts)
            if (response.success != true) throw Exception(response.message ?: "게시글 수정 실패")
        }
    }

    override suspend fun deleteBoard(boardId: String): Result<Unit> {
        return try {
            val response = authCommunityApi.deleteBoard(boardId)
            if (response.success == true) Result.success(Unit)
            else Result.failure(Exception(response.message ?: "게시글 삭제 실패"))
        } catch (e: retrofit2.HttpException) {
            Result.failure(e)
        } catch (e: java.io.IOException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.success(Unit)
        }
    }

    override suspend fun getScrapBoards(
        page: Int,
        size: Int,
        sort: String,
        sortBy: String
    ): Result<List<CommunityPost>> {
        return runCatching {
            val response = authCommunityApi.getScrapBoards(page, size, sort, sortBy)
            if (!response.success || response.data == null) throw Exception(response.message)
            response.data.boards.map { it.toDomain() }
        }
    }

    override suspend fun deleteComment(commentId: String): Result<Unit> {
        return try {
            val response = authCommunityApi.deleteComment(DeleteCommentRequest(commentId))
            if (response.success == true) Result.success(Unit)
            else Result.failure(Exception(response.message ?: "댓글 삭제 실패"))
        } catch (e: retrofit2.HttpException) {
            Result.failure(e)
        } catch (e: java.io.IOException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.success(Unit)
        }
    }

    override suspend fun updateComment(commentId: String, content: String): Result<Unit> {
        return try {
            val response = authCommunityApi.updateComment(UpdateCommentRequest(commentId, content))
            if (response.success == true) Result.success(Unit)
            else Result.failure(Exception(response.message ?: "댓글 수정 실패"))
        } catch (e: retrofit2.HttpException) {
            Result.failure(e)
        } catch (e: java.io.IOException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.success(Unit)
        }
    }
}

fun BoardDto.toDomain() = CommunityPost(
    id = id,
    title = title ?: "",
    content = content ?: "",
    writerName = writerName ?: "",
    writerProfileImageUrl = writerProfileImageUrl ?: "",
    likeCount = likeCount,
    commentCount = commentCount,
    imageUrl = thumbNailUrl
)

fun CommentItemDto.toDomain(parentId: String? = null) = Comment(
    commentId = id ?: commentId ?: "",
    parentId = parentId,
    content = content ?: "",
    writerName = userName ?: writerName ?: "",
    userId = writerId ?: userId ?: "",
    createdAt = createdAt ?: ""
)

fun CommunityDetailDto.toDomain() = CommunityPostDetail(
    id = id ?: "",
    category = category ?: "",
    title = title ?: "",
    content = content ?: "",
    writerName = writerName ?: "",
    writerProfileImageUrl = writerProfileImageUrl ?: "",
    viewCount = viewCount ?: 0,
    likeCount = likeCount ?: 0,
    commentCount = commentCount ?: 0,
    isLiked = isLiked ?: false,
    isScrapped = isScrapped ?: false,
    imageUrls = imageUrls ?: emptyList(),
    createdAt = createdAt ?: ""
)
