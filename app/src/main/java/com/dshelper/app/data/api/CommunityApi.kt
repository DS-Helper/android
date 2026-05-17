package com.dshelper.app.data.api

import com.dshelper.app.data.api.dto.CommentsResponse
import com.dshelper.app.data.api.dto.CreateCommentRequest
import com.dshelper.app.data.api.dto.CreateCommentResponse
import com.dshelper.app.data.api.dto.CommunityDetailResponse
import com.dshelper.app.data.api.dto.CommunityListResponse
import com.dshelper.app.data.api.dto.CommunityWriteResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

data class LikeCountResponse(val success: Boolean, val data: Int)
data class ToggleLikeResponse(val success: Boolean, val data: Boolean)
data class ScrapCountResponse(val success: Boolean, val data: Int)
data class ToggleScrapResponse(val success: Boolean, val data: Boolean)

// 인증 불필요 (게시글 조회, 댓글 목록)
interface PublicCommunityApi {
    @GET("boards")
    suspend fun getBoards(
        @Query("category") category: String = "전체",
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10,
        @Query("sort") sort: String = "desc",
        @Query("sortBy") sortBy: String = "createdAt",
        @Query("keyword") keyword: String? = null
    ): CommunityListResponse

    @GET("comments/{boardId}/comments")
    suspend fun getComments(
        @Path("boardId") boardId: String,
        @Query("cursor-time") cursorTime: String? = null,
        @Query("cursor-id") cursorId: String? = null,
        @Query("size") size: Int = 20
    ): CommentsResponse

    @GET("comments/{parentId}/children")
    suspend fun getChildComments(
        @Path("parentId") parentId: String,
        @Query("cursor-time") cursorTime: String? = null,
        @Query("cursor-id") cursorId: String? = null,
        @Query("size") size: Int = 20
    ): CommentsResponse

}

// 인증 필요 (게시글 작성, 댓글 작성, 좋아요)
interface AuthCommunityApi {
    @GET("board/{boardId}")
    suspend fun getBoardDetail(
        @Path("boardId") boardId: String
    ): CommunityDetailResponse

    @GET("{boardId}/like/count")
    suspend fun getLikeCount(
        @Path("boardId") boardId: String
    ): LikeCountResponse

    @Multipart
    @POST("boards")
    suspend fun writeBoard(
        @Part("dto") dto: RequestBody,
        @Part images: List<MultipartBody.Part>
    ): CommunityWriteResponse

    @POST("comment")
    suspend fun createComment(
        @Body request: CreateCommentRequest
    ): CreateCommentResponse

    @POST("board/{boardId}/like")
    suspend fun toggleLike(
        @Path("boardId") boardId: String
    ): ToggleLikeResponse

    @POST("board/{boardId}/scrap")
    suspend fun toggleScrap(
        @Path("boardId") boardId: String
    ): ToggleScrapResponse

    @GET("{boardId}/scrap/count")
    suspend fun getScrapCount(
        @Path("boardId") boardId: String
    ): ScrapCountResponse

    @GET("boards/scrap")
    suspend fun getScrapBoards(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10,
        @Query("sort") sort: String = "desc",
        @Query("sortBy") sortBy: String = "createdAt"
    ): CommunityListResponse

    @Multipart
    @PATCH("boards")
    suspend fun updateBoard(
        @Part("dto") dto: RequestBody,
        @Part images: List<MultipartBody.Part>
    ): CommunityWriteResponse

    @DELETE("board/{boardId}")
    suspend fun deleteBoard(
        @Path("boardId") boardId: String
    ): CommonResponse

    @HTTP(method = "DELETE", path = "comment", hasBody = true)
    suspend fun deleteComment(
        @Body request: DeleteCommentRequest
    ): CommonResponse

    @PATCH("comment")
    suspend fun updateComment(
        @Body request: UpdateCommentRequest
    ): CommonResponse
}

data class DeleteCommentRequest(val commentId: String)
data class UpdateCommentRequest(val commentId: String, val content: String)
data class CommonResponse(val success: Boolean, val message: String?)
