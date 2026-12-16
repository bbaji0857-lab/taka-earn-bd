package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.TakaEarnViewModel
import com.example.ui.components.SponsoredRewardedAdFallbackDialog
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.ContactUsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InfoGuideScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NoticeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReferScreen
import com.example.ui.screens.SpinWheelScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.TakaEarnTheme

const val ROUTE_HOME = "home"
const val ROUTE_TASKS = "tasks"
const val ROUTE_SPIN = "spin"
const val ROUTE_NOTICE = "notice"
const val ROUTE_PROFILE = "profile"
const val ROUTE_WITHDRAW = "withdraw/{initialTab}"
const val ROUTE_REFER = "refer"
const val ROUTE_CONTACT_US = "contact_us"
const val ROUTE_GUIDE = "guide/{type}"
const val ROUTE_ADMIN_LOGIN = "admin_login"
const val ROUTE_ADMIN_PANEL = "admin_panel"

data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            TakaEarnTheme {
                TakaEarnApp()
            }
        }
    }
}

@Composable
fun TakaEarnApp(viewModel: TakaEarnViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val withdrawState by viewModel.withdrawState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val showAdFallback by viewModel.showSponsoredAdFallback.collectAsStateWithLifecycle()
    val isLoadingAd by viewModel.isLoadingAd.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToastMessage()
        }
    }

    if (showAdFallback) {
        SponsoredRewardedAdFallbackDialog(
            onClaimReward = { viewModel.dismissSponsoredAdFallback(rewardEarned = true) },
            onCancel = { viewModel.dismissSponsoredAdFallback(rewardEarned = false) }
        )
    }

    if (!uiState.user.isLoggedIn) {
        LoginScreen(
            initialName = uiState.user.userName,
            initialPhone = uiState.user.userPhone,
            initialEmail = uiState.user.userEmail,
            onLoginSubmit = { name, phone, email, referCode ->
                viewModel.loginUser(name, phone, email, referCode)
            }
        )
        return
    }

    val navController = rememberNavController()
    val bottomItems = remember {
        listOf(
            BottomNavItem(ROUTE_HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            BottomNavItem(ROUTE_TASKS, "Tasks", Icons.Filled.TaskAlt, Icons.Outlined.TaskAlt, "nav_tasks"),
            BottomNavItem(ROUTE_SPIN, "Spin", Icons.Filled.Casino, Icons.Outlined.Casino, "nav_spin"),
            BottomNavItem(ROUTE_NOTICE, "Notice", Icons.Filled.Campaign, Icons.Outlined.Campaign, "nav_notice"),
            BottomNavItem(ROUTE_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
        )
    }
    val bottomRoutes = remember { bottomItems.map { it.route }.toSet() }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomRoutes

    fun navigateToBottomTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomItems.forEach { item ->
                        val selected = navBackStackEntry?.destination?.hierarchy?.any {
                            it.route == item.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToBottomTab(item.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldContainer
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME
            ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        uiState = uiState,
                        isLoadingAd = isLoadingAd,
                        onWatchAdClick = { activity -> viewModel.watchRewardedAd(activity) },
                        onSpinClick = { navigateToBottomTab(ROUTE_SPIN) },
                        onDailyCheckInClick = { viewModel.performDailyCheckIn() },
                        onTasksClick = { navigateToBottomTab(ROUTE_TASKS) },
                        onReferClick = { navController.navigate(ROUTE_REFER) },
                        onWithdrawClick = { navController.navigate("withdraw/0") },
                        onNoticeBannerClick = { navigateToBottomTab(ROUTE_NOTICE) }
                    )
                }

                composable(ROUTE_TASKS) {
                    TasksScreen(
                        uiState = uiState,
                        isLoadingAd = isLoadingAd,
                        onDailyCheckIn = { viewModel.performDailyCheckIn() },
                        onWatchAd = { activity -> viewModel.watchRewardedAd(activity) },
                        onCompleteFacebookTask = { activity -> viewModel.completeFacebookTask(activity) },
                        onCompleteTelegramTask = { activity -> viewModel.completeTelegramTask(activity) }
                    )
                }

                composable(ROUTE_SPIN) {
                    SpinWheelScreen(
                        uiState = uiState,
                        onSpinWon = { prize, activity -> viewModel.claimSpinPrize(prize, activity) }
                    )
                }

                composable(ROUTE_NOTICE) {
                    NoticeScreen(uiState = uiState)
                }

                composable(ROUTE_PROFILE) {
                    ProfileScreen(
                        uiState = uiState,
                        onOpenWithdrawHistory = { navController.navigate("withdraw/1") },
                        onOpenReferScreen = { navController.navigate(ROUTE_REFER) },
                        onOpenContactUs = { navController.navigate(ROUTE_CONTACT_US) },
                        onOpenGuide = { type -> navController.navigate("guide/$type") },
                        onOpenAdminLogin = { navController.navigate(ROUTE_ADMIN_LOGIN) },
                        onLogout = { viewModel.logoutUser() }
                    )
                }

                composable(ROUTE_ADMIN_LOGIN) {
                    AdminLoginScreen(
                        onAdminLoginSubmit = { email, password ->
                            viewModel.loginAdmin(email, password)
                        },
                        onLoginSuccess = {
                            navController.navigate(ROUTE_ADMIN_PANEL) {
                                popUpTo(ROUTE_ADMIN_LOGIN) { inclusive = true }
                            }
                        },
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_ADMIN_PANEL) {
                    AdminPanelScreen(
                        uiState = uiState,
                        onApproveWithdraw = { id -> viewModel.approveWithdrawRequest(id) },
                        onRejectWithdraw = { id -> viewModel.rejectWithdrawRequest(id) },
                        onSendNotice = { title, message, onSuccess ->
                            viewModel.sendAdminNotice(title, message, onSuccess)
                        },
                        onToggleUserBlocked = { userId -> viewModel.toggleUserBlocked(userId) },
                        onAdminLogout = {
                            viewModel.logoutAdmin()
                            navController.popBackStack()
                        }
                    )
                }

                composable(
                    route = ROUTE_WITHDRAW,
                    arguments = listOf(navArgument("initialTab") { type = NavType.IntType })
                ) { backStackEntry ->
                    val initialTab = backStackEntry.arguments?.getInt("initialTab") ?: 0
                    WithdrawScreen(
                        uiState = uiState,
                        withdrawState = withdrawState,
                        initialTab = initialTab,
                        onSubmitWithdraw = { category, method, number, amount ->
                            viewModel.submitWithdraw(category, method, number, amount)
                        },
                        onResetWithdrawState = { viewModel.resetWithdrawState() },
                        onRefreshStatuses = { viewModel.refreshWithdrawStatuses() },
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_REFER) {
                    ReferScreen(
                        uiState = uiState,
                        onApplyReferCode = { code -> viewModel.applyFriendReferCode(code) },
                        onCopySuccess = { msg -> viewModel.showMessage(msg) },
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_CONTACT_US) {
                    ContactUsScreen(
                        onCopied = { msg -> viewModel.showMessage(msg) },
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = ROUTE_GUIDE,
                    arguments = listOf(navArgument("type") { type = NavType.StringType })
                ) { backStackEntry ->
                    val guideType = backStackEntry.arguments?.getString("type") ?: "GUIDE"
                    InfoGuideScreen(
                        type = guideType,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
