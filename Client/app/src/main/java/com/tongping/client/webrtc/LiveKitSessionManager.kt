package com.tongping.client.webrtc

import android.app.Notification
import android.content.Context
import android.content.Intent
import android.util.Log
import io.livekit.android.LiveKit
import io.livekit.android.room.Room
import io.livekit.android.room.track.screencapture.ScreenCaptureParams
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class LiveKitSessionManager(
    private val context: Context,
    private val notification: Notification
) {
    private var room: Room? = null

    suspend fun connectAndPublish(
        liveKitUrl: String,
        token: String,
        mediaProjectionData: Intent
    ) = withContext(Dispatchers.Main) {
        val currentRoom = LiveKit.create(context)
        room = currentRoom

        currentRoom.connect(liveKitUrl, token)

        delay(3_000)

        currentRoom.localParticipant.setScreenShareEnabled(
            true,
            ScreenCaptureParams(
                mediaProjectionPermissionResultData = mediaProjectionData,
                notificationId = NOTIFICATION_ID,
                notification = notification
            )
        )

        // Enable microphone — WebRTC AEC/NS/AGC are on by default in LiveKit SDK
        currentRoom.localParticipant.setMicrophoneEnabled(true)
        Log.d(TAG, "Microphone enabled with WebRTC audio processing")
    }

    suspend fun stop() = withContext(Dispatchers.Main) {
        room?.localParticipant?.setScreenShareEnabled(false)
        room?.disconnect()
        room = null
    }

    suspend fun setAudioEnabled(enabled: Boolean) = withContext(Dispatchers.Main) {
        room?.localParticipant?.setMicrophoneEnabled(enabled)
    }

    companion object {
        private const val TAG = "LiveKitSession"
        private const val NOTIFICATION_ID = 2002
    }
}
