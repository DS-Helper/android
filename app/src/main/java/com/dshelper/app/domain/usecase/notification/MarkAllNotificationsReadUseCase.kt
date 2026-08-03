package com.dshelper.app.domain.usecase.notification

import com.dshelper.app.domain.repository.NotificationRepository
import javax.inject.Inject

class MarkAllNotificationsReadUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {
    suspend operator fun invoke(): Result<Unit> =
        notificationRepository.markAllNotificationsRead()
}
