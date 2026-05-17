package com.dshelper.app.domain.usecase.notification

import com.dshelper.app.domain.repository.NotificationRepository
import javax.inject.Inject

class RegisterPushTokenUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {
    suspend operator fun invoke(token: String): Result<Unit> =
        notificationRepository.registerPushToken(token)
}
