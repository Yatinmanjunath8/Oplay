package com.shilapi.xcertplay.ola

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.olaelectric.vehicleinterface.AlertInfoCallbacksBase
import com.olaelectric.vehicleinterface.BatteryInfoCallbacksBase
import com.olaelectric.vehicleinterface.ChargerInfoCallbacksBase
import com.olaelectric.vehicleinterface.ChargingStatus
import com.olaelectric.vehicleinterface.CommandFromHMI
import com.olaelectric.vehicleinterface.DisplayInfoCallbacksBase
import com.olaelectric.vehicleinterface.DriveModes
import com.olaelectric.vehicleinterface.HandleBarCallbacksBase
import com.olaelectric.vehicleinterface.HillHoldStatus
import com.olaelectric.vehicleinterface.ICommanderService
import com.olaelectric.vehicleinterface.IVehicleService
import com.olaelectric.vehicleinterface.IndicatorFault
import com.olaelectric.vehicleinterface.MotorInfoCallbacksBase
import com.olaelectric.vehicleinterface.RegenStatus
import com.olaelectric.vehicleinterface.VehicleInfoCallbacksBase
import com.olaelectric.vehicleinterface.VehicleLockStateBCM
import com.olaelectric.vehicleinterface.VehicleModeCallbacksBase
import com.olaelectric.vehicleinterface.VehicleStates
import com.shilapi.xcertplay.transport.VehicleStatusProvider
import com.shilapi.xcertplay.transport.VehicleStatusSnapshot
import java.util.concurrent.CopyOnWriteArraySet
import kotlin.math.roundToInt

/**
 * Binds to Ola's stock VehicleParserService (com.olaelectric.vehicleparser) and publishes
 * live speed, range, drive mode, battery SOC, and charging state for both the overlay bar
 * and CarPlay's iAP2 EV vehicle-status channel. Also provides Park-gated Lock & Trunk actions
 * via the stock ICommanderService AIDL binder.
 */
object OlaVehicleSource {
    private const val TAG = "OlaVehicleSource"
    private const val PARSER_PKG = "com.olaelectric.vehicleparser"
    private const val PARSER_CLASS = "com.olaelectric.vehicleparser.services.VehicleParserService"
    private const val PARSER_ACTION = "com.olaelectric.vehicleparser.VehicleParserService"
    private const val RECONNECT_DELAY_MS = 3000L
    private const val COMMAND_COOLDOWN_MS = 3000L
    private const val OLA_MAX_RANGE_KM = 135

    enum class HandleBarEvent {
        PLAY_PAUSE,
        NEXT,
        PREVIOUS,
        SIRI,
        VOLUME_UP,
        VOLUME_DOWN,
    }

    private val lock = Any()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val listeners = CopyOnWriteArraySet<(OlaVehicleState) -> Unit>()
    private val lockListeners = CopyOnWriteArraySet<() -> Unit>()
    private val handleBarListeners = CopyOnWriteArraySet<(HandleBarEvent) -> Unit>()

    @Volatile
    var currentState: OlaVehicleState = OlaVehicleState()
        private set

    @Volatile
    private var commander: ICommanderService? = null
    @Volatile
    private var lastLockState: VehicleLockStateBCM? = null

    private var appContext: Context? = null
    private var started = false
    private var bound = false
    private var lastTrunkCmdMs = 0L
    private var lastLockCmdMs = 0L

    private val displayCallbacks = object : DisplayInfoCallbacksBase() {
        override fun onRangeChanged(rangeKm: Int) {
            update { copy(rangeKm = rangeKm) }
        }

        override fun onBatterySocChanged(soc: Int) {
            update { copy(socPct = soc) }
        }

        override fun isLeftIndicatorOn(on: Boolean, fault: IndicatorFault?) {
            update { copy(leftIndicatorOn = on) }
        }

        override fun isRightIndicatorOn(on: Boolean, fault: IndicatorFault?) {
            update { copy(rightIndicatorOn = on) }
        }

        override fun isHighBeamOn(on: Boolean) {
            update { copy(highBeamOn = on) }
        }

        override fun isLowBeamOn(on: Boolean) {
            update { copy(lowBeamOn = on) }
        }

        override fun isPositionLightOn(on: Boolean) = Unit

        override fun isSideStandOn(on: Boolean) {
            update { copy(sideStandDown = on) }
        }

        override fun isTrunkLock(locked: Boolean) {
            update { copy(trunkOpen = !locked) }
        }

        override fun onChargingStatusChanged(status: ChargingStatus?) {
            val charging = status != null && status.name.contains("CHARGING", ignoreCase = true) &&
                !status.name.contains("NOT", ignoreCase = true) &&
                !status.name.contains("DISCONNECT", ignoreCase = true)
            update { copy(isCharging = charging) }
        }
    }

