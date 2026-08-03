package com.dshelper.app.data.api

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

data class InquiryResponse(
    val success: Boolean,
    val message: String?
)

data class InquiryListResponse(
    val inquiries: List<InquiryItemDto>?,
    val page: InquiryPageDto?
)

data class InquiryItemDto(
    val inquiryId: String?,
    val content: String?,
    val type: String?,
    val status: String?,
    val imageUrls: List<String>?,
    val createdAt: String?,
    val replyCreatedAt: String?
)

data class InquiryDetailResponse(
    val inquiryId: String?,
    val content: String?,
    val type: String?,
    val status: String?,
    val reply: InquiryReplyDto?
)

data class InquiryReplyDto(
    val replyId: String?,
    val content: String?
)

data class InquiryPageDto(
    val page: Int?,
    val size: Int?,
    val totalElements: Int?,
    val hasNext: Boolean?,
    val hasPrevious: Boolean?
)

interface InquiryApi {
    @Multipart
    @POST("inquires")
    suspend fun createInquiry(
        @Part("dto") dto: RequestBody,
        @Part images: List<MultipartBody.Part>
    ): Response<Unit>

    @GET("inquires/{inquiryId}")
    suspend fun getInquiryDetail(
        @Path("inquiryId") inquiryId: String
    ): InquiryDetailResponse

    @GET("inquires/all")
    suspend fun getInquiries(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
        @Query("sort") sort: String = "desc",
        @Query("sortBy") sortBy: String = "createdAt"
    ): InquiryListResponse
}
