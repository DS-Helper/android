package com.dshelper.app.domain.usecase.community

import android.net.Uri
import com.dshelper.app.domain.repository.CommunityRepository
import javax.inject.Inject

class UpdateBoardUseCase @Inject constructor(
    private val communityRepository: CommunityRepository
) {
    suspend operator fun invoke(
        boardId: String,
        title: String,
        content: String,
        keepImageUrls: List<String> = emptyList(),
        images: List<Uri> = emptyList()
    ): Result<Unit> {
        return communityRepository.updateBoard(boardId, title, content, keepImageUrls, images)
    }
}