    private val motorCallbacks = object : MotorInfoCallbacksBase() {
        override fun onSpeedChanged(speedKmh: Int) {
            update { copy(speedKmh = speedKmh) }
        }

        override fun onVehicleSpeedChanged(speed: Float) {
            update { copy(speedFloat = speed) }
        }

        override fun onMotorRpmChanged(rpm: Int) {
            update { copy(motorRpm = rpm) }
        }

        override fun isCruiseControlEngaged(engaged: Boolean) {
            update { copy(cruiseEngaged = engaged) }
        }

        override fun onRegenNotificatioReceived(status: RegenStatus?) {
            val active = status != null && status != RegenStatus.Not_Active
            update { copy(regenActive = active) }
        }

        override fun onVehicleDischargeModeChanged(mode: DriveModes?) {
            if (mode != null) {
                update {
                    copy(
                        driveMode = formatDriveMode(mode),
                        isParked = mode == DriveModes.PARK,
                    )
                }
            }
        }
    }

    private val batteryCallbacks = object : BatteryInfoCallbacksBase() {
        override fun onOverallSocChanged(soc: Float) {
            if (soc >= 0f) update { copy(socPct = soc.roundToInt()) }
        }

        override fun onBatterPackSocChanged(soc: Float) {
            if (soc >= 0f && currentState.socPct < 0) update { copy(socPct = soc.roundToInt()) }
        }
    }

    private val vehicleCallbacks = object : VehicleInfoCallbacksBase() {
        override fun onDriveModeChanged(mode: DriveModes?) {
            if (mode != null) {
                update {
                    copy(
                        driveMode = formatDriveMode(mode),
                        isParked = mode == DriveModes.PARK,
                    )
                }
            }
        }
    }

    private val vehicleModeCallbacks = object : VehicleModeCallbacksBase() {
        override fun onVehicleStateChanged(state: VehicleStates?) {
            if (state != null) {
                update { copy(isParked = state == VehicleStates.PARK) }
            }
        }

        override fun onVehicleLockStateBCMChanged(lockState: VehicleLockStateBCM?) {
            val prev = lastLockState
            lastLockState = lockState
            if (lockState == VehicleLockStateBCM.Vehicle_Locked && prev != VehicleLockStateBCM.Vehicle_Locked) {
                Log.i(TAG, "Scooter locked (BCM); notifying listeners")
                mainHandler.post {
                    for (listener in lockListeners) listener()
                }
            }
        }

        override fun onVehicleModeLevel4Changed(mode: DriveModes?) {
            if (mode == DriveModes.REVERSE || mode == DriveModes.PARK_ASSIST) {
                update { copy(driveMode = formatDriveMode(mode), isParked = false) }
            }
        }
    }

    private val chargerCallbacks = object : ChargerInfoCallbacksBase() {
        override fun onChargerPluggedIn(pluggedIn: Boolean) {
            update { copy(isCharging = pluggedIn) }
        }
    }

    private val alertCallbacks = object : AlertInfoCallbacksBase() {
        override fun onSideStandPostionAlert(on: Boolean) {
            update { copy(sideStandDown = on) }
        }

        override fun onHillholdAvailablityAlert(status: HillHoldStatus?) {
            val active = status == HillHoldStatus.ACTIVE ||
                status == HillHoldStatus.HH_ACTIVATED ||
                status == HillHoldStatus.ABT_TO_DEACTIVATE
            update { copy(hillHoldActive = active) }
        }
    }

