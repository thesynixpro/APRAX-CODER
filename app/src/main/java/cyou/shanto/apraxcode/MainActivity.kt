            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(50))
                        .background(Violet.copy(alpha = 0.16f))
                        .border(1.dp, Violet.copy(alpha = 0.4f), RoundedCornerShape(50))
                        .padding(horizontal = 11.dp, vertical = 4.dp)
                ) {
                    Text(languageOf(tab.name), fontSize = 12.sp, color = Color(0xFFC4B5FD),
                        fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    if (tab.dirty) "Unsaved changes" else "Saved",
                    fontSize = 12.sp, color = if (tab.dirty) Amber else Muted,
                    modifier = Modifier.weight(1f)
                )
                GradientButton("Save", Icons.Filled.Save, enabled = tab.dirty, compact = true) { onSave(tab) }
            }
            HorizontalDivider(color = CardBorder)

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
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Comment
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
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Bg = Color(0xFF070B12)
private val Surface1 = Color(0xFF0E1622)
private val Surface2 = Color(0xFF162233)
private val CardBorder = Color(0xFF22314A)
private val Teal = Color(0xFF2DD4BF)
private val Sky = Color(0xFF38BDF8)
private val Violet = Color(0xFF8B5CF6)
private val Amber = Color(0xFFFBBF24)
private val RedSoft = Color(0xFFF87171)
private val Muted = Color(0xFF94A3B8)
private val TextMain = Color(0xFFF1F5F9)

private val AccentBrush = Brush.linearGradient(listOf(Teal, Sky, Violet))
private val HeaderBrush = Brush.horizontalGradient(
    listOf(Color(0xFF0B1B2A), Color(0xFF0E1622), Color(0xFF131A30))
)
private val UserBubbleBrush = Brush.linearGradient(
    listOf(Color(0xFF0F766E), Color(0xFF155E75), Color(0xFF3730A3))
)

private val AppColors = darkColorScheme(
    primary = Teal,
    onPrimary = Color(0xFF04211C),
    secondary = Sky,
    tertiary = Violet,
    background = Bg,
    onBackground = TextMain,
    surface = Surface1,
    onSurface = TextMain,
    surfaceVariant = Surface2,
    onSurfaceVariant = Muted,
    outline = CardBorder,
    error = RedSoft
)

fun formatElapsed(ms: Long): String {
    val sec = ms / 1000.0
    return if (sec < 60) String.format("%.1fs", sec)
    else String.format("%dm %02ds", (sec / 60).toInt(), (sec % 60).toInt())
}

fun formatCount(n: Int): String = String.format("%,d", n)

/** Gradient primary button used across the app. */
@Composable
fun GradientButton(
    text: String, icon: ImageVector? = null, enabled: Boolean = true,
    compact: Boolean = false,
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (enabled) AccentBrush else Brush.linearGradient(listOf(Surface2, Surface2)))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = if (compact) 14.dp else 20.dp, vertical = if (compact) 7.dp else 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null,
                    tint = if (enabled) Color.White else Muted, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, color = if (enabled) Color.White else Muted,
                fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

/** Small rounded icon tile with a tinted background. */
@Composable
fun IconChip(icon: ImageVector, tint: Color, size: Int = 40) {
    Box(
        modifier = Modifier.size(size.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = 0.14f))
            .border(1.dp, tint.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint,
            modifier = Modifier.size((size * 0.55f).toInt().dp))
    }
}

/**
 * Live state of one AI request, hoisted to AppRoot so the step timeline and
 * streaming text survive tab switches (AiPane leaves the composition).
 * Stage: 0 preparing, 1 connecting, 2 waiting for first token,
 * 3 receiving, 4 done, 5 error, 6 cancelled.
 */
class AiActivityState {
    var visible by mutableStateOf(false)
    var stage by mutableStateOf(0)
    var contextLabel by mutableStateOf("")
    var connectLabel by mutableStateOf("")
    var fallbackNote by mutableStateOf<String?>(null)
    var errorText by mutableStateOf<String?>(null)
    var summary by mutableStateOf<String?>(null)
    var streamText by mutableStateOf("")
    var receivedChars by mutableStateOf(0)
    var startedAt by mutableStateOf(0L)
    var elapsedMs by mutableStateOf(0L)
    var failedStage by mutableStateOf(2)
    var call: AiStreamCall? = null
    var job: Job? = null
}

