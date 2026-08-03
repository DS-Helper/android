package com.dshelper.app.domain.usecase.community

import com.dshelper.app.domain.model.CommunityPost
import com.dshelper.app.domain.repository.CommunityRepository
import javax.inject.Inject

class GetBoardsUseCase @Inject constructor(
    private val communityRepository: CommunityRepository
) {
    suspend operator fun invoke(
        category: String = "전체",
        page: Int = 0,
        size: Int = 10,
        sort: String = "desc",
        sortBy: String = "createdAt",
        keyword: String? = null
    ): Result<List<CommunityPost>> {
        return communityRepository.getBoards(category, page, size, sort, sortBy, keyword)
    }
}