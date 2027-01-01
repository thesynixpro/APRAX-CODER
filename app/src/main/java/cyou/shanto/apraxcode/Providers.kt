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
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// ---------------------------------------------------------- Provider model
//
// v1.7 multi-provider backend. A [ProviderConfig] is one configured
// provider (base URL + API style + its own key pool + model list);
// [ProvidersState] holds all of them plus the active provider, the
// cross-provider fallback order and the global reasoning effort.
// The UI converts the active provider with [ProviderConfig.toAiSettings]
// (and copies ProvidersState.reasoningEffort onto it) and hands that to
// AiClient, so key rotation / streaming stay exactly as before.

/**
 * One configured provider. [apiStyle] is "chat" (OpenAI-compatible
 * /chat/completions), "anthropic" (Messages API) or "responses"
 * (OpenAI Responses API). [models] is the known/fetched model list;
 * [selectedModel] is the one actually used.
 */
data class ProviderConfig(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val baseUrl: String,
    val models: List<String> = emptyList(),
    val selectedModel: String = "",
    val apiStyle: String = "chat",
    val enabled: Boolean = true,
    val apiKeys: List<ApiKeyEntry> = emptyList(),
    val temperature: Float = 0.7f
) {
    /** Selected model, else the first known model, else "". */
    fun displayModel(): String =
        selectedModel.trim().ifBlank { models.firstOrNull { it.isNotBlank() }?.trim() ?: "" }

    /**
     * AiSettings for AiClient. reasoningEffort is global state, so it
     * stays "auto" here — copy ProvidersState.reasoningEffort over it:
     * `provider.toAiSettings().copy(reasoningEffort = state.reasoningEffort)`.
     */
    fun toAiSettings(): AiSettings = AiSettings(
        baseUrl = baseUrl,
        apiKey = apiKeys.firstOrNull()?.key ?: "",
        model = displayModel(),
        temperature = temperature,
        fallbackModel = "",
        apiKeys = apiKeys,
        apiStyle = apiStyle,
        reasoningEffort = "auto"
    )
}

/** One step in the cross-provider fallback chain. */
data class FallbackEntry(
    val id: String = UUID.randomUUID().toString(),
    val providerId: String,
    val model: String
)

/**
 * All providers + selection state. [reasoningEffort] is
 * "auto" | "low" | "medium" | "high". [autoSwitch] lets the UI fall
 * through [fallbackOrder] automatically when the active provider fails.
 */
data class ProvidersState(
    val providers: List<ProviderConfig> = emptyList(),
    val activeProviderId: String = "",
    val autoSwitch: Boolean = true,
    val fallbackOrder: List<FallbackEntry> = emptyList(),
    val reasoningEffort: String = "auto"
) {
    /**
     * The active provider. Falls back to the first enabled provider
     * (then the first provider) when [activeProviderId] is blank or
     * stale, so a state with providers always resolves to one.
     * Null only when there are no providers at all.
     */
    fun active(): ProviderConfig? =
        providers.firstOrNull { it.id == activeProviderId }
            ?: providers.firstOrNull { it.enabled }
            ?: providers.firstOrNull()
}

/** A preset in the "add provider" catalog. */
data class CatalogProvider(
    val id: String,
    val name: String,
    val baseUrl: String,
    val apiStyle: String,
    val note: String
)

