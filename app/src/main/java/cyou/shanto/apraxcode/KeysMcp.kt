package cyou.shanto.apraxcode

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

// ------------------------------------------------------------ API key pool

/**
 * One API key in the provider key pool. When a key hits a rate limit or
 * quota, [cooldownUntil] (epoch ms) marks when it may be tried again and
 * [flagged] marks quota/invalid keys that need the user's attention.
 * The raw [key] is only ever stored encrypted (see SettingsStore) and is
 * shown masked in the UI.
 */
data class ApiKeyEntry(
    val id: String = UUID.randomUUID().toString(),
    val label: String = "",
    val key: String = "",
    val enabled: Boolean = true,
    val cooldownUntil: Long = 0L,
    val flagged: Boolean = false,
    val lastError: String = "",
    val lastUsedAt: Long = 0L
) {
    fun displayLabel(index: Int): String =
        label.ifBlank { "Key ${index + 1}" }

    fun masked(): String =
        if (key.length <= 4) "••••" else "••••" + key.takeLast(4)

    fun isHealthy(now: Long = System.currentTimeMillis()): Boolean =
        enabled && key.isNotBlank() && cooldownUntil <= now
}

/** HTTP failure from the provider, carrying what key rotation needs. */
class ProviderHttpException(
    val code: Int,
    message: String,
    val retryAfterMs: Long = 0L,
    val body: String = ""
) : IllegalStateException(message) {
    /** Failures where trying the next key can plausibly succeed. */
    val rotatable: Boolean get() = code == 429 || code == 402 ||
        code == 401 || code == 403
}

// ---------------------------------------------------------------- MCP data

/** A user-added remote MCP server (Streamable HTTP transport only). */
data class McpServer(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val url: String = "",
    /** Bearer token, or a full "Header-Name: value" line. Stored encrypted. */
    val authToken: String = "",
    val enabled: Boolean = true
) {
    fun displayName(): String = name.ifBlank {
        url.substringAfter("://").substringBefore("/").ifBlank { "MCP server" }
    }
}

data class McpTool(
    val serverId: String,
    val serverName: String,
    val name: String,
    val description: String,
    val inputSchemaJson: String
)

/**
 * Minimal MCP client over Streamable HTTP: JSON-RPC 2.0 POSTs with
 * HttpURLConnection + org.json, handling both plain JSON and SSE
 * (text/event-stream) responses plus the Mcp-Session-Id header.
 * One session = initialize handshake, then tools/list and tools/call.
 * Only servers the user added themselves are ever contacted.
 */
