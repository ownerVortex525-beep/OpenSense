package com.opensense.ui.screens.settings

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opensense.ui.theme.*

@Composable
fun SettingsScreen() {
    val scrollState = rememberScrollState()
    var notificationsEnabled by remember { mutableStateOf(true) }
    var autoScanEnabled by remember { mutableStateOf(false) }
    var darkModeEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // General Settings
        Text(
            text = "GENERAL",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column {
                SettingsSwitchRow(
                    icon = Icons.Filled.Notifications,
                    title = "Notifications",
                    subtitle = "Get alerts for threats",
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it }
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsSwitchRow(
                    icon = Icons.Filled.Shield,
                    title = "Auto Scan",
                    subtitle = "Automatically scan new files",
                    checked = autoScanEnabled,
                    onCheckedChange = { autoScanEnabled = it }
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsSwitchRow(
                    icon = Icons.Filled.DarkMode,
                    title = "Dark Mode",
                    subtitle = "Always use dark theme",
                    checked = darkModeEnabled,
                    onCheckedChange = { darkModeEnabled = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Scan Settings
        Text(
            text = "SCAN SETTINGS",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column {
                SettingsClickRow(
                    icon = Icons.Filled.Speed,
                    title = "Scan Speed",
                    subtitle = "Balanced",
                    onClick = { }
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsClickRow(
                    icon = Icons.Filled.Cloud,
                    title = "API Integration",
                    subtitle = "VirusTotal, AbuseIPDB",
                    onClick = { }
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsClickRow(
                    icon = Icons.Filled.Update,
                    title = "Threat Database",
                    subtitle = "Last updated: Today",
                    onClick = { }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Data Management
        Text(
            text = "DATA MANAGEMENT",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column {
                SettingsClickRow(
                    icon = Icons.Filled.DeleteSweep,
                    title = "Clear Scan History",
                    subtitle = "Delete all scan results",
                    onClick = { }
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsClickRow(
                    icon = Icons.Filled.Storage,
                    title = "Storage Usage",
                    subtitle = "12.5 MB",
                    onClick = { }
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsClickRow(
                    icon = Icons.Filled.FileDownload,
                    title = "Export Reports",
                    subtitle = "Save reports to device",
                    onClick = { }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // About
        Text(
            text = "ABOUT",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column {
                SettingsClickRow(
                    icon = Icons.Filled.Info,
                    title = "Version",
                    subtitle = "1.0.0",
                    onClick = { }
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsClickRow(
                    icon = Icons.Filled.Description,
                    title = "Privacy Policy",
                    subtitle = "",
                    onClick = { }
                )
                HorizontalDivider(color = DarkSurfaceVariant)
                SettingsClickRow(
                    icon = Icons.Filled.Star,
                    title = "Rate OpenSense",
                    subtitle = "",
                    onClick = { }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CyberBlue,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CyberBlue,
                checkedTrackColor = DarkSurfaceVariant,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = DarkSurfaceVariant
            )
        )
    }
}

@Composable
fun SettingsClickRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CyberBlue,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}
