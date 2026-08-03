package com.dshelper.app.domain.usecase.community

import android.net.Uri
import com.dshelper.app.domain.repository.CommunityRepository
import javax.inject.Inject

class WriteBoardUseCase @Inject constructor(
    private val communityRepository: CommunityRepository
) {
    suspend operator fun invoke(
        category: String,
        title: String,
        content: String,
        images: List<Uri> = emptyList()
    ): Result<Unit> {
        return communityRepository.writeBoard(category, title, content, images)
    }
}