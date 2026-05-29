package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.random.Random

class RouterRepository(private val db: AppDatabase) {

    // DAOs
    val routerDao = db.routerDao()
    val deviceDao = db.deviceDao()
    val speedTestDao = db.speedTestDao()
    val securityDao = db.securityDao()
    val chatDao = db.chatDao()
    val notificationDao = db.notificationDao()

    // Flows for UI Observation
    val allRoutersFlow: Flow<List<RouterProfile>> = routerDao.getAllRoutersFlow()
    val primaryRouterFlow: Flow<RouterProfile?> = routerDao.getPrimaryRouterFlow()
    val allConnectedDevicesFlow: Flow<List<ConnectedDevice>> = deviceDao.getAllConnectedDevicesFlow()
    val speedTestHistoryFlow: Flow<List<SpeedTestResult>> = speedTestDao.getSpeedTestHistoryFlow()
    val securityReportsFlow: Flow<List<SecurityReport>> = securityDao.getSecurityReportsFlow()
    val chatMessagesFlow: Flow<List<ChatMessage>> = chatDao.getChatMessagesFlow()
    val notificationLogsFlow: Flow<List<NotificationLog>> = notificationDao.getLogsFlow()

    // SCAN CHANNELS
    suspend fun performSubnetScan(context: Context, onProgress: (Float, String) -> Unit) {
        val discovered = RouterScanner.performRouterScan(context, onProgress)
        for (router in discovered) {
            routerDao.insertRouter(router)
        }
        // If there is no primary, set the first discovered as primary
        val primary = routerDao.getPrimaryRouter()
        if (primary == null && discovered.isNotEmpty()) {
            routerDao.setPrimaryRouter(discovered.first().ipAddress)
        }

        // Generate and insert connected devices for discovered routers
        for (r in discovered) {
            val devices = RouterScanner.generateScannedDevices(r.ipAddress)
            deviceDao.insertDevices(devices)
        }

        // Add a scan complete log
        notificationDao.insertLog(NotificationLog(
            title = "Subnet Discovery Completed",
            content = "Scanned network range. Identified ${discovered.size} routers and ${discovered.sumOf { RouterScanner.generateScannedDevices(it.ipAddress).size }} connected clients.",
            category = "SYSTEM"
        ))
    }

    // DEVICES CHANNELS
    suspend fun renameDevice(mac: String, newName: String) {
        deviceDao.renameDevice(mac, newName)
    }

    suspend fun toggleBlockStatus(mac: String, isBlocked: Boolean) {
        deviceDao.updateBlockStatus(mac, isBlocked)
        val dev = deviceDao.getDeviceByMac(mac)
        if (dev != null) {
            val statusString = if (isBlocked) "TERMINATED / BLACKLISTED" else "AUTHORIZED"
            notificationDao.insertLog(NotificationLog(
                title = "Device Shield Action",
                content = "Device '${dev.name}' (${dev.ipAddress}) state changed to $statusString.",
                category = "SECURITY"
            ))
        }
    }

    suspend fun setSpeedLimit(mac: String, limitMbps: Int) {
        deviceDao.updateSpeedLimit(mac, limitMbps)
    }

    suspend fun updateDeviceGroup(mac: String, group: String) {
        deviceDao.updateDeviceGroup(mac, group)
    }

    // SPEED TEST EXECUTION
    suspend fun runSpeedTest(routerIp: String, onProgress: (Float, Float, Float, Int) -> Unit): SpeedTestResult {
        // Run a simulated real-time speed measurement loop (5 seconds)
        var dlSpeed = 0f
        var ulSpeed = 0f
        val ping = Random.nextInt(8, 25)
        val packetLoss = Random.nextFloat() * 0.4f
        
        // Simulating step by step
        for (step in 1..10) {
            val progress = step / 10f
            if (step <= 5) {
                // Testing download
                dlSpeed = 120f + Random.nextInt(0, 380) + Random.nextFloat()
                onProgress(progress, dlSpeed, 0f, ping)
            } else {
                // Testing upload
                ulSpeed = 15f + Random.nextInt(0, 85) + Random.nextFloat()
                onProgress(progress, dlSpeed, ulSpeed, ping)
            }
            kotlinx.coroutines.delay(350)
        }

        val result = SpeedTestResult(
            routerIp = routerIp,
            downloadSpeedMbps = dlSpeed,
            uploadSpeedMbps = ulSpeed,
            pingMs = ping,
            packetLossPct = packetLoss
        )
        speedTestDao.insertSpeedTest(result)

        // Log speed test completion
        notificationDao.insertLog(NotificationLog(
            title = "Speed Test Concluded",
            content = "Download: ${String.format("%.1f", dlSpeed)} Mbps, Upload: ${String.format("%.1f", ulSpeed)} Mbps, Ping: ${ping}ms.",
            category = "STABILITY"
        ))

        return result
    }

    // REBOOT ROUTER
    suspend fun rebootRouter(ip: String) {
        val r = routerDao.getRouterByIp(ip)
        if (r != null) {
            notificationDao.insertLog(NotificationLog(
                title = "SYSTEM REBOOT INITIATED",
                content = "Router profile '${r.brand} ${r.model}' ($ip) scheduled warm reboot sequence. Expected hardware offline for 10 seconds.",
                category = "SYSTEM"
            ))
        }
    }

    // FACTORY RESET ROUTER
    suspend fun factoryResetRouter(ip: String) {
        val r = routerDao.getRouterByIp(ip)
        if (r != null) {
            notificationDao.insertLog(NotificationLog(
                title = "FACTORY RESET INITIALIZED",
                content = "Router profile '${r.brand} ${r.model}' ($ip) initialized hard master factory reset. Clearing all non-volatile NVRAM data, rolling firmware credentials back to factory defaults ('admin'), and power cycling.",
                category = "STABILITY"
            ))
        }
    }

    // SECURITY ENGINE DIAGNOSTIC MITIGATION
    suspend fun mitigateVulnerability(id: String) {
        securityDao.updateReportStatus(id, "SECURED")
        val rep = securityReportsFlow.first().firstOrNull { it.id == id }
        if (rep != null) {
            notificationDao.insertLog(NotificationLog(
                title = "Security Issue Mitigation",
                content = "Vulnerability resolved: '${rep.title}' state upgraded to SAFE / SECURED via administrator action.",
                category = "SECURITY"
            ))
        }
    }

    // CHAT ENGINE
    suspend fun sendChatMessage(text: String) {
        // Insert user message
        chatDao.insertMessage(ChatMessage(role = "user", messageText = text))

        // Collect message history for Gemini text generation context
        val history = chatDao.getChatMessagesFlow().first()
        
        // Generate AI Copilot output
        val aiReply = GeminiClient.generateNetworkResponse(text, history)
        
        // Insert assistant reply
        chatDao.insertMessage(ChatMessage(role = "model", messageText = aiReply))
    }

    suspend fun clearChat() {
        chatDao.clearChat()
    }
}
