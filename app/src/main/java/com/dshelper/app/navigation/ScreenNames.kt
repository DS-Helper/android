package com.dshelper.app.navigation

fun String.toScreenName(): String {
    val base = substringBefore("/") // 파라미터 경로 제거 (예: "post/{postId}" → "post")
    return when (base) {
        "home" -> "홈"
        "post" -> "활동"
        "community" -> "소통"
        "community_detail" -> "소통 상세"
        "community_write" -> "소통 글쓰기"
        "my_page" -> "마이"
        "login" -> "로그인"
        "profile" -> "프로필"
        "edit_name" -> "이름 수정"
        "help_notice" -> "도움 요청 안내"
        "help_form" -> "도움 요청 폼"
        "help_complete" -> "도움 요청 완료"
        "help_history" -> "도움 요청 내역"
        "inquiry" -> "고객 문의"
        "delete_account" -> "계정 삭제"
        "like" -> "스크랩"
        else -> base
    }
}
