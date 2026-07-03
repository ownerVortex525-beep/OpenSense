package com.opensense.ui.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.opensense.ui.theme.*
import com.opensense.ui.components.SecurityScoreIndicator
import com.opensense.ui.components.MiniScoreCard
import com.opensense.ui.navigation.Screen

@Composable
fun DashboardScreen(navController: NavController) {
    val scrollState = rememberScrollState()

    // Simulated scores
    val overallScore = 72
    val urlScore = 85
    val networkScore = 65
    val appScore = 70
    val fileScore = 78

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Main Score
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCard)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "OVERALL SECURITY",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    letterSpacing = 3.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                SecurityScoreIndicator(score = overallScore)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Your device has moderate security",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Quick Score Cards
        Text(
            text = "SCORE BREAKDOWN",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MiniScoreCard(title = "URL", score = urlScore, icon = "🔗")
            MiniScoreCard(title = "Network", score = networkScore, icon = "🌐")
            MiniScoreCard(title = "Apps", score = appScore, icon = "📱")
            MiniScoreCard(title = "Files", score = fileScore, icon = "📁")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Actions
        Text(
            text = "QUICK ACTIONS",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Link,
                label = "Scan URL",
                color = CyberBlue,
                onClick = { navController.navigate(Screen.Scanner.route) }
            )
            QuickActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Android,
                label = "Scan APK",
                color = CyberPurple,
                onClick = { navController.navigate(Screen.Scanner.route) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Wifi,
                label = "Network Scan",
                color = CyberCyan,
                onClick = { navController.navigate(Screen.Scanner.route) }
            )
            QuickActionButton(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Description,
                label = "Scan Log",
                color = CyberPink,
                onClick = { navController.navigate(Screen.Scanner.route) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Threat Alerts
        Text(
            text = "RECENT ALERTS",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        ThreatAlertCard(
            title = "Suspicious Permission Detected",
            description = "App 'SampleApp' requests 12 dangerous permissions",
            severity = "HIGH",
            color = DangerRed
        )
        Spacer(modifier = Modifier.height(8.dp))
        ThreatAlertCard(
            title = "HTTP Connection Detected",
            description = "Unencrypted connection to example.com",
            severity = "MEDIUM",
            color = WarningYellow
        )
        Spacer(modifier = Modifier.height(8.dp))
        ThreatAlertCard(
            title = "Root Access Detected",
            description = "Your device appears to be rooted",
            severity = "CRITICAL",
            color = CriticalRed
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Security Tips
        Text(
            text = "SECURITY TIPS",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        SecurityTipCard(
            tip = "Keep your device updated to the latest Android version for security patches.",
            icon = Icons.Filled.SystemUpdate
        )
        Spacer(modifier = Modifier.height(8.dp))
        SecurityTipCard(
            tip = "Avoid connecting to public WiFi without a VPN for secure browsing.",
            icon = Icons.Filled.WifiOff
        )
    }
}

@Composable
fun QuickActionButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DarkSurfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = color,
            fontSize = 12.sp
        )
    }
}

@Composable
fun ThreatAlertCard(
    title: String,
    description: String,
    severity: String,
    color: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Text(
                text = severity,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SecurityTipCard(
    tip: String,
    icon: ImageVector
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CyberBlue,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = tip,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
