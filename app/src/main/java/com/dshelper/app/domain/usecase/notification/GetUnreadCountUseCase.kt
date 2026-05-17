package com.dshelper.app.domain.usecase.notification

import com.dshelper.app.domain.repository.NotificationRepository
import javax.inject.Inject

class GetUnreadCountUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {
    suspend operator fun invoke(): Result<Int> =
        notificationRepository.getUnreadCount()
}
