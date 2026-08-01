package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GameUiState
import com.example.data.models.BuyMultiplierMode
import com.example.data.models.StationData
import com.example.ui.theme.EcoBatteryRed
import com.example.ui.theme.EcoDarkCardBorder
import com.example.ui.theme.EcoDarkSurface
import com.example.ui.theme.EcoDarkSurfaceVariant
import com.example.ui.theme.EcoEWastePurple
import com.example.ui.theme.EcoGlassBlue
import com.example.ui.theme.EcoMetalGold
import com.example.ui.theme.EcoPlasticGreen
import com.example.ui.theme.EcoPrimaryGreen
import com.example.ui.theme.EcoSecondaryGold
import com.example.ui.theme.EcoSolarCyan
import com.example.util.FormatUtils

@Composable
fun StationsTabContent(
    state: GameUiState,
    onUpgradeStation: (String) -> Unit,
    onToggleBuyMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("stations_tab_content")
    ) {
        // Buy multiplier toggle bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RECYCLING STATIONS",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            // Mode selector pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(EcoDarkSurfaceVariant)
                    .border(1.dp, EcoDarkCardBorder, RoundedCornerShape(20.dp))
                    .clickable { onToggleBuyMode() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BUY MULTIPLIER: ",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = state.buyMultiplierMode.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = EcoSecondaryGold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(state.stations, key = { it.id }) { station ->
                StationCard(
                    station = station,
                    playerCash = state.playerCash,
                    buyMode = state.buyMultiplierMode,
                    globalMultiplier = state.upgrades.filter { it.isPurchased }.fold(1.0) { acc, u -> acc * u.multiplier },
                    onUpgrade = { onUpgradeStation(station.id) }
                )
            }
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun StationCard(
    station: StationData,
    playerCash: Double,
    buyMode: BuyMultiplierMode,
    globalMultiplier: Double,
    onUpgrade: () -> Unit
) {
    val upgradeCost = station.calculateUpgradeCost(buyMode.count)
    val canAfford = playerCash >= upgradeCost
    val currentIncome = station.calculateCurrentIncome(globalMultiplier)

    val stationColor = Color(station.themeColorHex)
    val icon = getStationIcon(station.iconType)

    // Milestone calculation (e.g. 25, 50, 100)
    val nextMilestone = when {
        station.currentLevel < 25 -> 25
        station.currentLevel < 50 -> 50
        station.currentLevel < 100 -> 100
        station.currentLevel < 200 -> 200
        else -> ((station.currentLevel / 100) + 1) * 100
    }
    val milestoneProgress = (station.currentLevel.toFloat() / nextMilestone.toFloat()).coerceIn(0f, 1f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("station_card_${station.id}"),
        colors = CardDefaults.cardColors(containerColor = EcoDarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (station.currentLevel > 0) stationColor.copy(alpha = 0.5f) else EcoDarkCardBorder
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Row 1: Icon, Name, Level Badge, Manager Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(stationColor.copy(alpha = 0.2f))
                            .border(1.dp, stationColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = station.name,
                            tint = stationColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = station.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            if (station.isAutomated) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Autorenew,
                                    contentDescription = "Automated",
                                    tint = EcoPrimaryGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = station.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                // Level badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(EcoDarkSurfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Lvl ${station.currentLevel}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (station.currentLevel > 0) EcoPrimaryGreen else Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Row 2: Milestone progress bar
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Milestone Bonus: Lvl $nextMilestone",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${(milestoneProgress * 100).toInt()}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = stationColor
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { milestoneProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = stationColor,
                    trackColor = EcoDarkSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Row 3: Current output & Upgrade button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "OUTPUT RATE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "${FormatUtils.formatCurrency(currentIncome)}/s",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (station.currentLevel > 0) EcoPrimaryGreen else Color.Gray
                    )
                }

                Button(
                    onClick = onUpgrade,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = stationColor,
                        contentColor = Color.Black,
                        disabledContainerColor = EcoDarkSurfaceVariant,
                        disabledContentColor = Color.Gray
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("upgrade_station_${station.id}")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (station.currentLevel == 0) "UNLOCK (${buyMode.name})" else "UPGRADE (${buyMode.name})",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = FormatUtils.formatCurrency(upgradeCost),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

fun getStationIcon(type: String): ImageVector {
    return when (type) {
        "PLASTIC" -> Icons.Default.Autorenew
        "GLASS" -> Icons.Default.Speed
        "METAL" -> Icons.Default.PrecisionManufacturing
        "EWASTE" -> Icons.Default.Memory
        "BATTERY" -> Icons.Default.BatteryChargingFull
        "SOLAR" -> Icons.Default.SolarPower
        else -> Icons.Default.Shield
    }
}
