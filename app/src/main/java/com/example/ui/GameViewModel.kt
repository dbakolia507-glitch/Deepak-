package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DefaultGameData
import com.example.data.GameRepository
import com.example.data.local.AppDatabase
import com.example.data.local.GameStateEntity
import com.example.data.models.BuyMultiplierMode
import com.example.data.models.EcoZoneData
import com.example.data.models.GlobalUpgradeData
import com.example.data.models.ManagerData
import com.example.data.models.StationData
import com.example.data.models.TapParticle
import com.example.util.FormatUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.pow

data class GameUiState(
    val playerCash: Double = 100.0,
    val lifetimeEarnings: Double = 100.0,
    val tapPower: Double = 1.0,
    val tapLevel: Int = 1,
    val stations: List<StationData> = emptyList(),
    val managers: List<ManagerData> = emptyList(),
    val upgrades: List<GlobalUpgradeData> = emptyList(),
    val ecoZones: List<EcoZoneData> = DefaultGameData.ECO_ZONES,
    val activeZoneId: Int = 1,
    val buyMultiplierMode: BuyMultiplierMode = BuyMultiplierMode.X1,
    val isBoostActive: Boolean = false,
    val boostRemainingSeconds: Long = 0L,
    val isPermanentMultiplierActive: Boolean = false,
    val offlineEarningsReport: OfflineReport? = null,
    val activeTapParticles: List<TapParticle> = emptyList(),
    val totalTaps: Long = 0L,
    val totalItemsRecycled: Long = 0L,
    val isInitialized: Boolean = false,
    val showStatsDialog: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val showAdSimulationDialog: AdSimulationInfo? = null
) {
    val totalIncomePerSecond: Double
        get() {
            var globalMult = 1.0
            upgrades.filter { it.isPurchased }.forEach { globalMult *= it.multiplier }
            
            val activeZone = ecoZones.find { it.id == activeZoneId }
            if (activeZone != null) globalMult *= activeZone.ecoBonusMultiplier

            if (isBoostActive) globalMult *= 2.0
            if (isPermanentMultiplierActive) globalMult *= 2.0

            return stations.filter { it.currentLevel > 0 }.sumOf {
                it.calculateCurrentIncome(globalMult)
            }
        }
}

data class OfflineReport(
    val secondsOffline: Long,
    val earnedCash: Double
)

