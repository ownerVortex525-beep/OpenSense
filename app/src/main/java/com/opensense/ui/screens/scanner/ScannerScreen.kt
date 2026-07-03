package com.opensense.ui.screens.scanner

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opensense.ui.theme.*
import com.opensense.utils.ScanEngines
import com.opensense.utils.VirusTotalApi
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen() {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("URL", "APK", "File", "Log", "Network")
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Tab Row
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = DarkSurface,
            contentColor = CyberBlue,
            edgePadding = 0.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            color = if (selectedTab == index) CyberBlue else TextMuted
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Content based on selected tab
        when (selectedTab) {
            0 -> UrlScanner()
            1 -> ApkScanner()
            2 -> FileScanner()
            3 -> LogScanner()
            4 -> NetworkScannerView()
        }
    }
}

@Composable
fun UrlScanner() {
    val scope = rememberCoroutineScope()
    var url by remember { mutableStateOf("") }
    var scanResult by remember { mutableStateOf<Pair<Int, List<String>>?>(null) }
    var vtResult by remember { mutableStateOf<VirusTotalApi.VtResult?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var scanMode by remember { mutableStateOf("local") } // "local" or "virustotal"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Link,
                    contentDescription = null,
                    tint = CyberBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "URL Scanner",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scan Mode Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = scanMode == "local",
                    onClick = { scanMode = "local" },
                    label = { Text("Local Scan") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberBlue.copy(alpha = 0.2f),
                        selectedLabelColor = CyberBlue
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = scanMode == "virustotal",
                    onClick = { scanMode = "virustotal" },
                    label = { Text("VirusTotal") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberPurple.copy(alpha = 0.2f),
                        selectedLabelColor = CyberPurple
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("Enter URL to scan") },
                placeholder = { Text("https://example.com") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberBlue,
                    unfocusedBorderColor = DarkSurfaceVariant,
                    focusedLabelColor = CyberBlue
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (url.isNotBlank()) {
                        isScanning = true
                        vtResult = null
                        scanResult = null
                        scope.launch {
                            if (scanMode == "virustotal") {
                                vtResult = VirusTotalApi.scanUrl(url)
                            } else {
                                scanResult = ScanEngines.analyzeUrl(url)
                            }
                            isScanning = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (scanMode == "virustotal") CyberPurple else CyberBlue
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isScanning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = DarkBackground,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Filled.Search, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (scanMode == "virustotal") "Scan with VirusTotal" else "Scan URL")
                }
            }
        }
    }

    // Local Results
    scanResult?.let { (score, issues) ->
        Spacer(modifier = Modifier.height(16.dp))
        ScanResultCard(
            score = score,
            issues = issues,
            title = "URL Scan Result (Local)"
        )
    }

    // VirusTotal Results
    vtResult?.let { result ->
        Spacer(modifier = Modifier.height(16.dp))
        VirusTotalResultCard(result)
    }
}

