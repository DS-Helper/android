package com.dshelper.app.presentation.mypage

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.dshelper.app.presentation.theme.Gray20

@Composable
fun MyPageScreen(
    isLoggedIn: Boolean,
    onLogoutClick: () -> Unit,
    onLoginClick: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToHelpHistory: () -> Unit,
    onNavigateToInquiry: () -> Unit,
    onNavigateToScrap: () -> Unit,
    onNavigateToDeleteAccount: () -> Unit,
    viewModel: MyPageViewModel = hiltViewModel()
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) viewModel.onEvent(MyPageContract.UiEvent.OnLoginStateChanged)
        else viewModel.onEvent(MyPageContract.UiEvent.OnLoggedOut)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            Log.d("MYPAGE", "effect 받음: $effect")
            when (effect) {
                MyPageContract.UiEffect.NavigateToProfile -> onNavigateToProfile()
                MyPageContract.UiEffect.NavigateToHelpHistory -> {
                    Log.d("MYPAGE", "NavigateToHelpHistory: $effect")
                    onNavigateToHelpHistory()
                }
                MyPageContract.UiEffect.NavigateToInquiry -> onNavigateToInquiry()
                MyPageContract.UiEffect.Logout -> onLogoutClick()
                MyPageContract.UiEffect.NavigateToScrap -> onNavigateToScrap()
                MyPageContract.UiEffect.NavigateToDeleteAccount -> onNavigateToDeleteAccount()
                is MyPageContract.UiEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
                else -> {}
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Gray20)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // 프로필 섹션
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0)),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.userInfo?.profileImageUrl?.isNotEmpty() == true) {
                    AsyncImage(
                        model = uiState.userInfo?.profileImageUrl,
                        contentDescription = "프로필",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "프로필",
                        tint = Color(0xFFAAAAAA),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = if (isLoggedIn) uiState.userInfo?.name ?: "" else "로그인이 필요해요",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.clickable {
                        if (isLoggedIn) onNavigateToProfile()
                        else onLoginClick()
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isLoggedIn) "프로필 보기" else "로그인하기",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFAAAAAA)
                        )
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Color(0xFFAAAAAA),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 메뉴 섹션
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
        ) {
            MyPageMenuItem(
                title = "도움 요청 내역",
                onClick = { onNavigateToHelpHistory() }
            )
            MyPageDivider()
            MyPageMenuItem(
                title = "고객 문의",
                onClick = { viewModel.onEvent(MyPageContract.UiEvent.OnInquiryClick) }
            )
            MyPageDivider()
            MyPageMenuItem(
                title = "스크랩",
                onClick = { viewModel.onEvent(MyPageContract.UiEvent.OnScrapClick) }
            )
            MyPageDivider()
            MyPageMenuItem(
                title = "로그아웃",
                onClick = { viewModel.onEvent(MyPageContract.UiEvent.OnLogoutClick) }
            )
            MyPageDivider()
            MyPageMenuItem(
                title = "계정 삭제",
                onClick = { viewModel.onEvent(MyPageContract.UiEvent.OnDeleteAccountClick) }
            )
        }
    }
}

@Composable
private fun MyPageMenuItem(
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color(0xFFAAAAAA),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun MyPageDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = Color(0xFFF2F2F2)
    )
}
