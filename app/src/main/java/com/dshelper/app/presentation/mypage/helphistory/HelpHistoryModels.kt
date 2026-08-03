package com.dshelper.app.presentation.mypage.helphistory

import androidx.compose.ui.graphics.Color
import com.dshelper.app.presentation.theme.BgNeutralSoft
import com.dshelper.app.presentation.theme.Gray60
import com.dshelper.app.presentation.theme.TextTertiary
import com.dshelper.app.presentation.theme.White

enum class HelpHistoryTab(val label: String, val statusParam: String) {
    ALL("전체", "all"),
    SCHEDULED("예정", "scheduled"),
    COMPLETED("완료", "completed"),
    CANCELLED("취소", "cancelled")
}

data class HelpHistoryItem(
    val id: String,
    val date: String,
    val dayOfWeek: String = "",
    val content: String,
    val startTime: String,
    val endTime: String,
    val type: HelpHistoryType,
    val address: String = "",
    val name: String = "",
    val phone: String = "",
    val gender: String = "",
    val helpCount: Int = 1,
    val specialNote: String = "",
    val visitDateRaw: String = "",
    val startTimeRaw: String = "",
    val endTimeRaw: String = ""
)

enum class HelpHistoryType(
    val label: String,
    val badgeBackgroundColor: Color,
    val badgeTextColor: Color
) {
    SCHEDULED(
        label = "예정",
        badgeBackgroundColor = Color(0xFF00C853),
        badgeTextColor = White
    ),
    COMPLETED(
        label = "완료",
        badgeBackgroundColor = Gray60,
        badgeTextColor = White
    ),
    CANCELLED(
        label = "취소",
        badgeBackgroundColor = BgNeutralSoft,
        badgeTextColor = TextTertiary
    )
}