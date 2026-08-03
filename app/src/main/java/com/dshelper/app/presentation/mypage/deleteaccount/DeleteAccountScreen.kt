package com.dshelper.app.presentation.mypage.deleteaccount

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dshelper.app.presentation.common.DsTopBar

private val deleteConsequences = listOf(
    "디에스헬퍼 계정 정보",
    "프로필 정보",
    "SNS 로그인 연동 정보",
    "도움 요청 내역에 포함된 정보",
    "고객문의 내역에 포함된 정보",
    "소통방 활동 정보 중 계정에 연결된 정보",
    "알림 수신 이력 및 계정에 연결된 알림 정보"
)

@Composable
fun DeleteAccountScreen(
    onNavigateBack: () -> Unit,
    onDeleteSuccess: () -> Unit,
    viewModel: DeleteAccountViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DeleteAccountEffect.DeleteSuccess -> onDeleteSuccess()
                is DeleteAccountEffect.ShowError -> { /* 스낵바 표시 생략 — 필요 시 추가 */ }
            }
        }
    }

    if (uiState.showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onDismissDialog() },
            containerColor = Color.White,
            title = {
                Text(
                    text = "정말로 삭제하시겠습니까?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = "삭제된 계정은 복구할 수 없습니다.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF666666))
                )
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onDismissDialog() }) {
                    Text(
                        text = "취소",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF666666))
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.onConfirmDelete() }) {
                    Text(
                        text = "삭제",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFFFF3B30),
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            DsTopBar(
                title = "계정 삭제",
                showBackButton = true,
                onBackClick = onNavigateBack
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 88.dp)
            ) {
                // 경고 헤더
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF3F3))
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "계정 삭제 전 꼭 확인해주세요",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF3B30)
                        )
                    )
                    Text(
                        text = "계정을 삭제하면 모든 정보가 영구 삭제되며\n복구할 수 없습니다.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF666666),
                            lineHeight = 20.sp
                        )
                    )
                }

                HorizontalDivider(color = Color(0xFFF2F2F2))

                // 삭제되는 항목 목록
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "삭제되는 정보",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    deleteConsequences.forEach { text ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFFEEEE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color(0xFFFF3B30),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF444444),
                                    lineHeight = 20.sp
                                )
                            )
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFFF2F2F2))

                // 동의 체크박스
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.onAgreementToggle() }
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (uiState.isAgreed) Color(0xFFFF3B30) else Color.White)
                            .border(
                                width = 1.5.dp,
                                color = if (uiState.isAgreed) Color(0xFFFF3B30) else Color(0xFFCCCCCC),
                                shape = RoundedCornerShape(4.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.isAgreed) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = "안내 사항을 모두 확인하였으며, 계정 삭제에 동의합니다.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (uiState.isAgreed) Color(0xFF333333) else Color(0xFF888888),
                            lineHeight = 20.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // 하단 고정 버튼
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color.White)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (uiState.isAgreed && !uiState.isDeleting) Color(0xFFFF3B30)
                            else Color(0xFFE0E0E0)
                        )
                        .clickable(enabled = uiState.isAgreed && !uiState.isDeleting) {
                            viewModel.onDeleteClick()
                        }
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = "계정 삭제",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = if (uiState.isAgreed) Color.White else Color(0xFFAAAAAA)
                            )
                        )
                    }
                }
            }
        }
    }
}
