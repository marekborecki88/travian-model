package pl.travian.model

data class Resources(
    val lumber: Int,
    val clay: Int,
    val iron: Int,
    val crop: Int,
) {
    infix fun canAfford(other: Resources): Boolean = lumber >= other.lumber
            && clay >= other.clay
            && iron >= other.iron
            && crop >= other.crop

    operator fun plus(other: Resources): Resources = Resources(
        lumber + other.lumber,
        clay + other.clay,
        iron + other.iron,
        crop + other.crop,
    )

    fun shortfallComparedTo(available: Resources): Resources = Resources(
        (lumber - available.lumber).coerceAtLeast(0),
        (clay - available.clay).coerceAtLeast(0),
        (iron - available.iron).coerceAtLeast(0),
        (crop - available.crop).coerceAtLeast(0),
    )
}

enum class Resource {
    LUMBER,
    CLAY,
    IRON,
    CROP
}