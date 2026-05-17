package com.dshelper.app.domain.model

data class AppNotification(
    val notificationId: String,
    val title: String,
    val message: String,
    val type: String,
    val isRead: Boolean,
    val createdAt: String
)
