package com.dshelper.app.data.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class RegisterPushTokenRequest(
    val platform: String,
    val deviceType: String,
    val token: String
)

data class RegisterPushTokenResponse(
    val success: Boolean,
    val data: PushTokenData?
)

data class PushTokenData(
    val pushTokenId: String?,
    val platform: String?,
    val deviceType: String?,
    val isActive: Boolean?,
    val lastSeenAt: String?
)

data class NotificationsResponse(
    val success: Boolean,
    val data: NotificationsData?
)

data class NotificationsData(
    val content: List<NotificationDto>?,
    val cursorTime: String?,
    val cursorId: String?,
    val hasNext: Boolean?
)

data class NotificationDto(
    val notificationId: String?,
    val title: String?,
    val message: String?,
    val type: String?,
    val isRead: Boolean?,
    val createdAt: String?
)

data class MarkReadResponse(
    val success: Boolean,
    val data: String?
)

data class UnreadCountResponse(
    val success: Boolean,
    val data: UnreadCountData?
)

data class UnreadCountData(
    val unreadCount: Int?
)

interface NotificationApi {
    @POST("notification-tokens")
    suspend fun registerPushToken(
        @Body request: RegisterPushTokenRequest
    ): RegisterPushTokenResponse

    @GET("notifications")
    suspend fun getNotifications(
        @Query("cursor-time") cursorTime: String? = null,
        @Query("cursor-id") cursorId: String? = null,
        @Query("size") size: Int = 20
    ): NotificationsResponse

    @PATCH("notifications/{notificationId}/read")
    suspend fun markNotificationRead(
        @Path("notificationId") notificationId: String
    ): MarkReadResponse

    @PATCH("notification/read-all")
    suspend fun markAllNotificationsRead(): MarkReadResponse

    @GET("notifications/unread-count")
    suspend fun getUnreadCount(): UnreadCountResponse
}
