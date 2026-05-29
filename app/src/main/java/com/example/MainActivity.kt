package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.NetPilotViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.CyberBlack
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberSecondary
import com.example.ui.theme.TextWhite
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: NetPilotViewModel = viewModel()
        NetPilotApp(viewModel = viewModel)
      }
    }
  }
}

sealed class AppScreen(val route: String) {
    object Splash : AppScreen("splash")
    object Login : AppScreen("login")
    object Scanner : AppScreen("scanner")
    object Dashboard : AppScreen("dashboard")
    object Devices : AppScreen("devices")
    object Security : AppScreen("security")
    object AiChat : AppScreen("ai_chat")
    object Settings : AppScreen("settings")
    object Profile : AppScreen("profile")
    object WifiSettings : AppScreen("wifi_settings")
    object InternetAnalytics : AppScreen("internet_analytics")
    object Notifications : AppScreen("notifications")
    object AdminPanel : AppScreen("admin_panel")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetPilotApp(viewModel: NetPilotViewModel) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val selectedRouterIp by viewModel.selectedRouterIp.collectAsStateWithLifecycle()
    
    // Internal simple navigation state manager
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Splash) }
    
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // Screen navigation flow
    LaunchedEffect(isLoggedIn, selectedRouterIp) {
        if (!isLoggedIn) {
            if (currentScreen != AppScreen.Splash && currentScreen != AppScreen.Scanner && currentScreen != AppScreen.Login) {
                currentScreen = AppScreen.Scanner
            }
        } else {
            if (selectedRouterIp == null) {
                currentScreen = AppScreen.Scanner
            } else {
                if (currentScreen == AppScreen.Splash || currentScreen == AppScreen.Login || currentScreen == AppScreen.Scanner) {
                    currentScreen = AppScreen.Dashboard
                }
            }
        }
    }

    if (currentScreen == AppScreen.Splash) {
        SplashScreen(onTimeout = {
            currentScreen = if (isLoggedIn) {
                if (selectedRouterIp == null) AppScreen.Scanner else AppScreen.Dashboard
            } else {
                AppScreen.Scanner
            }
        })
        return
    }

    if (currentScreen == AppScreen.Login) {
        LoginRegisterScreen(
            viewModel = viewModel,
            onLoginSuccess = {
                currentScreen = AppScreen.Dashboard
            }
        )
        return
    }

    if (currentScreen == AppScreen.Scanner) {
        RouterDetectionScreen(
            viewModel = viewModel,
            onRouterConfirmed = {
                currentScreen = AppScreen.Login
            }
        )
        return
    }

    // Inside Workspace Dashboard
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = com.example.ui.theme.CyberDarkBg
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "NETPILOT MENU",
                    color = CyberSecondary,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )
                Divider(color = com.example.ui.theme.CyberCardBorder)
                Spacer(modifier = Modifier.height(8.dp))

                // Drawer items representing the remaining un-docked app pages
                DrawerItem("WiFi Settings", Icons.Default.SettingsInputAntenna, currentScreen == AppScreen.WifiSettings) {
                    currentScreen = AppScreen.WifiSettings
                    coroutineScope.launch { drawerState.close() }
                }
                DrawerItem("Internet Analytics / Speed", Icons.Default.Speed, currentScreen == AppScreen.InternetAnalytics) {
                    currentScreen = AppScreen.InternetAnalytics
                    coroutineScope.launch { drawerState.close() }
                }
                DrawerItem("Notifications Logs", Icons.Default.NotificationsActive, currentScreen == AppScreen.Notifications) {
                    currentScreen = AppScreen.Notifications
                    coroutineScope.launch { drawerState.close() }
                }
                DrawerItem("Profile Center", Icons.Default.ManageAccounts, currentScreen == AppScreen.Profile) {
                    currentScreen = AppScreen.Profile
                    coroutineScope.launch { drawerState.close() }
                }
                DrawerItem("Admin Control Panel", Icons.Default.BarChart, currentScreen == AppScreen.AdminPanel) {
                    currentScreen = AppScreen.AdminPanel
                    coroutineScope.launch { drawerState.close() }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = when (currentScreen) {
                                AppScreen.Dashboard -> "DASHBOARD"
                                AppScreen.Devices -> "DEVICES"
                                AppScreen.Security -> "SECURITY"
                                AppScreen.AiChat -> "CO-PILOT AI"
                                AppScreen.Settings -> "SETTINGS"
                                AppScreen.WifiSettings -> "WI-FI SETTINGS"
                                AppScreen.InternetAnalytics -> "SPEED GAUGES"
                                AppScreen.Notifications -> "ALERTS LOG"
                                AppScreen.Profile -> "PROFILE"
                                AppScreen.AdminPanel -> "ADMIN LEVEL"
                                else -> "NETPILOT"
                            },
                            color = TextWhite
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu Drawer", tint = CyberSecondary)
                        }
                    },
                    actions = {
                        IconButton(onClick = { currentScreen = AppScreen.Notifications }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Alerts", tint = TextWhite)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = CyberBlack,
                        titleContentColor = TextWhite
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = com.example.ui.theme.CyberDarkBg,
                    tonalElevation = 8.dp
                ) {
                    val items = listOf(
                        Triple(AppScreen.Dashboard, Icons.Default.Dashboard, "Home"),
                        Triple(AppScreen.Devices, Icons.Default.Devices, "Clients"),
                        Triple(AppScreen.Security, Icons.Default.Security, "Shield"),
                        Triple(AppScreen.AiChat, Icons.Default.Psychology, "AI Chat"),
                        Triple(AppScreen.Settings, Icons.Default.Settings, "Config")
                    )
                    items.forEach { (screen, icon, label) ->
                        val isSelected = currentScreen.route == screen.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentScreen = screen },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyberSecondary,
                                selectedTextColor = CyberSecondary,
                                indicatorColor = com.example.ui.theme.CyberCard,
                                unselectedIconColor = com.example.ui.theme.TextMuted,
                                unselectedTextColor = com.example.ui.theme.TextMuted
                            )
                        )
                    }
                }
            },
            containerColor = CyberBlack,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CyberBlack)
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "Main Navigation Transition"
                ) { screen ->
                    when (screen) {
                        is AppScreen.Dashboard -> DashboardScreen(viewModel = viewModel, onNavigate = { targetRoute ->
                            currentScreen = when (targetRoute) {
                                "devices" -> AppScreen.Devices
                                "security" -> AppScreen.Security
                                "analytics" -> AppScreen.InternetAnalytics
                                "settings" -> AppScreen.Settings
                                else -> AppScreen.Dashboard
                            }
                        })
                        is AppScreen.Devices -> DevicesManagerScreen(viewModel = viewModel)
                        is AppScreen.Security -> SecurityCenterScreen(viewModel = viewModel)
                        is AppScreen.AiChat -> AiAssistantChatScreen(viewModel = viewModel)
                        is AppScreen.Settings -> SettingsScreen(viewModel = viewModel)
                        is AppScreen.WifiSettings -> WifiSettingsScreen(viewModel = viewModel)
                        is AppScreen.InternetAnalytics -> InternetAnalyticsScreen(viewModel = viewModel)
                        is AppScreen.Notifications -> NotificationsScreen(viewModel = viewModel)
                        is AppScreen.Profile -> ProfileScreen(viewModel = viewModel)
                        is AppScreen.AdminPanel -> AdminPanelScreen(viewModel = viewModel)
                        else -> Box {} // Unused fallback
                    }
                }
            }
        }
    }
}

@Composable
fun DrawerItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(label, color = if (isSelected) CyberSecondary else TextWhite, fontWeight = FontWeight.Bold) },
        selected = isSelected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null, tint = if (isSelected) CyberSecondary else com.example.ui.theme.TextMuted) },
        colors = NavigationDrawerItemDefaults.colors(
            unselectedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
            selectedContainerColor = com.example.ui.theme.CyberCard
        ),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
    )
}
