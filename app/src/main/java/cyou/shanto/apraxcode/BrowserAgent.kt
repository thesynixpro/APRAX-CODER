package cyou.shanto.apraxcode

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import kotlin.coroutines.resume

/**
 * Shared inbuilt-browser controller. One WebView session lives at app
 * level (hoisted in AppRoot) so the user UI and the AI agent tools drive
 * the SAME browser: the WebView is retained across tab switches and only
 * destroyed when the activity goes away. All WebView work happens on the
 * main thread; AI tool calls suspend until the page load finishes.
 */
class BrowserController {
    var address by mutableStateOf("")
        private set
    var pageTitle by mutableStateOf("")
        private set
    var progress by mutableStateOf(0)
        private set
    var loading by mutableStateOf(false)
        private set
    var canBack by mutableStateOf(false)
        private set
    var canForward by mutableStateOf(false)
        private set
    var desktopMode by mutableStateOf(false)
        private set
    var started by mutableStateOf(false)
        private set
    /** True while the AI is driving the browser (live-watch banner). */
    var aiBrowsing by mutableStateOf(false)
    var downloadNote by mutableStateOf<String?>(null)
        private set
    /** DevTools logs/panel state (user panel + AI devtools tools). */
    val devTools = DevToolsState()

    private var webView: WebView? = null
    private var appContext: Context? = null

