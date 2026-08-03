package com.dshelper.app.data.repository

import com.dshelper.app.data.api.NotificationApi
import com.dshelper.app.data.api.NotificationDto
import com.dshelper.app.data.api.RegisterPushTokenRequest
import com.dshelper.app.domain.model.AppNotification
import com.dshelper.app.domain.repository.NotificationRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val notificationApi: NotificationApi
) : NotificationRepository {

    override suspend fun registerPushToken(token: String): Result<Unit> {
        return runCatching {
            val response = notificationApi.registerPushToken(
                RegisterPushTokenRequest(
                    platform = "ANDROID",
                    deviceType = "ANDROID",
                    token = token
                )
            )
            if (!response.success) throw Exception("푸시 토큰 등록 실패")
        }
    }

    override suspend fun getNotifications(
        cursorTime: String?,
        cursorId: String?,
        size: Int
    ): Result<List<AppNotification>> {
        return runCatching {
            val response = notificationApi.getNotifications(cursorTime, cursorId, size)
            response.data?.content?.map { it.toDomain() } ?: emptyList()
        }
    }

    override suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        return runCatching {
            notificationApi.markNotificationRead(notificationId)
        }.map { }
    }

    override suspend fun markAllNotificationsRead(): Result<Unit> {
        return runCatching {
            notificationApi.markAllNotificationsRead()
        }.map { }
    }

    override suspend fun getUnreadCount(): Result<Int> {
        return runCatching {
            val response = notificationApi.getUnreadCount()
            response.data?.unreadCount ?: 0
        }
    }

    private fun NotificationDto.toDomain() = AppNotification(
        notificationId = notificationId ?: "",
        title = title ?: "",
        message = message ?: "",
        type = type ?: "",
        isRead = isRead ?: false,
        createdAt = createdAt ?: ""
    )
}
