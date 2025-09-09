package com.reminderapp.notification

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationPermissionHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    companion object {
        const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001
    }
    
    /**
     * Проверяет, есть ли разрешение на отправку уведомлений
     */
    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // Для версий ниже Android 13 разрешение не требуется
            true
        }
    }
    
    /**
     * Проверяет, нужно ли показать объяснение для запроса разрешения
     */
    fun shouldShowRequestPermissionRationale(activity: Activity): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                Manifest.permission.POST_NOTIFICATIONS
            )
        } else {
            false
        }
    }
    
    /**
     * Запрашивает разрешение на уведомления (для Android 13+)
     */
    fun requestNotificationPermission(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                NOTIFICATION_PERMISSION_REQUEST_CODE
            )
        }
    }
    
    /**
     * Запрашивает разрешение на уведомления через ActivityResultLauncher
     */
    fun requestNotificationPermission(launcher: ActivityResultLauncher<String>) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    
    /**
     * Открывает настройки приложения для ручного включения уведомлений
     */
    fun openNotificationSettings(activity: Activity) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        
        try {
            activity.startActivity(intent)
        } catch (e: Exception) {
            // Fallback к общим настройкам
            val fallbackIntent = Intent(Settings.ACTION_SETTINGS)
            activity.startActivity(fallbackIntent)
        }
    }
    
    /**
     * Обрабатывает результат запроса разрешения
     */
    fun handlePermissionResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
        onGranted: () -> Unit,
        onDenied: () -> Unit
    ) {
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                onGranted()
            } else {
                onDenied()
            }
        }
    }
    
    /**
     * Проверяет, включены ли уведомления в системных настройках
     */
    fun areNotificationsEnabledInSystem(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) 
                as android.app.NotificationManager
            notificationManager.areNotificationsEnabled()
        } else {
            true
        }
    }
    
    /**
     * Получает статус разрешений для уведомлений
     */
    fun getNotificationPermissionStatus(): NotificationPermissionStatus {
        return when {
            !hasNotificationPermission() -> NotificationPermissionStatus.DENIED
            !areNotificationsEnabledInSystem() -> NotificationPermissionStatus.DISABLED_IN_SETTINGS
            else -> NotificationPermissionStatus.GRANTED
        }
    }
}

enum class NotificationPermissionStatus {
    GRANTED,
    DENIED,
    DISABLED_IN_SETTINGS
}