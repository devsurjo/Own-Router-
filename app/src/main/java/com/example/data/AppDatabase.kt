package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        RouterProfile::class,
        ConnectedDevice::class,
        SpeedTestResult::class,
        SecurityReport::class,
        ChatMessage::class,
        NotificationLog::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun routerDao(): RouterDao
    abstract fun deviceDao(): DeviceDao
    abstract fun speedTestDao(): SpeedTestDao
    abstract fun securityDao(): SecurityDao
    abstract fun chatDao(): ChatDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "netpilot_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Prepopulate some default security parameters and mock initial environments
            CoroutineScope(Dispatchers.IO).launch {
                val database = INSTANCE
                database?.let { db ->
                    // Pre-populate some vulnerable and secured components
                    db.securityDao().insertReports(listOf(
                        SecurityReport(
                            id = "weak_router_pw",
                            title = "Router Admin Password Strength",
                            description = "Your router admin login uses the default common password 'admin' or '1234'. Attackers on local WiFi can take over your router.",
                            severity = "CRITICAL",
                            status = "VULNERABLE",
                            checkType = "Credentials"
                        ),
                        SecurityReport(
                            id = "wifi_encryption",
                            title = "WiFi Encryption Protocol",
                            description = "Primary SSID is running standard WPA2-Personal. Upgrade to WPA3-Personal or WPA2/WPA3 hybrid to block brute-force attempts.",
                            severity = "WARNING",
                            status = "VULNERABLE",
                            checkType = "Wifi Encryption"
                        ),
                        SecurityReport(
                            id = "firewall_status",
                            title = "Router Integrated Firewall",
                            description = "SPI firewall and Denial of Service protection are active. Blocking unidentified incoming packets from the WAN port.",
                            severity = "SAFE",
                            status = "SECURED",
                            checkType = "Firewall"
                        ),
                        SecurityReport(
                            id = "upnp_enabled",
                            title = "UPnP Auto-Port Mapping",
                            description = "UPnP is currently enabled. Devices can auto-forward ports without validation, potentially exposing local network interfaces to the internet.",
                            severity = "WARNING",
                            status = "VULNERABLE",
                            checkType = "UPnP"
                        ),
                        SecurityReport(
                            id = "dns_security",
                            title = "DNS Secured Server Check",
                            description = "Your router uses default ISP DNS, lacking malware and phishing filtering. Set up Cloudflare 1.1.1.1 Secure DNS or Google 8.8.8.8.",
                            severity = "WARNING",
                            status = "VULNERABLE",
                            checkType = "DNS"
                        )
                    ))

                    // Insert some initial notifications
                    db.notificationDao().insertLog(NotificationLog(
                        title = "NetPilot AI Shields Active",
                        content = "Security engine has scanned 5 nodes. Found 3 security risks. Optimize on Security panel.",
                        category = "SECURITY"
                    ))
                    db.notificationDao().insertLog(NotificationLog(
                        title = "Gateway Auto-Scanner Active",
                        content = "Auto-detected standard local router at gateway 192.168.1.1 (TP-Link Archer).",
                        category = "SYSTEM"
                    ))
                    
                    // Insert introductory AI assistant message
                    db.chatDao().insertMessage(ChatMessage(
                        role = "model",
                        messageText = "Hello! I am NetPilot AI, your smart network co-pilot. I can diagnose slow speeds, scan ports, suggest optimal channels, set device speed throttles, or guide you in securing your router admin. Ask me anything like: 'Why is my wifi slow?' or 'How do I block intruders?'"
                    ))
                }
            }
        }
    }
}
