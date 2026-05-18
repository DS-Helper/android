package com.dshelper.app.domain.model

data class Inquiry(
    val inquiryId: String,
    val content: String,
    val type: String,
    val status: String,
    val imageUrls: List<String>,
    val createdAt: String,
    val replyCreatedAt: String?
) {
    val isAnswered: Boolean get() = status.replace(" ", "") != "답변대기"
}
