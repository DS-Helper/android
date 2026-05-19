package com.dshelper.app.presentation.mypage.like

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dshelper.app.presentation.common.DsCommunityItem
import com.dshelper.app.presentation.common.DsTopBar
import com.dshelper.app.presentation.common.showSnackbarNow

@Composable
fun LikeScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    viewModel: LikeViewModel = hiltViewModel()
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LikeContract.UiEffect.NavigateToDetail -> onNavigateToDetail(effect.id)
                is LikeContract.UiEffect.ShowSnackbar -> snackbarHostState.showSnackbarNow(effect.message)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        DsTopBar(
            title = "스크랩",  // ✅ 탑바만 스크랩 유지
            showBackButton = true,
            onBackClick = onNavigateBack
        )

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.posts.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "스크랩한 게시글이 없어요.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFFAAAAAA)
                    )
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(
                    items = uiState.posts,
                    key = { post -> post.id }
                ) { post ->
                    DsCommunityItem(
                        title = post.title,
                        content = post.content,
                        likeCount = post.likeCount,
                        commentCount = post.commentCount,
                        imageUrl = post.imageUrl,
                        onClick = { viewModel.onEvent(LikeContract.UiEvent.OnPostClick(post.id)) }
                    )
                    HorizontalDivider(color = Color(0xFFF2F2F2))
                }
            }
        }
    }
}
