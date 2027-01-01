package cyou.shanto.apraxcode

import android.webkit.CookieManager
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ------------------------------------------------------------- DevTools
// Browser DevTools usable by BOTH the user (panel UI below) and the AI
// agent (devtools_* tools in BrowserAgent.execute, dispatched here).
// Console/network logs collect continuously (bounded) even while the
// panel is closed. Anything returned to the MODEL is secret-redacted.

enum class DevTab(val label: String) {
    Console("Console"), Elements("Elements"), Network("Network"),
    Storage("Storage"), Source("Source")
}

data class ConsoleEntry(
    val level: String, val message: String,
    val source: String = "", val line: Int = 0,
    val time: Long = System.currentTimeMillis()
)

data class NetworkEntry(
    val url: String, val method: String, val type: String,
    val time: Long = System.currentTimeMillis(),
    val mainFrame: Boolean = false
)

class DevToolsState {
    var open by mutableStateOf(false)
    var tab by mutableStateOf(DevTab.Console)
    var expanded by mutableStateOf(false)
    val console = mutableStateListOf<ConsoleEntry>()
    val network = mutableStateListOf<NetworkEntry>()

    fun openTab(t: DevTab) { tab = t; open = true }

    fun addConsole(entry: ConsoleEntry) {
        console.add(entry)
        while (console.size > 500) console.removeAt(0)
    }

    fun addNetwork(entry: NetworkEntry) {
        network.add(entry)
        while (network.size > 400) network.removeAt(0)
    }
}

fun guessResourceType(url: String): String {
    val path = url.substringBefore('?').substringBefore('#').lowercase()
    return when {
        path.endsWith(".js") || path.endsWith(".mjs") -> "JS"
        path.endsWith(".css") -> "CSS"
        path.endsWith(".png") || path.endsWith(".jpg") ||
            path.endsWith(".jpeg") || path.endsWith(".gif") ||
            path.endsWith(".webp") || path.endsWith(".svg") ||
            path.endsWith(".ico") || path.endsWith(".avif") -> "Img"
        path.endsWith(".woff") || path.endsWith(".woff2") ||
            path.endsWith(".ttf") || path.endsWith(".otf") -> "Font"
        path.endsWith(".json") -> "XHR"
        path.endsWith(".html") || path.endsWith(".htm") ||
            path.endsWith("/") -> "Doc"
        path.contains("/api/") -> "XHR"
        else -> "Other"
    }
}

/** Redact secret-looking values before anything reaches the model. */
fun redactSecrets(text: String): String {
    var out = text
    out = out.replace(
        Regex("(?i)(authorization\\s*[:=]\\s*)(bearer\\s+)?[^\\s\"',;]+"),
        "$1[redacted]")
    out = out.replace(
        Regex("(?i)\\b(password|passwd|api[_-]?key|access[_-]?token|" +
            "refresh[_-]?token|session[_-]?token|auth[_-]?token|secret|" +
            "cookie)\\b(\\s*[:=]\\s*)(\"[^\"]*\"|'[^']*'|[^\\s\"',;\\]}]+)"),
        "$1$2[redacted]")
    out = out.replace(Regex("\\bsk-[A-Za-z0-9_-]{12,}\\b"), "[redacted]")
    out = out.replace(
        Regex("\\beyJ[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}" +
            "(\\.[A-Za-z0-9_-]{6,})?\\b"), "[redacted-jwt]")
    out = out.replace(
        Regex("(?i)([?&](?:token|key|password|secret|auth)=)[^&\\s\"']+"),
        "$1[redacted]")
    return out
}

fun isSecretKeyName(name: String): Boolean =
    Regex("(?i)pass|token|secret|api[_-]?key|auth|session|cookie|jwt")
        .containsMatchIn(name)

// JS injected on every page load: forward uncaught errors/rejections to
// the native console capture (console.* itself is captured natively via
// WebChromeClient.onConsoleMessage, so no double-logging).
const val DEVTOOLS_HOOK_JS = """
(function(){
  try {
    if (window.__apraxDevTools) return;
    window.__apraxDevTools = true;
    window.addEventListener('error', function(e){
      try { console.error('[uncaught] ' + (e.message||'error') +
        (e.filename ? ' @ ' + e.filename + ':' + e.lineno : '')); }
      catch(_){}
    });
    window.addEventListener('unhandledrejection', function(e){
      try {
        var r = e.reason;
        console.error('[unhandledrejection] ' +
          (r && r.message ? r.message : String(r)));
      } catch(_){}
    });
  } catch(_){}
})()
"""

