package local.antenna.calculator.core.placement

import kotlin.math.pow

enum class VehicleMountPosition {
    ROOF_CENTER,
    ROOF_CORNER,
    HOOD_CORNER,
    REAR_GLASS_UPPER,
    REAR_GLASS_MIDDLE,
    REAR_GLASS_LOWER,
    TRUNK_CENTER,
    TRUNK,
    TRUNK_CORNER,
}

enum class VehicleMountType { PERMANENT, MAGNETIC, ON_GLASS, TRUNK_LIP }

data class VehicleAntennaMount(
    val position: VehicleMountPosition,
    val type: VehicleMountType,
    val lossDb: Double,
) {
    val levelDifferenceDb: Double get() = if (lossDb == 0.0) 0.0 else -lossDb
    val relativePowerPercent: Double get() = 100.0 * 10.0.pow(levelDifferenceDb / 10.0)
}

object LarsenVehicleMounts {
    const val FREQUENCY_MHZ = 800
    const val SOURCE_URL = "https://www.repeater-builder.com/antenna/pdf/larsen-mobile-antennas.pdf#page=2"

    val reference = VehicleAntennaMount(VehicleMountPosition.ROOF_CENTER, VehicleMountType.PERMANENT, 0.0)
    val options = listOf(
        reference,
        VehicleAntennaMount(VehicleMountPosition.ROOF_CENTER, VehicleMountType.MAGNETIC, 0.02),
        VehicleAntennaMount(VehicleMountPosition.ROOF_CORNER, VehicleMountType.MAGNETIC, 0.02),
        VehicleAntennaMount(VehicleMountPosition.HOOD_CORNER, VehicleMountType.MAGNETIC, 2.4),
        VehicleAntennaMount(VehicleMountPosition.REAR_GLASS_UPPER, VehicleMountType.ON_GLASS, 0.5),
        VehicleAntennaMount(VehicleMountPosition.REAR_GLASS_MIDDLE, VehicleMountType.ON_GLASS, 1.2),
        VehicleAntennaMount(VehicleMountPosition.REAR_GLASS_LOWER, VehicleMountType.ON_GLASS, 3.0),
        VehicleAntennaMount(VehicleMountPosition.TRUNK_CENTER, VehicleMountType.MAGNETIC, 2.1),
        VehicleAntennaMount(VehicleMountPosition.TRUNK_CENTER, VehicleMountType.TRUNK_LIP, 2.8),
        VehicleAntennaMount(VehicleMountPosition.TRUNK, VehicleMountType.PERMANENT, 2.8),
        VehicleAntennaMount(VehicleMountPosition.TRUNK_CORNER, VehicleMountType.MAGNETIC, 3.4),
    )
}
