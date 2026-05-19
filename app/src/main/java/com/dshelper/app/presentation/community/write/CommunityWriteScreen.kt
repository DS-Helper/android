package com.dshelper.app.presentation.community.write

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
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import com.dshelper.app.presentation.community.CommunityCategory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.dshelper.app.presentation.common.DsSnackbarHost
import com.dshelper.app.presentation.common.showSnackbarNow
import com.dshelper.app.presentation.theme.Gray60

private val borderColor = Color(0xFFDDDDDD)
private val borderShape = RoundedCornerShape(10.dp)

@Composable
fun CommunityWriteScreen(
    onNavigateBack: () -> Unit,
    viewModel: CommunityWriteViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.onEvent(CommunityWriteEvent.OnImagesSelected(uris))
        }
    }

    LaunchedEffect(Unit) {
        viewModel.sideEffect.collect { effect ->
            when (effect) {
                is CommunityWriteSideEffect.NavigateBack -> onNavigateBack()
                is CommunityWriteSideEffect.ShowSnackbar -> snackbarHostState.showSnackbarNow(effect.message)
            }
        }
    }

    Scaffold(
        containerColor = Color.White,
        snackbarHost = { DsSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "뒤로가기",
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onNavigateBack() }
                )
                Text(
                    text = if (uiState.isEditMode) "게시글 수정" else "게시글 작성",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = if (uiState.isEditMode) "저장" else "등록",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = if (uiState.isSubmittable) Color(0xFF00C853) else Color(0xFFAAAAAA)
                    ),
                    modifier = Modifier.clickable(enabled = uiState.isSubmittable) {
                        viewModel.onEvent(CommunityWriteEvent.OnSubmitClick)
                    }
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CategoryDropdown(
                selectedCategory = uiState.selectedCategory,
                onCategorySelected = {
                    viewModel.onEvent(CommunityWriteEvent.OnCategoryChange(it))
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, borderColor, borderShape)
                    .clip(borderShape)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                        .padding(bottom = 52.dp)
                ) {
                    // 제목
                    BasicTextField(
                        value = uiState.title,
                        onValueChange = { viewModel.onEvent(CommunityWriteEvent.OnTitleChange(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 19.sp
                        ),
                        decorationBox = { innerTextField ->
                            if (uiState.title.isEmpty()) {
                                Text(
                                    text = "제목을 입력하세요.",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = Color(0xFFAAAAAA),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 19.sp
                                    )
                                )
                            }
                            innerTextField()
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 본문
                    BasicTextField(
                        value = uiState.content,
                        onValueChange = { viewModel.onEvent(CommunityWriteEvent.OnContentChange(it)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        decorationBox = { innerTextField ->
                            if (uiState.content.isEmpty()) {
                                Text(
                                    text = "내용을 입력하세요.",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color(0xFFAAAAAA)
                                    )
                                )
                            }
                            innerTextField()
                        }
                    )

                    // 이미지 (내용 아래)
                    if (uiState.selectedImages.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        SelectedImages(
                            images = uiState.selectedImages,
                            onRemove = { index ->
                                viewModel.onEvent(CommunityWriteEvent.OnImageRemove(index))
                            }
                        )
                    }
                }

                // 이미지 처리 중 로딩 오버레이
                if (uiState.isProcessingImages) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White.copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF00C853),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // 이미지 업로드 버튼
                if (!uiState.isProcessingImages) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                    ) {
                        HorizontalDivider(color = Color(0xFFF2F2F2))
                        Row(
                            modifier = Modifier
                                .align(Alignment.End)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .clickable {
                                    if (uiState.selectedImages.size >= 2) {
                                        scope.launch {
                                            snackbarHostState.showSnackbarNow("이미지는 최대 2개까지 첨부할 수 있습니다")
                                        }
                                    } else {
                                        imagePicker.launch("image/*")
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "이미지 업로드",
                                modifier = Modifier.size(18.dp),
                                tint = Gray60
                            )
                            Text(
                                text = "이미지 업로드",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Gray60
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedImages(
    images: List<Uri>,
    onRemove: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        images.forEachIndexed { index, uri ->
            Box(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = uri,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.FillWidth
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable { onRemove(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "이미지 제거",
                        modifier = Modifier.size(14.dp),
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDropdown(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val categories = CommunityCategory.entries.filter { it != CommunityCategory.ALL }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .border(1.dp, borderColor, borderShape)
                .clip(borderShape)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedCategory.isEmpty()) "카테고리를 선택해주세요." else selectedCategory,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (selectedCategory.isEmpty()) Color(0xFFAAAAAA) else Color.Black
                    )
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "카테고리 선택",
                    tint = Color(0xFFAAAAAA)
                )
            }
        }

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .exposedDropdownSize()
                .background(Color.White)
        ) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    onClick = {
                        onCategorySelected(category.label)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}
