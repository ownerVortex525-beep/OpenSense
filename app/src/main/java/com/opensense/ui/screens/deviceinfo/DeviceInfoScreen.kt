package com.opensense.ui.screens.deviceinfo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opensense.ui.theme.*
import com.opensense.data.model.DeviceInfo
import com.opensense.utils.DeviceUtils

@Composable
fun DeviceInfoScreen() {
    val context = LocalContext.current
    val deviceInfo = remember { DeviceUtils.getDeviceInfo(context) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Device Overview
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.PhoneAndroid,
                        contentDescription = null,
                        tint = CyberBlue,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${deviceInfo.manufacturer} ${deviceInfo.model}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Android ${deviceInfo.androidVersion} (SDK ${deviceInfo.sdkVersion})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Security Status
        Text(
            text = "SECURITY STATUS",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                SecurityStatusRow(
                    label = "Root Status",
                    value = if (deviceInfo.isRooted) "ROOTED" else "Not Rooted",
                    icon = Icons.Filled.Security,
                    isGood = !deviceInfo.isRooted
                )
                HorizontalDivider(color = DarkSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
                SecurityStatusRow(
                    label = "Developer Mode",
                    value = if (deviceInfo.isDeveloperMode) "Enabled" else "Disabled",
                    icon = Icons.Filled.DeveloperMode,
                    isGood = !deviceInfo.isDeveloperMode
                )
                HorizontalDivider(color = DarkSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
                SecurityStatusRow(
                    label = "USB Debugging",
                    value = if (deviceInfo.isUsbDebugging) "Enabled" else "Disabled",
                    icon = Icons.Filled.Usb,
                    isGood = !deviceInfo.isUsbDebugging
                )
                HorizontalDivider(color = DarkSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
                SecurityStatusRow(
                    label = "Encryption",
                    value = if (deviceInfo.isEncryptionEnabled) "Enabled" else "Disabled",
                    icon = Icons.Filled.Lock,
                    isGood = deviceInfo.isEncryptionEnabled
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hardware Info
        Text(
            text = "HARDWARE",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                DeviceInfoRow(label = "Manufacturer", value = deviceInfo.manufacturer, icon = Icons.Filled.Business)
                DeviceInfoRow(label = "Model", value = deviceInfo.model, icon = Icons.Filled.PhoneAndroid)
                DeviceInfoRow(label = "Screen", value = deviceInfo.screenResolution, icon = Icons.Filled.ScreenRotation)
                DeviceInfoRow(label = "Total RAM", value = deviceInfo.totalRam, icon = Icons.Filled.Memory)
                DeviceInfoRow(label = "Available RAM", value = deviceInfo.availableRam, icon = Icons.Filled.SdStorage)
                DeviceInfoRow(label = "Total Storage", value = deviceInfo.totalStorage, icon = Icons.Filled.Storage)
                DeviceInfoRow(label = "Available Storage", value = deviceInfo.availableStorage, icon = Icons.Filled.Folder)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Software Info
        Text(
            text = "SOFTWARE",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                DeviceInfoRow(label = "Android Version", value = deviceInfo.androidVersion, icon = Icons.Filled.Android)
                DeviceInfoRow(label = "SDK Version", value = deviceInfo.sdkVersion.toString(), icon = Icons.Filled.Code)
                DeviceInfoRow(label = "Security Patch", value = deviceInfo.securityPatch, icon = Icons.Filled.SecurityUpdate)
                DeviceInfoRow(label = "Build Number", value = deviceInfo.buildNumber, icon = Icons.Filled.Build)
                DeviceInfoRow(label = "Kernel", value = deviceInfo.kernelVersion, icon = Icons.Filled.Memory)
                DeviceInfoRow(label = "Installed Apps", value = deviceInfo.installedApps.toString(), icon = Icons.Filled.Apps)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Network Info
        Text(
            text = "NETWORK",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                DeviceInfoRow(label = "WiFi Network", value = deviceInfo.wifiName, icon = Icons.Filled.Wifi)
                DeviceInfoRow(label = "IP Address", value = deviceInfo.ipAddress, icon = Icons.Filled.SignalWifi4Bar)
                DeviceInfoRow(label = "MAC Address", value = deviceInfo.macAddress, icon = Icons.Filled.Router)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Battery
        Text(
            text = "BATTERY",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                DeviceInfoRow(label = "Battery Level", value = "${deviceInfo.batteryLevel}%", icon = Icons.Filled.Battery5Bar)
                DeviceInfoRow(label = "Health", value = deviceInfo.batteryHealth, icon = Icons.Filled.MonitorHeart)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun SecurityStatusRow(
    label: String,
    value: String,
    icon: ImageVector,
    isGood: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isGood) SafeGreen else DangerRed,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = if (isGood) SafeGreen else DangerRed
        )
    }
}

@Composable
fun DeviceInfoRow(
    label: String,
    value: String,
    icon: ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CyberBlue,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary
        )
    }
}
