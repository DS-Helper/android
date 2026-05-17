package com.dshelper.app.domain.usecase.user

import com.dshelper.app.domain.model.UserInfo
import com.dshelper.app.domain.repository.UserRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class ObserveUserInfoUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(): StateFlow<UserInfo?> = userRepository.observeUserInfo()
}
