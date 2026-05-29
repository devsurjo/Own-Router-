package com.example.data

import androidx.room.*

@Entity(tableName = "router_profiles")
data class RouterProfile(
    @PrimaryKey val ipAddress: String, // e.g. 192.168.1.1
    val brand: String,                 // TP-Link, Asus, Netgear
    val model: String,                 // Archer AX55, Nighthawk, etc
    val macAddress: String,
    val isp: String,
    val wifiBands: String,             // "2.4GHz / 5Hz / 6GHz"
    val uptime: String = "4d 12h 30m",
    val cpuUsage: Float = 24.5f,
    val ramUsage: Float = 58.2f,
    val signalStrength: Int = -35,      // dBm
    val isPrimary: Boolean = false,
    val ispUsername: String = "surjo_pppoe_user@highspeed_fiber",
    val ispPassword: String = "cyber_net_pass_99"
)

@Entity(
    tableName = "connected_devices"
)
data class ConnectedDevice(
    @PrimaryKey val macAddress: String,
    val ipAddress: String,
    val routerIp: String,
    val name: String,
    val deviceType: String,            // "Android", "iPhone", "Windows PC", "Smart TV", "IoT", "Console", "Unknown"
    val manufacturer: String,
    val downloadRateKbps: Float = 0f,
    val uploadRateKbps: Float = 0f,
    val isBlocked: Boolean = false,
    val speedLimitMbps: Int = 0,       // 0 for Premium Unlimited
    val groupName: String = "Default"  // For grouping
)

@Entity(tableName = "speed_tests")
data class SpeedTestResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val routerIp: String,
    val timestamp: Long = System.currentTimeMillis(),
    val downloadSpeedMbps: Float,
    val uploadSpeedMbps: Float,
    val pingMs: Int,
    val packetLossPct: Float
)

@Entity(tableName = "security_reports")
data class SecurityReport(
    @PrimaryKey val id: String, // vulnerability key, e.g. "weak_admin_password"
    val title: String,
    val description: String,
    val severity: String, // "CRITICAL", "WARNING", "SAFE"
    val status: String,   // "VULNERABLE", "SECURED"
    val checkType: String // "Credentials", "Wifi Encryption", "Firewall", "UPnP", "DNS"
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val role: String, // "user", "model"
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String, // "NEW_DEVICE", "STABILITY", "SECURITY", "SYSTEM"
    val isRead: Boolean = false
)
