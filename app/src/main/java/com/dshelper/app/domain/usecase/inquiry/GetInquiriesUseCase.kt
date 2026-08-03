package com.dshelper.app.domain.usecase.inquiry

import com.dshelper.app.domain.model.Inquiry
import com.dshelper.app.domain.repository.InquiryRepository
import javax.inject.Inject

class GetInquiriesUseCase @Inject constructor(
    private val inquiryRepository: InquiryRepository
) {
    suspend operator fun invoke(): Result<List<Inquiry>> =
        inquiryRepository.getInquiries()
}