private const val JS_STRINGIFY = """
function __apraxStr(v){
  try {
    if (v === undefined) return 'undefined';
    if (v === null) return 'null';
    if (typeof v === 'string') return v;
    if (typeof v === 'function') return v.toString().slice(0,500);
    if (v instanceof Error) return v.name + ': ' + v.message;
    var seen = [];
    var s = JSON.stringify(v, function(k, val){
      if (typeof val === 'object' && val !== null) {
        if (seen.indexOf(val) >= 0) return '[circular]';
        seen.push(val);
      }
      if (typeof val === 'function') return '[function]';
      return val;
    }, 2);
    return s === undefined ? String(v) : s;
  } catch(e) { try { return String(v); } catch(_){ return '[unprintable]'; } }
}
"""

// -------------------------------------------------------- AI devtools

/** Execute one devtools_* AI tool. Returns model text + chat note. */
suspend fun BrowserController.devToolsExecute(
    name: String, args: JSONObject
): Pair<String, AgentNote?> {
    if (!started || address.isBlank()) {
        if (name != "devtools_console" && name != "devtools_network") {
            return "Error: no page is open yet. Use browser_open first." to null
        }
    }
    return when (name) {
        "devtools_console" -> {
            val level = args.optString("level", "").lowercase()
            val entries = devTools.console.filter {
                level.isBlank() || it.level.lowercase() == level ||
                    (level == "error" && it.level.lowercase() in
                        setOf("error", "assert"))
            }.takeLast(50)
            val errors = devTools.console.count {
                it.level.lowercase() in setOf("error", "assert")
            }
            val body = if (entries.isEmpty()) {
                "Console is empty (no messages captured on this page yet)."
            } else entries.joinToString("\n") { e ->
                "[${e.level}] ${e.message.take(600)}" +
                    if (e.source.isNotBlank())
                        " (${e.source}:${e.line})" else ""
            }
            redactSecrets("Page: $address\nConsole messages " +
                "(${entries.size} shown, $errors error(s) total):\n" +
                body).take(8000) to
                AgentNote("Checked console: $errors error(s)")
        }
        "devtools_evaluate" -> {
            val js = args.optString("js", args.optString("code", ""))
            if (js.isBlank()) {
                return "Error: devtools_evaluate needs 'js'." to null
            }
            val script = "(function(){" + JS_STRINGIFY +
                "try{ var __r = eval(" + JSONObject.quote(js) + ");" +
                " return JSON.stringify({ok:true," +
                " result:__apraxStr(__r).slice(0,6000)}); }" +
                "catch(e){ return JSON.stringify({ok:false," +
                " result:(e&&e.name?e.name+': ':'')+" +
                "(e&&e.message?e.message:String(e))}); } })()"
            val raw = evalJsInternal(script)
            val obj = try { JSONObject(raw) } catch (e: Exception) {
                JSONObject()
            }
            val ok = obj.optBoolean("ok")
            val result = obj.optString("result", raw).take(6000)
            devTools.addConsole(ConsoleEntry(
                if (ok) "result" else "error",
                "> " + js.take(200) + "\n" + result.take(1000)))
            redactSecrets(
                (if (ok) "Result: " else "JS error: ") + result
            ).take(8000) to AgentNote("Evaluated JS in page")
        }
        "devtools_inspect" -> {
            val selector = args.optString("selector", "")
            val text = args.optString("text", "")
            if (selector.isBlank() && text.isBlank()) {
                return "Error: devtools_inspect needs 'selector' or 'text'." to null
            }
            val script = """
                (function(){
                  var sel = ${JSONObject.quote(selector)};
                  var txt = ${JSONObject.quote(text)}.toLowerCase();
                  var el = null;
                  if (sel) { try { el = document.querySelector(sel); } catch(e){} }
                  if (!el && txt) {
                    var all = document.querySelectorAll('body *');
                    for (var i=0;i<all.length;i++){
                      var t = ((all[i].innerText||'')
                        .replace(/\s+/g,' ').trim()).toLowerCase();
                      if (t && t.indexOf(txt) >= 0 &&
                          all[i].children.length <= 3) { el = all[i]; break; }
                    }
                  }
                  if (!el) return JSON.stringify({ok:false});
                  try {
                    el.scrollIntoView({block:'center'});
                    var old = el.style.outline;
                    el.style.outline = '3px solid #e0653a';
                    setTimeout(function(){ el.style.outline = old; }, 2500);
                  } catch(e){}
                  var cs = getComputedStyle(el);
                  var r = el.getBoundingClientRect();
                  var styles = {};
                  ['display','position','color','background-color',
                   'font-size','font-family','font-weight','width',
                   'height','margin','padding','border-radius',
                   'visibility','opacity','z-index'].forEach(function(p){
                     styles[p] = cs.getPropertyValue(p);
                   });
                  return JSON.stringify({ok:true,
                    tag: el.tagName.toLowerCase(),
                    html: (el.outerHTML||'').slice(0,4000),
                    styles: styles,
                    rect: {x:Math.round(r.x), y:Math.round(r.y),
                      width:Math.round(r.width),
                      height:Math.round(r.height)}});
                })()
            """.trimIndent()
            val raw = evalJsInternal(script)
            val obj = try { JSONObject(raw) } catch (e: Exception) {
                JSONObject()
            }
            if (!obj.optBoolean("ok")) {
                return ("Error: no element matching " +
                    "'${selector.ifBlank { text }}' on this page.") to null
            }
            val tag = obj.optString("tag", "element")
            redactSecrets(buildString {
                append("Element <$tag> on $address\n")
                append("Rect: ").append(obj.optJSONObject("rect")).append('\n')
                append("Computed styles: ")
                    .append(obj.optJSONObject("styles")).append('\n')
                append("HTML:\n").append(obj.optString("html"))
            }).take(8000) to AgentNote("Inspected <$tag> element")
        }
        "devtools_network" -> {
            val filter = args.optString("filter", "").lowercase()
            val perf = fetchPerformanceEntries()
            val entries = devTools.network.filter {
                filter.isBlank() || it.type.lowercase() == filter ||
                    it.url.lowercase().contains(filter)
            }.takeLast(60)
            val body = if (entries.isEmpty()) {
                "No network requests captured yet."
            } else entries.joinToString("\n") { e ->
                "${e.method} [${e.type}] ${e.url.take(220)}"
            }
            redactSecrets("Network requests (${entries.size} shown):\n" +
                body + if (perf.isNotBlank())
                    "\n--- Resource timing ---\n$perf" else ""
            ).take(8000) to
                AgentNote("Checked network: ${entries.size} requests")
        }
        "devtools_storage" -> {
            val script = """
                (function(){
                  function keysOf(store){
                    var out = [];
                    try {
                      for (var i=0;i<store.length && out.length<100;i++)
                        out.push(store.key(i));
                    } catch(e){}
                    return out;
                  }
                  return JSON.stringify({
                    local: keysOf(window.localStorage),
                    session: keysOf(window.sessionStorage)});
                })()
            """.trimIndent()
            val raw = evalJsInternal(script)
            val obj = try { JSONObject(raw) } catch (e: Exception) {
                JSONObject()
            }
            fun keys(name: String): List<String> {
                val arr = obj.optJSONArray(name) ?: return emptyList()
                return (0 until arr.length()).map { arr.optString(it) }
            }
            val cookieNames = try {
                CookieManager.getInstance().getCookie(address)
                    ?.split(';')?.map { it.substringBefore('=').trim() }
                    ?.filter { it.isNotEmpty() } ?: emptyList()
            } catch (e: Exception) { emptyList() }
            // KEYS ONLY — values never reach the model.
            ("Storage keys on $address (values withheld):\n" +
                "localStorage: ${keys("local").joinToString(", ")
                    .ifBlank { "(empty)" }}\n" +
                "sessionStorage: ${keys("session").joinToString(", ")
                    .ifBlank { "(empty)" }}\n" +
                "Cookies: ${cookieNames.joinToString(", ")
                    .ifBlank { "(none)" }}").take(4000) to
                AgentNote("Checked storage keys")
        }
        else -> "Error: unknown devtools tool $name" to null
    }
}

