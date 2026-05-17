package com.dshelper.app.domain.usecase.community

import com.dshelper.app.domain.model.CommunityPostDetail
import com.dshelper.app.domain.repository.CommunityRepository
import javax.inject.Inject

class GetBoardDetailUseCase @Inject constructor(
    private val communityRepository: CommunityRepository
) {
    suspend operator fun invoke(boardId: String): Result<CommunityPostDetail> {
        return communityRepository.getBoardDetail(boardId)
    }
}