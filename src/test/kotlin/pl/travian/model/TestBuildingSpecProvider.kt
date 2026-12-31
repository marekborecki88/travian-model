package pl.travian.model

import pl.travian.model.spec.BuildingLevelSpecResult
import pl.travian.model.spec.BuildingSpecProvider

object TestBuildingSpecProvider : BuildingSpecProvider {
    private val specifications = buildMap<Pair<BuildingType, Int>, BuildingLevelSpecResult> {
        putAll(
            resourceFieldSpecs(
                BuildingType.WOODCUTTER,
                mapOf(
                    1 to FieldLevel(Resources(40, 100, 50, 60), 2, 1, 260, 7),
                    2 to FieldLevel(Resources(65, 165, 85, 100), 3, 1, 620, 13),
                    3 to FieldLevel(Resources(110, 280, 140, 165), 4, 2, 1190, 21),
                    4 to FieldLevel(Resources(185, 465, 235, 280), 5, 2, 2100, 31),
                    5 to FieldLevel(Resources(310, 780, 390, 465), 6, 2, 3560, 46),
                    6 to FieldLevel(Resources(520, 1300, 650, 780), 8, 3, 5890, 70),
                    7 to FieldLevel(Resources(870, 2170, 1085, 1300), 10, 4, 9620, 98),
                ),
            ),
        )
        putAll(
            resourceFieldSpecs(
                BuildingType.CLAY_PIT,
                mapOf(
                    1 to FieldLevel(Resources(80, 40, 80, 50), 2, 1, 220, 7),
                    2 to FieldLevel(Resources(135, 65, 135, 85), 3, 1, 550, 13),
                    3 to FieldLevel(Resources(225, 110, 225, 140), 4, 2, 1080, 21),
                    4 to FieldLevel(Resources(375, 185, 375, 235), 5, 2, 1930, 31),
                    5 to FieldLevel(Resources(620, 310, 620, 390), 6, 2, 3290, 46),
                    6 to FieldLevel(Resources(1040, 520, 1040, 650), 8, 3, 5470, 70),
                    7 to FieldLevel(Resources(1735, 870, 1735, 1085), 10, 4, 8950, 98),
                ),
            ),
        )
        putAll(
            resourceFieldSpecs(
                BuildingType.IRON_MINER,
                mapOf(
                    1 to FieldLevel(Resources(100, 80, 30, 60), 3, 1, 450, 7),
                    2 to FieldLevel(Resources(165, 135, 50, 100), 5, 1, 920, 13),
                    3 to FieldLevel(Resources(280, 225, 85, 165), 7, 2, 1670, 21),
                    4 to FieldLevel(Resources(465, 375, 140, 280), 9, 2, 2880, 31),
                    5 to FieldLevel(Resources(780, 620, 235, 465), 11, 2, 4800, 46),
                    6 to FieldLevel(Resources(1300, 1040, 390, 780), 13, 3, 7880, 70),
                    7 to FieldLevel(Resources(2170, 1735, 650, 1300), 15, 4, 12810, 98),
                ),
            ),
        )
        putAll(
            resourceFieldSpecs(
                BuildingType.CROP,
                mapOf(
                    1 to FieldLevel(Resources(70, 90, 70, 20), 0, 1, 150, 7),
                    2 to FieldLevel(Resources(115, 150, 115, 35), 0, 1, 440, 13),
                    3 to FieldLevel(Resources(195, 250, 195, 55), 0, 2, 900, 21),
                    4 to FieldLevel(Resources(325, 420, 325, 95), 0, 2, 1650, 31),
                    5 to FieldLevel(Resources(545, 700, 545, 155), 0, 2, 2830, 46),
                    6 to FieldLevel(Resources(910, 1170, 910, 260), 1, 3, 4730, 70),
                    7 to FieldLevel(Resources(1520, 1950, 1520, 435), 2, 4, 7780, 98),
                ),
            ),
        )

        put(
            BuildingType.MAIN_BUILDING to 2,
            spec(
                cost = Resources(90, 50, 75, 25),
                constructionTime = 2620,
                population = 2,
                culturePoint = 2,
            ),
        )
        putAll(
            buildingSpecs(
                BuildingType.WORKSHOP,
                listOf(
                    BuildingLevel(
                        Resources(460, 510, 600, 320),
                        3,
                        4,
                        3000,
                        prerequisites = listOf(
                            Building(BuildingType.ACADEMY, 10),
                            Building(BuildingType.MAIN_BUILDING, 5),
                        ),
                    ),
                    BuildingLevel(Resources(590, 655, 770, 410), 5, 4, 3780),
                    BuildingLevel(Resources(755, 835, 985, 525), 7, 5, 4680),
                    BuildingLevel(Resources(965, 1070, 1260, 670), 9, 6, 5730),
                    BuildingLevel(Resources(1235, 1370, 1610, 860), 11, 7, 6950),
                    BuildingLevel(Resources(1580, 1750, 2060, 1100), 13, 9, 8360),
                    BuildingLevel(Resources(2025, 2245, 2640, 1405), 15, 11, 10000),
                ),
            ),
        )
        putAll(
            buildingSpecs(
                BuildingType.ACADEMY,
                listOf(
                    BuildingLevel(
                        Resources(220, 160, 90, 40),
                        4,
                        5,
                        2000,
                        prerequisites = listOf(
                            Building(BuildingType.BARRACKS, 3),
                            Building(BuildingType.MAIN_BUILDING, 3),
                        ),
                    ),
                    BuildingLevel(Resources(280, 205, 115, 50), 6, 6, 2620),
                    BuildingLevel(Resources(360, 260, 145, 65), 8, 7, 3340),
                    BuildingLevel(Resources(460, 335, 190, 85), 10, 8, 4170),
                    BuildingLevel(Resources(590, 430, 240, 105), 12, 10, 5140),
                    BuildingLevel(Resources(755, 550, 310, 135), 15, 12, 6260),
                    BuildingLevel(Resources(970, 705, 395, 175), 18, 14, 7570),
                    BuildingLevel(Resources(1240, 900, 505, 225), 21, 17, 9080),
                ),
            ),
        )
        putAll(
            buildingSpecs(
                BuildingType.BARRACKS,
                listOf(
                    BuildingLevel(
                        Resources(210, 140, 260, 120),
                        4,
                        1,
                        2000,
                        prerequisites = listOf(
                            Building(BuildingType.RALLY_POINT, 1),
                            Building(BuildingType.MAIN_BUILDING, 3),
                        ),
                    ),
                    BuildingLevel(Resources(270, 180, 335, 155), 6, 1, 2620),
                    BuildingLevel(Resources(345, 230, 425, 195), 8, 2, 3340),
                    BuildingLevel(Resources(440, 295, 545, 250), 10, 2, 4170),
                    BuildingLevel(Resources(565, 375, 700, 320), 12, 2, 5140),
                    BuildingLevel(Resources(720, 480, 895, 410), 15, 3, 6260),
                    BuildingLevel(Resources(925, 615, 1145, 530), 18, 4, 7570),
                    BuildingLevel(Resources(1180, 790, 1465, 675), 21, 4, 9080),
                ),
            ),
        )
        putAll(
            buildingSpecs(
                BuildingType.RALLY_POINT,
                listOf(
                    BuildingLevel(Resources(110, 160, 90, 70), 1, 1, 2000),
                    BuildingLevel(Resources(140, 205, 115, 90), 2, 1, 2620),
                    BuildingLevel(Resources(180, 260, 145, 115), 3, 2, 3340),
                    BuildingLevel(Resources(230, 335, 190, 145), 4, 2, 4170),
                ),
            ),
        )
    }

