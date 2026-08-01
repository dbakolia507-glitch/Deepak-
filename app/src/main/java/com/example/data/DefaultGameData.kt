package com.example.data

import com.example.data.models.EcoZoneData
import com.example.data.models.GlobalUpgradeData
import com.example.data.models.ManagerData
import com.example.data.models.StationData

object DefaultGameData {

    val INITIAL_STATIONS = listOf(
        StationData(
            id = "plastic",
            name = "Plastic Crusher",
            currentLevel = 1,
            baseCost = 50.0,
            costMultiplier = 1.15,
            baseIncomePerLevel = 2.0,
            isAutomated = false,
            cycleTimeMs = 1000L,
            themeColorHex = 0xFF22C55E, // Vibrant Green
            description = "Shreds PET bottles & containers into reusable plastic pellets.",
            iconType = "PLASTIC"
        ),
        StationData(
            id = "glass",
            name = "Glass Melter",
            currentLevel = 0,
            baseCost = 250.0,
            costMultiplier = 1.15,
            baseIncomePerLevel = 12.0,
            isAutomated = false,
            cycleTimeMs = 1200L,
            themeColorHex = 0xFF3B82F6, // Vivid Blue
            description = "Crushes & melts cullet glass for high-grade eco containers.",
            iconType = "GLASS"
        ),
        StationData(
            id = "metal",
            name = "Metal Scrap Sorter",
            currentLevel = 0,
            baseCost = 1200.0,
            costMultiplier = 1.15,
            baseIncomePerLevel = 60.0,
            isAutomated = false,
            cycleTimeMs = 1500L,
            themeColorHex = 0xFFF59E0B, // Bright Gold
            description = "Magnetic induction separators sort aluminum & steel scrap.",
            iconType = "METAL"
        ),
        StationData(
            id = "electronics",
            name = "E-Waste Recycler",
            currentLevel = 0,
            baseCost = 8000.0,
            costMultiplier = 1.15,
            baseIncomePerLevel = 380.0,
            isAutomated = false,
            cycleTimeMs = 2000L,
            themeColorHex = 0xFFA855F7, // Deep Purple
            description = "Extracts copper, gold & silver micro-chips from circuit boards.",
            iconType = "EWASTE"
        ),
        StationData(
            id = "battery",
            name = "Lithium Reclaimer",
            currentLevel = 0,
            baseCost = 50000.0,
            costMultiplier = 1.15,
            baseIncomePerLevel = 2200.0,
            isAutomated = false,
            cycleTimeMs = 2500L,
            themeColorHex = 0xFFEF4444, // Vibrant Red
            description = "Reclaims cobalt, nickel & lithium ion battery cells safely.",
            iconType = "BATTERY"
        ),
        StationData(
            id = "solar",
            name = "Solar Cell Processor",
            currentLevel = 0,
            baseCost = 350000.0,
            costMultiplier = 1.15,
            baseIncomePerLevel = 15000.0,
            isAutomated = false,
            cycleTimeMs = 3000L,
            themeColorHex = 0xFF06B6D4, // Electric Cyan
            description = "Refines silicon wafers and ultra-pure solar glass for clean grid.",
            iconType = "SOLAR"
        )
    )