class McpSession(
    private val server: McpServer,
    private val call: AiStreamCall? = null
) {
    private var sessionId: String? = null
    private var nextId = 1
    private var initialized = false

    fun initialize() {
        if (initialized) return
        val params = JSONObject().apply {
            put("protocolVersion", "2025-03-26")
            put("capabilities", JSONObject())
            put("clientInfo", JSONObject().apply {
                put("name", "Aprax Code")
                put("version", "1.6")
            })
        }
        rpc("initialize", params, readTimeoutMs = 30_000)
        // Notification: no id, response (usually 202) is ignored.
        try {
            post(JSONObject().apply {
                put("jsonrpc", "2.0")
                put("method", "notifications/initialized")
            }, readTimeoutMs = 15_000)
        } catch (e: Exception) {
            if (call?.cancelled == true) throw InterruptedException("Cancelled")
            // Some servers dislike the notification; tools may still work.
        }
        initialized = true
    }

    fun listTools(): List<McpTool> {
        initialize()
        val tools = mutableListOf<McpTool>()
        var cursor: String? = null
        var pages = 0
        while (pages < 10 && tools.size < 200) {
            val params = JSONObject()
            if (cursor != null) params.put("cursor", cursor)
            val result = rpc("tools/list", params, readTimeoutMs = 60_000)
            val arr = result.optJSONArray("tools") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val t = arr.optJSONObject(i) ?: continue
                val name = t.optString("name")
                if (name.isBlank()) continue
                tools += McpTool(
                    serverId = server.id,
                    serverName = server.displayName(),
                    name = name,
                    description = t.optString("description"),
                    inputSchemaJson = t.optJSONObject("inputSchema")?.toString()
                        ?: """{"type":"object","properties":{}}"""
                )
            }
            cursor = result.optString("nextCursor").takeIf { it.isNotBlank() }
            pages++
            if (cursor == null) break
        }
        return tools
    }

    /** Calls a tool; returns its text content. Throws readable errors. */
    fun callTool(name: String, arguments: JSONObject): String {
        initialize()
        val params = JSONObject().apply {
            put("name", name)
            put("arguments", arguments)
        }
        val result = rpc("tools/call", params, readTimeoutMs = 120_000)
        val content = result.optJSONArray("content")
        val texts = mutableListOf<String>()
        if (content != null) {
            for (i in 0 until content.length()) {
                val item = content.optJSONObject(i) ?: continue
                when (item.optString("type")) {
                    "text" -> item.optString("text").takeIf { it.isNotEmpty() }
                        ?.let { texts += it }
                    else -> texts += "[${item.optString("type", "content")} content omitted]"
                }
            }
        }
        if (texts.isEmpty()) {
            result.optJSONObject("structuredContent")?.let { texts += it.toString() }
        }
        val text = texts.joinToString("\n").ifBlank { "(tool returned no text)" }
        if (result.optBoolean("isError", false)) {
            throw IllegalStateException(text.take(1000))
        }
        return text
    }

    private fun rpc(method: String, params: JSONObject, readTimeoutMs: Int): JSONObject {
        val id = nextId++
        val payload = JSONObject().apply {
            put("jsonrpc", "2.0")
            put("id", id)
            put("method", method)
            put("params", params)
        }
        val (code, body) = post(payload, readTimeoutMs)
        if (code !in 200..299) {
            throw IllegalStateException(
                "MCP server \"${server.displayName()}\" returned HTTP $code" +
                    if (body.isNotBlank()) ": ${body.take(300)}" else "."
            )
        }
        val message = extractMessage(body, id)
            ?: throw IllegalStateException(
                "MCP server \"${server.displayName()}\" sent an unreadable response."
            )
        message.optJSONObject("error")?.let { err ->
            throw IllegalStateException(
                "MCP error from \"${server.displayName()}\": " +
                    err.optString("message", err.toString()).take(500)
            )
        }
        return message.optJSONObject("result") ?: JSONObject()
    }

    /** Finds the JSON-RPC message for [id] in a JSON or SSE body. */
    private fun extractMessage(body: String, id: Int): JSONObject? {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("{")) {
            return try { JSONObject(trimmed) } catch (e: Exception) { null }
        }
        // SSE: data: lines, possibly several events; pick matching id,
        // else the last message carrying result/error.
        var fallback: JSONObject? = null
        for (line in body.lineSequence()) {
            val t = line.trim()
            if (!t.startsWith("data:")) continue
            val data = t.removePrefix("data:").trim()
            if (data.isEmpty() || data == "[DONE]") continue
            val obj = try { JSONObject(data) } catch (e: Exception) { continue }
            if (obj.optInt("id", -1) == id) return obj
            if (obj.has("result") || obj.has("error")) fallback = obj
        }
        return fallback
    }

    private fun post(payload: JSONObject, readTimeoutMs: Int): Pair<Int, String> {
        if (call?.cancelled == true) throw InterruptedException("Cancelled")
        val url = server.url.trim()
        if (url.isEmpty()) throw IllegalStateException("MCP server URL is empty.")
        val conn = URL(
            if (url.contains("://")) url else "https://$url"
        ).openConnection() as HttpURLConnection
        call?.connection = conn
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15_000
            conn.readTimeout = readTimeoutMs
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.setRequestProperty(
                "Accept", "application/json, text/event-stream")
            sessionId?.let { conn.setRequestProperty("Mcp-Session-Id", it) }
            val token = server.authToken.trim()
            if (token.isNotEmpty()) {
                val headerName = token.substringBefore(":", "").trim()
                if (headerName.isNotEmpty() && headerName.length <= 64 &&
                    !headerName.contains(" ") && token.contains(":")
                ) {
                    conn.setRequestProperty(
                        headerName, token.substringAfter(":").trim())
                } else {
                    conn.setRequestProperty("Authorization", "Bearer $token")
                }
            }
            conn.outputStream.use {
                it.write(payload.toString().toByteArray(Charsets.UTF_8))
            }
            val code = conn.responseCode
            conn.getHeaderField("Mcp-Session-Id")?.takeIf { it.isNotBlank() }
                ?.let { sessionId = it }
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = if (stream == null) "" else
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8))
                    .use { it.readText() }
            return code to body
        } catch (e: InterruptedException) {
            throw e
        } catch (e: Exception) {
            if (call?.cancelled == true) throw InterruptedException("Cancelled")
            throw IllegalStateException(
                "Could not reach MCP server \"${server.displayName()}\": " +
                    (e.message ?: e.javaClass.simpleName)
            )
        } finally {
            if (call?.connection === conn) call.connection = null
            try { conn.disconnect() } catch (e: Exception) { /* ignore */ }
        }
    }
}

object McpClient {
    /** Connects and returns the server's tools (used by Settings test). */
    fun testAndList(server: McpServer, call: AiStreamCall? = null): List<McpTool> =
        McpSession(server, call).listTools()
}
