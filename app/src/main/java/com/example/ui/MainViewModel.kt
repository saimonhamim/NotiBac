package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MyApplication
import com.example.data.AppNotificationCount
import com.example.data.NotificationEntity
import com.example.data.NotificationRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NotificationRepository = MyApplication.instance.repository
    private val sharedPrefs = application.getSharedPreferences("notibac_settings", Context.MODE_PRIVATE)

    // Search and filter states
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All") // "All", "Chats", "Social", "Mail", "Finance", "System", "General"

    // App screen navigation / lock states
    val isAppLocked = MutableStateFlow(false)
    val pinCodeInput = MutableStateFlow("")
    val savedPinCode = MutableStateFlow<String?>(null)
    
    // Privacy state
    val hideSensitiveContent = MutableStateFlow(false)
    
    // Auto-clean state configuration
    val autoDeleteDays = MutableStateFlow(30) // Default 30. -1 means disabled.

    // Active detail view overlay
    val selectedNotification = MutableStateFlow<NotificationEntity?>(null)

    // List of unique app package names and app names to populate top horizontal filter chips
    private val _installedAppsMap = MutableStateFlow<Map<String, String>>(emptyMap())
    val installedAppsMap: StateFlow<Map<String, String>> = _installedAppsMap.asStateFlow()

    // Primary notifications feed, reactively combining Search Query, Category Filter, and DB items
    @OptIn(ExperimentalCoroutinesApi::class)
    val notificationsFeed: StateFlow<List<NotificationEntity>> = combine(
        searchQuery,
        selectedCategory
    ) { query, category ->
        Pair(query, category)
    }.flatMapLatest { (query, category) ->
        repository.searchNotifications(query).map { items ->
            when (category) {
                "All" -> items
                "Starred" -> items.filter { it.isStarred }
                "Archived" -> items.filter { it.isArchived } // Support Archive tab secretly
                else -> items.filter { it.category == category }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Dashboard Live Analytics Streams
    val totalCount: StateFlow<Int> = repository.getTotalCountFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val todayCount: StateFlow<Int> = repository.getTodayCountFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val starredCount: StateFlow<Int> = repository.getStarredCountFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val topApps: StateFlow<List<AppNotificationCount>> = repository.topApps.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val estimatedSavedBytes: StateFlow<Long> = repository.getEstimatedSavedBytesFlow()
        .map { it ?: 0L }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0L
        )

    // Sharing / Exporting status
    private val _exportStatus = MutableStateFlow<String?>(null)
    val exportStatus: StateFlow<String?> = _exportStatus.asStateFlow()

    init {
        // Load SharedPreferences configurations
        val savedPin = sharedPrefs.getString("app_pin", null)
        savedPinCode.value = savedPin
        isAppLocked.value = !savedPin.isNullOrEmpty() // Lock if PIN is set

        hideSensitiveContent.value = sharedPrefs.getBoolean("hide_sensitive", false)
        autoDeleteDays.value = sharedPrefs.getInt("auto_delete_days", 30)

        // Perform auto delete on start if configured
        performStartupCleanup()

        // Sync a map of package-name to app name from database elements for horizontal scrolling quick filters
        viewModelScope.launch {
            notificationsFeed.collect { list ->
                val map = list.associateBy({ it.packageName }, { it.appName })
                _installedAppsMap.value = map
            }
        }
    }

    private fun performStartupCleanup() {
        val days = autoDeleteDays.value
        if (days > 0) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.cleanupOlderThanDays(days)
            }
        }
    }

    // PIN Locks Controls
    fun setupPinCode(pin: String?) {
        sharedPrefs.edit().putString("app_pin", pin).apply()
        savedPinCode.value = pin
        isAppLocked.value = false
    }

    fun verifyPinCode(input: String): Boolean {
        return if (input == savedPinCode.value) {
            isAppLocked.value = false
            pinCodeInput.value = ""
            true
        } else {
            pinCodeInput.value = ""
            false
        }
    }

    fun removePinCode() {
        sharedPrefs.edit().remove("app_pin").apply()
        savedPinCode.value = null
        isAppLocked.value = false
    }

    fun setHideSensitive(hide: Boolean) {
        sharedPrefs.edit().putBoolean("hide_sensitive", hide).apply()
        hideSensitiveContent.value = hide
    }

    fun setAutoDeleteDays(days: Int) {
        sharedPrefs.edit().putInt("auto_delete_days", days).apply()
        autoDeleteDays.value = days
        // Execute manual trigger of this cleanup immediately
        if (days > 0) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.cleanupOlderThanDays(days)
            }
        }
    }

    // Toggle Starred / Favorite status of items
    fun toggleStarred(notification: NotificationEntity) {
        viewModelScope.launch {
            repository.update(notification.copy(isStarred = !notification.isStarred))
        }
    }

    // Delete single item
    fun deleteNotification(notification: NotificationEntity) {
        viewModelScope.launch {
            repository.delete(notification)
            if (selectedNotification.value?.id == notification.id) {
                selectedNotification.value = null
            }
        }
    }

    // Clear all history
    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    // Export notifications safely to a System Share Sheet as a JSON or Plain Text string (Permission-Free)
    fun exportBackup(context: Context, asJson: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _exportStatus.value = "Preparing Vault Copy..."
                val list = notificationsFeed.value
                if (list.isEmpty()) {
                    _exportStatus.value = "Empty Database"
                    return@launch
                }

                val backupString = if (asJson) {
                    val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
                    val type = Types.newParameterizedType(List::class.java, Map::class.java)
                    val adapter = moshi.adapter<List<Map<String, Any>>>(type)
                    val mapList = list.map {
                        mapOf(
                            "packageName" to it.packageName,
                            "appName" to it.appName,
                            "title" to it.title,
                            "message" to it.message,
                            "timestamp" to it.timestamp,
                            "category" to it.category,
                            "isStarred" to it.isStarred
                        )
                    }
                    adapter.toJson(mapList)
                } else {
                    // Plaintext TXT listing format
                    val sb = StringBuilder()
                    sb.append("NOTIBAC VAULT HISTORIC RECORD\n")
                    sb.append("Generated on: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}\n")
                    sb.append("=====================================\n\n")
                    list.forEachIndexed { i, item ->
                        sb.append("${i + 1}. [${item.getFormattedDate()} ${item.getFormattedTime()}] [${item.appName}]\n")
                        sb.append("Title: ${item.title}\n")
                        sb.append("Payload: ${item.message}\n")
                        sb.append("-------------------------------------\n")
                    }
                    sb.toString()
                }

                withContext(Dispatchers.Main) {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "NotiBac Vault Backup")
                        putExtra(Intent.EXTRA_TEXT, backupString)
                    }
                    val chooser = Intent.createChooser(shareIntent, "Save NotiBac Vault")
                    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(chooser)
                    _exportStatus.value = "Backup Dispatched!"
                }
            } catch (e: Exception) {
                _exportStatus.value = "Error: ${e.message}"
                Log.e("MainViewModel", "Export error", e)
            }
        }
    }

    // Import a JSON backup from content string pasture input
    fun importBackupFromJson(jsonString: String): Boolean {
        return try {
            val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
            val type = Types.newParameterizedType(List::class.java, Map::class.java)
            val adapter = moshi.adapter<List<Map<String, Any>>>(type)
            val list = adapter.fromJson(jsonString) ?: return false

            viewModelScope.launch(Dispatchers.IO) {
                list.forEach { map ->
                    val packageName = map["packageName"] as? String ?: ""
                    val appName = map["appName"] as? String ?: ""
                    val title = map["title"] as? String ?: ""
                    val message = map["message"] as? String ?: ""
                    val timestamp = (map["timestamp"] as? Double)?.toLong() ?: System.currentTimeMillis()
                    val category = map["category"] as? String ?: "General"
                    val isStarred = map["isStarred"] as? Boolean ?: false

                    repository.insert(
                        NotificationEntity(
                            packageName = packageName,
                            appName = appName,
                            title = title,
                            message = message,
                            timestamp = timestamp,
                            category = category,
                            isStarred = isStarred
                        )
                    )
                }
            }
            true
        } catch (e: Exception) {
            Log.e("MainViewModel", "Import error", e)
            false
        }
    }

    // Import from an external selected URI file via ActivityResult launcher
    fun importBackupFromUri(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _exportStatus.value = "Opening File..."
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val reader = BufferedReader(InputStreamReader(inputStream))
                    val stringBuilder = StringBuilder()
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        stringBuilder.append(line)
                    }
                    val text = stringBuilder.toString()
                    val success = importBackupFromJson(text)
                    withContext(Dispatchers.Main) {
                        _exportStatus.value = if (success) "Import Success!" else "Corrupt Backup File"
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _exportStatus.value = "Import Failed: ${e.message}"
                }
            }
        }
    }

    fun clearExportStatus() {
        _exportStatus.value = null
    }
}
