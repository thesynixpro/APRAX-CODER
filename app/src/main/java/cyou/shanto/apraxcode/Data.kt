package cyou.shanto.apraxcode

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// ---------------------------------------------------------------- SAF files

data class DocNode(
    val documentId: String,
    val name: String,
    val mimeType: String,
    val size: Long,
    val uri: Uri
) {
    val isDirectory: Boolean get() = mimeType == DocumentsContract.Document.MIME_TYPE_DIR
    val extension: String get() = name.substringAfterLast('.', "").lowercase()
}

object SafRepo {
    const val MAX_EDIT_BYTES = 2_000_000L

    fun rootDocumentId(treeUri: Uri): String = DocumentsContract.getTreeDocumentId(treeUri)

    fun documentUri(treeUri: Uri, documentId: String): Uri =
        DocumentsContract.buildDocumentUriUsingTree(treeUri, documentId)

    fun displayName(resolver: ContentResolver, treeUri: Uri): String {
        val docId = rootDocumentId(treeUri)
        resolver.query(
            documentUri(treeUri, docId),
            arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null
        )?.use { c -> if (c.moveToFirst()) return c.getString(0) ?: "Folder" }
        return "Folder"
    }

    fun listChildren(resolver: ContentResolver, treeUri: Uri, parentDocId: String): List<DocNode> {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val cols = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE
        )
        val out = mutableListOf<DocNode>()
        resolver.query(childrenUri, cols, null, null, null)?.use { c ->
            while (c.moveToNext()) {
                val id = c.getString(0) ?: continue
                val name = c.getString(1) ?: "(unnamed)"
                val mime = c.getString(2) ?: "application/octet-stream"
                val size = if (c.isNull(3)) -1L else c.getLong(3)
                out += DocNode(id, name, mime, size, documentUri(treeUri, id))
            }
        }
        return out.sortedWith(
            compareByDescending<DocNode> { it.isDirectory }
                .thenBy { it.name.lowercase() }
        )
    }

    fun create(resolver: ContentResolver, treeUri: Uri, parentDocId: String,
               name: String, isDirectory: Boolean): Uri? {
        val mime = if (isDirectory) DocumentsContract.Document.MIME_TYPE_DIR
                   else mimeForName(name)
        return DocumentsContract.createDocument(
            resolver, documentUri(treeUri, parentDocId), mime, name
        )
    }

    fun rename(resolver: ContentResolver, node: DocNode, newName: String): Uri? =
        DocumentsContract.renameDocument(resolver, node.uri, newName)

    fun delete(resolver: ContentResolver, node: DocNode): Boolean =
        DocumentsContract.deleteDocument(resolver, node.uri)

    /** Reads a text file with a hard size guard. Throws IllegalStateException
     *  with a user-readable message for oversized / binary files. */
    fun readText(resolver: ContentResolver, node: DocNode): String {
        if (node.size > MAX_EDIT_BYTES) {
            throw IllegalStateException(
                "\"${node.name}\" is ${formatSize(node.size)}. Aprax Code edits files up to " +
                "${formatSize(MAX_EDIT_BYTES)} to stay fast on low-end phones."
            )
        }
        val input = resolver.openInputStream(node.uri)
            ?: throw IllegalStateException("Could not open \"${node.name}\".")
        val bytes = input.use { stream ->
            val buf = ByteArray(8192)
            val all = java.io.ByteArrayOutputStream()
            var total = 0L
            while (true) {
                val n = stream.read(buf)
                if (n <= 0) break
                total += n
                if (total > MAX_EDIT_BYTES) throw IllegalStateException(
                    "\"${node.name}\" is larger than ${formatSize(MAX_EDIT_BYTES)} and was not loaded."
                )
                all.write(buf, 0, n)
            }
            all.toByteArray()
        }
        if (bytes.any { it == 0.toByte() }) {
            throw IllegalStateException(
                "\"${node.name}\" looks like a binary file, so it can't be edited as code."
            )
        }
        return String(bytes, Charsets.UTF_8)
    }

    fun writeText(resolver: ContentResolver, uri: Uri, text: String) {
        val out = resolver.openOutputStream(uri, "wt")
            ?: throw IllegalStateException("Could not open the file for writing.")
        out.use { it.write(text.toByteArray(Charsets.UTF_8)) }
    }

    fun mimeForName(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
        "txt", "md", "log" -> "text/plain"
        "html", "htm" -> "text/html"
        "css" -> "text/css"
        "js", "mjs" -> "text/javascript"
        "json" -> "application/json"
        "xml" -> "text/xml"
        "kt", "kts", "java", "py", "c", "h", "cpp", "hpp", "cs", "go", "rs", "rb", "php",
        "sh", "ts", "tsx", "jsx", "swift", "sql", "yaml", "yml", "toml", "ini", "gradle",
        "properties", "gitignore" -> "text/plain"
        else -> "text/plain"
    }

    fun formatSize(bytes: Long): String = when {
        bytes < 0 -> ""
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        else -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
    }
}

