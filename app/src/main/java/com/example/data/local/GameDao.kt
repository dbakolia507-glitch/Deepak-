package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface GameDao {
    @Query("SELECT * FROM game_state WHERE id = 1 LIMIT 1")
    suspend fun getGameState(): GameStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGameState(state: GameStateEntity)

    @Query("SELECT * FROM stations")
    suspend fun getAllStations(): List<StationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveStation(station: StationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveStations(stations: List<StationEntity>)

    @Query("SELECT * FROM managers")
    suspend fun getAllManagers(): List<ManagerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveManager(manager: ManagerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveManagers(managers: List<ManagerEntity>)

    @Query("SELECT * FROM upgrades")
    suspend fun getAllUpgrades(): List<UpgradeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUpgrade(upgrade: UpgradeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUpgrades(upgrades: List<UpgradeEntity>)

    @Query("DELETE FROM game_state")
    suspend fun clearGameState()

    @Query("DELETE FROM stations")
    suspend fun clearStations()

    @Query("DELETE FROM managers")
    suspend fun clearManagers()

    @Query("DELETE FROM upgrades")
    suspend fun clearUpgrades()
}
