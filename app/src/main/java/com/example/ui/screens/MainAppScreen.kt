package com.example.ui.screens

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MyApplication
import com.example.data.NotificationEntity
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@Composable
fun MainAppScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val isLocked by viewModel.isAppLocked.collectAsState()
    val selectedDetail by viewModel.selectedNotification.collectAsState()

    var activeTab by remember { mutableStateOf("feed") } // "feed", "analytics", "settings"
    var isPermissionAllowed by remember { mutableStateOf(false) }

    // Helper to evaluate OS permissions
    fun evaluatePermission() {
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
        isPermissionAllowed = flat != null && flat.contains(context.packageName)
    }

    // Evaluate on start and resume transitions
    LaunchedEffect(Unit) {
        evaluatePermission()
    }

    // Let's check permissions. If not granted, display onboarding!
    if (!isPermissionAllowed) {
        OnboardingScreen(onPermissionGrantedCheck = {
            evaluatePermission()
        })
    } else {
        // Main App Layout shell
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureBlack)
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                bottomBar = {
                    NavigationBar(
                        containerColor = CyberGray,
                        tonalElevation = 8.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, HighContrastGray, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .testTag("bottom_nav_bar")
                    ) {
                        // Tab 1: Feed Listing
                        NavigationBarItem(
                            selected = activeTab == "feed",
                            onClick = { activeTab = "feed" },
                            icon = { Icon(imageVector = Icons.Default.Menu, contentDescription = "Feed Tab") },
                            label = { Text("FEED", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PureBlack,
                                unselectedIconColor = TextGray,
                                selectedTextColor = CyberOrange,
                                unselectedTextColor = TextMuted,
                                indicatorColor = CyberOrange
                            ),
                            modifier = Modifier.testTag("nav_feed_tab")
                        )

                        // Tab 2: Analytics Dashboard
                        NavigationBarItem(
                            selected = activeTab == "analytics",
                            onClick = { activeTab = "analytics" },
                            icon = { Icon(imageVector = Icons.Default.Info, contentDescription = "Dashboard Tab") },
                            label = { Text("METRICS", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PureBlack,
                                unselectedIconColor = TextGray,
                                selectedTextColor = CyberOrange,
                                unselectedTextColor = TextMuted,
                                indicatorColor = CyberOrange
                            ),
                            modifier = Modifier.testTag("nav_metrics_tab")
                        )

                        // Tab 3: Core Settings
                        NavigationBarItem(
                            selected = activeTab == "settings",
                            onClick = { activeTab = "settings" },
                            icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings Tab") },
                            label = { Text("SETTINGS", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PureBlack,
                                unselectedIconColor = TextGray,
                                selectedTextColor = CyberOrange,
                                unselectedTextColor = TextMuted,
                                indicatorColor = CyberOrange
                            ),
                            modifier = Modifier.testTag("nav_settings_tab")
                        )
                    }
                },
                containerColor = PureBlack
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeTab) {
                        "feed" -> FeedTab(
                            viewModel = viewModel,
                            onShowDetail = { notification ->
                                viewModel.selectedNotification.value = notification
                            }
                        )
                        "analytics" -> DashboardTab(viewModel = viewModel)
                        "settings" -> SettingsTab(viewModel = viewModel)
                    }
                }
            }

            // Notification Details Modal Dialog overlay
            if (selectedDetail != null) {
                DetailBottomSheet(
                    notification = selectedDetail!!,
                    onDismiss = { viewModel.selectedNotification.value = null },
                    onDelete = { viewModel.deleteNotification(selectedDetail!!) }
                )
            }

            // High priority absolute cover Privacy App Lock overlay on top of standard menus
            AnimatedVisibility(
                visible = isLocked,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                PrivacyOverlay(
                    viewModel = viewModel,
                    onSuccessUnlock = {
                        // Restores navigation frame when verified
                    }
                )
            }
        }
    }
}
