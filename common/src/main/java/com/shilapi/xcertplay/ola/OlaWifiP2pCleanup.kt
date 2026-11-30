// SPDX-License-Identifier: GPL-3.0-or-later
package com.shilapi.xcertplay.ola

import android.content.Context
import android.net.wifi.p2p.WifiP2pManager
import android.util.Log

/**
 * Ensures any active Wi-Fi Direct group created by DiPlay/OlaPlay is torn down when the user
 * closes the app or when the session service is destroyed.
 */
object OlaWifiP2pCleanup {
    private const val TAG = "OlaWifiP2pCleanup"

    fun removeGroup(context: Context) {
        try {
            val manager = context.applicationContext.getSystemService(Context.WIFI_P2P_SERVICE) as? WifiP2pManager
                ?: return
            val channel = manager.initialize(context.applicationContext, context.mainLooper, null)
                ?: return
            manager.removeGroup(
                channel,
                object : WifiP2pManager.ActionListener {
                    override fun onSuccess() {
                        Log.i(TAG, "Wi-Fi Direct group removed")
                        closeChannelCompat(channel)
                    }

                    override fun onFailure(reason: Int) {
                        Log.d(TAG, "Wi-Fi Direct removeGroup finished with code=$reason")
                        closeChannelCompat(channel)
                    }
                },
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to remove Wi-Fi Direct group", t)
        }
    }

    private fun closeChannelCompat(channel: WifiP2pManager.Channel) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
            runCatching { channel.close() }
        }
    }
}