    private val handleBarCallbacks = object : HandleBarCallbacksBase() {
        override fun onDpad_PlayOrPauseOrVoiceAssist(pressed: Boolean) {
            if (pressed) emitHandleBar(HandleBarEvent.PLAY_PAUSE)
        }

        override fun onPlayPauseLongPress(pressed: Boolean) {
            if (pressed) emitHandleBar(HandleBarEvent.SIRI)
        }

        override fun onAcceptConfirmLongPress(pressed: Boolean) {
            if (pressed) emitHandleBar(HandleBarEvent.NEXT)
        }

        override fun onRejectCancelLongPress(pressed: Boolean) {
            if (pressed) emitHandleBar(HandleBarEvent.PREVIOUS)
        }

        override fun onDpad_AcceptOrConfirmOrVolumeUp(pressed: Boolean) {
            if (pressed) emitHandleBar(HandleBarEvent.VOLUME_UP)
        }

        override fun onDpad_RejectOrCancelOrVolumeDown(pressed: Boolean) {
            if (pressed) emitHandleBar(HandleBarEvent.VOLUME_DOWN)
        }
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val ctx: Context?
            val isStarted: Boolean
            synchronized(lock) {
                ctx = appContext
                isStarted = started
            }
            if (!isStarted || ctx == null) {
                if (ctx != null) runCatching { ctx.unbindService(this) }
                return
            }
            try {
                val vehicleService = IVehicleService.Stub.asInterface(service)
                val parser = vehicleService?.parserServiceBinder
                commander = vehicleService?.commanderServiceBinder
                if (parser == null) {
                    Log.w(TAG, "VehicleParserService returned null parser binder")
                    scheduleReconnect()
                    return
                }
                val key = ctx.packageName
                parser.subscribeDisplayInfo(key, displayCallbacks)
                parser.subscribeMotorInfo(key, motorCallbacks)
                parser.subscribeBatteryInfo(key, batteryCallbacks)
                parser.subscribeVehicleInfo(key, vehicleCallbacks)
                parser.subscribeVehicleModes(key, vehicleModeCallbacks)
                parser.subscribeChargerInfo(key, chargerCallbacks)
                parser.subscribeAlertInfo(key, alertCallbacks)
                parser.subscribeHandleBar(key, handleBarCallbacks)
                update { copy(connected = true) }
                Log.i(TAG, "Subscribed to Ola VehicleParserService")
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to subscribe to VehicleParserService", t)
                scheduleReconnect()
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            Log.w(TAG, "VehicleParserService disconnected")
            commander = null
            update { copy(connected = false) }
            scheduleReconnect()
        }

        override fun onBindingDied(name: ComponentName?) {
            Log.w(TAG, "VehicleParserService binding died")
            commander = null
            synchronized(lock) { bound = false }
            update { copy(connected = false) }
            scheduleReconnect()
        }

        override fun onNullBinding(name: ComponentName?) {
            Log.w(TAG, "VehicleParserService returned null binding")
            commander = null
            synchronized(lock) { bound = false }
            scheduleReconnect()
        }
    }

    private val reconnectRunnable = Runnable {
        if (started) bindInternal()
    }

    fun start(context: Context) {
        synchronized(lock) {
            appContext = context.applicationContext
            if (started) return
            started = true
        }
        bindInternal()
    }

    fun stop() {
        val ctx: Context?
        val wasBound: Boolean
        synchronized(lock) {
            started = false
            ctx = appContext
            wasBound = bound
            bound = false
        }
        mainHandler.removeCallbacks(reconnectRunnable)
        commander = null
        lastLockState = null
        if (wasBound && ctx != null) {
            runCatching { ctx.unbindService(serviceConnection) }
        }
        update { copy(connected = false) }
    }

    fun addListener(listener: (OlaVehicleState) -> Unit) {
        listeners.add(listener)
        listener(currentState)
    }

    fun removeListener(listener: (OlaVehicleState) -> Unit) {
        listeners.remove(listener)
    }

    fun addLockListener(listener: () -> Unit) {
        lockListeners.add(listener)
    }

    fun removeLockListener(listener: () -> Unit) {
        lockListeners.remove(listener)
    }

    fun addHandleBarListener(listener: (HandleBarEvent) -> Unit) {
        handleBarListeners.add(listener)
    }

    fun removeHandleBarListener(listener: (HandleBarEvent) -> Unit) {
        handleBarListeners.remove(listener)
    }

