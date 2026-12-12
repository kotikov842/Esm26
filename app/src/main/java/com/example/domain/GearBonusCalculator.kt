package com.example.domain

import com.example.data.local.CareerEntity
import com.example.data.model.EquipmentCategory
import com.example.data.model.EquipmentItem
import com.example.data.model.GameCatalog

data class GearBonuses(
    val aimBonus: Int = 0,
    val reflexBonus: Int = 0,
    val xpBonusPct: Int = 0,
    val energyRecoveryBonus: Int = 0,
    val streamIncomeBonus: Int = 0,
    val moraleResistBonus: Int = 0,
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
                ?: GameCatalog.equipmentCatalog.firstOrNull { it.category == cat && it.price == 0 }
            if (best != null) {
                bestByCategory[cat] = best
            }
        }

        return GearBonuses(
            aimBonus = bestByCategory.values.sumOf { it.aimBonus },
            reflexBonus = bestByCategory.values.sumOf { it.reflexBonus },
            xpBonusPct = bestByCategory.values.sumOf { it.xpBonusPct },
            energyRecoveryBonus = bestByCategory.values.sumOf { it.energyRecoveryBonus },
            streamIncomeBonus = bestByCategory.values.sumOf { it.streamIncomeBonus },
            moraleResistBonus = bestByCategory.values.sumOf { it.moraleResistBonus },
            activeByCategory = bestByCategory
        )
    }

    fun effectiveAim(career: CareerEntity, bonuses: GearBonuses = calculate(career)): Int {
        val fatigueMod = when {
            career.fatigue > 75 -> -8
            career.fatigue > 55 -> -4
            career.fatigue < 20 -> 2
            else -> 0
        }
        val tiltMod = -(career.tilt / 13)
        val flowMod = if (career.isInFlowState) 5 else 0
        val mechanicalCore = (career.aim * 0.55f + career.crosshairPlacement * 0.25f + career.sprayControl * 0.20f)
        return (mechanicalCore + bonuses.aimBonus + fatigueMod + tiltMod + flowMod).toInt().coerceIn(25, 99)
    }

    fun effectiveReflex(career: CareerEntity, bonuses: GearBonuses = calculate(career)): Int {
        val fatigueMod = if (career.fatigue > 70) -7 else if (career.fatigue < 20) 2 else 0
        val flowMod = if (career.isInFlowState) 4 else 0
        val raw = career.reflex * 0.72f + career.movement * 0.28f
        return (raw + bonuses.reflexBonus + fatigueMod + flowMod).toInt().coerceIn(25, 99)
    }

    fun effectiveCombatPower(career: CareerEntity, mapId: String): Int {
        val bonuses = calculate(career)
        val effAim = effectiveAim(career, bonuses)
        val effReflex = effectiveReflex(career, bonuses)
        val mapMastery = career.mapMasteryMap()[mapId] ?: 55

        val tacticalCore = career.gameSense * 0.34f + career.positioning * 0.24f +
            career.utility * 0.16f + career.communication * 0.14f + career.clutch * 0.12f
        val consistencyMod = (career.consistency - 55) * 0.10f
        val moraleMod = (career.morale - 60) * 0.10f
        val formMod = (career.form - 60) * 0.14f
        val mapBonus = (mapMastery - 55) * 0.16f
        val chemBonus = (career.teamChemistry - 55) * 0.12f
        val demoBonus = career.demoPrepBonus * 0.40f

        val base = effAim * 0.34f + effReflex * 0.24f + tacticalCore * 0.42f
        return (base + consistencyMod + moraleMod + formMod + mapBonus + chemBonus + demoBonus)
            .toInt()
            .coerceIn(32, 99)
    }
}
