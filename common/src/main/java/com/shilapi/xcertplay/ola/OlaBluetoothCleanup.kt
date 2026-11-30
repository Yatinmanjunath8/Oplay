// SPDX-License-Identifier: GPL-3.0-or-later
package com.shilapi.xcertplay.ola

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.util.Log

/**
 * Disconnects the head unit's Android Bluetooth audio profiles (A2DP_SINK and HEADSET_CLIENT)
 * when the scooter is locked. Leaves the separate Vehicle BLE module untouched.
 */
object OlaBluetoothCleanup {
    private const val TAG = "OlaBluetoothCleanup"
    private const val A2DP_SINK = 11
    private const val HEADSET_CLIENT = 16

    fun disconnectAudioProfiles(context: Context) {
        val adapter = try {
            @Suppress("DEPRECATION")
            BluetoothAdapter.getDefaultAdapter()
        } catch (t: Throwable) {
            Log.w(TAG, "BluetoothAdapter unavailable", t)
            return
        } ?: return

        if (!adapter.isEnabled) return

        for (profile in listOf(A2DP_SINK, HEADSET_CLIENT)) {
            try {
                adapter.getProfileProxy(
                    context.applicationContext,
                    object : BluetoothProfile.ServiceListener {
                        override fun onServiceConnected(profileId: Int, proxy: BluetoothProfile) {
                            try {
                                val disconnect = proxy.javaClass.getMethod(
                                    "disconnect",
                                    BluetoothDevice::class.java,
                                )
                                for (device in proxy.connectedDevices.orEmpty()) {
                                    runCatching { disconnect.invoke(proxy, device) }
                                        .onSuccess { Log.i(TAG, "Disconnected BT profile=$profileId") }
                                        .onFailure { Log.w(TAG, "Failed BT disconnect profile=$profileId", it) }
                                }
                            } catch (t: Throwable) {
                                Log.w(TAG, "BT profile=$profileId disconnect reflection failed", t)
                            } finally {
                                runCatching { adapter.closeProfileProxy(profileId, proxy) }
                            }
                        }

                        override fun onServiceDisconnected(profileId: Int) = Unit
                    },
                    profile,
                )
            } catch (t: Throwable) {
                Log.w(TAG, "getProfileProxy failed for profile=$profile", t)
            }
        }
    }
}