    companion object {
        val TOOL_NAMES = setOf(
            "browser_open", "browser_read", "browser_click",
            "browser_type", "browser_scroll", "browser_back",
            "browser_forward",
            "devtools_console", "devtools_evaluate",
            "devtools_inspect", "devtools_network",
            "devtools_storage"
        )

        /** Normalize user/model input to an http(s) URL or a search. */
        fun normalizeInput(raw: String): String? {
            val input = raw.trim()
            if (input.isEmpty()) return null
            val lower = input.lowercase()
            // Hard-block dangerous schemes from the model/user field.
            if (lower.startsWith("javascript:") ||
                lower.startsWith("file:") ||
                lower.startsWith("intent:") ||
                lower.startsWith("data:") ||
                lower.startsWith("content:")
            ) return null
            if (lower.startsWith("http://") || lower.startsWith("https://")) {
                return input
            }
            if (lower.startsWith("about:")) return null
            // Any other explicit scheme is not browsable here.
            if (Regex("^[a-z][a-z0-9+.-]*:").containsMatchIn(lower) &&
                !lower.startsWith("localhost:")
            ) return null
            val looksLikeHost = !input.contains(' ') &&
                (input.contains('.') || lower.startsWith("localhost"))
            return if (looksLikeHost) {
                if (lower.startsWith("localhost") || lower.startsWith("127."))
                    "http://$input" else "https://$input"
            } else {
                "https://duckduckgo.com/?q=" +
                    URLEncoder.encode(input, "UTF-8")
            }
        }

        fun definitions(): JSONArray {
            fun tool(
                name: String, description: String,
                props: JSONObject, required: List<String>
            ): JSONObject = JSONObject().apply {
                put("type", "function")
                put("function", JSONObject().apply {
                    put("name", name)
                    put("description", description)
                    put("parameters", JSONObject().apply {
                        put("type", "object")
                        put("properties", props)
                        put("required", JSONArray(required))
                    })
                })
            }
            fun str(desc: String) = JSONObject()
                .put("type", "string").put("description", desc)
            fun bool(desc: String) = JSONObject()
                .put("type", "boolean").put("description", desc)
            return JSONArray()
                .put(tool(
                    "browser_open",
                    "Open a URL or web search in the inbuilt browser " +
                        "(the user watches live). Waits for the page to " +
                        "load and returns its title, URL and readable " +
                        "text. Use this to look up docs or web info.",
                    JSONObject().put("url", str(
                        "Full URL, domain, or search query")),
                    listOf("url")))
                .put(tool(
                    "browser_read",
                    "Read the current browser page: title, URL, " +
                        "visible text, links and form fields.",
                    JSONObject(), emptyList()))
                .put(tool(
                    "browser_click",
                    "Click a link or button on the current page by " +
                        "its visible text or a CSS selector. Waits for " +
                        "navigation and returns the new page.",
                    JSONObject()
                        .put("text", str("Visible text to click"))
                        .put("selector", str("CSS selector to click")),
                    emptyList()))
                .put(tool(
                    "browser_type",
                    "Type text into an input/textarea on the current " +
                        "page, found by CSS selector or by " +
                        "placeholder/label/name. Optionally submit.",
                    JSONObject()
                        .put("text", str("Text to type"))
                        .put("selector", str("CSS selector of the field"))
                        .put("field", str(
                            "Placeholder, label or name of the field"))
                        .put("submit", bool(
                            "Submit the form / press Enter after typing")),
                    listOf("text")))
                .put(tool(
                    "browser_scroll",
                    "Scroll the current page up or down.",
                    JSONObject()
                        .put("direction", str("'down' or 'up'"))
                        .put("amount", JSONObject()
                            .put("type", "integer")
                            .put("description",
                                "Pixels to scroll (default 800)")),
                    emptyList()))
                .put(tool(
                    "browser_back", "Go back in browser history.",
                    JSONObject(), emptyList()))
                .put(tool(
                    "browser_forward", "Go forward in browser history.",
                    JSONObject(), emptyList()))
                .put(tool(
                    "devtools_console",
                    "Read captured console messages/errors of the " +
                        "current page (DevTools). Use to debug why a " +
                        "page is broken.",
                    JSONObject().put("level", str(
                        "Optional filter: error, warn, log, debug")),
                    emptyList()))
                .put(tool(
                    "devtools_evaluate",
                    "Run JavaScript in the current page (DevTools " +
                        "console) and return the result. Never read " +
                        "out passwords, API keys or session tokens.",
                    JSONObject().put("js", str("JavaScript to run")),
                    listOf("js")))
                .put(tool(
                    "devtools_inspect",
                    "Inspect an element (DevTools Elements): " +
                        "outerHTML, computed styles, bounding box; " +
                        "highlights it on the page.",
                    JSONObject()
                        .put("selector", str("CSS selector"))
                        .put("text", str("Visible text to find")),
                    emptyList()))
                .put(tool(
                    "devtools_network",
                    "List recent network requests of the current " +
                        "page (DevTools Network) with resource timing.",
                    JSONObject().put("filter", str(
                        "Optional type (JS/CSS/Img/XHR/Doc) or " +
                        "URL substring")),
                    emptyList()))
                .put(tool(
                    "devtools_storage",
                    "List local/session storage and cookie KEYS " +
                        "of the current origin (values withheld).",
                    JSONObject(), emptyList()))
        }
    }

