package pl.travian.model.spec

import pl.travian.model.BuildingType

fun interface BuildingSpecProvider {
    fun specLevelFor(type: BuildingType, nextLevel: Int): BuildingLevelSpecResult
}