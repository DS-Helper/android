package com.dshelper.app.domain.usecase.community

import com.dshelper.app.domain.model.Comment
import com.dshelper.app.domain.repository.CommunityRepository
import javax.inject.Inject

class GetChildCommentsUseCase @Inject constructor(
    private val communityRepository: CommunityRepository
) {
    suspend operator fun invoke(
        parentId: String,
        cursorTime: String? = null,
        cursorId: String? = null,
        size: Int = 20
    ): Result<List<Comment>> {
        return communityRepository.getChildComments(parentId, cursorTime, cursorId, size)
    }
}
