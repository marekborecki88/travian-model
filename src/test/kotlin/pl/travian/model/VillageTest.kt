package pl.travian.model

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly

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
        val possibilities = village.buildingPossibilities(BuildingType.MAIN_BUILDING, TestBuildingSpecProvider)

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
        val specProvider = TestBuildingSpecProvider.withPrerequisites(
            BuildingType.MAIN_BUILDING,
            2,
            listOf(prerequisite),
        )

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
        val possibilities = village.buildingPossibilities(BuildingType.MAIN_BUILDING, TestBuildingSpecProvider)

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
        val possibilities = village.buildingPossibilities(BuildingType.MAIN_BUILDING, TestBuildingSpecProvider)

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
        val possibilities = village.buildingPossibilities(BuildingType.MAIN_BUILDING, TestBuildingSpecProvider)

        //then
        possibilities.shouldContainExactly(
            BuildingPossibility.Available(26, BuildingType.MAIN_BUILDING, 2)
        )
    }
    test("should allow building a Workshop when its prerequisites are met") {
        //given
        val village = Village(
            name = "TestVillage",
            resources = Resources(800, 800, 800, 800),
            buildingsMap = mapOf(
                20 to Building(BuildingType.ACADEMY, 10),
                26 to Building(BuildingType.MAIN_BUILDING, 5),
            )
        )

        //when
        val possibilities = village.buildingPossibilities(BuildingType.WORKSHOP, TestBuildingSpecProvider)

        //then
        possibilities.shouldContainExactly(
            BuildingPossibility.Available(null, BuildingType.WORKSHOP, 1)
        )
    }

    test("should block building a Workshop when required Academy and Main Building on demanded level are missing") {
        //given
        val village = Village(
            name = "TestVillage",
            resources = Resources(800, 800, 800, 800),
            buildingsMap = defaultResourceField() + mapOf(
                26 to Building(BuildingType.MAIN_BUILDING, 1),
            )
        )

        //when
        val possibilities = village.buildingPossibilities(BuildingType.WORKSHOP, TestBuildingSpecProvider)

        //then
        possibilities.shouldContainExactly(
            BuildingPossibility.Blocked(
                null,
                BuildingType.WORKSHOP,
                1,
                listOf(
                    BuildingPossibility.BlockReason.MissingBuildings(
                        listOf(
                            Building(BuildingType.ACADEMY, 10),
                            Building(BuildingType.MAIN_BUILDING, 5),
                        )
                    )
                )
            )
        )
    }

    test("should block building a Workshop when required Academy is missing") {
        //given
        val village = Village(
            name = "TestVillage",
            resources = Resources(800, 800, 800, 800),
            buildingsMap = defaultResourceField() + mapOf(
                26 to Building(BuildingType.MAIN_BUILDING, 1),
                25 to Building(BuildingType.MAIN_BUILDING, 5),
            )
        )

        //when
        val possibilities = village.buildingPossibilities(BuildingType.WORKSHOP, TestBuildingSpecProvider)

        //then
        possibilities.shouldContainExactly(
            BuildingPossibility.Blocked(
                null,
                BuildingType.WORKSHOP,
                1,
                listOf(
                    BuildingPossibility.BlockReason.MissingBuildings(
                        listOf(
                            Building(BuildingType.ACADEMY, 10)
                        )
                    )
                )
            )
        )
    }

    test("should block building an Academy when warehouse is too small") {
        //given
        val village = Village(
            name = "TestVillage",
            resources = Resources(800, 800, 800, 800),
            buildingsMap = defaultResourceField()
                    + mapOf(
                26 to Building(BuildingType.MAIN_BUILDING, 3),
                25 to Building(BuildingType.BARRACKS, 3),
                24 to Building(BuildingType.ACADEMY, 6),
            )
        )

        //when
        val possibilities = village.buildingPossibilities(BuildingType.ACADEMY, TestBuildingSpecProvider)

        //then
        possibilities.shouldContainExactly(
            BuildingPossibility.Blocked(
                24,
                BuildingType.ACADEMY,
                7,
                listOf(
                    BuildingPossibility.BlockReason.InsufficientResources(
                        required = Resources(970, 705, 395, 175),
                        available = Resources(800, 800, 800, 800),
                        missing = Resources(170, 0, 0, 0),
                        cause = BuildingPossibility.ResourceShortageCause.StorageTooSmall(
                            missingWarehouseCapacity = 170,
                            missingGranaryCapacity = 0
                        )
                    )
                )
            )
        )
    }

})

fun defaultResourceField(): Map<Int, Building> = (1..18).associateWith { index ->
    val type = when ((index - 1) / 4) {
        0 -> BuildingType.WOODCUTTER
        1 -> BuildingType.CLAY_PIT
        2 -> BuildingType.IRON_MINER
        else -> BuildingType.CROP
    }
    Building(type, 0)
}
