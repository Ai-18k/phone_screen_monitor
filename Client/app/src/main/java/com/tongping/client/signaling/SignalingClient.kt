package com.tongping.client.signaling

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class SignalingClient(private val baseUrl: String) {
    private val http = OkHttpClient()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    suspend fun registerDevice(androidId: String, deviceName: String): DeviceResponse = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("androidId", androidId)
            .put("deviceName", deviceName)
            .toString()
            .toRequestBody(jsonType)

        val request = Request.Builder()
            .url("${baseUrl.trimEnd('/')}/api/devices/register")
            .post(body)
            .build()

        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("register failed: ${response.code}")
            val json = JSONObject(response.body?.string().orEmpty())
            DeviceResponse(json.getString("deviceId"))
        }
    }

    suspend fun createCastSession(deviceId: String): CastSessionResponse = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("deviceId", deviceId)
            .toString()
            .toRequestBody(jsonType)

        val request = Request.Builder()
            .url("${baseUrl.trimEnd('/')}/api/cast/sessions")
            .post(body)
            .build()

        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("create session failed: ${response.code}")
            val json = JSONObject(response.body?.string().orEmpty())
            CastSessionResponse(
                sessionId = json.getString("sessionId"),
                roomName = json.getString("roomName"),
                liveKitUrl = json.getString("liveKitUrl"),
                publisherToken = json.getString("publisherToken")
            )
        }
    }

    suspend fun pollControlCommand(deviceId: String): ControlCommandResponse? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("${baseUrl.trimEnd('/')}/api/control/devices/$deviceId/next")
            .get()
            .build()

        http.newCall(request).execute().use { response ->
            if (response.code == 204) return@withContext null
            if (!response.isSuccessful) error("poll command failed: ${response.code}")
            val json = JSONObject(response.body?.string().orEmpty())
            ControlCommandResponse(
                commandId = json.getString("commandId"),
                type = json.getString("type")
            )
        }
    }

    suspend fun acknowledgeControlCommand(commandId: String, success: Boolean) = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("success", success)
            .toString()
            .toRequestBody(jsonType)

        val request = Request.Builder()
            .url("${baseUrl.trimEnd('/')}/api/control/commands/$commandId/ack")
            .post(body)
            .build()

        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("ack command failed: ${response.code}")
        }
    }
}

data class DeviceResponse(val deviceId: String)

data class CastSessionResponse(
    val sessionId: String,
    val roomName: String,
    val liveKitUrl: String,
    val publisherToken: String
)

data class ControlCommandResponse(
    val commandId: String,
    val type: String
)
