package com.example.data

import com.example.data.local.AppDatabase
import com.example.data.local.GameStateEntity
import com.example.data.local.ManagerEntity
import com.example.data.local.StationEntity
import com.example.data.local.UpgradeEntity
import com.example.data.models.GlobalUpgradeData
import com.example.data.models.ManagerData
import com.example.data.models.StationData

class GameRepository(private val db: AppDatabase) {

    private val dao = db.gameDao()

    suspend fun loadGameState(): GameStateEntity {
        return dao.getGameState() ?: GameStateEntity().also {
            dao.saveGameState(it)
        }
    }

    suspend fun saveGameState(state: GameStateEntity) {
        dao.saveGameState(state)
    }

    suspend fun loadStations(): List<StationData> {
        val savedStations = dao.getAllStations().associateBy { it.stationId }
        if (savedStations.isEmpty()) {
            val defaultEntities = DefaultGameData.INITIAL_STATIONS.map {
                StationEntity(it.id, it.currentLevel, it.isAutomated)
            }
            dao.saveStations(defaultEntities)
            return DefaultGameData.INITIAL_STATIONS
        }

        return DefaultGameData.INITIAL_STATIONS.map { defaultStation ->
            val saved = savedStations[defaultStation.id]
            if (saved != null) {
                defaultStation.copy(
                    currentLevel = saved.currentLevel,
                    isAutomated = saved.isAutomated
                )
            } else {
                defaultStation
            }
        }
    }

    suspend fun saveStation(station: StationData) {
        dao.saveStation(StationEntity(station.id, station.currentLevel, station.isAutomated))
    }

    suspend fun loadManagers(): List<ManagerData> {
        val savedManagers = dao.getAllManagers().associateBy { it.managerId }
        if (savedManagers.isEmpty()) {
            val defaultEntities = DefaultGameData.INITIAL_MANAGERS.map {
                ManagerEntity(it.id, it.isHired)
            }
            dao.saveManagers(defaultEntities)
            return DefaultGameData.INITIAL_MANAGERS
        }

        return DefaultGameData.INITIAL_MANAGERS.map { defaultManager ->
            val saved = savedManagers[defaultManager.id]
            if (saved != null) {
                defaultManager.copy(isHired = saved.isHired)
            } else {
                defaultManager
            }
        }
    }

    suspend fun saveManager(manager: ManagerData) {
        dao.saveManager(ManagerEntity(manager.id, manager.isHired))
    }

    suspend fun loadUpgrades(): List<GlobalUpgradeData> {
        val savedUpgrades = dao.getAllUpgrades().associateBy { it.upgradeId }
        if (savedUpgrades.isEmpty()) {
            val defaultEntities = DefaultGameData.INITIAL_UPGRADES.map {
                UpgradeEntity(it.id, it.isPurchased)
            }
            dao.saveUpgrades(defaultEntities)
            return DefaultGameData.INITIAL_UPGRADES
        }

        return DefaultGameData.INITIAL_UPGRADES.map { defaultUpg ->
            val saved = savedUpgrades[defaultUpg.id]
            if (saved != null) {
                defaultUpg.copy(isPurchased = saved.isPurchased)
            } else {
                defaultUpg
            }
        }
    }

    suspend fun saveUpgrade(upgrade: GlobalUpgradeData) {
        dao.saveUpgrade(UpgradeEntity(upgrade.id, upgrade.isPurchased))
    }

    suspend fun resetGameData() {
        dao.clearGameState()
        dao.clearStations()
        dao.clearManagers()
        dao.clearUpgrades()
    }
}
