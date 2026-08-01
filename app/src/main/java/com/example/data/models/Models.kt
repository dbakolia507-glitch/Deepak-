package com.example.data.models

import androidx.compose.ui.graphics.Color
import kotlin.math.pow

data class StationData(
    val id: String,
    val name: String,
    val currentLevel: Int = 0,
    val baseCost: Double,
    val costMultiplier: Double = 1.15,
    val baseIncomePerLevel: Double,
    val isAutomated: Boolean = false,
    val cycleTimeMs: Long = 1000L,
    val themeColorHex: Long,
    val description: String,
    val iconType: String // e.g. "PLASTIC", "GLASS", "METAL", "EWASTE", "BATTERY", "SOLAR"
) {
    fun calculateUpgradeCost(buyCount: Int = 1): Double {
        var totalCost = 0.0
        val lvl = if (currentLevel == 0) 1 else currentLevel
        for (i in 0 until buyCount) {
            totalCost += baseCost * costMultiplier.pow((lvl - 1 + i).toDouble())
        }
        return totalCost
    }

    fun calculateCurrentIncome(globalMultiplier: Double = 1.0): Double {
        if (currentLevel <= 0) return 0.0
        val speedMultiplier = getMilestoneSpeedMultiplier()
        return currentLevel * baseIncomePerLevel * speedMultiplier * globalMultiplier
    }

    fun getMilestoneSpeedMultiplier(): Double {
        var mult = 1.0
        if (currentLevel >= 25) mult *= 2.0
        if (currentLevel >= 50) mult *= 2.0
        if (currentLevel >= 100) mult *= 2.5
        if (currentLevel >= 200) mult *= 3.0
        if (currentLevel >= 500) mult *= 5.0
        return mult
    }
}

data class ManagerData(
    val id: String,
    val name: String,
    val title: String,
    val stationId: String,
    val hireCost: Double,
    val isHired: Boolean = false,
    val avatarColorHex: Long,
    val perkText: String
)

data class GlobalUpgradeData(
    val id: String,
    val name: String,
    val description: String,
    val cost: Double,
    val multiplier: Double,
    val isPurchased: Boolean = false,
    val iconType: String
)

data class EcoZoneData(
    val id: Int,
    val name: String,
    val requiredLifetimeEarnings: Double,
    val unlocked: Boolean = false,
    val ecoBonusMultiplier: Double,
    val subtitle: String
)

data class TapParticle(
    val id: Long,
    val x: Float,
    val y: Float,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

enum class BuyMultiplierMode(val count: Int) {
    X1(1),
    X10(10),
    X100(100)
}
