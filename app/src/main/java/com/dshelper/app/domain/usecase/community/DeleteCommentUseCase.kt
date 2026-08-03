package com.dshelper.app.domain.usecase.community

import com.dshelper.app.domain.repository.CommunityRepository
import javax.inject.Inject

class DeleteCommentUseCase @Inject constructor(
    private val communityRepository: CommunityRepository
) {
    suspend operator fun invoke(commentId: String): Result<Unit> =
        communityRepository.deleteComment(commentId)
}
