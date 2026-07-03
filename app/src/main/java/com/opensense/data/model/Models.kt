package com.opensense.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_results")
data class ScanResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scanType: String,
    val target: String,
    val score: Int,
    val dangerLevel: String,
    val issues: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "threat_signatures")
data class ThreatSignature(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pattern: String,
    val type: String,
    val severity: String
)

data class SecurityScore(
    val overall: Int,
    val urlScore: Int,
    val networkScore: Int,
    val appScore: Int,
    val fileScore: Int
)

data class DeviceInfo(
    val model: String,
    val manufacturer: String,
    val androidVersion: String,
    val sdkVersion: Int,
    val securityPatch: String,
    val buildNumber: String,
    val totalRam: String,
    val availableRam: String,
    val totalStorage: String,
    val availableStorage: String,
    val screenResolution: String,
    val kernelVersion: String,
    val isRooted: Boolean,
    val isDeveloperMode: Boolean,
    val isUsbDebugging: Boolean,
    val isEncryptionEnabled: Boolean,
    val wifiName: String,
    val ipAddress: String,
    val macAddress: String,
    val installedApps: Int,
    val batteryHealth: String,
    val batteryLevel: Int
)

data class UrlScanResult(
    val url: String,
    val isSafe: Boolean,
    val score: Int,
    val threats: List<String>,
    val sslValid: Boolean,
    val domainAge: String,
    val hostingCountry: String,
    val responseCode: Int
)

data class ApkScanResult(
    val packageName: String,
    val appName: String,
    val version: String,
    val targetSdk: Int,
    val minSdk: Int,
    val permissions: List<String>,
    val dangerousPermissions: List<String>,
    val score: Int,
    val issues: List<String>,
    val isSystemApp: Boolean,
    val lastUpdated: String
)

data class NetworkScanResult(
    val deviceId: String,
    val ipAddress: String,
    val macAddress: String,
    val hostname: String,
    val isOpen: Boolean,
    val ports: List<OpenPort>,
    val osGuess: String
)

data class OpenPort(
    val port: Int,
    val service: String,
    val state: String,
    val risk: String
)

data class LogEntry(
    val timestamp: String,
    val level: String,
    val tag: String,
    val message: String,
    val isSuspicious: Boolean
)

data class QuickScanResult(
    val scanType: String,
    val icon: String,
    val title: String,
    val description: String,
    val score: Int
)
