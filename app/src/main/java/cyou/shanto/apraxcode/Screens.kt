package cyou.shanto.apraxcode

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

// ------------------------------------------------------- Settings sub-UI
// Clozed-style grouped settings: pastel icon tiles, white cards, rust
// accents. Original implementation in our theme palette.

@Composable
fun SettingsNavRow(
    icon: ImageVector, tint: Color, title: String, subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint,
                modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                color = TextMain)
            Text(subtitle, fontSize = 12.sp, color = Muted, maxLines = 2)
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null,
            tint = Muted, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun SubScreenHeader(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back", tint = TextMain)
        }
        Text(title, fontFamily = DisplayFont, fontSize = 28.sp,
            fontWeight = FontWeight.Medium, color = Teal, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun CreamCard(content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Surface1),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) { content() }
    }
}

@Composable
fun PeachButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(50))
            .background(Teal.copy(alpha = 0.18f))
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = Teal,
                modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(6.dp))
            Text(text, color = Teal, fontWeight = FontWeight.Bold,
                fontSize = 14.sp)
        }
    }
}

@Composable
fun RustToggle(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked, onCheckedChange = onChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White, checkedTrackColor = Teal,
            uncheckedThumbColor = Muted, uncheckedTrackColor = Surface2
        )
    )
}

@Composable
fun SegmentedRow(
    options: List<Pair<String, String>>, selected: String,
    onPick: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface2)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (id, label) ->
            val isSel = selected == id
            Box(
                modifier = Modifier.weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        if (isSel) Teal.copy(alpha = 0.20f)
                        else Color.Transparent)
                    .clickable { onPick(id) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isSel) {
                        Icon(Icons.Filled.Check, contentDescription = null,
                            tint = Teal, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(label, fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSel) Teal else Muted, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun SectionBarLabel(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.width(4.dp).height(18.dp)
                .clip(RoundedCornerShape(2.dp)).background(Teal)
        )
        Spacer(Modifier.width(9.dp))
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.Bold,
            color = TextMain)
    }
}

