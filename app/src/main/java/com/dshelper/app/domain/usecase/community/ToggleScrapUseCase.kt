package com.dshelper.app.domain.usecase.community

import com.dshelper.app.domain.repository.CommunityRepository
import javax.inject.Inject

class ToggleScrapUseCase @Inject constructor(
    private val communityRepository: CommunityRepository
) {
    suspend operator fun invoke(boardId: String): Result<Boolean> =
        communityRepository.toggleScrap(boardId)
}
