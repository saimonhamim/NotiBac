package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class NotificationRepository(private val notificationDao: NotificationDao) {

    val allNotifications: Flow<List<NotificationEntity>> = notificationDao.getAllNotifications()
    val starredNotifications: Flow<List<NotificationEntity>> = notificationDao.getStarredNotifications()
    val archivedNotifications: Flow<List<NotificationEntity>> = notificationDao.getArchivedNotifications()

    fun searchNotifications(query: String): Flow<List<NotificationEntity>> {
        return if (query.isEmpty()) {
            allNotifications
        } else {
            notificationDao.searchNotifications("%$query%")
        }
    }

    fun getNotificationsByApp(packageName: String): Flow<List<NotificationEntity>> {
        return notificationDao.getNotificationsByApp(packageName)
    }

    suspend fun insert(notification: NotificationEntity) {
        notificationDao.insert(notification)
    }

    suspend fun update(notification: NotificationEntity) {
        notificationDao.update(notification)
    }

    suspend fun delete(notification: NotificationEntity) {
        notificationDao.delete(notification)
    }

    suspend fun deleteById(id: Int) {
        notificationDao.deleteById(id)
    }

    suspend fun clearAll() {
        notificationDao.clearAll()
    }

    suspend fun cleanupOlderThanDays(days: Int) {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -days)
        notificationDao.deleteOlderThan(calendar.timeInMillis)
    }

    fun getTotalCountFlow(): Flow<Int> = notificationDao.getTotalCountFlow()

    fun getTodayCountFlow(): Flow<Int> {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return notificationDao.getTodayCountFlow(calendar.timeInMillis)
    }

    fun getStarredCountFlow(): Flow<Int> = notificationDao.getStarredCountFlow()

    val topApps: Flow<List<AppNotificationCount>> = notificationDao.getTopAppsFlow()

    fun getEstimatedSavedBytesFlow(): Flow<Long?> = notificationDao.estimateSavedBytesFlow()
}
