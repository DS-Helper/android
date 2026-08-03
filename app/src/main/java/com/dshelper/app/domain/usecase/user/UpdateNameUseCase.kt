package com.dshelper.app.domain.usecase.user

import com.dshelper.app.domain.model.UserInfo
import com.dshelper.app.domain.repository.UserRepository
import javax.inject.Inject

class UpdateNameUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        currentInfo: UserInfo,
        newName: String
    ): Result<UserInfo> {
        return userRepository.updateUserInfo(
            name = newName,
            email = currentInfo.email,
            birthyear = currentInfo.birthYear,
            gender = currentInfo.gender,
            phoneNumber = currentInfo.phoneNumber,
            removeProfileImage = false
        )
    }
}
