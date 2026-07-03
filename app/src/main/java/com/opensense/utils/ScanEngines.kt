package com.opensense.utils

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import com.opensense.data.model.ApkScanResult
import java.io.File
import java.security.MessageDigest

object ScanEngines {

    private const val TAG = "ScanEngines"

    // Dangerous Android permissions
    private val DANGEROUS_PERMISSIONS = setOf(
        "android.permission.READ_CONTACTS",
        "android.permission.WRITE_CONTACTS",
        "android.permission.GET_ACCOUNTS",
        "android.permission.READ_CALL_LOG",
        "android.permission.WRITE_CALL_LOG",
        "android.permission.CALL_PHONE",
        "android.permission.READ_PHONE_STATE",
        "android.permission.READ_PHONE_NUMBERS",
        "android.permission.ANSWER_PHONE_CALLS",
        "android.permission.SEND_SMS",
        "android.permission.RECEIVE_SMS",
        "android.permission.READ_SMS",
        "android.permission.RECEIVE_WAP_PUSH",
        "android.permission.RECEIVE_MMS",
        "android.permission.READ_EXTERNAL_STORAGE",
        "android.permission.WRITE_EXTERNAL_STORAGE",
        "android.permission.READ_MEDIA_IMAGES",
        "android.permission.READ_MEDIA_VIDEO",
        "android.permission.READ_MEDIA_AUDIO",
        "android.permission.CAMERA",
        "android.permission.RECORD_AUDIO",
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.ACCESS_COARSE_LOCATION",
        "android.permission.ACCESS_BACKGROUND_LOCATION",
        "android.permission.READ_CALENDAR",
        "android.permission.WRITE_CALENDAR",
        "android.permission.BODY_SENSORS",
        "android.permission.ACTIVITY_RECOGNITION",
        "android.permission.POST_NOTIFICATIONS",
        "android.permission.READ_MEDIA_VISUAL_USER_SELECTED"
    )

    // High-risk patterns in code/manifest
    private val HIGH_RISK_PATTERNS = listOf(
        "android.permission.SYSTEM_ALERT_WINDOW",
        "android.permission.WRITE_SECURE_SETTINGS",
        "android.permission.INSTALL_PACKAGES",
        "android.permission.DELETE_PACKAGES",
        "android.permission.MOUNT_UNMOUNT_FILESYSTEMS",
        "android.permission.ACCESS_SUPERUSER",
        "android.permission.READ_LOGS",
        "android.permission.DUMP",
        "android.permission.SET_DEBUG_APP",
        "android.permission.CHANGE_WIFI_STATE",
        "android.permission.ACCESS_WIFI_STATE",
        "反射调用",
        "Runtime.getRuntime().exec",
        "ProcessBuilder",
        "dalvik.system.DexClassLoader",
        "PathClassLoader"
    )

    fun scanApk(context: Context, apkPath: String): ApkScanResult {
        val file = File(apkPath)
        val pm = context.packageManager
        val packageInfo = pm.getPackageArchiveInfo(apkPath, PackageManager.GET_PERMISSIONS)
            ?: return createErrorResult(file.name)

        val appName = packageInfo.applicationInfo?.loadLabel(pm).toString()
        val packageName = packageInfo.packageName
        val version = packageInfo.versionName ?: "Unknown"
        val targetSdk = packageInfo.applicationInfo?.targetSdkVersion ?: 0
        val minSdk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            packageInfo.minSdkVersion
        } else {
            0
        }

        val permissions = packageInfo.requestedPermissions?.toList() ?: emptyList()
        val dangerousPerms = permissions.filter { it in DANGEROUS_PERMISSIONS }

        val issues = mutableListOf<String>()
        var score = 100

        // Check dangerous permissions
        when {
            dangerousPerms.size >= 10 -> {
                issues.add("Critical: ${dangerousPerms.size} dangerous permissions requested")
                score -= 40
            }
            dangerousPerms.size >= 7 -> {
                issues.add("High: ${dangerousPerms.size} dangerous permissions requested")
                score -= 30
            }
            dangerousPerms.size >= 4 -> {
                issues.add("Medium: ${dangerousPerms.size} dangerous permissions requested")
                score -= 20
            }
            dangerousPerms.isNotEmpty() -> {
                issues.add("Low: ${dangerousPerms.size} dangerous permissions requested")
                score -= 10
            }
        }

        // Check target SDK
        when {
            targetSdk < 23 -> {
                issues.add("Critical: Very old target SDK ($targetSdk)")
                score -= 30
            }
            targetSdk < 28 -> {
                issues.add("High: Old target SDK ($targetSdk)")
                score -= 20
            }
            targetSdk < 30 -> {
                issues.add("Medium: Outdated target SDK ($targetSdk)")
                score -= 10
            }
        }

        // Check file size
        val fileSizeMB = file.length() / (1024 * 1024)
        if (fileSizeMB > 100) {
            issues.add("Warning: Unusually large APK (${fileSizeMB}MB)")
            score -= 5
        }

