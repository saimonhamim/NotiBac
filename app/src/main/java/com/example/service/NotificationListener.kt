package com.example.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.MyApplication
import com.example.data.NotificationEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NotificationListener : NotificationListenerService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return

        // 1. Skip ongoing notifications (music, progress bars, active downloads, system statuses)
        // to prevent database bloat and flooding.
        if (sbn.isOngoing) {
            return
        }

        val packageName = sbn.packageName ?: return
        
        // Skip our own app's notifications if any are posted
        if (packageName == applicationContext.packageName) {
            return
        }

        val extras = sbn.notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""

        // Skip blank title and text to avoid archiving empty notifications (e.g. keyboard triggers)
        if (title.isBlank() && text.isBlank()) {
            return
        }

        // Get Friendly Name of the App
        val pm = packageManager
        val appName = try {
            val ai = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(ai).toString()
        } catch (e: Exception) {
            // Fallback to capitalizing the app package's last section
            packageName.split(".").lastOrNull()?.replaceFirstChar { it.uppercase() } ?: packageName
        }

        // Categorize notification automatically based on PackageName
        val category = determineCategory(packageName)

        val notificationItem = NotificationEntity(
            packageName = packageName,
            appName = appName,
            title = title,
            message = text,
            timestamp = sbn.postTime,
            category = category
        )

        serviceScope.launch {
            try {
                MyApplication.instance.repository.insert(notificationItem)
                Log.d("NotificationListener", "Saved notification from $appName: $title")
            } catch (e: Exception) {
                Log.e("NotificationListener", "Failed to save notification: ${e.message}")
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        // Optionally listen to removals, but for local history, we keep them untouched.
    }

    private fun determineCategory(packageName: String): String {
        val p = packageName.lowercase()
        return when {
            // Chats & Messengers
            p.contains("whatsapp") || p.contains("orca") || p.contains("messenger") || 
            p.contains("telegram") || p.contains("discord") || p.contains("skype") || 
            p.contains("linecorp.line") || p.contains("viber") || p.contains("signal") ||
            p.contains("messages") || p.contains("mms") || p.contains("sms") -> "Chats"

            // Social Networks
            p.contains("instagram") || p.contains("katana") || p.contains("facebook") || 
            p.contains("twitter") || p.contains("pinterest") || p.contains("linkedin") || 
            p.contains("reddit") || p.contains("snapchat") || p.contains("tiktok") -> "Social"

            // Mail Clients
            p.contains("gm") || p.contains("gmail") || p.contains("outlook") || 
            p.contains("yahoo.mail") || p.contains("email") || p.contains("mail") -> "Mail"

            // Finance & Banking
            p.contains("wallet") || p.contains("paypal") || p.contains("revolut") || 
            p.contains("bank") || p.contains("pay") || p.contains("cash") -> "Finance"

            // System updates and utility
            p.contains("android.vending") || p.contains("android.system") || 
            p.contains("google.android") || p.contains("settings") -> "System"

            else -> "General"
        }
    }
}
