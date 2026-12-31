package pl.travian.model

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import pl.travian.model.spec.BuildingLevelSpecResult
import pl.travian.model.spec.BuildingSpecProvider

class VillageTest : FunSpec({
    test("should report missing resources when village cannot afford an upgrade") {
        //given
        val village = Village(
            name = "TestVillage",
            resources = Resources(100, 30, 100, 10),
            buildingsMap = defaultResourceField()
                    + (26 to Building(BuildingType.MAIN_BUILDING, 1))
        )

        //when
        val possibilities = village.buildingPossibilities(BuildingType.MAIN_BUILDING, defaultSpecProvider())

        //then
        possibilities.shouldContainExactly(
            BuildingPossibility.Blocked(
                26,
                BuildingType.MAIN_BUILDING,
                2,
                listOf(
                    BuildingPossibility.BlockReason.InsufficientResources(
                        required = Resources(90, 50, 75, 25),
                        available = Resources(100, 30, 100, 10),
                        missing = Resources(0, 20, 0, 15),
                        cause = BuildingPossibility.ResourceShortageCause.WaitingForProduction(6000, Resource.CLAY)
                    )
                )
            )
        )
    }

    test("should report missing building prerequisites") {
        //given
        val prerequisite = Building(BuildingType.WOODCUTTER, 1)
        val village = Village(
            name = "TestVillage",
            resources = Resources(800, 800, 800, 800),
            buildingsMap = mapOf(26 to Building(BuildingType.MAIN_BUILDING, 1))
        )
        val specProvider = BuildingSpecProvider { _, _ ->
            BuildingLevelSpecResult.Found(
                Resources(90, 50, 75, 25),
                2620,
                2,
                2,
                listOf(prerequisite)
            )
        }

        //when
        val possibilities = village.buildingPossibilities(BuildingType.MAIN_BUILDING, specProvider)

        //then
        possibilities.shouldContainExactly(
            BuildingPossibility.Blocked(
                26,
                BuildingType.MAIN_BUILDING,
                2,
                listOf(BuildingPossibility.BlockReason.MissingBuildings(listOf(prerequisite)))
            )
        )
    }

    test("should report when storage cannot hold the required resources") {
        //given
        val village = Village(
            name = "TestVillage",
            resources = Resources(100, 30, 100, 10),
            warehouse = 80,
            granary = 20,
            buildingsMap = mapOf(26 to Building(BuildingType.MAIN_BUILDING, 1))
        )

        //when
        val possibilities = village.buildingPossibilities(BuildingType.MAIN_BUILDING, defaultSpecProvider())

        //then
        possibilities.shouldContainExactly(
            BuildingPossibility.Blocked(
                26,
                BuildingType.MAIN_BUILDING,
                2,
                listOf(
                    BuildingPossibility.BlockReason.InsufficientResources(
                        required = Resources(90, 50, 75, 25),
                        available = Resources(100, 30, 100, 10),
                        missing = Resources(0, 20, 0, 15),
                        cause = BuildingPossibility.ResourceShortageCause.StorageTooSmall(10, 5),
                    )
                )
            )
        )
    }

    test("should report waiting time when crop is missing") {
        //given
        val village = Village(
            name = "TestVillage",
            resources = Resources(70, 50, 75, 100),
            buildingsMap = defaultResourceField() + (26 to Building(BuildingType.MAIN_BUILDING, 1))
        )

        //when
        val possibilities = village.buildingPossibilities(BuildingType.MAIN_BUILDING, defaultSpecProvider())

        //then
        possibilities.shouldContainExactly(
            BuildingPossibility.Blocked(
                26,
                BuildingType.MAIN_BUILDING,
                2,
                listOf(
                    BuildingPossibility.BlockReason.InsufficientResources(
                        required = Resources(90, 50, 75, 25),
                        available = Resources(70, 50, 75, 100),
                        missing = Resources(20, 0, 0, 0),
                        cause = BuildingPossibility.ResourceShortageCause.WaitingForProduction(6000, Resource.LUMBER),
                    )
                )
            )
        )
    }

    test("should let to upgrade Main Building to 2nd level") {
        //given
        val village = Village(
            name = "TestVillage",
            resources = Resources(800, 800, 800, 800),
            buildingsMap = mapOf(
                26 to Building(BuildingType.MAIN_BUILDING, 1)
            )
        )

        //when
        val possibilities = village.buildingPossibilities(BuildingType.MAIN_BUILDING, defaultSpecProvider())

        //then
        possibilities.shouldContainExactly(
            BuildingPossibility.Available(26, BuildingType.MAIN_BUILDING, 2)
        )
    }
})

fun defaultResourceField(): Map<Int, Building> = (1..18).associateWith {
    Building(// ID 1..4
        when ((it - 1) / 4) {
            0 -> BuildingType.WOODCUTTER // ID 1..4
            1 -> BuildingType.CLAY_PIT// ID 5..8
            2 -> BuildingType.IRON_MINER   // ID 9..12
            else -> BuildingType.CROP // ID 13..18
        }, 0
    )
}

fun defaultSpecProvider(): BuildingSpecProvider = { type: BuildingType, level: Int ->
    when {
        type == BuildingType.MAIN_BUILDING && level == 2 -> BuildingLevelSpecResult.Found(
            Resources(90, 50, 75, 25),
            2620,
            2,
            2,
            emptyList(),
            Resources(0, 0, 0, 0),
        )

        level == 0 -> BuildingLevelSpecResult.Found(
            cost = Resources(0, 0, 0, 0),
            constructionTime = 0,
            population = 0,
            culturePoint = 0,
            prerequisites = emptyList(),
            productionPerHour = when (type) {
                BuildingType.WOODCUTTER -> Resources(3, 0, 0, 0)
                BuildingType.CLAY_PIT -> Resources(0, 3, 0, 0)
                BuildingType.IRON_MINER -> Resources(0, 0, 3, 0)
                BuildingType.CROP -> Resources(0, 0, 0, 3)
                else -> Resources(0, 0, 0, 0)
            },
        )

        else -> BuildingLevelSpecResult.NotSpecified
    }
}
