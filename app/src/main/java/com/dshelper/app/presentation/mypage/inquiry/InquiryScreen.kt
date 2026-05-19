package com.dshelper.app.presentation.mypage.inquiry

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.dshelper.app.presentation.common.DsTopBar
import com.dshelper.app.presentation.common.showSnackbarNow
import com.dshelper.app.presentation.theme.BgNeutralStrong

private val inquiryTypes = listOf("도움 요청", "서비스 이용 불편", "서비스 개선 제안", "기타")

@Composable
fun InquiryScreen(
    onNavigateBack: () -> Unit,
    viewModel: InquiryViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("문의 내역", "문의 등록")
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            DsTopBar(
                title = "고객 문의",
                showBackButton = true,
                onBackClick = onNavigateBack
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = Color.Black,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Color.Black
                    )
                },
                divider = { HorizontalDivider(color = Color(0xFFF2F2F2)) }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == index) Color.Black else Color(0xFFAAAAAA)
                                )
                            )
                        }
                    )
                }
            }

            LaunchedEffect(selectedTab) {
                if (selectedTab == 0) viewModel.loadInquiries()
            }

            when (selectedTab) {
                0 -> InquiryHistoryTab(viewModel = viewModel)
                1 -> InquiryRegisterTab(onSubmitSuccess = { selectedTab = 0 }, viewModel = viewModel, snackbarHostState = snackbarHostState)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InquiryHistoryTab(viewModel: InquiryViewModel) {
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    when {
        historyState.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF00C853))
            }
        }
        historyState.inquiries.isEmpty() -> {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "문의하신 내역이 없어요.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFAAAAAA))
                )
            }
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize().background(Color.White)
            ) {
                items(historyState.inquiries) { inquiry ->
                    InquiryHistoryItemRow(
                        inquiry = inquiry,
                        onViewReplyClick = { viewModel.loadReplyContent(inquiry.inquiryId) }
                    )
                    HorizontalDivider(color = Color(0xFFF2F2F2))
                }
            }
        }
    }

    // 답변 바텀시트
    if (historyState.replyContent != null || historyState.isLoadingReply) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.dismissReplySheet() },
            sheetState = sheetState,
            containerColor = Color.White,
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp, bottom = 32.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "답변 내용",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "닫기",
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { viewModel.dismissReplySheet() },
                        tint = Color(0xFF555555)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                if (historyState.isLoadingReply) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF00C853),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                } else {
                    Text(
                        text = historyState.replyContent ?: "",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF333333),
                            lineHeight = 22.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun InquiryHistoryItemRow(
    inquiry: com.dshelper.app.domain.model.Inquiry,
    onViewReplyClick: () -> Unit
) {
    var expanded by remember(inquiry.inquiryId) { mutableStateOf(false) }
    var overflowCharCount by remember(inquiry.inquiryId) { mutableStateOf(-1) }

    val statusBgColor = if (inquiry.isAnswered) Color(0xFF00C853) else BgNeutralStrong
    val statusTextColor = Color.White

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(statusBgColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .then(if (inquiry.isAnswered) Modifier.clickable { onViewReplyClick() } else Modifier)
                ) {
                    Text(
                        text = if (inquiry.isAnswered) "답변 보기" else "답변 대기",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = statusTextColor,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    )
                }
            }
            if (inquiry.type.isNotEmpty()) {
                Text(
                    text = inquiry.type,
                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFAAAAAA))
                )
            }
        }

        // 문의 내용
        val contentColor = Color(0xFF333333)
        val contentStyle = MaterialTheme.typography.bodySmall.copy(
            color = contentColor,
            lineHeight = 20.sp
        )
        if (expanded) {
            val annotated = buildAnnotatedString {
                withStyle(SpanStyle(color = contentColor)) {
                    append(inquiry.content)
                    append("  ")
                }
                withStyle(SpanStyle(color = contentColor, textDecoration = TextDecoration.Underline)) {
                    append("접기")
                }
            }
            ClickableText(
                text = annotated,
                style = contentStyle,
                onClick = { offset ->
                    if (offset >= inquiry.content.length + 2) expanded = false
                }
            )
        } else if (overflowCharCount >= 0) {
            val annotated = buildAnnotatedString {
                withStyle(SpanStyle(color = contentColor)) {
                    append(inquiry.content.take(overflowCharCount))
                    append("...")
                }
                withStyle(SpanStyle(color = contentColor, textDecoration = TextDecoration.Underline)) {
                    append("더보기")
                }
            }
            Text(
                text = annotated,
                style = contentStyle,
                maxLines = 1,
                modifier = Modifier.clickable { expanded = true }
            )
        } else {
            Text(
                text = inquiry.content,
                style = contentStyle,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                onTextLayout = { result ->
                    if (result.hasVisualOverflow) {
                        val lineEnd = result.getLineEnd(0)
                        overflowCharCount = (lineEnd - "...더보기".length).coerceAtLeast(0)
                    }
                }
            )
        }

        if (inquiry.imageUrls.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                inquiry.imageUrls.forEach { url ->
                    AsyncImage(
                        model = url,
                        contentDescription = null,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        val createdAtParts = inquiry.createdAt.split("T", " ")
        val datePart = createdAtParts.getOrNull(0) ?: inquiry.createdAt
        val timePart = createdAtParts.getOrNull(1)?.take(5)
        val createdAtText = if (timePart != null) "$datePart ($timePart)" else datePart
        Text(
            text = createdAtText,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFFAAAAAA),
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InquiryRegisterTab(
    onSubmitSuccess: () -> Unit,
    viewModel: InquiryViewModel,
    snackbarHostState: SnackbarHostState
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var typeDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is InquiryEffect.SubmitSuccess -> onSubmitSuccess()
                is InquiryEffect.ShowError -> snackbarHostState.showSnackbarNow(effect.message)
            }
        }
    }

    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> viewModel.onImageSelected(uri) }

    val borderColor = Color(0xFFDDDDDD)
    val borderShape = RoundedCornerShape(10.dp)
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures(onTap = { focusManager.clearFocus() }) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RequiredLabel("문의 유형")
                ExposedDropdownMenuBox(
                    expanded = typeDropdownExpanded,
                    onExpandedChange = { typeDropdownExpanded = it }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .border(1.dp, borderColor, borderShape)
                            .clip(borderShape)
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.selectedType.ifEmpty { "선택해주세요" },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (uiState.selectedType.isEmpty()) Color(0xFFAAAAAA) else Color.Black
                                )
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = Color(0xFFAAAAAA),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    ExposedDropdownMenu(
                        expanded = typeDropdownExpanded,
                        onDismissRequest = { typeDropdownExpanded = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        inquiryTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type, style = MaterialTheme.typography.bodyMedium) },
                                onClick = {
                                    viewModel.onTypeChange(type)
                                    typeDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RequiredLabel("문의 내용")
                BasicTextField(
                    value = uiState.content,
                    onValueChange = { viewModel.onContentChange(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, borderColor, borderShape)
                        .padding(14.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    minLines = 1,
                    decorationBox = { innerTextField ->
                        if (uiState.content.isEmpty()) {
                            Text(
                                text = "문의 내용을 입력해주세요.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFAAAAAA))
                            )
                        }
                        innerTextField()
                    }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "관련 이미지",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                )
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(borderShape)
                        .border(1.dp, borderColor, borderShape)
                        .clickable { imageLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.imageUri != null) {
                        AsyncImage(
                            model = uiState.imageUri,
                            contentDescription = "선택된 이미지",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        val dashColor = Color(0xFFCCCCCC)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .drawBehind {
                                    drawCircle(
                                        color = dashColor,
                                        style = Stroke(
                                            width = 1.5.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                                        )
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "이미지 추가",
                                tint = Color(0xFFCCCCCC),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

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
                    .background(if (uiState.isSubmittable) Color(0xFF00C853) else Color(0xFFE0E0E0))
                    .clickable(enabled = uiState.isSubmittable) { viewModel.submit() }
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text(
                        text = "등록하기",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = if (uiState.isSubmittable) Color.White else Color(0xFFAAAAAA)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun RequiredLabel(text: String) {
    Text(
        text = buildAnnotatedString {
            append(text)
            withStyle(SpanStyle(color = Color(0xFFFF3B30))) { append(" *") }
        },
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
    )
}