    /** Create (once) and return the shared WebView. Main thread only. */
    fun ensure(context: Context): WebView {
        webView?.let { return it }
        appContext = context.applicationContext
        val view = WebView(context)
        view.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        view.settings.javaScriptEnabled = true
        view.settings.domStorageEnabled = true
        view.settings.loadWithOverviewMode = true
        view.settings.useWideViewPort = true
        view.settings.builtInZoomControls = true
        view.settings.displayZoomControls = false
        view.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?, request: WebResourceRequest?
            ): Boolean {
                val url = request?.url?.toString() ?: return false
                val lower = url.lowercase()
                return when {
                    lower.startsWith("http://") ||
                        lower.startsWith("https://") ||
                        lower.startsWith("about:") -> false
                    lower.startsWith("tel:") ||
                        lower.startsWith("mailto:") ||
                        lower.startsWith("sms:") -> {
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } catch (e: Exception) { /* no handler */ }
                        true
                    }
                    // javascript:, file:, intent:, data: etc. blocked.
                    else -> true
                }
            }

            override fun onPageStarted(
                view: WebView?, url: String?,
                favicon: android.graphics.Bitmap?
            ) {
                loading = true
                if (!url.isNullOrBlank() && url != "about:blank") {
                    address = url
                    started = true
                }
                syncNav()
            }

            override fun shouldInterceptRequest(
                view: WebView?, request: WebResourceRequest?
            ): android.webkit.WebResourceResponse? {
                // DevTools Network log only — never block/alter loads.
                try {
                    val u = request?.url?.toString()
                    if (!u.isNullOrBlank() &&
                        (u.startsWith("http://") ||
                            u.startsWith("https://"))) {
                        devTools.addNetwork(NetworkEntry(
                            url = u,
                            method = request.method ?: "GET",
                            type = guessResourceType(u),
                            mainFrame = request.isForMainFrame))
                    }
                } catch (e: Exception) { /* logging must not break loads */ }
                return null
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                loading = false
                // Re-apply DevTools error hooks on every page.
                try {
                    view?.evaluateJavascript(DEVTOOLS_HOOK_JS, null)
                } catch (e: Exception) { }
                progress = 100
                if (!url.isNullOrBlank() && url != "about:blank") {
                    address = url
                    started = true
                }
                pageTitle = view?.title ?: pageTitle
                syncNav()
            }

            override fun doUpdateVisitedHistory(
                view: WebView?, url: String?, isReload: Boolean
            ) {
                syncNav()
            }
        }
        view.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress = newProgress
                if (newProgress < 100) loading = true
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) pageTitle = title
            }

            override fun onConsoleMessage(
                message: ConsoleMessage?
            ): Boolean {
                if (message != null) {
                    devTools.addConsole(ConsoleEntry(
                        level = when (message.messageLevel()) {
                            ConsoleMessage.MessageLevel.ERROR -> "error"
                            ConsoleMessage.MessageLevel.WARNING -> "warn"
                            ConsoleMessage.MessageLevel.DEBUG -> "debug"
                            ConsoleMessage.MessageLevel.TIP -> "info"
                            else -> "log"
                        },
                        message = (message.message() ?: "").take(2000),
                        source = message.sourceId() ?: "",
                        line = message.lineNumber()))
                }
                return true
            }
        }
        view.setDownloadListener { url, userAgent, contentDisposition,
            mimeType, _ ->
            handleDownload(url, userAgent, contentDisposition, mimeType)
        }
        webView = view
        return view
    }

    private fun handleDownload(
        url: String?, userAgent: String?,
        contentDisposition: String?, mimeType: String?
    ) {
        val ctx = appContext ?: return
        if (url.isNullOrBlank()) return
        val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
        try {
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setMimeType(mimeType)
                addRequestHeader("User-Agent", userAgent ?: "")
                CookieManager.getInstance().getCookie(url)?.let {
                    addRequestHeader("Cookie", it)
                }
                setTitle(fileName)
                setDescription("Downloading from Aprax Code browser")
                setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            val manager = ctx.getSystemService(Context.DOWNLOAD_SERVICE)
                as DownloadManager
            manager.enqueue(request)
            downloadNote = "Downloading $fileName to Downloads"
        } catch (e: Exception) {
            downloadNote = "Download could not start: $fileName"
        }
    }

    private fun syncNav() {
        canBack = webView?.canGoBack() == true
        canForward = webView?.canGoForward() == true
    }

    fun destroy() {
        webView?.stopLoading()
        webView?.destroy()
        webView = null
    }

    // ------------------------------------------------------ user controls

    fun navigate(rawInput: String) {
        val url = normalizeInput(rawInput) ?: return
        started = true
        address = url
        webView?.loadUrl(url)
    }

    fun goBack() { webView?.goBack() }
    fun goForward() { webView?.goForward() }
    fun reload() { if (started) webView?.reload() }
    fun stopLoading() {
        webView?.stopLoading()
        loading = false
    }

    fun goHome() {
        started = false
        address = ""
        pageTitle = ""
        webView?.loadUrl("about:blank")
    }

    fun applyDesktopMode(enabled: Boolean) {
        desktopMode = enabled
        webView?.let { view ->
            view.settings.userAgentString = if (enabled) {
                "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 " +
                    "(KHTML, like Gecko) Chrome/126.0 Safari/537.36"
            } else {
                null
            }
            if (started) view.reload()
        }
    }

    // --------------------------------------------------------- AI tools

    /** Wait until the current load finishes (or timeout). Main thread. */
    private suspend fun awaitLoad(timeoutMs: Long, isCancelled: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        // Give navigation a moment to actually start.
        delay(350)
        while (loading && System.currentTimeMillis() < deadline) {
            if (isCancelled()) {
                stopLoading()
                throw CancellationException()
            }
            delay(200)
        }
        if (loading) stopLoading()
        // Short settle so SPA content renders before extraction.
        delay(600)
        syncNav()
    }

    /** Shared JS evaluation for DevTools (main thread). */
    internal suspend fun evalJsInternal(script: String): String =
        evalJs(script)

    private suspend fun evalJs(script: String): String {
        val view = webView ?: return ""
        val raw = withTimeoutOrNull(10_000) {
            suspendCancellableCoroutine<String> { cont ->
                view.evaluateJavascript(script) { value ->
                    if (cont.isActive) cont.resume(value ?: "null")
                }
            }
        } ?: return ""
        if (raw == "null") return ""
        return try {
            JSONArray("[$raw]").optString(0, "")
        } catch (e: Exception) {
            raw.trim('"')
        }
    }

    private fun jsonQuote(s: String): String = JSONObject.quote(s)

    private suspend fun extractPage(): String {
        val script = """
            (function(){
              function clean(t){return (t||'').replace(/[ \t]+/g,' ')
                .replace(/\n{3,}/g,'\n\n').trim();}
              var text = clean(document.body ? document.body.innerText : '');
              var links = [];
              var as = document.querySelectorAll('a[href]');
              for (var i=0;i<as.length && links.length<40;i++){
                var t = clean(as[i].innerText||as[i].textContent||'');
                var h = as[i].href||'';
                if (h.indexOf('http')===0 && t) links.push(t.slice(0,80)+' -> '+h);
              }
              var fields = [];
              var ins = document.querySelectorAll('input,textarea,select,button');
              for (var j=0;j<ins.length && fields.length<30;j++){
                var el = ins[j];
                var label = el.placeholder||el.getAttribute('aria-label')||
                  el.name||el.id||clean(el.innerText||el.value||'');
                if (label) fields.push(el.tagName.toLowerCase()+
                  (el.type?('['+el.type+']'):'')+': '+String(label).slice(0,60));
              }
              return JSON.stringify({title: document.title||'',
                url: location.href, text: text.slice(0,9000),
                links: links, fields: fields});
            })()
        """.trimIndent()
        val raw = evalJs(script)
        if (raw.isBlank()) {
            return "Title: $pageTitle\nURL: $address\n" +
                "(Could not extract page text — the page may block " +
                "script access or still be loading. Try browser_read again.)"
        }
        return try {
            val obj = JSONObject(raw)
            buildString {
                append("Title: ").append(obj.optString("title")).append('\n')
                append("URL: ").append(obj.optString("url")).append('\n')
                append("--- Page text ---\n")
                append(obj.optString("text").take(6500))
                val links = obj.optJSONArray("links")
                if (links != null && links.length() > 0) {
                    append("\n--- Links ---\n")
                    for (i in 0 until links.length()) {
                        append(links.optString(i)).append('\n')
                    }
                }
                val fields = obj.optJSONArray("fields")
                if (fields != null && fields.length() > 0) {
                    append("\n--- Form fields / buttons ---\n")
                    for (i in 0 until fields.length()) {
                        append(fields.optString(i)).append('\n')
                    }
                }
            }.take(8000)
        } catch (e: Exception) {
            raw.take(8000)
        }
    }

    /**
     * Execute one AI browser tool on the main thread. [onAiUse] fires
     * first so the app can switch to the Browser tab (live watch).
     * Returns result text for the model plus a compact chat note.
     */
    suspend fun execute(
        name: String, args: JSONObject,
        isCancelled: () -> Boolean = { false },
        onAiUse: () -> Unit = {}
    ): Pair<String, AgentNote?> = withContext(Dispatchers.Main) {
        onAiUse()
        val view = webView
        if (view == null && name != "devtools_console" &&
            name != "devtools_network") {
            return@withContext "Error: browser is not ready yet; try again." to null
        }
        try {
            when (name) {
                "browser_open" -> {
                    val raw = args.optString("url", "")
                    val url = normalizeInput(raw)
                        ?: return@withContext ("Error: blocked or invalid URL: $raw " +
                                "(only http/https pages or searches " +
                                "are allowed)") to null
                    started = true
                    address = url
                    view!!.loadUrl(url)
                    awaitLoad(30_000, isCancelled)
                    val host = Uri.parse(address).host ?: address
                    extractPage() to AgentNote("Opened $host")
                }
                "browser_read" -> {
                    if (!started || address.isBlank()) {
                        return@withContext ("Error: no page is open yet. " +
                                "Use browser_open first.") to null
                    }
                    if (loading) awaitLoad(15_000, isCancelled)
                    extractPage() to AgentNote(
                        "Read page: ${pageTitle.ifBlank { address }}")
                }
                "browser_click" -> {
                    val text = args.optString("text", "")
                    val selector = args.optString("selector", "")
                    if (text.isBlank() && selector.isBlank()) {
                        return@withContext "Error: browser_click needs 'text' or 'selector'." to null
                    }
                    val script = """
                        (function(){
                          var sel = ${jsonQuote(selector)};
                          var txt = ${jsonQuote(text)}.toLowerCase();
                          var el = null;
                          if (sel) { try { el = document.querySelector(sel); } catch(e){} }
                          if (!el && txt) {
                            var cands = document.querySelectorAll(
                              'a,button,[role="button"],input[type="submit"],input[type="button"]');
                            var partial = null;
                            for (var i=0;i<cands.length;i++){
                              var t = ((cands[i].innerText||cands[i].value||
                                cands[i].getAttribute('aria-label')||'')
                                .replace(/\s+/g,' ').trim()).toLowerCase();
                              if (!t) continue;
                              if (t === txt) { el = cands[i]; break; }
                              if (!partial && t.indexOf(txt) >= 0) partial = cands[i];
                            }
                            if (!el) el = partial;
                          }
                          if (!el) return JSON.stringify({ok:false});
                          var label = ((el.innerText||el.value||sel||'')
                            .replace(/\s+/g,' ').trim()).slice(0,80);
                          el.scrollIntoView({block:'center'});
                          el.click();
                          return JSON.stringify({ok:true, label:label});
                        })()
                    """.trimIndent()
                    val raw = evalJs(script)
                    val obj = try { JSONObject(raw) } catch (e: Exception) {
                        JSONObject()
                    }
                    if (!obj.optBoolean("ok")) {
                        return@withContext ("Error: could not find anything to click " +
                                "matching '${text.ifBlank { selector }}' " +
                                "on this page. Use browser_read to see " +
                                "available links/buttons.") to null
                    }
                    awaitLoad(25_000, isCancelled)
                    val label = obj.optString("label", text)
                    extractPage() to AgentNote("Clicked '$label'")
                }
                "browser_type" -> {
                    val text = args.optString("text", "")
                    val selector = args.optString("selector", "")
                    val field = args.optString("field", "")
                    val submit = args.optBoolean("submit", false)
                    val script = """
                        (function(){
                          var sel = ${jsonQuote(selector)};
                          var field = ${jsonQuote(field)}.toLowerCase();
                          var el = null;
                          if (sel) { try { el = document.querySelector(sel); } catch(e){} }
                          if (!el) {
                            var ins = document.querySelectorAll(
                              'input,textarea,[contenteditable="true"]');
                            for (var i=0;i<ins.length;i++){
                              var c = ins[i];
                              var hay = ((c.placeholder||'')+' '+
                                (c.getAttribute('aria-label')||'')+' '+
                                (c.name||'')+' '+(c.id||'')).toLowerCase();
                              if (!field || hay.indexOf(field) >= 0) {
                                if (c.type==='hidden'||c.type==='submit'||
                                    c.type==='button'||c.type==='checkbox'||
                                    c.type==='radio') continue;
                                el = c; break;
                              }
                            }
                          }
                          if (!el) return JSON.stringify({ok:false});
                          el.focus();
                          var val = ${jsonQuote(text)};
                          if (el.isContentEditable) {
                            el.textContent = val;
                          } else {
                            var proto = el.tagName==='TEXTAREA' ?
                              window.HTMLTextAreaElement.prototype :
                              window.HTMLInputElement.prototype;
                            var setter = Object.getOwnPropertyDescriptor(
                              proto, 'value');
                            if (setter && setter.set) setter.set.call(el, val);
                            else el.value = val;
                          }
                          el.dispatchEvent(new Event('input',{bubbles:true}));
                          el.dispatchEvent(new Event('change',{bubbles:true}));
                          var submitted = false;
                          if (${if (submit) "true" else "false"}) {
                            if (el.form) {
                              if (el.form.requestSubmit) el.form.requestSubmit();
                              else el.form.submit();
                              submitted = true;
                            } else {
                              el.dispatchEvent(new KeyboardEvent('keydown',
                                {key:'Enter',code:'Enter',keyCode:13,bubbles:true}));
                              el.dispatchEvent(new KeyboardEvent('keyup',
                                {key:'Enter',code:'Enter',keyCode:13,bubbles:true}));
                              submitted = true;
                            }
                          }
                          return JSON.stringify({ok:true, submitted:submitted});
                        })()
                    """.trimIndent()
                    val raw = evalJs(script)
                    val obj = try { JSONObject(raw) } catch (e: Exception) {
                        JSONObject()
                    }
                    if (!obj.optBoolean("ok")) {
                        return@withContext ("Error: could not find a field matching " +
                                "'${field.ifBlank { selector }}'. " +
                                "Use browser_read to see form fields.") to null
                    }
                    if (submit) awaitLoad(25_000, isCancelled)
                    else delay(400)
                    extractPage() to AgentNote(
                        if (submit) "Typed and submitted in browser"
                        else "Typed in browser")
                }
                "browser_scroll" -> {
                    val down = args.optString("direction", "down") != "up"
                    val amount = args.optInt("amount", 800)
                        .coerceIn(100, 5000)
                    val delta = if (down) amount else -amount
                    evalJs("window.scrollBy(0, $delta); 'ok'")
                    delay(400)
                    extractPage() to AgentNote(
                        if (down) "Scrolled down" else "Scrolled up")
                }
                "browser_back" -> {
                    if (!view!!.canGoBack()) {
                        return@withContext "Error: no page to go back to." to null
                    }
                    view!!.goBack()
                    awaitLoad(20_000, isCancelled)
                    extractPage() to AgentNote("Browser back")
                }
                "browser_forward" -> {
                    if (!view!!.canGoForward()) {
                        return@withContext "Error: no page to go forward to." to null
                    }
                    view!!.goForward()
                    awaitLoad(20_000, isCancelled)
                    extractPage() to AgentNote("Browser forward")
                }
                in setOf("devtools_console", "devtools_evaluate",
                    "devtools_inspect", "devtools_network",
                    "devtools_storage") -> {
                    // Auto-open DevTools panel on the relevant tab so
                    // the user watches the AI debug live.
                    devTools.openTab(when (name) {
                        "devtools_inspect" -> DevTab.Elements
                        "devtools_network" -> DevTab.Network
                        "devtools_storage" -> DevTab.Storage
                        else -> DevTab.Console
                    })
                    devToolsExecute(name, args)
                }
                else -> "Error: unknown browser tool $name" to null
            }
        } catch (e: CancellationException) {
            stopLoading()
            throw e
        } catch (e: Exception) {
            "Error: ${e.message ?: e.javaClass.simpleName}" to null
        }
    }
}

