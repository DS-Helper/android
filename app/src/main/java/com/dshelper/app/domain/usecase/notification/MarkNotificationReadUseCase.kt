package com.dshelper.app.domain.usecase.notification

import com.dshelper.app.domain.repository.NotificationRepository
import javax.inject.Inject

class MarkNotificationReadUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {
    suspend operator fun invoke(notificationId: String): Result<Unit> =
        notificationRepository.markNotificationRead(notificationId)
}