    private fun emitHandleBar(event: HandleBarEvent) {
        mainHandler.post {
            for (listener in handleBarListeners) listener(event)
        }
    }

    internal fun updateHighBeam(on: Boolean) {
        update { copy(highBeamOn = on) }
    }

    internal fun updateLowBeam(on: Boolean) {
        update { copy(lowBeamOn = on) }
    }

    /** Sends Seat_Unlock_Cmd only when parked and stationary (3s cooldown). */
    fun requestTrunkOpen(): Boolean {
        val s = currentState
        val cmd = commander ?: return false
        if (!s.isParked || s.speedKmh > 0) return false
        val now = SystemClock.elapsedRealtime()
        if (now - lastTrunkCmdMs < COMMAND_COOLDOWN_MS) return false
        lastTrunkCmdMs = now
        return try {
            cmd.sendCommandToScooter(CommandFromHMI.Seat_Unlock_Cmd)
            Log.i(TAG, "Sent Seat_Unlock_Cmd")
            true
        } catch (t: Throwable) {
            Log.w(TAG, "Seat_Unlock_Cmd failed", t)
            false
        }
    }

    /** Sends Lock_Now only when parked and stationary (3s cooldown). */
    fun requestLock(): Boolean {
        val s = currentState
        val cmd = commander ?: return false
        if (!s.isParked || s.speedKmh > 0) return false
        val now = SystemClock.elapsedRealtime()
        if (now - lastLockCmdMs < COMMAND_COOLDOWN_MS) return false
        lastLockCmdMs = now
        return try {
            cmd.sendCommandToScooter(CommandFromHMI.Lock_Now)
            Log.i(TAG, "Sent Lock_Now")
            true
        } catch (t: Throwable) {
            Log.w(TAG, "Lock_Now failed", t)
            false
        }
    }

    fun asVehicleStatusProvider(): VehicleStatusProvider = VehicleStatusProvider {
        val s = currentState
        if (s.socPct < 0 || s.rangeKm < 0) null
        else VehicleStatusSnapshot(
            rangeKm = s.rangeKm,
            rangeWarning = s.socPct <= 15,
            batteryPercent = s.socPct.toDouble(),
            currentChargeWh = null,
            maxChargeWh = null,
            maxRangeKm = OLA_MAX_RANGE_KM,
            charging = s.isCharging,
        )
    }

    private fun bindInternal() {
        val ctx = appContext ?: return
        val intent = Intent(PARSER_ACTION).apply {
            component = ComponentName(PARSER_PKG, PARSER_CLASS)
        }
        try {
            val ok = ctx.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
            synchronized(lock) { bound = ok }
            if (!ok) {
                Log.w(TAG, "bindService(VehicleParserService) returned false; retrying")
                scheduleReconnect()
            }
        } catch (t: Throwable) {
            Log.w(TAG, "bindService(VehicleParserService) failed", t)
            scheduleReconnect()
        }
    }

    private fun scheduleReconnect() {
        mainHandler.removeCallbacks(reconnectRunnable)
        if (started) mainHandler.postDelayed(reconnectRunnable, RECONNECT_DELAY_MS)
    }

    private fun update(transform: OlaVehicleState.() -> OlaVehicleState) {
        val next = synchronized(lock) {
            val prev = currentState
            val updated = prev.transform()
            if (updated == prev) return
            currentState = updated
            updated
        }
        mainHandler.post {
            for (listener in listeners) listener(next)
        }
    }

    /**
     * Gen 1 reports Eco on the wire as LIMPHOME (ordinal 6), confirmed in ride logs.
     */
    private fun formatDriveMode(mode: DriveModes): String = when (mode) {
        DriveModes.ECO, DriveModes.LIMPHOME -> "Eco"
        DriveModes.NORMAL -> "Normal"
        DriveModes.SPORT -> "Sport"
        DriveModes.HYPER -> "Hyper"
        DriveModes.CUSTOM -> "Custom"
        DriveModes.PARK -> "Park"
        DriveModes.REVERSE, DriveModes.PARK_ASSIST -> "Easy Park"
        DriveModes.ADAPTIVE_BOOST, DriveModes.BOOST2 -> "Boost"
        DriveModes.SERVICE -> "Service"
    }
}
