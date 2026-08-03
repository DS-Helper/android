package com.dshelper.app.presentation.community.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.dshelper.app.R
import com.dshelper.app.domain.model.Comment
import com.dshelper.app.presentation.common.DsSnackbarHost
import com.dshelper.app.presentation.common.showSnackbarNow
import com.dshelper.app.presentation.common.DsTopBar
import com.dshelper.app.presentation.community.detail.CommunityDetailViewModel
import com.dshelper.app.presentation.theme.Gray40
import com.dshelper.app.presentation.theme.Gray50

@Composable
fun CommunityDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (String) -> Unit = {},
    isLoggedIn: Boolean = false,
    onNavigateToLogin: () -> Unit = {},
    viewModel: CommunityDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var commentText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.sideEffect.collect { effect ->
            when (effect) {
                is CommunityDetailSideEffect.NavigateBack -> onNavigateBack()
                is CommunityDetailSideEffect.NavigateToLogin -> onNavigateToLogin()
                is CommunityDetailSideEffect.ShowSnackbar -> snackbarHostState.showSnackbarNow(effect.message)
                is CommunityDetailSideEffect.CommentSubmitted -> commentText = ""
                is CommunityDetailSideEffect.NavigateToEdit -> onNavigateToEdit(effect.boardId)
                is CommunityDetailSideEffect.SharePost -> {
                    val shareText = "${effect.title}\n\n${effect.content}"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, effect.title))
                }
            }
        }
    }

    Scaffold(
        containerColor = Color.White,
        snackbarHost = { DsSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            DsTopBar(
                title = "소통",
                showBackButton = true,
                onBackClick = { onNavigateBack() }
            )
        },
        bottomBar = {
            CommentInputBar(
                text = commentText,
                onTextChange = { commentText = it },
                isSubmitting = uiState.isSubmittingComment,
                replyToCommentId = uiState.replyToCommentId,
                onCancelReply = { viewModel.onEvent(CommunityDetailEvent.OnCancelReply) },
                onSend = {
                    if (isLoggedIn) {
                        viewModel.onEvent(CommunityDetailEvent.OnCommentSubmit(commentText))
                    } else {
                        onNavigateToLogin()
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            uiState.post?.let { post ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                        .padding(paddingValues)
                ) {
                    // 게시글 헤더
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            // 제목
                            Text(
                                text = post.title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // 작성자 정보 + 공유/더보기
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // 프로필 이미지
                                    AsyncImage(
                                        model = post.writerProfileImageUrl,
                                        contentDescription = "프로필",
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop,
                                        error = painterResource(android.R.drawable.ic_menu_report_image)
                                    )
                                    Text(
                                        text = post.writerName,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = Color.Black
                                        )
                                    )
                                    Text(
                                        text = "· ${formatCommunityDate(post.createdAt)}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = Gray50
                                        )
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "공유",
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable {
                                                viewModel.onEvent(CommunityDetailEvent.OnShareClick)
                                            },
                                        tint = Color(0xFFAAAAAA)
                                    )
                                    PostMoreMenu(
                                        isMyPost = post.writerName == uiState.currentUserName,
                                        onEditClick = {
                                            viewModel.onEvent(CommunityDetailEvent.OnEditPostClick)
                                        },
                                        onDeleteClick = {
                                            viewModel.onEvent(CommunityDetailEvent.OnDeletePostClick)
                                        },
                                        onReportClick = {
                                            viewModel.onEvent(CommunityDetailEvent.OnReportPostClick)
                                        }
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = Color(0xFFF2F2F2))
                    }

                    // 본문
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = post.content,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    // 이미지 목록
                    if (post.imageUrls.isNotEmpty()) {
                        items(post.imageUrls) { imageUrl ->
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    // 좋아요 + 댓글 수 + 북마크 + 조회수
                    item {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // 좋아요
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.clickable {
                                            viewModel.onEvent(CommunityDetailEvent.OnLikeClick)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "좋아요",
                                            modifier = Modifier.size(18.dp),
                                            tint = if (post.isLiked) Color.Black else Color(0xFFAAAAAA)
                                        )
                                        Text(
                                            text = post.likeCount.toString(),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = if (post.isLiked) Color.Black else Color(0xFFAAAAAA)
                                            )
                                        )
                                    }

                                    // 댓글
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_comment),
                                            contentDescription = "댓글",
                                            modifier = Modifier.size(18.dp),
                                            tint = Color(0xFFAAAAAA)
                                        )
                                        Text(
                                            text = post.commentCount.toString(),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = Color(0xFFAAAAAA)
                                            )
                                        )
                                    }

                                    // 북마크
                                    Icon(
                                        imageVector = if (post.isScrapped) Icons.Default.Bookmark
                                        else Icons.Default.BookmarkBorder,
                                        contentDescription = "북마크",
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable {
                                                viewModel.onEvent(CommunityDetailEvent.OnScrapClick)
                                            },
                                        tint = if (post.isScrapped) Color.Black else Color(0xFFAAAAAA)
                                    )
                                }

                                // 조회수
                                Text(
                                    text = "조회 ${post.viewCount}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            HorizontalDivider(color = Color(0xFFF2F2F2))
                        }
                    }

                    if (uiState.comments.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "아직 댓글이 없어요.\n첫 댓글을 남겨보세요!",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color(0xFFAAAAAA)
                                    ),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    items(uiState.comments) { comment ->
                        CommentItem(
                            comment = comment,
                            isMyComment = uiState.currentUserId.isNotEmpty() &&
                                comment.userId == uiState.currentUserId,
                            onReplyClick = {
                                viewModel.onEvent(CommunityDetailEvent.OnReplyClick(comment.commentId))
                            },
                            onEditClick = {
                                viewModel.onEvent(CommunityDetailEvent.OnEditCommentClick(comment))
                            },
                            onDeleteClick = {
                                viewModel.onEvent(CommunityDetailEvent.OnDeleteComment(comment.commentId))
                            }
                        )
                    }
                }
            }
        }
    }

    // 게시글 삭제 확인 다이얼로그
    if (uiState.showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(CommunityDetailEvent.OnDismissDeleteDialog) },
            title = { Text("게시글 삭제") },
            text = { Text("게시글을 삭제하시겠습니까?") },
            confirmButton = {
                TextButton(onClick = { viewModel.onEvent(CommunityDetailEvent.OnConfirmDeletePost) }) {
                    Text("삭제", color = Color(0xFFFF3B30))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onEvent(CommunityDetailEvent.OnDismissDeleteDialog) }) {
                    Text("취소", color = Color(0xFFAAAAAA))
                }
            },
            containerColor = Color.White
        )
    }

    // 댓글 수정 다이얼로그
    uiState.editingComment?.let { comment ->
        EditCommentDialog(
            initialContent = comment.content,
            onConfirm = { newContent ->
                viewModel.onEvent(CommunityDetailEvent.OnEditCommentSubmit(comment.commentId, newContent))
            },
            onDismiss = { viewModel.onEvent(CommunityDetailEvent.OnDismissEditDialog) }
        )
    }
}

