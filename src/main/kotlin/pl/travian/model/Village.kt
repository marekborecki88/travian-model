package pl.travian.model

import pl.travian.model.spec.BuildingLevelSpecResult
import pl.travian.model.spec.BuildingSpecProvider

class Village(
    val name: String,
    val seconds: Long = 0,
    val resources: Resources,
    val warehouse: Int = 800,
    val granary: Int = 800,
    val buildingsMap: Map<Int, Building>
) {

    companion object {
        fun create4444(name: String, resources: Resources, buildingsMap: Map<Int, Building>): Village {
            return Village(
                name = name,
                resources = resources,
                buildingsMap = buildingsMap
            )
        }
    }

    fun buildingPossibilities(
        type: BuildingType,
        specProvider: BuildingSpecProvider
    ): List<BuildingPossibility> {
        val buildings: List<Pair<Int?, Int>> = buildingsMap
            .filter { it.value.type == type }
            .map { (slotIndex, building) -> slotIndex to building.level }
            .ifEmpty { listOf(null to 0) }
        val productionPerHour = villageProductionPerHour(specProvider)

        return buildings.mapNotNull { (slotIndex, currentLevel) ->
            val nextLevel = currentLevel + 1
            val spec = specProvider.specLevelFor(type, nextLevel)

            when (spec) {
                is BuildingLevelSpecResult.NotSpecified -> null
                is BuildingLevelSpecResult.Found -> {
                    val missingPrerequisites = spec.prerequisites.filter { prerequisite ->
                        buildingsMap.values.none { building ->
                            building.type == prerequisite.type && building.level >= prerequisite.level
                        }
                    }
                    val reasons = buildList {
                        if (missingPrerequisites.isNotEmpty()) {
                            add(BuildingPossibility.BlockReason.MissingBuildings(missingPrerequisites))
                        }
                        if (!(resources canAfford spec.cost)) {
                            val missing = spec.cost.shortfallComparedTo(resources)
                            add(
                                BuildingPossibility.BlockReason.InsufficientResources(
                                    required = spec.cost,
                                    available = resources,
                                    missing = missing,
                                    cause = resourceShortageCause(spec.cost, missing, productionPerHour),
                                )
                            )
                        }
                    }

                    BuildingPossibility.fromReasons(
                        slotIndex = slotIndex,
                        type = type,
                        targetLevel = nextLevel,
                        reasons = reasons,
                    )
                }
            }

        }
    }

    private fun villageProductionPerHour(specProvider: BuildingSpecProvider): Resources =
        buildingsMap.values
            .filter { building ->
                when (building.type) {
                    BuildingType.WOODCUTTER,
                    BuildingType.CLAY_PIT,
                    BuildingType.IRON_MINER,
                    BuildingType.CROP -> true

                    else -> false
                }
            }
            .fold(Resources(0, 0, 0, 0)) { production, building ->
                val spec = specProvider.specLevelFor(building.type, building.level)
                if (spec is BuildingLevelSpecResult.Found) {
                    production + spec.productionPerHour
                } else {
                    production
                }
            }

    private fun resourceShortageCause(
        required: Resources,
        missing: Resources,
        productionPerHour: Resources,
    ): BuildingPossibility.ResourceShortageCause {
        val missingWarehouseCapacity =
            (maxOf(required.lumber, required.clay, required.iron) - warehouse).coerceAtLeast(0)
        val missingGranaryCapacity = (required.crop - granary).coerceAtLeast(0)
        if (missingWarehouseCapacity > 0 || missingGranaryCapacity > 0) {
            return BuildingPossibility.ResourceShortageCause.StorageTooSmall(
                missingWarehouseCapacity = missingWarehouseCapacity,
                missingGranaryCapacity = missingGranaryCapacity,
            )
        }

        val shortages = listOf(
            Triple(Resource.LUMBER, missing.lumber, productionPerHour.lumber),
            Triple(Resource.CLAY, missing.clay, productionPerHour.clay),
            Triple(Resource.IRON, missing.iron, productionPerHour.iron),
            Triple(Resource.CROP, missing.crop, productionPerHour.crop),
        )
        if (missing.crop > 0 && productionPerHour.crop <= 0) {
            return BuildingPossibility.ResourceShortageCause.NonPositiveCropProduction
        }

        val (resource, secondsToWait) = shortages
            .filter { (_, amountMissing, _) -> amountMissing > 0 }
            .map { (resource, amountMissing, ratePerHour) ->
                check(ratePerHour > 0) { "$resource must have positive production" }
                val amount = ((amountMissing.toLong() * 3600 + ratePerHour - 1) / ratePerHour).toInt()
                resource to amount
            }
            .maxBy { it.second }

        return BuildingPossibility.ResourceShortageCause.WaitingForProduction(secondsToWait, resource)
    }

}