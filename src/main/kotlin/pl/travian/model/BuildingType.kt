package pl.travian.model

import kotlin.math.pow
import kotlin.math.roundToInt

enum class BuildingType(
    private val baseCost: Cost,
    private val multiplier: Double
) {
    MAIN_BUILDING(baseCost = Cost(70, 40, 60, 20), multiplier = 1.28),
    WOODCUTTER(baseCost = Cost(40, 100, 50, 60), multiplier = 1.67),
    WAREHOUSE(baseCost = Cost(130, 160, 90, 40), multiplier = 1.28);

    fun costForLevel(level: Int): Cost {
        val factor = multiplier.pow((level - 1).toDouble())
        return Cost(
            lumber = roundTo5(baseCost.lumber * factor),
            clay = roundTo5(baseCost.clay * factor),
            iron = roundTo5(baseCost.iron * factor),
            crop = roundTo5(baseCost.crop * factor)
        )
    }

    private fun roundTo5(value: Double): Int = ((value / 5.0).roundToInt() * 5)
}