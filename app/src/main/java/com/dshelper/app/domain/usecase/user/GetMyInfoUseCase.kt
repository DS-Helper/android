package com.dshelper.app.domain.usecase.user

import com.dshelper.app.domain.model.UserInfo
import com.dshelper.app.domain.repository.UserRepository
import javax.inject.Inject

class GetMyInfoUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): Result<UserInfo> {
        return userRepository.getMyInfo()
    }
}