val ProviderCatalog: List<CatalogProvider> = listOf(
    CatalogProvider(
        "openai", "OpenAI", "https://api.openai.com/v1", "chat",
        "GPT and o-series models. Supports Chat and Responses styles."
    ),
    CatalogProvider(
        "anthropic", "Anthropic", "https://api.anthropic.com", "anthropic",
        "Claude models via the native Messages API."
    ),
    CatalogProvider(
        "openrouter", "OpenRouter", "https://openrouter.ai/api/v1", "chat",
        "One key for many providers' models."
    ),
    CatalogProvider(
        "google", "Google",
        "https://generativelanguage.googleapis.com/v1beta/openai/", "chat",
        "Gemini via Google's OpenAI-compatible endpoint."
    ),
    CatalogProvider(
        "groq", "Groq", "https://api.groq.com/openai/v1", "chat",
        "Very fast inference for open models."
    ),
    CatalogProvider(
        "deepseek", "DeepSeek", "https://api.deepseek.com/v1", "chat",
        "DeepSeek chat and reasoner models."
    ),
    CatalogProvider(
        "xai", "xAI", "https://api.x.ai/v1", "chat",
        "Grok models."
    ),
    CatalogProvider(
        "together", "Together", "https://api.together.xyz/v1", "chat",
        "Open models hosted by Together AI."
    ),
    CatalogProvider(
        "mistral", "Mistral", "https://api.mistral.ai/v1", "chat",
        "Mistral and Codestral models."
    ),
    CatalogProvider(
        "cerebras", "Cerebras", "https://api.cerebras.ai/v1", "chat",
        "Fast inference on Cerebras hardware."
    ),
    CatalogProvider(
        "fireworks", "Fireworks", "https://api.fireworks.ai/inference/v1", "chat",
        "Open models hosted by Fireworks AI."
    ),
    CatalogProvider(
        "ollama", "Ollama", "http://127.0.0.1:11434/v1", "chat",
        "Local models, no key needed. 127.0.0.1 is this device — " +
            "use your computer's LAN IP if Ollama runs there."
    ),
    CatalogProvider(
        "lm-studio", "LM Studio", "http://127.0.0.1:1234/v1", "chat",
        "Local models, no key needed. 127.0.0.1 is this device — " +
            "use your computer's LAN IP if LM Studio runs there."
    )
)

// ------------------------------------------------------- JSON (de)coding

private fun normalizeApiStyle(raw: String?): String =
    when (raw?.trim()?.lowercase()) {
        "anthropic", "claude", "messages" -> "anthropic"
        "responses", "response" -> "responses"
        else -> "chat"
    }

private fun normalizeEffort(raw: String?): String =
    when (raw?.trim()?.lowercase()) {
        "low", "medium", "high" -> raw.trim().lowercase()
        else -> "auto"
    }

private fun apiKeyToJson(e: ApiKeyEntry): JSONObject = JSONObject().apply {
    put("id", e.id); put("label", e.label); put("key", e.key)
    put("enabled", e.enabled); put("cooldownUntil", e.cooldownUntil)
    put("flagged", e.flagged); put("lastError", e.lastError)
    put("lastUsedAt", e.lastUsedAt)
}

private fun providerToJson(p: ProviderConfig): JSONObject = JSONObject().apply {
    put("id", p.id)
    put("name", p.name)
    put("baseUrl", p.baseUrl)
    put("models", JSONArray().apply { p.models.forEach { put(it) } })
    put("selectedModel", p.selectedModel)
    put("apiStyle", p.apiStyle)
    put("enabled", p.enabled)
    put("temperature", p.temperature.toDouble())
    put("apiKeys", JSONArray().apply { p.apiKeys.forEach { put(apiKeyToJson(it)) } })
}

private fun providersStateToJson(state: ProvidersState): JSONObject =
    JSONObject().apply {
        put("app", "aprax-code")
        put("kind", "providers")
        put("version", 1)
        put("activeProviderId", state.activeProviderId)
        put("autoSwitch", state.autoSwitch)
        put("reasoningEffort", state.reasoningEffort)
        put("providers", JSONArray().apply {
            state.providers.forEach { put(providerToJson(it)) }
        })
        put("fallbackOrder", JSONArray().apply {
            state.fallbackOrder.forEach { f ->
                put(JSONObject().apply {
                    put("id", f.id); put("providerId", f.providerId)
                    put("model", f.model)
                })
            }
        })
    }

/** First non-blank string among [keys] (tolerant import aliases). */
private fun JSONObject.optStringAny(vararg keys: String): String {
    for (k in keys) {
        val v = opt(k) as? String
        if (!v.isNullOrBlank()) return v
    }
    return ""
}

