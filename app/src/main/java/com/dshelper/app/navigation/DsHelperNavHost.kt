package com.dshelper.app.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dshelper.app.analytics.AnalyticsTracker
import com.dshelper.app.analytics.AnalyticsViewModel
import com.dshelper.app.presentation.auth.login.LoginScreen
import com.dshelper.app.presentation.common.UserViewModel
import com.dshelper.app.presentation.community.CommunityScreen
import com.dshelper.app.presentation.community.detail.CommunityDetailScreen
import com.dshelper.app.presentation.community.write.CommunityWriteScreen
import com.dshelper.app.presentation.help.HelpCompleteScreen
import com.dshelper.app.presentation.help.HelpFormScreen
import com.dshelper.app.presentation.help.HelpNoticeScreen
import com.dshelper.app.presentation.home.HomeScreen
import com.dshelper.app.presentation.mypage.EditNameScreen
import com.dshelper.app.presentation.mypage.MyPageScreen
import com.dshelper.app.presentation.mypage.ProfileScreen
import com.dshelper.app.presentation.mypage.deleteaccount.DeleteAccountScreen
import com.dshelper.app.presentation.mypage.helphistory.HelpHistoryScreen
import com.dshelper.app.presentation.mypage.inquiry.InquiryScreen
import com.dshelper.app.presentation.mypage.like.LikeScreen
import com.dshelper.app.presentation.post.PostScreen
import com.dshelper.app.presentation.post.detail.PostDetailScreen
import com.dshelper.app.presentation.theme.Gray20
import com.dshelper.app.presentation.theme.IconDisabled
import com.dshelper.app.presentation.theme.IconPrimary
import com.dshelper.app.presentation.theme.White