// --------------------------------------------------- AI models & providers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProvidersScreen(
    state: ProvidersState,
    onChange: (ProvidersState) -> Unit,
    snack: (String) -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberAppScope()
    var showCatalog by remember { mutableStateOf(false) }
    var catalogSearch by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<ProviderConfig?>(null) }
    var showCustom by remember { mutableStateOf(false) }
    var keysFor by remember { mutableStateOf<String?>(null) }
    var fetching by remember { mutableStateOf<String?>(null) }
    var modelsFor by remember { mutableStateOf<Pair<ProviderConfig, List<String>>?>(null) }
    var showAddFallback by remember { mutableStateOf(false) }
    var confirmExport by remember { mutableStateOf<String?>(null) } // export|share

    fun updateProvider(p: ProviderConfig) {
        onChange(state.copy(providers = state.providers.map {
            if (it.id == p.id) p else it
        }))
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use {
                            it.write(providersExportJson(state)
                                .toByteArray(Charsets.UTF_8))
                        } ?: throw IllegalStateException("Could not open file")
                    }
                    snack("Providers exported (file contains your API keys)")
                } catch (e: Exception) {
                    onError("Export failed.\n\n${e.message ?: ""}")
                }
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val raw = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.use {
                            String(it.readBytes(), Charsets.UTF_8)
                        } ?: throw IllegalStateException("Could not open file")
                    }
                    val imported = parseProvidersImportJson(raw)
                        ?: throw IllegalStateException("Not a providers backup file")
                    // Regenerate ids so imports never clash with existing.
                    val idMap = mutableMapOf<String, String>()
                    val providers = imported.providers.map { p ->
                        val newId = UUID.randomUUID().toString()
                        idMap[p.id] = newId
                        p.copy(id = newId)
                    }
                    onChange(state.copy(
                        providers = state.providers + providers,
                        fallbackOrder = state.fallbackOrder +
                            imported.fallbackOrder.mapNotNull { f ->
                                idMap[f.providerId]?.let {
                                    f.copy(id = UUID.randomUUID().toString(),
                                        providerId = it)
                                }
                            }
                    ))
                    snack("Imported ${providers.size} provider(s)")
                } catch (e: Exception) {
                    onError("Import failed.\n\n${e.message ?: ""}")
                }
            }
        }
    }

    fun fetchModels(provider: ProviderConfig) {
        if (fetching != null) return
        fetching = provider.id
        scope.launch {
            try {
                val (list, _) = withContext(Dispatchers.IO) {
                    AiClient.fetchModelsWithKey(
                        provider.toAiSettings()
                            .copy(reasoningEffort = state.reasoningEffort),
                        onPoolChanged = { pool ->
                            updateProvider(provider.copy(apiKeys = pool))
                        })
                }
                if (list.isEmpty()) {
                    snack("${provider.name}: connected, no models returned")
                } else {
                    updateProvider(provider.copy(models = list))
                    modelsFor = provider.copy(models = list) to list
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onError("Fetch models failed for ${provider.name}.\n\n" +
                    (e.message ?: e.javaClass.simpleName))
            } finally {
                fetching = null
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("\"Fetch models\" loads new models from a provider.",
            fontSize = 13.sp, color = Muted)

        if (state.providers.isEmpty()) {
            CreamCard {
                Text("No provider yet. Add one below — bring your own key.",
                    color = Muted, fontSize = 14.sp)
            }
        }
        state.providers.forEach { provider ->
            val inUse = state.activeProviderId == provider.id && provider.enabled
            CreamCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(
                                listOf(Sky, Teal))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            provider.name.trim().firstOrNull()
                                ?.uppercase() ?: "P",
                            color = Color.White, fontWeight = FontWeight.Bold,
                            fontSize = 18.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(provider.name, fontWeight = FontWeight.Bold,
                            fontSize = 16.sp, color = TextMain, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Check, contentDescription = null,
                                tint = Color(0xFF22A35A),
                                modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                (if (provider.apiStyle == "chat") "Custom"
                                 else provider.apiStyle.replaceFirstChar {
                                     it.uppercase() }) +
                                    " • " + provider.baseUrl,
                                fontSize = 12.sp, color = Muted, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                        }
                        if (provider.displayModel().isNotBlank()) {
                            Text("Model: ${provider.displayModel()}",
                                fontSize = 12.sp, color = Muted, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                        }
                    }
                    IconButton(onClick = { editing = provider }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit provider",
                            tint = Muted, modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = {
                        onChange(state.copy(
                            providers = state.providers
                                .filter { it.id != provider.id },
                            activeProviderId =
                                if (state.activeProviderId == provider.id) ""
                                else state.activeProviderId,
                            fallbackOrder = state.fallbackOrder
                                .filter { it.providerId != provider.id }
                        ))
                        snack("${provider.name} removed")
                    }) {
                        Icon(Icons.Filled.Delete,
                            contentDescription = "Delete provider",
                            tint = RedSoft, modifier = Modifier.size(19.dp))
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        if (inUse) "ON - in use" else "Use this provider",
                        fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        color = if (inUse) Teal else Muted)
                    RustToggle(checked = inUse) { on ->
                        if (on) {
                            onChange(state.copy(
                                activeProviderId = provider.id,
                                providers = state.providers.map {
                                    if (it.id == provider.id)
                                        it.copy(enabled = true) else it
                                }))
                        } else {
                            updateProvider(provider.copy(enabled = false))
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = {
                        keysFor = if (keysFor == provider.id) null else provider.id
                    }) {
                        Text("Keys (${provider.apiKeys.size})", color = Teal,
                            fontWeight = FontWeight.Bold)
                    }
                    TextButton(
                        onClick = { fetchModels(provider) },
                        enabled = fetching == null
                    ) {
                        if (fetching == provider.id) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                color = Teal, strokeWidth = 2.dp)
                            Spacer(Modifier.width(6.dp))
                        }
                        Text("Fetch models", color = Teal,
                            fontWeight = FontWeight.Bold)
                    }
                }
                if (keysFor == provider.id) {
                    HorizontalDivider(color = CardBorder)
                    KeyPoolEditor(
                        pool = provider.apiKeys,
                        onPoolChange = { pool ->
                            updateProvider(provider.copy(apiKeys = pool))
                        },
                        snack = snack
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PeachButton("Add provider") { showCatalog = true }
            OutlinedButton(
                onClick = { showCustom = true },
                shape = RoundedCornerShape(50)
            ) { Text("Custom endpoint", color = TextMain) }
        }

        CreamCard {
            Text(
                "Backup your providers and keys to a file, or share them " +
                    "with friends so they can import them. The file " +
                    "contains your API keys — keep it private.",
                fontSize = 13.sp, color = Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { confirmExport = "export" },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Upload, contentDescription = null,
                        modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp)); Text("Export")
                }
                OutlinedButton(
                    onClick = { confirmExport = "share" },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null,
                        modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp)); Text("Share")
                }
                OutlinedButton(
                    onClick = {
                        importLauncher.launch(
                            arrayOf("application/json", "text/plain", "*/*"))
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null,
                        modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp)); Text("Import")
                }
            }
        }

        SectionBarLabel("AUTO-SWITCH (WHEN A LIMIT IS REACHED)")
        CreamCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Auto-switch when a limit is reached",
                        fontWeight = FontWeight.Bold, fontSize = 15.sp,
                        color = TextMain)
                    Text(
                        "All keys of the chosen model are tried first " +
                            "(the next key when one is finished). Then " +
                            "the order below: first provider/model, then " +
                            "second, third…",
                        fontSize = 12.sp, color = Muted)
                }
                Spacer(Modifier.width(10.dp))
                RustToggle(checked = state.autoSwitch) {
                    onChange(state.copy(autoSwitch = it))
                }
            }
            HorizontalDivider(color = CardBorder)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Fallback order", fontWeight = FontWeight.Bold,
                    fontSize = 14.sp, color = TextMain,
                    modifier = Modifier.weight(1f))
                PeachButton("Add fallback") { showAddFallback = true }
            }
            if (state.fallbackOrder.isEmpty()) {
                Text("No fallback yet. Add another provider/model to " +
                    "continue automatically when limits are reached.",
                    fontSize = 12.sp, color = Muted)
            }
            state.fallbackOrder.forEachIndexed { index, entry ->
                val provider = state.providers
                    .firstOrNull { it.id == entry.providerId }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(28.dp)
                            .clip(CircleShape)
                            .background(Teal.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${index + 1}", fontSize = 13.sp,
                            fontWeight = FontWeight.Bold, color = Teal)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(provider?.name ?: "Removed provider",
                            fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            color = TextMain, maxLines = 1)
                        Text(entry.model, fontSize = 12.sp, color = Muted,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(
                        onClick = {
                            if (index > 0) {
                                val list = state.fallbackOrder.toMutableList()
                                val tmp = list[index - 1]
                                list[index - 1] = list[index]
                                list[index] = tmp
                                onChange(state.copy(fallbackOrder = list))
                            }
                        }, enabled = index > 0
                    ) {
                        Icon(Icons.Filled.KeyboardArrowUp,
                            contentDescription = "Move up", tint = Muted)
                    }
                    IconButton(
                        onClick = {
                            if (index < state.fallbackOrder.lastIndex) {
                                val list = state.fallbackOrder.toMutableList()
                                val tmp = list[index + 1]
                                list[index + 1] = list[index]
                                list[index] = tmp
                                onChange(state.copy(fallbackOrder = list))
                            }
                        },
                        enabled = index < state.fallbackOrder.lastIndex
                    ) {
                        Icon(Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Move down", tint = Muted)
                    }
                    IconButton(onClick = {
                        onChange(state.copy(
                            fallbackOrder = state.fallbackOrder
                                .filter { it.id != entry.id }))
                    }) {
                        Icon(Icons.Filled.Close,
                            contentDescription = "Remove fallback",
                            tint = RedSoft, modifier = Modifier.size(18.dp))
                    }
                }
            }
            TextButton(onClick = {
                onChange(state.copy(providers = state.providers.map { p ->
                    p.copy(apiKeys = p.apiKeys.map { k ->
                        k.copy(cooldownUntil = 0L, flagged = false,
                            lastError = "")
                    })
                }))
                snack("Limit flags reset for all keys")
            }) {
                Text("Limit flags reset", color = Teal,
                    fontWeight = FontWeight.Bold)
            }
            Text(
                "If every key / provider has reached its limit, the app " +
                    "will stop and tell you. Flags clear automatically " +
                    "when their cooldown ends.",
                fontSize = 12.sp, color = Muted)
        }

        SectionBarLabel("REASONING")
        CreamCard {
            Text("Reasoning effort (default)", fontWeight = FontWeight.Bold,
                fontSize = 15.sp, color = TextMain)
            SegmentedRow(
                options = listOf(
                    "auto" to "Auto", "low" to "Low",
                    "medium" to "Medium", "high" to "High"),
                selected = state.reasoningEffort
            ) { onChange(state.copy(reasoningEffort = it)) }
            Text(
                "Sent as reasoning_effort where the provider supports " +
                    "it. In chat, /effort low|medium|high|auto overrides " +
                    "it for the session.",
                fontSize = 12.sp, color = Muted)
        }
    }

    if (showCatalog) {
        ModalBottomSheet(onDismissRequest = { showCatalog = false }) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Choose provider", fontFamily = DisplayFont,
                    fontSize = 26.sp, fontWeight = FontWeight.Medium,
                    color = Teal)
                OutlinedTextField(
                    value = catalogSearch,
                    onValueChange = { catalogSearch = it },
                    placeholder = { Text("Search providers", color = Muted) },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null,
                            tint = Muted)
                    },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50)
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp)
                ) {
                    val q = catalogSearch.trim().lowercase()
                    items(ProviderCatalog.filter {
                        q.isEmpty() || it.name.lowercase().contains(q) ||
                            it.id.contains(q)
                    }) { cat ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clickable {
                                    showCatalog = false
                                    editing = ProviderConfig(
                                        name = cat.name, baseUrl = cat.baseUrl,
                                        apiStyle = cat.apiStyle)
                                }
                                .padding(vertical = 11.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cat.name, fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextMain)
                                Text(cat.id, fontSize = 12.sp, color = Muted)
                            }
                            Text(cat.note, fontSize = 11.sp, color = Muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(130.dp))
                        }
                        HorizontalDivider(color = CardBorder)
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }

    editing?.let { provider ->
        ProviderEditDialog(
            initial = provider,
            isNew = state.providers.none { it.id == provider.id },
            onDismiss = { editing = null },
            onSave = { saved ->
                val exists = state.providers.any { it.id == saved.id }
                onChange(state.copy(
                    providers = if (exists) state.providers.map {
                        if (it.id == saved.id) saved else it
                    } else state.providers + saved,
                    activeProviderId =
                        if (state.activeProviderId.isBlank()) saved.id
                        else state.activeProviderId
                ))
                editing = null
                snack("${saved.name} saved")
            }
        )
    }
    if (showCustom) {
        ProviderEditDialog(
            initial = ProviderConfig(name = "", baseUrl = "https://"),
            isNew = true,
            onDismiss = { showCustom = false },
            onSave = { saved ->
                onChange(state.copy(
                    providers = state.providers + saved,
                    activeProviderId =
                        if (state.activeProviderId.isBlank()) saved.id
                        else state.activeProviderId
                ))
                showCustom = false
                snack("${saved.name} added")
            }
        )
    }
    modelsFor?.let { (provider, list) ->
        AlertDialog(
            onDismissRequest = { modelsFor = null },
            title = { Text("Choose a model — ${provider.name}") },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth().height(380.dp)) {
                    items(list) { m ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clickable {
                                    updateProvider(provider.copy(
                                        models = list, selectedModel = m))
                                    modelsFor = null
                                    snack("Model set to $m")
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(m, modifier = Modifier.weight(1f),
                                fontSize = 14.sp, color = TextMain)
                            if (m == provider.selectedModel) {
                                Icon(Icons.Filled.Check, null, tint = Teal)
                            }
                        }
                        HorizontalDivider(color = CardBorder)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { modelsFor = null }) { Text("Close") }
            }
        )
    }
    if (showAddFallback) {
        AddFallbackDialog(
            providers = state.providers,
            onDismiss = { showAddFallback = false },
            onAdd = { entry ->
                onChange(state.copy(
                    fallbackOrder = state.fallbackOrder + entry))
                showAddFallback = false
            }
        )
    }
    confirmExport?.let { mode ->
        AlertDialog(
            onDismissRequest = { confirmExport = null },
            title = { Text("This file contains your API keys") },
            text = {
                Text("Anyone with the exported file can use your keys. " +
                    "Only share it with people you trust.")
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmExport = null
                    if (mode == "export") {
                        exportLauncher.launch("aprax-providers.json")
                    } else {
                        shareText(context, "Aprax providers",
                            providersExportJson(state))
                    }
                }) { Text(if (mode == "export") "Export" else "Share") }
            },
            dismissButton = {
                TextButton(onClick = { confirmExport = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ProviderEditDialog(
    initial: ProviderConfig,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (ProviderConfig) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var name by remember { mutableStateOf(initial.name) }
    var baseUrl by remember { mutableStateOf(initial.baseUrl) }
    var modelsText by remember {
        mutableStateOf(initial.models.joinToString(", "))
    }
    var selectedModel by remember { mutableStateOf(initial.selectedModel) }
    var apiKey by remember {
        mutableStateOf(initial.apiKeys.firstOrNull()?.key ?: "")
    }
    var showKey by remember { mutableStateOf(false) }
    var style by remember { mutableStateOf(initial.apiStyle) }
    var temperature by remember { mutableStateOf(initial.temperature) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isNew) "Add provider" else "Edit provider",
                fontFamily = DisplayFont, color = Teal)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Name") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp))
                OutlinedTextField(
                    value = baseUrl, onValueChange = { baseUrl = it },
                    label = { Text("Base URL") },
                    placeholder = { Text("https://") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp))
                OutlinedTextField(
                    value = modelsText, onValueChange = { modelsText = it },
                    label = { Text("Model IDs (comma separated)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp))
                OutlinedTextField(
                    value = selectedModel,
                    onValueChange = { selectedModel = it },
                    label = { Text("Selected model") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp))
                OutlinedTextField(
                    value = apiKey, onValueChange = { apiKey = it },
                    label = { Text("API key (optional)") }, singleLine = true,
                    visualTransformation = if (showKey)
                        VisualTransformation.None
                    else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    TextButton(onClick = { showKey = !showKey }) {
                        Icon(
                            if (showKey) Icons.Filled.VisibilityOff
                            else Icons.Filled.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(if (showKey) "Hide" else "Show", color = Teal)
                    }
                    TextButton(onClick = {
                        clipboard.getText()?.text?.let { apiKey = it.trim() }
                    }) { Text("Paste", color = Teal) }
                }
                Text("Use \"Fetch models\" on the provider card to load " +
                    "and check its models.", fontSize = 12.sp, color = Muted)
                Text("API style", fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, color = Muted)
                SegmentedRow(
                    options = listOf(
                        "chat" to "Chat", "responses" to "Response",
                        "anthropic" to "Anthropic"),
                    selected = style
                ) { style = it }
                Text(
                    when (style) {
                        "responses" ->
                            "OpenAI Responses API (/v1/responses)."
                        "anthropic" ->
                            "Anthropic Messages API (/v1/messages) " +
                                "with x-api-key."
                        else ->
                            "OpenAI-compatible Chat Completions " +
                                "(/v1/chat/completions)."
                    },
                    fontSize = 12.sp, color = Muted)
                Text("Temperature: ${String.format("%.2f", temperature)}",
                    fontSize = 13.sp, color = TextMain)
                androidx.compose.material3.Slider(
                    value = temperature,
                    onValueChange = { temperature = it },
                    valueRange = 0f..2f, steps = 39)
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && baseUrl.isNotBlank(),
                onClick = {
                    val models = modelsText.split(",")
                        .map { it.trim() }.filter { it.isNotEmpty() }
                    val keys = when {
                        apiKey.isBlank() -> initial.apiKeys
                        initial.apiKeys.isEmpty() ->
                            listOf(ApiKeyEntry(label = "Key 1", key = apiKey.trim()))
                        else -> initial.apiKeys.mapIndexed { i, k ->
                            if (i == 0) k.copy(key = apiKey.trim()) else k
                        }
                    }
                    onSave(initial.copy(
                        name = name.trim(), baseUrl = baseUrl.trim(),
                        models = models,
                        selectedModel = selectedModel.trim()
                            .ifBlank { models.firstOrNull() ?: "" },
                        apiStyle = style, apiKeys = keys,
                        temperature = temperature
                    ))
                }
            ) { Text(if (isNew) "Add" else "Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddFallbackDialog(
    providers: List<ProviderConfig>,
    onDismiss: () -> Unit,
    onAdd: (FallbackEntry) -> Unit
) {
    var providerId by remember {
        mutableStateOf(providers.firstOrNull()?.id ?: "")
    }
    var model by remember {
        mutableStateOf(providers.firstOrNull()?.displayModel() ?: "")
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add fallback", fontFamily = DisplayFont, color = Teal) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (providers.isEmpty()) {
                    Text("Add a provider first.", color = Muted)
                }
                providers.forEach { p ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (providerId == p.id)
                                    Teal.copy(alpha = 0.14f) else Surface2)
                            .clickable {
                                providerId = p.id
                                model = p.displayModel()
                            }
                            .padding(horizontal = 13.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(p.name, modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.Bold, color = TextMain)
                        if (providerId == p.id) {
                            Icon(Icons.Filled.Check, null, tint = Teal)
                        }
                    }
                }
                OutlinedTextField(
                    value = model, onValueChange = { model = it },
                    label = { Text("Model") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp))
            }
        },
        confirmButton = {
            TextButton(
                enabled = providerId.isNotBlank() && model.isNotBlank(),
                onClick = {
                    onAdd(FallbackEntry(
                        providerId = providerId, model = model.trim()))
                }
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun KeyPoolEditor(
    pool: List<ApiKeyEntry>,
    onPoolChange: (List<ApiKeyEntry>) -> Unit,
    snack: (String) -> Unit
) {
    var newLabel by remember { mutableStateOf("") }
    var newKey by remember { mutableStateOf("") }
    var showNew by remember { mutableStateOf(false) }
    val now = System.currentTimeMillis()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (pool.isEmpty()) {
            Text("No keys yet — local providers may not need one.",
                fontSize = 12.sp, color = Muted)
        }
        pool.forEachIndexed { index, entry ->
            val cooling = entry.cooldownUntil > now
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Lock, contentDescription = null,
                    tint = if (cooling) Amber else Teal,
                    modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${entry.displayLabel(index)}  ${entry.masked()}",
                        fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        color = TextMain, maxLines = 1)
                    Text(
                        when {
                            !entry.enabled -> "Disabled"
                            cooling -> "Cooling down • " +
                                formatRelativeTime(entry.cooldownUntil)
                                    .replace(" ago", " left")
                            entry.flagged -> "Needs attention" +
                                if (entry.lastError.isNotBlank())
                                    " • ${entry.lastError.take(60)}" else ""
                            else -> "Active" +
                                if (entry.lastUsedAt > 0)
                                    " • used ${formatRelativeTime(entry.lastUsedAt)}"
                                else ""
                        },
                        fontSize = 11.sp, color = Muted, maxLines = 2)
                }
                RustToggle(checked = entry.enabled) { on ->
                    onPoolChange(pool.map {
                        if (it.id == entry.id) it.copy(enabled = on) else it
                    })
                }
                if (cooling || entry.flagged) {
                    TextButton(onClick = {
                        onPoolChange(pool.map {
                            if (it.id == entry.id) it.copy(
                                cooldownUntil = 0L, flagged = false,
                                lastError = "") else it
                        })
                        snack("Key reset")
                    }) { Text("Reset", color = Teal, fontSize = 12.sp) }
                }
                IconButton(onClick = {
                    onPoolChange(pool.filter { it.id != entry.id })
                }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Remove key",
                        tint = RedSoft, modifier = Modifier.size(18.dp))
                }
            }
        }
        OutlinedTextField(
            value = newLabel, onValueChange = { newLabel = it },
            label = { Text("Label (optional)") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp))
        OutlinedTextField(
            value = newKey, onValueChange = { newKey = it },
            label = { Text("New API key") }, singleLine = true,
            visualTransformation = if (showNew) VisualTransformation.None
                else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showNew = !showNew }) {
                    Icon(
                        if (showNew) Icons.Filled.VisibilityOff
                        else Icons.Filled.Visibility,
                        contentDescription = "Show or hide key", tint = Muted)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp))
        PeachButton("Add key") {
            if (newKey.isNotBlank()) {
                onPoolChange(pool + ApiKeyEntry(
                    label = newLabel.trim(), key = newKey.trim()))
                newLabel = ""; newKey = ""
                snack("Key added to pool")
            }
        }
    }
}