private fun parseApiKeys(raw: Any?, regenerateIds: Boolean): List<ApiKeyEntry> {
    val out = mutableListOf<ApiKeyEntry>()
    when (raw) {
        is JSONArray -> for (i in 0 until raw.length()) {
            when (val item = raw.opt(i)) {
                is String -> if (item.isNotBlank()) out += ApiKeyEntry(
                    label = "Key ${out.size + 1}", key = item.trim())
                is JSONObject -> {
                    val key = item.optStringAny("key", "apiKey", "api_key", "token")
                    if (key.isBlank()) continue
                    out += ApiKeyEntry(
                        id = if (regenerateIds) UUID.randomUUID().toString()
                             else item.optString("id")
                                 .ifBlank { UUID.randomUUID().toString() },
                        label = item.optString("label"),
                        key = key.trim(),
                        enabled = item.optBoolean("enabled", true),
                        cooldownUntil = if (regenerateIds) 0L
                                        else item.optLong("cooldownUntil", 0L),
                        flagged = if (regenerateIds) false
                                  else item.optBoolean("flagged", false),
                        lastError = if (regenerateIds) ""
                                    else item.optString("lastError"),
                        lastUsedAt = if (regenerateIds) 0L
                                     else item.optLong("lastUsedAt", 0L)
                    )
                }
            }
        }
        is String -> if (raw.isNotBlank()) out += ApiKeyEntry(
            label = "Key 1", key = raw.trim())
    }
    return out
}

private fun parseModels(raw: Any?): List<String> {
    val out = mutableListOf<String>()
    if (raw is JSONArray) {
        for (i in 0 until raw.length()) {
            val id = when (val item = raw.opt(i)) {
                is String -> item
                is JSONObject -> item.optStringAny("id", "name", "model")
                else -> ""
            }.trim()
            if (id.isNotBlank() && id !in out) out += id
        }
    } else if (raw is String && raw.isNotBlank()) {
        out += raw.trim()
    }
    return out
}

/** Friendly provider name from a base URL host ("Custom" if unknown). */
private fun providerNameFromBaseUrl(baseUrl: String): String {
    val host = baseUrl.trim()
        .substringAfter("://", baseUrl.trim())
        .substringBefore('/').substringBefore(':')
        .lowercase()
    if (host.isBlank()) return "Custom"
    ProviderCatalog.firstOrNull { catalog ->
        catalog.baseUrl.substringAfter("://").substringBefore('/')
            .substringBefore(':').lowercase() == host
    }?.let { return it.name }
    if (host == "localhost" || host == "127.0.0.1" || host == "::1") return "Local"
    val label = host.removePrefix("www.").removePrefix("api.")
        .substringBefore('.')
    if (label.isBlank()) return "Custom"
    return label.replaceFirstChar { it.uppercaseChar() }
}

private fun parseProvider(
    obj: JSONObject,
    regenerateIds: Boolean
): ProviderConfig? {
    val baseUrl = obj.optStringAny(
        "baseUrl", "base_url", "baseURL", "url", "endpoint").trim()
    val name = obj.optString("name").trim()
    if (baseUrl.isBlank() && name.isBlank()) return null
    val models = parseModels(obj.opt("models"))
    val selected = obj.optStringAny(
        "selectedModel", "selected_model", "model").trim()
    val allModels = if (selected.isNotBlank() && selected !in models)
        listOf(selected) + models else models
    val keys = parseApiKeys(
        obj.opt("apiKeys") ?: obj.opt("api_keys") ?: obj.opt("keys")
            ?: obj.opt("apiKey") ?: obj.opt("api_key"),
        regenerateIds)
    val temp = obj.optDouble("temperature", 0.7)
    return ProviderConfig(
        id = if (regenerateIds) UUID.randomUUID().toString()
             else obj.optString("id").ifBlank { UUID.randomUUID().toString() },
        name = name.ifBlank { providerNameFromBaseUrl(baseUrl) },
        baseUrl = baseUrl,
        models = allModels,
        selectedModel = selected,
        apiStyle = normalizeApiStyle(
            obj.optStringAny("apiStyle", "api_style", "style")),
        enabled = obj.optBoolean("enabled", true),
        apiKeys = keys,
        temperature = (if (temp.isNaN()) 0.7 else temp)
            .coerceIn(0.0, 2.0).toFloat()
    )
}

