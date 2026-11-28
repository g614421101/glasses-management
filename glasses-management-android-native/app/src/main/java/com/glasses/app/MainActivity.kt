package com.glasses.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.glasses.app.data.api.SessionEventBus
import com.glasses.app.discovery.ConnectionState
import com.glasses.app.navigation.*
import com.glasses.app.theme.GlassesTheme
import com.glasses.app.ui.splash.SplashScreen
import com.glasses.app.viewmodel.AuthViewModel
import com.glasses.app.viewmodel.ConnectionViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val connectionViewModel: ConnectionViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        connectionViewModel.connect()

        setContent {
            GlassesTheme {
                val connectionState by connectionViewModel.state.collectAsState()
                val authState by authViewModel.uiState.collectAsState()
                val role by authViewModel.role.collectAsState()
                val isAdmin = role == "admin"

                // 连接成功后用本地 token 校验登录态，避免每次启动都要重新登录
                LaunchedEffect(connectionState) {
                    if (connectionState is ConnectionState.Connected) {
                        authViewModel.restoreSession()
                    }
                }

                // 全局捕获 HTTP 401（会话失效 / 被管理员封禁或删除踢下线）
                LaunchedEffect(Unit) {
                    SessionEventBus.unauthorizedEvents.collect { msg ->
                        authViewModel.handleUnauthorized(msg)
                    }
                }

                when (connectionState) {
                    is ConnectionState.Connected -> {
                        val navController = rememberNavController()
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = navBackStackEntry?.destination?.route

                        // 登录成功且后端要求修改默认/临时密码时，自动引导至个人资料页
                        LaunchedEffect(authState.isLoggedIn, authState.shouldRedirectToProfile) {
                            if (authState.isLoggedIn && authState.shouldRedirectToProfile) {
                                authViewModel.consumeProfileRedirect()
                                navController.navigate(Routes.PROFILE)
                            }
                        }

                        var showMoreSheet by remember { mutableStateOf(false) }

                        Scaffold(
                            bottomBar = {
                                if (currentRoute in listOf(Routes.HOME, Routes.CUSTOMER, Routes.CUSTOMER_WITH_ARGS, Routes.STATS)) {
                                    BottomNavBar(
                                        currentRoute = currentRoute,
                                        onNavigate = { route ->
                                            navController.navigate(route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        onMoreClick = { showMoreSheet = true }
                                    )
                                }
                            }
                        ) { paddingValues ->
                            Box(modifier = Modifier.padding(paddingValues)) {
                                AppNavGraph(
                                    navController = navController,
                                    authViewModel = authViewModel,
                                    connectionViewModel = connectionViewModel,
                                    isAuthenticated = authState.isLoggedIn,
                                    isAdmin = isAdmin
                                )
                            }
                        }

                        if (showMoreSheet) {
                            MoreSheet(
                                isAdmin = isAdmin,
                                onDismiss = { showMoreSheet = false },
                                onNavigate = { route ->
                                    navController.navigate(route)
                                    showMoreSheet = false
                                },
                                onLogout = {
                                    authViewModel.logout()
                                    navController.navigate(Routes.LOGIN) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                    showMoreSheet = false
                                }
                            )
                        }
                    }
                    else -> {
                        SplashScreen(
                            connectionState = connectionState,
                            onConnectManual = { ip, port ->
                                connectionViewModel.connectManual(ip, port)
                            }
                        )
                    }
                }
            }
        }
    }
}
