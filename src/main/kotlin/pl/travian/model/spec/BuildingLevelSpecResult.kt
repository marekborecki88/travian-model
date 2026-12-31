package pl.travian.model.spec

import pl.travian.model.Building
import pl.travian.model.Resources

sealed interface BuildingLevelSpecResult {
    data class Found(
        val cost: Resources,
        val constructionTime: Int,
        val population: Int,
        val culturePoint: Int,
        val prerequisites: List<Building>,
        val productionPerHour: Resources = Resources(0, 0, 0, 0),
    ): BuildingLevelSpecResult

    object NotSpecified: BuildingLevelSpecResult
}