    val INITIAL_MANAGERS = listOf(
        ManagerData(
            id = "mgr_plastic",
            name = "Alex Green",
            title = "Crusher Operator",
            stationId = "plastic",
            hireCost = 500.0,
            isHired = false,
            avatarColorHex = 0xFF16A34A,
            perkText = "Automates Plastic Crusher"
        ),
        ManagerData(
            id = "mgr_glass",
            name = "Elena Glass",
            title = "Furnace Specialist",
            stationId = "glass",
            hireCost = 2500.0,
            isHired = false,
            avatarColorHex = 0xFF2563EB,
            perkText = "Automates Glass Melter"
        ),
        ManagerData(
            id = "mgr_metal",
            name = "Marcus Steel",
            title = "Magnetic Scrap Lead",
            stationId = "metal",
            hireCost = 15000.0,
            isHired = false,
            avatarColorHex = 0xFFD97706,
            perkText = "Automates Metal Scrap Sorter"
        ),
        ManagerData(
            id = "mgr_electronics",
            name = "Dr. Maya Tech",
            title = "Circuit Extraction Expert",
            stationId = "electronics",
            hireCost = 100000.0,
            isHired = false,
            avatarColorHex = 0xFF9333EA,
            perkText = "Automates E-Waste Recycler"
        ),
        ManagerData(
            id = "mgr_battery",
            name = "Rex Power",
            title = "Lithium Safety Chief",
            stationId = "battery",
            hireCost = 750000.0,
            isHired = false,
            avatarColorHex = 0xFFDC2626,
            perkText = "Automates Lithium Reclaimer"
        ),
        ManagerData(
            id = "mgr_solar",
            name = "Dr. Nova Sun",
            title = "Solar Grid Architect",
            stationId = "solar",
            hireCost = 5000000.0,
            isHired = false,
            avatarColorHex = 0xFF0891B2,
            perkText = "Automates Solar Cell Processor"
        )
    )

    val INITIAL_UPGRADES = listOf(
        GlobalUpgradeData(
            id = "upg_gloves",
            name = "Eco-Grip Gloves",
            description = "Doubles active tap value for manual collection.",
            cost = 150.0,
            multiplier = 2.0,
            isPurchased = false,
            iconType = "TAP"
        ),
        GlobalUpgradeData(
            id = "upg_conveyor",
            name = "High-Speed Belts",
            description = "+50% income across ALL recycling stations.",
            cost = 1000.0,
            multiplier = 1.5,
            isPurchased = false,
            iconType = "CONVEYOR"
        ),
        GlobalUpgradeData(
            id = "upg_ai_sorter",
            name = "Optical AI Sorter",
            description = "Doubles (2x) income for all recycling stations.",
            cost = 25000.0,
            multiplier = 2.0,
            isPurchased = false,
            iconType = "AI"
        ),
        GlobalUpgradeData(
            id = "upg_green_subsidy",
            name = "Government Eco Grant",
            description = "Boosts total factory profits by 2.5x.",
            cost = 200000.0,
            multiplier = 2.5,
            isPurchased = false,
            iconType = "SUBSIDY"
        ),
        GlobalUpgradeData(
            id = "upg_zero_waste",
            name = "Zero-Waste Initiative",
            description = "Triples (3x) all income from every active station.",
            cost = 5000000.0,
            multiplier = 3.0,
            isPurchased = false,
            iconType = "ZERO_WASTE"
        )
    )

    val ECO_ZONES = listOf(
        EcoZoneData(
            id = 1,
            name = "Junkyard Depot",
            requiredLifetimeEarnings = 0.0,
            unlocked = true,
            ecoBonusMultiplier = 1.0,
            subtitle = "Rustic sorting yard needing clean energy tech."
        ),
        EcoZoneData(
            id = 2,
            name = "Green Sorting Hub",
            requiredLifetimeEarnings = 10000.0,
            unlocked = false,
            ecoBonusMultiplier = 1.25,
            subtitle = "Paved sorting facility with eco conveyor belts."
        ),
        EcoZoneData(
            id = 3,
            name = "Eco-Tech Recycling Plant",
            requiredLifetimeEarnings = 250000.0,
            unlocked = false,
            ecoBonusMultiplier = 1.5,
            subtitle = "High-tech automated recycling facility."
        ),
        EcoZoneData(
            id = 4,
            name = "Zero-Waste Metropolis Citadel",
            requiredLifetimeEarnings = 5000000.0,
            unlocked = false,
            ecoBonusMultiplier = 2.0,
            subtitle = "Futuristic 100% clean circular economy megastructure."
        )
    )
}
