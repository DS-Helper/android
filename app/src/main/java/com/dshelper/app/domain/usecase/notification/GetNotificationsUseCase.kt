package com.dshelper.app.domain.usecase.notification

import com.dshelper.app.domain.model.AppNotification
import com.dshelper.app.domain.repository.NotificationRepository
import javax.inject.Inject

class GetNotificationsUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {
    suspend operator fun invoke(
        cursorTime: String? = null,
        cursorId: String? = null,
        size: Int = 20
    ): Result<List<AppNotification>> =
        notificationRepository.getNotifications(cursorTime, cursorId, size)
}
