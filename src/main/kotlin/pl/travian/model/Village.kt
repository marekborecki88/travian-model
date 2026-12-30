package pl.travian.model

class Village(
    val name: String,
    val seconds: Long = 0,
    val lumber: Int = 0,
    val clay: Int = 0,
    val iron: Int = 0,
    val crop: Int = 0,
    val warehouse: Int = 800,
    val granary: Int = 800,
    val map: Map<Int, Building>
) {

    fun buildingPossibilities(type: BuildingType): List<BuildingPossibility> {
        val buildings = map.filter { it.value.type == type }
        if (buildings.isEmpty()) {
            return emptyList()
        }

        return buildings.map {
            val nextLevel = it.value.level + 1
            val cost = type.costForLevel(nextLevel)

            if (lumber < cost.lumber || clay < cost.clay || iron < cost.iron || crop < cost.crop) {
                return@map null
            }

            BuildingPossibility.Available(
                slotIndex = it.key,
                type = type,
                targetLevel = nextLevel,
//                cost = cost
            )
        }.filterNotNull()
    }

}