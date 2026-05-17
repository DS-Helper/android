package com.dshelper.app.domain.usecase.inquiry

import android.net.Uri
import com.dshelper.app.domain.repository.InquiryRepository
import javax.inject.Inject

class CreateInquiryUseCase @Inject constructor(
    private val inquiryRepository: InquiryRepository
) {
    suspend operator fun invoke(type: String, content: String, imageUri: Uri?): Result<Unit> =
        inquiryRepository.createInquiry(type, content, imageUri)
}
