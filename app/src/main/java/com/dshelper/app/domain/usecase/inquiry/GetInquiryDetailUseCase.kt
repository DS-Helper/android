package com.dshelper.app.domain.usecase.inquiry

import com.dshelper.app.domain.repository.InquiryRepository
import javax.inject.Inject

class GetInquiryDetailUseCase @Inject constructor(
    private val inquiryRepository: InquiryRepository
) {
    suspend operator fun invoke(inquiryId: String): Result<String> {
        return inquiryRepository.getInquiryDetail(inquiryId)
    }
}
