package com.dshelper.app.data.repository

import android.net.Uri
import android.util.Log
import com.dshelper.app.data.api.AuthCommunityApi
import com.dshelper.app.data.api.DeleteCommentRequest
import com.dshelper.app.data.api.LikeCountResponse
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
            if (!response.success || response.data == null) {
                throw Exception(response.message)
            }
            response.data.boards.map { it.toDomain() }
        }.also { result ->
            result.onFailure { error ->
                when (error) {
                    is retrofit2.HttpException -> {
                        Log.e("COMMUNITY", "HTTP 에러: ${error.code()}")
                        Log.e("COMMUNITY", "HTTP 바디: ${error.response()?.errorBody()?.string()}")
                    }
                    else -> Log.e("COMMUNITY", "에러: ${error.message}")
                }
            }
        }
    }

    override suspend fun getBoardDetail(boardId: String): Result<CommunityPostDetail> {
        return runCatching {
            val response = authCommunityApi.getBoardDetail(boardId)
            if (!response.success || response.data == null) {
                throw Exception(response.message)
            }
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
            Log.d("COMMUNITY_WRITE", "writeBoard 호출됨")
            Log.d("COMMUNITY_WRITE", "category: $category, title: $title")

            // dto를 JSON으로 변환
            val gson = Gson()
            val dtoJson = gson.toJson(
                CommunityWriteRequest(
                    category = category,
                    title = title,
                    content = content
                )
            )
            val dtoBody = dtoJson.toRequestBody("application/json".toMediaTypeOrNull())

            // 이미지 멀티파트 변환
            val imageParts = images.mapIndexed { index, uri ->
                val file = File(uri.path ?: "")
                val requestBody = file.readBytes().toRequestBody("image/*".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("images", "image_$index.jpg", requestBody)
            }

            Log.d("COMMUNITY_WRITE", "images 개수: ${imageParts.size}")

            val response = authCommunityApi.writeBoard(dtoBody, imageParts)
            Log.d("COMMUNITY_WRITE", "success: ${response.success}")
            Log.d("COMMUNITY_WRITE", "message: ${response.message}")
            Log.d("COMMUNITY_WRITE", "data.id: ${response.data?.id}")

            if (response.success != true || response.data == null) {
                throw Exception(response.message ?: "게시글 작성 실패")
            }
        }.also { result ->
            result.onSuccess {
                Log.d("COMMUNITY_WRITE", "writeBoard 성공 ✅")
            }
            result.onFailure { error ->
                when (error) {
                    is retrofit2.HttpException -> {
                        Log.e("COMMUNITY_WRITE", "HTTP 에러: ${error.code()}")
                        Log.e("COMMUNITY_WRITE", "HTTP 바디: ${error.response()?.errorBody()?.string()}")
                    }
                    else -> Log.e("COMMUNITY_WRITE", "에러: ${error.message}")
                }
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
            Log.d("COMMUNITY_COMMENT", "부모 댓글 응답 - success:${response.success}, content수:${response.data?.content?.size}, hasNext:${response.data?.hasNext}")
            if (!response.success || response.data == null) throw Exception(response.message)
            response.data.content.map { it.toDomain() }
        }.onFailure { error ->
            Log.e("COMMUNITY_COMMENT", "부모 댓글 조회 실패: ${error.message}", error)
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
            Log.d("COMMUNITY_COMMENT", "대댓글 응답 [parentId=$parentId] - success:${response.success}, content수:${response.data?.content?.size}, hasNext:${response.data?.hasNext}")
            response.data?.content?.forEachIndexed { i, item ->
                Log.d("COMMUNITY_COMMENT", "  대댓글[$i] id=${item.id}, userName=${item.userName}, content=${item.content}")
            }
            if (!response.success || response.data == null) throw Exception(response.message)
            response.data.content.map { it.toDomain(parentId = parentId) }
        }.onFailure { error ->
            Log.e("COMMUNITY_COMMENT", "대댓글 조회 실패 [parentId=$parentId]: ${error.message}", error)
        }
    }

    override suspend fun createComment(
        boardId: String,
        content: String,
        parentId: String?
    ): Result<CreateCommentDataDto> {
        return runCatching {
            val request = CreateCommentRequest(boardId = boardId, parentId = parentId, content = content)
            Log.d("COMMUNITY_COMMENT", "========== POST /comment 요청 ==========")
            Log.d("COMMUNITY_COMMENT", "boardId  : $boardId")
            Log.d("COMMUNITY_COMMENT", "parentId : $parentId")
            Log.d("COMMUNITY_COMMENT", "content  : $content")
            val response = authCommunityApi.createComment(request)
            Log.d("COMMUNITY_COMMENT", "========== POST /comment 응답 ==========")
            Log.d("COMMUNITY_COMMENT", "success    : ${response.success}")
            Log.d("COMMUNITY_COMMENT", "message    : ${response.message}")
            Log.d("COMMUNITY_COMMENT", "commentId  : ${response.data?.commentId}")
            Log.d("COMMUNITY_COMMENT", "parentId   : ${response.data?.parentId}")
            Log.d("COMMUNITY_COMMENT", "writerName : ${response.data?.writerName}")
            Log.d("COMMUNITY_COMMENT", "createdAt  : ${response.data?.createdAt}")
            Log.d("COMMUNITY_COMMENT", "========================================")
            if (!response.success || response.data == null) throw Exception(response.message)
            response.data
        }.onFailure { error ->
            Log.e("COMMUNITY_COMMENT", "댓글 생성 실패: ${error.message}", error)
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
            val gson = Gson()
            val dtoJson = gson.toJson(CommunityUpdateRequest(boardId, title, content, keepImageUrls))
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
        return runCatching {
            val response = authCommunityApi.deleteBoard(boardId)
            if (response.success != true) throw Exception(response.message ?: "게시글 삭제 실패")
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

    override suspend fun deleteComment(commentId: String): Result<Unit> =
        runCatching {
            val response = authCommunityApi.deleteComment(DeleteCommentRequest(commentId))
            if (response.success != true) throw Exception(response.message ?: "댓글 삭제 실패")
        }

    override suspend fun updateComment(commentId: String, content: String): Result<Unit> =
        runCatching {
            val response = authCommunityApi.updateComment(UpdateCommentRequest(commentId, content))
            if (response.success != true) throw Exception(response.message ?: "댓글 수정 실패")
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
    userId = userId ?: "",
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