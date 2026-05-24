package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.*
import com.example.ui.viewmodel.*
import com.example.ui.screens.*
import com.example.ui.components.AnimatedToastBanner

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: TradeViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()
                val toastMsg by viewModel.toastMessage.collectAsState()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BrandDarkBackground)
                ) {
                    when (currentScreen) {
                        AppScreen.LOGIN -> LoginScreen(viewModel = viewModel)
                        AppScreen.SIGNUP -> SignupScreen(viewModel = viewModel)
                        AppScreen.FORGOT_PASSWORD -> ForgotPasswordScreen(viewModel = viewModel)
                        AppScreen.RESET_PASSWORD -> ResetPasswordScreen(viewModel = viewModel)
                        AppScreen.MAIN -> MainScaffoldView(viewModel = viewModel)
                        AppScreen.TRADE_DETAILS -> {
                            BackHandler { viewModel.navigateTo(AppScreen.MAIN) }
                            TradeDetailsScreen(viewModel = viewModel)
                        }
                        AppScreen.ADMIN_SCREEN -> {
                            BackHandler { viewModel.navigateTo(AppScreen.MAIN) }
                            AdminScaffoldView(viewModel = viewModel)
                        }
                    }

                    // Floating animated toast alerts at the top
                    AnimatedToastBanner(
                        message = toastMsg,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .zIndex(99f) // Keep above standard scaffold contents
                    )
                }
            }
        }
    }
}

// Scaffold hosting the Admin Audit portal
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScaffoldView(viewModel: TradeViewModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "ADMIN PORTAL",
                        color = BrandGold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.MAIN) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Return", tint = BrandWhiteAccent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandDarkSurface
                )
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AdminPortalScreen(viewModel = viewModel)
        }
    }
}

// Master Scaffold for main bottom navigation tabs
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffoldView(viewModel: TradeViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val notifications by viewModel.userNotifications.collectAsState()
    val unreadNotifsCount = notifications.count { !it.isRead }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = when (currentTab) {
                                MainTab.DASHBOARD -> "TERMINAL"
                                MainTab.TRADES -> "TRADE BOOK"
                                MainTab.ANALYTICS -> "PERFORMANCE INSIGHTS"
                                MainTab.NOTIFICATIONS -> "SYSTEM ALERTS"
                                MainTab.PROFILE -> "PROFILE SETTINGS"
                            },
                            color = BrandWhiteAccent,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                },
                actions = {
                    if (currentTab == MainTab.DASHBOARD) {
                        IconButton(onClick = { viewModel.navigateTab(MainTab.NOTIFICATIONS) }) {
                            Box {
                                Icon(Icons.Default.Notifications, contentDescription = "Alerts", tint = BrandDeepPrimary)
                                if (unreadNotifsCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(BrandLossRed, CircleShape)
                                            .align(Alignment.TopEnd)
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandDarkSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = BrandDarkSurface,
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Tab 1: Terminal
                NavigationBarItem(
                    selected = currentTab == MainTab.DASHBOARD,
                    onClick = { viewModel.navigateTab(MainTab.DASHBOARD) },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Terminal") },
                    label = { Text("Terminal", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandDarkBackground,
                        selectedTextColor = BrandDeepPrimary,
                        unselectedIconColor = BrandMutedGray,
                        unselectedTextColor = BrandMutedGray,
                        indicatorColor = BrandDeepPrimary
                    )
                )

                // Tab 2: Book
                NavigationBarItem(
                    selected = currentTab == MainTab.TRADES,
                    onClick = { viewModel.navigateTab(MainTab.TRADES) },
                    icon = { Icon(Icons.Default.FormatListBulleted, contentDescription = "Book") },
                    label = { Text("Book", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandDarkBackground,
                        selectedTextColor = BrandDeepPrimary,
                        unselectedIconColor = BrandMutedGray,
                        unselectedTextColor = BrandMutedGray,
                        indicatorColor = BrandDeepPrimary
                    )
                )

                // Tab 3: Insights
                NavigationBarItem(
                    selected = currentTab == MainTab.ANALYTICS,
                    onClick = { viewModel.navigateTab(MainTab.ANALYTICS) },
                    icon = { Icon(Icons.Default.Analytics, contentDescription = "Insights") },
                    label = { Text("Insights", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandDarkBackground,
                        selectedTextColor = BrandDeepPrimary,
                        unselectedIconColor = BrandMutedGray,
                        unselectedTextColor = BrandMutedGray,
                        indicatorColor = BrandDeepPrimary
                    )
                )

                // Tab 4: Alerts
                NavigationBarItem(
                    selected = currentTab == MainTab.NOTIFICATIONS,
                    onClick = { viewModel.navigateTab(MainTab.NOTIFICATIONS) },
                    icon = {
                        Box {
                            Icon(Icons.Default.Notifications, contentDescription = "Alerts")
                            if (unreadNotifsCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(BrandLossRed, CircleShape)
                                        .align(Alignment.TopEnd)
                                ) {
                                    Text(
                                        text = "$unreadNotifsCount",
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                }
                            }
                        }
                    },
                    label = { Text("Alerts", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandDarkBackground,
                        selectedTextColor = BrandDeepPrimary,
                        unselectedIconColor = BrandMutedGray,
                        unselectedTextColor = BrandMutedGray,
                        indicatorColor = BrandDeepPrimary
                    )
                )

                // Tab 5: Profile
                NavigationBarItem(
                    selected = currentTab == MainTab.PROFILE,
                    onClick = { viewModel.navigateTab(MainTab.PROFILE) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandDarkBackground,
                        selectedTextColor = BrandDeepPrimary,
                        unselectedIconColor = BrandMutedGray,
                        unselectedTextColor = BrandMutedGray,
                        indicatorColor = BrandDeepPrimary
                    )
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                MainTab.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                MainTab.TRADES -> TradesScreen(viewModel = viewModel)
                MainTab.ANALYTICS -> AnalyticsScreen(viewModel = viewModel)
                MainTab.NOTIFICATIONS -> NotificationsScreen(viewModel = viewModel)
                MainTab.PROFILE -> ProfileScreen(viewModel = viewModel)
            }
        }
    }
}