@Composable
fun DsHelperNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val context = LocalContext.current
    val userViewModel: UserViewModel = hiltViewModel()
    val isLoggedIn by userViewModel.isLoggedIn.collectAsStateWithLifecycle()
    val analyticsTracker: AnalyticsTracker = hiltViewModel<AnalyticsViewModel>().tracker
    var loginFromMyPage by remember { mutableStateOf(false) }
    var loginFromHelpRequest by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // 마이페이지에서 로그아웃 시 로그인 화면으로 이동 (뒤로가면 홈)
    LaunchedEffect(isLoggedIn, currentRoute) {
        if (!isLoggedIn && currentRoute == Screen.MyPage.route) {
            loginFromMyPage = true
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.MyPage.route) { inclusive = true }
            }
        }
    }

    // 화면 전환 시 Analytics 자동 로깅
    DisposableEffect(navController) {
        val listener = androidx.navigation.NavController.OnDestinationChangedListener { _, destination, _ ->
            val screenName = destination.route?.toScreenName() ?: return@OnDestinationChangedListener
            analyticsTracker.logScreenView(screenName)
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }

    val hideBottomBarRoutes = listOf(
        Screen.Login.route,
        Screen.HelpNotice.route,
        Screen.HelpForm.route,
        Screen.HelpComplete.route,
        Screen.PostDetail.route,
        Screen.Profile.route,
        Screen.EditName.route,
        Screen.HelpHistory.route,
        Screen.CommunityDetail.route,
        Screen.CommunityWrite.route,
        Screen.CommunityEdit.route,
        Screen.Like.route,
        Screen.Inquiry.route,
        Screen.DeleteAccount.route
    )

    val showBottomBar = currentRoute !in hideBottomBarRoutes

    val containerColor = when (currentRoute) {
        Screen.Home.route -> Gray20
        Screen.MyPage.route -> Gray20
        else -> Color.White
    }

    Scaffold(
        containerColor = containerColor,
        bottomBar = {
            if (showBottomBar) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    shadowElevation = 8.dp,
                    color = White,
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent
                    ) {
                        bottomNavItems.forEach { item ->
                            NavigationBarItem(
                                selected = currentRoute == item.screen.route,
                                onClick = {
                                    if (item.screen == Screen.MyPage && !isLoggedIn) {
                                        loginFromMyPage = true
                                        navController.navigate(Screen.Login.route)
                                    } else {
                                        navController.navigate(item.screen.route) {
                                            popUpTo(Screen.Home.route) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        painter = painterResource(item.drawableRes),
                                        contentDescription = item.label,
                                        modifier = Modifier.size(
                                            if (item.screen == Screen.Post) 24.dp else 20.dp
                                        )
                                    )
                                },
                                label = {
                                    Text(
                                        item.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Light
                                        )
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    // 선택됐을 때
                                    selectedIconColor = IconPrimary,
                                    selectedTextColor = IconPrimary,
                                    // 선택 안 됐을 때
                                    unselectedIconColor = IconDisabled,
                                    unselectedTextColor = IconDisabled,
                                    // 클릭 배경 제거
                                    indicatorColor = Color.Transparent
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    isLoggedIn = isLoggedIn,
                    onLoginClick = {
                        navController.navigate(Screen.Login.route)
                    },
                    onRequestHelpClick = {
                        if (isLoggedIn) {
                            navController.navigate(Screen.HelpNotice.route)
                        } else {
                            loginFromHelpRequest = true
                            navController.navigate(Screen.Login.route)
                        }
                    },

                    )
            }
            composable(Screen.Post.route) {
                PostScreen(
                    onPostClick = { postId ->
                        navController.navigate(Screen.PostDetail.createRoute(postId))
                    }
                )
            }
            composable(Screen.Community.route) {
                CommunityScreen(
                    onNavigateToDetail = { boardId ->
                        navController.navigate(Screen.CommunityDetail.createRoute(boardId))  // ✅
                    },
                    onNavigateToWrite = {
                        if (isLoggedIn) {
                            navController.navigate(Screen.CommunityWrite.route)
                        } else {
                            navController.navigate(Screen.Login.route)
                        }
                    }
                )
            }
            composable(
                route = Screen.CommunityDetail.route,
                arguments = listOf(navArgument("boardId") { type = NavType.StringType })
            ) {
                CommunityDetailScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEdit = { boardId ->
                        navController.navigate(Screen.CommunityEdit.createRoute(boardId))
                    },
                    isLoggedIn = isLoggedIn,
                    onNavigateToLogin = { navController.navigate(Screen.Login.route) }
                )
            }
            composable(Screen.CommunityWrite.route) {
                CommunityWriteScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.CommunityEdit.route,
                arguments = listOf(navArgument("boardId") { type = NavType.StringType })
            ) {
                CommunityWriteScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.MyPage.route) {
                MyPageScreen(
                    isLoggedIn = isLoggedIn,
                    onLogoutClick = { userViewModel.logout() },
                    onLoginClick = { navController.navigate(Screen.Login.route) },
                    onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                    onNavigateToHelpHistory = { navController.navigate(Screen.HelpHistory.route) },
                    onNavigateToInquiry = { navController.navigate(Screen.Inquiry.route) },
                    onNavigateToScrap = { navController.navigate(Screen.Like.route) },
                    onNavigateToDeleteAccount = { navController.navigate(Screen.DeleteAccount.route) }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onClickEditName = { name ->
                        navController.navigate(Screen.EditName.createRoute(name))
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.EditName.route,
                arguments = listOf(navArgument("currentName") { type = NavType.StringType; defaultValue = "" })
            ) { backStackEntry ->
                val currentName = backStackEntry.arguments?.getString("currentName") ?: ""
                EditNameScreen(
                    currentName = currentName,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.HelpHistory.route) {
                HelpHistoryScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Like.route) {
                LikeScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDetail = { boardId ->
                        navController.navigate(Screen.CommunityDetail.createRoute(boardId))
                    }
                )
            }
            composable(Screen.Inquiry.route) {
                InquiryScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.DeleteAccount.route) {
                DeleteAccountScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onDeleteSuccess = {
                        userViewModel.logout()
                        navController.navigate(Screen.Home.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            // 로그인은 홈에서 push — 하단 탭 숨김
            composable(Screen.Login.route) {
                LoginScreen(
                    onBackClick = { navController.popBackStack() },
                    onLoginSuccess = {
                        when {
                            loginFromMyPage -> {
                                loginFromMyPage = false
                                navController.navigate(Screen.MyPage.route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            loginFromHelpRequest -> {
                                loginFromHelpRequest = false
                                navController.navigate(Screen.HelpNotice.route)
                            }
                            else -> navController.popBackStack()
                        }
                    },
                    userViewModel = userViewModel
                )
            }
            composable(
                route = Screen.PostDetail.route,
                arguments = listOf(navArgument("postId") { type = NavType.StringType })
            ) { backStackEntry ->
                val postId = backStackEntry.arguments?.getString("postId") ?: return@composable
                PostDetailScreen(
                    postId = postId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.HelpNotice.route) {
                HelpNoticeScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToForm = { navController.navigate(Screen.HelpForm.route) }
                )
            }

            composable(Screen.HelpForm.route) {
                HelpFormScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToComplete = {
                        navController.navigate(Screen.HelpComplete.route) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                )
            }

            composable(Screen.HelpComplete.route) {
                HelpCompleteScreen(
                    onNavigateToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }


        }
    }
}

