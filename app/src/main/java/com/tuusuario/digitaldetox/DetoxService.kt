package com.tuusuario.digitaldetox

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * DetoxService handles the 8-hour foreground monitoring logic.
 * 
 * Lifecycle & Behavior:
 * 1. Start: Triggered by user via StartButton. Enters 'Foreground' state with a persistent notification.
 * 2. Armed State: There is a 2-second grace period after start before monitoring active unlocks to 
 *    prevent immediate cancellation if the screen is still on.
 * 3. Monitoring: Uses a BroadcastReceiver to detect ACTION_USER_PRESENT.
 * 4. Completion: If 8 hours elapse, updates DataStore via repository and shows success notification.
 * 5. Interruption: If the device is unlocked while 'isArmed', the service stops and a failure 
 *    notification is sent.
 */
class DetoxService : Service() {

    companion object {
        const val CHANNEL_ID = "detox_channel"
        const val NOTIFICATION_ID = 1
        const val ACTION_STOP = "com.tuusuario.digitaldetox.ACTION_STOP"
        const val TOTAL_SECONDS = 8 * 3600 // 8 horas
        const val EXTRA_IS_PREVIEW = "is_preview"
    }

    private var serviceJob: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.Main)
    private var secondsRemaining = TOTAL_SECONDS
    private var isArmed = false
    private var isPreviewMode = false

    private lateinit var settingsRepository: SettingsRepository
    private lateinit var avatarRepository: AvatarPreferencesRepository
    private var isStrictMode = false
    private var shieldsAvailable = 0
    private var graceJob: Job? = null
    private var isGracePeriodActive = false

    private val unlockReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action
            if (isPreviewMode) return

            if (!isArmed) return

            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            val isLocked = keyguardManager.isKeyguardLocked

            when (action) {
                Intent.ACTION_USER_PRESENT, Intent.ACTION_SCREEN_ON -> {
                    // Si es SCREEN_ON pero sigue bloqueado, ignorar
                    if (action == Intent.ACTION_SCREEN_ON && isLocked) return
                    
                    if (isStrictMode || shieldsAvailable <= 0) {
                        stopMonitoring("Monitoreo detenido: se detectó el desbloqueo del teléfono")
                    } else if (!isGracePeriodActive) {
                        startGracePeriod()
                    }
                }
                Intent.ACTION_SCREEN_OFF -> {
                    if (isGracePeriodActive) {
                        cancelGracePeriod()
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(this)
        avatarRepository = AvatarPreferencesRepository(this)

        serviceScope.launch {
            settingsRepository.settingsFlow.collect { isStrictMode = it.isStrictMode }
        }
        serviceScope.launch {
            avatarRepository.avatarPreferencesFlow.collect { shieldsAvailable = it.escudosDisponibles }
        }

        createNotificationChannel()
        
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.registerReceiver(this, unlockReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
        } else {
            registerReceiver(unlockReceiver, filter)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopMonitoring("Monitoreo detenido manualmente")
            return START_NOT_STICKY
        }

        isPreviewMode = intent?.getBooleanExtra(EXTRA_IS_PREVIEW, false) ?: false
        secondsRemaining = if (isPreviewMode) 10 else TOTAL_SECONDS

        startForegroundService()
        startTimer()
        
        // Período de gracia de 2 segundos para evitar auto-detención inmediata al activar con pantalla encendida
        serviceScope.launch {
            delay(2000)
            isArmed = true
        }
        
        return START_STICKY
    }

    private fun startForegroundService() {
        val notification = createNotification(formatTime(secondsRemaining))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun startTimer() {
        serviceJob?.cancel()
        serviceJob = serviceScope.launch {
            while (secondsRemaining > 0) {
                delay(1000)
                secondsRemaining--
                updateNotification(formatTime(secondsRemaining))
                
                // Optimization: Update SharedPreferences every 5 seconds to reduce Disk I/O
                if (secondsRemaining % 5 == 0 || secondsRemaining <= 0) {
                    getSharedPreferences("DetoxPrefs", MODE_PRIVATE).edit {
                        putLong("seconds_remaining", secondsRemaining.toLong())
                        putBoolean("is_preview", isPreviewMode)
                    }
                }

                if (secondsRemaining <= 0) {
                    onDetoxComplete()
                }
            }
        }
    }

    private fun onDetoxComplete() {
        val prefs = getSharedPreferences("DetoxPrefs", MODE_PRIVATE)
        prefs.edit { 
            putBoolean("detox_success_pending", true)
            putLong("seconds_remaining", -1)
        }
        
        showCompletionNotification()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun stopMonitoring(reason: String) {
        serviceJob?.cancel()
        graceJob?.cancel()
        
        getSharedPreferences("DetoxPrefs", MODE_PRIVATE).edit {
            putLong("seconds_remaining", -1)
        }
        
        val notificationManager = getSystemService(NotificationManager::class.java)
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Digital Detox")
            .setContentText(reason)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        notificationManager.notify(NOTIFICATION_ID + 1, notification)
        
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun startGracePeriod() {
        isGracePeriodActive = true
        graceJob = serviceScope.launch {
            var graceSeconds = 30
            while (graceSeconds > 0) {
                updateGraceNotification(graceSeconds)
                delay(1000)
                graceSeconds--
            }
            // Si termina el tiempo, se consume un escudo y se detiene
            consumeShieldAndStop()
        }
    }

    private fun cancelGracePeriod() {
        graceJob?.cancel()
        isGracePeriodActive = false
        updateNotification(formatTime(secondsRemaining))
    }

    private suspend fun consumeShieldAndStop() {
        // Consumir escudo en el repositorio
        val currentPrefs = avatarRepository.avatarPreferencesFlow.first()
        val newShields = (currentPrefs.escudosDisponibles - 1).coerceAtLeast(0)
        
        // Mantener la racha pero marcar el día como no completado aún (el ViewModel lo manejará si se llama a failDay)
        // Pero aquí simplemente restamos el escudo y detenemos el servicio con error.
        avatarRepository.updateStreakAndShields(
            diasCompletados = currentPrefs.diasCompletados,
            rachaActual = currentPrefs.rachaActual,
            escudosDisponibles = newShields,
            moodName = AvatarMood.CANSADO.name
        )

        stopMonitoring("Periodo de gracia agotado. Se consumió 1 escudo y el monitoreo se detuvo.")
    }

    private fun updateGraceNotification(secondsLeft: Int) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("¡Periodo de Gracia Activo!")
            .setContentText("Bloquea el teléfono en ${secondsLeft}s para no perder 1 escudo")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOnlyAlertOnce(true)
            .build()
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun updateNotification(timeStr: String) {
        val notification = createNotification(timeStr)
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotification(timeStr: String): Notification {
        val stopIntent = Intent(this, DetoxService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val mainActivityIntent = Intent(this, MainActivity::class.java)
        val contentIntent = PendingIntent.getActivity(
            this, 0, mainActivityIntent, PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Digital Detox en curso")
            .setContentText("Tiempo restante: $timeStr")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Detener", stopPendingIntent)
            .build()
    }

    private fun showCompletionNotification() {
        val notificationManager = getSystemService(NotificationManager::class.java)
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("¡Felicidades!")
            .setContentText("¡Completaste tus 8 horas de Digital Detox!")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setAutoCancel(true)
            .build()
        notificationManager.notify(NOTIFICATION_ID + 2, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Digital Detox Monitor",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun formatTime(seconds: Int): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob?.cancel()
        unregisterReceiver(unlockReceiver)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}