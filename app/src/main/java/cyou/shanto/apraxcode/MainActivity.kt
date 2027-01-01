package cyou.shanto.apraxcode

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings as AndroidSettings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Bg = Color(0xFF0B0F14)
private val Surface1 = Color(0xFF121922)
private val Surface2 = Color(0xFF1A2433)
private val Teal = Color(0xFF2DD4BF)
private val Sky = Color(0xFF38BDF8)
private val Muted = Color(0xFF94A3B8)
private val TextMain = Color(0xFFF1F5F9)

private val AppColors = darkColorScheme(
    primary = Teal,
    onPrimary = Color(0xFF04211C),
    secondary = Sky,
    background = Bg,
    onBackground = TextMain,
    surface = Surface1,
    onSurface = TextMain,
    surfaceVariant = Surface2,
    onSurfaceVariant = Muted,
    outline = Color(0xFF2A3648),
    error = Color(0xFFF87171)
)

enum class Screen(val label: String, val icon: ImageVector) {
    Files("Files", Icons.Filled.FolderOpen),
    Editor("Code", Icons.Filled.Code),
    Ai("AI", Icons.Filled.Star),
    Settings("Settings", Icons.Filled.Settings)
}

class TabState(val uri: Uri, val documentId: String, name: String, initial: String) {
    var name by mutableStateOf(name)
    var value by mutableStateOf(TextFieldValue(initial))
    var savedText by mutableStateOf(initial)
    val dirty: Boolean get() = value.text != savedText
}

data class ChatMsg(val role: String, val text: String)

/**
 * A scope that is NOT tied to the composition. rememberCoroutineScope() is
 * cancelled when its composable leaves the composition (tab switch via
 * AnimatedContent, rotation, window resize), which used to abort in-flight
 * AI requests with "The coroutine scope left the composition". Long-running
 * work (AI chat, provider tests, file operations) must use this instead so
 * it keeps running and updates the hoisted state when it finishes.
 */