/**
 * Tolerant ProvidersState parser shared by the store (ids preserved)
 * and import (ids regenerated + references remapped, so an import can
 * be merged into existing state without id collisions).
 * Returns null when nothing usable is found.
 */
private fun parseProvidersJson(
    raw: String,
    regenerateIds: Boolean,
    allowEmpty: Boolean = false
): ProvidersState? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    return try {
        val rootObj: JSONObject?
        val providersArr: JSONArray?
        when {
            trimmed.startsWith("[") -> {
                rootObj = null
                providersArr = JSONArray(trimmed)
            }
            trimmed.startsWith("{") -> {
                rootObj = JSONObject(trimmed)
                providersArr = rootObj.optJSONArray("providers")
                    ?: rootObj.optJSONArray("items")
                    // A single provider object exported on its own.
                    ?: if (rootObj.has("baseUrl") || rootObj.has("base_url"))
                        JSONArray().put(rootObj) else null
            }
            else -> return null
        }
        if (providersArr == null) return null

        // old id -> new id, for remapping active/fallback references.
        val idMap = mutableMapOf<String, String>()
        val providers = mutableListOf<ProviderConfig>()
        for (i in 0 until providersArr.length()) {
            val obj = providersArr.optJSONObject(i) ?: continue
            val parsed = parseProvider(obj, regenerateIds) ?: continue
            val oldId = obj.optString("id")
            if (oldId.isNotBlank()) idMap[oldId] = parsed.id
            // Guard against duplicate ids in a hand-edited file.
            providers += if (providers.any { it.id == parsed.id })
                parsed.copy(id = UUID.randomUUID().toString()) else parsed
        }
        if (providers.isEmpty()) {
            // A saved state with zero providers is valid (user deleted
            // them all) and must not trigger legacy migration again.
            return if (allowEmpty) ProvidersState(
                autoSwitch = rootObj?.optBoolean("autoSwitch", true) ?: true,
                reasoningEffort = normalizeEffort(
                    rootObj?.optStringAny("reasoningEffort", "reasoning_effort"))
            ) else null
        }
        val byId = providers.associateBy { it.id }

        val fallback = mutableListOf<FallbackEntry>()
        val fallbackArr = rootObj?.optJSONArray("fallbackOrder")
            ?: rootObj?.optJSONArray("fallback_order")
            ?: rootObj?.optJSONArray("fallback")
        if (fallbackArr != null) {
            for (i in 0 until fallbackArr.length()) {
                var providerId = ""
                var model = ""
                var entryId = ""
                when (val item = fallbackArr.opt(i)) {
                    is JSONObject -> {
                        providerId = item.optStringAny(
                            "providerId", "provider_id", "provider")
                        model = item.optString("model").trim()
                        entryId = item.optString("id")
                    }
                    is String -> {
                        // "providerId:model" (model may contain ':').
                        providerId = item.substringBefore(':').trim()
                        model = item.substringAfter(':', "").trim()
                    }
                }
                val mapped = idMap[providerId] ?: providerId
                val provider = byId[mapped] ?: continue
                if (model.isBlank()) model = provider.displayModel()
                if (model.isBlank()) continue
                if (fallback.any { it.providerId == mapped && it.model == model }) {
                    continue
                }
                fallback += FallbackEntry(
                    id = if (regenerateIds || entryId.isBlank())
                        UUID.randomUUID().toString() else entryId,
                    providerId = mapped,
                    model = model
                )
            }
        }

        val rawActive = rootObj?.optStringAny(
            "activeProviderId", "active_provider_id", "active") ?: ""
        val activeId = (idMap[rawActive] ?: rawActive)
            .takeIf { byId.containsKey(it) }
            ?: providers.first().id
        ProvidersState(
            providers = providers,
            activeProviderId = activeId,
            autoSwitch = rootObj?.optBoolean("autoSwitch", true) ?: true,
            fallbackOrder = fallback,
            reasoningEffort = normalizeEffort(
                rootObj?.optStringAny("reasoningEffort", "reasoning_effort"))
        )
    } catch (e: Exception) {
        null
    }
}

