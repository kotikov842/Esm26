package com.example.domain

import com.example.data.local.CareerEntity
import com.example.data.model.EquipmentCategory
import com.example.data.model.EquipmentItem
import com.example.data.model.GameCatalog

data class GearBonuses(
    val aimBonus: Int = 0,
    val reflexBonus: Int = 0,
    val energyRecoveryBonus: Int = 0,
    val streamIncomeBonus: Int = 0,
    val tiltResistBonus: Int = 0,
    val activeByCategory: Map<EquipmentCategory, EquipmentItem> = emptyMap()
)

object GearBonusCalculator {

    fun calculate(career: CareerEntity): GearBonuses {
        val owned = career.ownedEquipmentSet()
        val bestByCategory = mutableMapOf<EquipmentCategory, EquipmentItem>()

        EquipmentCategory.entries.forEach { cat ->
            val ownedInCat = GameCatalog.equipmentCatalog
                .filter { it.category == cat && it.id in owned }
            val best = ownedInCat.maxByOrNull { it.price }
                ?: GameCatalog.equipmentCatalog.first { it.category == cat }
            bestByCategory[cat] = best
        }

        return GearBonuses(
            aimBonus = bestByCategory.values.sumOf { it.aimBonus },
            reflexBonus = bestByCategory.values.sumOf { it.reflexBonus },
            energyRecoveryBonus = bestByCategory.values.sumOf { it.energyRecoveryBonus },
            streamIncomeBonus = bestByCategory.values.sumOf { it.streamIncomeBonus },
            tiltResistBonus = bestByCategory.values.sumOf { it.tiltResistBonus },
            activeByCategory = bestByCategory
        )
    }

    fun effectiveAim(career: CareerEntity, bonuses: GearBonuses = calculate(career)): Int {
        val energyMod = when {
            career.energy < 25 -> -8
            career.energy < 45 -> -4
            career.energy >= 80 -> 2
            else -> 0
        }
        val tiltMod = -(career.tilt / 12)
        val flowMod = if (career.isInFlowState) 6 else 0
        return (career.aim + bonuses.aimBonus + energyMod + tiltMod + flowMod).coerceIn(25, 99)
    }

    fun effectiveReflex(career: CareerEntity, bonuses: GearBonuses = calculate(career)): Int {
        val energyMod = if (career.energy < 30) -7 else if (career.energy >= 80) 2 else 0
        val flowMod = if (career.isInFlowState) 5 else 0
        return (career.reflex + bonuses.reflexBonus + energyMod + flowMod).coerceIn(25, 99)
    }

    fun effectiveCombatPower(career: CareerEntity, mapId: String): Int {
        val bonuses = calculate(career)
        val effAim = effectiveAim(career, bonuses)
        val effReflex = effectiveReflex(career, bonuses)
        val mapMastery = career.mapMasteryMap()[mapId] ?: 55
        val base = (effAim * 0.28f + effReflex * 0.22f + career.gameSense * 0.20f +
            career.utility * 0.10f + career.clutch * 0.10f + career.teamplay * 0.10f)
        val mapBonus = (mapMastery - 55) * 0.18f
        val chemBonus = (career.teamChemistry - 55) * 0.14f
        val demoBonus = career.demoPrepBonus * 0.45f
        return (base + mapBonus + chemBonus + demoBonus).toInt().coerceIn(35, 99)
    }
}