@Composable
fun rememberAppScope(): CoroutineScope =
    remember { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = AppColors) {
                Surface(modifier = Modifier.fillMaxSize(), color = Bg) { AppRoot() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot() {
    val context = LocalContext.current
    val resolver = context.contentResolver
    val store = remember { SettingsStore(context) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    // Respect the system "remove animations" / animator-duration setting.
    val animMs = remember {
        try {
            val scale = AndroidSettings.Global.getFloat(
                context.contentResolver, AndroidSettings.Global.ANIMATOR_DURATION_SCALE, 1f
            )
            if (scale == 0f) 0 else 260
        } catch (e: Exception) { 260 }
    }

    var screen by remember { mutableStateOf(Screen.Files) }
    var settings by remember { mutableStateOf(store.load()) }
    var rootUri by remember { mutableStateOf(store.rootTreeUri?.let { Uri.parse(it) }) }
    var rootName by remember { mutableStateOf("Folder") }
    val stack = remember { mutableStateListOf<Pair<String, String>>() } // docId to name
    var entries by remember { mutableStateOf<List<DocNode>>(emptyList()) }
    var loadingFiles by remember { mutableStateOf(false) }
    var folderLost by remember { mutableStateOf(false) }

    val tabs = remember { mutableStateListOf<TabState>() }
    var activeTab by remember { mutableStateOf(0) }
    val currentTab: TabState? = tabs.getOrNull(activeTab)

    val chat = remember { mutableStateListOf<ChatMsg>() }
    var aiBusy by remember { mutableStateOf(false) }

    var dialogMessage by remember { mutableStateOf<String?>(null) }

    fun snack(msg: String) { scope.launch { snackbar.showSnackbar(msg) } }

    fun refreshFiles() {
        val root = rootUri ?: return
        val parent = stack.lastOrNull()?.first ?: return
        loadingFiles = true
        scope.launch {
            try {
                val list = withContext(Dispatchers.IO) { SafRepo.listChildren(resolver, root, parent) }
                entries = list
                folderLost = false
            } catch (e: SecurityException) {
                folderLost = true
                entries = emptyList()
            } catch (e: Exception) {
                dialogMessage = "Could not read this folder.\n\n${e.message ?: e.javaClass.simpleName}"
            } finally {
                loadingFiles = false
            }
        }
    }

    val pickFolder = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                resolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (e: Exception) { /* some OEM pickers grant non-persistable access */ }
            store.rootTreeUri = uri.toString()
            rootUri = uri
            stack.clear()
            folderLost = false
            screen = Screen.Files
        }
    }

    LaunchedEffect(rootUri) {
        val root = rootUri ?: return@LaunchedEffect
        try {
            rootName = withContext(Dispatchers.IO) { SafRepo.displayName(resolver, root) }
            if (stack.isEmpty()) stack.add(SafRepo.rootDocumentId(root) to rootName)
            folderLost = false
        } catch (e: SecurityException) {
            folderLost = true
        } catch (e: Exception) {
            folderLost = true
        }
        refreshFiles()
    }

    LaunchedEffect(stack.lastOrNull()?.first, rootUri) {
        if (rootUri != null && stack.isNotEmpty()) refreshFiles()
    }

    fun openFile(node: DocNode) {
        val existing = tabs.indexOfFirst { it.documentId == node.documentId }
        if (existing >= 0) {
            activeTab = existing
            screen = Screen.Editor
            return
        }
        scope.launch {
            try {
                val text = withContext(Dispatchers.IO) { SafRepo.readText(resolver, node) }
                tabs.add(TabState(node.uri, node.documentId, node.name, text))
                activeTab = tabs.lastIndex
                screen = Screen.Editor
            } catch (e: SecurityException) {
                folderLost = true
                screen = Screen.Files
            } catch (e: Exception) {
                dialogMessage = e.message ?: "Could not open this file."
            }
        }
    }

    fun saveTab(tab: TabState) {
        scope.launch {
            try {
                val text = tab.value.text
                withContext(Dispatchers.IO) { SafRepo.writeText(resolver, tab.uri, text) }
                tab.savedText = text
                snack("Saved ${tab.name}")
                refreshFiles()
            } catch (e: SecurityException) {
                folderLost = true
                dialogMessage = "Write permission for this folder was lost. Pick the folder again, then save."
            } catch (e: Exception) {
                dialogMessage = "Save failed.\n\n${e.message ?: e.javaClass.simpleName}"
            }
        }
    }

    BackHandler(enabled = stack.size > 1 && screen == Screen.Files) {
        stack.removeAt(stack.lastIndex)
    }
    BackHandler(enabled = screen != Screen.Files) { screen = Screen.Files }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp
        Scaffold(
            containerColor = Bg,
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface1),
                    title = {
                        Column {
                            Text("Aprax Code", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(
                                when (screen) {
                                    Screen.Files -> stack.joinToString(" / ") { it.second }
                                        .ifBlank { "Pick a folder to start coding" }
                                    Screen.Editor -> currentTab?.let {
                                        it.name + if (it.dirty) "  •  unsaved" else ""
                                    } ?: "No file open"
                                    Screen.Ai -> settings.model.ifBlank { "Set up your AI provider" }
                                    Screen.Settings -> "OpenAI-compatible provider"
                                },
                                fontSize = 12.sp, color = Muted,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        if (screen == Screen.Editor && currentTab != null) {
                            IconButton(onClick = { saveTab(currentTab) }, enabled = currentTab.dirty) {
                                Icon(Icons.Filled.Save, contentDescription = "Save",
                                    tint = if (currentTab.dirty) Teal else Muted)
                            }
                        }
                        if (screen == Screen.Files && rootUri != null) {
                            IconButton(onClick = { refreshFiles() }) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!wide) {
                    NavigationBar(containerColor = Surface1) {
                        Screen.values().forEach { s ->
                            NavigationBarItem(
                                selected = screen == s,
                                onClick = { screen = s },
                                icon = { Icon(s.icon, contentDescription = s.label) },
                                label = { Text(s.label) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Row(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (wide) {
                    NavigationRail(containerColor = Surface1) {
                        Spacer(Modifier.height(12.dp))
                        Screen.values().forEach { s ->
                            NavigationRailItem(
                                selected = screen == s,
                                onClick = { screen = s },
                                icon = { Icon(s.icon, contentDescription = s.label) },
                                label = { Text(s.label) }
                            )
                        }
                    }
                    Box(modifier = Modifier.width(340.dp).fillMaxHeight()) {
                        FilesPane(
                            rootUri = rootUri, rootName = rootName, stack = stack,
                            entries = entries, loading = loadingFiles, folderLost = folderLost,
                            onPickFolder = { pickFolder.launch(null) },
                            onNavigate = { node -> stack.add(node.documentId to node.name) },
                            onBreadcrumb = { index ->
                                while (stack.size > index + 1) stack.removeAt(stack.lastIndex)
                            },
                            onOpenFile = { openFile(it) },
                            onChanged = { refreshFiles() },
                            onError = { dialogMessage = it },
                            snack = { snack(it) }
                        )
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        ContentPane(
                            screen = if (screen == Screen.Files) Screen.Editor else screen,
                            animMs = animMs, tabs = tabs, activeTab = activeTab,
                            onSelectTab = { activeTab = it },
                            onCloseTab = { idx ->
                                tabs.removeAt(idx)
                                if (activeTab >= tabs.size) activeTab = maxOf(0, tabs.size - 1)
                            },
                            onSave = { saveTab(it) },
                            settings = settings,
                            onSettingsSaved = { settings = it; store.save(it); snack("Settings saved") },
                            chat = chat, aiBusy = aiBusy,
                            onAiBusy = { aiBusy = it },
                            goSettings = { screen = Screen.Settings },
                            goFiles = { screen = Screen.Files },
                            snack = { snack(it) },
                            onError = { dialogMessage = it }
                        )
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (screen == Screen.Files) {
                            FilesPane(
                                rootUri = rootUri, rootName = rootName, stack = stack,
                                entries = entries, loading = loadingFiles, folderLost = folderLost,
                                onPickFolder = { pickFolder.launch(null) },
                                onNavigate = { node -> stack.add(node.documentId to node.name) },
                                onBreadcrumb = { index ->
                                    while (stack.size > index + 1) stack.removeAt(stack.lastIndex)
                                },
                                onOpenFile = { openFile(it) },
                                onChanged = { refreshFiles() },
                                onError = { dialogMessage = it },
                                snack = { snack(it) }
                            )
                        } else {
                            ContentPane(
                                screen = screen, animMs = animMs, tabs = tabs,
                                activeTab = activeTab,
                                onSelectTab = { activeTab = it },
                                onCloseTab = { idx ->
                                    tabs.removeAt(idx)
                                    if (activeTab >= tabs.size) activeTab = maxOf(0, tabs.size - 1)
                                },
                                onSave = { saveTab(it) },
                                settings = settings,
                                onSettingsSaved = { settings = it; store.save(it); snack("Settings saved") },
                                chat = chat, aiBusy = aiBusy,
                                onAiBusy = { aiBusy = it },
                                goSettings = { screen = Screen.Settings },
                                goFiles = { screen = Screen.Files },
                                snack = { snack(it) },
                                onError = { dialogMessage = it }
                            )
                        }
                    }
                }
            }
        }
    }

    dialogMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { dialogMessage = null },
            title = { Text("Aprax Code") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { dialogMessage = null }) { Text("OK") }
            }
        )
    }
}

@Composable
fun ContentPane(
    screen: Screen, animMs: Int,
    tabs: MutableList<TabState>, activeTab: Int,
    onSelectTab: (Int) -> Unit, onCloseTab: (Int) -> Unit,
    onSave: (TabState) -> Unit,
    settings: AiSettings, onSettingsSaved: (AiSettings) -> Unit,
    chat: MutableList<ChatMsg>, aiBusy: Boolean, onAiBusy: (Boolean) -> Unit,
    goSettings: () -> Unit, goFiles: () -> Unit,
    snack: (String) -> Unit, onError: (String) -> Unit
) {
    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            (fadeIn(tween(animMs)) + slideInHorizontally(tween(animMs)) { it / 12 })
                .togetherWith(fadeOut(tween(animMs)))
        },
        label = "screen"
    ) { s ->
        when (s) {
            Screen.Editor, Screen.Files -> EditorPane(
                tabs = tabs, activeTab = activeTab, onSelectTab = onSelectTab,
                onCloseTab = onCloseTab, onSave = onSave, goFiles = goFiles
            )
            Screen.Ai -> AiPane(
                settings = settings, tab = tabs.getOrNull(activeTab),
                chat = chat, busy = aiBusy, onBusy = onAiBusy,
                goSettings = goSettings, snack = snack
            )
            Screen.Settings -> SettingsPane(
                settings = settings, onSaved = onSettingsSaved, snack = snack, onError = onError
            )
        }
    }
}

fun fileIcon(node: DocNode): Pair<ImageVector, Color> = when {
    node.isDirectory -> Icons.Filled.Folder to Color(0xFFFBBF24)
    node.extension in CODE_EXTENSIONS -> Icons.Filled.Code to Teal
    node.extension in setOf("png", "jpg", "jpeg", "gif", "webp", "svg", "bmp") ->
        Icons.Filled.Image to Sky
    node.extension in setOf("mp3", "wav", "ogg", "m4a", "flac") ->
        Icons.Filled.MusicNote to Color(0xFFC792EA)
    node.extension in setOf("mp4", "mkv", "mov", "webm") ->
        Icons.Filled.Movie to Color(0xFFF87171)
    node.mimeType.startsWith("text/") -> Icons.Filled.Description to Muted
    else -> Icons.Filled.InsertDriveFile to Muted
}

@Composable
fun FilesPane(
    rootUri: Uri?, rootName: String,
    stack: MutableList<Pair<String, String>>,
    entries: List<DocNode>, loading: Boolean, folderLost: Boolean,
    onPickFolder: () -> Unit, onNavigate: (DocNode) -> Unit,
    onBreadcrumb: (Int) -> Unit, onOpenFile: (DocNode) -> Unit,
    onChanged: () -> Unit, onError: (String) -> Unit, snack: (String) -> Unit
) {
    val context = LocalContext.current
    val resolver = context.contentResolver
    val scope = rememberAppScope()
    var createKind by remember { mutableStateOf<String?>(null) } // "file" | "folder"
    var createName by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<DocNode?>(null) }
    var renameName by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<DocNode?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(Bg)) {
        if (rootUri == null || folderLost) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.Code, contentDescription = null,
                    tint = Teal, modifier = Modifier.size(72.dp))
                Spacer(Modifier.height(16.dp))
                Text("Code anywhere on your phone",
                    fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(
                    if (folderLost)
                        "Access to your previous folder was revoked or the folder moved. " +
                        "Pick it again to continue — your files are untouched."
                    else
                        "Pick any folder — a project in Downloads, Documents, or anywhere else — " +
                        "and edit its code right here, with your own AI provider helping you.",
                    color = Muted, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Button(onClick = onPickFolder) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (folderLost) "Pick folder again" else "Pick a folder")
                }
                Spacer(Modifier.height(12.dp))
                Text("Uses Android's folder picker. No storage permission needed.",
                    fontSize = 12.sp, color = Muted, textAlign = TextAlign.Center)
            }
            return@Column
        }

        // Breadcrumb + actions
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (stack.size > 1) {
                IconButton(onClick = { onBreadcrumb(stack.size - 2) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Up")
                }
            }
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                stack.forEachIndexed { i, (_, name) ->
                    Text(
                        name,
                        color = if (i == stack.lastIndex) Teal else Muted,
                        fontWeight = if (i == stack.lastIndex) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable { onBreadcrumb(i) }.padding(4.dp),
                        maxLines = 1
                    )
                    if (i < stack.lastIndex) Text("/", color = Muted)
                }
            }
            IconButton(onClick = { createKind = "file"; createName = "" }) {
                Icon(Icons.Filled.Add, contentDescription = "New file", tint = Teal)
            }
            IconButton(onClick = { createKind = "folder"; createName = "" }) {
                Icon(Icons.Filled.Folder, contentDescription = "New folder", tint = Color(0xFFFBBF24))
            }
            IconButton(onClick = onPickFolder) {
                Icon(Icons.Filled.FolderOpen, contentDescription = "Change folder")
            }
        }
        HorizontalDivider(color = Surface2)

        Box(modifier = Modifier.fillMaxSize()) {
            if (loading && entries.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center), color = Teal
                )
            } else if (entries.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null,
                        tint = Muted, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("This folder is empty.", color = Muted)
                    Text("Tap + to create your first file.", color = Muted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(entries, key = { it.documentId }) { node ->
                        val (icon, tint) = fileIcon(node)
                        var menu by remember(node.documentId) { mutableStateOf(false) }
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clickable {
                                    if (node.isDirectory) onNavigate(node) else onOpenFile(node)
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = null, tint = tint,
                                modifier = Modifier.size(26.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(node.name, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    fontSize = 15.sp)
                                Text(
                                    if (node.isDirectory) "Folder"
                                    else listOf(languageOf(node.name), SafRepo.formatSize(node.size))
                                        .filter { it.isNotBlank() }.joinToString("  •  "),
                                    fontSize = 12.sp, color = Muted
                                )
                            }
                            Box {
                                IconButton(onClick = { menu = true }) {
                                    Icon(Icons.Filled.MoreVert, contentDescription = "More actions",
                                        tint = Muted)
                                }
                                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Rename") },
                                        leadingIcon = { Icon(Icons.Filled.Edit, null) },
                                        onClick = {
                                            menu = false
                                            renameTarget = node
                                            renameName = node.name
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete") },
                                        leadingIcon = { Icon(Icons.Filled.Delete, null) },
                                        onClick = { menu = false; deleteTarget = node }
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = Surface1, modifier = Modifier.padding(start = 52.dp))
                    }
                }
            }
        }
    }

    // Create file / folder
    createKind?.let { kind ->
        AlertDialog(
            onDismissRequest = { createKind = null },
            title = { Text(if (kind == "file") "New file" else "New folder") },
            text = {
                OutlinedTextField(
                    value = createName, onValueChange = { createName = it },
                    label = { Text(if (kind == "file") "File name, e.g. main.py" else "Folder name") },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = createName.isNotBlank(),
                    onClick = {
                        val name = createName.trim()
                        createKind = null
                        scope.launch {
                            try {
                                val parent = stack.lastOrNull()?.first
                                    ?: throw IllegalStateException("No folder selected.")
                                withContext(Dispatchers.IO) {
                                    SafRepo.create(resolver, rootUri!!, parent, name, kind == "folder")
                                        ?: throw IllegalStateException("The provider refused to create \"$name\".")
                                }
                                snack("Created $name")
                                onChanged()
                            } catch (e: Exception) {
                                onError("Could not create \"$name\".\n\n${e.message ?: ""}")
                            }
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { createKind = null }) { Text("Cancel") }
            }
        )
    }

    // Rename
    renameTarget?.let { node ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename") },
            text = {
                OutlinedTextField(
                    value = renameName, onValueChange = { renameName = it },
                    label = { Text("New name") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = renameName.isNotBlank() && renameName.trim() != node.name,
                    onClick = {
                        val newName = renameName.trim()
                        renameTarget = null
                        scope.launch {
                            try {
                                withContext(Dispatchers.IO) { SafRepo.rename(resolver, node, newName) }
                                snack("Renamed to $newName")
                                onChanged()
                            } catch (e: Exception) {
                                onError("Rename failed.\n\n${e.message ?: ""}")
                            }
                        }
                    }
                ) { Text("Rename") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            }
        )
    }

    // Delete
    deleteTarget?.let { node ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFFBBF24)) },
            title = { Text("Delete \"${node.name}\"?") },
            text = {
                Text(
                    if (node.isDirectory)
                        "This folder and everything inside it will be deleted permanently."
                    else "This file will be deleted permanently."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    deleteTarget = null
                    scope.launch {
                        try {
                            val ok = withContext(Dispatchers.IO) { SafRepo.delete(resolver, node) }
                            if (ok) { snack("Deleted ${node.name}"); onChanged() }
                            else onError("Delete was refused by the storage provider.")
                        } catch (e: Exception) {
                            onError("Delete failed.\n\n${e.message ?: ""}")
                        }
                    }
                }) { Text("Delete", color = Color(0xFFF87171)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun EditorPane(
    tabs: MutableList<TabState>, activeTab: Int,
    onSelectTab: (Int) -> Unit, onCloseTab: (Int) -> Unit,
    onSave: (TabState) -> Unit, goFiles: () -> Unit
) {
    var closeConfirm by remember { mutableStateOf<Int?>(null) }
    val tab = tabs.getOrNull(activeTab)

    Column(modifier = Modifier.fillMaxSize().background(Bg).imePadding()) {
        if (tabs.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.Code, contentDescription = null,
                    tint = Teal, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(14.dp))
                Text("No file open", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Open a file from your folder to start coding.",
                    color = Muted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(18.dp))
                Button(onClick = goFiles) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Browse files")
                }
            }
            return@Column
        }

        // Tabs
        Row(
            modifier = Modifier.fillMaxWidth().background(Surface1)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { i, t ->
                val selected = i == activeTab
                Row(
                    modifier = Modifier
                        .background(
                            if (selected) Surface2 else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectTab(i) }
                        .padding(start = 10.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (t.dirty) {
                        Box(
                            modifier = Modifier.size(7.dp)
                                .background(Color(0xFFFBBF24), RoundedCornerShape(50))
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(t.name, fontSize = 13.sp,
                        color = if (selected) TextMain else Muted, maxLines = 1)
                    IconButton(
                        onClick = { if (t.dirty) closeConfirm = i else onCloseTab(i) },
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close tab",
                            tint = Muted, modifier = Modifier.size(15.dp))
                    }
                }
                Spacer(Modifier.width(4.dp))
            }
        }

        if (tab != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${languageOf(tab.name)}  •  ${tab.value.text.count { it == '\n' } + 1} lines" +
                        if (tab.dirty) "  •  unsaved changes" else "  •  saved",
                    fontSize = 12.sp, color = if (tab.dirty) Color(0xFFFBBF24) else Muted,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { onSave(tab) }, enabled = tab.dirty) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Save")
                }
            }
            HorizontalDivider(color = Surface2)

            val text = tab.value.text
            val lineCount = remember(text) { text.count { it == '\n' } + 1 }
            val longest = remember(text) {
                if (text.length > HIGHLIGHT_MAX_CHARS) 120
                else text.lineSequence().maxOfOrNull { it.length } ?: 0
            }
            val editorWidth = maxOf(320, minOf(4000, (longest * 8.6f).toInt() + 48)).dp
            val gutterWidth = (28 + lineCount.toString().length * 9).dp
            val lineHeight = 20.sp
            val codeStyle = TextStyle(
                fontFamily = FontFamily.Monospace, fontSize = 14.sp,
                lineHeight = lineHeight, color = TextMain
            )
            val highlight = remember(tab.name) {
                CodeHighlightTransformation(
                    tab.name.substringAfterLast('.', "").lowercase() in CODE_EXTENSIONS
                )
            }
            Row(
                modifier = Modifier.fillMaxSize()
                    .verticalScroll(remember(tab.documentId) { ScrollState(0) })
                    .padding(vertical = 10.dp)
            ) {
                Text(
                    text = (1..lineCount).joinToString("\n"),
                    style = codeStyle.copy(color = Color(0xFF475569), textAlign = TextAlign.End),
                    modifier = Modifier.width(gutterWidth).padding(end = 10.dp)
                )
                Box(modifier = Modifier.weight(1f).horizontalScroll(remember(tab.documentId) { ScrollState(0) })) {
                    BasicTextField(
                        value = tab.value,
                        onValueChange = { tab.value = it },
                        textStyle = codeStyle,
                        cursorBrush = SolidColor(Teal),
                        visualTransformation = highlight,
                        modifier = Modifier.width(editorWidth)
                            .padding(end = 16.dp)
                    )
                }
            }
        }
    }

    closeConfirm?.let { idx ->
        val t = tabs.getOrNull(idx)
        AlertDialog(
            onDismissRequest = { closeConfirm = null },
            title = { Text("Unsaved changes") },
            text = { Text("\"${t?.name}\" has unsaved changes. Close it and lose them?") },
            confirmButton = {
                TextButton(onClick = { closeConfirm = null; onCloseTab(idx) }) {
                    Text("Discard", color = Color(0xFFF87171))
                }
            },
            dismissButton = {
                TextButton(onClick = { closeConfirm = null }) { Text("Keep editing") }
            }
        )
    }
}

