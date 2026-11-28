package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.notifications.NotificationHelper
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.FreeFireTournamentTheme
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TacticalCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TigerOrange
import com.example.ui.theme.WinEmerald
import com.example.ui.viewmodel.AuthSessionState
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UiEvent

private object ArenaRoutes {
    const val HOME = "home"
    const val MY_MATCHES = "my_matches"
    const val WALLET = "wallet"
    const val PROFILE = "profile"
    const val ADMIN = "admin"
}

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createChannel(applicationContext)
        setContent {
            FreeFireTournamentTheme {
                FreeFireTournamentApp()
            }
        }
    }
}

@Composable
fun FreeFireTournamentApp(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var lastSnackIsError by remember { mutableStateOf(false) }
    var openAddCoinsSheet by remember { mutableStateOf(false) }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Message -> {
                    lastSnackIsError = event.isError
                    snackbarHostState.showSnackbar(event.text)
                }
                UiEvent.NavigateToWalletAddCoins -> {
                    openAddCoinsSheet = true
                    navController.navigate(ArenaRoutes.WALLET) {
                        popUpTo(ArenaRoutes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
                UiEvent.AdminUnlockedSuccess -> {
                    navController.navigate(ArenaRoutes.ADMIN) {
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    val showBottomBar = uiState.authState is AuthSessionState.Authenticated && currentRoute != ArenaRoutes.ADMIN

    val navTabs = remember {
        listOf(
            NavTabItem(
                route = ArenaRoutes.HOME,
                label = "Arena",
                selectedIcon = Icons.Filled.SportsEsports,
                unselectedIcon = Icons.Outlined.SportsEsports
            ),
            NavTabItem(
                route = ArenaRoutes.MY_MATCHES,
                label = "Matches",
                selectedIcon = Icons.Filled.EmojiEvents,
                unselectedIcon = Icons.Outlined.EmojiEvents
            ),
            NavTabItem(
                route = ArenaRoutes.WALLET,
                label = "Wallet",
                selectedIcon = Icons.Filled.AccountBalanceWallet,
                unselectedIcon = Icons.Outlined.AccountBalanceWallet
            ),
            NavTabItem(
                route = ArenaRoutes.PROFILE,
                label = "Profile",
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person
            )
        )
    }

    Scaffold(
        containerColor = ObsidianBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = if (lastSnackIsError) AlertCrimson else TacticalCard,
                    contentColor = TextPrimary,
                    actionColor = WinEmerald
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = CharcoalSurface
                ) {
                    navTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(ArenaRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(tab.label, style = MaterialTheme.typography.labelMedium)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ObsidianBlack,
                                selectedTextColor = TigerOrange,
                                indicatorColor = TigerOrange,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("nav_${tab.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        when (val auth = uiState.authState) {
            AuthSessionState.Loading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBlack)
                ) {
                    CircularProgressIndicator(color = TigerOrange)
                }
            }
            AuthSessionState.Unauthenticated -> {
                AuthScreen(
                    isBusy = uiState.isBusy,
                    onLogin = viewModel::login,
                    onRegister = viewModel::register
                )
            }
            is AuthSessionState.Authenticated -> {
                val activeUser = auth.user
                NavHost(
                    navController = navController,
                    startDestination = ArenaRoutes.HOME,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(ArenaRoutes.HOME) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            HomeScreen(
                                user = activeUser,
                                tournaments = uiState.tournaments,
                                userRegistrations = uiState.userRegistrations,
                                onJoinTournament = viewModel::joinTournament,
                                onOpenWallet = {
                                    navController.navigate(ArenaRoutes.WALLET) {
                                        popUpTo(ArenaRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                    composable(ArenaRoutes.MY_MATCHES) {
                        MyMatchesScreen(
                            tournaments = uiState.tournaments,
                            userRegistrations = uiState.userRegistrations,
                            onBrowseTournaments = {
                                navController.navigate(ArenaRoutes.HOME) {
                                    popUpTo(ArenaRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                    composable(ArenaRoutes.WALLET) {
                        WalletScreen(
                            user = activeUser,
                            transactions = uiState.userTransactions,
                            appConfig = uiState.appConfig,
                            openAddSheetImmediately = openAddCoinsSheet,
                            onConsumedAddSheetFlag = { openAddCoinsSheet = false },
                            onRequestAddCoins = viewModel::requestAddCoins,
                            onRequestWithdraw = viewModel::requestWithdraw
                        )
                    }
                    composable(ArenaRoutes.PROFILE) {
                        ProfileScreen(
                            user = activeUser,
                            isAdminUnlocked = uiState.isAdminUnlocked,
                            joinedCount = uiState.userRegistrations.size,
                            onUnlockAdmin = viewModel::unlockAdmin,
                            onOpenAdminPanel = {
                                navController.navigate(ArenaRoutes.ADMIN) {
                                    launchSingleTop = true
                                }
                            },
                            onLogout = viewModel::logout
                        )
                    }
                    composable(ArenaRoutes.ADMIN) {
                        AdminPanelScreen(
                            tournaments = uiState.tournaments,
                            allTransactions = uiState.allTransactionsForAdmin,
                            allUsers = uiState.allUsersForAdmin,
                            allRegistrations = uiState.allRegistrationsForAdmin,
                            appConfig = uiState.appConfig,
                            onUpdateTournamentRoom = viewModel::updateTournamentRoomAndNotify,
                            onProcessTransaction = viewModel::processTransaction,
                            onAwardPrize = viewModel::awardPrize,
                            onUpdatePaymentConfig = viewModel::updatePaymentConfig,
                            onLockAdmin = viewModel::lockAdmin,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