    override fun specLevelFor(type: BuildingType, nextLevel: Int): BuildingLevelSpecResult =
        specifications[type to nextLevel] ?: BuildingLevelSpecResult.NotSpecified

    fun withPrerequisites(
        type: BuildingType,
        level: Int,
        prerequisites: List<Building>,
    ): BuildingSpecProvider {
        val specification = specifications[type to level] as? BuildingLevelSpecResult.Found
            ?: error("No test specification for $type level $level")
        val overriddenSpecification = specification.copy(prerequisites = prerequisites)

        return BuildingSpecProvider { requestedType, requestedLevel ->
            if (requestedType == type && requestedLevel == level) {
                overriddenSpecification
            } else {
                specLevelFor(requestedType, requestedLevel)
            }
        }
    }

    private fun spec(
        cost: Resources = Resources(0, 0, 0, 0),
        constructionTime: Int = 0,
        population: Int = 0,
        culturePoint: Int = 0,
        prerequisites: List<Building> = emptyList(),
        productionPerHour: Resources = Resources(0, 0, 0, 0),
    ) = BuildingLevelSpecResult.Found(
        cost = cost,
        constructionTime = constructionTime,
        population = population,
        culturePoint = culturePoint,
        prerequisites = prerequisites,
        productionPerHour = productionPerHour,
    )

    private fun resourceFieldSpecs(
        type: BuildingType,
        levels: Map<Int, FieldLevel>,
    ): Map<Pair<BuildingType, Int>, BuildingLevelSpecResult> = buildMap {
        put(type to 0, spec(productionPerHour = productionFor(type, 3)))
        levels.forEach { (levelNumber, level) ->
            put(
                type to levelNumber,
                spec(
                    cost = level.cost,
                    constructionTime = level.constructionTime,
                    population = level.population,
                    culturePoint = level.culturePoint,
                    productionPerHour = productionFor(type, level.productionPerHour),
                ),
            )
        }
    }

    private fun productionFor(type: BuildingType, amount: Int): Resources = when (type) {
        BuildingType.WOODCUTTER -> Resources(amount, 0, 0, 0)
        BuildingType.CLAY_PIT -> Resources(0, amount, 0, 0)
        BuildingType.IRON_MINER -> Resources(0, 0, amount, 0)
        BuildingType.CROP -> Resources(0, 0, 0, amount)
        else -> error("$type is not a resource field")
    }

    private fun buildingSpecs(
        type: BuildingType,
        levels: List<BuildingLevel>,
    ): Map<Pair<BuildingType, Int>, BuildingLevelSpecResult> = levels.mapIndexed { index, level ->
        (type to (index + 1)) to spec(
            cost = level.cost,
            constructionTime = level.constructionTime,
            population = level.population,
            culturePoint = level.culturePoint,
            prerequisites = level.prerequisites,
        )
    }.toMap()

    private data class FieldLevel(
        val cost: Resources,
        val population: Int,
        val culturePoint: Int,
        val constructionTime: Int,
        val productionPerHour: Int,
    )

    private data class BuildingLevel(
        val cost: Resources,
        val population: Int,
        val culturePoint: Int,
        val constructionTime: Int,
        val prerequisites: List<Building> = emptyList(),
    )
}