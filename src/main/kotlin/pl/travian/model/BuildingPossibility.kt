package pl.travian.model

sealed interface BuildingPossibility{
    val slotIndex: Int?
    val type: BuildingType
    val targetLevel: Int

    data class Available(
        override val slotIndex: Int?,
        override val type: BuildingType,
        override val targetLevel: Int
    ): BuildingPossibility

    data class Blocked(
        override val slotIndex: Int?,
        override val type: BuildingType,
        override val targetLevel: Int,
        val reasons: List<BlockReason>
    ): BuildingPossibility

    companion object {
        fun fromReasons(
            slotIndex: Int?,
            type: BuildingType,
            targetLevel: Int,
            reasons: List<BlockReason>,
        ): BuildingPossibility =
            if (reasons.isEmpty()) {
                Available(slotIndex, type, targetLevel)
            } else {
                Blocked(slotIndex, type, targetLevel, reasons)
            }
    }

    sealed interface BlockReason {
        data class MissingBuildings(val prerequisites: List<Building>): BlockReason

        data class InsufficientResources(
            val required: Resources,
            val available: Resources,
            val missing: Resources,
            val cause: ResourceShortageCause
        ): BlockReason
    }

    sealed class ResourceShortageCause {
        data class WaitingForProduction(val secondsToWait: Int, val bottleneckResource: Resource) : ResourceShortageCause()

        data class StorageTooSmall(
            val missingWarehouseCapacity: Int,
            val missingGranaryCapacity: Int
        ) : ResourceShortageCause()

        data object NonPositiveCropProduction : ResourceShortageCause()
    }
}

sealed interface VillageAction {
    val slotIndex: Int?
    val type: BuildingType
    val targetLevel: Int

    // Build the new building (slotIndex == null), or upgrade existing one (slotIndex != null)
    data class Construct(
        override val slotIndex: Int?,
        override val type: BuildingType,
        override val targetLevel: Int
    ): VillageAction

    // Demolish by 1 level (demand Main Building 10 level)
    data class Demolish(
        override val slotIndex: Int?,
        override val type: BuildingType,
        override val targetLevel: Int
    ): VillageAction
}

sealed interface Step {
    val action: VillageAction

    data class Ready(override val action: VillageAction): Step
    data class Blocked(override val action: VillageAction, val subSteps: List<Step>): Step
}
