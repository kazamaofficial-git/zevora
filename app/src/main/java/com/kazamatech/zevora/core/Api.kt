package com.kazamatech.zevora.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object Api {
    private suspend fun call(method: String, path: String, body: JSONObject?): JSONObject = withContext(Dispatchers.IO) {
        try {
            val c = URL(Config.API_BASE + path).openConnection() as HttpURLConnection
            c.requestMethod = method
            c.connectTimeout = 10_000
            c.readTimeout = 10_000
            c.setRequestProperty("Accept", "application/json")
            if (body != null) {
                c.doOutput = true
                c.setRequestProperty("Content-Type", "application/json")
                c.outputStream.use { it.write(body.toString().toByteArray()) }
            }
            val code = c.responseCode
            val stream = if (code in 200..299) c.inputStream else c.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: "{}"
            val j = try { JSONObject(text) } catch (e: Exception) { JSONObject() }
            if (code !in 200..299 && !j.has("ok")) j.put("ok", false)
            j
        } catch (e: Exception) {
            JSONObject().put("ok", false).put("error", "network").put("message", "Tidak ada koneksi ke server")
        }
    }

    private fun lic(key: String, device: String) = JSONObject().put("key", key).put("deviceId", device)

    suspend fun meta(): Meta? {
        val j = call("GET", "/api/app/meta", null)
        if (!j.optBoolean("ok")) return null
        val c = j.optJSONObject("costs")
        return Meta(c?.optInt("gamespace", 80) ?: 80, c?.optInt("direct", 40) ?: 40)
    }

    suspend fun activate(key: String, device: String, deviceName: String): License =
        parseLicense(call("POST", "/api/license/activate", lic(key, device).put("deviceName", deviceName)))

    suspend fun status(key: String, device: String): License =
        parseLicense(call("POST", "/api/license/status", lic(key, device)))

    suspend fun consume(key: String, device: String, mode: String): ApiResult =
        result(call("POST", "/api/energy/consume", lic(key, device).put("mode", mode)))

    suspend fun reward(key: String, device: String): ApiResult =
        result(call("POST", "/api/energy/reward", lic(key, device)))

    private fun result(j: JSONObject) = ApiResult(
        ok = j.optBoolean("ok"),
        message = j.optString("message").ifBlank { null },
        code = j.optString("error").ifBlank { null },
        remaining = j.optInt("remaining"),
    )
}