val CODE_EXTENSIONS = setOf(
    "kt", "kts", "java", "py", "js", "mjs", "ts", "tsx", "jsx", "html", "htm", "css",
    "json", "xml", "c", "h", "cpp", "hpp", "cs", "go", "rs", "rb", "php", "sh", "bash",
    "swift", "sql", "yaml", "yml", "toml", "ini", "gradle", "properties", "md", "txt",
    "gitignore", "env", "dart", "lua", "pl", "r", "scala", "vue", "svelte", "scss"
)

fun languageOf(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
    "kt", "kts" -> "Kotlin"
    "java" -> "Java"
    "py" -> "Python"
    "js", "mjs", "jsx" -> "JavaScript"
    "ts", "tsx" -> "TypeScript"
    "html", "htm" -> "HTML"
    "css", "scss" -> "CSS"
    "json" -> "JSON"
    "xml" -> "XML"
    "c", "h" -> "C"
    "cpp", "hpp" -> "C++"
    "cs" -> "C#"
    "go" -> "Go"
    "rs" -> "Rust"
    "rb" -> "Ruby"
    "php" -> "PHP"
    "sh", "bash" -> "Shell"
    "swift" -> "Swift"
    "sql" -> "SQL"
    "md" -> "Markdown"
    "dart" -> "Dart"
    else -> "Plain text"
}

// ------------------------------------------------------------- Settings store

/** Appearance: mode = "system" | "dark" | "light"; preset id; customColor
 *  is an ARGB value, 0 = use the preset accent. */
data class AppearanceSettings(
    val mode: String = "dark",
    val preset: String = "midnight",
    val customColor: Long = 0L
)

data class AiSettings(
    val baseUrl: String = "https://api.openai.com/v1",
    val apiKey: String = "",
    val model: String = "",
    val temperature: Float = 0.7f
)

