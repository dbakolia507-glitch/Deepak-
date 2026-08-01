package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AdSimulationDialog
import com.example.ui.components.ManagersTabContent
import com.example.ui.components.OfflineReportDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.components.ShopBoostsTabContent
import com.example.ui.components.StationsTabContent
import com.example.ui.components.StatsDialog
import com.example.ui.components.TopHeaderBar
import com.example.ui.components.TrashTapHeroArea
import com.example.ui.components.UpgradesTabContent
import com.example.ui.theme.EcoDarkBackground
import com.example.ui.theme.EcoDarkSurface
import com.example.ui.theme.EcoPrimaryGreen
import com.example.ui.theme.EcoSecondaryGold

enum class GameTab(val title: String, val icon: ImageVector) {
    STATIONS("Stations", Icons.Default.PrecisionManufacturing),
    MANAGERS("Managers", Icons.Default.Badge),
    UPGRADES("Upgrades", Icons.Default.Science),
    SHOP("Boosts", Icons.Default.ShoppingBag)
}

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }

    if (!state.isInitialized) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(EcoDarkBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = EcoPrimaryGreen)
        }
        return
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = EcoDarkBackground,
        topBar = {
            TopHeaderBar(
                state = state,
                onOpenBoostShop = { selectedTab = 3 },
                onOpenStats = { viewModel.setShowStatsDialog(true) },
                onOpenSettings = { viewModel.setShowSettingsDialog(true) }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = EcoDarkSurface,
                contentColor = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("game_bottom_navigation")
            ) {
                GameTab.entries.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            selectedTextColor = EcoPrimaryGreen,
                            indicatorColor = EcoPrimaryGreen,
                            unselectedIconColor = Color.LightGray,
                            unselectedTextColor = Color.Gray
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Upper Tap Hero Area (Visible across tabs or pinned)
            TrashTapHeroArea(
                state = state,
                onTapTrash = { x, y -> viewModel.onTapTrashHeap(x, y) },
                onUpgradeTapPower = { viewModel.upgradeTapPower() }
            )

            // Tab Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (selectedTab) {
                    0 -> StationsTabContent(
                        state = state,
                        onUpgradeStation = { id -> viewModel.upgradeStation(id) },
                        onToggleBuyMode = { viewModel.toggleBuyMultiplierMode() }
                    )

                    1 -> ManagersTabContent(
                        state = state,
                        onHireManager = { id -> viewModel.hireManager(id) }
                    )

                    2 -> UpgradesTabContent(
                        state = state,
                        onBuyUpgrade = { id -> viewModel.purchaseGlobalUpgrade(id) }
                    )

                    3 -> ShopBoostsTabContent(
                        state = state,
                        onRequestBoostAd = { viewModel.request2xBoostAd() },
                        onBuyInstantCashPack = { tier -> viewModel.buyInstantCashPack(tier) },
                        onTogglePermanentMultiplier = { viewModel.togglePermanentMultiplier() }
                    )
                }
            }
        }
    }

    // Dialog Overlays
    state.offlineEarningsReport?.let { report ->
        OfflineReportDialog(
            report = report,
            onClaimStandard = { viewModel.claimOfflineEarnings(doubleReward = false) },
            onRequestDoubleAd = { viewModel.requestOfflineDoubleAd() }
        )
    }

    state.showAdSimulationDialog?.let { adInfo ->
        AdSimulationDialog(
            adInfo = adInfo,
            onDismiss = { viewModel.dismissAdDialog() }
        )
    }

    if (state.showStatsDialog) {
        StatsDialog(
            state = state,
            onDismiss = { viewModel.setShowStatsDialog(false) }
        )
    }

    if (state.showSettingsDialog) {
        SettingsDialog(
            onResetProgress = { viewModel.resetProgress() },
            onDismiss = { viewModel.setShowSettingsDialog(false) }
        )
    }
}
