package com.aprax.coder.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ProviderConfig(val name: String, val baseUrl: String, val model: String)
class OpenAiCompatibleClient {
    private val http = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS).readTimeout(90, TimeUnit.SECONDS).build()

    suspend fun chat(config: ProviderConfig, apiKey: String, messages: List<Pair<String, String>>): String =
        withContext(Dispatchers.IO) {
            require(config.baseUrl.startsWith("https://")) { "Provider URL must use HTTPS" }
            val url = config.baseUrl.trimEnd('/') + "/chat/completions"
            val arr = JSONArray()
            messages.forEach { (role, content) ->
                arr.put(JSONObject().put("role", role).put("content", content))
            }
            val body = JSONObject().put("model", config.model).put("messages", arr)
                .put("temperature", 0.2).toString()
                .toRequestBody("application/json".toMediaType())
            val request = Request.Builder().url(url).post(body)
                .header("Authorization", "Bearer $apiKey")
                .header("Content-Type", "application/json").build()
            http.newCall(request).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}: ${text.take(1000)}")
                JSONObject(text).getJSONArray("choices").getJSONObject(0)
                    .getJSONObject("message").getString("content")
            }
        }
}
