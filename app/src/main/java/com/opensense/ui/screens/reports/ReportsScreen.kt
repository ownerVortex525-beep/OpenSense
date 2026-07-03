package com.opensense.ui.screens.reports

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opensense.ui.theme.*

@Composable
fun ReportsScreen() {
    val scrollState = rememberScrollState()
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Summary Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryCard(
                modifier = Modifier.weight(1f),
                title = "Total Scans",
                value = "24",
                icon = Icons.Filled.Scanner,
                color = CyberBlue
            )
            SummaryCard(
                modifier = Modifier.weight(1f),
                title = "Threats Found",
                value = "3",
                icon = Icons.Filled.Warning,
                color = DangerRed
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryCard(
                modifier = Modifier.weight(1f),
                title = "Avg Score",
                value = "72",
                icon = Icons.Filled.Analytics,
                color = WarningYellow
            )
            SummaryCard(
                modifier = Modifier.weight(1f),
                title = "Last Scan",
                value = "Today",
                icon = Icons.Filled.Schedule,
                color = SafeGreen
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Recent Scans
        Text(
            text = "RECENT SCANS",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        ScanHistoryItem(
            type = "URL",
            target = "https://example.com",
            score = 85,
            time = "2 min ago"
        )
        Spacer(modifier = Modifier.height(8.dp))
        ScanHistoryItem(
            type = "APK",
            target = "com.suspicious.app",
            score = 35,
            time = "1 hour ago"
        )
        Spacer(modifier = Modifier.height(8.dp))
        ScanHistoryItem(
            type = "LOG",
            target = "system_log.txt",
            score = 62,
            time = "3 hours ago"
        )
        Spacer(modifier = Modifier.height(8.dp))
        ScanHistoryItem(
            type = "FILE",
            target = "document.pdf",
            score = 90,
            time = "Yesterday"
        )
        Spacer(modifier = Modifier.height(8.dp))
        ScanHistoryItem(
            type = "NETWORK",
            target = "192.168.1.0/24",
            score = 70,
            time = "Yesterday"
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Export Button
        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(Icons.Filled.FileDownload, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Export All Reports")
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun SummaryCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
fun ScanHistoryItem(
    type: String,
    target: String,
    score: Int,
    time: String
) {
    val scoreColor = when {
        score >= 80 -> SafeGreen
        score >= 60 -> WarningYellow
        score >= 40 -> DangerRed
        else -> CriticalRed
    }

    val typeColor = when (type) {
        "URL" -> CyberBlue
        "APK" -> CyberPurple
        "FILE" -> CyberCyan
        "LOG" -> CyberPink
        "NETWORK" -> CyberBlue
        else -> TextSecondary
    }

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
            // Type badge
            Surface(
                modifier = Modifier,
                shape = RoundedCornerShape(4.dp),
                color = typeColor.copy(alpha = 0.2f)
            ) {
                Text(
                    text = type,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = typeColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = target,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Text(
                    text = time,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }

            // Score
            Text(
                text = "$score",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = scoreColor
            )
        }
    }
}
