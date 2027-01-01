package cyou.shanto.apraxcode

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ------------------------------------------------------------ Chat sessions

data class ChatSession(
    val id: Long,
    val title: String,
    val createdAt: Long,
    val messages: List<ChatMsg>
)

/**
 * Local chat persistence: the in-progress conversation plus up to 30
 * archived sessions, as JSON in private SharedPreferences. Reasoning and
 * thinking time are kept per message.
 */
object ChatStore {
    private const val PREFS = "aprax_chat"
    private const val MAX_SESSIONS = 30

    private fun messagesToJson(messages: List<ChatMsg>): JSONArray {
        val arr = JSONArray()
        for (m in messages) {
            arr.put(
                JSONObject()
                    .put("role", m.role)
                    .put("text", m.text)
                    .put("reasoning", m.reasoning)
                    .put("thinkingMs", m.thinkingMs)
                    .put("notes", JSONArray().apply {
                        m.notes.forEach { n ->
                            put(JSONObject()
                                .put("label", n.label)
                                .put("path", n.path)
                                .put("documentId", n.documentId)
                                .put("uri", n.uri)
                                .put("name", n.name))
                        }
                    })
            )
        }
        return arr
    }

    private fun messagesFromJson(arr: JSONArray?): List<ChatMsg> {
        if (arr == null) return emptyList()
        val out = mutableListOf<ChatMsg>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val role = o.optString("role", "assistant")
            val text = o.optString("text", "")
            if (text.isBlank()) continue
            out += ChatMsg(
                role = if (role == "user") "user" else "assistant",
                text = text,
                reasoning = o.optString("reasoning", ""),
                thinkingMs = o.optLong("thinkingMs", 0L),
                notes = buildList {
                    val na = o.optJSONArray("notes")
                    if (na != null) for (j in 0 until na.length()) {
                        val no = na.optJSONObject(j) ?: continue
                        add(AgentNote(
                            no.optString("label", ""),
                            no.optString("path", ""),
                            no.optString("documentId", ""),
                            no.optString("uri", ""),
                            no.optString("name", "")))
                    }
                }
            )
        }
        return out
    }

    fun loadCurrent(context: Context): List<ChatMsg> = try {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("current", null) ?: return emptyList()
        messagesFromJson(JSONArray(raw))
    } catch (e: Exception) {
        emptyList()
    }

    fun saveCurrent(context: Context, messages: List<ChatMsg>) {
        try {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("current", messagesToJson(messages).toString())
                .apply()
        } catch (e: Exception) { /* persistence must never crash chat */ }
    }

    fun loadSessions(context: Context): List<ChatSession> = try {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("sessions", null) ?: return emptyList()
        val arr = JSONArray(raw)
        val out = mutableListOf<ChatSession>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val messages = messagesFromJson(o.optJSONArray("messages"))
            if (messages.isEmpty()) continue
            out += ChatSession(
                id = o.optLong("id", i.toLong()),
                title = o.optString("title", "Chat"),
                createdAt = o.optLong("createdAt", 0L),
                messages = messages
            )
        }
        out
    } catch (e: Exception) {
        emptyList()
    }

    fun saveSessions(context: Context, sessions: List<ChatSession>) {
        try {
            val arr = JSONArray()
            for (s in sessions.take(MAX_SESSIONS)) {
                arr.put(
                    JSONObject()
                        .put("id", s.id)
                        .put("title", s.title)
                        .put("createdAt", s.createdAt)
                        .put("messages", messagesToJson(s.messages))
                )
            }
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("sessions", arr.toString())
                .apply()
        } catch (e: Exception) { /* ignore */ }
    }

    /** Archives [messages] as a new session (newest first). No-op if empty. */
    fun archive(context: Context, messages: List<ChatMsg>) {
        if (messages.isEmpty()) return
        val firstUser = messages.firstOrNull { it.role == "user" }?.text
            ?: messages.first().text
        val title = firstUser.replace('\n', ' ').trim().take(60)
            .ifBlank { "Chat" }
        val now = System.currentTimeMillis()
        val session = ChatSession(now, title, now, messages.toList())
        saveSessions(context, listOf(session) + loadSessions(context))
    }

    /** Markdown export understood by [parseImportedChat]. */
    fun exportMarkdown(messages: List<ChatMsg>): String = buildString {
        append("# Aprax Code chat\n")
        for (m in messages) {
            append("\n## ").append(if (m.role == "user") "You" else "Assistant")
                .append("\n\n").append(m.text.trim()).append("\n")
            if (m.reasoning.isNotBlank()) {
                append("\n<details><summary>Thinking</summary>\n\n")
                append(m.reasoning.trim()).append("\n\n</details>\n")
            }
        }
    }

    /**
     * Parses an imported chat file: our JSON, our markdown export,
     * "You:" / "Assistant:" transcripts, or plain text (one message).
     */
    fun parseImportedChat(raw: String): List<ChatMsg> {
        val text = raw.trim()
        if (text.isEmpty()) return emptyList()
        if (text.startsWith("[") || text.startsWith("{")) {
            try {
                val arr = if (text.startsWith("[")) JSONArray(text)
                else JSONObject(text).optJSONArray("messages") ?: JSONArray()
                val parsed = messagesFromJson(arr)
                if (parsed.isNotEmpty()) return parsed
            } catch (e: Exception) { /* fall through to text parsing */ }
        }
        val out = mutableListOf<ChatMsg>()
        var role: String? = null
        val buf = StringBuilder()
        fun flush() {
            val body = buf.toString().trim()
            if (role != null && body.isNotEmpty()) out += ChatMsg(role!!, body)
            buf.setLength(0)
        }
        for (line in text.lines()) {
            val trimmed = line.trim()
            val newRole = when {
                trimmed.equals("## You", true) || trimmed.equals("## User", true) ||
                    trimmed.startsWith("You:", true) ||
                    trimmed.startsWith("User:", true) -> "user"
                trimmed.equals("## Assistant", true) ||
                    trimmed.equals("## AI", true) ||
                    trimmed.startsWith("Assistant:", true) ||
                    trimmed.startsWith("AI:", true) -> "assistant"
                else -> null
            }
            if (newRole != null) {
                flush()
                role = newRole
                val afterColon = if (trimmed.contains(':') &&
                    !trimmed.startsWith("##")
                ) trimmed.substringAfter(':').trim() else ""
                if (afterColon.isNotEmpty()) buf.append(afterColon).append('\n')
            } else if (role != null) {
                if (!trimmed.startsWith("<details>") &&
                    !trimmed.startsWith("</details>")
                ) {
                    buf.append(line).append('\n')
                }
            }
        }
        flush()
        if (out.isNotEmpty()) return out
        return listOf(ChatMsg("user", text))
    }
}

