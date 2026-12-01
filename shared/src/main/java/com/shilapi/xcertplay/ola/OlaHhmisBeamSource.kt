package com.shilapi.xcertplay.ola

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import android.util.Log

/**
 * Binds to HHMIS (com.android.hmiserverapp.VehicleParserService) just like OpenDash to receive
 * BOOL_HIGH_BEAM_STATUS and BOOL_LOW_BEAM_STATUS, which are not always emitted on
 * com.olaelectric.vehicleparser's IDisplayInfoCallbacks.
 */
internal object OlaHhmisBeamSource {
    private const val TAG = "OlaHhmisBeamSource"
    private const val HHMIS_PKG = "com.android.hmiserverapp"
    private const val HHMIS_CLS = "com.android.hmiserverapp.VehicleParserService"
    private const val IFACE_SERVICE = "com.android.hmiserverapp.IClientServiceInterface"
    private const val IFACE_CALLBACK = "com.android.hmiserverapp.IClientServiceInterfaceCallback"
    private const val TX_ADD_CALLBACK = 1
    private const val TX_REMOVE_CALLBACK = 2
    private const val TX_BOOL_UPDATE = 17

    private val lock = Any()
    private var appContext: Context? = null
    private var started = false
    private var bound = false
    private var serviceBinder: IBinder? = null

    @Volatile
    private var highBeamOrdinal: Int = -1
    @Volatile
    private var lowBeamOrdinal: Int = -1

    private val callbackBinder = object : Binder() {
        init {
            attachInterface(null, IFACE_CALLBACK)
        }

        override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
            if (code < IBinder.FIRST_CALL_TRANSACTION || code > IBinder.LAST_CALL_TRANSACTION) {
                return super.onTransact(code, data, reply, flags)
            }
            try {
                data.enforceInterface(IFACE_CALLBACK)
                if (code == TX_BOOL_UPDATE) {
                    val ordinal = if (data.readInt() != 0) data.readInt() else -1
                    val value = data.readInt() != 0
                    when (ordinal) {
                        highBeamOrdinal -> {
                            Log.d(TAG, "HHMIS highBeam=$value")
                            OlaVehicleSource.updateHighBeam(value)
                        }
                        lowBeamOrdinal -> {
                            Log.d(TAG, "HHMIS lowBeam=$value")
                            OlaVehicleSource.updateLowBeam(value)
                        }
                    }
                }
            } catch (_: Throwable) {
                // Acknowledge any unmodelled callback cleanly.
            }
            reply?.writeNoException()
            return true
        }
    }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            if (service == null) return
            synchronized(lock) { serviceBinder = service }
            transactCallback(service, TX_ADD_CALLBACK)
            Log.i(TAG, "Subscribed to HHMIS beam updates (hi=$highBeamOrdinal lo=$lowBeamOrdinal)")
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            synchronized(lock) { serviceBinder = null }
        }
    }

    fun start(context: Context) {
        synchronized(lock) {
            appContext = context.applicationContext
            if (started) return
            started = true
        }
        resolveOrdinals(context.applicationContext)
        if (highBeamOrdinal < 0 && lowBeamOrdinal < 0) {
            Log.w(TAG, "Could not resolve HHMIS ServerCmd beam ordinals")
            return
        }
        try {
            val intent = Intent().apply { component = ComponentName(HHMIS_PKG, HHMIS_CLS) }
            val ok = context.applicationContext.bindService(intent, connection, Context.BIND_AUTO_CREATE)
            synchronized(lock) { bound = ok }
        } catch (t: Throwable) {
            Log.w(TAG, "bindService(HHMIS) failed", t)
        }
    }

    fun stop() {
        val ctx: Context?
        val wasBound: Boolean
        val binder: IBinder?
        synchronized(lock) {
            started = false
            ctx = appContext
            wasBound = bound
            bound = false
            binder = serviceBinder
            serviceBinder = null
        }
        if (binder != null) transactCallback(binder, TX_REMOVE_CALLBACK)
        if (wasBound && ctx != null) runCatching { ctx.unbindService(connection) }
    }

    private fun resolveOrdinals(context: Context) {
        try {
            val loader = context
                .createPackageContext(HHMIS_PKG, Context.CONTEXT_INCLUDE_CODE or Context.CONTEXT_IGNORE_SECURITY)
                .classLoader
            val constants = loader.loadClass("com.android.hmiserverapp.parcelables.ServerCmd").enumConstants
                ?: return
            for (c in constants) {
                val e = c as Enum<*>
                when (e.name) {
                    "BOOL_HIGH_BEAM_STATUS" -> highBeamOrdinal = e.ordinal
                    "BOOL_LOW_BEAM_STATUS" -> lowBeamOrdinal = e.ordinal
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to read HHMIS ServerCmd ordinals", t)
        }
    }

    private fun transactCallback(service: IBinder, code: Int) {
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        try {
            data.writeInterfaceToken(IFACE_SERVICE)
            data.writeStrongBinder(callbackBinder)
            service.transact(code, data, reply, 0)
            reply.readException()
        } catch (t: Throwable) {
            Log.w(TAG, "HHMIS transact($code) failed", t)
        } finally {
            reply.recycle()
            data.recycle()
        }
    }
}
