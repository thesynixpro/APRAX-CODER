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
    val uri: Uri,
    val lastModified: Long = 0L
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
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED
        )
        val out = mutableListOf<DocNode>()
        resolver.query(childrenUri, cols, null, null, null)?.use { c ->
            while (c.moveToNext()) {
                val id = c.getString(0) ?: continue
                val name = c.getString(1) ?: "(unnamed)"
                val mime = c.getString(2) ?: "application/octet-stream"
                val size = if (c.isNull(3)) -1L else c.getLong(3)
                val modified = try {
                    if (c.isNull(4)) 0L else c.getLong(4)
                } catch (e: Exception) { 0L }
                out += DocNode(id, name, mime, size, documentUri(treeUri, id), modified)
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
    val mode: String = "light",
    val preset: String = "clozed-cream",
    val customColor: Long = 0L,
    val showThinking: Boolean = true
)

/** Maps pre-1.3 preset ids to the nearest redesigned theme. */
fun migratePresetId(id: String): String = when (id) {
    "midnight" -> "tokyo-night"
    "violet" -> "dracula"
    "ocean" -> "nord"
    "forest" -> "gruvbox"
    "sunset" -> "gruvbox"
    "rose" -> "catppuccin"
    "clozed-cream", "tokyo-night", "dracula", "nord", "catppuccin",
    "one-dark", "gruvbox", "solarized", "github" -> id
    else -> "clozed-cream"
}

data class AiSettings(
    val baseUrl: String = "https://api.openai.com/v1",
    val apiKey: String = "",
    val model: String = "",
    val temperature: Float = 0.7f,
    /** Optional second model (same provider/key) retried once when the
     *  primary model request fails. Empty = disabled. */
    val fallbackModel: String = "",
    /** Pool of API keys for this provider, rotated automatically when a
     *  key hits its rate limit / quota. [apiKey] mirrors the first entry
     *  for compatibility with older saved settings. */
    val apiKeys: List<ApiKeyEntry> = emptyList(),
    /** Wire format: "chat" (/chat/completions), "anthropic"
     *  (Messages API) or "responses" (OpenAI Responses API). */
    val apiStyle: String = "chat",
    /** Reasoning effort: "auto" | "low" | "medium" | "high". */
    val reasoningEffort: String = "auto"
) {
    /** Keys to try, in order. Falls back to the legacy single key. */
    fun effectiveKeys(): List<ApiKeyEntry> =
        if (apiKeys.isNotEmpty()) apiKeys
        else if (apiKey.isNotBlank())
            listOf(ApiKeyEntry(id = "legacy", label = "Key 1", key = apiKey))
        else emptyList()
}

/** Persisted editor preferences (Settings > Editor). */
data class EditorSettings(
    val fontSizeSp: Float = 14f,
    val wordWrap: Boolean = false,
    val showLineNumbers: Boolean = true,
    val autosave: Boolean = false
)

/** Persisted file-list sorting. mode: name | size | date | type. */
data class FileSort(
    val mode: String = "name",
    val ascending: Boolean = true,
    val foldersFirst: Boolean = true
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

    fun load(): AiSettings {
        val legacyKey = decrypt(prefs.getString("api_key_enc", "") ?: "")
        val pool = loadKeyPool().ifEmpty {
            // Migration: a previously saved single key becomes Key 1.
            if (legacyKey.isNotBlank())
                listOf(ApiKeyEntry(id = "legacy", label = "Key 1", key = legacyKey))
            else emptyList()
        }
        return AiSettings(
            baseUrl = prefs.getString("base_url", "https://api.openai.com/v1") ?: "",
            apiKey = pool.firstOrNull()?.key ?: legacyKey,
            model = prefs.getString("model", "") ?: "",
            temperature = prefs.getFloat("temperature", 0.7f),
            fallbackModel = prefs.getString("fallback_model", "") ?: "",
            apiKeys = pool,
            apiStyle = prefs.getString("api_style", "chat") ?: "chat",
            reasoningEffort = prefs.getString("reasoning_effort", "auto") ?: "auto"
        )
    }

    /** Whole pool JSON is Keystore-encrypted, like the single key was. */
    private fun loadKeyPool(): List<ApiKeyEntry> {
        val raw = decrypt(prefs.getString("api_keys_enc", "") ?: "")
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            val out = mutableListOf<ApiKeyEntry>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val key = o.optString("key")
                if (key.isBlank()) continue
                out += ApiKeyEntry(
                    id = o.optString("id").ifBlank { "key-$i" },
                    label = o.optString("label"),
                    key = key,
                    enabled = o.optBoolean("enabled", true),
                    cooldownUntil = o.optLong("cooldownUntil", 0L),
                    flagged = o.optBoolean("flagged", false),
                    lastError = o.optString("lastError"),
                    lastUsedAt = o.optLong("lastUsedAt", 0L)
                )
            }
            out
        } catch (e: Exception) { emptyList() }
    }

    private fun keyPoolJson(pool: List<ApiKeyEntry>): String {
        val arr = JSONArray()
        for (e in pool) {
            arr.put(JSONObject().apply {
                put("id", e.id); put("label", e.label); put("key", e.key)
                put("enabled", e.enabled); put("cooldownUntil", e.cooldownUntil)
                put("flagged", e.flagged); put("lastError", e.lastError)
                put("lastUsedAt", e.lastUsedAt)
            })
        }
        return arr.toString()
    }

    fun loadMcpServers(): List<McpServer> {
        val raw = decrypt(prefs.getString("mcp_servers_enc", "") ?: "")
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            val out = mutableListOf<McpServer>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                out += McpServer(
                    id = o.optString("id").ifBlank { "mcp-$i" },
                    name = o.optString("name"),
                    url = o.optString("url"),
                    authToken = o.optString("authToken"),
                    enabled = o.optBoolean("enabled", true)
                )
            }
            out
        } catch (e: Exception) { emptyList() }
    }

    /** Server list (incl. auth tokens) stored Keystore-encrypted. */
    fun saveMcpServers(servers: List<McpServer>) {
        val arr = JSONArray()
        for (srv in servers) {
            arr.put(JSONObject().apply {
                put("id", srv.id); put("name", srv.name); put("url", srv.url)
                put("authToken", srv.authToken); put("enabled", srv.enabled)
            })
        }
        prefs.edit().putString("mcp_servers_enc", encrypt(arr.toString())).apply()
    }

    fun loadAppearance(): AppearanceSettings = AppearanceSettings(
        mode = prefs.getString("theme_mode", "light") ?: "light",
        preset = migratePresetId(
            prefs.getString("theme_preset", "clozed-cream") ?: "clozed-cream"),
        customColor = prefs.getLong("theme_custom_color", 0L),
        showThinking = prefs.getBoolean("show_thinking", true)
    )

    fun saveAppearance(a: AppearanceSettings) {
        prefs.edit()
            .putString("theme_mode", a.mode)
            .putString("theme_preset", a.preset)
            .putLong("theme_custom_color", a.customColor)
            .putBoolean("show_thinking", a.showThinking)
            .apply()
    }

    fun save(s: AiSettings) {
        val pool = s.effectiveKeys()
        prefs.edit()
            .putString("base_url", s.baseUrl.trim())
            .putString("api_keys_enc", encrypt(keyPoolJson(pool)))
            // Legacy mirror of the first key (downgrade compatibility).
            .putString("api_key_enc", encrypt(pool.firstOrNull()?.key ?: s.apiKey))
            .putString("model", s.model.trim())
            .putFloat("temperature", s.temperature)
            .putString("fallback_model", s.fallbackModel.trim())
            .putString("api_style", s.apiStyle)
            .putString("reasoning_effort", s.reasoningEffort)
            .apply()
    }

    fun loadEditorSettings(): EditorSettings = EditorSettings(
        fontSizeSp = prefs.getFloat("editor_font_size", 14f).coerceIn(11f, 20f),
        wordWrap = prefs.getBoolean("editor_word_wrap", false),
        showLineNumbers = prefs.getBoolean("editor_line_numbers", true),
        autosave = prefs.getBoolean("editor_autosave", false)
    )

    fun saveEditorSettings(e: EditorSettings) {
        prefs.edit()
            .putFloat("editor_font_size", e.fontSizeSp.coerceIn(11f, 20f))
            .putBoolean("editor_word_wrap", e.wordWrap)
            .putBoolean("editor_line_numbers", e.showLineNumbers)
            .putBoolean("editor_autosave", e.autosave)
            .apply()
    }

    fun loadFileSort(): FileSort = FileSort(
        mode = prefs.getString("file_sort_mode", "name") ?: "name",
        ascending = prefs.getBoolean("file_sort_ascending", true),
        foldersFirst = prefs.getBoolean("file_sort_folders_first", true)
    )

    fun saveFileSort(sort: FileSort) {
        prefs.edit()
            .putString("file_sort_mode", sort.mode)
            .putBoolean("file_sort_ascending", sort.ascending)
            .putBoolean("file_sort_folders_first", sort.foldersFirst)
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
class StreamUnavailableException(
    message: String,
    val httpCode: Int = 0,
    val retryAfterMs: Long = 0L
) : Exception(message) {
    val rotatable: Boolean get() = httpCode == 429 || httpCode == 402 ||
        httpCode == 401 || httpCode == 403
}

/** Assistant reply split into visible answer + model reasoning (thinking). */
data class AiReply(val text: String, val reasoning: String = "")

/**
 * Splits inline <think>...</think> / <thinking>...</thinking> blocks out of
 * a streamed content channel. Tags split across delta chunks are held back
 * until they complete, and an unclosed think block at end-of-stream is
 * flushed as reasoning.
 */
class ThinkTagSplitter {
    private var inThink = false
    private val buffer = StringBuilder()

    fun feed(
        chunk: String,
        onAnswer: (String) -> Unit,
        onReasoning: (String) -> Unit
    ) {
        if (chunk.isEmpty()) return
        buffer.append(chunk)
        process(final = false, onAnswer, onReasoning)
    }

    fun finish(onAnswer: (String) -> Unit, onReasoning: (String) -> Unit) {
        process(final = true, onAnswer, onReasoning)
    }

    private fun emit(text: String, onAnswer: (String) -> Unit,
                     onReasoning: (String) -> Unit) {
        if (text.isEmpty()) return
        if (inThink) onReasoning(text) else onAnswer(text)
    }

    private fun process(final: Boolean, onAnswer: (String) -> Unit,
                        onReasoning: (String) -> Unit) {
        while (buffer.isNotEmpty()) {
            val text = buffer.toString()
            val lower = text.lowercase()
            val tags = if (inThink) listOf("</think>", "</thinking>")
                       else listOf("<think>", "<thinking>")
            var tagIndex = -1
            var tagLength = 0
            for (tag in tags) {
                val idx = lower.indexOf(tag)
                if (idx >= 0 && (tagIndex < 0 || idx < tagIndex)) {
                    tagIndex = idx
                    tagLength = tag.length
                }
            }
            if (tagIndex >= 0) {
                emit(text.substring(0, tagIndex), onAnswer, onReasoning)
                buffer.delete(0, tagIndex + tagLength)
                inThink = !inThink
                continue
            }
            if (final) {
                emit(text, onAnswer, onReasoning)
                buffer.setLength(0)
                return
            }
            // Hold back a suffix that could be the start of a split tag.
            var hold = 0
            val maxHold = minOf(text.length, 11)
            for (len in maxHold downTo 1) {
                val suffix = lower.substring(text.length - len)
                if (tags.any { it.startsWith(suffix) }) { hold = len; break }
            }
            if (hold >= text.length) return
            emit(text.substring(0, text.length - hold), onAnswer, onReasoning)
            buffer.delete(0, text.length - hold)
            return
        }
    }
}

object AiClient {

    /**
     * Normalizes a provider base URL so all of these work:
     *   https://api.openai.com        -> https://api.openai.com/v1
     *   https://api.openai.com/v1     -> unchanged
     *   https://host/custom/path      -> unchanged (custom path kept)
     *   https://host/v1/chat/completions -> https://host/v1
     *   https://api.anthropic.com/v1/messages -> https://api.anthropic.com/v1
     */
    fun normalizeBase(raw: String): String {
        var u = raw.trim().trimEnd('/')
        if (u.isEmpty()) return u
        if (!u.contains("://")) u = "https://$u"
        u = u.removeSuffix("/chat/completions")
            .removeSuffix("/messages")
            .removeSuffix("/responses")
            .removeSuffix("/models")
            .trimEnd('/')
        val afterScheme = u.substringAfter("://")
        val path = afterScheme.substringAfter('/', "")
        if (path.isEmpty()) u = "$u/v1"
        return u
    }

    /** Normalized API style: "chat" | "anthropic" | "responses". */
    private fun styleOf(settings: AiSettings): String =
        when (settings.apiStyle.trim().lowercase()) {
            "anthropic" -> "anthropic"
            "responses" -> "responses"
            else -> "chat"
        }

    /** Reasoning effort to send, or null for "auto"/unset. */
    private fun effortOf(settings: AiSettings): String? =
        settings.reasoningEffort.trim().lowercase()
            .takeIf { it == "low" || it == "medium" || it == "high" }

    private fun chatUrl(settings: AiSettings): String =
        normalizeBase(settings.baseUrl) + "/chat/completions"

    private fun responsesUrl(settings: AiSettings): String =
        normalizeBase(settings.baseUrl) + "/responses"

    /** Anthropic root: {base}/v1 (base may already end in /v1). */
    private fun anthropicRoot(settings: AiSettings): String {
        val base = normalizeBase(settings.baseUrl)
        return if (base.endsWith("/v1")) base else "$base/v1"
    }

    private fun requestUrl(settings: AiSettings): String =
        when (styleOf(settings)) {
            "anthropic" -> anthropicRoot(settings) + "/messages"
            "responses" -> responsesUrl(settings)
            else -> chatUrl(settings)
        }

    private fun modelsUrl(settings: AiSettings): String =
        if (styleOf(settings) == "anthropic")
            anthropicRoot(settings) + "/models"
        else normalizeBase(settings.baseUrl) + "/models"

    private fun requireBaseAndModel(settings: AiSettings) {
        if (normalizeBase(settings.baseUrl).isEmpty()) {
            throw IllegalStateException("Set a base URL in Settings first.")
        }
        if (settings.model.isBlank()) throw IllegalStateException(
            "Set a model name in Settings (or tap \"Fetch models\" to pick one)."
        )
    }

    /** First non-blank string among reasoning fields of a delta/message. */
    private fun reasoningOf(obj: JSONObject?): String {
        if (obj == null) return ""
        for (key in listOf("reasoning_content", "reasoning", "thinking")) {
            val v = obj.opt(key) as? String
            if (!v.isNullOrEmpty()) return v
        }
        return ""
    }

    /** Splits a complete (non-streamed) reply into answer + reasoning. */
    private fun splitReply(content: String, fieldReasoning: String): AiReply {
        val answer = StringBuilder()
        val reasoning = StringBuilder(fieldReasoning)
        val splitter = ThinkTagSplitter()
        splitter.feed(content,
            onAnswer = { answer.append(it) },
            onReasoning = { reasoning.append(it) })
        splitter.finish(
            onAnswer = { answer.append(it) },
            onReasoning = { reasoning.append(it) })
        return AiReply(answer.toString(), reasoning.toString())
    }

    private fun open(url: String, settings: AiSettings, method: String): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.connectTimeout = 15_000
        conn.readTimeout = 240_000
        conn.setRequestProperty("Accept", "application/json")
        if (styleOf(settings) == "anthropic") {
            if (settings.apiKey.isNotBlank()) {
                conn.setRequestProperty("x-api-key", settings.apiKey.trim())
            }
            conn.setRequestProperty("anthropic-version", "2023-06-01")
        } else if (settings.apiKey.isNotBlank()) {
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

    /** Retry-After header (seconds or HTTP date) as milliseconds, 0 if absent. */
    private fun retryAfterMs(conn: HttpURLConnection): Long {
        val raw = conn.getHeaderField("Retry-After")?.trim() ?: return 0L
        raw.toLongOrNull()?.let { return (it * 1000L).coerceIn(0L, 24L * 3600_000L) }
        return try {
            val date = java.text.SimpleDateFormat(
                "EEE, dd MMM yyyy HH:mm:ss zzz", java.util.Locale.US).parse(raw)
            if (date == null) 0L
            else (date.time - System.currentTimeMillis()).coerceIn(0L, 24L * 3600_000L)
        } catch (e: Exception) { 0L }
    }

    private fun httpError(conn: HttpURLConnection, code: Int, body: String) =
        ProviderHttpException(code, errorMessage(code, body), retryAfterMs(conn), body)

    private data class HttpResult(val code: Int, val body: String, val retryAfterMs: Long)

    private fun httpError(result: HttpResult) = ProviderHttpException(
        result.code, errorMessage(result.code, result.body),
        result.retryAfterMs, result.body)

    /**
     * Optional request parameters to drop and retry without, when the
     * provider rejects them with 400/422 — e.g. a model that does not
     * accept reasoning_effort, or a reasoning model that rejects a
     * custom temperature. Empty set = do not retry. Only parameters
     * actually present in [payload] can be stripped, so this never
     * masks a genuine bad request more than a few retries.
     */
    private fun paramStripsFor(code: Int, body: String, payload: JSONObject): Set<String> {
        if (code != 400 && code != 422) return emptySet()
        val b = body.lowercase()
        val strips = mutableSetOf<String>()
        if ("temperature" in b && payload.has("temperature")) {
            strips += "temperature"
        }
        if ("store" in b && payload.has("store")) {
            strips += "store"
        }
        val reasoningKey = when {
            payload.has("reasoning_effort") -> "reasoning_effort"
            payload.has("reasoning") -> "reasoning"
            else -> null
        }
        if (reasoningKey != null && ("reasoning" in b || "effort" in b)) {
            strips += reasoningKey
        }
        if (strips.isEmpty() && ("unknown parameter" in b ||
                "unrecognized" in b || "unsupported parameter" in b ||
                "unexpected parameter" in b || "extra inputs" in b)) {
            // Provider rejected some parameter without naming it in a
            // way we matched: drop the most optional one present.
            when {
                reasoningKey != null -> strips += reasoningKey
                payload.has("temperature") -> strips += "temperature"
                payload.has("store") -> strips += "store"
            }
        }
        return strips
    }

    /**
     * POSTs JSON built by [build] (given the set of parameters to omit)
     * and retries on the SAME key when the provider rejects an optional
     * parameter (see [paramStripsFor]). Runs inside the single-key
     * attempt, so key rotation only sees the final result.
     */
    private fun postJson(
        settings: AiSettings,
        url: String,
        call: AiStreamCall?,
        build: (strip: Set<String>) -> JSONObject
    ): HttpResult {
        var strip: Set<String> = emptySet()
        var retries = 0
        while (true) {
            if (call?.cancelled == true) throw InterruptedException("Cancelled")
            val payload = build(strip)
            val conn = open(url, settings, "POST")
            call?.connection = conn
            val result = try {
                conn.doOutput = true
                conn.setRequestProperty(
                    "Content-Type", "application/json; charset=utf-8")
                conn.outputStream.use {
                    it.write(payload.toString().toByteArray(Charsets.UTF_8))
                }
                val (code, body) = readBody(conn)
                HttpResult(code, body, retryAfterMs(conn))
            } finally {
                if (call?.connection === conn) call.connection = null
                try { conn.disconnect() } catch (e: Exception) { /* ignore */ }
            }
            if (result.code in 200..299) return result
            val newStrips = paramStripsFor(result.code, result.body, payload) - strip
            if (newStrips.isEmpty() || retries >= 3) return result
            strip = strip + newStrips
            retries++
        }
    }

    // ------------------------------------------------------ Payload build

    private fun chatPayload(
        settings: AiSettings, system: String, user: String,
        stream: Boolean, strip: Set<String>
    ): JSONObject = JSONObject().apply {
        put("model", settings.model.trim())
        if ("temperature" !in strip) {
            put("temperature", settings.temperature.toDouble())
        }
        put("stream", stream)
        effortOf(settings)?.let {
            if ("reasoning_effort" !in strip) put("reasoning_effort", it)
        }
        put("messages", JSONArray().apply {
            put(JSONObject().put("role", "system").put("content", system))
            put(JSONObject().put("role", "user").put("content", user))
        })
    }

    private fun anthropicPayload(
        settings: AiSettings, system: String, user: String,
        stream: Boolean, strip: Set<String>
    ): JSONObject = JSONObject().apply {
        put("model", settings.model.trim())
        put("max_tokens", 8192)
        if ("temperature" !in strip) {
            // Anthropic temperature range is 0..1.
            put("temperature",
                settings.temperature.toDouble().coerceIn(0.0, 1.0))
        }
        if (system.isNotBlank()) put("system", system)
        if (stream) put("stream", true)
        put("messages", JSONArray().apply {
            put(JSONObject().put("role", "user")
                .put("content", user.ifBlank { " " }))
        })
    }

    private fun responsesPayload(
        settings: AiSettings, system: String, user: String,
        stream: Boolean, strip: Set<String>
    ): JSONObject = JSONObject().apply {
        put("model", settings.model.trim())
        if (system.isNotBlank()) put("instructions", system)
        put("input", user)
        if ("temperature" !in strip) {
            put("temperature", settings.temperature.toDouble())
        }
        put("stream", stream)
        if ("store" !in strip) put("store", false)
        if ("reasoning" !in strip) {
            // summary:"auto" opts in to reasoning summaries so the
            // thinking UI works; effort only when the user picked one.
            put("reasoning", JSONObject().apply {
                effortOf(settings)?.let { put("effort", it) }
                put("summary", "auto")
            })
        }
    }

    private fun buildPayload(
        settings: AiSettings, system: String, user: String,
        stream: Boolean, strip: Set<String>
    ): JSONObject = when (styleOf(settings)) {
        "anthropic" -> anthropicPayload(settings, system, user, stream, strip)
        "responses" -> responsesPayload(settings, system, user, stream, strip)
        else -> chatPayload(settings, system, user, stream, strip)
    }

    // ----------------------------------------------------- Reply parsing

    private fun parseChatReply(json: JSONObject): AiReply {
        val message = json.optJSONArray("choices")
            ?.optJSONObject(0)?.optJSONObject("message")
        val content = message?.opt("content") as? String ?: ""
        return AiReply(content, reasoningOf(message))
    }

    private fun parseAnthropicReply(json: JSONObject): AiReply {
        val content = json.opt("content")
        if (content is String) return AiReply(content, "")
        val text = StringBuilder()
        val thinking = StringBuilder()
        val blocks = content as? JSONArray
        if (blocks != null) {
            for (i in 0 until blocks.length()) {
                val block = blocks.optJSONObject(i) ?: continue
                when (block.optString("type")) {
                    "text" -> text.append(block.optString("text"))
                    "thinking" -> thinking.append(block.optString("thinking"))
                }
            }
        }
        if (text.isEmpty() && thinking.isEmpty() && json.has("choices")) {
            return parseChatReply(json)
        }
        return AiReply(text.toString(), thinking.toString())
    }

    private fun parseResponsesReply(json: JSONObject): AiReply {
        val text = StringBuilder()
        val reasoning = StringBuilder()
        (json.opt("output_text") as? String)?.let { text.append(it) }
        val output = json.optJSONArray("output")
        if (output != null) {
            for (i in 0 until output.length()) {
                val item = output.optJSONObject(i) ?: continue
                when (item.optString("type")) {
                    "message" -> {
                        val parts = item.optJSONArray("content") ?: continue
                        for (j in 0 until parts.length()) {
                            val part = parts.optJSONObject(j) ?: continue
                            when (part.optString("type")) {
                                "output_text", "text" ->
                                    if (text.isEmpty() ||
                                        !text.endsWith(part.optString("text"))) {
                                        text.append(part.optString("text"))
                                    }
                            }
                        }
                    }
                    "reasoning" -> {
                        val summary = item.optJSONArray("summary")
                        if (summary != null) {
                            for (j in 0 until summary.length()) {
                                reasoning.append(
                                    summary.optJSONObject(j)
                                        ?.optString("text") ?: "")
                            }
                        }
                        val parts = item.optJSONArray("content")
                        if (parts != null) {
                            for (j in 0 until parts.length()) {
                                val part = parts.optJSONObject(j) ?: continue
                                if (part.optString("type") == "reasoning_text") {
                                    reasoning.append(part.optString("text"))
                                }
                            }
                        }
                    }
                }
            }
        }
        if (text.isEmpty() && reasoning.isEmpty() && json.has("choices")) {
            return parseChatReply(json)
        }
        return AiReply(text.toString(), reasoning.toString())
    }

    /** Parses a complete reply body for the settings' API style. */
    private fun parseReplyBody(body: String, style: String): AiReply {
        val json = JSONObject(body)
        json.optJSONObject("error")?.optString("message")
            ?.takeIf { it.isNotBlank() }?.let { message ->
                // Some providers return 200 with an embedded error.
                val parsed = when (style) {
                    "anthropic" -> parseAnthropicReply(json)
                    "responses" -> parseResponsesReply(json)
                    else -> parseChatReply(json)
                }
                if (parsed.text.isBlank() && parsed.reasoning.isBlank()) {
                    throw IllegalStateException(message)
                }
                return parsed
            }
        return when (style) {
            "anthropic" -> parseAnthropicReply(json)
            "responses" -> parseResponsesReply(json)
            else -> parseChatReply(json)
        }
    }

    /** GET {base}/models -> list of model ids. Throws with a readable message. */
    fun fetchModels(settings: AiSettings): List<String> {
        if (normalizeBase(settings.baseUrl).isEmpty()) {
            throw IllegalStateException("Set a base URL in Settings first.")
        }
        val style = styleOf(settings)
        val ids = mutableListOf<String>()
        var url = modelsUrl(settings)
        var pages = 0
        while (pages < 10) {
            val conn = open(url, settings, "GET")
            val body = try {
                val (code, text) = readBody(conn)
                if (code !in 200..299) throw httpError(conn, code, text)
                text
            } finally {
                conn.disconnect()
            }
            val json = JSONObject(body)
            val data = json.optJSONArray("data") ?: JSONArray()
            for (i in 0 until data.length()) {
                val id = when (val item = data.opt(i)) {
                    is String -> item
                    is JSONObject -> item.optString("id")
                    else -> ""
                }
                if (id.isNotBlank() && id !in ids) ids += id
            }
            pages++
            // Anthropic paginates with has_more / last_id.
            val lastId = json.optString("last_id")
            if (style == "anthropic" && json.optBoolean("has_more", false) &&
                lastId.isNotBlank()) {
                url = modelsUrl(settings) + "?after_id=" +
                    java.net.URLEncoder.encode(lastId, "UTF-8")
            } else break
        }
        return ids.sorted()
    }

    /**
     * Non-streaming chat for the settings' API style:
     * chat -> POST {base}/chat/completions,
     * anthropic -> POST {base}/v1/messages,
     * responses -> POST {base}/responses.
     * Returns answer + reasoning.
     */
    fun chat(settings: AiSettings, system: String, user: String,
             call: AiStreamCall? = null): AiReply {
        requireBaseAndModel(settings)
        val style = styleOf(settings)
        val result = postJson(settings, requestUrl(settings), call) { strip ->
            buildPayload(settings, system, user, stream = false, strip)
        }
        if (result.code !in 200..299) throw httpError(result)
        val parsed = parseReplyBody(result.body, style)
        val reply = splitReply(parsed.text, parsed.reasoning)
        if (reply.text.isBlank() && reply.reasoning.isBlank()) {
            throw IllegalStateException(
                "The provider replied, but no message content was found. " +
                "Check the base URL and API style in Settings."
            )
        }
        return reply
    }

    /** Internal: streaming attempt rejected an optional parameter. */
    private class ParamRejectedException(
        val code: Int,
        val body: String,
        val retryAfterMs: Long,
        val strips: Set<String>
    ) : Exception()

    /**
     * Streaming chat for the settings' API style (SSE). [onDelta]
     * receives each text chunk as it arrives (called on the IO
     * thread); [onConnected] fires once response headers are in,
     * [onFirstToken] on the first answer chunk, [onReasoning] for
     * thinking deltas. If the provider rejects an optional parameter
     * (reasoning effort / temperature) the request retries once per
     * parameter without it, before anything is emitted.
     *
     * Returns the complete reply. If streaming fails before any text
     * arrived, throws [StreamUnavailableException] so the caller can
     * fall back to [chat]. A 200 response that is plain JSON
     * (provider ignored "stream") is parsed as a normal reply.
     * Cancelling via [call] disconnects the socket.
     */
    fun chatStream(
        settings: AiSettings, system: String, user: String,
        call: AiStreamCall,
        onConnected: () -> Unit = {},
        onFirstToken: () -> Unit = {},
        onReasoning: (String) -> Unit = {},
        onDelta: (String) -> Unit
    ): AiReply {
        requireBaseAndModel(settings)
        var strip: Set<String> = emptySet()
        var retries = 0
        while (true) {
            try {
                return chatStreamAttempt(
                    settings, system, user, call, strip,
                    onConnected, onFirstToken, onReasoning, onDelta)
            } catch (e: ParamRejectedException) {
                val newStrips = e.strips - strip
                if (newStrips.isEmpty() || retries >= 3) {
                    throw StreamUnavailableException(
                        errorMessage(e.code, e.body), e.code, e.retryAfterMs)
                }
                strip = strip + newStrips
                retries++
            }
        }
    }

    private fun chatStreamAttempt(
        settings: AiSettings, system: String, user: String,
        call: AiStreamCall,
        strip: Set<String>,
        onConnected: () -> Unit,
        onFirstToken: () -> Unit,
        onReasoning: (String) -> Unit,
        onDelta: (String) -> Unit
    ): AiReply {
        val style = styleOf(settings)
        val payload = buildPayload(settings, system, user, stream = true, strip)
        val conn = open(requestUrl(settings), settings, "POST")
        call.connection = conn
        val full = StringBuilder()
        val reasoning = StringBuilder()
        val splitter = ThinkTagSplitter()
        var firstTokenSeen = false
        fun emitAnswer(delta: String) {
            if (delta.isEmpty()) return
            if (!firstTokenSeen) { firstTokenSeen = true; onFirstToken() }
            full.append(delta)
            onDelta(delta)
        }
        fun emitReasoning(delta: String) {
            if (delta.isEmpty()) return
            reasoning.append(delta)
            onReasoning(delta)
        }
        fun feedContent(delta: String) {
            splitter.feed(delta, ::emitAnswer, ::emitReasoning)
        }
        fun emitDelta(delta: SseDelta) {
            if (delta.error.isNotEmpty()) {
                if (full.isEmpty()) throw StreamUnavailableException(delta.error)
                throw IllegalStateException(delta.error)
            }
            // "Final" deltas carry the complete text (e.g. Responses
            // response.completed); only use them when nothing streamed.
            if (delta.finalReasoning) {
                if (reasoning.isEmpty()) emitReasoning(delta.reasoning)
            } else {
                emitReasoning(delta.reasoning)
            }
            if (delta.finalContent) {
                if (full.isEmpty()) feedContent(delta.content)
            } else {
                feedContent(delta.content)
            }
        }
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
                // Optional-parameter rejection: retry without it
                // (nothing has been emitted yet).
                val strips = paramStripsFor(code, body, payload)
                if (strips.isNotEmpty()) {
                    throw ParamRejectedException(
                        code, body, retryAfterMs(conn), strips)
                }
                // Nothing received yet: safe for the caller to retry
                // non-streaming or with the next key. Auth/endpoint
                // problems surface directly (rotation wrapper sees the
                // ProviderHttpException and may still try another key).
                if (code == 401 || code == 403 || code == 404) {
                    throw httpError(conn, code, body)
                }
                throw StreamUnavailableException(
                    errorMessage(code, body), code, retryAfterMs(conn))
            }
            onConnected()
            val contentType = conn.contentType ?: ""
            val reader = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8))
            if (!contentType.contains("event-stream")) {
                // Provider ignored streaming and sent one JSON reply.
                val body = reader.use { it.readText() }
                if (body.trimStart().startsWith("data:")) {
                    // Mislabelled SSE; parse the buffered lines.
                    for (line in body.lineSequence()) {
                        val delta = parseSseLine(line, style) ?: continue
                        emitDelta(delta)
                    }
                    splitter.finish(::emitAnswer, ::emitReasoning)
                } else {
                    val parsed = parseReplyBody(body, style)
                    val reply = splitReply(parsed.text, parsed.reasoning)
                    if (reply.text.isBlank() && reply.reasoning.isBlank()) {
                        throw StreamUnavailableException(
                            "The provider replied without message content."
                        )
                    }
                    emitReasoning(reply.reasoning)
                    emitAnswer(reply.text)
                }
                if (full.isEmpty()) {
                    throw StreamUnavailableException(
                        "The provider sent thinking but no answer text."
                    )
                }
                return AiReply(full.toString(), reasoning.toString())
            }
            reader.use { r ->
                while (true) {
                    if (call.cancelled) throw InterruptedException("Cancelled")
                    val line = r.readLine() ?: break
                    val delta = parseSseLine(line, style) ?: continue
                    emitDelta(delta)
                }
            }
            splitter.finish(::emitAnswer, ::emitReasoning)
            if (full.isEmpty()) {
                throw StreamUnavailableException(
                    if (reasoning.isEmpty())
                        "The provider opened a stream but sent no text."
                    else "The provider sent thinking but no answer text."
                )
            }
            return AiReply(full.toString(), reasoning.toString())
        } catch (e: ParamRejectedException) {
            throw e
        } catch (e: StreamUnavailableException) {
            throw e
        } catch (e: IllegalStateException) {
            throw e
        } catch (e: InterruptedException) {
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

    private data class SseDelta(
        val content: String = "",
        val reasoning: String = "",
        val error: String = "",
        val finalContent: Boolean = false,
        val finalReasoning: Boolean = false
    )

    /** One SSE line -> delta for [style], or null for keep-alives. */
    private fun parseSseLine(line: String, style: String): SseDelta? {
        val trimmed = line.trim()
        if (!trimmed.startsWith("data:")) return null
        val data = trimmed.removePrefix("data:").trim()
        if (data.isEmpty() || data == "[DONE]") return null
        val json = try { JSONObject(data) } catch (e: Exception) { return null }
        // Error events in all three styles.
        val type = json.optString("type")
        if (type == "error" || type == "response.failed") {
            val message = json.optJSONObject("error")?.optString("message")
                ?.takeIf { it.isNotBlank() }
                ?: json.optJSONObject("response")
                    ?.optJSONObject("error")?.optString("message")
                    ?.takeIf { it.isNotBlank() }
                ?: json.optString("message").takeIf { it.isNotBlank() }
                ?: "The provider reported a streaming error."
            return SseDelta(error = message)
        }
        return try {
            when (style) {
                "anthropic" -> parseAnthropicSse(json, type)
                "responses" -> parseResponsesSse(json, type)
                else -> parseChatSse(json)
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun parseChatSse(json: JSONObject): SseDelta? {
        val choice = json.optJSONArray("choices")?.optJSONObject(0)
            ?: return null
        val delta = choice.optJSONObject("delta")
        // opt() + type check: optString would turn JSON null into "null".
        var content = delta?.opt("content") as? String ?: ""
        var reasoning = reasoningOf(delta)
        var isFinal = false
        if (content.isEmpty() && reasoning.isEmpty()) {
            // Some providers send the full message in the final chunk.
            val message = choice.optJSONObject("message")
            content = message?.opt("content") as? String ?: ""
            reasoning = reasoningOf(message)
            isFinal = true
        }
        if (content.isEmpty() && reasoning.isEmpty()) return null
        return SseDelta(content, reasoning,
            finalContent = isFinal, finalReasoning = isFinal)
    }

    private fun parseAnthropicSse(json: JSONObject, type: String): SseDelta? =
        when (type) {
            "content_block_delta" -> {
                val delta = json.optJSONObject("delta")
                when (delta?.optString("type")) {
                    "text_delta" -> delta?.optString("text")
                        ?.takeIf { it.isNotEmpty() }
                        ?.let { SseDelta(content = it) }
                    "thinking_delta" -> delta?.optString("thinking")
                        ?.takeIf { it.isNotEmpty() }
                        ?.let { SseDelta(reasoning = it) }
                    else -> null // signature_delta, input_json_delta, ...
                }
            }
            "content_block_start" -> {
                val block = json.optJSONObject("content_block")
                when (block?.optString("type")) {
                    "text" -> block?.optString("text")
                        ?.takeIf { it.isNotEmpty() }
                        ?.let { SseDelta(content = it) }
                    "thinking" -> block?.optString("thinking")
                        ?.takeIf { it.isNotEmpty() }
                        ?.let { SseDelta(reasoning = it) }
                    else -> null
                }
            }
            // message_start / message_delta / message_stop / ping
            else -> null
        }

    private fun parseResponsesSse(json: JSONObject, type: String): SseDelta? =
        when (type) {
            "response.output_text.delta" ->
                (json.opt("delta") as? String)?.takeIf { it.isNotEmpty() }
                    ?.let { SseDelta(content = it) }
            "response.reasoning_summary_text.delta",
            "response.reasoning_text.delta" ->
                (json.opt("delta") as? String)?.takeIf { it.isNotEmpty() }
                    ?.let { SseDelta(reasoning = it) }
            "response.output_text.done" ->
                json.optString("text").takeIf { it.isNotEmpty() }
                    ?.let { SseDelta(content = it, finalContent = true) }
            "response.reasoning_summary_text.done",
            "response.reasoning_text.done" ->
                json.optString("text").takeIf { it.isNotEmpty() }
                    ?.let { SseDelta(reasoning = it, finalReasoning = true) }
            "response.completed", "response.incomplete" -> {
                val response = json.optJSONObject("response")
                val parsed = response?.let { parseResponsesReply(it) }
                    ?: AiReply("", "")
                if (parsed.text.isEmpty() && parsed.reasoning.isEmpty()) null
                else SseDelta(
                    content = parsed.text, reasoning = parsed.reasoning,
                    finalContent = true, finalReasoning = true)
            }
            else -> null
        }

    // ------------------------------------------------------ Key rotation

    private fun cooldownFor(code: Int, retryAfterMs: Long, body: String): Pair<Long, Boolean> {
        val now = System.currentTimeMillis()
        val quota = code == 402 || body.lowercase().let {
            it.contains("quota") || it.contains("insufficient") ||
                it.contains("billing") || it.contains("credit")
        }
        return when {
            retryAfterMs > 0 -> (now + retryAfterMs) to quota
            code == 429 -> (now + 60_000L) to quota
            quota -> (now + 6L * 3600_000L) to true
            code == 401 || code == 403 -> (now + 24L * 3600_000L) to true
            else -> (now + 60_000L) to false
        }
    }

    private fun rotatableCode(e: Exception): Triple<Int, Long, String>? = when (e) {
        is ProviderHttpException ->
            if (e.rotatable) Triple(e.code, e.retryAfterMs, e.body) else null
        is StreamUnavailableException ->
            if (e.rotatable) Triple(e.httpCode, e.retryAfterMs, "") else null
        else -> null
    }

    /**
     * Runs [block] with each healthy key in pool order. On a rate-limit /
     * quota / invalid-key failure the key is put in cooldown (Retry-After
     * respected) and the SAME request retries with the next key, so the
     * user sees one continuous request. [canRetry] lets streaming refuse
     * a retry after partial answer text already reached the screen.
     * With no keys configured, runs once anonymously (local providers).
     */
    private fun <T> withKeyRotation(
        settings: AiSettings,
        call: AiStreamCall?,
        onKeyEvent: (String) -> Unit,
        onPoolChanged: (List<ApiKeyEntry>) -> Unit,
        canRetry: () -> Boolean = { true },
        block: (AiSettings) -> T
    ): T {
        val pool = settings.effectiveKeys().toMutableList()
        if (pool.isEmpty()) return block(settings.copy(apiKey = ""))
        val now = System.currentTimeMillis()
        val candidates = pool.withIndex().filter { it.value.isHealthy(now) }
        if (candidates.isEmpty()) {
            val enabled = pool.filter { it.enabled && it.key.isNotBlank() }
            if (enabled.isEmpty()) {
                throw IllegalStateException(
                    "All API keys are disabled. Enable a key in Settings > " +
                        "Providers & API keys.")
            }
            val nextAt = enabled.minOf { it.cooldownUntil }
            val waitSec = ((nextAt - now) / 1000L).coerceAtLeast(1L)
            throw IllegalStateException(
                "All ${enabled.size} API key(s) hit their limit and are " +
                    "cooling down. Next key available in about " +
                    (if (waitSec >= 3600) "${waitSec / 3600}h ${(waitSec % 3600) / 60}m"
                    else if (waitSec >= 60) "${waitSec / 60}m ${waitSec % 60}s"
                    else "${waitSec}s") +
                    ". You can reset keys in Settings > Providers & API keys.")
        }
        var lastError: Exception? = null
        for ((index, entry) in candidates) {
            if (call?.cancelled == true) throw InterruptedException("Cancelled")
            try {
                val result = block(settings.copy(apiKey = entry.key))
                // Success: clear any stale error/cooldown on this key.
                val updated = entry.copy(
                    cooldownUntil = 0L, flagged = false, lastError = "",
                    lastUsedAt = System.currentTimeMillis())
                if (updated != entry) {
                    pool[index] = updated
                    onPoolChanged(pool.toList())
                }
                return result
            } catch (e: Exception) {
                if (call?.cancelled == true || e is InterruptedException) throw e
                val rot = rotatableCode(e)
                if (rot == null || !canRetry()) throw e
                val (code, retryAfter, body) = rot
                val (until, flagged) = cooldownFor(code, retryAfter, body)
                pool[index] = entry.copy(
                    cooldownUntil = until, flagged = flagged,
                    lastError = "HTTP $code — " +
                        (e.message ?: "request failed").lineSequence()
                            .firstOrNull().orEmpty().take(160),
                    lastUsedAt = System.currentTimeMillis())
                onPoolChanged(pool.toList())
                lastError = e
                val next = candidates.firstOrNull { it.index > index }
                if (next != null) {
                    onKeyEvent(
                        "${entry.displayLabel(index)} limit reached " +
                            "(HTTP $code) — switched to " +
                            "${next.value.displayLabel(next.index)} and " +
                            "continuing without stopping.")
                }
            }
        }
        throw lastError ?: IllegalStateException("All API keys failed.")
    }

    /** Non-streaming chat with automatic key rotation. */
    fun chatWithRotation(
        settings: AiSettings, system: String, user: String,
        call: AiStreamCall? = null,
        onKeyEvent: (String) -> Unit = {},
        onPoolChanged: (List<ApiKeyEntry>) -> Unit = {}
    ): AiReply = withKeyRotation(settings, call, onKeyEvent, onPoolChanged) {
        chat(it, system, user, call)
    }

    /**
     * Streaming chat with key rotation. Retries on the next key only
     * while no answer text has streamed yet; partial answers are kept
     * and the error surfaces instead of duplicating text.
     */
    fun chatStreamWithRotation(
        settings: AiSettings, system: String, user: String,
        call: AiStreamCall,
        onConnected: () -> Unit = {},
        onFirstToken: () -> Unit = {},
        onReasoning: (String) -> Unit = {},
        onKeyEvent: (String) -> Unit = {},
        onPoolChanged: (List<ApiKeyEntry>) -> Unit = {},
        onDelta: (String) -> Unit
    ): AiReply {
        var answerChars = 0
        return withKeyRotation(
            settings, call, onKeyEvent, onPoolChanged,
            canRetry = { answerChars == 0 }
        ) { used ->
            chatStream(
                used, system, user, call,
                onConnected = onConnected,
                onFirstToken = onFirstToken,
                onReasoning = onReasoning,
                onDelta = { delta -> answerChars += delta.length; onDelta(delta) }
            )
        }
    }

    /** Fetch models trying healthy keys; also reports which key worked. */
    fun fetchModelsWithKey(
        settings: AiSettings,
        onKeyEvent: (String) -> Unit = {},
        onPoolChanged: (List<ApiKeyEntry>) -> Unit = {}
    ): Pair<List<String>, ApiKeyEntry?> {
        var used: ApiKeyEntry? = null
        val models = withKeyRotation(settings, null, onKeyEvent, onPoolChanged) { usedSettings ->
            used = settings.effectiveKeys()
                .firstOrNull { it.key == usedSettings.apiKey && it.key.isNotBlank() }
            fetchModels(usedSettings)
        }
        return models to used
    }

    // --------------------------------------------------------- Tool rounds
    //
    // The caller maintains OpenAI-style messages/tools JSON. For the
    // anthropic and responses styles the request is converted to that
    // API's tool format and the reply converted back to an OpenAI-style
    // assistant message (content / reasoning / tool_calls), so the
    // MCP loop in the UI works unchanged for every style.

    /** Text of a message content field (string or text-part array). */
    private fun contentText(message: JSONObject): String =
        when (val content = message.opt("content")) {
            is String -> content
            is JSONArray -> {
                val sb = StringBuilder()
                for (i in 0 until content.length()) {
                    val part = content.optJSONObject(i) ?: continue
                    if (part.optString("type") in
                        listOf("text", "output_text", "input_text")) {
                        sb.append(part.optString("text"))
                    }
                }
                sb.toString()
            }
            else -> ""
        }

    private fun systemText(messages: JSONArray): String {
        val sb = StringBuilder()
        for (i in 0 until messages.length()) {
            val message = messages.optJSONObject(i) ?: continue
            if (message.optString("role") == "system") {
                if (sb.isNotEmpty()) sb.append("\n\n")
                sb.append(contentText(message))
            }
        }
        return sb.toString()
    }

    /** Appends an Anthropic message, merging consecutive same-role ones. */
    private fun addAnthropicMessage(
        messages: JSONArray, role: String, blocks: JSONArray
    ) {
        if (blocks.length() == 0) return
        val last = if (messages.length() > 0)
            messages.optJSONObject(messages.length() - 1) else null
        if (last != null && last.optString("role") == role) {
            val existing = last.optJSONArray("content") ?: JSONArray()
            for (i in 0 until blocks.length()) existing.put(blocks.opt(i))
            last.put("content", existing)
        } else {
            messages.put(JSONObject().put("role", role).put("content", blocks))
        }
    }

    private fun anthropicToolsPayload(
        settings: AiSettings, messages: JSONArray, tools: JSONArray,
        strip: Set<String>
    ): JSONObject {
        val converted = JSONArray()
        for (i in 0 until messages.length()) {
            val message = messages.optJSONObject(i) ?: continue
            when (message.optString("role")) {
                "system" -> Unit // sent as top-level "system"
                "tool" -> addAnthropicMessage(converted, "user",
                    JSONArray().put(JSONObject().apply {
                        put("type", "tool_result")
                        put("tool_use_id", message.optString("tool_call_id"))
                        put("content", contentText(message).ifBlank { "(no output)" })
                    }))
                "assistant" -> {
                    val blocks = JSONArray()
                    contentText(message).takeIf { it.isNotBlank() }?.let {
                        blocks.put(JSONObject().put("type", "text").put("text", it))
                    }
                    val toolCalls = message.optJSONArray("tool_calls")
                    if (toolCalls != null) {
                        for (j in 0 until toolCalls.length()) {
                            val tc = toolCalls.optJSONObject(j) ?: continue
                            val fn = tc.optJSONObject("function") ?: continue
                            val argsRaw = fn.optString("arguments", "{}")
                            val input = try {
                                JSONObject(argsRaw.ifBlank { "{}" })
                            } catch (e: Exception) {
                                JSONObject().put("arguments", argsRaw)
                            }
                            blocks.put(JSONObject().apply {
                                put("type", "tool_use")
                                put("id", tc.optString("id")
                                    .ifBlank { "tool_$j" })
                                put("name", fn.optString("name"))
                                put("input", input)
                            })
                        }
                    }
                    addAnthropicMessage(converted, "assistant", blocks)
                }
                else -> addAnthropicMessage(converted, "user",
                    JSONArray().put(JSONObject().put("type", "text")
                        .put("text", contentText(message).ifBlank { " " })))
            }
        }
        return JSONObject().apply {
            put("model", settings.model.trim())
            put("max_tokens", 8192)
            if ("temperature" !in strip) {
                put("temperature",
                    settings.temperature.toDouble().coerceIn(0.0, 1.0))
            }
            systemText(messages).takeIf { it.isNotBlank() }
                ?.let { put("system", it) }
            put("messages", converted)
            if (tools.length() > 0) {
                put("tools", JSONArray().apply {
                    for (i in 0 until tools.length()) {
                        val tool = tools.optJSONObject(i) ?: continue
                        val fn = tool.optJSONObject("function")
                        if (fn != null) {
                            put(JSONObject().apply {
                                put("name", fn.optString("name"))
                                put("description", fn.optString("description"))
                                put("input_schema",
                                    fn.optJSONObject("parameters")
                                        ?: JSONObject().put("type", "object")
                                            .put("properties", JSONObject()))
                            })
                        } else if (tool.has("name")) {
                            put(tool) // already Anthropic-shaped
                        }
                    }
                })
                put("tool_choice", JSONObject().put("type", "auto"))
            }
        }
    }

    private fun anthropicToolMessage(json: JSONObject): JSONObject {
        val text = StringBuilder()
        val thinking = StringBuilder()
        val toolCalls = JSONArray()
        val blocks = json.optJSONArray("content")
        if (blocks != null) {
            for (i in 0 until blocks.length()) {
                val block = blocks.optJSONObject(i) ?: continue
                when (block.optString("type")) {
                    "text" -> text.append(block.optString("text"))
                    "thinking" -> thinking.append(block.optString("thinking"))
                    "tool_use" -> toolCalls.put(JSONObject().apply {
                        put("id", block.optString("id"))
                        put("type", "function")
                        put("function", JSONObject().apply {
                            put("name", block.optString("name"))
                            put("arguments",
                                (block.optJSONObject("input") ?: JSONObject())
                                    .toString())
                        })
                    })
                }
            }
        }
        return JSONObject().apply {
            put("role", "assistant")
            put("content", text.toString())
            if (thinking.isNotEmpty()) put("reasoning", thinking.toString())
            if (toolCalls.length() > 0) put("tool_calls", toolCalls)
        }
    }

    private fun responsesToolsPayload(
        settings: AiSettings, messages: JSONArray, tools: JSONArray,
        strip: Set<String>
    ): JSONObject {
        val input = JSONArray()
        for (i in 0 until messages.length()) {
            val message = messages.optJSONObject(i) ?: continue
            when (message.optString("role")) {
                "system" -> Unit // sent as "instructions"
                "tool" -> input.put(JSONObject().apply {
                    put("type", "function_call_output")
                    put("call_id", message.optString("tool_call_id"))
                    put("output", contentText(message))
                })
                "assistant" -> {
                    contentText(message).takeIf { it.isNotBlank() }?.let {
                        input.put(JSONObject().put("role", "assistant")
                            .put("content", it))
                    }
                    val toolCalls = message.optJSONArray("tool_calls")
                    if (toolCalls != null) {
                        for (j in 0 until toolCalls.length()) {
                            val tc = toolCalls.optJSONObject(j) ?: continue
                            val fn = tc.optJSONObject("function") ?: continue
                            input.put(JSONObject().apply {
                                put("type", "function_call")
                                put("call_id", tc.optString("id")
                                    .ifBlank { "tool_$j" })
                                put("name", fn.optString("name"))
                                put("arguments",
                                    fn.optString("arguments", "{}"))
                            })
                        }
                    }
                }
                else -> input.put(JSONObject().put("role", "user")
                    .put("content", contentText(message)))
            }
        }
        return JSONObject().apply {
            put("model", settings.model.trim())
            systemText(messages).takeIf { it.isNotBlank() }
                ?.let { put("instructions", it) }
            put("input", input)
            if ("temperature" !in strip) {
                put("temperature", settings.temperature.toDouble())
            }
            put("stream", false)
            if ("store" !in strip) put("store", false)
            if ("reasoning" !in strip) {
                put("reasoning", JSONObject().apply {
                    effortOf(settings)?.let { put("effort", it) }
                    put("summary", "auto")
                })
            }
            if (tools.length() > 0) {
                put("tools", JSONArray().apply {
                    for (i in 0 until tools.length()) {
                        val tool = tools.optJSONObject(i) ?: continue
                        val fn = tool.optJSONObject("function")
                        if (fn != null) {
                            put(JSONObject().apply {
                                put("type", "function")
                                put("name", fn.optString("name"))
                                put("description", fn.optString("description"))
                                put("parameters",
                                    fn.optJSONObject("parameters")
                                        ?: JSONObject().put("type", "object")
                                            .put("properties", JSONObject()))
                            })
                        } else if (tool.has("name")) {
                            put(tool) // already Responses-shaped
                        }
                    }
                })
                put("tool_choice", "auto")
            }
        }
    }

    private fun responsesToolMessage(json: JSONObject): JSONObject {
        val parsed = parseResponsesReply(json)
        val toolCalls = JSONArray()
        val output = json.optJSONArray("output")
        if (output != null) {
            for (i in 0 until output.length()) {
                val item = output.optJSONObject(i) ?: continue
                if (item.optString("type") != "function_call") continue
                val arguments = when (val raw = item.opt("arguments")) {
                    is String -> raw
                    is JSONObject -> raw.toString()
                    else -> "{}"
                }
                toolCalls.put(JSONObject().apply {
                    put("id", item.optString("call_id")
                        .ifBlank { item.optString("id") })
                    put("type", "function")
                    put("function", JSONObject().apply {
                        put("name", item.optString("name"))
                        put("arguments", arguments)
                    })
                })
            }
        }
        return JSONObject().apply {
            put("role", "assistant")
            put("content", parsed.text)
            if (parsed.reasoning.isNotEmpty()) {
                put("reasoning", parsed.reasoning)
            }
            if (toolCalls.length() > 0) put("tool_calls", toolCalls)
        }
    }

    /**
     * One non-streaming chat round with tools (for MCP). [messages]
     * and [tools] are raw OpenAI-style JSON arrays the caller
     * maintains; for anthropic/responses styles they are converted
     * to that API's tool format and the reply converted back.
     * Returns the assistant message object (content / reasoning /
     * tool_calls). Key rotation and optional-parameter retry apply
     * like everywhere else.
     */
    fun chatWithTools(
        settings: AiSettings,
        messages: JSONArray,
        tools: JSONArray,
        call: AiStreamCall? = null,
        onKeyEvent: (String) -> Unit = {},
        onPoolChanged: (List<ApiKeyEntry>) -> Unit = {}
    ): JSONObject {
        requireBaseAndModel(settings)
        val style = styleOf(settings)
        return withKeyRotation(settings, call, onKeyEvent, onPoolChanged) { used ->
            val result = postJson(used, requestUrl(used), call) { strip ->
                when (style) {
                    "anthropic" -> anthropicToolsPayload(used, messages, tools, strip)
                    "responses" -> responsesToolsPayload(used, messages, tools, strip)
                    else -> JSONObject().apply {
                        put("model", used.model.trim())
                        if ("temperature" !in strip) {
                            put("temperature", used.temperature.toDouble())
                        }
                        put("stream", false)
                        effortOf(used)?.let {
                            if ("reasoning_effort" !in strip) {
                                put("reasoning_effort", it)
                            }
                        }
                        put("messages", messages)
                        if (tools.length() > 0) {
                            put("tools", tools)
                            put("tool_choice", "auto")
                        }
                    }
                }
            }
            if (result.code !in 200..299) throw httpError(result)
            val json = JSONObject(result.body)
            json.optJSONObject("error")?.optString("message")
                ?.takeIf { it.isNotBlank() }?.let { message ->
                    val hasContent = json.has("choices") ||
                        json.has("content") || json.has("output")
                    if (!hasContent) throw IllegalStateException(message)
                }
            when (style) {
                "anthropic" -> anthropicToolMessage(json)
                "responses" -> responsesToolMessage(json)
                else -> json.optJSONArray("choices")
                    ?.optJSONObject(0)?.optJSONObject("message")
                    ?: throw IllegalStateException(
                        "The provider replied without a message. " +
                            "Is this an OpenAI-compatible chat endpoint?")
            }
        }
    }

    /** Reasoning text carried on an assistant message object, if any. */
    fun messageReasoning(message: JSONObject?): String = reasoningOf(message)

    /** Splits think-tags out of a complete reply (public for tool rounds). */
    fun splitThinkTags(content: String, fieldReasoning: String): AiReply =
        splitReply(content, fieldReasoning)
}

/** First fenced code block in a markdown reply, or null. */
fun extractCodeBlock(markdown: String): String? {
    val regex = Regex("```[A-Za-z0-9_+-]*\\n(.*?)```", RegexOption.DOT_MATCHES_ALL)
    return regex.find(markdown)?.groupValues?.get(1)?.trimEnd('\n')
}

// ------------------------------------------------------- Sorting / search

/** Sorts one folder listing. Folders stay first unless turned off. */
fun sortEntries(entries: List<DocNode>, sort: FileSort): List<DocNode> {
    val byMode: Comparator<DocNode> = when (sort.mode) {
        "size" -> compareBy<DocNode> { if (it.isDirectory) -1L else it.size }
            .thenBy { it.name.lowercase() }
        "date" -> compareBy<DocNode> { it.lastModified }
            .thenBy { it.name.lowercase() }
        "type" -> compareBy<DocNode> { it.extension }
            .thenBy { it.name.lowercase() }
        else -> compareBy<DocNode> { it.name.lowercase() }
    }
    val directed = if (sort.ascending) byMode else byMode.reversed()
    return if (sort.foldersFirst) {
        entries.sortedWith(
            compareByDescending<DocNode> { it.isDirectory }.then(directed)
        )
    } else {
        entries.sortedWith(directed)
    }
}

data class SearchHit(val node: DocNode, val path: String, val snippet: String)

/**
 * Recursive search under [rootDocId]. Bounded so a huge tree cannot hang
 * the phone: at most 2000 files visited, depth 12, content search only in
 * files up to 512 KB that do not look binary. [isCancelled] is polled so
 * the UI can stop the walk. Name matches always count; content matches
 * (when enabled) carry a short snippet around the first hit.
 */
fun searchInFolder(
    resolver: ContentResolver, treeUri: Uri, rootDocId: String,
    query: String, searchContent: Boolean,
    isCancelled: () -> Boolean = { false }
): List<SearchHit> {
    val needle = query.trim().lowercase()
    if (needle.isEmpty()) return emptyList()
    val hits = mutableListOf<SearchHit>()
    var visitedFiles = 0
    // Stack of (documentId, relative path, depth).
    val stack = ArrayDeque<Triple<String, String, Int>>()
    stack.addLast(Triple(rootDocId, "", 0))
    while (stack.isNotEmpty()) {
        if (isCancelled() || visitedFiles >= 2000 || hits.size >= 500) break
        val (docId, path, depth) = stack.removeLast()
        val children = try {
            SafRepo.listChildren(resolver, treeUri, docId)
        } catch (e: Exception) {
            continue
        }
        for (child in children) {
            if (isCancelled() || visitedFiles >= 2000 || hits.size >= 500) break
            val childPath = if (path.isEmpty()) child.name else "$path/${child.name}"
            if (child.isDirectory) {
                if (child.name.lowercase().contains(needle)) {
                    hits += SearchHit(child, childPath, "Folder")
                }
                if (depth < 12) stack.addLast(Triple(child.documentId, childPath, depth + 1))
                continue
            }
            visitedFiles++
            val nameHit = child.name.lowercase().contains(needle)
            var snippet = ""
            if (searchContent && child.size in 0..(512L * 1024L) &&
                (child.extension in CODE_EXTENSIONS ||
                    child.mimeType.startsWith("text/") ||
                    child.extension in setOf("log", "csv", "env", "gitignore"))
            ) {
                try {
                    val bytes = resolver.openInputStream(child.uri)?.use { it.readBytes() }
                    if (bytes != null && bytes.none { b -> b == 0.toByte() }) {
                        val text = String(bytes, Charsets.UTF_8)
                        val idx = text.lowercase().indexOf(needle)
                        if (idx >= 0) {
                            val from = maxOf(0, idx - 40)
                            val to = minOf(text.length, idx + needle.length + 60)
                            snippet = text.substring(from, to)
                                .replace('\n', ' ').trim()
                        }
                    }
                } catch (e: Exception) {
                    // Unreadable file: name match (if any) still counts.
                }
            }
            if (nameHit || snippet.isNotEmpty()) {
                hits += SearchHit(child, childPath, snippet)
            }
        }
    }
    return hits
}

// ---------------------------------------------------------------- ZIP I/O

data class ZipResult(val files: Int, val skipped: Int, val bytes: Long)

/**
 * Writes [rootDocId] (a folder) recursively into a ZIP at [outUri].
 * Bounded: 5000 files / 200 MB total. Entry names are relative paths.
 */
fun exportFolderZip(
    resolver: ContentResolver, treeUri: Uri, rootDocId: String, outUri: Uri,
    isCancelled: () -> Boolean = { false }
): ZipResult {
    val out = resolver.openOutputStream(outUri, "wt")
        ?: throw IllegalStateException("Could not open the ZIP file for writing.")
    var files = 0
    var total = 0L
    java.util.zip.ZipOutputStream(java.io.BufferedOutputStream(out)).use { zip ->
        val stack = ArrayDeque<Pair<String, String>>() // docId to relative path
        stack.addLast(rootDocId to "")
        val buffer = ByteArray(64 * 1024)
        while (stack.isNotEmpty()) {
            if (isCancelled()) throw InterruptedException("Cancelled")
            val (docId, path) = stack.removeLast()
            val children = SafRepo.listChildren(resolver, treeUri, docId)
            for (child in children) {
                val childPath = if (path.isEmpty()) child.name else "$path/${child.name}"
                if (child.isDirectory) {
                    stack.addLast(child.documentId to childPath)
                    continue
                }
                if (files >= 5000) throw IllegalStateException(
                    "This folder has more than 5,000 files, so the ZIP export was stopped."
                )
                val input = resolver.openInputStream(child.uri) ?: continue
                zip.putNextEntry(java.util.zip.ZipEntry(childPath))
                input.use { stream ->
                    while (true) {
                        val n = stream.read(buffer)
                        if (n <= 0) break
                        total += n
                        if (total > 200L * 1024L * 1024L) throw IllegalStateException(
                            "This folder is larger than 200 MB, so the ZIP export was stopped."
                        )
                        zip.write(buffer, 0, n)
                    }
                }
                zip.closeEntry()
                files++
            }
        }
    }
    return ZipResult(files, 0, total)
}

/**
 * Extracts a ZIP into [parentDocId]. Zip-slip safe: absolute paths and
 * ".." segments are rejected, entry count/size are bounded, and files
 * that already exist are skipped (never silently overwritten).
 */
fun importZip(
    resolver: ContentResolver, treeUri: Uri, parentDocId: String, zipUri: Uri,
    isCancelled: () -> Boolean = { false }
): ZipResult {
    val input = resolver.openInputStream(zipUri)
        ?: throw IllegalStateException("Could not open the ZIP file.")
    var files = 0
    var skipped = 0
    var total = 0L
    val buffer = ByteArray(64 * 1024)
    // Cache of folder path -> documentId so nested entries reuse folders.
    val folderIds = mutableMapOf("" to parentDocId)
    // Cache of folder documentId -> existing child names (avoids listing
    // the same folder once per ZIP entry).
    val existingNames = mutableMapOf<String, MutableSet<String>>()
    fun namesIn(folderId: String): MutableSet<String> =
        existingNames.getOrPut(folderId) {
            SafRepo.listChildren(resolver, treeUri, folderId)
                .map { it.name }.toMutableSet()
        }

    fun ensureFolder(path: String): String? {
        folderIds[path]?.let { return it }
        val parentPath = path.substringBeforeLast('/', "")
        val name = path.substringAfterLast('/')
        val parentId = ensureFolder(parentPath) ?: return null
        val existing = SafRepo.listChildren(resolver, treeUri, parentId)
            .firstOrNull { it.name == name }
        val id = if (existing != null && existing.isDirectory) {
            existing.documentId
        } else if (existing != null) {
            return null // a file blocks this folder path
        } else {
            val uri = SafRepo.create(resolver, treeUri, parentId, name, true)
                ?: return null
            DocumentsContract.getDocumentId(uri)
        }
        folderIds[path] = id
        return id
    }

    java.util.zip.ZipInputStream(java.io.BufferedInputStream(input)).use { zip ->
        var entries = 0
        while (true) {
            if (isCancelled()) throw InterruptedException("Cancelled")
            val entry = zip.nextEntry ?: break
            entries++
            if (entries > 5000) throw IllegalStateException(
                "This ZIP has more than 5,000 entries, so the import was stopped."
            )
            val rawName = entry.name.replace('\\', '/')
            val parts = rawName.split('/').filter { it.isNotEmpty() && it != "." }
            if (rawName.startsWith("/") || parts.any { it == ".." } || parts.isEmpty()) {
                skipped++
                zip.closeEntry()
                continue
            }
            if (entry.isDirectory) {
                ensureFolder(parts.joinToString("/"))
                zip.closeEntry()
                continue
            }
            val folderPath = parts.dropLast(1).joinToString("/")
            val fileName = parts.last()
            val folderId = ensureFolder(folderPath)
            if (folderId == null) {
                skipped++
                zip.closeEntry()
                continue
            }
            val exists = fileName in namesIn(folderId)
            if (exists) {
                skipped++
                zip.closeEntry()
                continue
            }
            val created = SafRepo.create(resolver, treeUri, folderId, fileName, false)
            if (created == null) {
                skipped++
                zip.closeEntry()
                continue
            }
            var entryBytes = 0L
            val out = resolver.openOutputStream(created, "wt")
            if (out == null) {
                skipped++
                zip.closeEntry()
                continue
            }
            out.use { stream ->
                while (true) {
                    val n = zip.read(buffer)
                    if (n <= 0) break
                    entryBytes += n
                    total += n
                    if (entryBytes > 50L * 1024L * 1024L ||
                        total > 200L * 1024L * 1024L
                    ) throw IllegalStateException(
                        "This ZIP is too large to import safely (50 MB per file, 200 MB total)."
                    )
                    stream.write(buffer, 0, n)
                }
            }
            zip.closeEntry()
            namesIn(folderId) += fileName
            files++
        }
    }
    return ZipResult(files, skipped, total)
}

// --------------------------------------------------------- Project templates

data class ProjectTemplate(
    val id: String, val name: String, val description: String,
    val files: List<Pair<String, String>>, val mainFile: String
)

/** Original minimal starter projects, written for Aprax Code. */
val ProjectTemplates = listOf(
    ProjectTemplate(
        "html", "HTML Website", "index.html + style.css + script.js",
        listOf(
            "index.html" to """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1.0">
                  <title>My Website</title>
                  <link rel="stylesheet" href="style.css">
                </head>
                <body>
                  <main>
                    <h1>Hello from my website</h1>
                    <p>Edit index.html, style.css and script.js to make it yours.</p>
                    <button id="helloBtn">Tap me</button>
                    <p id="message"></p>
                  </main>
                  <script src="script.js"></script>
                </body>
                </html>
            """.trimIndent() + "\n",
            "style.css" to """
                body {
                  font-family: system-ui, sans-serif;
                  margin: 0;
                  padding: 24px;
                  background: #0f172a;
                  color: #e2e8f0;
                }

                main {
                  max-width: 640px;
                  margin: 40px auto;
                  text-align: center;
                }

                button {
                  background: #2dd4bf;
                  color: #04241f;
                  border: 0;
                  border-radius: 999px;
                  padding: 12px 24px;
                  font-size: 16px;
                  font-weight: 700;
                }
            """.trimIndent() + "\n",
            "script.js" to """
                const button = document.getElementById('helloBtn');
                const message = document.getElementById('message');
                let taps = 0;

                button.addEventListener('click', () => {
                  taps += 1;
                  message.textContent = 'Button tapped ' + taps + ' time(s).';
                });
            """.trimIndent() + "\n"
        ),
        mainFile = "index.html"
    ),
    ProjectTemplate(
        "python", "Python Script", "main.py + README.md",
        listOf(
            "main.py" to """
                def main() -> None:
                    name = input("What is your name? ").strip() or "world"
                    print(f"Hello, {name}!")


                if __name__ == "__main__":
                    main()
            """.trimIndent() + "\n",
            "README.md" to """
                # Python project

                Run it with:

                ```bash
                python main.py
                ```
            """.trimIndent() + "\n"
        ),
        mainFile = "main.py"
    ),
    ProjectTemplate(
        "node", "Node.js App", "package.json + index.js",
        listOf(
            "package.json" to """
                {
                  "name": "my-node-app",
                  "version": "1.0.0",
                  "private": true,
                  "main": "index.js",
                  "scripts": {
                    "start": "node index.js"
                  }
                }
            """.trimIndent() + "\n",
            "index.js" to """
                function main() {
                  console.log('Hello from Node.js');
                }

                main();
            """.trimIndent() + "\n"
        ),
        mainFile = "index.js"
    ),
    ProjectTemplate(
        "notes", "Markdown Notes", "README.md + notes.md",
        listOf(
            "README.md" to """
                # My notes

                A small notebook in Markdown. Start in notes.md.
            """.trimIndent() + "\n",
            "notes.md" to """
                # Notes

                - First idea
                - Second idea

                ## To do

                - [ ] Write something worth keeping
            """.trimIndent() + "\n"
        ),
        mainFile = "notes.md"
    )
)

/**
 * Creates [projectName] under [parentDocId] filled with [template] files.
 * Returns a node for the template's main file so the UI can open it.
 */
fun createProjectTemplate(
    resolver: ContentResolver, treeUri: Uri, parentDocId: String,
    projectName: String, template: ProjectTemplate
): DocNode? {
    val folderUri = SafRepo.create(resolver, treeUri, parentDocId, projectName, true)
        ?: throw IllegalStateException("The provider refused to create \"$projectName\".")
    val folderId = DocumentsContract.getDocumentId(folderUri)
    var mainNode: DocNode? = null
    for ((fileName, content) in template.files) {
        val fileUri = SafRepo.create(resolver, treeUri, folderId, fileName, false)
            ?: throw IllegalStateException("Could not create $fileName.")
        SafRepo.writeText(resolver, fileUri, content)
        if (fileName == template.mainFile) {
            mainNode = DocNode(
                DocumentsContract.getDocumentId(fileUri), fileName,
                SafRepo.mimeForName(fileName),
                content.toByteArray(Charsets.UTF_8).size.toLong(), fileUri
            )
        }
    }
    return mainNode
}

// ---------------------------------------------------------- Provider presets

data class ProviderPreset(val name: String, val baseUrl: String, val note: String)

/** Well-known OpenAI-compatible endpoints. Picking one only fills the
 *  base URL; the user still supplies their own key and model. */
val ProviderPresets = listOf(
    ProviderPreset("OpenAI", "https://api.openai.com/v1", "Your OpenAI API key"),
    ProviderPreset("OpenRouter", "https://openrouter.ai/api/v1", "Many models, one key"),
    ProviderPreset("Groq", "https://api.groq.com/openai/v1", "Fast open models"),
    ProviderPreset("DeepSeek", "https://api.deepseek.com/v1", "DeepSeek chat / reasoner"),
    ProviderPreset("Together AI", "https://api.together.xyz/v1", "Open-weight models"),
    ProviderPreset("Mistral", "https://api.mistral.ai/v1", "Mistral models"),
    ProviderPreset("xAI", "https://api.x.ai/v1", "Grok models"),
    ProviderPreset("Cerebras", "https://api.cerebras.ai/v1", "Very fast inference"),
    ProviderPreset("Fireworks", "https://api.fireworks.ai/inference/v1", "Open models"),
    ProviderPreset("Ollama (local)", "http://127.0.0.1:11434/v1",
        "On this device / LAN; usually no key"),
    ProviderPreset("LM Studio (local)", "http://127.0.0.1:1234/v1",
        "On this device / LAN; usually no key")
)