data class AdSimulationInfo(
    val title: String,
    val description: String,
    val rewardAction: () -> Unit
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(AppDatabase.getDatabase(application))

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val particleIdGenerator = AtomicLong(0)
    private var boostEndTimeMillis: Long = 0L

    init {
        loadInitialData()
        startGameTicker()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val gameState = repository.loadGameState()
            val stations = repository.loadStations()
            val managers = repository.loadManagers()
            val upgrades = repository.loadUpgrades()

            val now = System.currentTimeMillis()
            val secondsOffline = ((now - gameState.lastSavedTimestamp) / 1000).coerceAtLeast(0)

            // Update eco zones
            val updatedZones = DefaultGameData.ECO_ZONES.map { zone ->
                zone.copy(unlocked = gameState.lifetimeEarnings >= zone.requiredLifetimeEarnings)
            }
            val bestZoneId = updatedZones.filter { it.unlocked }.maxOfOrNull { it.id } ?: 1

            // Calculate offline earnings if played before and time passed
            var report: OfflineReport? = null

            _uiState.update { state ->
                state.copy(
                    playerCash = gameState.playerCash,
                    lifetimeEarnings = gameState.lifetimeEarnings,
                    tapPower = gameState.tapPower,
                    tapLevel = gameState.tapLevel,
                    stations = stations,
                    managers = managers,
                    upgrades = upgrades,
                    ecoZones = updatedZones,
                    activeZoneId = bestZoneId,
                    totalTaps = gameState.totalTaps,
                    totalItemsRecycled = gameState.totalItemsRecycled,
                    isPermanentMultiplierActive = gameState.isPermanentMultiplierActive,
                    isInitialized = true
                )
            }

            boostEndTimeMillis = gameState.boostEndTime

            // Calculate offline income report
            val incomePerSec = _uiState.value.totalIncomePerSecond
            if (secondsOffline >= 10 && incomePerSec > 0) {
                val earned = secondsOffline * incomePerSec * 0.5 // 0.5x multiplier for offline balance
                report = OfflineReport(secondsOffline = secondsOffline, earnedCash = earned)
                _uiState.update { it.copy(offlineEarningsReport = report) }
            }
        }
    }

    private fun startGameTicker() {
        viewModelScope.launch {
            var saveCounter = 0
            while (true) {
                delay(200L) // tick every 200ms
                val now = System.currentTimeMillis()

                // Check 2x boost timer
                val boostRemainingSec = ((boostEndTimeMillis - now) / 1000).coerceAtLeast(0)
                val boostActive = boostRemainingSec > 0

                _uiState.update { state ->
                    val incomePerSec = state.totalIncomePerSecond
                    val tickIncome = incomePerSec * 0.2 // 200ms slice

                    val newCash = state.playerCash + tickIncome
                    val newLifetime = state.lifetimeEarnings + tickIncome
                    val newRecycled = state.totalItemsRecycled + (if (incomePerSec > 0) 1 else 0)

                    // Check if new Eco Zone unlocked
                    val updatedZones = state.ecoZones.map { zone ->
                        zone.copy(unlocked = newLifetime >= zone.requiredLifetimeEarnings)
                    }
                    val currentMaxZone = updatedZones.filter { it.unlocked }.maxOfOrNull { it.id } ?: state.activeZoneId

                    // Clean up expired tap particles (older than 1000ms)
                    val currentParticles = state.activeTapParticles.filter { now - it.createdAt < 1000L }

                    state.copy(
                        playerCash = newCash,
                        lifetimeEarnings = newLifetime,
                        isBoostActive = boostActive,
                        boostRemainingSeconds = boostRemainingSec,
                        ecoZones = updatedZones,
                        activeZoneId = currentMaxZone,
                        activeTapParticles = currentParticles,
                        totalItemsRecycled = newRecycled
                    )
                }

                // Save to Room database every 10 seconds (50 ticks)
                saveCounter++
                if (saveCounter >= 50) {
                    saveCounter = 0
                    saveCurrentStateToRoom()
                }
            }
        }
    }

    fun onTapTrashHeap(x: Float = 0f, y: Float = 0f) {
        val currentState = _uiState.value
        var boostMult = 1.0
        if (currentState.isBoostActive) boostMult *= 2.0
        if (currentState.isPermanentMultiplierActive) boostMult *= 2.0

        val earned = currentState.tapPower * boostMult

        // Add particle
        val newParticle = TapParticle(
            id = particleIdGenerator.incrementAndGet(),
            x = x,
            y = y,
            text = FormatUtils.formatCurrency(earned)
        )

        _uiState.update { state ->
            state.copy(
                playerCash = state.playerCash + earned,
                lifetimeEarnings = state.lifetimeEarnings + earned,
                totalTaps = state.totalTaps + 1,
                activeTapParticles = state.activeTapParticles + newParticle
            )
        }
    }

    fun upgradeTapPower() {
        val state = _uiState.value
        val cost = 10.0 * 1.25.pow(state.tapLevel.toDouble())
        if (state.playerCash >= cost) {
            _uiState.update { s ->
                s.copy(
                    playerCash = s.playerCash - cost,
                    tapLevel = s.tapLevel + 1,
                    tapPower = s.tapPower + (s.tapLevel * 1.5)
                )
            }
            saveCurrentStateToRoom()
        }
    }

    fun upgradeStation(stationId: String) {
        val state = _uiState.value
        val station = state.stations.find { it.id == stationId } ?: return
        val buyCount = state.buyMultiplierMode.count
        val cost = station.calculateUpgradeCost(buyCount)

        if (state.playerCash >= cost) {
            val updatedStations = state.stations.map { s ->
                if (s.id == stationId) {
                    val newLvl = s.currentLevel + buyCount
                    s.copy(currentLevel = newLvl)
                } else {
                    s
                }
            }

            _uiState.update { s ->
                s.copy(
                    playerCash = s.playerCash - cost,
                    stations = updatedStations
                )
            }

            val updatedStation = updatedStations.find { it.id == stationId }
            if (updatedStation != null) {
                viewModelScope.launch {
                    repository.saveStation(updatedStation)
                    saveCurrentStateToRoom()
                }
            }
        }
    }

    fun hireManager(managerId: String) {
        val state = _uiState.value
        val manager = state.managers.find { it.id == managerId } ?: return
        if (!manager.isHired && state.playerCash >= manager.hireCost) {
            val updatedManagers = state.managers.map { m ->
                if (m.id == managerId) m.copy(isHired = true) else m
            }
            // Automate corresponding station
            val updatedStations = state.stations.map { s ->
                if (s.id == manager.stationId) s.copy(isAutomated = true) else s
            }

            _uiState.update { s ->
                s.copy(
                    playerCash = s.playerCash - manager.hireCost,
                    managers = updatedManagers,
                    stations = updatedStations
                )
            }

            viewModelScope.launch {
                repository.saveManager(manager.copy(isHired = true))
                val station = updatedStations.find { it.id == manager.stationId }
                if (station != null) repository.saveStation(station)
                saveCurrentStateToRoom()
            }
        }
    }

    fun purchaseGlobalUpgrade(upgradeId: String) {
        val state = _uiState.value
        val upgrade = state.upgrades.find { it.id == upgradeId } ?: return
        if (!upgrade.isPurchased && state.playerCash >= upgrade.cost) {
            val updatedUpgrades = state.upgrades.map { u ->
                if (u.id == upgradeId) u.copy(isPurchased = true) else u
            }

            _uiState.update { s ->
                s.copy(
                    playerCash = s.playerCash - upgrade.cost,
                    upgrades = updatedUpgrades
                )
            }

            viewModelScope.launch {
                repository.saveUpgrade(upgrade.copy(isPurchased = true))
                saveCurrentStateToRoom()
            }
        }
    }

    fun toggleBuyMultiplierMode() {
        _uiState.update { state ->
            val nextMode = when (state.buyMultiplierMode) {
                BuyMultiplierMode.X1 -> BuyMultiplierMode.X10
                BuyMultiplierMode.X10 -> BuyMultiplierMode.X100
                BuyMultiplierMode.X100 -> BuyMultiplierMode.X1
            }
            state.copy(buyMultiplierMode = nextMode)
        }
    }

    fun request2xBoostAd() {
        _uiState.update { state ->
            state.copy(
                showAdSimulationDialog = AdSimulationInfo(
                    title = "2X Eco Turbo Boost",
                    description = "Watch a short sponsored clip to double ALL earnings ($/sec and Taps) for 5 Minutes!",
                    rewardAction = {
                        activate2xBoostMinutes(5)
                    }
                )
            )
        }
    }

    fun activate2xBoostMinutes(minutes: Int) {
        val addMs = minutes * 60 * 1000L
        val now = System.currentTimeMillis()
        boostEndTimeMillis = if (boostEndTimeMillis > now) boostEndTimeMillis + addMs else now + addMs

        _uiState.update { state ->
            state.copy(
                isBoostActive = true,
                showAdSimulationDialog = null
            )
        }
        saveCurrentStateToRoom()
    }

    fun claimOfflineEarnings(doubleReward: Boolean = false) {
        val report = _uiState.value.offlineEarningsReport ?: return
        val finalEarned = if (doubleReward) report.earnedCash * 2.0 else report.earnedCash

        _uiState.update { state ->
            state.copy(
                playerCash = state.playerCash + finalEarned,
                lifetimeEarnings = state.lifetimeEarnings + finalEarned,
                offlineEarningsReport = null,
                showAdSimulationDialog = if (doubleReward) null else state.showAdSimulationDialog
            )
        }
        saveCurrentStateToRoom()
    }

    fun requestOfflineDoubleAd() {
        val report = _uiState.value.offlineEarningsReport ?: return
        _uiState.update { state ->
            state.copy(
                showAdSimulationDialog = AdSimulationInfo(
                    title = "Double Offline Profits!",
                    description = "Watch a short ad to double your offline earnings from ${FormatUtils.formatCurrency(report.earnedCash)} to ${FormatUtils.formatCurrency(report.earnedCash * 2)}!",
                    rewardAction = {
                        claimOfflineEarnings(doubleReward = true)
                    }
                )
            )
        }
    }

    fun dismissOfflineReport() {
        claimOfflineEarnings(doubleReward = false)
    }

    fun buyInstantCashPack(tier: String) {
        val state = _uiState.value
        val currentIncomePerSec = state.totalIncomePerSecond.coerceAtLeast(10.0)

        val cashGrant = when (tier) {
            "MINI" -> currentIncomePerSec * 60 * 15 // 15 mins cash
            "MEGA" -> currentIncomePerSec * 3600 * 2 // 2 hours cash
            else -> currentIncomePerSec * 3600 * 12 // 12 hours cash
        }

        _uiState.update { s ->
            s.copy(
                showAdSimulationDialog = AdSimulationInfo(
                    title = "Instant Eco Grant ($tier)",
                    description = "Simulating Instant Cash Pack reward of ${FormatUtils.formatCurrency(cashGrant)}!",
                    rewardAction = {
                        _uiState.update { current ->
                            current.copy(
                                playerCash = current.playerCash + cashGrant,
                                lifetimeEarnings = current.lifetimeEarnings + cashGrant,
                                showAdSimulationDialog = null
                            )
                        }
                        saveCurrentStateToRoom()
                    }
                )
            )
        }
    }

    fun togglePermanentMultiplier() {
        _uiState.update { state ->
            val newState = !state.isPermanentMultiplierActive
            state.copy(isPermanentMultiplierActive = newState)
        }
        saveCurrentStateToRoom()
    }

    fun dismissAdDialog() {
        _uiState.update { it.copy(showAdSimulationDialog = null) }
    }

    fun setShowStatsDialog(show: Boolean) {
        _uiState.update { it.copy(showStatsDialog = show) }
    }

    fun setShowSettingsDialog(show: Boolean) {
        _uiState.update { it.copy(showSettingsDialog = show) }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetGameData()
            _uiState.update {
                GameUiState(
                    stations = DefaultGameData.INITIAL_STATIONS,
                    managers = DefaultGameData.INITIAL_MANAGERS,
                    upgrades = DefaultGameData.INITIAL_UPGRADES,
                    isInitialized = true
                )
            }
            saveCurrentStateToRoom()
        }
    }

    fun saveCurrentStateToRoom() {
        val state = _uiState.value
        viewModelScope.launch {
            repository.saveGameState(
                GameStateEntity(
                    id = 1,
                    playerCash = state.playerCash,
                    lifetimeEarnings = state.lifetimeEarnings,
                    tapPower = state.tapPower,
                    tapLevel = state.tapLevel,
                    boostEndTime = boostEndTimeMillis,
                    lastSavedTimestamp = System.currentTimeMillis(),
                    totalTaps = state.totalTaps,
                    totalItemsRecycled = state.totalItemsRecycled,
                    activeZoneId = state.activeZoneId,
                    isPermanentMultiplierActive = state.isPermanentMultiplierActive
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        saveCurrentStateToRoom()
    }
}
