package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_state")
data class GameStateEntity(
    @PrimaryKey val id: Int = 1,
    val playerCash: Double = 100.0,
    val lifetimeEarnings: Double = 100.0,
    val tapPower: Double = 1.0,
    val tapLevel: Int = 1,
    val boostEndTime: Long = 0L,
    val lastSavedTimestamp: Long = System.currentTimeMillis(),
    val totalTaps: Long = 0L,
    val totalItemsRecycled: Long = 0L,
    val activeZoneId: Int = 1,
    val isPermanentMultiplierActive: Boolean = false
)

@Entity(tableName = "stations")
data class StationEntity(
    @PrimaryKey val stationId: String,
    val currentLevel: Int,
    val isAutomated: Boolean
)

@Entity(tableName = "managers")
data class ManagerEntity(
    @PrimaryKey val managerId: String,
    val isHired: Boolean
)

@Entity(tableName = "upgrades")
data class UpgradeEntity(
    @PrimaryKey val upgradeId: String,
    val isPurchased: Boolean
)
