package com.opensense.utils

import com.opensense.data.model.NetworkScanResult
import com.opensense.data.model.OpenPort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import java.net.NetworkInterface

object NetworkScanner {

    private val COMMON_PORTS = mapOf(
        21 to "FTP",
        22 to "SSH",
        23 to "Telnet",
        25 to "SMTP",
        53 to "DNS",
        80 to "HTTP",
        110 to "POP3",
        143 to "IMAP",
        443 to "HTTPS",
        445 to "SMB",
        993 to "IMAPS",
        995 to "POP3S",
        3306 to "MySQL",
        3389 to "RDP",
        5432 to "PostgreSQL",
        8080 to "HTTP-Alt",
        8443 to "HTTPS-Alt"
    )

    suspend fun scanPorts(
        ip: String,
        startPort: Int = 1,
        endPort: Int = 1024,
        timeout: Int = 300
    ): List<OpenPort> = withContext(Dispatchers.IO) {
        val openPorts = mutableListOf<OpenPort>()

        for (port in startPort..endPort) {
            try {
                val socket = Socket()
                socket.connect(InetSocketAddress(ip, port), timeout)
                socket.close()

                val serviceName = COMMON_PORTS[port] ?: "Unknown"
                val risk = assessPortRisk(port, serviceName)
                openPorts.add(OpenPort(port, serviceName, "Open", risk))
            } catch (e: Exception) {
                // Port is closed or filtered
            }
        }

        openPorts
    }

    private fun assessPortRisk(port: Int, service: String): String {
        return when {
            port == 23 -> "High (Telnet - unencrypted)"
            port == 21 -> "High (FTP - unencrypted)"
            port == 445 -> "Medium (SMB - can be exploited)"
            port == 3389 -> "Medium (RDP - brute force risk)"
            port == 3306 -> "Medium (MySQL - should be internal only)"
            port == 5432 -> "Medium (PostgreSQL - should be internal only)"
            port == 22 -> "Low (SSH - if properly configured)"
            port == 80 -> "Low (HTTP)"
            port == 443 -> "Low (HTTPS)"
            else -> "Info"
        }
    }

    fun getLocalNetworkInfo(): Triple<String, String, String> {
        val ip = getLocalIpAddress()
        val mac = getLocalMacAddress()
        val hostname = try {
            java.net.InetAddress.getLocalHost().hostName
        } catch (e: Exception) {
            "Unknown"
        }
        return Triple(ip, mac, hostname)
    }

    private fun getLocalIpAddress(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (!address.isLoopbackAddress && address is java.net.Inet4Address) {
                        return address.hostAddress ?: "Unknown"
                    }
                }
            }
        } catch (e: Exception) {
            return "Unknown"
        }
        return "Unknown"
    }

    private fun getLocalMacAddress(): String {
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
}