suspend fun BrowserController.fetchPerformanceEntries(): String {
    if (!started) return ""
    val script = """
        (function(){
          try {
            var es = performance.getEntriesByType('resource');
            var out = [];
            for (var i=Math.max(0,es.length-40);i<es.length;i++){
              var e = es[i];
              out.push(e.initiatorType + ' ' +
                Math.round(e.duration) + 'ms ' +
                (e.transferSize||0) + 'B ' + e.name.slice(0,200));
            }
            return out.join('\n');
          } catch(e){ return ''; }
        })()
    """.trimIndent()
    return evalJsInternal(script).take(4000)
}

// ---------------------------------------------------------- panel UI

private fun devTime(ms: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(ms))

private fun levelColor(level: String): Color = when (level.lowercase()) {
    "error", "assert" -> Color(0xFFDC2626)
    "warn", "warning" -> Color(0xFFD97706)
    "result" -> Color(0xFF0F766E)
    "debug" -> Color(0xFF7C3AED)
    else -> Color(0xFF64748B)
}

@Composable
fun DevToolsPanel(controller: BrowserController) {
    val state = controller.devTools
    val scope = rememberAppScope()
    val clipboard = LocalClipboardManager.current
    Column(
        modifier = Modifier.fillMaxSize()
            .background(Surface1)
            .border(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.BugReport, contentDescription = null,
                tint = Teal, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                "DevTools", fontSize = 14.sp,
                fontWeight = FontWeight.Bold, color = TextMain)
            Spacer(Modifier.width(8.dp))
            Row(
                modifier = Modifier.weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DevTab.values().forEach { t ->
                    val selected = state.tab == t
                    val badge = when (t) {
                        DevTab.Console -> state.console.count {
                            it.level.lowercase() in
                                setOf("error", "assert")
                        }
                        DevTab.Network -> state.network.size
                        else -> 0
                    }
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(50))
                            .background(
                                if (selected) Teal.copy(alpha = 0.18f)
                                else Surface2)
                            .clickable { state.tab = t }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            t.label + if (badge > 0) " ($badge)" else "",
                            fontSize = 12.sp,
                            fontWeight = if (selected)
                                FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) Teal else Muted)
                    }
                }
            }
            IconButton(
                onClick = { state.expanded = !state.expanded },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    if (state.expanded) Icons.Filled.KeyboardArrowDown
                    else Icons.Filled.KeyboardArrowUp,
                    contentDescription = "Expand DevTools",
                    tint = Muted, modifier = Modifier.size(20.dp))
            }
            IconButton(
                onClick = { state.open = false },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    Icons.Filled.Close, contentDescription = "Close DevTools",
                    tint = Muted, modifier = Modifier.size(20.dp))
            }
        }
        HorizontalDivider(color = CardBorder.copy(alpha = 0.6f))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (state.tab) {
                DevTab.Console -> DevConsoleTab(controller)
                DevTab.Elements -> DevElementsTab(controller)
                DevTab.Network -> DevNetworkTab(controller)
                DevTab.Storage -> DevStorageTab(controller)
                DevTab.Source -> DevSourceTab(controller)
            }
        }
    }
}

