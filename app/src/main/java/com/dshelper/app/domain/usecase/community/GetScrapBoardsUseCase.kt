package com.dshelper.app.domain.usecase.community

import com.dshelper.app.domain.model.CommunityPost
import com.dshelper.app.domain.repository.CommunityRepository
import javax.inject.Inject

class GetScrapBoardsUseCase @Inject constructor(
    private val communityRepository: CommunityRepository
) {
    suspend operator fun invoke(
        page: Int = 0,
        size: Int = 10,
        sort: String = "desc",
        sortBy: String = "createdAt"
    ): Result<List<CommunityPost>> {
        return communityRepository.getScrapBoards(page, size, sort, sortBy)
    }
}