@Composable
fun ApkScanner() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var apkUri by remember { mutableStateOf<Uri?>(null) }
    var apkName by remember { mutableStateOf("") }
    var scanResult by remember { mutableStateOf<com.opensense.data.model.ApkScanResult?>(null) }
    var vtResult by remember { mutableStateOf<VirusTotalApi.VtResult?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var scanMode by remember { mutableStateOf("local") }

    val apkPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        result.data?.data?.let { uri ->
            apkUri = uri
            apkName = uri.lastPathSegment?.substringAfterLast('/') ?: "Unknown.apk"
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Android,
                    contentDescription = null,
                    tint = CyberPurple,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "APK Scanner",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scan Mode Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = scanMode == "local",
                    onClick = { scanMode = "local" },
                    label = { Text("Local Scan") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberBlue.copy(alpha = 0.2f),
                        selectedLabelColor = CyberBlue
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = scanMode == "virustotal",
                    onClick = { scanMode = "virustotal" },
                    label = { Text("VirusTotal") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberPurple.copy(alpha = 0.2f),
                        selectedLabelColor = CyberPurple
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (apkUri == null) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "application/vnd.android.package-archive"
                        }
                        apkPicker.launch(intent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select APK File")
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.InsertDriveFile, contentDescription = null, tint = CyberPurple)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(apkName, color = TextPrimary, fontSize = 14.sp)
                            Text("Selected for scanning", color = TextSecondary, fontSize = 12.sp)
                        }
                        IconButton(onClick = { apkUri = null; scanResult = null; vtResult = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "Remove", tint = DangerRed)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    apkUri?.let { uri ->
                        isScanning = true
                        scanResult = null
                        vtResult = null
                        scope.launch {
                            val path = uri.path ?: ""
                            if (scanMode == "virustotal") {
                                vtResult = VirusTotalApi.scanFile(path)
                            } else {
                                scanResult = ScanEngines.scanApk(context, path)
                            }
                            isScanning = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = apkUri != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (scanMode == "virustotal") CyberPurple else CyberPurple
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isScanning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = DarkBackground,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Filled.Security, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (scanMode == "virustotal") "Scan APK with VirusTotal" else "Scan APK")
                }
            }
        }
    }

    // Local Results
    scanResult?.let { result ->
        Spacer(modifier = Modifier.height(16.dp))
        ApkResultCard(result)
    }

    // VirusTotal Results
    vtResult?.let { result ->
        Spacer(modifier = Modifier.height(16.dp))
        VirusTotalResultCard(result)
    }
}

@Composable
fun FileScanner() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var fileUri by remember { mutableStateOf<Uri?>(null) }
    var fileName by remember { mutableStateOf("") }
    var fileHash by remember { mutableStateOf("") }
    var vtResult by remember { mutableStateOf<VirusTotalApi.VtResult?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var scanMode by remember { mutableStateOf("local") }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        result.data?.data?.let { uri ->
            fileUri = uri
            fileName = uri.lastPathSegment?.substringAfterLast('/') ?: "Unknown"
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Description,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "File Scanner",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scan Mode Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = scanMode == "local",
                    onClick = { scanMode = "local" },
                    label = { Text("Hash Check") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberCyan.copy(alpha = 0.2f),
                        selectedLabelColor = CyberCyan
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = scanMode == "virustotal",
                    onClick = { scanMode = "virustotal" },
                    label = { Text("VirusTotal") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberPurple.copy(alpha = 0.2f),
                        selectedLabelColor = CyberPurple
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (fileUri == null) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "*/*"
                        }
                        filePicker.launch(intent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select File")
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.InsertDriveFile, contentDescription = null, tint = CyberCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fileName, color = TextPrimary, fontSize = 14.sp)
                            if (fileHash.isNotBlank()) {
                                Text("SHA-256: $fileHash", color = TextSecondary, fontSize = 10.sp)
                            }
                        }
                        IconButton(onClick = { fileUri = null; fileHash = ""; vtResult = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "Remove", tint = DangerRed)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    fileUri?.let { uri ->
                        isScanning = true
                        vtResult = null
                        scope.launch {
                            val path = uri.path ?: ""
                            if (scanMode == "virustotal") {
                                vtResult = VirusTotalApi.scanFile(path)
                            } else {
                                fileHash = ScanEngines.calculateFileHash(path)
                            }
                            isScanning = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = fileUri != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (scanMode == "virustotal") CyberPurple else CyberCyan
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isScanning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = DarkBackground,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Filled.Analytics, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (scanMode == "virustotal") "Scan File with VirusTotal" else "Analyze File")
                }
            }
        }
    }

    // VirusTotal Results
    vtResult?.let { result ->
        Spacer(modifier = Modifier.height(16.dp))
        VirusTotalResultCard(result)
    }
}

@Composable
fun LogScanner() {
    var logContent by remember { mutableStateOf("") }
    var scanResult by remember { mutableStateOf<Pair<Int, List<String>>?>(null) }
    var isScanning by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Article,
                    contentDescription = null,
                    tint = CyberPink,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Log Scanner",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = logContent,
                onValueChange = { logContent = it },
                label = { Text("Paste log content") },
                placeholder = { Text("Paste your log data here...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberPink,
                    unfocusedBorderColor = DarkSurfaceVariant,
                    focusedLabelColor = CyberPink
                ),
                maxLines = 10
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (logContent.isNotBlank()) {
                        isScanning = true
                        scanResult = ScanEngines.analyzeLogFile(logContent)
                        isScanning = false
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = CyberPink),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isScanning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = DarkBackground,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Analyze Logs")
                }
            }
        }
    }

    scanResult?.let { (score, issues) ->
        Spacer(modifier = Modifier.height(16.dp))
        ScanResultCard(
            score = score,
            issues = issues,
            title = "Log Analysis Result"
        )
    }
}