// -------------------------------------------------------------- Recent files

data class RecentFile(
    val name: String,
    val documentId: String,
    val uri: String,
    val openedAt: Long
)

object RecentStore {
    private const val PREFS = "aprax_recents"
    private const val MAX = 15

    fun load(context: Context): List<RecentFile> = try {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("recents", null) ?: return emptyList()
        val arr = JSONArray(raw)
        val out = mutableListOf<RecentFile>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out += RecentFile(
                name = o.optString("name", ""),
                documentId = o.optString("documentId", ""),
                uri = o.optString("uri", ""),
                openedAt = o.optLong("openedAt", 0L)
            )
        }
        out.filter { it.name.isNotBlank() && it.uri.isNotBlank() }
    } catch (e: Exception) {
        emptyList()
    }

    fun save(context: Context, recents: List<RecentFile>) {
        try {
            val arr = JSONArray()
            for (r in recents.take(MAX)) {
                arr.put(
                    JSONObject()
                        .put("name", r.name)
                        .put("documentId", r.documentId)
                        .put("uri", r.uri)
                        .put("openedAt", r.openedAt)
                )
            }
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("recents", arr.toString())
                .apply()
        } catch (e: Exception) { /* ignore */ }
    }

    fun record(context: Context, node: DocNode): List<RecentFile> {
        val entry = RecentFile(
            node.name, node.documentId, node.uri.toString(),
            System.currentTimeMillis()
        )
        val updated = (listOf(entry) + load(context)
            .filter { it.documentId != node.documentId }).take(MAX)
        save(context, updated)
        return updated
    }
}

// ------------------------------------------------------------------- Sharing

fun shareText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share $title"))
}

fun shareUri(context: Context, node: DocNode) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = node.mimeType.ifBlank { "*/*" }
        putExtra(Intent.EXTRA_STREAM, node.uri)
        putExtra(Intent.EXTRA_SUBJECT, node.name)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share ${node.name}"))
}

// ------------------------------------------------------- Files-pane dialogs

