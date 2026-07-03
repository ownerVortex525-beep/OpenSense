package com.opensense.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.WindowManager
import com.opensense.data.model.DeviceInfo
import java.io.File
import java.net.InetAddress
import java.net.NetworkInterface
import java.util.Locale

object DeviceUtils {

    fun getDeviceInfo(context: Context): DeviceInfo {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val display = wm.defaultDisplay
        val metrics = DisplayMetrics()
        display.getMetrics(metrics)

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        val memInfo = android.app.ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)

        val stat = StatFs(Environment.getDataDirectory().path)
        val totalStorage = stat.totalBytes / (1024 * 1024)
        val availableStorage = stat.availableBytes / (1024 * 1024)

        val totalRam = memInfo.totalMem / (1024 * 1024)
        val availableRam = memInfo.availMem / (1024 * 1024)

        val installedApps = context.packageManager.getInstalledPackages(0).size

        return DeviceInfo(
            model = Build.MODEL,
            manufacturer = Build.MANUFACTURER,
            androidVersion = Build.VERSION.RELEASE,
            sdkVersion = Build.VERSION.SDK_INT,
            securityPatch = Build.VERSION.SECURITY_PATCH ?: "Unknown",
            buildNumber = Build.DISPLAY,
            totalRam = "${totalRam} MB",
            availableRam = "${availableRam} MB",
            totalStorage = "${totalStorage} MB",
            availableStorage = "${availableStorage} MB",
            screenResolution = "${metrics.widthPixels} x ${metrics.heightPixels}",
            kernelVersion = System.getProperty("os.version") ?: "Unknown",
            isRooted = checkRoot(),
            isDeveloperMode = Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0
            ) != 0,
            isUsbDebugging = Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.ADB_ENABLED, 0
            ) != 0,
            isEncryptionEnabled = isDeviceEncrypted(context),
            wifiName = getWifiName(context),
            ipAddress = getIPAddress(),
            macAddress = getMACAddress(),
            installedApps = installedApps,
            batteryHealth = "Good",
            batteryLevel = getBatteryLevel(context)
        )
    }

    private fun checkRoot(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk",
            "/system/xbin/su",
            "/system/bin/su",
            "/sbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su"
        )
        return paths.any { File(it).exists() }
    }

    private fun isDeviceEncrypted(context: Context): Boolean {
        return try {
            val pm = context.getSystemService(Context.USER_SERVICE) as android.os.UserManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                pm.isDeviceSecure
            } else {
                true
            }
        } catch (e: Exception) {
            true
        }
    }

    private fun getWifiName(context: Context): String {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as android.net.wifi.WifiManager
            val wifiInfo = wifiManager.connectionInfo
            wifiInfo.ssid?.replace("\"", "") ?: "Not Connected"
        } catch (e: Exception) {
            "Unknown"
        }
    }

    private fun getIPAddress(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (!address.isLoopbackAddress) {
                        return address.hostAddress ?: "Unknown"
                    }
                }
            }
        } catch (e: Exception) {
            return "Unknown"
        }
        return "Unknown"
    }

    private fun getMACAddress(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                if (networkInterface.name.equals("wlan0", ignoreCase = true)) {
                    val mac = networkInterface.hardwareAddress
                    if (mac != null) {
                        return mac.joinToString(":") {
                            String.format("%02X", it)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            return "Unknown"
        }
        return "Unknown"
    }

    private fun getBatteryLevel(context: Context): Int {
        return try {
            val batteryIntent = context.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
            val level = batteryIntent?.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryIntent?.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, -1) ?: -1
            if (level != -1 && scale != -1) {
                (level * 100 / scale.toFloat()).toInt()
            } else {
                0
            }
        } catch (e: Exception) {
            0
        }
    }
}
