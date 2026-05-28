package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE isArchived = 0 ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE isStarred = 1 AND isArchived = 0 ORDER BY timestamp DESC")
    fun getStarredNotifications(): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE isArchived = 1 ORDER BY timestamp DESC")
    fun getArchivedNotifications(): Flow<List<NotificationEntity>>

    @Query("""
        SELECT * FROM notifications 
        WHERE isArchived = 0 
        AND (appName LIKE :searchQuery OR title LIKE :searchQuery OR message LIKE :searchQuery) 
        ORDER BY timestamp DESC
    """)
    fun searchNotifications(searchQuery: String): Flow<List<NotificationEntity>>

    @Query("""
        SELECT * FROM notifications 
        WHERE isArchived = 0 
        AND packageName = :packageName
        ORDER BY timestamp DESC
    """)
    fun getNotificationsByApp(packageName: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)

    @Update
    suspend fun update(notification: NotificationEntity)

    @Delete
    suspend fun delete(notification: NotificationEntity)

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM notifications")
    suspend fun clearAll()

    @Query("DELETE FROM notifications WHERE timestamp < :timestampThreshold")
    suspend fun deleteOlderThan(timestampThreshold: Long)

    // Analytics and Dashboard statistics
    @Query("SELECT COUNT(*) FROM notifications")
    fun getTotalCountFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM notifications WHERE timestamp >= :startOfDay")
    fun getTodayCountFlow(startOfDay: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM notifications WHERE isStarred = 1")
    fun getStarredCountFlow(): Flow<Int>

    @Query("""
        SELECT packageName, appName, COUNT(*) as count 
        FROM notifications 
        GROUP BY packageName, appName 
        ORDER BY count DESC 
        LIMIT 5
    """)
    fun getTopAppsFlow(): Flow<List<AppNotificationCount>>

    @Query("SELECT SUM(LENGTH(COALESCE(title, '')) + LENGTH(COALESCE(message, ''))) FROM notifications")
    fun estimateSavedBytesFlow(): Flow<Long?>
}

data class AppNotificationCount(
    val packageName: String,
    val appName: String,
    val count: Int
)