@Composable
fun SearchInFolderDialog(
    rootUri: Uri,
    rootDocId: String,
    onOpenFile: (DocNode) -> Unit,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberAppScope()
    val colors = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    var searchContent by remember { mutableStateOf(true) }
    var searching by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<SearchHit>>(emptyList()) }
    var searched by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    val cancelledFlag = remember { java.util.concurrent.atomic.AtomicBoolean(false) }

    fun runSearch() {
        val q = query.trim()
        if (q.isEmpty() || searching) return
        searching = true
        searched = true
        cancelledFlag.set(false)
        results = emptyList()
        job = scope.launch {
            try {
                val hits = withContext(Dispatchers.IO) {
                    searchInFolder(
                        context.contentResolver, rootUri, rootDocId, q,
                        searchContent,
                        isCancelled = { cancelledFlag.get() }
                    )
                }
                results = hits
            } catch (e: Exception) {
                results = emptyList()
            } finally {
                searching = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = { cancelledFlag.set(true); job?.cancel(); onDismiss() },
        shape = RoundedCornerShape(24.dp),
        title = { Text("Search in folder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    label = { Text("File name or text") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { runSearch() })
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Search inside text files too",
                        fontSize = 13.sp, modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = searchContent,
                        onCheckedChange = { searchContent = it }
                    )
                }
                if (searching) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Searching (up to 2,000 files)…",
                            fontSize = 13.sp, color = Muted,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { cancelledFlag.set(true); job?.cancel(); searching = false }) {
                            Text("Cancel")
                        }
                    }
                } else if (searched) {
                    Text(
                        if (results.isEmpty()) "No matches found."
                        else "${results.size} match(es). Tap a file to open it.",
                        fontSize = 13.sp, color = Muted
                    )
                }
                if (results.isNotEmpty()) {
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)) {
                        items(results, key = { it.node.documentId + it.path }) { hit ->
                            Column(
                                modifier = Modifier.fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Surface2.copy(alpha = 0.45f)
                                    )
                                    .clickable {
                                        if (!hit.node.isDirectory) {
                                            cancelledFlag.set(true)
                                            job?.cancel()
                                            onOpenFile(hit.node)
                                            onDismiss()
                                        }
                                    }
                                    .padding(vertical = 10.dp, horizontal = 12.dp)
                            ) {
                                Text(
                                    hit.node.name, fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    hit.path, fontSize = 11.sp,
                                    color = Muted,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                if (hit.snippet.isNotBlank()) {
                                    Text(
                                        hit.snippet, fontSize = 12.sp,
                                        color = Muted,
                                        maxLines = 2, overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            HorizontalDivider(color = Surface2)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { runSearch() }, enabled = query.isNotBlank() && !searching) {
                Icon(Icons.Filled.Search, contentDescription = null,
                    modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("Search")
            }
        },
        dismissButton = {
            TextButton(onClick = { cancelledFlag.set(true); job?.cancel(); onDismiss() }) { Text("Close") }
        }
    )
}

@Composable
fun SortDialog(
    current: FileSort,
    onPick: (FileSort) -> Unit,
    onDismiss: () -> Unit
) {
    var mode by remember { mutableStateOf(current.mode) }
    var ascending by remember { mutableStateOf(current.ascending) }
    var foldersFirst by remember { mutableStateOf(current.foldersFirst) }
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Sort files") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(
                    "name" to "Name", "size" to "Size",
                    "date" to "Date modified", "type" to "Type"
                ).forEach { (id, label) ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (mode == id) Teal.copy(alpha = 0.14f)
                                else Surface1
                            )
                            .clickable { mode = id }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            label, fontSize = 14.sp,
                            fontWeight = if (mode == id) FontWeight.Bold
                            else FontWeight.Normal,
                            color = if (mode == id) Teal
                            else TextMain,
                            modifier = Modifier.weight(1f)
                        )
                        if (mode == id) {
                            Text(
                                if (ascending) "A to Z / small to large"
                                else "Z to A / large to small",
                                fontSize = 11.sp, color = Muted
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Ascending order", fontSize = 13.sp,
                        modifier = Modifier.weight(1f))
                    Switch(checked = ascending, onCheckedChange = { ascending = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Folders first", fontSize = 13.sp,
                        modifier = Modifier.weight(1f))
                    Switch(
                        checked = foldersFirst,
                        onCheckedChange = { foldersFirst = it }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onPick(FileSort(mode, ascending, foldersFirst))
                onDismiss()
            }) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun NewProjectDialog(
    onCreate: (ProjectTemplate, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf(ProjectTemplates.first()) }
    var name by remember { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("New project") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Project folder name") },
                    placeholder = { Text("my-project") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                ProjectTemplates.forEach { template ->
                    val isSelected = template.id == selected.id
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (isSelected) Teal.copy(alpha = 0.14f)
                                else Surface2.copy(alpha = 0.5f)
                            )
                            .border(
                                1.dp,
                                if (isSelected) Teal else CardBorder,
                                RoundedCornerShape(18.dp)
                            )
                            .clickable { selected = template }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            template.name, fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Teal
                            else TextMain
                        )
                        Text(
                            template.description, fontSize = 12.sp,
                            color = Muted
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() &&
                    !name.contains('/') && !name.contains('\\'),
                onClick = { onCreate(selected, name.trim()); onDismiss() }
            ) { Text("Create project") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ChatHistoryDialog(
    sessions: List<ChatSession>,
    onLoad: (ChatSession) -> Unit,
    onDelete: (ChatSession) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val format = remember { SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Session history") },
        text = {
            if (sessions.isEmpty()) {
                Text(
                    "No saved sessions yet. Tap \"New session\" to archive " +
                        "the current conversation here.",
                    color = Muted, fontSize = 13.sp
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                    items(sessions, key = { it.id }) { session ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Surface2.copy(alpha = 0.45f)
                                )
                                .clickable { onLoad(session); onDismiss() }
                                .padding(vertical = 10.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.History, contentDescription = null,
                                tint = Teal, modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    session.title, fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    format.format(Date(session.createdAt)) +
                                        "  •  ${session.messages.size} messages",
                                    fontSize = 11.sp,
                                    color = Muted
                                )
                            }
                            IconButton(onClick = { onDelete(session) }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Delete session",
                                    tint = Muted,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = Surface2)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

// ------------------------------------------------------------------ Browser

private fun normalizeBrowserInput(raw: String): String {
    val input = raw.trim()
    if (input.isEmpty()) return "about:blank"
    if (input.startsWith("http://") || input.startsWith("https://") ||
        input.startsWith("about:")
    ) return input
    val looksLikeHost = !input.contains(' ') &&
        (input.contains('.') || input.startsWith("localhost"))
    return if (looksLikeHost) {
        if (input.startsWith("localhost") || input.startsWith("127."))
            "http://$input" else "https://$input"
    } else {
        "https://duckduckgo.com/?q=" + URLEncoder.encode(input, "UTF-8")
    }
}

/**
 * In-app browser: address/search bar, back/forward/reload/stop, page
 * title, loading progress and an optional desktop user-agent. JavaScript
 * and DOM storage are on; the WebView is destroyed when leaving the tab.
 */
@Composable
fun BrowserPane() {
    // Palette getters (not MaterialTheme.colorScheme): the scheme snapshot
    // could lag theme changes and rendered the empty state black on cream.
    val bgC = Bg; val surfC = Surface1; val surf2C = Surface2
    val borderC = CardBorder; val accentC = Teal; val textC = TextMain
    val mutedC = Muted
    var address by remember { mutableStateOf("") }
    var pageTitle by remember { mutableStateOf("") }
    var progress by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var canBack by remember { mutableStateOf(false) }
    var canForward by remember { mutableStateOf(false) }
    var desktopMode by remember { mutableStateOf(false) }
    var started by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var webView by remember { mutableStateOf<WebView?>(null) }

    fun syncNav(view: WebView?) {
        canBack = view?.canGoBack() == true
        canForward = view?.canGoForward() == true
    }

    BackHandler(enabled = canBack) { webView?.goBack() }

    DisposableEffect(Unit) {
        onDispose {
            webView?.stopLoading()
            webView?.destroy()
            webView = null
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(bgC).imePadding()) {
        // Pill address bar (site icon + host + reload inside one capsule),
        // with navigation moved to a bottom toolbar — minimal chrome so
        // the page itself gets the space.
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(50))
                .background(surfC)
                .border(1.dp, borderC,
                    RoundedCornerShape(50))
                .padding(start = 6.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape)
                    .background(accentC.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (address.startsWith("https://")) Icons.Filled.Lock
                    else Icons.Filled.Public,
                    contentDescription = null, tint = accentC,
                    modifier = Modifier.size(18.dp)
                )
            }
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                placeholder = { Text("Search or type a URL", color = mutedC) },
                textStyle = androidx.compose.ui.text.TextStyle(color = textC, fontSize = 15.sp),
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                    unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                    focusedContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                    unfocusedContainerColor = androidx.compose.ui.graphics.Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = {
                    started = true
                    webView?.loadUrl(normalizeBrowserInput(address))
                })
            )
            IconButton(
                onClick = {
                    if (loading) webView?.stopLoading()
                    else if (started) webView?.reload()
                    else {
                        started = true
                        webView?.loadUrl(normalizeBrowserInput(address))
                    }
                }
            ) {
                Icon(
                    if (loading) Icons.Filled.Stop else Icons.Filled.Refresh,
                    contentDescription = if (loading) "Stop loading" else "Reload",
                    tint = textC
                )
            }
        }
        if (loading) {
            LinearProgressIndicator(
                progress = { (progress.coerceIn(0, 100)) / 100f },
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = accentC,
                trackColor = surf2C
            )
        }
        if (pageTitle.isNotBlank()) {
            Text(
                pageTitle, fontSize = 12.sp, color = mutedC,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 2.dp)
            )
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val url = request?.url?.toString() ?: return false
                                return if (url.startsWith("http://") ||
                                    url.startsWith("https://") ||
                                    url.startsWith("about:")
                                ) {
                                    false
                                } else {
                                    // Hand tel:/mailto:/intent: links to the system.
                                    try {
                                        ctx.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                        )
                                    } catch (e: Exception) { /* no handler */ }
                                    true
                                }
                            }

                            override fun onPageStarted(
                                view: WebView?, url: String?,
                                favicon: android.graphics.Bitmap?
                            ) {
                                loading = true
                                if (url != null && url != "about:blank") address = url
                                syncNav(view)
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                loading = false
                                progress = 100
                                if (url != null && url != "about:blank") address = url
                                pageTitle = view?.title ?: pageTitle
                                syncNav(view)
                            }

                            override fun doUpdateVisitedHistory(
                                view: WebView?, url: String?, isReload: Boolean
                            ) {
                                syncNav(view)
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(
                                view: WebView?, newProgress: Int
                            ) {
                                progress = newProgress
                                loading = newProgress < 100
                            }

                            override fun onReceivedTitle(
                                view: WebView?, title: String?
                            ) {
                                if (!title.isNullOrBlank()) pageTitle = title
                            }
                        }
                        webView = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            if (!started) {
                Column(
                    modifier = Modifier.fillMaxSize().background(bgC).padding(28.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(84.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(accentC.copy(alpha = 0.14f))
                            .border(
                                1.dp, accentC.copy(alpha = 0.35f),
                                RoundedCornerShape(28.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Public, contentDescription = null,
                            tint = accentC, modifier = Modifier.size(42.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Browse docs while you code",
                        fontSize = 19.sp, fontWeight = FontWeight.Bold,
                        color = textC
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Type a URL or a search above — for example " +
                            "developer.mozilla.org or \"kotlin coroutines guide\".",
                        fontSize = 14.sp, color = mutedC
                    )
                    Spacer(Modifier.height(22.dp))
                    Text(
                        "QUICK LINKS", fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = mutedC
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            "developer.mozilla.org", "kotlinlang.org",
                            "docs.python.org", "github.com"
                        ).forEach { site ->
                            Column(
                                modifier = Modifier.width(156.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(surfC)
                                    .border(1.dp, borderC,
                                        RoundedCornerShape(20.dp))
                                    .clickable {
                                        address = site
                                        started = true
                                        webView?.loadUrl(normalizeBrowserInput(site))
                                    }
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Public, contentDescription = null,
                                    tint = accentC,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(site, fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textC, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                                Text("Open docs", fontSize = 11.sp,
                                    color = mutedC)
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = borderC.copy(alpha = 0.6f))
        Row(
            modifier = Modifier.fillMaxWidth()
                .background(surfC)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { webView?.goBack() }, enabled = canBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (canBack) textC
                    else mutedC.copy(alpha = 0.35f)
                )
            }
            IconButton(onClick = { webView?.goForward() }, enabled = canForward) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Forward",
                    tint = if (canForward) textC
                    else mutedC.copy(alpha = 0.35f)
                )
            }
            IconButton(onClick = {
                started = false
                address = ""
                pageTitle = ""
                webView?.loadUrl("about:blank")
            }) {
                Icon(Icons.Filled.Home, contentDescription = "Browser home",
                    tint = textC)
            }
            Box(
                modifier = Modifier.size(30.dp)
                    .border(2.dp, textC, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("1", fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    color = textC)
            }
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Browser menu",
                        tint = textC)
                }
                DropdownMenu(expanded = showMenu,
                    onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = {
                            Text(if (desktopMode) "Desktop site: on"
                                else "Desktop site: off")
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Laptop, contentDescription = null)
                        },
                        onClick = {
                            showMenu = false
                            desktopMode = !desktopMode
                            webView?.let { view ->
                                view.settings.userAgentString = if (desktopMode) {
                                    "Mozilla/5.0 (X11; Linux x86_64) " +
                                        "AppleWebKit/537.36 (KHTML, like Gecko) " +
                                        "Chrome/126.0 Safari/537.36"
                                } else {
                                    null
                                }
                                if (started) view.reload()
                            }
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Reload") },
                        leadingIcon = {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                        },
                        onClick = {
                            showMenu = false
                            if (started) webView?.reload()
                        }
                    )
                }
            }
        }

    }
}
