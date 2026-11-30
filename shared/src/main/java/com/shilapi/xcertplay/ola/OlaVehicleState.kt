package com.shilapi.xcertplay.ola

/**
 * Live vehicle telemetry decoded from the Ola S1 Pro Gen 1 vehicleparser AIDL service.
 * Negative numeric values (-1) indicate not yet reported.
 */
data class OlaVehicleState(
    val speedKmh: Int = -1,
    val speedFloat: Float = -1f,
    val motorRpm: Int = 0,
    val rangeKm: Int = -1,
    val driveMode: String = "--",
    val socPct: Int = -1,
    val isCharging: Boolean = false,
    val isParked: Boolean = false,
    val sideStandDown: Boolean = false,
    val cruiseEngaged: Boolean = false,
    val regenActive: Boolean = false,
    val hillHoldActive: Boolean = false,
    val leftIndicatorOn: Boolean = false,
    val rightIndicatorOn: Boolean = false,
    val highBeamOn: Boolean = false,
    val lowBeamOn: Boolean = false,
    val trunkOpen: Boolean? = null,
    val connected: Boolean = false,
) {
    /** True when the scooter is rolling or the motor has picked up RPM (> 80 RPM to ignore idle jitter). */
    val isMoving: Boolean
        get() = speedKmh > 0 || speedFloat > 0.5f || motorRpm > 80
}
