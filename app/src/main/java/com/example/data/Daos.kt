package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RouterDao {
    @Query("SELECT * FROM router_profiles")
    fun getAllRoutersFlow(): Flow<List<RouterProfile>>

    @Query("SELECT * FROM router_profiles")
    suspend fun getAllRouters(): List<RouterProfile>

    @Query("SELECT * FROM router_profiles WHERE ipAddress = :ip")
    suspend fun getRouterByIp(ip: String): RouterProfile?

    @Query("SELECT * FROM router_profiles WHERE isPrimary = 1 LIMIT 1")
    fun getPrimaryRouterFlow(): Flow<RouterProfile?>

    @Query("SELECT * FROM router_profiles WHERE isPrimary = 1 LIMIT 1")
    suspend fun getPrimaryRouter(): RouterProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRouter(router: RouterProfile)

    @Update
    suspend fun updateRouter(router: RouterProfile)

    @Query("UPDATE router_profiles SET isPrimary = (ipAddress = :ip)")
    suspend fun setPrimaryRouter(ip: String)

    @Delete
    suspend fun deleteRouter(router: RouterProfile)
}

@Dao
interface DeviceDao {
    @Query("SELECT * FROM connected_devices WHERE routerIp = :routerIp")
    fun getDevicesByRouterFlow(routerIp: String): Flow<List<ConnectedDevice>>

    @Query("SELECT * FROM connected_devices")
    fun getAllConnectedDevicesFlow(): Flow<List<ConnectedDevice>>

    @Query("SELECT * FROM connected_devices WHERE macAddress = :mac")
    suspend fun getDeviceByMac(mac: String): ConnectedDevice?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevices(devices: List<ConnectedDevice>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: ConnectedDevice)

    @Query("UPDATE connected_devices SET name = :newName WHERE macAddress = :mac")
    suspend fun renameDevice(mac: String, newName: String)

    @Query("UPDATE connected_devices SET isBlocked = :isBlocked WHERE macAddress = :mac")
    suspend fun updateBlockStatus(mac: String, isBlocked: Boolean)

    @Query("UPDATE connected_devices SET speedLimitMbps = :limit WHERE macAddress = :mac")
    suspend fun updateSpeedLimit(mac: String, limit: Int)

    @Query("UPDATE connected_devices SET groupName = :group WHERE macAddress = :mac")
    suspend fun updateDeviceGroup(mac: String, group: String)

    @Delete
    suspend fun deleteDevice(device: ConnectedDevice)
}

@Dao
interface SpeedTestDao {
    @Query("SELECT * FROM speed_tests ORDER BY timestamp DESC")
    fun getSpeedTestHistoryFlow(): Flow<List<SpeedTestResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpeedTest(result: SpeedTestResult)

    @Query("DELETE FROM speed_tests")
    suspend fun clearHistory()
}

@Dao
interface SecurityDao {
    @Query("SELECT * FROM security_reports")
    fun getSecurityReportsFlow(): Flow<List<SecurityReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReports(reports: List<SecurityReport>)

    @Query("UPDATE security_reports SET status = :status WHERE id = :id")
    suspend fun updateReportStatus(id: String, status: String)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getChatMessagesFlow(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChat()
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getLogsFlow(): Flow<List<NotificationLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: NotificationLog)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("DELETE FROM notifications")
    suspend fun clearLogs()
}