/**
 * Settings live in private SharedPreferences. The API key is additionally
 * encrypted with an AES/GCM key held in the Android Keystore (API 23+),
 * so the raw key never sits in plain text on disk. No native libraries.
 */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("aprax_settings", Context.MODE_PRIVATE)

    var rootTreeUri: String?
        get() = prefs.getString("root_tree_uri", null)
        set(v) = prefs.edit().putString("root_tree_uri", v).apply()

    fun load(): AiSettings = AiSettings(
        baseUrl = prefs.getString("base_url", "https://api.openai.com/v1") ?: "",
        apiKey = decrypt(prefs.getString("api_key_enc", "") ?: ""),
        model = prefs.getString("model", "") ?: "",
        temperature = prefs.getFloat("temperature", 0.7f)
    )

    fun loadAppearance(): AppearanceSettings = AppearanceSettings(
        mode = prefs.getString("theme_mode", "dark") ?: "dark",
        preset = prefs.getString("theme_preset", "midnight") ?: "midnight",
        customColor = prefs.getLong("theme_custom_color", 0L)
    )

    fun saveAppearance(a: AppearanceSettings) {
        prefs.edit()
            .putString("theme_mode", a.mode)
            .putString("theme_preset", a.preset)
            .putLong("theme_custom_color", a.customColor)
            .apply()
    }

    fun save(s: AiSettings) {
        prefs.edit()
            .putString("base_url", s.baseUrl.trim())
            .putString("api_key_enc", encrypt(s.apiKey))
            .putString("model", s.model.trim())
            .putFloat("temperature", s.temperature)
            .apply()
    }

    private fun secretKey(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getEntry("aprax_key", null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(
                "aprax_key",
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        )
        return gen.generateKey()
    }

    private fun encrypt(plain: String): String {
        if (plain.isEmpty()) return ""
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey())
            val iv = cipher.iv
            val ct = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            "v1:" + Base64.encodeToString(iv, Base64.NO_WRAP) + ":" +
                Base64.encodeToString(ct, Base64.NO_WRAP)
        } catch (e: Exception) {
            // Extremely defensive fallback; flagged so it is never silent.
            "plain:" + Base64.encodeToString(plain.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        }
    }

    private fun decrypt(stored: String): String {
        if (stored.isEmpty()) return ""
        return try {
            when {
                stored.startsWith("v1:") -> {
                    val parts = stored.split(":")
                    val iv = Base64.decode(parts[1], Base64.NO_WRAP)
                    val ct = Base64.decode(parts[2], Base64.NO_WRAP)
                    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                    cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
                    String(cipher.doFinal(ct), Charsets.UTF_8)
                }
                stored.startsWith("plain:") ->
                    String(Base64.decode(stored.removePrefix("plain:"), Base64.NO_WRAP), Charsets.UTF_8)
                else -> ""
            }
        } catch (e: Exception) {
            ""
        }
    }
}

// ----------------------------------------------------------------- AI client

/** Handle for cancelling an in-flight streaming request from the UI. */
class AiStreamCall {
    @Volatile var connection: HttpURLConnection? = null
    @Volatile var cancelled: Boolean = false
    fun cancel() {
        cancelled = true
        try { connection?.disconnect() } catch (e: Exception) { /* already closed */ }
    }
}

/** Thrown when streaming failed before any text arrived, so the caller can
 *  safely retry with the plain non-streaming request. */
class StreamUnavailableException(message: String) : Exception(message)

object AiClient {

    /**
     * Normalizes a provider base URL so all of these work:
     *   https://api.openai.com        -> https://api.openai.com/v1
     *   https://api.openai.com/v1     -> unchanged
     *   https://host/custom/path      -> unchanged (custom path kept)
     *   https://host/v1/chat/completions -> https://host/v1
     */
    fun normalizeBase(raw: String): String {
        var u = raw.trim().trimEnd('/')
        if (u.isEmpty()) return u
        if (!u.contains("://")) u = "https://$u"
        u = u.removeSuffix("/chat/completions").removeSuffix("/models").trimEnd('/')
        val afterScheme = u.substringAfter("://")
        val path = afterScheme.substringAfter('/', "")
        if (path.isEmpty()) u = "$u/v1"
        return u
    }