/**
 * Export JSON for backup/sharing. INCLUDES API KEYS in plain text —
 * the caller must warn the user before showing/sharing this.
 */
fun providersExportJson(state: ProvidersState): String =
    providersStateToJson(state).toString(2)

/**
 * Parses exported providers JSON (tolerant of hand edits and older
 * shapes). All provider/key/fallback ids are regenerated and internal
 * references remapped, so the result can replace or merge into the
 * current state without collisions. Key cooldown/error state is reset.
 * Returns null if the text holds no usable provider.
 */
fun parseProvidersImportJson(raw: String): ProvidersState? =
    parseProvidersJson(raw, regenerateIds = true)

// ------------------------------------------------- Encrypted prefs helper

/**
 * AES/GCM encryption with a Keystore-held key, same scheme and key
 * alias ("aprax_key") as SettingsStore in Data.kt, so all encrypted
 * settings share one Keystore key and one on-disk format.
 */
private class KeystoreCipher {
    private fun secretKey(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getEntry("aprax_key", null) as? KeyStore.SecretKeyEntry)
            ?.let { return it.secretKey }
        val gen = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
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

    fun encrypt(plain: String): String {
        if (plain.isEmpty()) return ""
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey())
            val iv = cipher.iv
            val ct = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            "v1:" + Base64.encodeToString(iv, Base64.NO_WRAP) + ":" +
                Base64.encodeToString(ct, Base64.NO_WRAP)
        } catch (e: Exception) {
            "plain:" + Base64.encodeToString(
                plain.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        }
    }

    fun decrypt(stored: String): String {
        if (stored.isEmpty()) return ""
        return try {
            when {
                stored.startsWith("v1:") -> {
                    val parts = stored.split(":")
                    val iv = Base64.decode(parts[1], Base64.NO_WRAP)
                    val ct = Base64.decode(parts[2], Base64.NO_WRAP)
                    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                    cipher.init(
                        Cipher.DECRYPT_MODE, secretKey(),
                        GCMParameterSpec(128, iv))
                    String(cipher.doFinal(ct), Charsets.UTF_8)
                }
                stored.startsWith("plain:") -> String(
                    Base64.decode(
                        stored.removePrefix("plain:"), Base64.NO_WRAP),
                    Charsets.UTF_8)
                else -> ""
            }
        } catch (e: Exception) {
            ""
        }
    }
}

// --------------------------------------------------------- Provider store

/**
 * Persists [ProvidersState] as Keystore-encrypted JSON in the same
 * "aprax_settings" preferences file SettingsStore uses (own key:
 * "providers_enc"). API keys inside are therefore never plain on disk.
 */
class ProviderStore(context: Context) {
    private val prefs = context.getSharedPreferences(
        "aprax_settings", Context.MODE_PRIVATE)
    private val cipher = KeystoreCipher()

