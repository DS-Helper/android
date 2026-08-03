package com.dshelper.app.domain.model

data class Comment(
    val commentId: String,
    val parentId: String?,
    val content: String,
    val writerName: String,
    val userId: String,
    val createdAt: String
) {
    val isReply: Boolean get() = parentId != null
}
