package com.dshelper.app.presentation.mypage.helphistory

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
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
import com.dshelper.app.presentation.theme.TextPrimary
import com.dshelper.app.presentation.theme.TextSecondary
import com.dshelper.app.presentation.theme.TextTertiary

@Composable
fun HelpHistoryScreen(
    onNavigateBack: () -> Unit,
    viewModel: HelpHistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        DsTopBar(
            title = "도움 요청 내역",
            showBackButton = true,
            onBackClick = onNavigateBack
        )

        HelpHistoryTabRow(
            selectedTab = uiState.selectedTab,
            onTabSelected = { viewModel.onEvent(HelpHistoryEvent.OnTabSelected(it)) }
        )

        HorizontalDivider(color = Color(0xFFEEEEEE))

        HelpHistoryList(
            items = uiState.filteredItems,
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.onEvent(HelpHistoryEvent.OnRefresh) },
            onDetailClick = { viewModel.onEvent(HelpHistoryEvent.OnDetailClick(it)) },
            onCancelClick = { viewModel.onEvent(HelpHistoryEvent.OnCancelReservation(it)) }
        )
    }

    uiState.selectedItem?.let { item ->
        HelpDetailBottomSheet(
            item = item,
            onDismiss = { viewModel.onEvent(HelpHistoryEvent.OnDetailDismiss) },
            onCancel = { viewModel.onEvent(HelpHistoryEvent.OnCancelReservation(item.id)) }
        )
    }
}

@Composable
private fun HelpHistoryTabRow(
    selectedTab: HelpHistoryTab,
    onTabSelected: (HelpHistoryTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(Color.White)
    ) {
        HelpHistoryTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onTabSelected(tab) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = if (isSelected) TextPrimary else TextTertiary,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(Color.Black)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HelpHistoryList(
    items: List<HelpHistoryItem>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onDetailClick: (HelpHistoryItem) -> Unit,
    onCancelClick: (String) -> Unit
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
        ) {
            items(items, key = { it.id }) { item ->
                HelpHistoryItemCard(
                    item = item,
                    onDetailClick = { onDetailClick(item) },
                    onCancelClick = { onCancelClick(item.id) }
                )
                HorizontalDivider(color = Color(0xFFEEEEEE))
            }
        }
    }
}

@Composable
private fun HelpHistoryItemCard(
    item: HelpHistoryItem,
    onDetailClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        // 날짜 + 상태 뱃지
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = item.date,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            if (item.dayOfWeek.isNotEmpty()) {
                Text(
                    text = item.dayOfWeek,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextSecondary
                    )
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(item.type.badgeBackgroundColor)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = item.type.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = item.type.badgeTextColor,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 내용
        Text(
            text = item.content,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 시간
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = Color(0xFFAAAAAA)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "${item.startTime} ~ ${item.endTime}",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color(0xFFAAAAAA)
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 버튼 row
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onDetailClick,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFFDDDDDD)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Black
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "상세 보기",
                    style = MaterialTheme.typography.labelSmall
                )
            }
            if (item.type == HelpHistoryType.SCHEDULED) {
                TextButton(
                    onClick = onCancelClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.textButtonColors(
                        containerColor = Color(0xFFFFF0F0),
                        contentColor = Color(0xFFE53935)
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "예약 취소",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}