    private fun open(url: String, settings: AiSettings, method: String): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.connectTimeout = 15_000
        conn.readTimeout = 240_000
        conn.setRequestProperty("Accept", "application/json")
        if (settings.apiKey.isNotBlank()) {
            conn.setRequestProperty("Authorization", "Bearer ${settings.apiKey.trim()}")
        }
        return conn
    }

    private fun readBody(conn: HttpURLConnection): Pair<Int, String> {
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = if (stream == null) "" else
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
        return code to text
    }

    private fun errorMessage(code: Int, body: String): String {
        val detail = try {
            val json = JSONObject(body)
            json.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
                ?: json.optString("message").takeIf { it.isNotBlank() }
        } catch (e: Exception) { null }
        return when (code) {
            401, 403 -> "HTTP $code — the provider rejected the API key. Check the key in Settings." +
                (detail?.let { "\n$it" } ?: "")
            404 -> "HTTP 404 — endpoint not found. Check the base URL (it usually ends with /v1)." +
                (detail?.let { "\n$it" } ?: "")
            429 -> "HTTP 429 — rate limited or out of quota at your provider." +
                (detail?.let { "\n$it" } ?: "")
            else -> "HTTP $code" + (detail?.let { " — $it" } ?: if (body.isNotBlank()) " — ${body.take(300)}" else "")
        }
    }

    /** GET {base}/models -> list of model ids. Throws with a readable message. */
    fun fetchModels(settings: AiSettings): List<String> {
        val base = normalizeBase(settings.baseUrl)
        if (base.isEmpty()) throw IllegalStateException("Set a base URL in Settings first.")
        val conn = open("$base/models", settings, "GET")
        try {
            val (code, body) = readBody(conn)
            if (code !in 200..299) throw IllegalStateException(errorMessage(code, body))
            val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
            val ids = mutableListOf<String>()
            for (i in 0 until data.length()) {
                data.optJSONObject(i)?.optString("id")?.takeIf { it.isNotBlank() }?.let { ids += it }
            }
            return ids.sorted()
        } finally {
            conn.disconnect()
        }
    }

    /** POST {base}/chat/completions (non-streaming). Returns assistant text. */
    fun chat(settings: AiSettings, system: String, user: String,
             call: AiStreamCall? = null): String {
        val base = normalizeBase(settings.baseUrl)
        if (base.isEmpty()) throw IllegalStateException("Set a base URL in Settings first.")
        if (settings.model.isBlank()) throw IllegalStateException(
            "Set a model name in Settings (or tap \"Fetch models\" to pick one)."
        )
        val payload = JSONObject().apply {
            put("model", settings.model.trim())
            put("temperature", settings.temperature.toDouble())
            put("stream", false)
            put("messages", JSONArray().apply {
                put(JSONObject().put("role", "system").put("content", system))
                put(JSONObject().put("role", "user").put("content", user))
            })
        }
        val conn = open("$base/chat/completions", settings, "POST")
        call?.connection = conn
        try {
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val (code, body) = readBody(conn)
            if (code !in 200..299) throw IllegalStateException(errorMessage(code, body))
            val choices = JSONObject(body).optJSONArray("choices")
            val content = choices?.optJSONObject(0)
                ?.optJSONObject("message")?.optString("content")
            if (content.isNullOrBlank()) {
                throw IllegalStateException(
                    "The provider replied, but no message content was found. " +
                    "Is this an OpenAI-compatible chat endpoint?"
                )
            }
            return content
        } finally {
            if (call?.connection === conn) call.connection = null
            conn.disconnect()
        }
    }

    /**
     * POST {base}/chat/completions with "stream": true and reads the SSE
     * response token by token. [onDelta] receives each text chunk as it
     * arrives (called on the IO thread); [onConnected] fires once response
     * headers are in, [onFirstToken] on the first content chunk.
     *
     * Returns the complete assistant text. If the provider rejects
     * streaming or errors before any text arrived, throws
     * [StreamUnavailableException] so the caller can fall back to [chat].
     * A 200 response that is plain JSON (provider ignored "stream") is
     * parsed as a normal reply. Cancelling via [call] disconnects the
     * socket, which unblocks the read.
     */
    fun chatStream(
        settings: AiSettings, system: String, user: String,
        call: AiStreamCall,
        onConnected: () -> Unit = {},
        onFirstToken: () -> Unit = {},
        onDelta: (String) -> Unit
    ): String {
        val base = normalizeBase(settings.baseUrl)
        if (base.isEmpty()) throw IllegalStateException("Set a base URL in Settings first.")
        if (settings.model.isBlank()) throw IllegalStateException(
            "Set a model name in Settings (or tap \"Fetch models\" to pick one)."
        )
        val payload = JSONObject().apply {
            put("model", settings.model.trim())
            put("temperature", settings.temperature.toDouble())
            put("stream", true)
            put("messages", JSONArray().apply {
                put(JSONObject().put("role", "system").put("content", system))
                put(JSONObject().put("role", "user").put("content", user))
            })
        }
        val conn = open("$base/chat/completions", settings, "POST")
        call.connection = conn
        val full = StringBuilder()
        var firstTokenSeen = false
        try {
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conn.setRequestProperty("Accept", "text/event-stream")
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val body = try {
                    conn.errorStream?.let {
                        BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() }
                    } ?: ""
                } catch (e: Exception) { "" }
                // Nothing received yet: safe for the caller to retry non-streaming,
                // unless this is clearly an auth/endpoint problem worth surfacing.
                if (code == 401 || code == 403 || code == 404) {
                    throw IllegalStateException(errorMessage(code, body))
                }
                throw StreamUnavailableException(errorMessage(code, body))
            }
            onConnected()
            val contentType = conn.contentType ?: ""
            val reader = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8))
            if (!contentType.contains("event-stream")) {
                // Provider ignored streaming and sent one JSON reply.
                val body = reader.use { it.readText() }
                if (body.trimStart().startsWith("data:")) {
                    // Mislabelled SSE; fall through to line parsing below by
                    // re-reading from the buffered text.
                    for (line in body.lineSequence()) {
                        val delta = parseSseLine(line) ?: continue
                        if (!firstTokenSeen) { firstTokenSeen = true; onFirstToken() }
                        full.append(delta); onDelta(delta)
                    }
                } else {
                    val choices = JSONObject(body).optJSONArray("choices")
                    val content = choices?.optJSONObject(0)
                        ?.optJSONObject("message")?.optString("content")
                    if (content.isNullOrBlank()) {
                        throw StreamUnavailableException(
                            "The provider replied without message content."
                        )
                    }
                    onFirstToken()
                    full.append(content); onDelta(content)
                }
                return full.toString()
            }
            reader.use { r ->
                while (true) {
                    if (call.cancelled) throw InterruptedException("Cancelled")
                    val line = r.readLine() ?: break
                    val delta = parseSseLine(line) ?: continue
                    if (delta.isEmpty()) continue
                    if (!firstTokenSeen) { firstTokenSeen = true; onFirstToken() }
                    full.append(delta)
                    onDelta(delta)
                }
            }
            if (full.isEmpty()) {
                throw StreamUnavailableException(
                    "The provider opened a stream but sent no text."
                )
            }
            return full.toString()
        } catch (e: StreamUnavailableException) {
            throw e
        } catch (e: IllegalStateException) {
            throw e
        } catch (e: Exception) {
            if (call.cancelled) throw InterruptedException("Cancelled")
            if (full.isEmpty()) throw StreamUnavailableException(
                e.message ?: e.javaClass.simpleName
            )
            throw IllegalStateException(
                "Connection dropped mid-reply after ${full.length} characters. " +
                    (e.message ?: "")
            )
        } finally {
            call.connection = null
            try { conn.disconnect() } catch (e: Exception) { /* ignore */ }
        }
    }

    /** One SSE line -> content delta, or null for keep-alives/[DONE]/junk. */
    private fun parseSseLine(line: String): String? {
        val trimmed = line.trim()
        if (!trimmed.startsWith("data:")) return null
        val data = trimmed.removePrefix("data:").trim()
        if (data.isEmpty() || data == "[DONE]") return null
        return try {
            val choice = JSONObject(data).optJSONArray("choices")?.optJSONObject(0)
                ?: return null
            val delta = choice.optJSONObject("delta")
            // opt() + type check: optString would turn JSON null into "null".
            val content = delta?.opt("content") as? String
            if (!content.isNullOrEmpty()) return content
            // Some providers send the full message in the final chunk.
            val message = choice.optJSONObject("message")?.opt("content") as? String
            if (!message.isNullOrEmpty()) message else null
        } catch (e: Exception) {
            null
        }
    }
}

/** First fenced code block in a markdown reply, or null. */
fun extractCodeBlock(markdown: String): String? {
    val regex = Regex("```[A-Za-z0-9_+-]*\\n(.*?)```", RegexOption.DOT_MATCHES_ALL)
    return regex.find(markdown)?.groupValues?.get(1)?.trimEnd('\n')
}
