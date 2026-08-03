package com.dshelper.app.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.dshelper.app.presentation.common.DsSnackbarHost
import com.dshelper.app.presentation.common.showSnackbarNow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dshelper.app.R
import com.dshelper.app.presentation.common.DsButton
import com.dshelper.app.presentation.theme.BorderDefault
import com.dshelper.app.presentation.theme.Gray20
import com.dshelper.app.presentation.theme.IconTertiary
import com.dshelper.app.presentation.theme.TextPrimary

@Composable
fun HomeScreen(
    isLoggedIn: Boolean,
    onLoginClick: () -> Unit,
    onRequestHelpClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    notificationViewModel: NotificationViewModel = hiltViewModel()
) {
    var showNotificationSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val notificationUiState by notificationViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                HomeContract.UiEffect.NavigateToHelpNotice -> onRequestHelpClick()
                HomeContract.UiEffect.NavigateToLogin -> onLoginClick()
                HomeContract.UiEffect.ShowNotificationSheet -> showNotificationSheet = true
                is HomeContract.UiEffect.ShowSnackbar -> snackbarHostState.showSnackbarNow(effect.message)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Gray20)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            LogoHeader(
                isLoggedIn = isLoggedIn,
                unreadCount = notificationUiState.unreadCount,
                onLoginClick = onLoginClick,
                onNotificationClick = { viewModel.onEvent(HomeContract.UiEvent.OnNotificationClick) }
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DsButton(
                    text = stringResource(R.string.request_help),
                    onClick = { viewModel.onEvent(HomeContract.UiEvent.OnRequestHelpClick) },
                    filled = true
                )
                DsButton(
                    text = stringResource(R.string.find_trashcan),
                    onClick = { viewModel.onEvent(HomeContract.UiEvent.OnFindTrashcanClick) },
                    filled = false
                )
                DsButton(
                    text = stringResource(R.string.benefits),
                    onClick = { viewModel.onEvent(HomeContract.UiEvent.OnBenefitsClick) },
                    filled = false
                )
            }
        }

        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            DsSnackbarHost(hostState = snackbarHostState)
        }
    }

    if (showNotificationSheet) {
        NotificationBottomSheet(
            onDismiss = { showNotificationSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogoHeader(
    isLoggedIn: Boolean,
    unreadCount: Int,
    onLoginClick: () -> Unit,
    onNotificationClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.app_logo),
            contentDescription = stringResource(R.string.content_description_logo),
            modifier = Modifier.height(22.dp)
        )
        if (isLoggedIn) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clickable { onNotificationClick() },
                contentAlignment = Alignment.Center
            ) {
                BadgedBox(
                    badge = {
                        if (unreadCount > 0) {
                            Badge(
                                modifier = Modifier.size(8.dp),
                                containerColor = androidx.compose.ui.graphics.Color.Red
                            )
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = stringResource(R.string.content_description_notification),
                        tint = IconTertiary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        } else {
            OutlinedButton(
                onClick = onLoginClick,
                modifier = Modifier.height(30.dp),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, BorderDefault),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextPrimary
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Text(
                    stringResource(R.string.login),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