@Composable
private fun DevEmpty(text: String) {
    Box(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, fontSize = 13.sp, color = Muted) }
}

@Composable
private fun DevConsoleTab(controller: BrowserController) {
    val state = controller.devTools
    val scope = rememberAppScope()
    val clipboard = LocalClipboardManager.current
    var filter by remember { mutableStateOf("All") }
    var input by remember { mutableStateOf("") }
    val history = remember { mutableStateListOf<String>() }
    var historyIdx by remember { mutableStateOf(-1) }
    val listState = rememberLazyListState()
    val entries = state.console.filter {
        filter == "All" || it.level.equals(filter, ignoreCase = true) ||
            (filter == "Error" && it.level.lowercase() in
                setOf("error", "assert"))
    }
    LaunchedEffect(entries.size) {
        if (entries.isNotEmpty()) {
            listState.animateScrollToItem(entries.lastIndex)
        }
    }
    fun runRepl() {
        val code = input.trim()
        if (code.isEmpty()) return
        history.add(0, code)
        historyIdx = -1
        input = ""
        state.addConsole(ConsoleEntry("input", "> $code"))
        scope.launch {
            val script = "(function(){" + JS_STRINGIFY +
                "try{ var __r = eval(" + JSONObject.quote(code) + ");" +
                " return JSON.stringify({ok:true," +
                " result:__apraxStr(__r).slice(0,4000)}); }" +
                "catch(e){ return JSON.stringify({ok:false," +
                " result:(e&&e.name?e.name+': ':'')+" +
                "(e&&e.message?e.message:String(e))}); } })()"
            val raw = controller.evalJsInternal(script)
            val obj = try { JSONObject(raw) } catch (e: Exception) {
                JSONObject()
            }
            state.addConsole(ConsoleEntry(
                if (obj.optBoolean("ok")) "result" else "error",
                obj.optString("result", raw.ifBlank { "undefined" })))
        }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("All", "Error", "Warn", "Log", "Debug").forEach { f ->
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(50))
                        .background(
                            if (filter == f) Teal.copy(alpha = 0.18f)
                            else Surface2)
                        .clickable { filter = f }
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(f, fontSize = 11.sp,
                        color = if (filter == f) Teal else Muted)
                }
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { state.console.clear() }) {
                Text("Clear", fontSize = 12.sp)
            }
        }
        if (entries.isEmpty()) {
            Box(Modifier.weight(1f)) {
                DevEmpty(
                    if (controller.started)
                        "No console messages yet. Page logs, warnings " +
                            "and errors will appear here."
                    else "Open a page first, then check its console.")
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(entries) { e ->
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .clickable {
                                clipboard.setText(
                                    AnnotatedString(e.message))
                            }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Row {
                            Text(
                                e.level.uppercase(), fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = levelColor(e.level))
                            Spacer(Modifier.width(8.dp))
                            Text(devTime(e.time), fontSize = 10.sp,
                                color = Muted)
                            if (e.source.isNotBlank()) {
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "${e.source.substringAfterLast('/')}" +
                                        ":${e.line}",
                                    fontSize = 10.sp, color = Muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Text(
                            e.message, fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextMain)
                    }
                    HorizontalDivider(color = CardBorder.copy(alpha = 0.4f))
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(">", fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold, color = Teal)
            Spacer(Modifier.width(6.dp))
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                placeholder = {
                    Text("JavaScript… e.g. document.title",
                        fontSize = 12.sp, color = Muted)
                },
                textStyle = TextStyle(
                    color = TextMain, fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace),
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Teal,
                    unfocusedBorderColor = CardBorder,
                    focusedContainerColor = Surface2,
                    unfocusedContainerColor = Surface2),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { runRepl() })
            )
            IconButton(
                onClick = {
                    if (history.isNotEmpty()) {
                        historyIdx = (historyIdx + 1)
                            .coerceAtMost(history.lastIndex)
                        input = history[historyIdx]
                    }
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(Icons.Filled.KeyboardArrowUp,
                    contentDescription = "Previous command",
                    tint = Muted, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { runRepl() },
                modifier = Modifier.size(40.dp)) {
                Icon(Icons.Filled.PlayArrow,
                    contentDescription = "Run", tint = Teal)
            }
        }
    }
}