// ------------------------------------------------- fallback action blocks

/**
 * Fallback protocol for models without tool calling:
 * ```aprax-browser
 * {"action":"open","url":"https://example.com"}
 * ```
 * Actions: open(url), read, click(text|selector),
 * type(text, field|selector, submit), scroll(direction), back, forward.
 * Returns display text with blocks removed, plus parsed actions.
 */
fun parseApraxBrowserBlocks(
    text: String
): Pair<String, List<JSONObject>> {
    val actions = mutableListOf<JSONObject>()
    val blockRegex = Regex(
        """```aprax-browser[^\n]*\n(.*?)```""",
        RegexOption.DOT_MATCHES_ALL)
    val cleaned = blockRegex.replace(text) { match ->
        val body = match.groupValues[1].trim()
        try {
            if (body.startsWith("[")) {
                val arr = JSONArray(body)
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let { actions += it }
                }
            } else if (body.isNotEmpty()) {
                actions += JSONObject(body)
            }
        } catch (e: Exception) { /* malformed block: drop it */ }
        ""
    }
    return cleaned.trim() to actions
}

/** Map a fallback action object to (tool name, args). */
fun browserActionToTool(action: JSONObject): Pair<String, JSONObject>? {
    val kind = action.optString("action", "").lowercase()
    val name = when (kind) {
        "open", "navigate", "goto" -> "browser_open"
        "read" -> "browser_read"
        "click" -> "browser_click"
        "type" -> "browser_type"
        "scroll" -> "browser_scroll"
        "back" -> "browser_back"
        "forward" -> "browser_forward"
        "console" -> "devtools_console"
        "evaluate", "eval" -> "devtools_evaluate"
        "inspect" -> "devtools_inspect"
        "network" -> "devtools_network"
        "storage" -> "devtools_storage"
        else -> return null
    }
    return name to action
}