    /**
     * Loads saved providers. On first run (nothing saved yet) migrates
     * the legacy single-provider [legacy] settings: when they carry a
     * base URL, model or keys, one provider is created from them
     * (named after the catalog/host, e.g. "OpenAI", else "Custom"),
     * made active, the legacy fallback model becomes the first
     * fallback entry, and the migrated state is saved so ids are
     * stable. Note SettingsStore's default base URL means a fresh
     * install migrates to a single keyless OpenAI provider.
     * Returns an empty state only when legacy is completely blank.
     */
    fun load(legacy: AiSettings): ProvidersState {
        val raw = cipher.decrypt(prefs.getString("providers_enc", "") ?: "")
        if (raw.isNotBlank()) {
            parseProvidersJson(raw, regenerateIds = false, allowEmpty = true)
                ?.let { return it }
            // Corrupt/unreadable saved state: fall through and recover
            // from the legacy settings instead of losing the provider.
        }
        val keys = legacy.effectiveKeys()
        if (legacy.baseUrl.isBlank() && legacy.model.isBlank() && keys.isEmpty()) {
            return ProvidersState(reasoningEffort = normalizeEffort(legacy.reasoningEffort))
        }
        val models = mutableListOf<String>()
        if (legacy.model.isNotBlank()) models += legacy.model.trim()
        if (legacy.fallbackModel.isNotBlank() &&
            legacy.fallbackModel.trim() !in models) {
            models += legacy.fallbackModel.trim()
        }
        val provider = ProviderConfig(
            name = providerNameFromBaseUrl(legacy.baseUrl),
            baseUrl = legacy.baseUrl.trim(),
            models = models,
            selectedModel = legacy.model.trim(),
            apiStyle = normalizeApiStyle(legacy.apiStyle),
            enabled = true,
            apiKeys = keys,
            temperature = legacy.temperature
        )
        val fallback = if (legacy.fallbackModel.isNotBlank() &&
            legacy.fallbackModel.trim() != legacy.model.trim()) {
            listOf(FallbackEntry(
                providerId = provider.id,
                model = legacy.fallbackModel.trim()))
        } else emptyList()
        val state = ProvidersState(
            providers = listOf(provider),
            activeProviderId = provider.id,
            autoSwitch = true,
            fallbackOrder = fallback,
            reasoningEffort = normalizeEffort(legacy.reasoningEffort)
        )
        save(state)
        return state
    }

    fun save(state: ProvidersState) {
        prefs.edit()
            .putString(
                "providers_enc",
                cipher.encrypt(providersStateToJson(state).toString()))
            .apply()
    }
}

// ----------------------------------------------------------- Custom commands

/** A user-defined slash command: [template] is the prompt text. */
data class CustomCommand(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val template: String,
    val description: String = ""
)

/** Persists user custom commands, Keystore-encrypted like providers. */
class CommandStore(context: Context) {
    private val prefs = context.getSharedPreferences(
        "aprax_settings", Context.MODE_PRIVATE)
    private val cipher = KeystoreCipher()

    fun load(): List<CustomCommand> {
        val raw = cipher.decrypt(
            prefs.getString("custom_commands_enc", "") ?: "")
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            val out = mutableListOf<CustomCommand>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val name = o.optString("name").trim()
                val template = o.optString("template")
                if (name.isBlank() || template.isBlank()) continue
                out += CustomCommand(
                    id = o.optString("id")
                        .ifBlank { UUID.randomUUID().toString() },
                    name = name,
                    template = template,
                    description = o.optString("description")
                )
            }
            out
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(list: List<CustomCommand>) {
        val arr = JSONArray()
        for (cmd in list) {
            arr.put(JSONObject().apply {
                put("id", cmd.id); put("name", cmd.name)
                put("template", cmd.template)
                put("description", cmd.description)
            })
        }
        prefs.edit()
            .putString("custom_commands_enc", cipher.encrypt(arr.toString()))
            .apply()
    }
}

/** Splits command arguments, honoring 'single' and "double" quotes. */
private fun splitCommandArgs(args: String): List<String> {
    val out = mutableListOf<String>()
    val current = StringBuilder()
    var quote: Char? = null
    var hasToken = false
    var i = 0
    while (i < args.length) {
        val c = args[i]
        when {
            quote == '\'' -> {
                if (c == '\'') quote = null else current.append(c)
            }
            quote == '"' -> when {
                c == '"' -> quote = null
                c == '\\' && i + 1 < args.length -> {
                    current.append(args[i + 1]); i++
                }
                else -> current.append(c)
            }
            c == '\'' || c == '"' -> { quote = c; hasToken = true }
            c == '\\' && i + 1 < args.length -> {
                current.append(args[i + 1]); i++; hasToken = true
            }
            c.isWhitespace() -> {
                if (hasToken || current.isNotEmpty()) {
                    out += current.toString()
                    current.setLength(0)
                    hasToken = false
                }
            }
            else -> { current.append(c); hasToken = true }
        }
        i++
    }
    if (hasToken || current.isNotEmpty()) out += current.toString()
    return out
}

