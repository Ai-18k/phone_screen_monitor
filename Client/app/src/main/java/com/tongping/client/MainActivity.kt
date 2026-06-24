package com.tongping.client

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.tongping.client.service.CastForegroundService

class MainActivity : AppCompatActivity() {
    private lateinit var serverUrlInput: EditText
    private lateinit var statusText: TextView

    private val screenCaptureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode != Activity.RESULT_OK || data == null) {
            statusText.text = "MediaProjection permission denied"
            return@registerForActivityResult
        }

        val serviceIntent = Intent(this, CastForegroundService::class.java)
            .putExtra(CastForegroundService.EXTRA_SERVER_URL, serverUrlInput.text.toString().trim())
            .putExtra(CastForegroundService.EXTRA_RESULT_DATA, data)

        ContextCompat.startForegroundService(this, serviceIntent)
        statusText.text = "Casting service started"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestRuntimePermissions()

        serverUrlInput = EditText(this).apply {
            hint = "Spring Boot URL"
            setText("http://192.168.31.173:8080")
        }
        statusText = TextView(this).apply {
            text = "Ready"
            textSize = 16f
        }
        val startButton = Button(this).apply {
            text = "Start Casting"
            setOnClickListener { requestScreenCapture() }
        }

        setContentView(
            LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(40, 80, 40, 40)
                addView(serverUrlInput)
                addView(startButton)
                addView(statusText)
            }
        )
    }

    private fun requestRuntimePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS, Manifest.permission.RECORD_AUDIO), 100)
        } else {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 100)
        }
    }

    private fun requestScreenCapture() {
        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        screenCaptureLauncher.launch(manager.createScreenCaptureIntent())
    }
}
