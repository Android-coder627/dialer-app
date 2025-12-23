package com.mytechbro.dialer.deviceowner

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.util.Log

object DeviceOwnerHelper {

    private const val TAG = "DeviceOwnerHelper"

    fun isDeviceOwner(context: Context): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE)
                as DevicePolicyManager

        val admin = ComponentName(
            context,
            MyDeviceAdminReceiver::class.java
        )

        val isOwner = dpm.isDeviceOwnerApp(context.packageName)
        Log.d(TAG, "isDeviceOwner = $isOwner")
        return isOwner
    }

    fun applyBasePolicies(context: Context) {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE)
                as DevicePolicyManager

        val admin = ComponentName(
            context,
            MyDeviceAdminReceiver::class.java
        )

        if (!dpm.isDeviceOwnerApp(context.packageName)) {
            Log.e(TAG, "Not device owner, cannot apply policies")
            return
        }

        // Example enterprise signals
        dpm.setCameraDisabled(admin, false)
        dpm.setStatusBarDisabled(admin, false)

        Log.i(TAG, "Base MDM policies applied")
    }

}
