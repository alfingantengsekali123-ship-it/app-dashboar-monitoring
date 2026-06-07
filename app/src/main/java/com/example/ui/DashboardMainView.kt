package com.example.ui

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch
import com.example.data.*
import com.example.ui.theme.*

@Composable
fun DashboardMainView(viewModel: DashboardViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val showProfileModal by viewModel.showProfileModal.collectAsState()
    val showNotificationsPane by viewModel.showNotificationsPane.collectAsState()
    val exportToast by viewModel.exportResultToast.collectAsState()
    
    val context = LocalContext.current
    
    // Toast callback for Export simulations
    LaunchedEffect(exportToast) {
        exportToast?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
        }
    }

    // Adapt layout to wide screens (Tablet/Landscape) vs compact phones (Portrait)
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isWideScreen = isLandscape || configuration.screenWidthDp >= 600

    val darkGradientBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF0F172A), // slate-900
            Color(0xFF09090B), // zinc-950
            Color(0xFF020617)  // slate-950
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(darkGradientBrush)
    ) {
        if (isWideScreen) {
            // Tablet Left Sidebar Multi-column Layout
            Row(modifier = Modifier.fillMaxSize()) {
                SidebarNavigation(
                    viewModel = viewModel,
                    currentTab = currentTab,
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight()
                )
                
                Divider(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                )

                // Main screen view area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    ScreenContent(viewModel = viewModel, currentTab = currentTab, isWideScreen = true)
                }
            }
        } else {
            // Mobile portrait with Bottom Bar & Left Drawer Navigation
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
            val scope = rememberCoroutineScope()

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = Color(0xFF0F172A),
                        drawerContentColor = Color.White,
                        modifier = Modifier.width(280.dp),
                        windowInsets = WindowInsets.statusBars
                    ) {
                        SidebarNavigation(
                            viewModel = viewModel,
                            currentTab = currentTab,
                            modifier = Modifier.fillMaxSize(),
                            onItemClick = {
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                }
            ) {
                Scaffold(
                    topBar = {
                        MobileTopBar(
                            currentTab = currentTab,
                            onMenuClick = {
                                scope.launch { drawerState.open() }
                            },
                            viewModel = viewModel
                        )
                    },
                    bottomBar = {
                        MobileBottomBar(
                            currentTab = currentTab,
                            onTabSelected = { viewModel.selectTab(it) }
                        )
                    },
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent
                ) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        ScreenContent(viewModel = viewModel, currentTab = currentTab, isWideScreen = false)
                    }
                }
            }
        }



        // Overlay Notification Drawer Panel (Bell dropdown click)
        if (showNotificationsPane) {
            NotificationTrayPanel(
                viewModel = viewModel,
                onDismiss = { viewModel.toggleNotificationsPane(false) }
            )
        }
    }
}

// ==========================================
// NAVIGATION COMPONENTS
// ==========================================

@Composable
fun SidebarNavigation(
    viewModel: DashboardViewModel,
    currentTab: DashboardTab,
    modifier: Modifier = Modifier,
    onItemClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .background(LightSurface)
            .border(1.dp, GeoSlateBorder, RoundedCornerShape(0.dp))
            .padding(16.dp)
            .navigationBarsPadding()
            .statusBarsPadding()
    ) {
        // Logo / Active Link Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    viewModel.addNotification(
                        "Informasi Portal Monitoring Sampah",
                        "Portal Resmi Pemantauan Sampah Kota Kendari aktif."
                    )
                }
                .padding(vertical = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(45.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DlhkGreenPrimary)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Monitoring Sampah Logo Icon",
                    tint = OnPrimaryGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Monitoring Sampah",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DlhkGreenPrimary
                )
                Text(
                    text = "Kota Kendari",
                    fontSize = 11.sp,
                    color = GeoSlateTextSecondary,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // MenuItem List
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DashboardTab.values().forEach { tab ->
                val isSelected = tab == currentTab
                val itemBg = if (isSelected) Color.White.copy(alpha = 0.12f) else Color.Transparent
                val itemContentColor = if (isSelected) Color(0xFFE5B842) else Color(0xFFCBD5E1)
                val icon = when (tab) {
                    DashboardTab.DASBOR -> Icons.Default.Home
                    DashboardTab.PETA_TPS -> Icons.Default.Map
                    DashboardTab.LAPORAN_MASUK -> Icons.Default.Feedback
                    DashboardTab.KINERJA_PETUGAS -> Icons.Default.Group
                    DashboardTab.KELURAHAN -> Icons.Default.LocationOn
                    DashboardTab.EKSPOR_DATA -> Icons.Default.Download
                    DashboardTab.PENGATURAN -> Icons.Default.Settings
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(itemBg)
                        .border(if (isSelected) 1.dp else 0.dp, Color(0x33E5B842), RoundedCornerShape(10.dp))
                        .clickable { 
                            viewModel.selectTab(tab)
                            onItemClick()
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .testTag("menu_item_${tab.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "Icon ${tab.label}",
                        tint = itemContentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    val label = if (tab == DashboardTab.KELURAHAN) "Wilayah" else tab.label
                    Text(
                        text = label,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 14.sp,
                        color = itemContentColor
                    )
                }
            }
        }
    }
}

@Composable
fun MobileTopBar(
    currentTab: DashboardTab,
    onMenuClick: () -> Unit,
    viewModel: DashboardViewModel
) {
    val notifs by viewModel.notificationList.collectAsState()
    val unread = notifs.count { !it.isRead }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(Color(0xFF0F172A).copy(alpha = 0.9f))
            .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(0.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("hamburger_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open Navigation Menu",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = currentTab.label,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Notification bell
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable { viewModel.toggleNotificationsPane(true) }
                    .testTag("mobile_notification_bell")
            ) {
                Icon(
                    imageVector = if (unread > 0) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                    contentDescription = "Alerts bell",
                    tint = if (unread > 0) Color(0xFFF43F5E) else Color(0xFF22D3EE),
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.Center)
                )
                if (unread > 0) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF43F5E))
                            .align(Alignment.TopEnd)
                     )
                }
            }
        }
    }
}

@Composable
fun MobileBottomBar(
    currentTab: DashboardTab,
    onTabSelected: (DashboardTab) -> Unit
) {
    NavigationBar(
        containerColor = Color(0xFF0F172A),
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .border(1.dp, GeoSlateBorder)
    ) {
        val compactTabs = listOf(
            DashboardTab.DASBOR,
            DashboardTab.PETA_TPS,
            DashboardTab.LAPORAN_MASUK,
            DashboardTab.KINERJA_PETUGAS,
            DashboardTab.EKSPOR_DATA
        )

        compactTabs.forEach { tab ->
            val isSelected = tab == currentTab
            val icon = when (tab) {
                DashboardTab.DASBOR -> Icons.Default.Home
                DashboardTab.PETA_TPS -> Icons.Default.Map
                DashboardTab.LAPORAN_MASUK -> Icons.Default.Feedback
                DashboardTab.KINERJA_PETUGAS -> Icons.Default.Group
                DashboardTab.EKSPOR_DATA -> Icons.Default.Download
                else -> Icons.Default.Home
            }
            val label = when (tab) {
                DashboardTab.LAPORAN_MASUK -> "Laporan"
                DashboardTab.KINERJA_PETUGAS -> "Kinerja"
                DashboardTab.EKSPOR_DATA -> "Ekspor"
                else -> tab.label
            }
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 10.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF0F172A),
                    selectedTextColor = Color(0xFFE5B842),
                    indicatorColor = Color(0xFFE5B842),
                    unselectedIconColor = Color(0xFF94A3B8),
                    unselectedTextColor = Color(0xFF94A3B8)
                )
            )
        }
    }
}