// 게시글 헤더 더보기 메뉴
@Composable
private fun PostMoreMenu(
    isMyPost: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onReportClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "더보기",
            modifier = Modifier
                .size(20.dp)
                .clickable { expanded = true },
            tint = Color(0xFFAAAAAA)
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = Color.White
        ) {
            if (isMyPost) {
                DropdownMenuItem(
                    text = { Text("수정", style = MaterialTheme.typography.bodyMedium) },
                    onClick = { expanded = false; onEditClick() },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            "삭제",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFFF3B30))
                        )
                    },
                    onClick = { expanded = false; onDeleteClick() },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                )
            } else {
                DropdownMenuItem(
                    text = {
                        Text(
                            "신고",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFFF3B30))
                        )
                    },
                    onClick = { expanded = false; onReportClick() },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// 댓글 아이템
@Composable
private fun CommentItem(
    comment: Comment,
    isMyComment: Boolean = false,
    onReplyClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val startPadding = if (comment.isReply) 0.dp else 16.dp
    Row(modifier = Modifier
        .fillMaxWidth()
        .then(if (comment.isReply) Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min) else Modifier)
    ) {
        // 대댓글 인덴트 + 세로선
        if (comment.isReply) {
            Spacer(modifier = Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Color(0xFFEEEEEE))
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = startPadding, end = 16.dp, top = 12.dp, bottom = 12.dp)
        ) {
            // 프로필 행
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (comment.isReply) 28.dp else 34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0E0E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(if (comment.isReply) 16.dp else 20.dp),
                            tint = Color(0xFFAAAAAA)
                        )
                    }
                    Text(
                        text = comment.writerName,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.Black
                        )
                    )
                    Text(
                        text = "· ${formatCommentDate(comment.createdAt)}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFAAAAAA)
                        )
                    )
                }
                if (isMyComment) {
                    Box {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "더보기",
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { menuExpanded = true },
                            tint = Color(0xFFAAAAAA)
                        )
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            containerColor = Color.White
                        ) {
                            DropdownMenuItem(
                                text = { Text("수정", style = MaterialTheme.typography.bodyMedium) },
                                onClick = {
                                    menuExpanded = false
                                    onEditClick()
                                },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "삭제",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = Color(0xFFFF3B30)
                                        )
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDeleteClick()
                                },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = comment.content,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp)
            )
            if (!comment.isReply) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "답글 쓰기",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF00C853),
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    modifier = Modifier.clickable { onReplyClick() }
                )
            }
        }
    }
}