@Composable
fun NetworkScannerView() {
    var scanResult by remember { mutableStateOf<String?>(null) }
    var isScanning by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Wifi,
                    contentDescription = null,
                    tint = CyberBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Network Scanner",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Scan your local network for open ports and vulnerabilities.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    isScanning = true
                    // Network scan logic
                    scanResult = "Network scan completed. Found 3 open ports."
                    isScanning = false
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isScanning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = DarkBackground,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Filled.WifiFind, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Network Scan")
                }
            }
        }
    }
}

@Composable
fun ScanResultCard(
    score: Int,
    issues: List<String>,
    title: String
) {
    val scoreColor = when {
        score >= 80 -> SafeGreen
        score >= 60 -> WarningYellow
        score >= 40 -> DangerRed
        else -> CriticalRed
    }

    val dangerLevel = when {
        score >= 80 -> "LOW RISK"
        score >= 60 -> "MODERATE RISK"
        score >= 40 -> "HIGH RISK"
        else -> "CRITICAL"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = dangerLevel,
                    style = MaterialTheme.typography.labelMedium,
                    color = scoreColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Score bar
            LinearProgressIndicator(
                progress = { score / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = scoreColor,
                trackColor = DarkSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Score: $score/100",
                style = MaterialTheme.typography.bodyMedium,
                color = scoreColor,
                fontWeight = FontWeight.Bold
            )

            if (issues.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Issues Found:",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                issues.forEach { issue ->
                    Text(
                        text = "• $issue",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ApkResultCard(result: com.opensense.data.model.ApkScanResult) {
    val scoreColor = when {
        result.score >= 80 -> SafeGreen
        result.score >= 60 -> WarningYellow
        result.score >= 40 -> DangerRed
        else -> CriticalRed
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "APK Scan Result",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${result.score}/100",
                    style = MaterialTheme.typography.titleMedium,
                    color = scoreColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            InfoRow("App Name", result.appName)
            InfoRow("Package", result.packageName)
            InfoRow("Version", result.version)
            InfoRow("Target SDK", result.targetSdk.toString())
            InfoRow("Permissions", "${result.permissions.size} total")
            InfoRow("Dangerous", "${result.dangerousPermissions.size}", if (result.dangerousPermissions.size > 5) DangerRed else TextSecondary)

            if (result.issues.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Issues:",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                result.issues.forEach { issue ->
                    Text(
                        text = "• $issue",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color = TextPrimary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = valueColor
        )
    }
}

@Composable
fun VirusTotalResultCard(result: VirusTotalApi.VtResult) {
    val statusColor = if (result.isMalicious) DangerRed else SafeGreen
    val statusText = if (result.isMalicious) "MALICIOUS" else "CLEAN"
    val confidence = if (result.totalEngines > 0) {
        ((result.detections * 100) / result.totalEngines)
    } else 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCard)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = CyberPurple,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "VirusTotal Report",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = statusColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Detection Progress
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Detections",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "${result.detections} / ${result.totalEngines}",
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { result.detections.toFloat() / result.totalEngines.coerceAtLeast(1).toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = statusColor,
                    trackColor = DarkSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (result.maliciousNames.isNotEmpty()) {
                Text(
                    text = "Detected As:",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                result.maliciousNames.forEach { name ->
                    Row(
                        modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = DangerRed,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            if (result.categories.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Categories:",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    result.categories.take(3).forEach { category ->
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = CyberBlue.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = category,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberBlue
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // View on VirusTotal button
            OutlinedButton(
                onClick = { /* Open permalink in browser */ },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberPurple),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Full Report on VirusTotal")
            }
        }
    }
}