// ==========================================
// CENTRAL SCREEN SHIFTING CONTAINER
// ==========================================

@Composable
fun ScreenContent(
    viewModel: DashboardViewModel, 
    currentTab: DashboardTab, 
    isWideScreen: Boolean = true
) {
    AnimatedContent(
        targetState = currentTab,
        label = "TabContent"
    ) { targetTab ->
        when (targetTab) {
            DashboardTab.DASBOR -> DashboardScreen(viewModel, isWideScreen)
            DashboardTab.PETA_TPS -> MapScreen(viewModel, isWideScreen)
            DashboardTab.LAPORAN_MASUK -> ReportsScreen(viewModel, isWideScreen)
            DashboardTab.KINERJA_PETUGAS -> OfficersScreen(viewModel, isWideScreen)
            DashboardTab.KELURAHAN -> SubdistrictDetailsScreen(viewModel, isWideScreen)
            DashboardTab.EKSPOR_DATA -> ExportScreen(viewModel, isWideScreen)
            DashboardTab.PENGATURAN -> SettingsScreen(viewModel, isWideScreen)
        }
    }
}

// ==========================================
// SCREEN 1: THE RICH PRIMARY DASHBOARD
// ==========================================

@Composable
fun DashboardScreen(viewModel: DashboardViewModel, isWideScreen: Boolean = true) {
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(if (isWideScreen) 24.dp else 12.dp)
            .then(if (isWideScreen) Modifier.statusBarsPadding() else Modifier)
    ) {
        // Dashboard Top Control Banner
        if (isWideScreen) {
            HeaderAppBar(viewModel)
            Spacer(modifier = Modifier.height(20.dp))
        }

        // 1. KPI Metrices Section (Rows / Grid)
        MetricsGrid(viewModel)

        Spacer(modifier = Modifier.height(20.dp))

        // 2. Double-panel Charts Area
        ChartsSection(viewModel)

        Spacer(modifier = Modifier.height(20.dp))

        // 3. Subdistrict Scoreboard DataTable
        SubdistrictCleanTable(viewModel)
        
        Spacer(modifier = Modifier.height(48.dp)) // edge padding
    }
}

// Header Control Banner (Dasbor Pemantauan + Ekspor + Notification Bell)
@Composable
fun HeaderAppBar(viewModel: DashboardViewModel) {
    val notifs by viewModel.notificationList.collectAsState()
    val unread = notifs.count { !it.isRead }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(LightSurface)
            .border(1.dp, GeoSlateBorder, RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left side: DLHK custom badge and Title / Subtitle
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE5B842)) // Elegant Soft Gold
            ) {
                Text(
                    text = "MS",
                    color = Color(0xFF0F172A),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
            Column {
                Text(
                    text = "Monitoring Sampah Kota Kendari",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White // stark white title
                )
                Text(
                    text = "JUNI 2026",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8), // slate-400
                    letterSpacing = 1.sp
                )
            }
        }

        // Right side: Interactive Notification Bell
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Notification bell badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f)) // translucent glass circle
                    .clickable { viewModel.toggleNotificationsPane(true) }
                    .testTag("notification_bell")
            ) {
                Icon(
                    imageVector = if (unread > 0) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                    contentDescription = "Alerts bell",
                    tint = if (unread > 0) Color(0xFFF43F5E) else Color(0xFF22D3EE),
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.Center)
                )
                if (unread > 0) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF43F5E))
                            .align(Alignment.TopEnd)
                    )
                }
            }
        }
    }
}

// 4 KPI metrics: Timbulan Sampah, Masuk Hari Ini, Penanganan Donut, ESC Score
@Composable
fun MetricsGrid(viewModel: DashboardViewModel) {
    val data by viewModel.metrics.collectAsState()
    val configuration = LocalConfiguration.current
    val gridCount = if (configuration.screenWidthDp >= 800) 4 else if (configuration.screenWidthDp >= 500) 2 else 1

    if (gridCount == 4) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) { TimbulanSampahCard(data) }
            Box(modifier = Modifier.weight(1f)) { MasukHariIniCard(data) }
            Box(modifier = Modifier.weight(1f)) { PenangananDonutCard(data) }
            Box(modifier = Modifier.weight(1f)) { EscCleanLandCard(data, viewModel) }
        }
    } else if (gridCount == 2) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.weight(1f)) { TimbulanSampahCard(data) }
                Box(modifier = Modifier.weight(1f)) { MasukHariIniCard(data) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.weight(1f)) { PenangananDonutCard(data) }
                Box(modifier = Modifier.weight(1f)) { EscCleanLandCard(data, viewModel) }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TimbulanSampahCard(data)
            MasukHariIniCard(data)
            PenangananDonutCard(data)
            EscCleanLandCard(data, viewModel)
        }
    }
}

// Card 1: Timbulan Sampah
@Composable
fun TimbulanSampahCard(data: DashboardMetrics) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                GeoSlateBorder,
                RoundedCornerShape(16.dp)
            )
            .shadow(1.dp, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "waste bin indicator",
                    tint = Color(0xFF22D3EE), // Soft cyan icon
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "+2.4%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6EE7B7) // emerald-300 high contrast Green
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Timbulan Sampah",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = GeoSlateTextSecondary // Slate-400
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = String.format("%.0f", data.wasteTonnage),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE5B842) // Elegant soft gold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "ton",
                    fontSize = 12.sp,
                    color = GeoSlateTextSecondary,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

// Card 2: Laporan Masuk Hari Ini
@Composable
fun MasukHariIniCard(data: DashboardMetrics) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                GeoSlateBorder,
                RoundedCornerShape(16.dp)
            )
            .shadow(1.dp, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Feedback,
                    contentDescription = "alerts report icon",
                    tint = Color(0xFFFBBF24), // Elegant amber gold icon
                    modifier = Modifier.size(18.dp)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0x26F97316)) // translucent dark orange
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${data.unresolvedReportsToday} Pending",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDBA74) // orange-300 high contrast
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Masuk Hari Ini",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = GeoSlateTextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = data.totalReportsToday.toString(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE5B842) // Elegant soft gold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "lpr",
                    fontSize = 12.sp,
                    color = GeoSlateTextSecondary,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

// Card 3: Penanganan Donut (Live interactive completion chart inline layout)
@Composable
fun PenangananDonutCard(data: DashboardMetrics) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                GeoSlateBorder,
                RoundedCornerShape(16.dp)
            )
            .shadow(1.dp, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(40.dp)
            ) {
                val animatedVal by animateFloatAsState(
                    targetValue = data.resolutionRatePercent.toFloat() / 100f,
                    animationSpec = tween(500)
                )
                Canvas(modifier = Modifier.size(36.dp)) {
                    drawArc(
                        color = Color(0x26FFFFFF), // Translucent tracks
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF22D3EE), // Glowing soft cyan progress
                        startAngle = -90f,
                        sweepAngle = animatedVal * 360f,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${data.resolutionRatePercent}%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE5B842) // Elegant soft gold
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = "Penanganan",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = GeoSlateTextSecondary
                )
                Text(
                    text = "Selesai",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White // stark white label
                )
            }
        }
    }
}

// Card 4: Indeks ESC Clean Land (Responsive rating matching amber theme spec)
@Composable
fun EscCleanLandCard(data: DashboardMetrics, viewModel: DashboardViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                GeoSlateBorder,
                RoundedCornerShape(16.dp)
            )
            .shadow(1.dp, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0x26E5B842)) // Translucent soft gold
            ) {
                Icon(
                    imageVector = Icons.Default.StarHalf,
                    contentDescription = "esc rating star",
                    tint = Color(0xFFE5B842), // Elegant soft gold
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = "ESC Index",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = GeoSlateTextSecondary
                )
                Text(
                    text = String.format("%.1f", data.cleanLandIndex),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE5B842) // Elegant soft gold value
                )
            }
        }
    }
}

