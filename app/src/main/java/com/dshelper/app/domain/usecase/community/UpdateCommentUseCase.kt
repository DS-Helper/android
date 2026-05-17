package com.dshelper.app.domain.usecase.community

import com.dshelper.app.domain.repository.CommunityRepository
import javax.inject.Inject

class UpdateCommentUseCase @Inject constructor(
    private val communityRepository: CommunityRepository
) {
    suspend operator fun invoke(commentId: String, content: String): Result<Unit> =
        communityRepository.updateComment(commentId, content)
}