@Composable
fun AiPane(
    settings: AiSettings, tab: TabState?,
    chat: MutableList<ChatMsg>, busy: Boolean, onBusy: (Boolean) -> Unit,
    goSettings: () -> Unit, snack: (String) -> Unit
) {
    val scope = rememberAppScope()
    val clipboard = LocalClipboardManager.current
    var input by remember { mutableStateOf("") }
    var includeFile by remember { mutableStateOf(true) }
    var applyConfirm by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(chat.size, busy) {
        if (chat.isNotEmpty()) listState.animateScrollToItem(chat.size - 1)
    }

    fun send(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || busy) return
        input = ""
        chat.add(ChatMsg("user", trimmed))
        onBusy(true)
        scope.launch {
            try {
                val userContent = buildString {
                    append(trimmed)
                    if (includeFile && tab != null) {
                        val code = tab.value.text
                        val capped = if (code.length > 30_000)
                            code.take(30_000) + "\n... [truncated for context size]" else code
                        append("\n\nCurrent file: ${tab.name} (${languageOf(tab.name)})\n")
                        append("```\n").append(capped).append("\n```")
                    }
                }
                val reply = withContext(Dispatchers.IO) {
                    AiClient.chat(
                        settings,
                        system = "You are a senior coding assistant inside a mobile code editor. " +
                            "Be concise and practical. When you provide code, put the complete " +
                            "code in a single fenced code block so the user can apply it to the " +
                            "editor with one tap. Explain briefly outside the code block.",
                        user = userContent
                    )
                }
                chat.add(ChatMsg("assistant", reply))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                chat.add(
                    ChatMsg(
                        "assistant",
                        "Could not get a reply from your provider.\n\n" +
                            (e.message ?: e.javaClass.simpleName) +
                            "\n\nCheck Settings: base URL, API key and model name."
                    )
                )
            } finally {
                onBusy(false)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Bg).imePadding()) {
        if (settings.model.isBlank() || settings.baseUrl.isBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                colors = CardDefaults.cardColors(containerColor = Surface2)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = Teal)
                        Spacer(Modifier.width(10.dp))
                        Text("Connect your AI provider", fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Aprax Code works with any OpenAI-compatible provider — OpenAI, " +
                            "OpenRouter, Groq, Together, a local Ollama / LM Studio, and more. " +
                            "Add your base URL, API key and model to start.",
                        color = Muted, fontSize = 14.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = goSettings) { Text("Open AI settings") }
                }
            }
        }

        // Quick actions
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = { send("Explain this code simply, step by step.") },
                label = { Text("Explain code") }, enabled = tab != null && !busy
            )
            AssistChip(
                onClick = {
                    send("Find bugs and improve this code. Return the complete fixed file " +
                        "in one fenced code block, then briefly list what you changed.")
                },
                label = { Text("Fix / improve") }, enabled = tab != null && !busy
            )
            AssistChip(
                onClick = {
                    send("Add clear comments and documentation to this code. Return the " +
                        "complete file in one fenced code block.")
                },
                label = { Text("Add comments") }, enabled = tab != null && !busy
            )
            AssistChip(
                onClick = {
                    input = "Write code that "
                },
                label = { Text("Generate code…") }, enabled = !busy
            )
            if (chat.isNotEmpty()) {
                AssistChip(
                    onClick = { chat.clear() },
                    label = { Text("Clear chat") }, enabled = !busy
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Switch(checked = includeFile && tab != null, onCheckedChange = { includeFile = it },
                enabled = tab != null)
            Spacer(Modifier.width(10.dp))
            Text(
                if (tab != null) "Include current file (${tab.name}) as context"
                else "No file open — AI has no file context",
                fontSize = 13.sp, color = Muted
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (chat.isEmpty() && !busy) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null,
                        tint = Teal, modifier = Modifier.size(52.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Ask your AI to explain, fix or write code.",
                        color = Muted, textAlign = TextAlign.Center)
                    Text("Your code is only sent to your own provider, only when you ask.",
                        color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chat) { msg ->
                    val isUser = msg.role == "user"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(if (isUser) 0.85f else 0.97f),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUser) Color(0xFF134E4A) else Surface1
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    if (isUser) "You" else "AI • ${settings.model}",
                                    fontSize = 11.sp, color = Teal, fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    msg.text,
                                    fontSize = 14.sp,
                                    fontFamily = if (!isUser && msg.text.contains("```"))
                                        FontFamily.Monospace else FontFamily.Default
                                )
                                if (!isUser) {
                                    val code = remember(msg.text) { extractCodeBlock(msg.text) }
                                    if (code != null) {
                                        Spacer(Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = { applyConfirm = code },
                                                enabled = tab != null
                                            ) {
                                                Icon(Icons.Filled.Check, null,
                                                    modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(5.dp))
                                                Text("Apply to editor")
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    if (tab != null) {
                                                        val sel = tab.value.selection
                                                        val t = tab.value.text
                                                        val start = sel.start.coerceIn(0, t.length)
                                                        val end = sel.end.coerceIn(start, t.length)
                                                        val newText = t.substring(0, start) + code +
                                                            t.substring(end)
                                                        tab.value = TextFieldValue(
                                                            newText,
                                                            selection = androidx.compose.ui.text.TextRange(
                                                                start + code.length
                                                            )
                                                        )
                                                        snack("Inserted into ${tab.name} (unsaved)")
                                                    }
                                                },
                                                enabled = tab != null
                                            ) { Text("Insert at cursor") }
                                            OutlinedButton(onClick = {
                                                clipboard.setText(AnnotatedString(code))
                                                snack("Code copied")
                                            }) {
                                                Icon(Icons.Filled.ContentCopy, null,
                                                    modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(5.dp))
                                                Text("Copy code")
                                            }
                                        }
                                        if (tab == null) {
                                            Spacer(Modifier.height(6.dp))
                                            Text("Open a file to apply this code.",
                                                fontSize = 12.sp, color = Muted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (busy) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp), color = Teal, strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Thinking…", color = Muted)
                        }
                    }
                }
                item { Spacer(Modifier.height(6.dp)) }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().background(Surface1)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                placeholder = { Text("Ask AI about your code…") },
                modifier = Modifier.weight(1f),
                maxLines = 5
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { send(input) },
                enabled = input.isNotBlank() && !busy,
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
            }
        }
    }

    applyConfirm?.let { code ->
        AlertDialog(
            onDismissRequest = { applyConfirm = null },
            title = { Text("Replace file content?") },
            text = {
                Text("The whole content of \"${tab?.name}\" will be replaced with the AI code. " +
                    "It stays unsaved until you tap Save, so you can still discard it.")
            },
            confirmButton = {
                TextButton(onClick = {
                    if (tab != null) {
                        tab.value = TextFieldValue(code)
                        snack("Applied to ${tab.name} — review, then Save")
                    }
                    applyConfirm = null
                }) { Text("Replace") }
            },
            dismissButton = {
                TextButton(onClick = { applyConfirm = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun SettingsPane(
    settings: AiSettings, onSaved: (AiSettings) -> Unit,
    snack: (String) -> Unit, onError: (String) -> Unit
) {
    val scope = rememberAppScope()
    var baseUrl by remember(settings) { mutableStateOf(settings.baseUrl) }
    var apiKey by remember(settings) { mutableStateOf(settings.apiKey) }
    var model by remember(settings) { mutableStateOf(settings.model) }
    var temperature by remember(settings) { mutableStateOf(settings.temperature) }
    var showKey by remember { mutableStateOf(false) }
    var models by remember { mutableStateOf<List<String>>(emptyList()) }
    var showModels by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var working by remember { mutableStateOf(false) }

    fun current() = AiSettings(baseUrl.trim(), apiKey.trim(), model.trim(), temperature)

    fun fetchModels(testOnly: Boolean) {
        if (working) return
        working = true
        status = if (testOnly) "Testing connection…" else "Fetching models…"
        scope.launch {
            try {
                val list = withContext(Dispatchers.IO) { AiClient.fetchModels(current()) }
                models = list
                status = if (list.isEmpty())
                    "Connected, but the provider returned no models. Type the model name manually."
                else "Connected. ${list.size} model(s) available."
                if (!testOnly && list.isNotEmpty()) showModels = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status = null
                onError(
                    (if (testOnly) "Connection test failed.\n\n" else "Could not fetch models.\n\n") +
                        (e.message ?: e.javaClass.simpleName)
                )
            } finally {
                working = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Bg)
            .verticalScroll(rememberScrollState()).imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Your OpenAI-compatible provider",
            fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Text(
            "Works with OpenAI, OpenRouter, Groq, Together, DeepSeek, local Ollama / " +
                "LM Studio, or any endpoint that speaks the OpenAI chat API.",
            color = Muted, fontSize = 13.sp
        )

        OutlinedTextField(
            value = baseUrl, onValueChange = { baseUrl = it },
            label = { Text("Base URL") },
            placeholder = { Text("https://api.openai.com/v1") },
            supportingText = {
                Text("With or without /v1 both work. Local example: http://192.168.1.10:11434/v1")
            },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        AnimatedVisibility(baseUrl.isNotBlank()) {
            Text("Will call: ${AiClient.normalizeBase(baseUrl)}/chat/completions",
                fontSize = 12.sp, color = Teal, fontFamily = FontFamily.Monospace)
        }

        OutlinedTextField(
            value = apiKey, onValueChange = { apiKey = it },
            label = { Text("API key") },
            placeholder = { Text("sk-…") },
            supportingText = {
                Text("Stored encrypted on this phone only (Android Keystore). Never sent anywhere except your provider.")
            },
            singleLine = true,
            visualTransformation = if (showKey) VisualTransformation.None
                else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showKey = !showKey }) {
                    Icon(
                        if (showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (showKey) "Hide key" else "Show key"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = model, onValueChange = { model = it },
                label = { Text("Model") },
                placeholder = { Text("gpt-4o-mini") },
                singleLine = true, modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = { fetchModels(testOnly = false) }, enabled = !working) {
                Text("Fetch models")
            }
        }
        if (models.isNotEmpty()) {
            TextButton(onClick = { showModels = true }) {
                Text("Pick from ${models.size} fetched model(s)")
            }
        }

        Column {
            Text("Temperature: ${String.format("%.2f", temperature)}", fontSize = 14.sp)
            Slider(
                value = temperature, onValueChange = { temperature = it },
                valueRange = 0f..2f, steps = 39
            )
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Precise", fontSize = 11.sp, color = Muted)
                Text("Creative", fontSize = 11.sp, color = Muted)
            }
        }

        status?.let {
            Card(colors = CardDefaults.cardColors(containerColor = Surface2),
                modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    if (working) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp),
                            color = Teal, strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                    } else {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = Teal)
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(it, fontSize = 13.sp)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { onSaved(current()) },
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Icon(Icons.Filled.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Save settings")
            }
            OutlinedButton(
                onClick = { fetchModels(testOnly = true) },
                enabled = !working,
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Test connection")
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Surface1),
            modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Privacy", fontWeight = FontWeight.Bold)
                Text(
                    "• Your API key stays on this device, encrypted.\n" +
                        "• Code is sent only to the provider above, only when you ask the AI.\n" +
                        "• Folder access uses Android's picker — the app has no broad storage permission.",
                    color = Muted, fontSize = 13.sp
                )
            }
        }
        Spacer(Modifier.height(20.dp))
    }

    if (showModels) {
        AlertDialog(
            onDismissRequest = { showModels = false },
            title = { Text("Choose a model") },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth().height(380.dp)) {
                    items(models) { m ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clickable { model = m; showModels = false }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(m, modifier = Modifier.weight(1f), fontSize = 14.sp)
                            if (m == model) Icon(Icons.Filled.Check, null, tint = Teal)
                        }
                        HorizontalDivider(color = Surface2)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showModels = false }) { Text("Close") }
            }
        )
    }
}