// 댓글 수정 다이얼로그
@Composable
private fun EditCommentDialog(
    initialContent: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf(initialContent) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("댓글 수정") },
        text = {
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                textStyle = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(text) },
                enabled = text.isNotBlank()
            ) {
                Text("수정", color = Color(0xFF00C853))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("취소", color = Color(0xFFAAAAAA))
            }
        },
        containerColor = Color.White
    )
}

// 댓글 입력창
@Composable
private fun CommentInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    isSubmitting: Boolean,
    replyToCommentId: String? = null,
    onCancelReply: () -> Unit = {},
    onSend: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(replyToCommentId) {
        if (replyToCommentId != null) {
            focusRequester.requestFocus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        HorizontalDivider(color = Color(0xFFF2F2F2))
        if (replyToCommentId != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "답글 작성 중",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF00C853))
                )
                Text(
                    text = "취소",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFAAAAAA)),
                    modifier = Modifier.clickable { onCancelReply() }
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Gray40, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BasicTextField(
                    value = text,
                    onValueChange = onTextChange,
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    decorationBox = { innerTextField ->
                        if (text.isEmpty()) {
                            Text(
                                text = if (replyToCommentId != null) "답글을 입력하세요." else "댓글을 입력하세요.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Gray40
                            )
                        }
                        innerTextField()
                    }
                )
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "전송",
                        modifier = Modifier
                            .size(24.dp)
                            .clickable(enabled = text.isNotBlank()) { onSend() },
                        tint = if (text.isNotBlank()) Color(0xFF00C853) else Color(0xFFCCCCCC)
                    )
                }
            }
        }
    }
}

private fun formatRelativeTime(date: java.util.Date): String {
    val now = java.util.Date()
    val diffMs = now.time - date.time
    val diffMinutes = diffMs / (1000 * 60)
    val diffHours = diffMs / (1000 * 60 * 60)
    val cal1 = java.util.Calendar.getInstance().apply { time = now }
    val cal2 = java.util.Calendar.getInstance().apply { time = date }
    val isToday = cal1.get(java.util.Calendar.YEAR) == cal2.get(java.util.Calendar.YEAR) &&
            cal1.get(java.util.Calendar.DAY_OF_YEAR) == cal2.get(java.util.Calendar.DAY_OF_YEAR)
    return if (isToday) {
        when {
            diffMinutes < 1 -> "방금"
            diffHours < 1 -> "${diffMinutes}분 전"
            else -> "${diffHours}시간 전"
        }
    } else {
        java.text.SimpleDateFormat("M월 d일", java.util.Locale.KOREA).format(date)
    }
}

private fun formatCommunityDate(dateStr: String): String {
    return try {
        val date = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.KOREA)
            .parse(dateStr) ?: return dateStr
        formatRelativeTime(date)
    } catch (e: Exception) {
        dateStr
    }
}

private fun formatCommentDate(dateStr: String): String {
    return try {
        val date = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.KOREA)
            .parse(dateStr) ?: return dateStr
        formatRelativeTime(date)
    } catch (e: Exception) {
        dateStr
    }
}