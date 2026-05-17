package com.dshelper.app.domain.usecase.community

import com.dshelper.app.data.api.dto.CreateCommentDataDto
import com.dshelper.app.domain.repository.CommunityRepository
import javax.inject.Inject

class CreateCommentUseCase @Inject constructor(
    private val communityRepository: CommunityRepository
) {
    suspend operator fun invoke(
        boardId: String,
        content: String,
        parentId: String? = null
    ): Result<CreateCommentDataDto> {
        return communityRepository.createComment(boardId, content, parentId)
    }
}