// ------------------------------------------------------------- Elements

private data class DomNode(
    val tag: String, val id: String, val cls: String,
    val text: String, val path: String,
    val children: List<DomNode>
)

private fun parseDom(obj: JSONObject): DomNode {
    val kids = mutableListOf<DomNode>()
    val arr = obj.optJSONArray("children")
    if (arr != null) {
        for (i in 0 until arr.length()) {
            arr.optJSONObject(i)?.let { kids += parseDom(it) }
        }
    }
    return DomNode(
        obj.optString("tag"), obj.optString("id"),
        obj.optString("cls"), obj.optString("text"),
        obj.optString("path"), kids)
}

private const val DOM_TREE_JS = """
(function(){
  var count = 0;
  function walk(el, path, depth){
    count++;
    var node = {tag: el.tagName ? el.tagName.toLowerCase() : '?',
      id: el.id || '', cls: (typeof el.className === 'string' ?
        el.className : '').slice(0,80),
      text: '', path: path, children: []};
    if (el.children.length === 0) {
      node.text = (el.textContent || '').replace(/\s+/g,' ')
        .trim().slice(0,60);
    }
    if (depth < 7 && count < 500) {
      for (var i=0;i<el.children.length;i++){
        if (count >= 500) break;
        node.children.push(walk(el.children[i],
          path === '' ? String(i) : path + '.' + i, depth + 1));
      }
    }
    return node;
  }
  return JSON.stringify(walk(document.documentElement, '', 0));
})()
"""