enum class Screen(val label: String, val icon: ImageVector) {
    Files("Files", Icons.Filled.FolderOpen),
    Editor("Code", Icons.Filled.Code),
    Ai("AI", Icons.Filled.AutoAwesome),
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
    val aiActivity = remember { AiActivityState() }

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
                Box(modifier = Modifier.fillMaxWidth().background(HeaderBrush)) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        ),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(AccentBrush),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Code, contentDescription = null,
                                        tint = Color.White, modifier = Modifier.size(21.dp))
                                }
                                Spacer(Modifier.width(11.dp))
                                Column {
                                    Text("Aprax Code", fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp, color = TextMain)
                                    Text(
                                        when (screen) {
                                            Screen.Files -> stack.joinToString(" / ") { it.second }
                                                .ifBlank { "Pick a folder to start coding" }
                                            Screen.Editor -> currentTab?.let {
                                                it.name + if (it.dirty) "  \u2022  unsaved" else ""
                                            } ?: "No file open"
                                            Screen.Ai -> if (aiBusy) "AI is working\u2026"
                                                else settings.model.ifBlank { "Set up your AI provider" }
                                            Screen.Settings -> "OpenAI-compatible provider"
                                        },
                                        fontSize = 12.sp, color = Muted,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        },
                        actions = {
                            if (screen == Screen.Ai && aiBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp).padding(end = 4.dp),
                                    color = Teal, strokeWidth = 2.dp
                                )
                            }
                            if (screen == Screen.Editor && currentTab != null) {
                                IconButton(onClick = { saveTab(currentTab) },
                                    enabled = currentTab.dirty) {
                                    Icon(Icons.Filled.Save, contentDescription = "Save",
                                        tint = if (currentTab.dirty) Teal else Muted)
                                }
                            }
                            if (screen == Screen.Files && rootUri != null) {
                                IconButton(onClick = { refreshFiles() }) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh",
                                        tint = Muted)
                                }
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (!wide) {
                    NavigationBar(containerColor = Surface1, tonalElevation = 0.dp) {
                        Screen.values().forEach { s ->
                            NavigationBarItem(
                                selected = screen == s,
                                onClick = { screen = s },
                                icon = { Icon(s.icon, contentDescription = s.label) },
                                label = { Text(s.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Teal,
                                    selectedTextColor = Teal,
                                    indicatorColor = Teal.copy(alpha = 0.16f),
                                    unselectedIconColor = Muted,
                                    unselectedTextColor = Muted
                                )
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
                                label = { Text(s.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Teal,
                                    selectedTextColor = Teal,
                                    indicatorColor = Teal.copy(alpha = 0.16f),
                                    unselectedIconColor = Muted,
                                    unselectedTextColor = Muted
                                )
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
                            chat = chat, aiBusy = aiBusy, aiActivity = aiActivity,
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
                                chat = chat, aiBusy = aiBusy, aiActivity = aiActivity,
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
    aiActivity: AiActivityState,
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
                activity = aiActivity, animMs = animMs,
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
                Box(
                    modifier = Modifier.size(96.dp).clip(CircleShape)
                        .background(AccentBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Code, contentDescription = null,
                        tint = Color.White, modifier = Modifier.size(48.dp))
                }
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
                GradientButton(
                    text = if (folderLost) "Pick folder again" else "Pick a folder",
                    icon = Icons.Filled.FolderOpen,
                    onClick = onPickFolder
                )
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                stack.forEachIndexed { i, (_, name) ->
                    val last = i == stack.lastIndex
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(50))
                            .background(if (last) Teal.copy(alpha = 0.16f) else Surface2)
                            .border(1.dp, if (last) Teal.copy(alpha = 0.4f) else CardBorder,
                                RoundedCornerShape(50))
                            .clickable { onBreadcrumb(i) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(name, color = if (last) Teal else Muted,
                            fontWeight = if (last) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp, maxLines = 1)
                    }
                    if (!last) Icon(Icons.Filled.ChevronRight, contentDescription = null,
                        tint = Muted, modifier = Modifier.size(16.dp))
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
        HorizontalDivider(color = CardBorder)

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
                    IconChip(Icons.Filled.FolderOpen, Amber, size = 64)
                    Spacer(Modifier.height(10.dp))
                    Text("This folder is empty.", color = Muted)
                    Text("Tap + to create your first file.", color = Muted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entries, key = { it.documentId }) { node ->
                        val (icon, tint) = fileIcon(node)
                        var menu by remember(node.documentId) { mutableStateOf(false) }
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Surface1)
                                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                                .clickable {
                                    if (node.isDirectory) onNavigate(node) else onOpenFile(node)
                                }
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconChip(icon, tint, size = 42)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(node.name, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    fontSize = 15.sp, fontWeight = FontWeight.Medium)
                                Text(
                                    if (node.isDirectory) "Folder"
                                    else listOf(languageOf(node.name), SafRepo.formatSize(node.size))
                                        .filter { it.isNotBlank() }.joinToString("  \u2022  "),
                                    fontSize = 12.sp, color = Muted
                                )
                            }
                            if (node.isDirectory) {
                                Icon(Icons.Filled.ChevronRight, contentDescription = null,
                                    tint = Muted, modifier = Modifier.size(20.dp))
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
                Box(
                    modifier = Modifier.size(88.dp).clip(CircleShape)
                        .background(AccentBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Code, contentDescription = null,
                        tint = Color.White, modifier = Modifier.size(44.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("No file open", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Open a file from your folder to start coding.",
                    color = Muted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(18.dp))
                GradientButton("Browse files", Icons.Filled.FolderOpen, onClick = goFiles)
            }
            return@Column
        }

        // Tabs
        Row(
            modifier = Modifier.fillMaxWidth().background(Surface1)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { i, t ->
                val selected = i == activeTab
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (selected) Teal.copy(alpha = 0.16f) else Surface2
                        )
                        .border(1.dp,
                            if (selected) Teal.copy(alpha = 0.55f) else CardBorder,
                            RoundedCornerShape(50))
                        .clickable { onSelectTab(i) }
                        .padding(start = 14.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (t.dirty) {
                        Box(
                            modifier = Modifier.size(7.dp)
                                .background(Amber, CircleShape)
                        )
                        Spacer(Modifier.width(7.dp))
                    }
                    Text(t.name, fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) Teal else Muted, maxLines = 1)
                    IconButton(
                        onClick = { if (t.dirty) closeConfirm = i else onCloseTab(i) },
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close tab",
                            tint = Muted, modifier = Modifier.size(15.dp))
                    }
                }
            }
        }
        HorizontalDivider(color = CardBorder)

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
                modifier = Modifier.weight(1f).fillMaxWidth()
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
            Row(
                modifier = Modifier.fillMaxWidth().background(Surface1)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(8.dp).background(
                    if (tab.dirty) Amber else Teal, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(
                    "${languageOf(tab.name)}  \u2022  $lineCount lines  \u2022  " +
                        "${formatCount(tab.value.text.length)} chars",
                    fontSize = 11.sp, color = Muted, modifier = Modifier.weight(1f)
                )
                Text(if (tab.dirty) "Unsaved" else "Saved",
                    fontSize = 11.sp, color = if (tab.dirty) Amber else Teal,
                    fontWeight = FontWeight.Bold)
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

// --------------------------------------------------------------- AI pane

data class MsgSegment(val isCode: Boolean, val lang: String, val text: String)

fun parseSegments(markdown: String): List<MsgSegment> {
    val regex = Regex("```([A-Za-z0-9_+-]*)\\n(.*?)```", RegexOption.DOT_MATCHES_ALL)
    val out = mutableListOf<MsgSegment>()
    var last = 0
    for (m in regex.findAll(markdown)) {
        if (m.range.first > last) {
            val t = markdown.substring(last, m.range.first).trim()
            if (t.isNotEmpty()) out += MsgSegment(false, "", t)
        }
        out += MsgSegment(true, m.groupValues[1].ifBlank { "code" },
            m.groupValues[2].trimEnd('\n'))
        last = m.range.last + 1
    }
    if (last < markdown.length) {
        val t = markdown.substring(last).trim()
        if (t.isNotEmpty()) out += MsgSegment(false, "", t)
    }
    if (out.isEmpty()) out += MsgSegment(false, "", markdown)
    return out
}

@Composable
fun TypingDots(animMs: Int) {
    if (animMs == 0) {
        Text("...", color = Teal, fontWeight = FontWeight.Bold)
        return
    }
    val transition = rememberInfiniteTransition(label = "typing")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "typingPhase"
    )
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        for (i in 0..2) {
            val d = phase - i
            val dist = if (d < 0) -d else d
            val alpha = (1.1f - dist * 0.55f).coerceIn(0.25f, 1f)
            Box(
                modifier = Modifier.size(7.dp)
                    .background(Teal.copy(alpha = alpha), CircleShape)
            )
        }
    }
}

/** state: 0 pending, 1 active, 2 done, 3 error, 4 cancelled */
@Composable
fun StepRow(state: Int, title: String, detail: String, animMs: Int, last: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(26.dp).clip(CircleShape)
                    .background(
                        when (state) {
                            2 -> Teal.copy(alpha = 0.18f)
                            1 -> Sky.copy(alpha = 0.18f)
                            3 -> RedSoft.copy(alpha = 0.18f)
                            4 -> Amber.copy(alpha = 0.18f)
                            else -> Surface2
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                when (state) {
                    2 -> Icon(Icons.Filled.Check, contentDescription = null,
                        tint = Teal, modifier = Modifier.size(15.dp))
                    1 -> CircularProgressIndicator(modifier = Modifier.size(15.dp),
                        color = Sky, strokeWidth = 2.dp)
                    3 -> Icon(Icons.Filled.Close, contentDescription = null,
                        tint = RedSoft, modifier = Modifier.size(15.dp))
                    4 -> Icon(Icons.Filled.Stop, contentDescription = null,
                        tint = Amber, modifier = Modifier.size(13.dp))
                    else -> Box(modifier = Modifier.size(7.dp)
                        .background(Muted, CircleShape))
                }
            }
            if (!last) {
                Box(modifier = Modifier.width(2.dp).height(16.dp)
                    .background(if (state == 2) Teal.copy(alpha = 0.5f) else CardBorder))
            }
        }
        Spacer(Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f).padding(bottom = if (last) 0.dp else 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontSize = 14.sp,
                    fontWeight = if (state == 1) FontWeight.Bold else FontWeight.Medium,
                    color = when (state) {
                        0 -> Muted
                        3 -> RedSoft
                        4 -> Amber
                        else -> TextMain
                    })
                if (state == 1) {
                    Spacer(Modifier.width(9.dp))
                    TypingDots(animMs)
                }
            }
            if (detail.isNotBlank()) {
                Text(detail, fontSize = 12.sp, color = Muted)
            }
        }
    }
}

@Composable
fun AiActivityCard(activity: AiActivityState, busy: Boolean, animMs: Int, onCancel: () -> Unit) {
    val stage = activity.stage
    fun stepState(index: Int): Int = when {
        stage == 4 -> 2
        stage == 5 -> when {
            index < activity.failedStage -> 2
            index == activity.failedStage -> 3
            else -> 0
        }
        stage == 6 -> when {
            index < activity.failedStage -> 2
            index == activity.failedStage -> 4
            else -> 0
        }
        index < stage -> 2
        index == stage -> 1
        else -> 0
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Surface1),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconChip(Icons.Filled.Bolt, Teal, size = 34)
                Spacer(Modifier.width(10.dp))
                Text("AI activity", fontWeight = FontWeight.Bold, fontSize = 15.sp,
                    modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(50))
                        .background(Surface2)
                        .border(1.dp, CardBorder, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, contentDescription = null,
                            tint = Muted, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(formatElapsed(activity.elapsedMs), fontSize = 12.sp,
                            color = Muted, fontFamily = FontFamily.Monospace)
                    }
                }
                if (busy) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(50))
                            .background(RedSoft.copy(alpha = 0.14f))
                            .border(1.dp, RedSoft.copy(alpha = 0.45f), RoundedCornerShape(50))
                            .clickable { onCancel() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Stop, contentDescription = "Cancel",
                                tint = RedSoft, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Cancel", color = RedSoft, fontSize = 13.sp,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            StepRow(stepState(0), "Preparing context", activity.contextLabel, animMs)
            StepRow(stepState(1), "Connecting", activity.connectLabel, animMs)
            StepRow(stepState(2), "Waiting for first token",
                if (stage == 2) "Model is thinking" else "", animMs)
            StepRow(stepState(3), "Receiving response",
                if (activity.receivedChars > 0)
                    "${formatCount(activity.receivedChars)} chars received"
                else "Tokens will stream in live below", animMs)
            StepRow(
                stepState(4),
                when (stage) {
                    4 -> "Done"
                    5 -> "Failed"
                    6 -> "Cancelled"
                    else -> "Finishing"
                },
                activity.summary ?: "", animMs, last = true
            )
            activity.fallbackNote?.let { note ->
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(Amber.copy(alpha = 0.10f))
                        .border(1.dp, Amber.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Warning, contentDescription = null,
                        tint = Amber, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(note, fontSize = 12.sp, color = Color(0xFFFDE68A))
                }
            }
            activity.errorText?.let { err ->
                Spacer(Modifier.height(10.dp))
                Text(err, fontSize = 13.sp, color = RedSoft)
            }
        }
    }
}