        // Check debuggable
        if (packageInfo.applicationInfo?.flags?.and(android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            issues.add("Warning: App is debuggable")
            score -= 15
        }

        // Check allow backup
        if (packageInfo.applicationInfo?.flags?.and(android.content.pm.ApplicationInfo.FLAG_ALLOW_BACKUP) != 0) {
            issues.add("Info: Allow backup enabled")
            score -= 5
        }

        score = score.coerceIn(0, 100)

        val isSystemApp = (packageInfo.applicationInfo?.flags?.and(
            android.content.pm.ApplicationInfo.FLAG_SYSTEM
        ) ?: 0) != 0

        return ApkScanResult(
            packageName = packageName,
            appName = appName,
            version = version,
            targetSdk = targetSdk,
            minSdk = minSdk,
            permissions = permissions,
            dangerousPermissions = dangerousPerms,
            score = score,
            issues = issues,
            isSystemApp = isSystemApp,
            lastUpdated = "Unknown"
        )
    }

    private fun createErrorResult(fileName: String): ApkScanResult {
        return ApkScanResult(
            packageName = "unknown",
            appName = fileName,
            version = "Unknown",
            targetSdk = 0,
            minSdk = 0,
            permissions = emptyList(),
            dangerousPermissions = emptyList(),
            score = 0,
            issues = listOf("Error: Could not parse APK file"),
            isSystemApp = false,
            lastUpdated = "Unknown"
        )
    }

    fun calculateFileHash(filePath: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val file = File(filePath)
            val bytes = file.readBytes()
            val hash = digest.digest(bytes)
            hash.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            "Error calculating hash"
        }
    }

    fun analyzeUrl(url: String): Pair<Int, List<String>> {
        var score = 100
        val issues = mutableListOf<String>()

        // Check for HTTP
        if (url.startsWith("http://") && !url.startsWith("http://localhost")) {
            issues.add("Warning: Using unencrypted HTTP connection")
            score -= 15
        }

        // Check for IP address instead of domain
        val ipPattern = Regex("""https?://\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3}""")
        if (ipPattern.containsMatchIn(url)) {
            issues.add("Warning: Using IP address instead of domain name")
            score -= 20
        }

        // Check for suspicious TLDs
        val suspiciousTlds = listOf(".xyz", ".tk", ".ml", ".ga", ".cf", ".gq", ".top", ".buzz", ".club")
        if (suspiciousTlds.any { url.lowercase().endsWith(it) }) {
            issues.add("High: Suspicious top-level domain")
            score -= 25
        }

        // Check for URL shorteners
        val shorteners = listOf("bit.ly", "tinyurl.com", "goo.gl", "t.co", "ow.ly", "is.gd")
        if (shorteners.any { url.lowercase().contains(it) }) {
            issues.add("Medium: URL shortener detected (destination hidden)")
            score -= 15
        }

        // Check for excessive subdomains
        val subdomains = url.removePrefix("https://").removePrefix("http://").split(".")
        if (subdomains.size > 4) {
            issues.add("Info: Excessive subdomains detected")
            score -= 5
        }

        // Check for encoded characters
        if (url.contains("%") && url.contains("@")) {
            issues.add("Warning: URL contains encoded characters (possible phishing)")
            score -= 25
        }

        // Check for suspicious keywords
        val suspiciousKeywords = listOf("login", "signin", "verify", "update", "confirm", "banking", "secure", "account")
        if (suspiciousKeywords.count { url.lowercase().contains(it) } >= 2) {
            issues.add("High: Multiple suspicious keywords found")
            score -= 20
        }

        // Check domain length
        val domain = url.removePrefix("https://").removePrefix("http://").split("/")[0]
        if (domain.length > 50) {
            issues.add("Info: Unusually long domain name")
            score -= 5
        }

        score = score.coerceIn(0, 100)
        return Pair(score, issues)
    }

    fun analyzeLogFile(logContent: String): Pair<Int, List<String>> {
        var score = 100
        val issues = mutableListOf<String>()
        val lines = logContent.lines()

        var errorCount = 0
        var warningCount = 0
        var securityEvents = 0
        var crashCount = 0

        val securityPatterns = listOf(
            "SECURITY",
            "UNAUTHORIZED",
            "FORBIDDEN",
            "authentication failed",
            "permission denied",
            "brute force",
            "intrusion",
            "malware",
            "virus",
            "trojan",
            "suspicious"
        )

        val crashPatterns = listOf(
            "FATAL EXCEPTION",
            "ANR in",
            "OutOfMemoryError",
            "StackOverflowError",
            "NullPointerException",
            "Crash"
        )

        for (line in lines) {
            when {
                line.contains("ERROR", ignoreCase = true) -> errorCount++
                line.contains("WARNING", ignoreCase = true) -> warningCount++
                crashPatterns.any { line.contains(it, ignoreCase = true) } -> crashCount++
                securityPatterns.any { line.contains(it, ignoreCase = true) } -> securityEvents++
            }
        }

        // Score deductions
        when {
            errorCount > 50 -> {
                issues.add("Critical: $errorCount errors found")
                score -= 35
            }
            errorCount > 20 -> {
                issues.add("High: $errorCount errors found")
                score -= 25
            }
            errorCount > 5 -> {
                issues.add("Medium: $errorCount errors found")
                score -= 15
            }
        }

        if (crashCount > 0) {
            issues.add("Critical: $crashCount crash events detected")
            score -= 30
        }

        if (securityEvents > 0) {
            issues.add("High: $securityEvents security-related events found")
            score -= 25
        }

        if (warningCount > 30) {
            issues.add("Medium: $warningCount warnings found")
            score -= 10
        }

        score = score.coerceIn(0, 100)
        return Pair(score, issues)
    }
}
