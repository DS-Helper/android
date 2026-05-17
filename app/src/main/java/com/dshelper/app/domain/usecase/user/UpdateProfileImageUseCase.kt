package com.dshelper.app.domain.usecase.user

import android.net.Uri
import com.dshelper.app.domain.model.UserInfo
import com.dshelper.app.domain.repository.UserRepository
import javax.inject.Inject

class UpdateProfileImageUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(uri: Uri, currentInfo: UserInfo): Result<UserInfo> {
        return userRepository.updateProfileImage(uri, currentInfo)
    }
}