@Composable
fun CodeBlockCard(code: String, lang: String, onCopy: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0A0F16))
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Surface2)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Code, contentDescription = null,
                tint = Teal, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(7.dp))
            Text(lang, fontSize = 12.sp, color = Muted,
                fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
            IconButton(onClick = { onCopy(code) }, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy code",
                    tint = Muted, modifier = Modifier.size(16.dp))
            }
        }
        Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            Text(code, fontSize = 13.sp, fontFamily = FontFamily.Monospace,
                color = Color(0xFFE2E8F0),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
        }
    }
}

@Composable
fun AssistantBubble(
    text: String, model: String, streaming: Boolean, animMs: Int,
    hasTab: Boolean,
    onApply: (String) -> Unit, onInsert: (String) -> Unit, onCopy: (String) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.size(34.dp).clip(CircleShape).background(AccentBrush),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null,
                tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("AI", fontSize = 12.sp, color = Teal, fontWeight = FontWeight.Bold)
                if (model.isNotBlank()) {
                    Text("  •  $model", fontSize = 11.sp, color = Muted,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (streaming) {
                    Spacer(Modifier.width(8.dp))
                    TypingDots(animMs)
                }
            }
            Spacer(Modifier.height(5.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Surface1),
                shape = RoundedCornerShape(
                    topStart = 4.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    if (text.isBlank()) {
                        Text("Waiting for the model…", color = Muted, fontSize = 14.sp)
                    } else {
                        parseSegments(text).forEach { seg ->
                            if (seg.isCode) CodeBlockCard(seg.text, seg.lang, onCopy)
                            else Text(seg.text, fontSize = 14.sp, color = TextMain)
                        }
                        if (streaming) {
                            Text("▍", color = Teal, fontSize = 14.sp)
                        }
                    }
                }
            }
            if (!streaming) {
                val code = remember(text) { extractCodeBlock(text) }
                if (code != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GradientButton("Apply to editor", Icons.Filled.Check,
                            enabled = hasTab, compact = true) { onApply(code) }
                        OutlinedButton(onClick = { onInsert(code) }, enabled = hasTab) {
                            Text("Insert at cursor")
                        }
                        OutlinedButton(onClick = { onCopy(code) }) {
                            Icon(Icons.Filled.ContentCopy, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Copy code")
                        }
                    }
                    if (!hasTab) {
                        Spacer(Modifier.height(5.dp))
                        Text("Open a file to apply this code.", fontSize = 12.sp, color = Muted)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickAction(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(50))
            .background(Surface1)
            .border(1.dp, if (enabled) Teal.copy(alpha = 0.35f) else CardBorder,
                RoundedCornerShape(50))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null,
                tint = if (enabled) Teal else Muted, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(7.dp))
            Text(label, fontSize = 13.sp, color = if (enabled) TextMain else Muted,
                fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun AiPane(
    settings: AiSettings, tab: TabState?,
    chat: MutableList<ChatMsg>, busy: Boolean, onBusy: (Boolean) -> Unit,
    activity: AiActivityState, animMs: Int,
    goSettings: () -> Unit, snack: (String) -> Unit
) {
    val scope = rememberAppScope()
    val clipboard = LocalClipboardManager.current
    var input by remember { mutableStateOf("") }
    var includeFile by remember { mutableStateOf(true) }
    var applyConfirm by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    // Live elapsed timer while a request runs.
    LaunchedEffect(busy) {
        while (busy) {
            if (activity.startedAt > 0) {
                activity.elapsedMs = System.currentTimeMillis() - activity.startedAt
            }
            delay(200)
        }
    }

    val itemCount = chat.size + (if (activity.visible) 1 else 0) +
        (if (busy && activity.streamText.isNotEmpty()) 1 else 0) + 1
    LaunchedEffect(chat.size, activity.stage, activity.streamText.length / 600) {
        if (itemCount > 1) listState.animateScrollToItem(itemCount - 1)
    }

    fun cancelAi() {
        activity.call?.cancel()
        activity.job?.cancel()
    }

    fun send(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || busy) return
        input = ""
        chat.add(ChatMsg("user", trimmed))

        val fileChars = if (includeFile && tab != null)
            minOf(tab.value.text.length, 30_000) else 0
        activity.visible = true
        activity.stage = 0
        activity.failedStage = 2
        activity.contextLabel = if (includeFile && tab != null)
            "${tab.name} • ${formatCount(fileChars)} chars of context"
        else "No file context"
        val host = AiClient.normalizeBase(settings.baseUrl)
            .substringAfter("://").substringBefore("/")
        activity.connectLabel = listOf(host, settings.model)
            .filter { it.isNotBlank() }.joinToString(" • ")
        activity.fallbackNote = null
        activity.errorText = null
        activity.summary = null
        activity.streamText = ""
        activity.receivedChars = 0
        activity.startedAt = System.currentTimeMillis()
        activity.elapsedMs = 0
        onBusy(true)

        fun markCancelled() {
            activity.failedStage = activity.stage.coerceIn(0, 3)
            activity.stage = 6
            activity.elapsedMs = System.currentTimeMillis() - activity.startedAt
            activity.summary = "Cancelled after ${formatElapsed(activity.elapsedMs)}" +
                if (activity.receivedChars > 0)
                    " • ${formatCount(activity.receivedChars)} chars received" else ""
            val partial = activity.streamText
            if (partial.isNotBlank()) {
                chat.add(ChatMsg("assistant", partial + "\n\n[Cancelled by you]"))
            }
            activity.streamText = ""
        }

        val job = scope.launch {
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
                val system = "You are a senior coding assistant inside a mobile code editor. " +
                    "Be concise and practical. When you provide code, put the complete " +
                    "code in a single fenced code block so the user can apply it to the " +
                    "editor with one tap. Explain briefly outside the code block."
                activity.stage = 1
                val call = AiStreamCall()
                activity.call = call
                val sb = StringBuilder()
                var lastUi = 0L
                var usedFallback = false
                val reply: String = try {
                    withContext(Dispatchers.IO) {
                        AiClient.chatStream(
                            settings, system = system, user = userContent, call = call,
                            onConnected = { activity.stage = 2 },
                            onFirstToken = { activity.stage = 3 },
                            onDelta = { delta ->
                                synchronized(sb) { sb.append(delta) }
                                val now = System.currentTimeMillis()
                                if (now - lastUi >= 80) {
                                    lastUi = now
                                    activity.streamText = synchronized(sb) { sb.toString() }
                                    activity.receivedChars = sb.length
                                }
                            }
                        )
                    }
                } catch (e: StreamUnavailableException) {
                    if (call.cancelled) throw CancellationException()
                    usedFallback = true
                    activity.fallbackNote =
                        "Streaming unavailable (${e.message ?: "provider error"}). " +
                            "Retrying without streaming — the full reply will appear at once."
                    activity.stage = 2
                    synchronized(sb) { sb.setLength(0) }
                    activity.streamText = ""
                    activity.receivedChars = 0
                    withContext(Dispatchers.IO) {
                        AiClient.chat(settings, system = system, user = userContent, call = call)
                    }
                }
                if (call.cancelled) throw CancellationException()
                activity.streamText = reply
                activity.receivedChars = reply.length
                activity.stage = 4
                activity.elapsedMs = System.currentTimeMillis() - activity.startedAt
                activity.summary = "Done in ${formatElapsed(activity.elapsedMs)}" +
                    " • ${formatCount(reply.length)} chars" +
                    if (usedFallback) " • non-streaming" else " • streamed live"
                chat.add(ChatMsg("assistant", reply))
                activity.streamText = ""
            } catch (e: CancellationException) {
                markCancelled()
                throw e
            } catch (e: InterruptedException) {
                if (activity.call?.cancelled == true) markCancelled()
                else {
                    activity.failedStage = activity.stage.coerceIn(0, 3)
                    activity.stage = 5
                    activity.errorText = e.message ?: "Interrupted"
                }
            } catch (e: Exception) {
                if (activity.call?.cancelled == true) {
                    markCancelled()
                } else {
                    activity.failedStage = activity.stage.coerceIn(0, 3)
                    activity.stage = 5
                    activity.elapsedMs = System.currentTimeMillis() - activity.startedAt
                    activity.summary = "Failed after ${formatElapsed(activity.elapsedMs)}"
                    activity.errorText = e.message ?: e.javaClass.simpleName
                    val partial = activity.streamText
                    if (partial.isNotBlank()) {
                        chat.add(ChatMsg("assistant", partial))
                        activity.streamText = ""
                    }
                    chat.add(
                        ChatMsg(
                            "assistant",
                            "Could not get a reply from your provider.\n\n" +
                                (e.message ?: e.javaClass.simpleName) +
                                "\n\nCheck Settings: base URL, API key and model name."
                        )
                    )
                }
            } finally {
                onBusy(false)
                activity.call = null
            }
        }
        activity.job = job
    }

    Column(modifier = Modifier.fillMaxSize().background(Bg).imePadding()) {
        if (settings.model.isBlank() || settings.baseUrl.isBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                colors = CardDefaults.cardColors(containerColor = Surface1),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Teal.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconChip(Icons.Filled.AutoAwesome, Teal, size = 42)
                        Spacer(Modifier.width(12.dp))
                        Text("Connect your AI provider",
                            fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Aprax Code works with any OpenAI-compatible provider — OpenAI, " +
                            "OpenRouter, Groq, Together, a local Ollama / LM Studio, and more. " +
                            "Add your base URL, API key and model to start.",
                        color = Muted, fontSize = 14.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    GradientButton("Open AI settings", Icons.Filled.Settings,
                        onClick = goSettings)
                }
            }
        }

        // Quick actions
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickAction(Icons.Filled.Lightbulb, "Explain code", tab != null && !busy) {
                send("Explain this code simply, step by step.")
            }
            QuickAction(Icons.Filled.BugReport, "Fix / improve", tab != null && !busy) {
                send("Find bugs and improve this code. Return the complete fixed file " +
                    "in one fenced code block, then briefly list what you changed.")
            }
            QuickAction(Icons.Filled.Comment, "Add comments", tab != null && !busy) {
                send("Add clear comments and documentation to this code. Return the " +
                    "complete file in one fenced code block.")
            }
            QuickAction(Icons.Filled.AutoAwesome, "Generate code…", !busy) {
                input = "Write code that "
            }
            if (chat.isNotEmpty()) {
                QuickAction(Icons.Filled.Delete, "Clear chat", !busy) {
                    chat.clear()
                    activity.visible = false
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Surface1)
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Description, contentDescription = null,
                tint = if (tab != null) Sky else Muted, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                if (tab != null) "Include ${tab.name} as context"
                else "No file open — AI has no file context",
                fontSize = 13.sp, color = Muted, modifier = Modifier.weight(1f),
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Switch(
                checked = includeFile && tab != null,
                onCheckedChange = { includeFile = it },
                enabled = tab != null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Teal,
                    uncheckedThumbColor = Muted,
                    uncheckedTrackColor = Surface2
                )
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (chat.isEmpty() && !busy && !activity.visible) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(84.dp).clip(CircleShape)
                            .background(AccentBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(42.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Your AI coding partner", fontSize = 19.sp,
                        fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(7.dp))
                    Text("Ask it to explain, fix or write code. You will see every " +
                        "step live, and the reply streams in as it is written.",
                        color = Muted, textAlign = TextAlign.Center, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Your code is only sent to your own provider, only when you ask.",
                        color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(chat) { msg ->
                    if (msg.role == "user") {
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End) {
                            Column(
                                modifier = Modifier.fillMaxWidth(0.85f)
                                    .clip(RoundedCornerShape(
                                        topStart = 18.dp, topEnd = 18.dp,
                                        bottomEnd = 4.dp, bottomStart = 18.dp))
                                    .background(UserBubbleBrush)
                                    .padding(horizontal = 14.dp, vertical = 11.dp)
                            ) {
                                Text("You", fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(3.dp))
                                Text(msg.text, fontSize = 14.sp, color = Color.White)
                            }
                        }
                    } else {
                        AssistantBubble(
                            text = msg.text, model = settings.model,
                            streaming = false, animMs = animMs, hasTab = tab != null,
                            onApply = { applyConfirm = it },
                            onInsert = { code ->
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
                            onCopy = { code ->
                                clipboard.setText(AnnotatedString(code))
                                snack("Code copied")
                            }
                        )
                    }
                }
                if (activity.visible) {
                    item {
                        AiActivityCard(activity, busy, animMs) { cancelAi() }
                    }
                }
                if (busy && activity.streamText.isNotEmpty()) {
                    item {
                        AssistantBubble(
                            text = activity.streamText, model = settings.model,
                            streaming = true, animMs = animMs, hasTab = tab != null,
                            onApply = {}, onInsert = {},
                            onCopy = { code ->
                                clipboard.setText(AnnotatedString(code))
                                snack("Code copied")
                            }
                        )
                    }
                }
                item { Spacer(Modifier.height(2.dp)) }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().background(Surface1)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                placeholder = { Text("Ask AI about your code…") },
                modifier = Modifier.weight(1f),
                maxLines = 5,
                shape = RoundedCornerShape(24.dp)
            )
            Spacer(Modifier.width(10.dp))
            if (busy) {
                Box(
                    modifier = Modifier.size(52.dp).clip(CircleShape)
                        .background(RedSoft.copy(alpha = 0.16f))
                        .border(1.dp, RedSoft.copy(alpha = 0.55f), CircleShape)
                        .clickable { cancelAi() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = "Cancel request",
                        tint = RedSoft, modifier = Modifier.size(24.dp))
                }
            } else {
                val canSend = input.isNotBlank()
                Box(
                    modifier = Modifier.size(52.dp).clip(CircleShape)
                        .background(
                            if (canSend) AccentBrush
                            else Brush.linearGradient(listOf(Surface2, Surface2))
                        )
                        .clickable(enabled = canSend) { send(input) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send",
                        tint = if (canSend) Color.White else Muted,
                        modifier = Modifier.size(23.dp))
                }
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconChip(Icons.Filled.AutoAwesome, Teal, size = 46)
            Spacer(Modifier.width(13.dp))
            Column {
                Text("Your AI provider", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Any OpenAI-compatible endpoint", fontSize = 13.sp, color = Muted)
            }
        }
        Text(
            "Works with OpenAI, OpenRouter, Groq, Together, DeepSeek, local Ollama / " +
                "LM Studio, or any endpoint that speaks the OpenAI chat API. " +
                "Replies stream in live, step by step.",
            color = Muted, fontSize = 13.sp
        )

        // Provider card
        Card(
            colors = CardDefaults.cardColors(containerColor = Surface1),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Link, contentDescription = null,
                        tint = Sky, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(9.dp))
                    Text("Connection", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                OutlinedTextField(
                    value = baseUrl, onValueChange = { baseUrl = it },
                    label = { Text("Base URL") },
                    placeholder = { Text("https://api.openai.com/v1") },
                    supportingText = {
                        Text("With or without /v1 both work. Local example: http://192.168.1.10:11434/v1")
                    },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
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
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }

        // Model card
        Card(
            colors = CardDefaults.cardColors(containerColor = Surface1),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Tune, contentDescription = null,
                        tint = Violet, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(9.dp))
                    Text("Model", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = model, onValueChange = { model = it },
                        label = { Text("Model") },
                        placeholder = { Text("gpt-4o-mini") },
                        singleLine = true, modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = { fetchModels(testOnly = false) },
                        enabled = !working, shape = RoundedCornerShape(14.dp)) {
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
            }
        }

        status?.let {
            Card(colors = CardDefaults.cardColors(containerColor = Surface2),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    if (working) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp),
                            color = Teal, strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                    } else {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Teal)
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(it, fontSize = 13.sp)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GradientButton("Save settings", Icons.Filled.Save,
                modifier = Modifier.weight(1f)) { onSaved(current()) }
            OutlinedButton(
                onClick = { fetchModels(testOnly = true) },
                enabled = !working,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Test connection")
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = Surface1),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = null,
                        tint = Teal, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(9.dp))
                    Text("Privacy", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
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
