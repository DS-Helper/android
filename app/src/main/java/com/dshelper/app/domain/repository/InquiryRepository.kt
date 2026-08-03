package com.dshelper.app.domain.repository

import android.net.Uri
import com.dshelper.app.domain.model.Inquiry

interface InquiryRepository {
    suspend fun createInquiry(type: String, content: String, imageUri: Uri?): Result<Unit>
    suspend fun getInquiries(): Result<List<Inquiry>>
    suspend fun getInquiryDetail(inquiryId: String): Result<String>
}