// ==========================================
// DOUBLE-COLUMN CHARTS: HORIZONTAL BARS & TPS RADIAL GAUGE
// ==========================================

@Composable
fun ChartsSection(viewModel: DashboardViewModel) {
    val configuration = LocalConfiguration.current
    val useMultiColumn = configuration.screenWidthDp >= 800

    if (useMultiColumn) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(modifier = Modifier.weight(1.1f)) {
                SubdistrictReportsChart(viewModel)
            }
            Box(modifier = Modifier.weight(0.9f)) {
                TpsStatusGaugeCard(viewModel)
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SubdistrictReportsChart(viewModel)
            TpsStatusGaugeCard(viewModel)
        }
    }
}

// Chart 1: Laporan Per Kelurahan (Horizontal graduated performance colors)
@Composable
fun SubdistrictReportsChart(viewModel: DashboardViewModel) {
    val dataList by viewModel.subdistrictReports.collectAsState()
    val filter by viewModel.timeframeFilter.collectAsState()
    
    var isDropdownExpanded by remember { mutableStateOf(false) }
    val dropdownItems = listOf("Minggu Ini", "Bulan Ini", "Sore Ini")

    Card(
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GeoSlateBorder, RoundedCornerShape(24.dp))
            .shadow(1.dp, RoundedCornerShape(24.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Laporan Per Kelurahan",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White // Stark White Title
                )

                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.12f)) // Translucent glass tag
                            .clickable { isDropdownExpanded = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = filter,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE5B842) // Gold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = "Expand timeframe selector",
                            tint = Color(0xFFE5B842),
                            modifier = Modifier.size(12.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false },
                        modifier = Modifier.background(Color(0xFF1E293B)) // slate-800
                    ) {
                        dropdownItems.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(text = item, fontSize = 13.sp, color = Color.White) },
                                onClick = {
                                    viewModel.setTimeframeFilter(item)
                                    isDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            val maxReports = dataList.maxOfOrNull { it.reportCount } ?: 100
            
            dataList.forEach { report ->
                val fraction = report.reportCount.toFloat() / maxReports.toFloat()
                
                // Sophisticated deep navy blues, teals, and gold palette
                val barColor = when {
                    fraction >= 0.8f -> Color(0xFFE5B842) // Deep luxury gold
                    fraction >= 0.5f -> Color(0xFF0F766E) // Deep teal
                    else -> Color(0xFF22D3EE) // Soft teal/cyan
                }

                val animatedWidth by animateFloatAsState(
                    targetValue = fraction,
                    animationSpec = tween(600)
                )

                Column(modifier = Modifier.padding(vertical = 5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = report.subdistrictName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8) // Soft slate text
                        )
                        Text(
                            text = "${report.reportCount} Laporan",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White // stark white count
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f)) // very dark backing
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedWidth)
                                .clip(CircleShape)
                                .background(barColor)
                        )
                    }
                }
            }
        }
    }
}

