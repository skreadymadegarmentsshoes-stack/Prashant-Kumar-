package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.*
import com.example.viewmodel.StudioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StudioDashboardScreen()
                }
            }
        }
    }
}

@Composable
fun StudioDashboardScreen() {
    val viewModel: StudioViewModel = viewModel()
    val configuration = LocalConfiguration.current
    val isTabletLayout = configuration.screenWidthDp >= 600

    // Define Navigation Tabs data
    val tabItems = listOf(
        NavigationTab("Workspace", Icons.Default.MovieFilter, "workspace_tab"),
        NavigationTab("AI Tools", Icons.Default.AutoAwesome, "ai_tools_tab"),
        NavigationTab("Analytics", Icons.Default.Insights, "analytics_tab"),
        NavigationTab("System Arch", Icons.Default.Dns, "system_arch_tab")
    )

    Scaffold(
        topBar = {
            StudioAppBar()
        },
        bottomBar = {
            if (!isTabletLayout) {
                NavigationBar(
                    containerColor = SleekSurface,
                    tonalElevation = 4.dp,
                    modifier = Modifier.border(width = 0.5.dp, color = SleekBorder)
                ) {
                    tabItems.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = viewModel.selectedTab == index,
                            onClick = {
                                viewModel.selectedTab = index
                                viewModel.addLog("Navigated to tab [${tab.title}]", "INTERFACE")
                            },
                            icon = { Icon(imageVector = tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SleekAccentHigh,
                                selectedTextColor = SleekAccentHigh,
                                indicatorColor = SleekAccentLow,
                                unselectedIconColor = SleekTextMuted,
                                unselectedTextColor = SleekTextMuted
                            ),
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tablet Side Navigation Rail (Adaptive implementation)
            if (isTabletLayout) {
                NavigationRail(
                    containerColor = SleekSurface,
                    header = {
                        Spacer(modifier = Modifier.height(8.dp))
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = "Logo icon",
                            tint = SleekAccentHigh,
                            modifier = Modifier.size(32.dp)
                        )
                    },
                    modifier = Modifier.border(width = 1.dp, color = SleekBorder)
                ) {
                    Spacer(modifier = Modifier.height(24.dp))
                    tabItems.forEachIndexed { index, tab ->
                        NavigationRailItem(
                            selected = viewModel.selectedTab == index,
                            onClick = {
                                viewModel.selectedTab = index
                                viewModel.addLog("Navigated to tab [${tab.title}]", "INTERFACE")
                            },
                            icon = { Icon(imageVector = tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = SleekAccentHigh,
                                selectedTextColor = SleekAccentHigh,
                                indicatorColor = SleekAccentLow,
                                unselectedIconColor = SleekTextMuted,
                                unselectedTextColor = SleekTextMuted
                            ),
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .testTag(tab.tag)
                        )
                    }
                }
            }

            // Main display pane containing tab composites
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                when (viewModel.selectedTab) {
                    0 -> ProjectTimelineEditor(viewModel)
                    1 -> AiToolsPanel(viewModel)
                    2 -> AnalyticsPanel(viewModel)
                    3 -> ArchExplorer(viewModel)
                }
            }
        }
    }
}

@Composable
fun StudioAppBar() {
    Surface(
        color = SleekSurface,
        border = BorderStroke(width = 0.5.dp, color = SleekBorder)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .height(64.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Brand Logotype
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "ClipDrop Bolt icon",
                        tint = SleekAccentHigh,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CLIPDROP AI HUBS",
                        color = SleekTextTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }

                // Center Model Indicators
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = SleekAccentLow,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, SleekAccentHigh)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            // Active flashing dot indicator
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(SleekActiveGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "GEMINI 3.5 FLASH",
                                color = SleekAccentHigh,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Surface(
                        color = Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, Color(0xFFEF9A9A))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "DEV SERVER SYNCED",
                                color = Color(0xFFC62828),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
            // Thin cyber divider line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(SleekBorder)
            )
        }
    }
}

data class NavigationTab(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val tag: String
)