// ------------------------------------------------ Skills, commands & MCP

data class McpPreset(
    val name: String, val url: String, val note: String,
    val needsKey: Boolean = false
)

/** Verified public remote MCP endpoints (official docs, Jan 2027). */
val McpPresets = listOf(
    McpPreset("Context7 Docs", "https://mcp.context7.com/mcp",
        "Library documentation. Needs a Context7 API key.", needsKey = true),
    McpPreset("DeepWiki", "https://mcp.deepwiki.com/mcp",
        "Ask questions about public GitHub repos. Free, no key."),
    McpPreset("GitMCP", "https://gitmcp.io/docs",
        "Documentation for GitHub projects. Free, no key."),
    McpPreset("Microsoft Learn", "https://learn.microsoft.com/api/mcp",
        "Microsoft documentation. Free, no key."),
    McpPreset("Cloudflare Docs", "https://docs.mcp.cloudflare.com/mcp",
        "Cloudflare documentation. Free, no key."),
    McpPreset("AWS Knowledge", "https://knowledge-mcp.global.api.aws",
        "AWS documentation and knowledge. Free, no key.")
)

@Composable
fun SkillsMcpScreen(
    commands: List<CustomCommand>,
    projectCommands: List<CustomCommand>,
    onCommandsChange: (List<CustomCommand>) -> Unit,
    mcpServers: List<McpServer>,
    onMcpServersChange: (List<McpServer>) -> Unit,
    snack: (String) -> Unit,
    onError: (String) -> Unit
) {
    val scope = rememberAppScope()
    var editingCommand by remember { mutableStateOf<CustomCommand?>(null) }
    var showNewCommand by remember { mutableStateOf(false) }
    var mcpName by remember { mutableStateOf("") }
    var mcpUrl by remember { mutableStateOf("") }
    var mcpToken by remember { mutableStateOf("") }
    var showToken by remember { mutableStateOf(false) }
    var testStatus by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var testTools by remember { mutableStateOf<Map<String, List<McpTool>>>(emptyMap()) }
    var working by remember { mutableStateOf<Set<String>>(emptySet()) }

    fun testServer(server: McpServer) {
        if (server.id in working) return
        working = working + server.id
        testStatus = testStatus + (server.id to "Connecting…")
        scope.launch {
            try {
                val tools = withContext(Dispatchers.IO) {
                    McpClient.testAndList(server)
                }
                testTools = testTools + (server.id to tools)
                testStatus = testStatus + (server.id to
                    "Connected • ${tools.size} tool(s)")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                testStatus = testStatus + (server.id to
                    "Failed: " + (e.message ?: e.javaClass.simpleName))
            } finally {
                working = working - server.id
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionBarLabel("CUSTOM COMMANDS")
        CreamCard {
            Text(
                "Slash commands run from chat: type /name followed by " +
                    "your text. Templates can use \$ARGUMENTS for the " +
                    "whole text, or \$1 \$2 for single words. Commands " +
                    "in .aprax/commands/*.md in your project folder " +
                    "load automatically.",
                fontSize = 13.sp, color = Muted)
            Text(
                "Built in: /init, /explain, /fix, /tests, " +
                    "/effort low|medium|high|auto",
                fontSize = 12.sp, color = Muted)
            if (commands.isEmpty() && projectCommands.isEmpty()) {
                Text("No custom commands yet.", fontSize = 13.sp, color = Muted)
            }
            commands.forEach { cmd ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(50))
                            .background(Teal.copy(alpha = 0.15f))
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Text("/${cmd.name}", fontSize = 13.sp,
                            fontWeight = FontWeight.Bold, color = Teal)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        cmd.description.ifBlank { cmd.template.take(70) },
                        fontSize = 12.sp, color = Muted, maxLines = 2,
                        modifier = Modifier.weight(1f))
                    IconButton(onClick = { editingCommand = cmd }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit command",
                            tint = Muted, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = {
                        onCommandsChange(commands.filter { it.id != cmd.id })
                    }) {
                        Icon(Icons.Filled.Delete,
                            contentDescription = "Delete command",
                            tint = RedSoft, modifier = Modifier.size(18.dp))
                    }
                }
            }
            projectCommands.forEach { cmd ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(50))
                            .background(Sky.copy(alpha = 0.15f))
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Text("/${cmd.name}", fontSize = 13.sp,
                            fontWeight = FontWeight.Bold, color = Sky)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("From .aprax/commands/${cmd.name}.md",
                        fontSize = 12.sp, color = Muted,
                        modifier = Modifier.weight(1f))
                }
            }
            PeachButton("Add command") { showNewCommand = true }
        }

        SectionBarLabel("MCP SERVERS")
        CreamCard {
            Text(
                "Connect remote MCP (Model Context Protocol) servers. " +
                    "Their tools are offered to your model in chat and " +
                    "each call shows live in the timeline. Local stdio " +
                    "servers are not supported on Android.",
                fontSize = 13.sp, color = Muted)
            McpPresets.forEach { preset ->
                val existing = mcpServers.firstOrNull { it.url == preset.url }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Violet.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Extension, contentDescription = null,
                            tint = Violet, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(preset.name, fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, color = TextMain)
                        Text(preset.note, fontSize = 11.sp, color = Muted,
                            maxLines = 2)
                        existing?.let { srv ->
                            testStatus[srv.id]?.let {
                                Text(it, fontSize = 11.sp, color = Teal)
                            }
                        }
                    }
                    if (existing == null) {
                        TextButton(onClick = {
                            if (preset.needsKey) {
                                mcpName = preset.name
                                mcpUrl = preset.url
                                snack("Add your ${preset.name} API key below, then Add server")
                            } else {
                                val server = McpServer(
                                    name = preset.name, url = preset.url)
                                onMcpServersChange(mcpServers + server)
                                snack("${preset.name} connected")
                                testServer(server)
                            }
                        }) {
                            Text("Connect", color = Teal,
                                fontWeight = FontWeight.Bold)
                        }
                    } else {
                        TextButton(
                            onClick = { testServer(existing) },
                            enabled = existing.id !in working
                        ) {
                            Text("Test", color = Teal,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (mcpServers.isNotEmpty()) {
            CreamCard {
                Text("Your servers", fontWeight = FontWeight.Bold,
                    fontSize = 15.sp, color = TextMain)
                mcpServers.forEach { server ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(server.displayName(), fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMain, maxLines = 1)
                                Text(server.url, fontSize = 11.sp,
                                    color = Muted, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                                testStatus[server.id]?.let {
                                    Text(it, fontSize = 11.sp, color = Teal)
                                }
                            }
                            RustToggle(checked = server.enabled) { on ->
                                onMcpServersChange(mcpServers.map {
                                    if (it.id == server.id)
                                        it.copy(enabled = on) else it
                                })
                            }
                            TextButton(
                                onClick = { testServer(server) },
                                enabled = server.id !in working
                            ) {
                                if (server.id in working) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        color = Teal, strokeWidth = 2.dp)
                                    Spacer(Modifier.width(5.dp))
                                }
                                Text("Test", color = Teal,
                                    fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = {
                                onMcpServersChange(
                                    mcpServers.filter { it.id != server.id })
                            }) {
                                Icon(Icons.Filled.Delete,
                                    contentDescription = "Remove server",
                                    tint = RedSoft,
                                    modifier = Modifier.size(18.dp))
                            }
                        }
                        testTools[server.id]?.let { tools ->
                            tools.take(12).forEach { tool ->
                                Text("• ${tool.name}" +
                                    if (tool.description.isNotBlank())
                                        " — ${tool.description.take(90)}"
                                    else "",
                                    fontSize = 11.sp, color = Muted,
                                    maxLines = 2)
                            }
                            if (tools.size > 12) {
                                Text("…and ${tools.size - 12} more",
                                    fontSize = 11.sp, color = Muted)
                            }
                        }
                    }
                    HorizontalDivider(color = CardBorder)
                }
            }
        }

        CreamCard {
            Text("Add your own server", fontWeight = FontWeight.Bold,
                fontSize = 15.sp, color = TextMain)
            OutlinedTextField(
                value = mcpName, onValueChange = { mcpName = it },
                label = { Text("Name") }, singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp))
            OutlinedTextField(
                value = mcpUrl, onValueChange = { mcpUrl = it },
                label = { Text("MCP endpoint URL (https://…)") },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp))
            OutlinedTextField(
                value = mcpToken, onValueChange = { mcpToken = it },
                label = { Text("Auth token (optional)") }, singleLine = true,
                visualTransformation = if (showToken)
                    VisualTransformation.None
                else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showToken = !showToken }) {
                        Icon(
                            if (showToken) Icons.Filled.VisibilityOff
                            else Icons.Filled.Visibility,
                            contentDescription = "Show or hide token",
                            tint = Muted)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp))
            PeachButton("Add server") {
                if (mcpUrl.isNotBlank()) {
                    val server = McpServer(
                        name = mcpName.trim(), url = mcpUrl.trim(),
                        authToken = mcpToken.trim())
                    onMcpServersChange(mcpServers + server)
                    mcpName = ""; mcpUrl = ""; mcpToken = ""
                    snack("MCP server added")
                    testServer(server)
                } else {
                    onError("Enter the MCP endpoint URL first.")
                }
            }
        }
    }

    if (showNewCommand) {
        CommandEditDialog(
            initial = CustomCommand(name = "", template = ""),
            onDismiss = { showNewCommand = false },
            onSave = { cmd ->
                onCommandsChange(commands + cmd)
                showNewCommand = false
                snack("/${cmd.name} added")
            }
        )
    }
    editingCommand?.let { cmd ->
        CommandEditDialog(
            initial = cmd,
            onDismiss = { editingCommand = null },
            onSave = { saved ->
                onCommandsChange(commands.map {
                    if (it.id == saved.id) saved else it
                })
                editingCommand = null
            }
        )
    }
}

@Composable
fun CommandEditDialog(
    initial: CustomCommand,
    onDismiss: () -> Unit,
    onSave: (CustomCommand) -> Unit
) {
    var name by remember {
        mutableStateOf(initial.name.removePrefix("/"))
    }
    var description by remember { mutableStateOf(initial.description) }
    var template by remember { mutableStateOf(initial.template) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Custom command", fontFamily = DisplayFont, color = Teal)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.lowercase()
                            .replace(Regex("[^a-z0-9_-]"), "")
                    },
                    label = { Text("Command name (without /)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp))
                OutlinedTextField(
                    value = template, onValueChange = { template = it },
                    label = { Text("Prompt template") },
                    placeholder = {
                        Text("Review \$1 and suggest fixes for \$ARGUMENTS")
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
                    shape = RoundedCornerShape(14.dp))
                Text(
                    "Use \$ARGUMENTS for everything after the command, " +
                        "or \$1 \$2 for single words.",
                    fontSize = 12.sp, color = Muted)
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && template.isNotBlank(),
                onClick = {
                    onSave(initial.copy(
                        name = name.trim(),
                        description = description.trim(),
                        template = template))
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
