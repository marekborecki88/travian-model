package pl.travian.model

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly

class VillageTest : FunSpec({
    test("should return empty list when warehouse and granary are empty") {
        //given
        val village = Village(
            name = "TestVillage",
            lumber = 0, clay = 0, iron = 0, crop = 0,
            map = mapOf(
                15 to Building(BuildingType.MAIN_BUILDING, 1)
            )
        )

        //when
        val possibilities = village.buildingPossibilities(BuildingType.MAIN_BUILDING)

        //then
        possibilities.shouldBeEmpty()
    }

    test("should let to upgrade Main Building to 2nd level") {
        //given
        val village = Village(
            name = "TestVillage",
            lumber = 800, clay = 800, iron = 800, crop = 800,
            map = mapOf(
                15 to Building(BuildingType.MAIN_BUILDING, 1)
            )
        )

        //when
        val possibilities = village.buildingPossibilities(BuildingType.MAIN_BUILDING)

        //then
        possibilities.shouldContainExactly(BuildingPossibility.Available(15, BuildingType.MAIN_BUILDING, 2))
    }
})