/**
 * Expands a command [template] with user-typed [args]:
 * `$ARGUMENTS` (or `${ARGUMENTS}`) is the whole argument string,
 * `$1`..`$9` are quote-aware positional arguments. Missing
 * positionals expand to "". Substitution is single-pass, so `$1`
 * typed inside the arguments themselves is left untouched.
 */
fun expandCommand(template: String, args: String): String {
    val positional = splitCommandArgs(args)
    return Regex("[$][{]ARGUMENTS[}]|[$]ARGUMENTS|[$][1-9]")
        .replace(template) { match ->
            val token = match.value
            if (token.contains("ARGUMENTS")) args
            else positional.getOrElse(token[1] - '1') { "" }
        }
}

/**
 * Project commands from `.aprax/commands/` (`.md` files) under the SAF tree
 * root: file name (sans .md) is the command name, file text is the
 * template. Optional YAML frontmatter (`---` block) is stripped and
 * its `description:` line used; otherwise a leading `# heading`
 * becomes the description. At most 50 files, each read up to 200 KB
 * (truncated beyond that). Ids are stable ("project-<name>").
 * Returns empty when there is no such folder or on any top-level
 * failure; individual unreadable/binary files are skipped.
 */
fun loadProjectCommands(
    resolver: ContentResolver,
    rootTreeUri: Uri?
): List<CustomCommand> {
    if (rootTreeUri == null) return emptyList()
    return try {
        val rootId = DocumentsContract.getTreeDocumentId(rootTreeUri)
        val apraxDir = SafRepo.listChildren(resolver, rootTreeUri, rootId)
            .firstOrNull { it.isDirectory && it.name == ".aprax" }
            ?: return emptyList()
        val commandsDir = SafRepo.listChildren(
            resolver, rootTreeUri, apraxDir.documentId)
            .firstOrNull { it.isDirectory && it.name == "commands" }
            ?: return emptyList()
        val files = SafRepo.listChildren(
            resolver, rootTreeUri, commandsDir.documentId)
            .filter { !it.isDirectory &&
                it.name.lowercase().endsWith(".md") }
            .sortedBy { it.name.lowercase() }
            .take(50)
        val out = mutableListOf<CustomCommand>()
        for (file in files) {
            val name = file.name.dropLast(3).trim()
            if (name.isBlank()) continue
            val text = try {
                val input = resolver.openInputStream(file.uri) ?: continue
                val bytes = input.use { stream ->
                    val buf = ByteArray(8192)
                    val all = java.io.ByteArrayOutputStream()
                    var total = 0
                    while (total < 200_000) {
                        val n = stream.read(
                            buf, 0, minOf(buf.size, 200_000 - total))
                        if (n <= 0) break
                        all.write(buf, 0, n)
                        total += n
                    }
                    all.toByteArray()
                }
                if (bytes.any { it == 0.toByte() }) continue
                String(bytes, Charsets.UTF_8)
            } catch (e: Exception) {
                continue
            }
            var template = text.trim()
            var description = ""
            // Simple YAML frontmatter: --- ... description: ... ---
            if (template.startsWith("---\n") || template.startsWith("---\r\n")) {
                val rest = template.substringAfter('\n')
                val end = rest.lineSequence().withIndex()
                    .firstOrNull { it.value.trim() == "---" }
                if (end != null) {
                    val front = rest.lineSequence()
                        .take(end.index).joinToString("\n")
                    description = front.lineSequence()
                        .firstOrNull {
                            it.trimStart().startsWith("description:")
                        }
                        ?.substringAfter(':')?.trim()
                        ?.trim('"', '\'') ?: ""
                    template = rest.lineSequence()
                        .drop(end.index + 1).joinToString("\n").trim()
                }
            }
            if (description.isBlank()) {
                val firstLine = template.lineSequence()
                    .firstOrNull { it.isNotBlank() }?.trim() ?: ""
                if (firstLine.startsWith("#")) {
                    description = firstLine.trimStart('#').trim().take(120)
                }
            }
            if (template.isBlank()) continue
            out += CustomCommand(
                id = "project-$name",
                name = name,
                template = template,
                description = description
            )
        }
        out
    } catch (e: Exception) {
        emptyList()
    }
}