const val BROWSER_SYSTEM_PROMPT =
    " You also have an inbuilt browser on the user's phone that you can " +
    "drive directly: browser_open(url or search query), browser_read(), " +
    "browser_click(text or selector), browser_type(text, field, submit), " +
    "browser_scroll(direction), browser_back(), browser_forward(). " +
    "Use it whenever you need current web information, documentation, or " +
    "to check a website — open the page, read it, and cite the source " +
    "URLs in your answer. The user watches the browser live while you " +
    "use it. If browser tools are unavailable, emit action blocks " +
    "instead: ```aprax-browser followed by a JSON object like " +
    "{\"action\":\"open\",\"url\":\"https://example.com\"} and a closing " +
    "fence (actions: open, read, click, type, scroll, back, forward); " +
    "the app executes them and sends you the page content. Never type " +
    "the user's passwords, API keys or personal data into web pages, " +
    "and do not submit forms containing personal data unless the user " +
    "explicitly asked for that in this conversation. You also have " +
    "DevTools for the inbuilt browser: devtools_console(level) reads " +
    "console messages/errors, devtools_evaluate(js) runs JavaScript " +
    "in the page, devtools_inspect(selector or text) shows an " +
    "element's HTML/styles, devtools_network(filter) lists requests, " +
    "devtools_storage() lists storage/cookie keys. Use them to debug " +
    "pages you open (check console errors first when a page looks " +
    "broken). Fallback blocks: {\"action\":\"console\"}, " +
    "{\"action\":\"evaluate\",\"js\":\"...\"}, " +
    "{\"action\":\"inspect\",\"selector\":\"...\"}, " +
    "{\"action\":\"network\"}, {\"action\":\"storage\"}. " +
    "STRICT: never extract or repeat the user's passwords, API keys, " +
    "session tokens or cookie/storage secret values."