@Composable
private fun DevElementsTab(controller: BrowserController) {
    val scope = rememberAppScope()
    val clipboard = LocalClipboardManager.current
    var root by remember { mutableStateOf<DomNode?>(null) }
    var expandedPaths by remember {
        mutableStateOf(setOf("", "0", "1"))
    }
    var selected by remember { mutableStateOf<DomNode?>(null) }
    var detail by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    fun refresh() {
        if (!controller.started) return
        loading = true
        scope.launch {
            val raw = controller.evalJsInternal(DOM_TREE_JS)
            root = try { parseDom(JSONObject(raw)) }
            catch (e: Exception) { null }
            loading = false
        }
    }
    LaunchedEffect(controller.address) { refresh() }

    fun select(node: DomNode) {
        selected = node
        scope.launch {
            val script = """
                (function(){
                  var path = ${JSONObject.quote(node.path)};
                  var el = document.documentElement;
                  if (path) {
                    var parts = path.split('.');
                    for (var i=0;i<parts.length;i++){
                      el = el.children[parseInt(parts[i],10)];
                      if (!el) return JSON.stringify({ok:false});
                    }
                  }
                  try {
                    el.scrollIntoView({block:'center'});
                    var old = el.style.outline;
                    el.style.outline = '3px solid #e0653a';
                    setTimeout(function(){ el.style.outline = old; }, 2500);
                  } catch(e){}
                  var cs = getComputedStyle(el);
                  var r = el.getBoundingClientRect();
                  return JSON.stringify({ok:true,
                    html:(el.outerHTML||'').slice(0,3000),
                    styles:{display:cs.display, position:cs.position,
                      color:cs.color,
                      background:cs.backgroundColor,
                      font:cs.fontSize+' '+cs.fontFamily,
                      rect:Math.round(r.width)+'x'+Math.round(r.height)+
                        ' @ '+Math.round(r.x)+','+Math.round(r.y)}});
                })()
            """.trimIndent()
            val raw = controller.evalJsInternal(script)
            val obj = try { JSONObject(raw) } catch (e: Exception) {
                JSONObject()
            }
            detail = if (obj.optBoolean("ok")) {
                val st = obj.optJSONObject("styles")
                buildString {
                    if (st != null) {
                        val keys = st.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            append(k).append(": ")
                                .append(st.optString(k)).append('\n')
                        }
                    }
                    append('\n').append(obj.optString("html"))
                }
            } else "Element no longer on page. Refresh the tree."
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = search, onValueChange = { search = it },
                placeholder = {
                    Text("Search tag / #id / .class",
                        fontSize = 12.sp, color = Muted)
                },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null,
                        tint = Muted, modifier = Modifier.size(18.dp))
                },
                textStyle = TextStyle(color = TextMain, fontSize = 13.sp),
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Teal,
                    unfocusedBorderColor = CardBorder,
                    focusedContainerColor = Surface2,
                    unfocusedContainerColor = Surface2)
            )
            IconButton(onClick = { refresh() }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh DOM",
                    tint = Teal)
            }
        }
        val currentRoot = root
        if (!controller.started) {
            DevEmpty("Open a page first, then inspect its elements.")
        } else if (currentRoot == null) {
            DevEmpty(if (loading) "Reading DOM…" else
                "Could not read DOM. Tap refresh.")
        } else {
            val rows = remember(currentRoot, expandedPaths, search) {
                val out = mutableListOf<Pair<DomNode, Int>>()
                fun matches(n: DomNode): Boolean {
                    val q = search.trim().lowercase()
                    if (q.isEmpty()) return true
                    return n.tag.contains(q) ||
                        ("#" + n.id.lowercase()).contains(q) ||
                        ("." + n.cls.lowercase()).contains(q) ||
                        n.text.lowercase().contains(q)
                }
                fun walk(n: DomNode, depth: Int) {
                    if (search.isNotBlank()) {
                        if (matches(n)) out += n to depth
                        n.children.forEach { walk(it, depth + 1) }
                    } else {
                        out += n to depth
                        if (n.path in expandedPaths) {
                            n.children.forEach { walk(it, depth + 1) }
                        }
                    }
                }
                walk(currentRoot, 0)
                out
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(rows) { (node, depth) ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(
                                if (selected?.path == node.path)
                                    Teal.copy(alpha = 0.14f)
                                else Color.Transparent)
                            .clickable { select(node) }
                            .padding(
                                start = (8 + depth * 14).dp,
                                end = 8.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (node.children.isNotEmpty() &&
                            search.isBlank()) {
                            Icon(
                                if (node.path in expandedPaths)
                                    Icons.Filled.KeyboardArrowDown
                                else Icons.Filled.KeyboardArrowUp,
                                contentDescription = "Expand",
                                tint = Muted,
                                modifier = Modifier.size(16.dp)
                                    .clickable {
                                        expandedPaths =
                                            if (node.path in expandedPaths)
                                                expandedPaths - node.path
                                            else expandedPaths + node.path
                                    })
                        } else {
                            Spacer(Modifier.width(16.dp))
                        }
                        Text(
                            buildString {
                                append('<').append(node.tag)
                                if (node.id.isNotBlank())
                                    append(" #").append(node.id)
                                if (node.cls.isNotBlank()) append(" .")
                                    .append(node.cls.replace(' ', '.')
                                        .take(40))
                                append('>')
                                if (node.text.isNotBlank())
                                    append("  ").append(node.text)
                            },
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextMain, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            if (detail.isNotBlank()) {
                HorizontalDivider(color = CardBorder.copy(alpha = 0.6f))
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Selected <${selected?.tag ?: ""}>",
                        fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        color = Teal, modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(detail))
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Filled.ContentCopy,
                            contentDescription = "Copy",
                            tint = Muted, modifier = Modifier.size(17.dp))
                    }
                    IconButton(
                        onClick = { detail = ""; selected = null },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Filled.Close,
                            contentDescription = "Close detail",
                            tint = Muted, modifier = Modifier.size(17.dp))
                    }
                }
                Text(
                    detail, fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace, color = TextMain,
                    modifier = Modifier.fillMaxWidth().height(120.dp)
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 4.dp))
            }
        }
    }
}

