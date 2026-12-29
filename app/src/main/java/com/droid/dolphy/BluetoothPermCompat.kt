package com.droid.dolphy

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Android 11 compatibility shim for Android 12+ (API 31) Bluetooth runtime permissions.
 *
 * On API < 31 the BLUETOOTH_CONNECT / BLUETOOTH_SCAN / BLUETOOTH_ADVERTISE runtime
 * permissions do not exist, so checkSelfPermission() always returns DENIED. Map them to
 * the legacy permission model instead: BLUETOOTH / BLUETOOTH_ADMIN (install-time) and
 * ACCESS_FINE_LOCATION (required for Bluetooth scanning on Android 11).
 *
 * Returns the same value as Context.checkSelfPermission():
 * PackageManager.PERMISSION_GRANTED or PackageManager.PERMISSION_DENIED.
 */
object BluetoothPermCompat {
    fun check(context: Context, permission: String): Int {
        val target = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permission
        } else {
            when (permission) {
                Manifest.permission.BLUETOOTH_CONNECT -> Manifest.permission.BLUETOOTH
                Manifest.permission.BLUETOOTH_SCAN -> Manifest.permission.ACCESS_FINE_LOCATION
                Manifest.permission.BLUETOOTH_ADVERTISE -> Manifest.permission.BLUETOOTH_ADMIN
                else -> permission
            }
        }
        return if (ContextCompat.checkSelfPermission(context, target) == PackageManager.PERMISSION_GRANTED) {
            PackageManager.PERMISSION_GRANTED
        } else {
            PackageManager.PERMISSION_DENIED
        }
    }
}
