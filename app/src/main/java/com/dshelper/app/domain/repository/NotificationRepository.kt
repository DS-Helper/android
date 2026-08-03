package com.dshelper.app.domain.repository

import com.dshelper.app.domain.model.AppNotification

interface NotificationRepository {
    suspend fun registerPushToken(token: String): Result<Unit>
    suspend fun getNotifications(
        cursorTime: String? = null,
        cursorId: String? = null,
        size: Int = 20
    ): Result<List<AppNotification>>
    suspend fun markNotificationRead(notificationId: String): Result<Unit>
    suspend fun markAllNotificationsRead(): Result<Unit>
    suspend fun getUnreadCount(): Result<Int>
}
