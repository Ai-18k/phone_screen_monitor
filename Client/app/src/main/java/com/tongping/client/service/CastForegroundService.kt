package com.tongping.client.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.Context
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.tongping.client.R
import com.tongping.client.signaling.SignalingClient
import com.tongping.client.webrtc.LiveKitSessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class CastForegroundService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var liveKitSession: LiveKitSessionManager? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = buildNotification("Starting screen cast")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION or
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        val serverUrl = intent?.getStringExtra(EXTRA_SERVER_URL).orEmpty()
        val resultData = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent?.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra(EXTRA_RESULT_DATA)
        }

        if (serverUrl.isBlank() || resultData == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        // Enable communication audio mode for hardware echo cancellation and noise suppression
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
        audioManager.mode = android.media.AudioManager.MODE_IN_COMMUNICATION

        scope.launch {
            try {
                val androidId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
                val signaling = SignalingClient(serverUrl)
                val device = signaling.registerDevice(androidId, Build.MODEL ?: "Android")
                val session = signaling.createCastSession(device.deviceId)

                liveKitSession = LiveKitSessionManager(applicationContext, buildNotification("Screen casting"))
                liveKitSession?.connectAndPublish(
                    liveKitUrl = session.liveKitUrl,
                    token = session.publisherToken,
                    mediaProjectionData = resultData
                )
                pollControlCommands(signaling, device.deviceId)
            } catch (e: Exception) {
                android.util.Log.e("CastService", "Casting failed", e)
                stopSelf()
            }
        }

        return START_STICKY
    }

    private suspend fun pollControlCommands(signaling: SignalingClient, deviceId: String) {
        while (scope.isActive) {
            try {
                val command = signaling.pollControlCommand(deviceId)
                if (command != null) {
                    val success = when (command.type) {
                        "STOP_CAST" -> {
                            signaling.acknowledgeControlCommand(command.commandId, true)
                            stopSelf()
                            return
                        }
                        "MUTE_AUDIO" -> {
                            liveKitSession?.setAudioEnabled(false)
                            true
                        }
                        "UNMUTE_AUDIO" -> {
                            liveKitSession?.setAudioEnabled(true)
                            true
                        }
                        else -> false
                    }
                    signaling.acknowledgeControlCommand(command.commandId, success)
                }
            } catch (_: Exception) {
                // A temporary API outage must not terminate an active cast.
            }
            delay(2_000)
        }
    }

    override fun onDestroy() {
        // Restore normal audio mode
        (getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager)
            .mode = android.media.AudioManager.MODE_NORMAL
        scope.launch {
            liveKitSession?.stop()
            scope.cancel()
        }
        super.onDestroy()
    }

    private fun buildNotification(text: String): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Tongping Cast", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_cast)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(text)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val EXTRA_SERVER_URL = "server_url"
        const val EXTRA_RESULT_DATA = "result_data"
        const val NOTIFICATION_ID = 2001
        private const val CHANNEL_ID = "tongping_cast"
    }
}
