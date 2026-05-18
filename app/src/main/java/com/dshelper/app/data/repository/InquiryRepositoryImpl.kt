package com.dshelper.app.data.repository

import android.content.Context
import android.net.Uri
import com.dshelper.app.data.api.InquiryApi
import com.dshelper.app.data.api.InquiryItemDto
import com.dshelper.app.domain.model.Inquiry
import com.dshelper.app.domain.repository.InquiryRepository
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InquiryRepositoryImpl @Inject constructor(
    private val inquiryApi: InquiryApi,
    @ApplicationContext private val context: Context
) : InquiryRepository {

    override suspend fun createInquiry(type: String, content: String, imageUri: Uri?): Result<Unit> {
        val dto = mapOf("type" to type, "content" to content)
        val dtoBody = Gson().toJson(dto).toRequestBody("application/json".toMediaTypeOrNull())
        val imageParts = mutableListOf<MultipartBody.Part>()
        imageUri?.let { uri ->
            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val bytes = stream.readBytes()
                val imageBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
                imageParts.add(MultipartBody.Part.createFormData("images", "inquiry_image.jpg", imageBody))
            }
        }
        return try {
            val response = inquiryApi.createInquiry(dtoBody, imageParts)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("문의 등록 실패 (${response.code()})"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getInquiries(): Result<List<Inquiry>> {
        return runCatching {
            val response = inquiryApi.getInquiries()
            response.inquiries?.map { it.toDomain() } ?: emptyList()
        }
    }

    override suspend fun getInquiryDetail(inquiryId: String): Result<String> {
        return runCatching {
            val response = inquiryApi.getInquiryDetail(inquiryId)
            response.reply?.content ?: throw Exception("답변 내용이 없습니다.")
        }
    }

    private fun InquiryItemDto.toDomain() = Inquiry(
        inquiryId = inquiryId ?: "",
        content = content ?: "",
        type = type ?: "",
        status = status ?: "답변대기",
        imageUrls = imageUrls ?: emptyList(),
        createdAt = createdAt ?: "",
        replyCreatedAt = replyCreatedAt
    )
}