// Chart 2: Status TPS Kota Kendari (Multi-colored Segmented Progress Group)
@Composable
fun TpsConcentricGauge(
    tersediaPercent: Float, // e.g. 0.74f
    hampirPercent: Float,   // e.g. 0.16f
    penuhPercent: Float,    // e.g. 0.10f
    totalTps: Int
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(150.dp)
    ) {
        Canvas(modifier = Modifier.size(140.dp)) {
            val strokeWidth = 8.dp.toPx()
            val canvasSize = size.minDimension
            
            // Ring 1 (Outer) - Tersedia (e.g., cyan/teal)
            val r1 = (canvasSize - strokeWidth) / 2
            drawCircle(
                color = Color(0xFF1E293B).copy(alpha = 0.5f),
                radius = r1,
                style = Stroke(width = strokeWidth)
            )
            drawArc(
                color = Color(0xFF22D3EE), // bright cyan
                startAngle = -90f,
                sweepAngle = tersediaPercent * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                size = androidx.compose.ui.geometry.Size(r1 * 2, r1 * 2),
                topLeft = androidx.compose.ui.geometry.Offset((size.width - r1 * 2) / 2, (size.height - r1 * 2) / 2)
            )

            // Ring 2 (Middle) - Hampir (e.g., solid blue)
            val r2 = r1 - strokeWidth - 6.dp.toPx()
            drawCircle(
                color = Color(0xFF1E293B).copy(alpha = 0.5f),
                radius = r2,
                style = Stroke(width = strokeWidth)
            )
            drawArc(
                color = Color(0xFF3B82F6), // solid blue
                startAngle = -90f,
                sweepAngle = hampirPercent * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                size = androidx.compose.ui.geometry.Size(r2 * 2, r2 * 2),
                topLeft = androidx.compose.ui.geometry.Offset((size.width - r2 * 2) / 2, (size.height - r2 * 2) / 2)
            )

            // Ring 3 (Inner) - Penuh (e.g., golden yellow arc)
            val r3 = r2 - strokeWidth - 6.dp.toPx()
            drawCircle(
                color = Color(0xFF1E293B).copy(alpha = 0.5f),
                radius = r3,
                style = Stroke(width = strokeWidth)
            )
            drawArc(
                color = Color(0xFFE5B842), // golden yellow
                startAngle = -90f,
                sweepAngle = penuhPercent * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                size = androidx.compose.ui.geometry.Size(r3 * 2, r3 * 2),
                topLeft = androidx.compose.ui.geometry.Offset((size.width - r3 * 2) / 2, (size.height - r3 * 2) / 2)
            )
        }

        // Center stark white text: "TOTAL TPS 937"
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$totalTps",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = "UNIT TPS",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8),
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun TpsStatusGaugeCard(viewModel: DashboardViewModel) {
    val tps by viewModel.tpsStatus.collectAsState()

    Card(
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GeoSlateBorder, RoundedCornerShape(24.dp))
            .shadow(1.dp, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "STATUS TPS KOTA KENDARI",
                        fontSize = 11.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Live Monitoring",
                        fontSize = 9.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable { viewModel.triggerExportSimulation() }
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Download tps status report",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // The Concentric Gauge
            TpsConcentricGauge(
                tersediaPercent = tps.tersediaPercent.toFloat() / 100f,
                hampirPercent = tps.hampirPenuhPercent.toFloat() / 100f,
                penuhPercent = tps.penuhPercent.toFloat() / 100f,
                totalTps = tps.totalTps
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Breakdown labels with high-contrast colored dots & concentric ring alignment
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Column 1: Tersedia (Cyan)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF22D3EE)))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Tersedia", fontSize = 10.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium)
                    }
                    Text(text = "${tps.tersediaPercent}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                // Column 2: Hampir (Blue)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF3B82F6)))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Hampir", fontSize = 10.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium)
                    }
                    Text(text = "${tps.hampirPenuhPercent}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                // Column 3: Penuh (Gold)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFE5B842)))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Penuh", fontSize = 10.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Medium)
                    }
                    Text(text = "${tps.penuhPercent}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// ==========================================
// DATA TABLE: SKOR KEBERSIHAN PER KELURAHAN
// ==========================================

@Composable
fun SubdistrictCleanTable(viewModel: DashboardViewModel) {
    val rawEntries by viewModel.tableEntries.collectAsState()
    val activeCol by viewModel.sortedColumn.collectAsState()
    val ascDir by viewModel.sortAscending.collectAsState()
    
    val pageNum by viewModel.currentPage.collectAsState()
    val pSize = viewModel.pageSize

    val totalPages = (rawEntries.size + pSize - 1) / pSize
    val pagedEntries = rawEntries.drop(pageNum * pSize).take(pSize)

    Card(
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GeoSlateBorder, RoundedCornerShape(24.dp))
            .shadow(1.dp, RoundedCornerShape(24.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Skor Kebersihan per Kelurahan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White // Stark White Title
                )
                
                Text(
                    text = "Lihat Semua >",
                    fontSize = 12.sp,
                    color = Color(0xFFE5B842), // Elegant soft gold link
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { viewModel.selectTab(DashboardTab.KELURAHAN) }
                        .padding(4.dp)
                        .testTag("lihat_semua_link")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                Column {
                    Row(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.08f)) // translucent row header
                            .padding(vertical = 12.dp, horizontal = 8.dp)
                    ) {
                        TableHeaderItem(label = "Kelurahan", "name", activeCol, ascDir, 140.dp) { viewModel.sortTable(it) }
                        TableHeaderItem(label = "Jumlah TPS", "tpsCount", activeCol, ascDir, 100.dp) { viewModel.sortTable(it) }
                        TableHeaderItem(label = "Laporan Masuk", "reportsIn", activeCol, ascDir, 110.dp) { viewModel.sortTable(it) }
                        TableHeaderItem(label = "Laporan Selesai", "reportsDone", activeCol, ascDir, 120.dp) { viewModel.sortTable(it) }
                        TableHeaderItem(label = "Respons Time", "responseTimeHours", activeCol, ascDir, 110.dp) { viewModel.sortTable(it) }
                        TableHeaderItem(label = "Status", "status", activeCol, ascDir, 120.dp) { viewModel.sortTable(it) }
                    }

                    if (pagedEntries.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Tidak ada data kelurahan ditemukan", color = Color(0xFF94A3B8), fontSize = 13.sp)
                        }
                    } else {
                        pagedEntries.forEachIndexed { idx, entry ->
                            val isEven = idx % 2 == 0
                            Row(
                                modifier = Modifier
                                    .background(if (isEven) Color(0x0FFFFFFF) else Color.Transparent) // glass alternating
                                    .padding(vertical = 12.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(entry.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.width(140.dp))
                                Text(entry.tpsCount.toString(), fontSize = 13.sp, color = Color(0xFFE2E8F0), modifier = Modifier.width(100.dp), textAlign = TextAlign.Center)
                                Text(entry.reportsIn.toString(), fontSize = 13.sp, color = Color(0xFFE2E8F0), modifier = Modifier.width(110.dp), textAlign = TextAlign.Center)
                                Text(entry.reportsDone.toString(), fontSize = 13.sp, color = Color(0xFFE2E8F0), modifier = Modifier.width(120.dp), textAlign = TextAlign.Center)
                                Text("${entry.responseTimeHours} jam", fontSize = 13.sp, color = Color(0xFFE2E8F0), modifier = Modifier.width(110.dp), textAlign = TextAlign.Center)
                                
                                // Glassmorphic translucent status badges
                                val (lblBg, lblText) = when (entry.status) {
                                    "Baik" -> Pair(Color(0x2610B981), Color(0xFF6EE7B7)) // Translucent Green
                                    "Cukup" -> Pair(Color(0x26F59E0B), Color(0xFFFCD34D)) // Translucent Amber
                                    else -> Pair(Color(0x26EF4444), Color(0xFFFCA5A5)) // Translucent Red
                                }
                                Box(
                                    modifier = Modifier
                                        .width(120.dp)
                                        .padding(end = 12.dp)
                                        .align(Alignment.CenterVertically)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(lblBg)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                            .align(Alignment.Center)
                                    ) {
                                        Text(entry.status, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = lblText)
                                    }
                                }
                            }
                            Divider(color = Color.White.copy(alpha = 0.08f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Halaman ${pageNum + 1} dari $totalPages",
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8), // slate-400
                    fontWeight = FontWeight.Medium
                )

                Row {
                    TextButton(
                        enabled = pageNum > 0,
                        onClick = { viewModel.setPage(pageNum - 1) }
                    ) {
                        Text("Sebelumnya", fontWeight = FontWeight.Bold, color = if (pageNum > 0) Color(0xFFE5B842) else Color.Gray)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    TextButton(
                        enabled = pageNum < totalPages - 1,
                        onClick = { viewModel.setPage(pageNum + 1) }
                    ) {
                        Text("Berikutnya", fontWeight = FontWeight.Bold, color = if (pageNum < totalPages - 1) Color(0xFFE5B842) else Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun TableHeaderItem(
    label: String,
    colKey: String,
    activeCol: String,
    ascDir: Boolean,
    width: androidx.compose.ui.unit.Dp,
    onSortClick: (String) -> Unit
) {
    val isActive = activeCol == colKey
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .width(width)
            .clickable { onSortClick(colKey) }
            .padding(horizontal = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (isActive) Color(0xFFE5B842) else Color(0xFF94A3B8),
            textAlign = TextAlign.Center
        )
        if (isActive) {
            Icon(
                imageVector = if (ascDir) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                contentDescription = "Sort direction",
                tint = Color(0xFFE5B842),
                modifier = Modifier
                    .size(12.dp)
                    .padding(start = 2.dp)
            )
        }
    }
}

// ==========================================
// SCREEN 2: INTERACTIVE MAP SANDBOX UI
// ==========================================

@Composable
fun MapScreen(viewModel: DashboardViewModel, isWideScreen: Boolean = true) {
    val bins by viewModel.mapTpsBins.collectAsState()
    val statusSummary by viewModel.tpsStatus.collectAsState()
    var selectedBin by remember { mutableStateOf<DashboardViewModel.MapTpsBin?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isWideScreen) 16.dp else 12.dp)
            .then(if (isWideScreen) Modifier.statusBarsPadding() else Modifier)
    ) {
        Text("Peta Live Monitor TPS Kota Kendari", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = DlhkGreenPrimary)
        Text("Ketuk sensor TPS merah terdekat untuk simulasi pengosongan tumpukan sampah", fontSize = 11.sp, color = GeoSlateTextSecondary)

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            InfoCapsule(title = "TOTAL", value = statusSummary.totalTps.toString(), color = Color.Gray, modifier = Modifier.weight(1f))
            InfoCapsule(title = "AMAN", value = "${statusSummary.tersediaCount}", color = Color(0xFF10B981), modifier = Modifier.weight(1f))
            InfoCapsule(title = "HAMPIR", value = "${statusSummary.hampirPenuhCount}", color = Color(0xFFF97316), modifier = Modifier.weight(1f))
            InfoCapsule(title = "PENUH", value = "${statusSummary.penuhCount}", color = Color(0xFFF43F5E), modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.85f) // Magnificent, tall portrait/square map layout
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF020617)) // Slate-950 obsidian dark land
                    .border(1.dp, GeoSlateBorder, RoundedCornerShape(24.dp))
            ) {
                // Draw Kendari City Land, Bay, and Infrastructure
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // a) Draw scenic hill/mount gradients in the top-left (Hutan Raya Nipanipa / Kendari Barat Hills)
                    drawRect(
                        brush = androidx.compose.ui.graphics.Brush.radialGradient(
                            colors = listOf(Color(0xFF064E3B).copy(alpha = 0.35f), Color.Transparent),
                            center = androidx.compose.ui.geometry.Offset(0f, 0f),
                            radius = size.width * 0.7f
                        ),
                        topLeft = androidx.compose.ui.geometry.Offset(0f, 0f),
                        size = size
                    )

                    // b) Draw scenic landscape greenery for Kantor Gubernur Anduonohu in south-east
                    drawCircle(
                        brush = androidx.compose.ui.graphics.Brush.radialGradient(
                            colors = listOf(Color(0xFF064E3B).copy(alpha = 0.25f), Color.Transparent),
                            radius = size.width * 0.45f
                        ),
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.75f, size.height * 0.65f)
                    )

                    // 1. Draw Teluk Kendari (Kendari Bay/Gulf)
                    val bayPath = androidx.compose.ui.graphics.Path().apply {
                        // North bank of the bay
                        moveTo(size.width, size.height * 0.26f)
                        cubicTo(
                            size.width * 0.78f, size.height * 0.20f,
                            size.width * 0.48f, size.height * 0.34f,
                            size.width * 0.15f, size.height * 0.36f
                        )
                        // West-most curved end of Kendari Bay (Pantai Kendari area)
                        quadraticTo(
                            size.width * 0.05f, size.height * 0.42f,
                            size.width * 0.15f, size.height * 0.48f
                        )
                        // South bank of the bay
                        cubicTo(
                            size.width * 0.48f, size.height * 0.44f,
                            size.width * 0.78f, size.height * 0.34f,
                            size.width, size.height * 0.40f
                        )
                        lineTo(size.width, size.height * 0.26f)
                        close()
                    }
                    
                    // Draw bay water - deep navy blue
                    drawPath(
                        path = bayPath,
                        color = Color(0xFF1E3A8A).copy(alpha = 0.95f) // Deep Navy water
                    )
                    
                    // Draw water shoreline borders for high visual contrast - glowing cyan shore
                    drawPath(
                        path = bayPath,
                        color = Color(0xFF06B6D4).copy(alpha = 0.5f), // Cyan shore glow
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // 1b. Draw Pulau Bungkutoko (Island at mouth of the bay)
                    drawRoundRect(
                        color = Color(0xFF020617),
                        topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.82f, size.height * 0.26f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.12f, size.height * 0.09f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0xFF06B6D4).copy(alpha = 0.4f),
                        topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.82f, size.height * 0.26f),
                        size = androidx.compose.ui.geometry.Size(size.width * 0.12f, size.height * 0.09f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                        style = Stroke(width = 1.2.dp.toPx())
                    )

                    // 2. Draw Sungai Wanggu (Wanggu River flowing from South-West/Lepo-Lepo to Bay)
                    val riverPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * 0.12f, size.height) // South-West border
                        cubicTo(
                            size.width * 0.25f, size.height * 0.85f,
                            size.width * 0.18f, size.height * 0.70f,
                            size.width * 0.32f, size.height * 0.58f
                        )
                        quadraticTo(
                            size.width * 0.36f, size.height * 0.52f,
                            size.width * 0.28f, size.height * 0.45f // empties into the bay
                        )
                    }
                    drawPath(
                        path = riverPath,
                        color = Color(0xFF1D4ED8).copy(alpha = 0.6f), // Deep blue river
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // 3. Draw By Pass / Coastal Ring Road (Jalan Edi Sabara & H. Alala)
                    val bypassPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * 0.15f, size.height * 0.30f)
                        lineTo(size.width * 0.12f, size.height * 0.41f)
                        quadraticTo(
                            size.width * 0.40f, size.height * 0.50f,
                            size.width * 0.70f, size.height * 0.43f
                        )
                    }
                    drawPath(
                        path = bypassPath,
                        color = Color(0xFF475569), // Slate road
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // 4. Draw Boulevard Ahmad Yani / Jl. Brigjen Yoenoes (Spine connects north to Baruga at bottom)
                    val ahmadYaniPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * 0.20f, size.height * 0.22f) // Mandonga North
                        lineTo(size.width * 0.20f, size.height * 0.45f) // Junction 
                        lineTo(size.width * 0.25f, size.height * 0.65f) // Kadia / Wua-Wua
                        lineTo(size.width * 0.22f, size.height * 0.84f) // Lepo-Lepo
                        lineTo(size.width * 0.16f, size.height * 0.98f) // Baruga South-most
                    }
                    drawPath(
                        path = ahmadYaniPath,
                        color = Color(0xFF475569),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // 5. Draw Jl. M.T. Haryono (Arterial connecting Wua-Wua to Kambu/UHO Campus)
                    val mtHaryonoPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * 0.25f, size.height * 0.65f) // Wua-wua intersection
                        quadraticTo(
                            size.width * 0.42f, size.height * 0.60f,
                            size.width * 0.58f, size.height * 0.62f  // Kambu connection
                        )
                    }
                    drawPath(
                        path = mtHaryonoPath,
                        color = Color(0xFF334155),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // 6. Draw Jl. H.E.A Mokodompit (Kampus UHO bypass going south-west to DI Panjaitan)
                    val uhoPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * 0.58f, size.height * 0.62f)
                        lineTo(size.width * 0.52f, size.height * 0.78f)
                        quadraticTo(
                            size.width * 0.46f, size.height * 0.85f,
                            size.width * 0.23f, size.height * 0.83f
                        )
                    }
                    drawPath(
                        path = uhoPath,
                        color = Color(0xFF334155),
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // 7. Draw Jembatan Bahteramas (Bold spanning bridge crossing the bay mouth)
                    drawLine(
                        color = Color(0xFFF43F5E), // Solid Rose Bridge
                        start = androidx.compose.ui.geometry.Offset(size.width * 0.78f, size.height * 0.16f),
                        end = androidx.compose.ui.geometry.Offset(size.width * 0.78f, size.height * 0.38f),
                        strokeWidth = 6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

            // 5. Aesthetic Geo-Location Labels overlaid on the map
            Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                // Teluk Kendari Label
                Text(
                    text = "TELUK KENDARI",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF22D3EE), // bright glowing cyan
                    letterSpacing = 1.5.sp,
                    modifier = Modifier
                        .align(androidx.compose.ui.BiasAlignment(0.12f, -0.25f))
                        .background(Color(0xFF0F172A).copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                
                // Jembatan Bahteramas Label
                Text(
                    text = "Jembatan Bahteramas",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFDA4AF), // rose-300
                    modifier = Modifier
                        .align(androidx.compose.ui.BiasAlignment(0.85f, -0.66f))
                        .background(Color(0xFF1E293B).copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )

                // North District Label
                Text(
                    text = "KEC. MANDONGA",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFE2E8F0), // stark light slate
                    letterSpacing = 0.5.sp,
                    modifier = Modifier
                        .align(androidx.compose.ui.BiasAlignment(-0.7f, -0.7f))
                        .background(Color(0xFF0F172A).copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )

                // Campus East District Label
                Text(
                    text = "KEC. KAMBU (UHO)",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFE2E8F0), 
                    letterSpacing = 0.5.sp,
                    modifier = Modifier
                        .align(androidx.compose.ui.BiasAlignment(-0.05f, 0.35f))
                        .background(Color(0xFF0F172A).copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )

                // East District Label
                Text(
                    text = "KEC. POASIA",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFE2E8F0), 
                    letterSpacing = 0.5.sp,
                    modifier = Modifier
                        .align(androidx.compose.ui.BiasAlignment(0.8f, 0.15f))
                        .background(Color(0xFF0F172A).copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )

                 // West District Label
                Text(
                    text = "KEC. KADIA / WUA-WUA",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFE2E8F0), 
                    letterSpacing = 0.5.sp,
                    modifier = Modifier
                        .align(androidx.compose.ui.BiasAlignment(-0.75f, -0.05f))
                        .background(Color(0xFF0F172A).copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )

                // Lepo-Lepo District Label
                Text(
                    text = "KEC. LEPO-LEPO",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFE2E8F0),
                    letterSpacing = 0.5.sp,
                    modifier = Modifier
                        .align(androidx.compose.ui.BiasAlignment(-0.70f, 0.58f))
                        .background(Color(0xFF0F172A).copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )

                // Baruga District Label
                Text(
                    text = "KEC. BARUGA",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFE2E8F0),
                    letterSpacing = 0.5.sp,
                    modifier = Modifier
                        .align(androidx.compose.ui.BiasAlignment(-0.65f, 0.90f))
                        .background(Color(0xFF0F172A).copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                )

                // Sungai Wanggu Label
                Text(
                    text = "S. WANGGU",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF60A5FA), // light blue
                    modifier = Modifier
                        .align(androidx.compose.ui.BiasAlignment(-0.25f, 0.75f))
                        .background(Color(0xFF1E293B).copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                )

                // Pulau Bungkutoko Label
                Text(
                    text = "P. BUNGKUTOKO",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34D399), // mint island tint
                    modifier = Modifier
                        .align(androidx.compose.ui.BiasAlignment(0.92f, -0.36f))
                        .background(Color(0xFF0F172A).copy(alpha = 0.70f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            // 6. Interactive TPS Bins Overlay (Single Box containing all relative pins)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                bins.forEach { bin ->
                    val pinColor = when {
                        bin.fillLevelPercent >= 85 -> Color(0xFFF43F5E) // rose-500 red
                        bin.fillLevelPercent >= 50 -> Color(0xFFF97316) // orange-500
                        else -> Color(0xFF10B981) // emerald-500
                    }

                    Box(
                        modifier = Modifier
                            .align(
                                androidx.compose.ui.BiasAlignment(
                                    horizontalBias = bin.latitudeOffset,
                                    verticalBias = bin.longitudeOffset
                                )
                            )
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(pinColor.copy(alpha = 0.12f))
                            .border(
                                2.dp,
                                if (selectedBin?.id == bin.id) Color.White else pinColor,
                                CircleShape
                            )
                            .clickable { selectedBin = bin }
                            .testTag("map_pin_${bin.id.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = bin.name,
                            tint = pinColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Legend Information Panel
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A).copy(alpha = 0.85f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .border(1.dp, GeoSlateBorder, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("STATUS TPS MONITOR", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF10B981)))
                        Text(" Tersedia (<50%)", fontSize = 9.sp, modifier = Modifier.padding(start = 6.dp), color = Color(0xFFCBD5E1))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFF97316)))
                        Text(" Hampir Penuh (50-85%)", fontSize = 9.sp, modifier = Modifier.padding(start = 6.dp), color = Color(0xFFCBD5E1))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFF43F5E)))
                        Text(" Penuh (>=85%)", fontSize = 9.sp, modifier = Modifier.padding(start = 6.dp), color = Color(0xFFCBD5E1))
                    }
                }
            }
        }
    }

        Spacer(modifier = Modifier.height(14.dp))

        selectedBin?.let { bin ->
            Card(
                colors = CardDefaults.cardColors(containerColor = LightSurface),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, GeoSlateBorder, RoundedCornerShape(24.dp))
                    .shadow(1.dp, RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(bin.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                            Text("Kecamatan Kelurahan: ${bin.subdistrict}", fontSize = 12.sp, color = Color(0xFF94A3B8))
                        }
                        
                        IconButton(onClick = { selectedBin = null }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close description", tint = Color.LightGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Kelebaran Pengisian Sensor Bins:", fontSize = 12.sp, color = Color.White, modifier = Modifier.weight(1f))
                        Text(
                            text = "${bin.fillLevelPercent}%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (bin.fillLevelPercent >= 85) Color(0xFFF43F5E) else Color(0xFFE5B842)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = bin.fillLevelPercent.toFloat() / 100f,
                        color = if (bin.fillLevelPercent >= 85) Color.Red else DlhkGreenPrimary,
                        trackColor = Color.LightGray.copy(alpha = 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (bin.fillLevelPercent >= 50) {
                        Button(
                            onClick = {
                                viewModel.cleanTpsBin(bin.id)
                                selectedBin = bin.copy(fillLevelPercent = 5)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DlhkGreenPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("clean_tps_button")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Clean")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("KIRIM ARMADA KOSONGKAN SEKARANG", fontWeight = FontWeight.ExtraBold)
                        }
                    } else {
                        Text(
                            text = "✔️ Status Aman. Pengambilan terjadwal berkala.",
                            fontSize = 11.sp,
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } ?: Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Pilih salah satu ikon tong sampah di atas untuk berinteraksi", fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun InfoCapsule(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .border(0.5.dp, color.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "$title:",
                fontSize = 10.sp,
                color = if (color == Color.Gray) Color(0xFF94A3B8) else color.copy(alpha = 0.9f),
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = value,
                fontSize = 11.sp,
                color = if (color == Color.Gray) Color.White else color,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

// ==========================================
// SCREEN 3: REPORTS & ADUAN MASUK FEED + SUBMIT FORM
// ==========================================

@Composable
fun ReportsScreen(viewModel: DashboardViewModel, isWideScreen: Boolean = true) {
    val reports by viewModel.activeReports.collectAsState()
    var filterType by remember { mutableStateOf("Semua") }
    var showFormDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isWideScreen) 16.dp else 12.dp)
            .then(if (isWideScreen) Modifier.statusBarsPadding() else Modifier)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = "Daftar Pengaduan Masuk", 
                    fontSize = 20.sp, 
                    fontWeight = FontWeight.Bold, 
                    color = DlhkGreenPrimary
                )
                Text(
                    text = "Sensor armada dan portal aduan digital dari warga", 
                    fontSize = 11.sp, 
                    color = GeoSlateTextSecondary
                )
            }

            Button(
                onClick = { showFormDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DlhkGreenPrimary,
                    contentColor = OnPrimaryGreen
                ),
                shape = CircleShape, // Perfectly styled pill-shape
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .testTag("add_report_button")
                    .height(38.dp) // Exquisitely proportioned compact button height
            ) {
                Icon(
                    imageVector = Icons.Default.Add, 
                    contentDescription = "Add",
                    modifier = Modifier.size(16.dp),
                    tint = OnPrimaryGreen
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Buat Aduan", 
                    fontWeight = FontWeight.ExtraBold, 
                    fontSize = 12.sp,
                    letterSpacing = 0.2.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        val chips = listOf("Semua", "Belum Diproses", "Dalam Proses", "Selesai")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            chips.forEach { chip ->
                val isSelected = chip == filterType
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) DlhkGreenPrimary else Color.White.copy(alpha = 0.08f))
                        .border(1.dp, if (isSelected) Color.Transparent else GeoSlateBorder, RoundedCornerShape(12.dp))
                        .clickable { filterType = chip }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = chip,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) OnPrimaryGreen else Color(0xFFCBD5E1)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        val filteredList = if (filterType == "Semua") reports else reports.filter { it.status == filterType }

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Feedback, contentDescription = "No reports", tint = Color.LightGray, modifier = Modifier.size(64.dp))
                    Text("Tidak ada aduan berkategori \"$filterType\"", color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredList) { report ->
                    ReportFeedItem(
                        report = report,
                        onStatusChange = { id, text -> viewModel.updateReportStatus(id, text) }
                    )
                }
            }
        }
    }

    if (showFormDialog) {
        CreateReportFormDialog(
            onDismiss = { showFormDialog = false },
            onSubmit = { sub, d, urg, nt ->
                viewModel.createTrashReport(sub, d, urg, nt)
                showFormDialog = false
            }
        )
    }
}

