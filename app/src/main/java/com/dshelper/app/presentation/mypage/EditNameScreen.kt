package com.dshelper.app.presentation.mypage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dshelper.app.presentation.common.DsButton
import com.dshelper.app.presentation.common.DsSnackbarHost
import com.dshelper.app.presentation.common.showSnackbarNow
import com.dshelper.app.presentation.common.DsTopBar

@Composable
fun EditNameScreen(
    currentName: String,
    onNavigateBack: () -> Unit,
    viewModel: EditNameViewModel = hiltViewModel()
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(currentName) {
        if (currentName.isNotEmpty()) {
            viewModel.initName(currentName)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                EditNameContract.UiEffect.NavigateBack -> onNavigateBack()
                is EditNameContract.UiEffect.ShowSnackbar -> snackbarHostState.showSnackbarNow(effect.message)
            }
        }
    }

    Scaffold(
        snackbarHost = { DsSnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.White,
        topBar = {
            DsTopBar(
                title = "프로필",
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
                .padding(horizontal = 16.dp)
                .imePadding()
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "이름을 입력해주세요",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "이름",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color(0xFF555555)
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.name,
                onValueChange = { viewModel.onEvent(EditNameContract.UiEvent.OnNameChange(it)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color(0xFFAAAAAA)
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { viewModel.onEvent(EditNameContract.UiEvent.OnConfirmClick) }
                ),
                trailingIcon = {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    }
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            DsButton(
                text = if (uiState.isLoading) "" else "수정하기",
                enabled = uiState.name.isNotBlank() && !uiState.isLoading,
                onClick = { viewModel.onEvent(EditNameContract.UiEvent.OnConfirmClick) },
                textAlign = TextAlign.Center,
                modifier = Modifier
            )
        }
    }
}
