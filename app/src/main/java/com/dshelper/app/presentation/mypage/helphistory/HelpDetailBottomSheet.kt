package com.dshelper.app.presentation.mypage.helphistory

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpDetailBottomSheet(
    item: HelpHistoryItem,
    onDismiss: () -> Unit,
    onCancel: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // 상태 헤더
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(item.type.badgeBackgroundColor)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Text(
                    text = item.type.label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = item.type.badgeTextColor,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "닫기",
                    tint = item.type.badgeTextColor,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(26.dp)
                        .clickable { onDismiss() }
                )
            }

            // 스크롤 콘텐츠
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp, bottom = 32.dp)
            ) {
                // 날짜 및 시간
                SectionLabel("날짜 및 시간")
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = Color(0xFF42A5F5)
                    )
                    Text(
                        text = "${formatDetailDate(item.visitDateRaw)} ${formatShortTime(item.startTimeRaw)} ~ ${formatShortTime(item.endTimeRaw)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = Color(0xFFEF5350)
                    )
                    Text(
                        text = item.address,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = Color(0xFFEEEEEE))
                Spacer(modifier = Modifier.height(20.dp))

                // 신청자 정보
                SectionLabel("신청자 정보")
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "이름 : ${item.name}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "연락처 : ${item.phone}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = Color(0xFFEEEEEE))
                Spacer(modifier = Modifier.height(20.dp))

                // 도움 요청 내용
                SectionLabel("도움 요청 내용")
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = item.content,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = Color(0xFFEEEEEE))
                Spacer(modifier = Modifier.height(20.dp))

                // 도움 받는 사람의 성별 / 수
                SectionLabel("도움 받는 사람의 성별 / 수")
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "${item.gender} / ${item.helpCount}",
                    style = MaterialTheme.typography.bodyMedium
                )

                // 특이사항
                if (item.specialNote.isNotBlank()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    Spacer(modifier = Modifier.height(20.dp))

                    SectionLabel("특이사항")
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = item.specialNote,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // 예약 취소 버튼 (예정 타입만)
                if (item.type == HelpHistoryType.SCHEDULED) {
                    Spacer(modifier = Modifier.height(28.dp))
                    Button(
                        onClick = onCancel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFF0F0),
                            contentColor = Color(0xFFE53935)
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text = "예약 취소",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}

private fun formatDetailDate(dateStr: String): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.KOREAN)
        val date = sdf.parse(dateStr) ?: return dateStr
        val dayOfWeek = SimpleDateFormat("E", Locale.KOREAN).format(date)
        val formatted = SimpleDateFormat("yyyy.MM.dd", Locale.KOREAN).format(date)
        "$formatted ($dayOfWeek)"
    } catch (e: Exception) {
        dateStr
    }
}

private fun formatShortTime(timeStr: String): String {
    return try {
        timeStr.substring(0, 5)
    } catch (e: Exception) {
        timeStr
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(
            color = Color(0xFFAAAAAA),
            fontWeight = FontWeight.Medium
        )
    )
}