@Composable
fun ReportFeedItem(
    report: TrashReport,
    onStatusChange: (String, String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(12.dp))
            .testTag("report_item_${report.id.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(DlhkGreenSecondary.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = report.reporterName.take(1),
                            color = DlhkGreenPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(report.reporterName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(report.timestamp, fontSize = 10.sp, color = Color.Gray)
                    }
                }

                val urgColor = when (report.urgency) {
                    "Tinggi" -> Color(0xFFD32F2F)
                    "Sedang" -> Color(0xFFE65100)
                    else -> Color(0xFF2E7D32)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(urgColor.copy(alpha = 0.12f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(report.urgency, fontSize = 10.sp, color = urgColor, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            
            Text(
                text = "Kelurahan: ${report.subdistrictName}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = DlhkGreenPrimary
            )
            
            Text(
                text = report.locationDescription,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 4.dp),
                color = Color.Black
            )

            if (report.notes.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(DlhkBgLight)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Catatan Tambahan: ${report.notes}",
                        fontSize = 11.sp,
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val statusTextBg = when (report.status) {
                    "Selesai" -> SoftGreen
                    "Dalam Proses" -> SoftOrange
                    else -> SoftRed
                }
                val statusTextColor = when (report.status) {
                    "Selesai" -> DarkGreenText
                    "Dalam Proses" -> DarkOrangeText
                    else -> DarkRedText
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusTextBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(report.status, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = statusTextColor)
                }

                Row {
                    if (report.status == "Belum Diproses") {
                        Button(
                            onClick = { onStatusChange(report.id, "Dalam Proses") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF6C00)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("process_report_${report.id.lowercase()}")
                        ) {
                            Text("Tangani", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else if (report.status == "Dalam Proses") {
                        Button(
                            onClick = { onStatusChange(report.id, "Selesai") },
                            colors = ButtonDefaults.buttonColors(containerColor = DlhkGreenPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("finish_report_${report.id.lowercase()}")
                        ) {
                            Text("Selesaikan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text("✔️ Selesai ditangani", fontSize = 12.sp, color = DarkGreenText, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CreateReportFormDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit
) {
    val subdistricts = listOf("Anduonohu", "Poasia", "Lepo-Lepo", "Korumba", "Wundumbatu", "Kambu", "Baruga")
    var selectedSub by remember { mutableStateOf(subdistricts[0]) }
    var locationInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var urgencyOption by remember { mutableStateOf("Sedang") }

    var isMenuExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = LightSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GeoSlateBorder, RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Aduan Penumpukan Sampah",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = DlhkGreenPrimary
                )
                Text(
                    text = "Masukkan detail lokasi dan kategori agar tim segera dikoordinasikan.",
                    fontSize = 12.sp,
                    color = GeoSlateTextSecondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Text("Kelurahan", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, GeoSlateBorder, RoundedCornerShape(8.dp))
                            .clickable { isMenuExpanded = true }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedSub, fontSize = 14.sp, color = Color.White)
                        Icon(Icons.Default.ArrowDownward, contentDescription = "dropdown", tint = DlhkGreenPrimary, modifier = Modifier.size(16.dp))
                    }

                    DropdownMenu(
                        expanded = isMenuExpanded,
                        onDismissRequest = { isMenuExpanded = false },
                        modifier = Modifier.background(Color(0xFF1E293B))
                    ) {
                        subdistricts.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s, color = Color.White) },
                                onClick = {
                                    selectedSub = s
                                    isMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Text("Deskripsi Lokasi / Temuan Sampah", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                OutlinedTextField(
                    value = locationInput,
                    onValueChange = { locationInput = it },
                    placeholder = { Text("Contoh: Jalan MT Haryono depan Indomaret, meluap ke badan trotoar...", fontSize = 13.sp, color = GeoSlateTextSecondary.copy(alpha = 0.7f)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color.White.copy(alpha = 0.04f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.04f),
                        focusedBorderColor = DlhkGreenPrimary,
                        unfocusedBorderColor = GeoSlateBorder,
                        focusedLabelColor = DlhkGreenPrimary,
                        unfocusedLabelColor = GeoSlateTextSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 12.dp)
                        .testTag("form_desc_input"),
                    shape = RoundedCornerShape(8.dp)
                )

                Text("Tingkat Urgensi", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val urgencies = listOf("Rendah", "Sedang", "Tinggi")
                    urgencies.forEach { u ->
                        val active = urgencyOption == u
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) DlhkGreenPrimary else Color.White.copy(alpha = 0.08f))
                                .border(1.dp, if (active) Color.Transparent else GeoSlateBorder, RoundedCornerShape(8.dp))
                                .clickable { urgencyOption = u }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = u,
                                fontWeight = FontWeight.Bold,
                                color = if (active) OnPrimaryGreen else GeoSlateTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Text("Catatan khusus / Instruksi Armada", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    placeholder = { Text("Instruksi tambahan bagi kru lapangan (Opsional)", fontSize = 13.sp, color = GeoSlateTextSecondary.copy(alpha = 0.7f)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color.White.copy(alpha = 0.04f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.04f),
                        focusedBorderColor = DlhkGreenPrimary,
                        unfocusedBorderColor = GeoSlateBorder,
                        focusedLabelColor = DlhkGreenPrimary,
                        unfocusedLabelColor = GeoSlateTextSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 20.dp)
                        .testTag("form_notes_input"),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal", color = GeoSlateTextSecondary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        enabled = locationInput.isNotBlank(),
                        onClick = { onSubmit(selectedSub, locationInput, urgencyOption, noteInput) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DlhkGreenPrimary,
                            contentColor = OnPrimaryGreen,
                            disabledContainerColor = DlhkGreenPrimary.copy(alpha = 0.3f),
                            disabledContentColor = OnPrimaryGreen.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("submit_form_button")
                    ) {
                        Text("Kirim Laporan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 4: OFFICERS KINERJA PETUGAS ROSTER
// ==========================================

@Composable
fun OfficersScreen(viewModel: DashboardViewModel, isWideScreen: Boolean = true) {
    val crewList by viewModel.officers.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isWideScreen) 16.dp else 12.dp)
            .then(if (isWideScreen) Modifier.statusBarsPadding() else Modifier)
    ) {
        Text("Pemantauan Kinerja Petugas", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DlhkGreenPrimary)
        Text("Daftar kru aktif armada penyapu jalan dan mobil angkut sampah Kota Kendari", fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari supir/pakar sersan...", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "search icon") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_officer_input"),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        val filteredCrew = if (searchQuery.isBlank()) crewList else crewList.filter {
            it.name.contains(searchQuery, ignoreCase = true) || it.role.contains(searchQuery, ignoreCase = true)
        }

        if (filteredCrew.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("Tidak ada petugas bernama \"$searchQuery\"", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredCrew) { crew ->
                    OfficerRowCard(crew, onCall = {
                        viewModel.addNotification(
                            "Instruksi Terkirim",
                            "Sinyal panggilan darurat radio dikirim ke petugas ${crew.name} (${crew.role})"
                        )
                    })
                }
            }
        }
    }
}

@Composable
fun OfficerRowCard(crew: OfficerPerformance, onCall: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = LightSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .background(DlhkGreenPrimary.copy(alpha = 0.15f))
            ) {
                Text(
                    text = crew.name.take(1),
                    color = DlhkGreenPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(crew.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    
                    val statusDotColor = when (crew.currentStatus) {
                        "Aktif" -> Color(0xFF2E7D32)
                        "Istirahat" -> Color(0xFFEF6C00)
                        else -> Color.Gray
                    }
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusDotColor))
                }
                Text(crew.role, fontSize = 11.sp, color = Color.Gray)
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Tugas: ${crew.tasksCompleted} Selesai", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Text("Respon: ${crew.avgResponseMinutes} mnt", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = "rating", tint = Color(0xFFFBC02D), modifier = Modifier.size(12.dp))
                        Text(" ${crew.rating}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            IconButton(onClick = onCall) {
                Icon(Icons.Default.Notifications, contentDescription = "call officer radio dispatcher", tint = DlhkGreenPrimary)
            }
        }
    }
}

// ==========================================
// SCREEN 5: SUBDISTRICT KELURAHAN DETAIL VIEW
// ==========================================

@Composable
fun SubdistrictDetailsScreen(viewModel: DashboardViewModel, isWideScreen: Boolean = true) {
    val listEntries by viewModel.tableEntries.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isWideScreen) 16.dp else 12.dp)
            .then(if (isWideScreen) Modifier.statusBarsPadding() else Modifier)
    ) {
        Text("Daftar Skor Detail Kelurahan", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DlhkGreenPrimary)
        Text("Ketuk tombol aduan selesai untuk menyelesaikan seluruh tumpukan aduan kotoran daerah", fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(listEntries) { entry ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = LightSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(entry.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DlhkGreenPrimary)
                            
                            val (bg, txtColor) = when (entry.status) {
                                "Baik" -> Pair(SoftGreen, DarkGreenText)
                                "Cukup" -> Pair(SoftOrange, DarkOrangeText)
                                else -> Pair(SoftRed, DarkRedText)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(bg)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(entry.status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = txtColor)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            DetailMiniGrid(title = "Jumlah TPS", value = entry.tpsCount.toString())
                            DetailMiniGrid(title = "Aduan Masuk", value = entry.reportsIn.toString())
                            DetailMiniGrid(title = "Diselesaikan", value = entry.reportsDone.toString())
                            DetailMiniGrid(title = "Laju Respons", value = "${entry.responseTimeHours}j")
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (entry.reportsIn > entry.reportsDone) {
                            Button(
                                onClick = { viewModel.resolveReportsForSubdistrict(entry.name) },
                                colors = ButtonDefaults.buttonColors(containerColor = DlhkGreenPrimary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .testTag("resolve_subdistrict_${entry.name.lowercase()}")
                            ) {
                                Text("Selesaikan Semua Aduan Wilayah Ini", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text(
                                "✔️ Semua aduan wilayah ini dalam kondisi terselesaikan.",
                                fontSize = 11.sp,
                                color = DarkGreenText,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailMiniGrid(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, fontSize = 10.sp, color = Color.Gray)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
    }
}

// ==========================================
// SCREEN 6: EXPORT EKSPOR DATA PANEL
// ==========================================

@Composable
fun ExportScreen(viewModel: DashboardViewModel, isWideScreen: Boolean = true) {
    var fileTypeSelection by remember { mutableStateOf("CSV") }
    val isRunning by viewModel.exportResultToast.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isWideScreen) 16.dp else 12.dp)
            .then(if (isWideScreen) Modifier.statusBarsPadding() else Modifier),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Download,
            contentDescription = "Export portal logo",
            tint = DlhkGreenPrimary,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("Menu Ekspor Laporan Monitoring Sampah", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DlhkGreenPrimary)
        Text("Dapatkan rekapitulasi data kebersihan untuk andil evaluasi lanjutan", fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = LightSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .width(400.dp)
                .shadow(4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Format Berkas", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val formats = listOf("CSV", "PDF", "XLSX")
                    formats.forEach { form ->
                        val selected = fileTypeSelection == form
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) DlhkGreenPrimary else DlhkBgLight)
                                .clickable { fileTypeSelection = form }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = form,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else Color.DarkGray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Text("Rentang Waktu Laporan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 24.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DlhkBgLight)
                        .padding(12.dp)
                ) {
                    Text("Juni 2026 (01/06/2026 s.d 07/06/2026)", fontSize = 13.sp, color = Color.Black)
                }

                Button(
                    onClick = { viewModel.triggerExportSimulation() },
                    colors = ButtonDefaults.buttonColors(containerColor = DlhkGreenPrimary),
                    enabled = isRunning == null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("download_export_button")
                ) {
                    if (isRunning != null) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(Icons.Default.Download, contentDescription = "Download button")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("UNDUH FILE SEKARANG", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

// ==========================================
// SCREEN 7: GENERAL SETTINGS ENVIRONMENT
// ==========================================

@Composable
fun SettingsScreen(viewModel: DashboardViewModel, isWideScreen: Boolean = true) {
    val kpiMetrics by viewModel.metrics.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isWideScreen) 16.dp else 12.dp)
            .then(if (isWideScreen) Modifier.statusBarsPadding() else Modifier)
    ) {
        Text("Konfigurasi Portal & Sensor", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DlhkGreenPrimary)
        Text("Atur ambang batas peringatan sistem sensor TPS dinamis Kendari", fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = LightSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Konfigurasi Nilai Indeks Kebersihan ESC",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DlhkGreenPrimary
                )
                Text(
                    text = "Gunakan slider di bawah ini untuk melihat adaptasi visual bintang rating dan label dynamic status dashboard",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Text(
                    text = "Skor ESC: ${String.format("%.1f", kpiMetrics.cleanLandIndex)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Slider(
                    value = kpiMetrics.cleanLandIndex.toFloat(),
                    onValueChange = { viewModel.setCleanLandIndex(it.toDouble()) },
                    valueRange = 30f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = DlhkGreenPrimary,
                        activeTrackColor = DlhkGreenPrimary
                    ),
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .testTag("index_adjustment_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("30.0 (Darurat)", fontSize = 10.sp, color = Color.Gray)
                    Text("70.0 (Baik)", fontSize = 10.sp, color = Color.Gray)
                    Text("100.0 (Sempurna)", fontSize = 10.sp, color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = LightSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Informasi Hak Akses Admin",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DlhkGreenPrimary
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                Text("Monitoring Sampah Kota Kendari", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Sistem Integrasi IoT Sensor Armada & Bank Sampah Kendari", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        viewModel.addNotification(
                            "Sensor Diralibrasi",
                            "Sistem sensor IoT di 937 TPS berhasil dikalibrasi penuh dengan satelit."
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DlhkGreenPrimary),
                    modifier = Modifier.testTag("calibrate_sensor_button")
                ) {
                    Text("Simulasi Kalibrasi Mikrokontroler Sensor TPS", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// OVERLAYS: NOTIFICATION DRAWER & PROFILE MODAL
// ==========================================

@Composable
fun NotificationTrayPanel(
    viewModel: DashboardViewModel,
    onDismiss: () -> Unit
) {
    val items by viewModel.notificationList.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.markNotificationsRead()
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)), // High contrast Slate-800
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .width(360.dp)
                .height(450.dp)
                .border(1.dp, GeoSlateBorder, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, contentDescription = "notifs", tint = DlhkGreenPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Notifikasi Masuk", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "close", tint = Color.White)
                    }
                }

                Divider(color = GeoSlateBorder, modifier = Modifier.padding(vertical = 8.dp))

                if (items.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Tidak ada notifikasi sistem", color = GeoSlateTextSecondary, fontSize = 12.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (!item.isRead) Color(0xFF0F172A) else Color.Transparent)
                                    .padding(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (!item.isRead) DlhkGreenPrimary else Color.Transparent)
                                        .align(Alignment.CenterVertically)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(item.description, fontSize = 11.sp, color = GeoSlateTextSecondary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(item.timestamp, fontSize = 9.sp, color = Color.Gray)
                                }
                                
                                IconButton(
                                    onClick = { viewModel.deleteNotification(item.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "delete notification", tint = GeoSlateTextSecondary, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