// -------------------------------------------------------------- Network

@Composable
private fun DevNetworkTab(controller: BrowserController) {
    val state = controller.devTools
    val scope = rememberAppScope()
    var filter by remember { mutableStateOf("All") }
    var selected by remember { mutableStateOf<NetworkEntry?>(null) }
    var timing by remember { mutableStateOf("") }
    val entries = state.network.filter {
        filter == "All" || it.type == filter
    }.reversed()
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("All", "Doc", "JS", "CSS", "Img", "XHR", "Other")
                .forEach { f ->
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(50))
                            .background(
                                if (filter == f) Teal.copy(alpha = 0.18f)
                                else Surface2)
                            .clickable { filter = f }
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(f, fontSize = 11.sp,
                            color = if (filter == f) Teal else Muted)
                    }
                }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = {
                scope.launch {
                    timing = controller.fetchPerformanceEntries()
                }
            }) { Text("Timing", fontSize = 12.sp) }
            TextButton(onClick = {
                state.network.clear(); selected = null; timing = ""
            }) { Text("Clear", fontSize = 12.sp) }
        }
        if (entries.isEmpty() && timing.isBlank()) {
            DevEmpty(
                "No requests captured yet. Reload or open a page — " +
                    "requests are logged as the page loads.")
        } else {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(entries) { e ->
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .clickable {
                                selected = if (selected == e) null else e
                            }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                e.type, fontSize = 10.sp,
                                fontWeight = FontWeight.Bold, color = Teal,
                                modifier = Modifier.width(38.dp))
                            Text(
                                e.method, fontSize = 10.sp, color = Muted,
                                modifier = Modifier.width(42.dp))
                            Text(
                                e.url, fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = TextMain, maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f))
                            Text(devTime(e.time), fontSize = 10.sp,
                                color = Muted)
                        }
                        if (selected == e) {
                            Text(
                                "URL: ${e.url}\nType: ${e.type}" +
                                    (if (e.mainFrame) " (main frame)"
                                    else "") +
                                    "\nNote: status codes are not " +
                                    "visible to WebView interception; " +
                                    "use Timing for duration/size.",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Muted,
                                modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                    HorizontalDivider(color = CardBorder.copy(alpha = 0.4f))
                }
                if (timing.isNotBlank()) {
                    item {
                        Column(Modifier.padding(12.dp)) {
                            Text("Resource timing", fontSize = 12.sp,
                                fontWeight = FontWeight.Bold, color = Teal)
                            Spacer(Modifier.height(4.dp))
                            Text(timing, fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = TextMain)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------- Storage

private data class StorageItem(
    val area: String, val key: String, val value: String
)

@Composable
private fun DevStorageTab(controller: BrowserController) {
    val scope = rememberAppScope()
    val clipboard = LocalClipboardManager.current
    var items by remember { mutableStateOf<List<StorageItem>>(emptyList()) }
    var cookies by remember { mutableStateOf<List<Pair<String, String>>>(
        emptyList()) }
    var expandedKey by remember { mutableStateOf<String?>(null) }
    var refreshTick by remember { mutableStateOf(0) }

    LaunchedEffect(controller.address, refreshTick) {
        if (!controller.started) return@LaunchedEffect
        val script = """
            (function(){
              function dump(store){
                var out = [];
                try {
                  for (var i=0;i<store.length && out.length<100;i++){
                    var k = store.key(i);
                    out.push({k:k, v:String(store.getItem(k)||'')
                      .slice(0,2000)});
                  }
                } catch(e){}
                return out;
              }
              return JSON.stringify({
                local: dump(window.localStorage),
                session: dump(window.sessionStorage)});
            })()
        """.trimIndent()
        val raw = controller.evalJsInternal(script)
        val obj = try { JSONObject(raw) } catch (e: Exception) {
            JSONObject()
        }
        val out = mutableListOf<StorageItem>()
        listOf("local" to "localStorage", "session" to "sessionStorage")
            .forEach { (field, area) ->
                val arr = obj.optJSONArray(field)
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        out += StorageItem(
                            area, o.optString("k"), o.optString("v"))
                    }
                }
            }
        items = out
        cookies = try {
            CookieManager.getInstance().getCookie(controller.address)
                ?.split(';')?.mapNotNull { part ->
                    val kv = part.trim().split('=', limit = 2)
                    if (kv.size == 2 && kv[0].isNotBlank())
                        kv[0] to kv[1] else null
                } ?: emptyList()
        } catch (e: Exception) { emptyList() }
    }

    fun deleteStorage(item: StorageItem) {
        scope.launch {
            val store = if (item.area == "localStorage")
                "localStorage" else "sessionStorage"
            controller.evalJsInternal(
                "try{$store.removeItem(" +
                    JSONObject.quote(item.key) + ")}catch(e){};'ok'")
            refreshTick++
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                controller.address.ifBlank { "No page open" },
                fontSize = 11.sp, color = Muted, maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f))
            IconButton(onClick = { refreshTick++ }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh",
                    tint = Teal, modifier = Modifier.size(19.dp))
            }
        }
        if (!controller.started) {
            DevEmpty("Open a page first, then inspect its storage.")
        } else if (items.isEmpty() && cookies.isEmpty()) {
            DevEmpty("No local/session storage or cookies for this origin.")
        } else {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(items) { item ->
                    val expanded = expandedKey == item.area + item.key
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .clickable {
                                expandedKey = if (expanded) null
                                else item.area + item.key
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.key, fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = TextMain, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                                Text(
                                    item.area + " • " +
                                        if (isSecretKeyName(item.key))
                                            "•••••• (secret-like)"
                                        else item.value.take(80),
                                    fontSize = 11.sp, color = Muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(
                                onClick = {
                                    clipboard.setText(
                                        AnnotatedString(item.value))
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Filled.ContentCopy,
                                    contentDescription = "Copy value",
                                    tint = Muted,
                                    modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { deleteStorage(item) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Filled.Delete,
                                    contentDescription = "Delete key",
                                    tint = Muted,
                                    modifier = Modifier.size(16.dp))
                            }
                        }
                        if (expanded) {
                            Text(item.value, fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = TextMain,
                                modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                    HorizontalDivider(color = CardBorder.copy(alpha = 0.4f))
                }
                if (cookies.isNotEmpty()) {
                    item {
                        Text("Cookies", fontSize = 12.sp,
                            fontWeight = FontWeight.Bold, color = Teal,
                            modifier = Modifier.padding(
                                horizontal = 12.dp, vertical = 8.dp))
                    }
                    items(cookies) { (name, value) ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = TextMain, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                                Text(
                                    if (isSecretKeyName(name))
                                        "•••••• (secret-like)"
                                    else value.take(80),
                                    fontSize = 11.sp, color = Muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(
                                onClick = {
                                    try {
                                        CookieManager.getInstance().setCookie(
                                            controller.address,
                                            "$name=; Max-Age=0; Path=/")
                                        CookieManager.getInstance().flush()
                                    } catch (e: Exception) { }
                                    refreshTick++
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Filled.Delete,
                                    contentDescription = "Delete cookie",
                                    tint = Muted,
                                    modifier = Modifier.size(16.dp))
                            }
                        }
                        HorizontalDivider(
                            color = CardBorder.copy(alpha = 0.4f))
                    }
                }
            }
        }
    }
}

// --------------------------------------------------------------- Source

@Composable
private fun DevSourceTab(controller: BrowserController) {
    val scope = rememberAppScope()
    val clipboard = LocalClipboardManager.current
    var source by remember { mutableStateOf("") }
    var refreshTick by remember { mutableStateOf(0) }
    LaunchedEffect(controller.address, refreshTick) {
        if (!controller.started) return@LaunchedEffect
        source = controller.evalJsInternal(
            "(function(){try{return document.documentElement" +
                ".outerHTML.slice(0,200000);}catch(e){return '';}})()")
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Page source (${source.length} chars)",
                fontSize = 12.sp, fontWeight = FontWeight.Bold,
                color = Teal, modifier = Modifier.weight(1f))
            IconButton(onClick = { refreshTick++ }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Refresh",
                    tint = Teal, modifier = Modifier.size(19.dp))
            }
            IconButton(
                onClick = {
                    clipboard.setText(AnnotatedString(source))
                }
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy",
                    tint = Muted, modifier = Modifier.size(18.dp))
            }
        }
        if (!controller.started) {
            DevEmpty("Open a page first, then view its source.")
        } else if (source.isBlank()) {
            DevEmpty("Loading source…")
        } else {
            Text(
                highlightedCode(source.take(60000)),
                fontSize = 11.sp, fontFamily = FontFamily.Monospace,
                modifier = Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp))
        }
    }
}
