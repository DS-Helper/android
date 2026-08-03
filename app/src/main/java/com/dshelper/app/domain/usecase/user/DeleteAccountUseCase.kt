package com.dshelper.app.domain.usecase.user

import com.dshelper.app.domain.repository.UserRepository
import javax.inject.Inject

class DeleteAccountUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): Result<Unit> = userRepository.deleteAccount()
}
