package cyou.shanto.apraxcode

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.provider.Settings as AndroidSettings
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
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
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Psychology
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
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
import org.json.JSONArray
import org.json.JSONObject

// ------------------------------------------------------------- Theme system
//
// One palette object drives every color in the app. The familiar names
// (Bg, Surface1, Teal, ...) are getters over a snapshot state, so changing
// mode / preset / custom accent recomposes the whole UI instantly.

/** Full color set for one mode of a theme (not just an accent tint). */
data class ThemeColors(
    val bg: Color, val surface1: Color, val surface2: Color, val border: Color,
    val text: Color, val muted: Color,
    val accent: Color, val accent2: Color, val accent3: Color
)

data class ThemePreset(
    val id: String, val name: String,
    val darkColors: ThemeColors, val lightColors: ThemeColors
) {
    fun colors(dark: Boolean): ThemeColors = if (dark) darkColors else lightColors
}

// Warm cream/rust default (Clozed-style design language) plus
// developer-loved palettes, each with hand-tuned dark AND light variants.
val ThemePresets = listOf(
    ThemePreset("clozed-cream", "Clozed Cream",
        // Warm dark variant: near-black brown, cream text, rust accent.
        ThemeColors(Color(0xFF171210), Color(0xFF211A16), Color(0xFF2A211B),
            Color(0xFF3A2E26), Color(0xFFF3E9DF), Color(0xFFB09A89),
            Color(0xFFD97B4A), Color(0xFFE09A5F), Color(0xFFB98A5E)),
        // Cream light variant matching the reference design.
        ThemeColors(Color(0xFFFAF6F1), Color(0xFFFFFFFF), Color(0xFFF3ECE3),
            Color(0xFFE4DAD0), Color(0xFF2B211B), Color(0xFF8A7B6E),
            Color(0xFFB4552D), Color(0xFFC96F3B), Color(0xFF8C5A33))),
    ThemePreset("tokyo-night", "Tokyo Night",
        ThemeColors(Color(0xFF1A1B26), Color(0xFF1F2335), Color(0xFF24283B),
            Color(0xFF333A54), Color(0xFFC0CAF5), Color(0xFF8B93B8),
            Color(0xFF7AA2F7), Color(0xFF7DCFFF), Color(0xFFBB9AF7)),
        ThemeColors(Color(0xFFE1E2E7), Color(0xFFE9EAF0), Color(0xFFD6DAE5),
            Color(0xFFB9C1DC), Color(0xFF343B58), Color(0xFF5A6690),
            Color(0xFF2E7DE9), Color(0xFF007197), Color(0xFF9854F1))),
    ThemePreset("dracula", "Dracula",
        ThemeColors(Color(0xFF282A36), Color(0xFF2E303E), Color(0xFF343746),
            Color(0xFF44475A), Color(0xFFF8F8F2), Color(0xFFA9B1D6),
            Color(0xFFBD93F9), Color(0xFFFF79C6), Color(0xFF8BE9FD)),
        ThemeColors(Color(0xFFF5F1EA), Color(0xFFFFFFFF), Color(0xFFEDE6DA),
            Color(0xFFD8CFBE), Color(0xFF1F1F1F), Color(0xFF6C664B),
            Color(0xFF644AC9), Color(0xFFA3144D), Color(0xFF036A96))),
    ThemePreset("nord", "Nord",
        ThemeColors(Color(0xFF2E3440), Color(0xFF333B4A), Color(0xFF3B4252),
            Color(0xFF4C566A), Color(0xFFECEFF4), Color(0xFFA7B0C2),
            Color(0xFF88C0D0), Color(0xFF81A1C1), Color(0xFFB48EAD)),
        ThemeColors(Color(0xFFECEFF4), Color(0xFFF7F9FC), Color(0xFFE5E9F0),
            Color(0xFFC9D2E0), Color(0xFF2E3440), Color(0xFF55627A),
            Color(0xFF5E81AC), Color(0xFF4C7A96), Color(0xFF8F6B9E))),
    ThemePreset("catppuccin", "Catppuccin",
        ThemeColors(Color(0xFF1E1E2E), Color(0xFF26263A), Color(0xFF313244),
            Color(0xFF45475A), Color(0xFFCDD6F4), Color(0xFFA6ADC8),
            Color(0xFFCBA6F7), Color(0xFF89B4FA), Color(0xFF94E2D5)),
        ThemeColors(Color(0xFFEFF1F5), Color(0xFFF9FAFC), Color(0xFFE6E9EF),
            Color(0xFFCCD0DA), Color(0xFF4C4F69), Color(0xFF62667C),
            Color(0xFF8839EF), Color(0xFF1E66F5), Color(0xFF179299))),
    ThemePreset("one-dark", "One Dark",
        ThemeColors(Color(0xFF282C34), Color(0xFF2F343F), Color(0xFF353B45),
            Color(0xFF454C59), Color(0xFFD7DAE0), Color(0xFF9DA5B4),
            Color(0xFF61AFEF), Color(0xFFC678DD), Color(0xFF98C379)),
        ThemeColors(Color(0xFFFAFAFA), Color(0xFFFFFFFF), Color(0xFFF0F0F1),
            Color(0xFFD8D8DA), Color(0xFF383A42), Color(0xFF5F626C),
            Color(0xFF4078F2), Color(0xFFA626A4), Color(0xFF50A14F))),
    ThemePreset("gruvbox", "Gruvbox",
        ThemeColors(Color(0xFF282828), Color(0xFF32302F), Color(0xFF3C3836),
            Color(0xFF504945), Color(0xFFEBDBB2), Color(0xFFBDAE93),
            Color(0xFFFABD2F), Color(0xFFFE8019), Color(0xFF8EC07C)),
        ThemeColors(Color(0xFFFBF1C7), Color(0xFFF7EBC0), Color(0xFFEBDBB2),
            Color(0xFFD5C4A1), Color(0xFF3C3836), Color(0xFF665C54),
            Color(0xFF9A6206), Color(0xFFAF3A03), Color(0xFF427B58))),
    ThemePreset("solarized", "Solarized",
        ThemeColors(Color(0xFF002B36), Color(0xFF073642), Color(0xFF0B4353),
            Color(0xFF1A5568), Color(0xFFEEE8D5), Color(0xFF93A1A1),
            Color(0xFF268BD2), Color(0xFF2AA198), Color(0xFF7C83D6)),
        ThemeColors(Color(0xFFFDF6E3), Color(0xFFFFFDF5), Color(0xFFEEE8D5),
            Color(0xFFDDD6C1), Color(0xFF073642), Color(0xFF4E646D),
            Color(0xFF1A6FA8), Color(0xFF1E7A6E), Color(0xFF5B62B8))),
    ThemePreset("github", "GitHub",
        ThemeColors(Color(0xFF0D1117), Color(0xFF161B22), Color(0xFF1C2128),
            Color(0xFF30363D), Color(0xFFE6EDF3), Color(0xFF9AA7B4),
            Color(0xFF2F81F7), Color(0xFFA371F7), Color(0xFF3FB950)),
        ThemeColors(Color(0xFFF6F8FA), Color(0xFFFFFFFF), Color(0xFFEEF1F4),
            Color(0xFFD0D7DE), Color(0xFF1F2328), Color(0xFF59636E),
            Color(0xFF0969DA), Color(0xFF8250DF), Color(0xFF1A7F37)))
)

data class AppPalette(
    val dark: Boolean,
    val bg: Color, val surface1: Color, val surface2: Color, val border: Color,
    val accent: Color, val accent2: Color, val accent3: Color,
    val muted: Color, val text: Color,
    val header: List<Color>, val userBubble: List<Color>
)

fun mix(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = 1f
)

fun buildPalette(appearance: AppearanceSettings, systemDark: Boolean): AppPalette {
    val dark = when (appearance.mode) {
        "light" -> false
        "system" -> systemDark
        else -> true
    }
    val preset = ThemePresets.firstOrNull {
        it.id == migratePresetId(appearance.preset)
    } ?: ThemePresets[0]
    val c = preset.colors(dark)
    var a1 = c.accent
    var a2 = c.accent2
    var a3 = c.accent3
    if (appearance.customColor != 0L) {
        // Custom accent overrides only the accent trio; preset surfaces stay.
        val custom = Color(appearance.customColor.toInt())
        a1 = custom
        a2 = mix(custom, Color(0xFF38BDF8), 0.45f)
        a3 = mix(custom, Color(0xFF8B5CF6), 0.45f)
        if (!dark) {
            // Accents double as text/icon colors on light backgrounds.
            a1 = mix(a1, Color.Black, 0.20f)
            a2 = mix(a2, Color.Black, 0.18f)
            a3 = mix(a3, Color.Black, 0.15f)
        }
    }
    // Hand-tuned preset surfaces are used as-is so the warm cream
    // default (and every other preset) keeps its exact character.
    val bg = c.bg
    val surface1 = c.surface1
    val surface2 = c.surface2
    val border = c.border
    val headerTint = if (dark) 0.08f else 0.06f
    val bubbleDarken = if (dark) 0.45f else 0.30f
    return AppPalette(
        dark = dark,
        bg = bg, surface1 = surface1, surface2 = surface2,
        border = border,
        accent = a1, accent2 = a2, accent3 = a3,
        muted = c.muted, text = c.text,
        header = listOf(
            mix(surface1, a1, headerTint),
            surface1,
            mix(surface1, a3, headerTint)
        ),
        userBubble = listOf(
            mix(a1, Color.Black, bubbleDarken),
            mix(a2, Color.Black, bubbleDarken + 0.05f),
            mix(a3, Color.Black, bubbleDarken)
        )
    )
}

private var paletteState by mutableStateOf(buildPalette(AppearanceSettings(), true))
val Palette: AppPalette get() = paletteState

internal val Bg: Color get() = paletteState.bg
internal val Surface1: Color get() = paletteState.surface1
internal val Surface2: Color get() = paletteState.surface2
internal val CardBorder: Color get() = paletteState.border
internal val Teal: Color get() = paletteState.accent
internal val Sky: Color get() = paletteState.accent2
internal val Violet: Color get() = paletteState.accent3
internal val Amber: Color
    get() = if (paletteState.dark) Color(0xFFFBBF24) else Color(0xFFB45309)
internal val RedSoft: Color
    get() = if (paletteState.dark) Color(0xFFF87171) else Color(0xFFDC2626)
internal val Muted: Color get() = paletteState.muted
internal val TextMain: Color get() = paletteState.text
internal val OnAccent: Color
    get() = if (paletteState.accent.luminance() > 0.55f) Color(0xFF0F172A)
            else Color.White

internal val AccentBrush: Brush
    get() = Brush.linearGradient(
        listOf(paletteState.accent, paletteState.accent2, paletteState.accent3)
    )
private val HeaderBrush: Brush
    get() = Brush.horizontalGradient(paletteState.header)
private val UserBubbleBrush: Brush
    get() = Brush.linearGradient(paletteState.userBubble)

fun appColorScheme(p: AppPalette) = if (p.dark) darkColorScheme(
    primary = p.accent, onPrimary = OnAccent,
    secondary = p.accent2, tertiary = p.accent3,
    background = p.bg, onBackground = p.text,
    surface = p.surface1, onSurface = p.text,
    surfaceVariant = p.surface2, onSurfaceVariant = p.muted,
    outline = p.border, error = Color(0xFFF87171)
) else lightColorScheme(
    primary = p.accent, onPrimary = OnAccent,
    secondary = p.accent2, tertiary = p.accent3,
    background = p.bg, onBackground = p.text,
    surface = p.surface1, onSurface = p.text,
    surfaceVariant = p.surface2, onSurfaceVariant = p.muted,
    outline = p.border, error = Color(0xFFDC2626)
)

fun formatElapsed(ms: Long): String {
    val sec = ms / 1000.0
    return if (sec < 60) String.format("%.1fs", sec)
    else String.format("%dm %02ds", (sec / 60).toInt(), (sec % 60).toInt())
}

fun formatCount(n: Int): String = String.format("%,d", n)

/** Serif display type for headings (Chats, Settings, screen titles). */
val DisplayFont: FontFamily = FontFamily.Serif

fun formatRelativeTime(epochMs: Long): String {
    val diff = System.currentTimeMillis() - epochMs
    val minutes = diff / 60_000L
    val hours = diff / 3_600_000L
    val days = diff / 86_400_000L
    return when {
        diff < 60_000L -> "just now"
        minutes < 60 -> "$minutes min ago"
        hours < 24 -> if (hours == 1L) "1 hour ago" else "$hours hours ago"
        days < 7 -> if (days == 1L) "1 day ago" else "$days days ago"
        else -> java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.US)
            .format(java.util.Date(epochMs))
    }
}

/** Gradient primary button used across the app. */
@Composable
fun GradientButton(
    text: String, icon: ImageVector? = null, enabled: Boolean = true,
    compact: Boolean = false,
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .shadow(if (enabled) 6.dp else 0.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(if (enabled) AccentBrush else Brush.linearGradient(listOf(Surface2, Surface2)))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = if (compact) 16.dp else 22.dp, vertical = if (compact) 8.dp else 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, contentDescription = null,
                    tint = if (enabled) OnAccent else Muted, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, color = if (enabled) OnAccent else Muted,
                fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

/** Small rounded icon tile with a tinted background. */
@Composable
fun IconChip(icon: ImageVector, tint: Color, size: Int = 40) {
    Box(
        modifier = Modifier.size(size.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(tint.copy(alpha = 0.14f))
            .border(1.dp, tint.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint,
            modifier = Modifier.size((size * 0.55f).toInt().dp))
    }
}

/** Small caps section label above grouped cards (agent-app style). */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(), modifier = modifier,
        fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Muted,
        letterSpacing = 1.4.sp
    )
}

/** Compact pill action with an icon, used in card headers and toolbars. */
@Composable
fun PillAction(
    icon: ImageVector, label: String, enabled: Boolean = true,
    tint: Color = Teal, onClick: () -> Unit
) {
    Box(
        modifier = Modifier.clip(RoundedCornerShape(50))
            .background(Surface2)
            .border(1.dp, CardBorder, RoundedCornerShape(50))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 13.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null,
                tint = if (enabled) tint else Muted,
                modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                color = if (enabled) TextMain else Muted, maxLines = 1)
        }
    }
}

/** Tappable suggestion / template card with icon tile, title, subtitle. */
@Composable
fun SuggestionCard(
    icon: ImageVector, tint: Color, title: String, subtitle: String,
    enabled: Boolean = true, modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Surface1)
            .border(1.dp, CardBorder, RoundedCornerShape(22.dp))
            .clickable(enabled = enabled) { onClick() }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconChip(icon, if (enabled) tint else Muted, size = 40)
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                color = if (enabled) TextMain else Muted, maxLines = 2,
                overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 12.sp, color = Muted, maxLines = 2,
                overflow = TextOverflow.Ellipsis)
        }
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
    var streamText by mutableStateOf("")
    var thinkingText by mutableStateOf("")
    var thinkingChars by mutableStateOf(0)
    var thinkingStartedAt by mutableStateOf(0L)
    var thinkingMs by mutableStateOf(0L)
    var receivedChars by mutableStateOf(0)
    var startedAt by mutableStateOf(0L)
    var elapsedMs by mutableStateOf(0L)
    var failedStage by mutableStateOf(2)
    /** Compact inline notes (key rotation, fallback, MCP + file actions). */
    val notes = mutableStateListOf<AgentNote>()
    fun addNote(label: String) {
        if (notes.none { it.label == label }) notes.add(AgentNote(label))
    }
    var call: AiStreamCall? = null
    var job: Job? = null
}

// Agent-first navigation: the AI session is the home screen, the file
// browser is the project workspace, then editor, browser and settings.
enum class Screen(val label: String, val icon: ImageVector) {
    Ai("Chats", Icons.Filled.Comment),
    Files("Projects", Icons.Filled.FolderOpen),
    Editor("Code", Icons.Filled.Code),
    Browser("Browser", Icons.Filled.Public),
    Settings("Settings", Icons.Filled.Settings)
}

class TabState(val uri: Uri, val documentId: String, name: String, initial: String) {
    var name by mutableStateOf(name)
    var value by mutableStateOf(TextFieldValue(initial))
    var savedText by mutableStateOf(initial)
    val dirty: Boolean get() = value.text != savedText

    // Undo/redo history (text snapshots, capped). Typing bursts coalesce:
    // a snapshot is taken at most every 800 ms, or immediately for large
    // changes (paste, AI apply, replace-all) so those undo in one step.
    private val undoStack = ArrayDeque<String>()
    private val redoStack = ArrayDeque<String>()
    private var lastSnapshotAt = 0L
    var canUndo by mutableStateOf(false)
        private set
    var canRedo by mutableStateOf(false)
        private set

    private fun refreshHistoryFlags() {
        canUndo = undoStack.isNotEmpty()
        canRedo = redoStack.isNotEmpty()
    }

    /** Reload after the AI agent edited this file on disk. */
    fun reloadFromDisk(text: String) {
        val sel = value.selection
        value = TextFieldValue(
            text,
            selection = TextRange(
                sel.start.coerceIn(0, text.length),
                sel.end.coerceIn(0, text.length)))
        savedText = text
    }

    /** Single entry point for every text change (typing, find/replace,
     *  AI apply/insert). Selection-only changes never touch history. */
    fun edit(newValue: TextFieldValue) {
        if (newValue.text == value.text) {
            value = newValue
            return
        }
        val now = System.currentTimeMillis()
        val bigChange = kotlin.math.abs(newValue.text.length - value.text.length) > 40
        if (bigChange || now - lastSnapshotAt >= 800L || undoStack.isEmpty()) {
            undoStack.addLast(value.text)
            while (undoStack.size > 100) undoStack.removeFirst()
            lastSnapshotAt = now
        }
        redoStack.clear()
        value = newValue
        refreshHistoryFlags()
    }

    fun undo() {
        val previous = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(value.text)
        while (redoStack.size > 100) redoStack.removeFirst()
        value = TextFieldValue(
            previous,
            selection = TextRange(
                value.selection.start.coerceIn(0, previous.length)
            )
        )
        lastSnapshotAt = 0L
        refreshHistoryFlags()
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.addLast(value.text)
        while (undoStack.size > 100) undoStack.removeFirst()
        value = TextFieldValue(
            next,
            selection = TextRange(
                value.selection.start.coerceIn(0, next.length)
            )
        )
        lastSnapshotAt = 0L
        refreshHistoryFlags()
    }
}

data class ChatMsg(
    val role: String, val text: String,
    val reasoning: String = "", val thinkingMs: Long = 0L,
    val notes: List<AgentNote> = emptyList()
)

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
        // Apply the saved appearance before the first frame (no theme flash).
        val systemDark = (resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        paletteState = buildPalette(SettingsStore(this).loadAppearance(), systemDark)
        setContent {
            val palette = Palette
            MaterialTheme(colorScheme = appColorScheme(palette)) {
                Surface(modifier = Modifier.fillMaxSize(), color = palette.bg) { AppRoot() }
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

    var screen by remember { mutableStateOf(Screen.Ai) }
    var settings by remember { mutableStateOf(store.load()) }
    val providerStore = remember { ProviderStore(context) }
    val commandStore = remember { CommandStore(context) }
    var providersState by remember {
        mutableStateOf(providerStore.load(settings))
    }
    var customCommands by remember { mutableStateOf(commandStore.load()) }
    var projectCommands by remember {
        mutableStateOf<List<CustomCommand>>(emptyList())
    }
    // Active provider drives the legacy AiSettings used by the send path.
    fun syncSettingsFromProviders(state: ProvidersState) {
        state.active()?.let { active ->
            settings = active.toAiSettings()
                .copy(reasoningEffort = state.reasoningEffort)
            store.save(settings)
        }
    }
    fun updateProviders(state: ProvidersState) {
        providersState = state
        providerStore.save(state)
        syncSettingsFromProviders(state)
    }
    LaunchedEffect(Unit) { syncSettingsFromProviders(providersState) }
    var editorSettings by remember { mutableStateOf(store.loadEditorSettings()) }
    var fileSort by remember { mutableStateOf(store.loadFileSort()) }
    var recents by remember { mutableStateOf(RecentStore.load(context)) }
    var appearance by remember { mutableStateOf(store.loadAppearance()) }
    val systemDark = isSystemInDarkTheme()
    LaunchedEffect(appearance, systemDark) {
        paletteState = buildPalette(appearance, systemDark)
    }
    fun updateAppearance(a: AppearanceSettings) {
        appearance = a
        store.saveAppearance(a)
        paletteState = buildPalette(a, systemDark)
    }
    var rootUri by remember { mutableStateOf(store.rootTreeUri?.let { Uri.parse(it) }) }
    var rootName by remember { mutableStateOf("Folder") }
    val stack = remember { mutableStateListOf<Pair<String, String>>() } // docId to name
    var entries by remember { mutableStateOf<List<DocNode>>(emptyList()) }
    var loadingFiles by remember { mutableStateOf(false) }
    var folderLost by remember { mutableStateOf(false) }

    val tabs = remember { mutableStateListOf<TabState>() }
    var activeTab by remember { mutableStateOf(0) }
    val currentTab: TabState? = tabs.getOrNull(activeTab)

    val chat = remember {
        mutableStateListOf<ChatMsg>().apply { addAll(ChatStore.loadCurrent(context)) }
    }
    // Persist the in-progress conversation so it survives app restarts.
    LaunchedEffect(Unit) {
        snapshotFlow { chat.toList() }.collect { messages ->
            ChatStore.saveCurrent(context, messages)
        }
    }
    var aiBusy by remember { mutableStateOf(false) }
    val aiActivity = remember { AiActivityState() }
    // One shared browser session for the user UI and the AI tools;
    // retained across tab switches, destroyed with the activity.
    val browserController = remember { BrowserController() }
    DisposableEffect(Unit) {
        onDispose { browserController.destroy() }
    }
    var mcpServers by remember { mutableStateOf(store.loadMcpServers()) }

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

    val pickProjectFolder = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                resolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (e: Exception) { /* non-persistable grant */ }
            store.rootTreeUri = uri.toString()
            rootUri = uri
            stack.clear()
            folderLost = false
            snack("Project folder set")
        }
    }

    LaunchedEffect(rootUri) {
        projectCommands = withContext(Dispatchers.IO) {
            loadProjectCommands(resolver, rootUri)
        }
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

    fun openFile(node: DocNode, fromRecent: Boolean = false) {
        val existing = tabs.indexOfFirst { it.documentId == node.documentId }
        if (existing >= 0) {
            activeTab = existing
            screen = Screen.Editor
            recents = RecentStore.record(context, node)
            return
        }
        scope.launch {
            try {
                val text = withContext(Dispatchers.IO) { SafRepo.readText(resolver, node) }
                tabs.add(TabState(node.uri, node.documentId, node.name, text))
                activeTab = tabs.lastIndex
                screen = Screen.Editor
                recents = RecentStore.record(context, node)
            } catch (e: SecurityException) {
                if (fromRecent) {
                    recents = recents.filter { it.documentId != node.documentId }
                    RecentStore.save(context, recents)
                    dialogMessage = "\"${node.name}\" is no longer accessible " +
                        "(moved, deleted, or folder access was revoked). " +
                        "It was removed from Recent files."
                } else {
                    folderLost = true
                    screen = Screen.Files
                }
            } catch (e: Exception) {
                dialogMessage = e.message ?: "Could not open this file."
            }
        }
    }

    fun openRecent(recent: RecentFile) {
        openFile(
            DocNode(
                recent.documentId, recent.name,
                SafRepo.mimeForName(recent.name), -1L, Uri.parse(recent.uri)
            ),
            fromRecent = true
        )
    }

    fun saveTab(tab: TabState, silent: Boolean = false) {
        scope.launch {
            try {
                val text = tab.value.text
                withContext(Dispatchers.IO) { SafRepo.writeText(resolver, tab.uri, text) }
                tab.savedText = text
                if (!silent) snack("Saved ${tab.name}")
                refreshFiles()
            } catch (e: SecurityException) {
                folderLost = true
                dialogMessage = "Write permission for this folder was lost. Pick the folder again, then save."
            } catch (e: Exception) {
                dialogMessage = "Save failed.\n\n${e.message ?: e.javaClass.simpleName}"
            }
        }
    }

    // Autosave: save the active dirty tab after ~2 s without edits.
    LaunchedEffect(
        currentTab?.documentId, currentTab?.value?.text, editorSettings.autosave
    ) {
        val tab = currentTab
        if (editorSettings.autosave && tab != null && tab.dirty) {
            delay(2000)
            if (tab.dirty) saveTab(tab, silent = true)
        }
    }

    /** AI agent created/edited files: refresh list, reload open tabs. */
    fun onAgentFilesChanged(actions: List<AgentNote>) {
        refreshFiles()
        val affected = actions.filter { it.documentId.isNotBlank() }
        if (affected.isEmpty()) return
        scope.launch {
            for (action in affected) {
                val tab = tabs.firstOrNull {
                    it.documentId == action.documentId
                } ?: continue
                try {
                    val text = withContext(Dispatchers.IO) {
                        SafRepo.readText(
                            resolver,
                            DocNode(action.documentId, action.name,
                                SafRepo.mimeForName(action.name), -1L,
                                Uri.parse(action.uri)))
                    }
                    if (text != tab.value.text) tab.reloadFromDisk(text)
                } catch (e: Exception) { /* file may be deleted */ }
            }
        }
    }

    fun openAgentNote(note: AgentNote) {
        if (note.documentId.isBlank() || note.uri.isBlank()) return
        openFile(DocNode(
            note.documentId, note.name.ifBlank { "file" },
            SafRepo.mimeForName(note.name), -1L, Uri.parse(note.uri)))
    }

    BackHandler(enabled = stack.size > 1 && screen == Screen.Files) {
        stack.removeAt(stack.lastIndex)
    }
    BackHandler(enabled = screen != Screen.Ai) { screen = Screen.Ai }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp
        Scaffold(
            containerColor = Bg,
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
              if (screen != Screen.Ai) Column {
                Box(modifier = Modifier.fillMaxWidth().background(Bg)) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        ),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(
                                        screen.label,
                                        fontFamily = DisplayFont,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 26.sp, color = Teal)
                                    Text(
                                        when (screen) {
                                            Screen.Files -> stack.joinToString(" / ") { it.second }
                                                .ifBlank { "Pick a project folder to start" }
                                            Screen.Editor -> currentTab?.let {
                                                it.name + if (it.dirty) "  \u2022  unsaved" else ""
                                            } ?: "No file open"
                                            Screen.Ai -> if (aiBusy) "AI is working\u2026"
                                                else settings.model.ifBlank { "Set up your AI provider" }
                                            Screen.Browser -> "Docs and web, next to your code"
                                            Screen.Settings -> "Appearance, editor and providers"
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
                HorizontalDivider(color = CardBorder)
              }
            },
            bottomBar = {
                if (!wide) {
                  Column {
                    HorizontalDivider(color = CardBorder)
                    NavigationBar(containerColor = Bg, tonalElevation = 0.dp) {
                        Screen.values().forEach { s ->
                            NavigationBarItem(
                                selected = screen == s,
                                onClick = { screen = s },
                                icon = { Icon(s.icon, contentDescription = s.label) },
                                label = { Text(s.label, fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Teal,
                                    selectedTextColor = Teal,
                                    indicatorColor = Teal.copy(alpha = 0.18f),
                                    unselectedIconColor = Muted,
                                    unselectedTextColor = Muted
                                )
                            )
                        }
                    }
                  }
                }
            }
        ) { padding ->
            Row(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (wide) {
                    NavigationRail(containerColor = Bg) {
                        Spacer(Modifier.height(14.dp))
                        Box(
                            modifier = Modifier.size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(AccentBrush),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null,
                                tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Screen.values().forEach { s ->
                            NavigationRailItem(
                                selected = screen == s,
                                onClick = { screen = s },
                                icon = { Icon(s.icon, contentDescription = s.label) },
                                label = { Text(s.label, fontSize = 11.sp) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Teal,
                                    selectedTextColor = Teal,
                                    indicatorColor = Teal.copy(alpha = 0.18f),
                                    unselectedIconColor = Muted,
                                    unselectedTextColor = Muted
                                )
                            )
                        }
                    }
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight()
                        .background(CardBorder))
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
                            fileSort = fileSort,
                            onFileSortChange = {
                                fileSort = it; store.saveFileSort(it)
                            },
                            recents = recents,
                            onOpenRecent = { openRecent(it) },
                            onClearRecents = {
                                recents = emptyList()
                                RecentStore.save(context, recents)
                            },
                            onChanged = { refreshFiles() },
                            onError = { dialogMessage = it },
                            snack = { snack(it) }
                        )
                    }
                    Box(modifier = Modifier.width(1.dp).fillMaxHeight()
                        .background(CardBorder))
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
                            onSettingsChanged = { updated ->
                                settings = updated; store.save(updated)
                                providersState.active()?.let { active ->
                                    if (active.apiKeys != updated.apiKeys) {
                                        val next = providersState.copy(
                                            providers = providersState.providers.map {
                                                if (it.id == active.id)
                                                    it.copy(apiKeys = updated.apiKeys)
                                                else it
                                            })
                                        providersState = next
                                        providerStore.save(next)
                                    }
                                }
                            },
                            mcpServers = mcpServers,
                            onMcpServersChange = {
                                mcpServers = it; store.saveMcpServers(it)
                            },
                            providersState = providersState,
                            onProvidersChange = { updateProviders(it) },
                            customCommands = customCommands,
                            projectCommands = projectCommands,
                            onCommandsChange = {
                                customCommands = it; commandStore.save(it)
                            },
                            rootName = rootName,
                            onPickProjectFolder = {
                                pickProjectFolder.launch(null)
                            },
                            goEditor = { screen = Screen.Editor },
                            appearance = appearance,
                            onAppearanceChange = { updateAppearance(it) },
                            editorSettings = editorSettings,
                            onEditorSettingsChange = {
                                editorSettings = it; store.saveEditorSettings(it)
                            },
                            chat = chat, aiBusy = aiBusy, aiActivity = aiActivity,
                            browserController = browserController,
                            onAiBrowsing = { screen = Screen.Browser },
                            onBackToChat = { screen = Screen.Ai },
                            onStopAi = {
                                aiActivity.call?.cancel()
                                browserController.stopLoading()
                                aiActivity.job?.cancel()
                            },
                            rootUri = rootUri,
                            onAgentFilesChanged = { onAgentFilesChanged(it) },
                            onOpenAgentNote = { openAgentNote(it) },
                            onAiBusy = { aiBusy = it },
                            goSettings = { screen = Screen.Settings },
                            goBrowser = { screen = Screen.Browser },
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
                                fileSort = fileSort,
                                onFileSortChange = {
                                    fileSort = it; store.saveFileSort(it)
                                },
                                recents = recents,
                                onOpenRecent = { openRecent(it) },
                                onClearRecents = {
                                    recents = emptyList()
                                    RecentStore.save(context, recents)
                                },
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
                                onSettingsChanged = { updated ->
                                    settings = updated; store.save(updated)
                                    providersState.active()?.let { active ->
                                        if (active.apiKeys != updated.apiKeys) {
                                            val next = providersState.copy(
                                                providers = providersState.providers.map {
                                                    if (it.id == active.id)
                                                        it.copy(apiKeys = updated.apiKeys)
                                                    else it
                                                })
                                            providersState = next
                                            providerStore.save(next)
                                        }
                                    }
                                },
                                mcpServers = mcpServers,
                                onMcpServersChange = {
                                    mcpServers = it; store.saveMcpServers(it)
                                },
                                providersState = providersState,
                                onProvidersChange = { updateProviders(it) },
                                customCommands = customCommands,
                                projectCommands = projectCommands,
                                onCommandsChange = {
                                    customCommands = it; commandStore.save(it)
                                },
                                rootName = rootName,
                                onPickProjectFolder = {
                                    pickProjectFolder.launch(null)
                                },
                                goEditor = { screen = Screen.Editor },
                                appearance = appearance,
                                onAppearanceChange = { updateAppearance(it) },
                                editorSettings = editorSettings,
                                onEditorSettingsChange = {
                                    editorSettings = it; store.saveEditorSettings(it)
                                },
                                chat = chat, aiBusy = aiBusy, aiActivity = aiActivity,
                                browserController = browserController,
                                onAiBrowsing = { screen = Screen.Browser },
                                onBackToChat = { screen = Screen.Ai },
                                onStopAi = {
                                    aiActivity.call?.cancel()
                                    browserController.stopLoading()
                                    aiActivity.job?.cancel()
                                },
                            rootUri = rootUri,
                                onAgentFilesChanged = { onAgentFilesChanged(it) },
                                onOpenAgentNote = { openAgentNote(it) },
                                onAiBusy = { aiBusy = it },
                                goSettings = { screen = Screen.Settings },
                                goBrowser = { screen = Screen.Browser },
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
    onSettingsChanged: (AiSettings) -> Unit = {},
    mcpServers: List<McpServer> = emptyList(),
    onMcpServersChange: (List<McpServer>) -> Unit = {},
    providersState: ProvidersState = ProvidersState(),
    onProvidersChange: (ProvidersState) -> Unit = {},
    customCommands: List<CustomCommand> = emptyList(),
    projectCommands: List<CustomCommand> = emptyList(),
    onCommandsChange: (List<CustomCommand>) -> Unit = {},
    rootName: String = "Folder",
    onPickProjectFolder: () -> Unit = {},
    goEditor: () -> Unit = {},
    appearance: AppearanceSettings,
    onAppearanceChange: (AppearanceSettings) -> Unit,
    editorSettings: EditorSettings = EditorSettings(),
    onEditorSettingsChange: (EditorSettings) -> Unit = {},
    chat: MutableList<ChatMsg>, aiBusy: Boolean, onAiBusy: (Boolean) -> Unit,
    aiActivity: AiActivityState, rootUri: Uri? = null,
    browserController: BrowserController,
    onAiBrowsing: () -> Unit = {},
    onBackToChat: () -> Unit = {},
    onStopAi: () -> Unit = {},
    onAgentFilesChanged: (List<AgentNote>) -> Unit = {},
    onOpenAgentNote: (AgentNote) -> Unit = {},
    goSettings: () -> Unit, goFiles: () -> Unit,
    goBrowser: () -> Unit = {},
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
                onCloseTab = onCloseTab, onSave = onSave, goFiles = goFiles,
                rootUri = rootUri, editorSettings = editorSettings,
                snack = snack
            )
            Screen.Browser -> BrowserPane(
                controller = browserController,
                onBackToChat = onBackToChat,
                onStopAi = onStopAi
            )
            Screen.Ai -> AiPane(
                settings = settings, tab = tabs.getOrNull(activeTab),
                chat = chat, busy = aiBusy, onBusy = onAiBusy,
                activity = aiActivity, animMs = animMs,
                showThinking = appearance.showThinking,
                mcpServers = mcpServers,
                onSettingsChanged = onSettingsChanged,
                providersState = providersState,
                onProvidersChange = onProvidersChange,
                customCommands = customCommands,
                projectCommands = projectCommands,
                rootName = rootName, rootUri = rootUri,
                browserController = browserController,
                onAiBrowsing = onAiBrowsing,
                onAgentFilesChanged = onAgentFilesChanged,
                onOpenAgentNote = onOpenAgentNote,
                onPickProjectFolder = onPickProjectFolder,
                goEditor = goEditor,
                goBrowser = goBrowser,
                goSettings = goSettings, snack = snack
            )
            Screen.Settings -> SettingsPane(
                settings = settings, onSaved = onSettingsSaved,
                mcpServers = mcpServers,
                onMcpServersChange = onMcpServersChange,
                providersState = providersState,
                onProvidersChange = onProvidersChange,
                customCommands = customCommands,
                projectCommands = projectCommands,
                onCommandsChange = onCommandsChange,
                rootName = rootName, rootUri = rootUri,
                onPickProjectFolder = onPickProjectFolder,
                goBrowser = goBrowser,
                onKeyPoolChange = { pool ->
                    onSettingsChanged(settings.copy(
                        apiKeys = pool,
                        apiKey = pool.firstOrNull()?.key ?: ""))
                },
                appearance = appearance, onAppearanceChange = onAppearanceChange,
                editorSettings = editorSettings,
                onEditorSettingsChange = onEditorSettingsChange,
                snack = snack, onError = onError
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
    onChanged: () -> Unit, onError: (String) -> Unit, snack: (String) -> Unit,
    fileSort: FileSort = FileSort(),
    onFileSortChange: (FileSort) -> Unit = {},
    recents: List<RecentFile> = emptyList(),
    onOpenRecent: (RecentFile) -> Unit = {},
    onClearRecents: () -> Unit = {}
) {
    val context = LocalContext.current
    val resolver = context.contentResolver
    val scope = rememberAppScope()
    var createKind by remember { mutableStateOf<String?>(null) } // "file" | "folder"
    var createName by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<DocNode?>(null) }
    var renameName by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<DocNode?>(null) }
    var paneMenu by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showSort by remember { mutableStateOf(false) }
    var showProject by remember { mutableStateOf(false) }
    var zipBusy by remember { mutableStateOf<String?>(null) }
    var mediaFilter by remember { mutableStateOf("all") }
    var gridMode by remember { mutableStateOf(false) }
    val sortedEntries = remember(entries, fileSort) { sortEntries(entries, fileSort) }
    val visibleEntries = remember(sortedEntries, mediaFilter) {
        if (mediaFilter == "all") sortedEntries else sortedEntries.filter { node ->
            node.isDirectory || when (mediaFilter) {
                "images" -> node.mimeType.startsWith("image/") ||
                    node.extension in setOf("png","jpg","jpeg","gif","webp","svg","bmp")
                "audio" -> node.mimeType.startsWith("audio/") ||
                    node.extension in setOf("mp3","wav","ogg","m4a","flac")
                "videos" -> node.mimeType.startsWith("video/") ||
                    node.extension in setOf("mp4","mkv","mov","webm")
                else -> node.mimeType.startsWith("text/") ||
                    node.extension in setOf("pdf","doc","docx","md","txt","rtf","odt")
            }
        }
    }

    val exportZipLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        val root = rootUri
        val folderId = stack.lastOrNull()?.first
        if (uri != null && root != null && folderId != null) {
            zipBusy = "Exporting ZIP\u2026"
            scope.launch {
                try {
                    val result = withContext(Dispatchers.IO) {
                        exportFolderZip(resolver, root, folderId, uri)
                    }
                    snack("ZIP exported: ${result.files} file(s), " +
                        SafRepo.formatSize(result.bytes))
                } catch (e: Exception) {
                    onError("ZIP export failed.\n\n${e.message ?: e.javaClass.simpleName}")
                } finally {
                    zipBusy = null
                }
            }
        }
    }
    val importZipLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        val root = rootUri
        val folderId = stack.lastOrNull()?.first
        if (uri != null && root != null && folderId != null) {
            zipBusy = "Importing ZIP\u2026"
            scope.launch {
                try {
                    val result = withContext(Dispatchers.IO) {
                        importZip(resolver, root, folderId, uri)
                    }
                    snack("ZIP imported: ${result.files} file(s)" +
                        if (result.skipped > 0)
                            ", ${result.skipped} skipped (already exist or unsafe path)"
                        else "")
                    onChanged()
                } catch (e: Exception) {
                    onError("ZIP import failed.\n\n${e.message ?: e.javaClass.simpleName}")
                } finally {
                    zipBusy = null
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Bg)) {
        if (rootUri == null || folderLost) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(92.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(AccentBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null,
                        tint = Color.White, modifier = Modifier.size(46.dp))
                }
                Spacer(Modifier.height(18.dp))
                Text("Your workspace, with an agent",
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
                Spacer(Modifier.height(22.dp))
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Surface1)
                        .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    listOf(
                        Triple(Icons.Filled.FolderOpen, Amber,
                            "Pick any project folder" to
                                "Files stay where they are — no copies, no sync."),
                        Triple(Icons.Filled.AutoAwesome, Teal,
                            "Chat with your own AI provider" to
                                "Explain, fix and generate code in agent sessions."),
                        Triple(Icons.Filled.Code, Sky,
                            "A real editor on your phone" to
                                "Tabs, find & replace, HTML preview and autosave.")
                    ).forEach { (icon, tint, texts) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconChip(icon, tint, size = 40)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(texts.first, fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold)
                                Text(texts.second, fontSize = 12.sp, color = Muted)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                GradientButton(
                    text = if (folderLost) "Pick folder again" else "Pick a project folder",
                    icon = Icons.Filled.FolderOpen,
                    onClick = onPickFolder
                )
                Spacer(Modifier.height(12.dp))
                Text("Uses Android's folder picker. No storage permission needed.",
                    fontSize = 12.sp, color = Muted, textAlign = TextAlign.Center)
            }
            return@Column
        }

        // Project card: current workspace + primary actions
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Surface1)
                .border(1.dp, CardBorder, RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconChip(Icons.Filled.FolderOpen, Amber, size = 48)
                Spacer(Modifier.width(13.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(rootName, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        stack.joinToString(" / ") { it.second } +
                            "  \u2022  ${entries.size} item(s)",
                        fontSize = 12.sp, color = Muted, maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onPickFolder) {
                    Icon(Icons.Filled.SwapHoriz,
                        contentDescription = "Change project folder", tint = Muted)
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PillAction(Icons.Filled.Add, "New file") {
                    createKind = "file"; createName = ""
                }
                PillAction(Icons.Filled.Folder, "New folder", tint = Amber) {
                    createKind = "folder"; createName = ""
                }
                PillAction(Icons.Filled.AutoAwesome, "Template", tint = Violet) {
                    showProject = true
                }
                PillAction(Icons.Filled.Search, "Search", tint = Sky) {
                    showSearch = true
                }
            }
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
            Box {
                IconButton(onClick = { paneMenu = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Folder actions",
                        tint = Muted)
                }
                DropdownMenu(expanded = paneMenu, onDismissRequest = { paneMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Search in folder") },
                        leadingIcon = { Icon(Icons.Filled.Search, null) },
                        onClick = { paneMenu = false; showSearch = true }
                    )
                    DropdownMenuItem(
                        text = { Text("Sort files") },
                        leadingIcon = { Icon(Icons.Filled.Sort, null) },
                        onClick = { paneMenu = false; showSort = true }
                    )
                    DropdownMenuItem(
                        text = { Text("New project from template") },
                        leadingIcon = { Icon(Icons.Filled.AutoAwesome, null) },
                        onClick = { paneMenu = false; showProject = true }
                    )
                    DropdownMenuItem(
                        text = { Text("Export folder as ZIP") },
                        leadingIcon = { Icon(Icons.Filled.Archive, null) },
                        onClick = {
                            paneMenu = false
                            val folderName = stack.lastOrNull()?.second ?: "project"
                            exportZipLauncher.launch("$folderName.zip")
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Import ZIP here") },
                        leadingIcon = { Icon(Icons.Filled.Download, null) },
                        onClick = {
                            paneMenu = false
                            importZipLauncher.launch(arrayOf("*/*"))
                        }
                    )
                }
            }
        }
        HorizontalDivider(color = CardBorder)

        zipBusy?.let { label ->
            Row(
                modifier = Modifier.fillMaxWidth()
                    .background(Surface1)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp), color = Teal, strokeWidth = 2.dp
                )
                Spacer(Modifier.width(10.dp))
                Text(label, fontSize = 13.sp, color = Muted)
            }
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(), color = Teal,
                trackColor = Surface2
            )
        }

        // Starter templates, shown at the project root
        if (stack.size == 1) {
            SectionLabel("Start a project",
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp))
            Row(
                modifier = Modifier.fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProjectTemplates.forEach { template ->
                    val web = template.id == "html"
                    SuggestionCard(
                        icon = if (web) Icons.Filled.Public else Icons.Filled.Code,
                        tint = if (web) Sky else Teal,
                        title = template.name,
                        subtitle = template.description,
                        modifier = Modifier.width(172.dp)
                    ) { showProject = true }
                }
            }
        }

        if (recents.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel("Recent files", modifier = Modifier.weight(1f))
                IconButton(onClick = onClearRecents, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Clear recent files",
                        tint = Muted, modifier = Modifier.size(15.dp))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                recents.forEach { recent ->
                    val (icon, tint) = fileIcon(
                        DocNode(recent.documentId, recent.name,
                            SafRepo.mimeForName(recent.name), -1L,
                            Uri.parse(recent.uri))
                    )
                    Column(
                        modifier = Modifier.width(152.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Surface1)
                            .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
                            .clickable { onOpenRecent(recent) }
                            .padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        IconChip(icon, tint, size = 38)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(recent.name, fontSize = 13.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                            Text(languageOf(recent.name).ifBlank { "File" },
                                fontSize = 11.sp, color = Muted, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Media filter chips (Clozed-style file manager)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple("all", "All", Icons.Filled.FolderOpen),
                Triple("images", "Images", Icons.Filled.Image),
                Triple("audio", "Audio", Icons.Filled.MusicNote),
                Triple("videos", "Videos", Icons.Filled.Movie),
                Triple("documents", "Documents", Icons.Filled.Description)
            ).forEach { (id, label, icon) ->
                val selected = mediaFilter == id
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(50))
                        .background(if (selected) Teal.copy(alpha = 0.16f) else Surface1)
                        .border(1.dp, if (selected) Teal.copy(alpha = 0.55f) else CardBorder,
                            RoundedCornerShape(50))
                        .clickable { mediaFilter = id }
                        .padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, contentDescription = null,
                            tint = if (selected) Teal else RedSoft,
                            modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(label, fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Teal else TextMain)
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel(
                "FILES IN " + (stack.lastOrNull()?.second ?: rootName).uppercase(),
                modifier = Modifier.weight(1f))
            IconButton(onClick = { gridMode = !gridMode }) {
                Icon(
                    if (gridMode) Icons.Filled.Menu else Icons.Filled.GridView,
                    contentDescription = if (gridMode) "List view" else "Grid view",
                    tint = Muted)
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (loading && entries.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center), color = Teal
                )
            } else if (visibleEntries.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconChip(Icons.Filled.FolderOpen, Amber, size = 64)
                    Spacer(Modifier.height(10.dp))
                    Text(if (mediaFilter == "all") "This folder is empty." else "Nothing matches this filter.", color = Muted)
                    Text("Create a file, or start from a template above.",
                        color = Muted, fontSize = 13.sp, textAlign = TextAlign.Center)
                }
            } else if (gridMode) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(visibleEntries.chunked(3)) { rowNodes ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowNodes.forEach { node ->
                                val (icon, tint) = fileIcon(node)
                                Column(
                                    modifier = Modifier.weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Surface1)
                                        .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                                        .clickable {
                                            if (node.isDirectory) onNavigate(node)
                                            else onOpenFile(node)
                                        }
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IconChip(icon, tint, size = 46)
                                    Text(node.name, fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium, color = TextMain,
                                        maxLines = 2, textAlign = TextAlign.Center,
                                        overflow = TextOverflow.Ellipsis)
                                    Text(
                                        if (node.isDirectory) "Folder"
                                        else SafRepo.formatSize(node.size),
                                        fontSize = 11.sp, color = Muted)
                                }
                            }
                            repeat(3 - rowNodes.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visibleEntries, key = { it.documentId }) { node ->
                        val (icon, tint) = fileIcon(node)
                        var menu by remember(node.documentId) { mutableStateOf(false) }
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Surface1)
                                .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
                                .clickable {
                                    if (node.isDirectory) onNavigate(node) else onOpenFile(node)
                                }
                                .padding(horizontal = 13.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconChip(icon, tint, size = 44)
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
                                    if (!node.isDirectory) {
                                        DropdownMenuItem(
                                            text = { Text("Share") },
                                            leadingIcon = { Icon(Icons.Filled.Share, null) },
                                            onClick = {
                                                menu = false
                                                scope.launch {
                                                    try {
                                                        val textLike =
                                                            node.extension in CODE_EXTENSIONS ||
                                                                node.mimeType.startsWith("text/")
                                                        if (textLike && node.size in 0..(512L * 1024L)) {
                                                            val text = withContext(Dispatchers.IO) {
                                                                SafRepo.readText(resolver, node)
                                                            }
                                                            shareText(context, node.name, text)
                                                        } else {
                                                            shareUri(context, node)
                                                        }
                                                    } catch (e: Exception) {
                                                        onError("Could not share \"${node.name}\".\n\n${e.message ?: ""}")
                                                    }
                                                }
                                            }
                                        )
                                    }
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
                }) { Text("Delete", color = RedSoft) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (showSearch && rootUri != null) {
        SearchInFolderDialog(
            rootUri = rootUri,
            rootDocId = stack.firstOrNull()?.first
                ?: SafRepo.rootDocumentId(rootUri),
            onOpenFile = onOpenFile,
            onDismiss = { showSearch = false }
        )
    }
    if (showSort) {
        SortDialog(
            current = fileSort,
            onPick = onFileSortChange,
            onDismiss = { showSort = false }
        )
    }
    if (showProject && rootUri != null) {
        val projectRoot = rootUri
        NewProjectDialog(
            onCreate = { template, name ->
                scope.launch {
                    try {
                        val parent = stack.lastOrNull()?.first
                            ?: throw IllegalStateException("No folder selected.")
                        val main = withContext(Dispatchers.IO) {
                            createProjectTemplate(resolver, projectRoot, parent, name, template)
                        }
                        snack("Project \"$name\" created from ${template.name}")
                        onChanged()
                        if (main != null) onOpenFile(main)
                    } catch (e: Exception) {
                        onError("Could not create the project.\n\n${e.message ?: ""}")
                    }
                }
            },
            onDismiss = { showProject = false }
        )
    }
}

@Composable
fun EditorPane(
    tabs: MutableList<TabState>, activeTab: Int,
    onSelectTab: (Int) -> Unit, onCloseTab: (Int) -> Unit,
    onSave: (TabState) -> Unit, goFiles: () -> Unit,
    rootUri: Uri? = null,
    editorSettings: EditorSettings = EditorSettings(),
    snack: (String) -> Unit = {}
) {
    var closeConfirm by remember { mutableStateOf<Int?>(null) }
    var preview by remember { mutableStateOf<Pair<String, String>?>(null) }
    val tab = tabs.getOrNull(activeTab)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val vScroll = remember(tab?.documentId) { ScrollState(0) }
    val hScroll = remember(tab?.documentId) { ScrollState(0) }

    // Find & replace state
    var showFind by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var replaceText by remember { mutableStateOf("") }
    var findCaseSensitive by remember { mutableStateOf(false) }
    var matchPos by remember(tab?.documentId) { mutableStateOf(-1) }
    var showGoto by remember { mutableStateOf(false) }
    var gotoText by remember { mutableStateOf("") }

    val findMatches = remember(tab?.value?.text, findQuery, findCaseSensitive) {
        val text = tab?.value?.text ?: ""
        if (findQuery.isEmpty() || text.isEmpty()) {
            emptyList()
        } else {
            val haystack = if (findCaseSensitive) text else text.lowercase()
            val needle = if (findCaseSensitive) findQuery else findQuery.lowercase()
            val out = mutableListOf<Int>()
            var from = 0
            while (from <= haystack.length - needle.length) {
                val idx = haystack.indexOf(needle, from)
                if (idx < 0) break
                out += idx
                from = idx + maxOf(1, needle.length)
                if (out.size >= 5000) break
            }
            out
        }
    }

    fun scrollToOffset(offset: Int) {
        val t = tab ?: return
        val safe = offset.coerceIn(0, t.value.text.length)
        val line = t.value.text.take(safe).count { it == '\n' }
        val linePx = with(density) {
            (editorSettings.fontSizeSp * 1.43f).sp.toPx()
        }
        scope.launch {
            vScroll.animateScrollTo(maxOf(0, ((line - 2) * linePx).toInt()))
        }
    }

    fun selectMatch(index: Int) {
        val t = tab ?: return
        if (findMatches.isEmpty()) return
        val wrapped = ((index % findMatches.size) + findMatches.size) % findMatches.size
        matchPos = wrapped
        val start = findMatches[wrapped]
        t.edit(
            t.value.copy(
                selection = TextRange(start, start + findQuery.length)
            )
        )
        scrollToOffset(start)
    }

    fun findNext() {
        val t = tab ?: return
        if (findMatches.isEmpty()) return
        val cursor = t.value.selection.start
        val next = findMatches.indexOfFirst { it > cursor }
        selectMatch(if (next >= 0) next else 0)
    }

    fun findPrevious() {
        val t = tab ?: return
        if (findMatches.isEmpty()) return
        val cursor = t.value.selection.start
        val prev = findMatches.indexOfLast { it < cursor }
        selectMatch(if (prev >= 0) prev else findMatches.lastIndex)
    }

    fun replaceOne() {
        val t = tab ?: return
        if (findQuery.isEmpty()) return
        val sel = t.value.selection
        val selected = t.value.text.substring(
            sel.start.coerceIn(0, t.value.text.length),
            sel.end.coerceIn(0, t.value.text.length)
        )
        val isMatch = if (findCaseSensitive) selected == findQuery
        else selected.equals(findQuery, ignoreCase = true)
        if (!isMatch) {
            findNext()
            return
        }
        val newText = t.value.text.substring(0, sel.start) + replaceText +
            t.value.text.substring(sel.end)
        t.edit(
            TextFieldValue(
                newText,
                selection = TextRange(sel.start + replaceText.length)
            )
        )
        snack("Replaced 1 match")
    }

    fun replaceAll() {
        val t = tab ?: return
        if (findQuery.isEmpty() || findMatches.isEmpty()) return
        val count = findMatches.size
        val newText = if (findCaseSensitive) {
            t.value.text.replace(findQuery, replaceText)
        } else {
            Regex(Regex.escape(findQuery), RegexOption.IGNORE_CASE)
                .replace(t.value.text) { replaceText }
        }
        t.edit(
            TextFieldValue(
                newText,
                selection = TextRange(
                    t.value.selection.start.coerceIn(0, newText.length)
                )
            )
        )
        matchPos = -1
        snack("Replaced $count match(es)")
    }

    fun goToLine(lineNumber: Int) {
        val t = tab ?: return
        val text = t.value.text
        val totalLines = text.count { it == '\n' } + 1
        val target = lineNumber.coerceIn(1, totalLines)
        var offset = 0
        var line = 1
        while (line < target && offset < text.length) {
            val next = text.indexOf('\n', offset)
            if (next < 0) { offset = text.length; break }
            offset = next + 1
            line++
        }
        t.edit(t.value.copy(selection = TextRange(offset)))
        scrollToOffset(offset)
    }

    preview?.let { (name, html) ->
        val previewTab = tab
        val previewRoot = rootUri
        HtmlPreviewDialog(
            title = name, html = html,
            assetResolver = if (previewRoot != null && previewTab != null) {
                { relativePath ->
                    // Resolve css/js/images next to the HTML file in the
                    // same SAF folder via document-id path arithmetic.
                    var current = if ('/' in previewTab.documentId)
                        previewTab.documentId.substringBeforeLast('/')
                    else previewTab.documentId.substringBefore(':') + ":"
                    for (part in relativePath.split('/')) {
                        when (part) {
                            "", "." -> Unit
                            ".." -> if ('/' in current)
                                current = current.substringBeforeLast('/')
                            else -> {
                                val decoded = java.net.URLDecoder
                                    .decode(part, "UTF-8")
                                current = if (current.endsWith(":"))
                                    current + decoded else "$current/$decoded"
                            }
                        }
                    }
                    val siblingId = current
                    val siblingUri = DocumentsContract
                        .buildDocumentUriUsingTree(previewRoot, siblingId)
                    val stream = context.contentResolver
                        .openInputStream(siblingUri)
                    if (stream == null) null
                    else mimeTypeFor(siblingId) to stream
                }
            } else null
        ) { preview = null }
    }

    Column(modifier = Modifier.fillMaxSize().background(Bg).imePadding()) {
        if (tabs.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(88.dp)
                        .clip(RoundedCornerShape(28.dp))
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
                GradientButton("Browse projects", Icons.Filled.FolderOpen, onClick = goFiles)
            }
            return@Column
        }

        // Tabs
        Row(
            modifier = Modifier.fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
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
                        .padding(start = 15.dp, end = 5.dp, top = 7.dp, bottom = 7.dp),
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
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Surface1)
                    .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${languageOf(tab.name)}  •  ${tab.value.text.count { it == '\n' } + 1} lines" +
                        if (tab.dirty) "  •  unsaved" else "  •  saved",
                    fontSize = 12.sp, color = if (tab.dirty) Amber else Muted,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { tab.undo() }, enabled = tab.canUndo,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Filled.Undo, contentDescription = "Undo",
                        tint = if (tab.canUndo) TextMain else Muted.copy(alpha = 0.4f),
                        modifier = Modifier.size(19.dp))
                }
                IconButton(
                    onClick = { tab.redo() }, enabled = tab.canRedo,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Filled.Redo, contentDescription = "Redo",
                        tint = if (tab.canRedo) TextMain else Muted.copy(alpha = 0.4f),
                        modifier = Modifier.size(19.dp))
                }
                IconButton(
                    onClick = { showFind = !showFind },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Filled.Search, contentDescription = "Find and replace",
                        tint = if (showFind) Teal else TextMain,
                        modifier = Modifier.size(19.dp))
                }
                TextButton(onClick = { gotoText = ""; showGoto = true }) {
                    Text("Go to line", fontSize = 12.sp)
                }
                IconButton(
                    onClick = {
                        if (tab.value.text.length <= 512_000) {
                            shareText(context, tab.name, tab.value.text)
                        } else {
                            shareUri(
                                context,
                                DocNode(tab.documentId, tab.name,
                                    SafRepo.mimeForName(tab.name), -1L, tab.uri)
                            )
                        }
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = "Share file",
                        tint = TextMain, modifier = Modifier.size(18.dp))
                }
                if (tab.name.substringAfterLast('.', "").lowercase()
                        in setOf("html", "htm")) {
                    GradientButton("Preview", Icons.Filled.Visibility,
                        compact = true) {
                        preview = tab.name to tab.value.text
                    }
                    Spacer(Modifier.width(6.dp))
                }
                TextButton(onClick = { onSave(tab) }, enabled = tab.dirty) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Save")
                }
            }
            HorizontalDivider(color = Surface2)

            if (showFind) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Surface1)
                        .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = findQuery,
                            onValueChange = { findQuery = it; matchPos = -1 },
                            label = { Text("Find") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            when {
                                findQuery.isEmpty() -> ""
                                findMatches.isEmpty() -> "0 matches"
                                matchPos in findMatches.indices ->
                                    "${matchPos + 1}/${findMatches.size}"
                                else -> "${findMatches.size} match(es)"
                            },
                            fontSize = 12.sp,
                            color = if (findQuery.isNotEmpty() && findMatches.isEmpty())
                                RedSoft else Muted
                        )
                        IconButton(onClick = { findPrevious() },
                            enabled = findMatches.isNotEmpty(),
                            modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Filled.KeyboardArrowUp,
                                contentDescription = "Previous match",
                                tint = TextMain, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { findNext() },
                            enabled = findMatches.isNotEmpty(),
                            modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Next match",
                                tint = TextMain, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { showFind = false },
                            modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Filled.Close,
                                contentDescription = "Close find bar",
                                tint = Muted, modifier = Modifier.size(18.dp))
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = replaceText,
                            onValueChange = { replaceText = it },
                            label = { Text("Replace with") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (findCaseSensitive) Teal.copy(alpha = 0.18f)
                                    else Surface2
                                )
                                .border(1.dp,
                                    if (findCaseSensitive) Teal else CardBorder,
                                    RoundedCornerShape(10.dp))
                                .clickable {
                                    findCaseSensitive = !findCaseSensitive
                                    matchPos = -1
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text("Aa", fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (findCaseSensitive) Teal else Muted)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { replaceOne() },
                            enabled = findMatches.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = null,
                                modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Replace", fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = { replaceAll() },
                            enabled = findMatches.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Replace all", fontSize = 13.sp) }
                        Text(
                            if (findCaseSensitive) "Case-sensitive"
                            else "Case-insensitive (Aa to toggle)",
                            fontSize = 11.sp, color = Muted,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
                HorizontalDivider(color = CardBorder)
            }

            val text = tab.value.text
            val lineCount = remember(text) { text.count { it == '\n' } + 1 }
            val longest = remember(text) {
                if (text.length > HIGHLIGHT_MAX_CHARS) 120
                else text.lineSequence().maxOfOrNull { it.length } ?: 0
            }
            val fontSizeSp = editorSettings.fontSizeSp.coerceIn(11f, 20f)
            val editorWidth = maxOf(
                320,
                minOf(6000, (longest * fontSizeSp * 0.62f).toInt() + 48)
            ).dp
            val gutterWidth = (28 + lineCount.toString().length * 9).dp
            val lineHeight = (fontSizeSp * 1.43f).sp
            val codeStyle = TextStyle(
                fontFamily = FontFamily.Monospace, fontSize = fontSizeSp.sp,
                lineHeight = lineHeight, color = Color(0xFFE2E8F0)
            )
            val highlight = remember(tab.name) {
                CodeHighlightTransformation(
                    tab.name.substringAfterLast('.', "").lowercase() in CODE_EXTENSIONS
                )
            }
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF07090C))
                    .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
                    .verticalScroll(vScroll)
                    .padding(vertical = 12.dp)
            ) {
                if (editorSettings.showLineNumbers) {
                    Text(
                        text = (1..lineCount).joinToString("\n"),
                        style = codeStyle.copy(
                            color = Color(0xFF475569), textAlign = TextAlign.End
                        ),
                        modifier = Modifier.width(gutterWidth).padding(end = 10.dp)
                    )
                } else {
                    Spacer(Modifier.width(12.dp))
                }
                Box(
                    modifier = if (editorSettings.wordWrap) {
                        Modifier.weight(1f)
                    } else {
                        Modifier.weight(1f).horizontalScroll(hScroll)
                    }
                ) {
                    BasicTextField(
                        value = tab.value,
                        onValueChange = { tab.edit(it) },
                        textStyle = codeStyle,
                        cursorBrush = SolidColor(Teal),
                        visualTransformation = highlight,
                        modifier = if (editorSettings.wordWrap) {
                            Modifier.fillMaxWidth().padding(end = 16.dp)
                        } else {
                            Modifier.width(editorWidth).padding(end = 16.dp)
                        }
                    )
                }
            }
            HorizontalDivider(color = CardBorder)
            Row(
                modifier = Modifier.fillMaxWidth().background(Surface1)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(8.dp).background(
                    if (tab.dirty) Amber else Teal, CircleShape))
                Spacer(Modifier.width(8.dp))
                val cursorOffset = tab.value.selection.start
                    .coerceIn(0, tab.value.text.length)
                val cursorLine = tab.value.text.take(cursorOffset)
                    .count { it == '\n' } + 1
                val cursorCol = cursorOffset -
                    tab.value.text.lastIndexOf('\n', cursorOffset - 1)
                Text(
                    "${languageOf(tab.name)}  \u2022  Ln $cursorLine, Col $cursorCol" +
                        "  \u2022  $lineCount lines  \u2022  " +
                        "${formatCount(tab.value.text.length)} chars" +
                        if (editorSettings.autosave) "  \u2022  autosave on" else "",
                    fontSize = 11.sp, color = Muted, modifier = Modifier.weight(1f),
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(if (tab.dirty) "Unsaved" else "Saved",
                    fontSize = 11.sp, color = if (tab.dirty) Amber else Teal,
                    fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showGoto && tab != null) {
        val totalLines = tab.value.text.count { it == '\n' } + 1
        AlertDialog(
            onDismissRequest = { showGoto = false },
            title = { Text("Go to line") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = gotoText,
                        onValueChange = { input ->
                            gotoText = input.filter { it.isDigit() }.take(7)
                        },
                        label = { Text("Line number (1\u2013$totalLines)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = gotoText.toIntOrNull() != null,
                    onClick = {
                        gotoText.toIntOrNull()?.let { goToLine(it) }
                        showGoto = false
                    }
                ) { Text("Go") }
            },
            dismissButton = {
                TextButton(onClick = { showGoto = false }) { Text("Cancel") }
            }
        )
    }

    closeConfirm?.let { idx ->
        val t = tabs.getOrNull(idx)
        AlertDialog(
            onDismissRequest = { closeConfirm = null },
            title = { Text("Unsaved changes") },
            text = { Text("\"${t?.name}\" has unsaved changes. Close it and lose them?") },
            confirmButton = {
                TextButton(onClick = { closeConfirm = null; onCloseTab(idx) }) {
                    Text("Discard", color = RedSoft)
                }
            },
            dismissButton = {
                TextButton(onClick = { closeConfirm = null }) { Text("Keep editing") }
            }
        )
    }
}

// --------------------------------------------------------------- AI pane

// ---------------------------------------------------------- Markdown render
//
// Lightweight markdown for AI replies (no library): headings, bold/italic,
// inline code chips, links, bullet/numbered lists, quotes, rules, tables
// and fenced code blocks in a dark box. Unclosed markers while streaming
// render styled instead of showing raw ** or ```.

data class MdBlock(
    val kind: String, // code, heading, bullet, numbered, quote, rule, table, para
    val text: String,
    val lang: String = "",
    val level: Int = 0
)

fun parseMarkdown(markdown: String): List<MdBlock> {
    val lines = markdown.replace("\r\n", "\n").split("\n")
    val out = mutableListOf<MdBlock>()
    val para = mutableListOf<String>()
    fun flushPara() {
        if (para.isNotEmpty()) {
            out += MdBlock("para", para.joinToString("\n").trim())
            para.clear()
        }
    }
    val heading = Regex("""^(#{1,6})\s+(.*)$""")
    val bullet = Regex("""^(\s*)[-*•]\s+(.*)$""")
    val numbered = Regex("""^(\s*)(\d+)[.)]\s+(.*)$""")
    var i = 0
    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()
        when {
            trimmed.startsWith("```") -> {
                flushPara()
                val lang = trimmed.removePrefix("```").trim()
                    .split(" ").firstOrNull()?.ifBlank { "code" } ?: "code"
                val code = mutableListOf<String>()
                i++
                while (i < lines.size && !lines[i].trim().startsWith("```")) {
                    code += lines[i]; i++
                }
                // i is at closing fence or EOF (streaming) — both fine.
                out += MdBlock("code", code.joinToString("\n").trimEnd('\n'), lang)
            }
            trimmed.isEmpty() -> flushPara()
            heading.matches(trimmed) -> {
                flushPara()
                val m = heading.find(trimmed)!!
                out += MdBlock("heading", m.groupValues[2].trim(),
                    level = m.groupValues[1].length)
            }
            trimmed.matches(Regex("""(-{3,}|\*{3,}|_{3,})""")) -> {
                flushPara(); out += MdBlock("rule", "")
            }
            trimmed.startsWith(">") -> {
                flushPara()
                out += MdBlock("quote", trimmed.removePrefix(">").trim())
            }
            bullet.matches(line) -> {
                flushPara()
                val m = bullet.find(line)!!
                out += MdBlock("bullet", m.groupValues[2].trim(),
                    level = (m.groupValues[1].length / 2).coerceAtMost(3))
            }
            numbered.matches(line) -> {
                flushPara()
                val m = numbered.find(line)!!
                out += MdBlock("numbered", m.groupValues[3].trim(),
                    lang = m.groupValues[2],
                    level = (m.groupValues[1].length / 2).coerceAtMost(3))
            }
            trimmed.startsWith("|") && trimmed.endsWith("|") -> {
                flushPara()
                val rows = mutableListOf<String>()
                while (i < lines.size) {
                    val t = lines[i].trim()
                    if (t.startsWith("|") && t.endsWith("|")) { rows += t; i++ }
                    else break
                }
                i-- // outer loop advances past the last table row
                out += MdBlock("table", rows.joinToString("\n"))
            }
            else -> para += line
        }
        i++
    }
    flushPara()
    if (out.isEmpty()) out += MdBlock("para", markdown.trim())
    return out
}

/** Inline markdown -> AnnotatedString. [base] carries inherited style. */
fun inlineMarkdown(text: String): AnnotatedString = buildAnnotatedString {
    appendInline(text, SpanStyle())
}

private fun AnnotatedString.Builder.appendInline(text: String, base: SpanStyle) {
    var i = 0
    fun emit(chunk: String, style: SpanStyle) {
        if (chunk.isEmpty()) return
        pushStyle(base.merge(style)); append(chunk); pop()
    }
    while (i < text.length) {
        val rest = text.substring(i)
        when {
            rest.startsWith("`") && !rest.startsWith("```") -> {
                val end = rest.indexOf('`', 1)
                val content = if (end > 0) rest.substring(1, end) else rest.substring(1)
                pushStyle(base.merge(SpanStyle(
                    fontFamily = FontFamily.Monospace, color = Teal,
                    background = Teal.copy(alpha = 0.14f), fontWeight = FontWeight.SemiBold
                )))
                append(" $content "); pop()
                i += if (end > 0) end + 1 else rest.length
            }
            rest.startsWith("**") || rest.startsWith("__") -> {
                val marker = rest.substring(0, 2)
                val end = rest.indexOf(marker, 2)
                val content = if (end > 0) rest.substring(2, end) else rest.substring(2)
                appendInline(content, base.merge(SpanStyle(
                    fontWeight = FontWeight.Bold, color = TextMain
                )))
                i += if (end > 0) end + 2 else rest.length
            }
            rest.startsWith("~~") -> {
                val end = rest.indexOf("~~", 2)
                val content = if (end > 0) rest.substring(2, end) else rest.substring(2)
                appendInline(content, base.merge(
                    SpanStyle(textDecoration = TextDecoration.LineThrough)))
                i += if (end > 0) end + 2 else rest.length
            }
            rest.startsWith("[") -> {
                val close = rest.indexOf("](")
                val endParen = if (close > 0) rest.indexOf(')', close + 2) else -1
                if (close > 0 && endParen > close) {
                    val label = rest.substring(1, close)
                    val url = rest.substring(close + 2, endParen)
                    pushStringAnnotation("URL", url)
                    pushStyle(base.merge(SpanStyle(
                        color = Sky, textDecoration = TextDecoration.Underline,
                        fontWeight = FontWeight.SemiBold
                    )))
                    append(label); pop(); pop()
                    i += endParen + 1
                } else {
                    emit("[", SpanStyle()); i++
                }
            }
            (rest.startsWith("*") || rest.startsWith("_")) && rest.length > 1 &&
                !rest[1].isWhitespace() -> {
                val marker = rest[0]
                val end = rest.indexOf(marker, 1)
                if (end > 1) {
                    appendInline(rest.substring(1, end), base.merge(
                        SpanStyle(fontStyle = FontStyle.Italic)))
                    i += end + 1
                } else {
                    emit(marker.toString(), SpanStyle()); i++
                }
            }
            else -> {
                // Plain run up to the next possible marker.
                var j = i + 1
                while (j < text.length && text[j] !in "`*_~[") j++
                emit(text.substring(i, j), SpanStyle())
                i = j
            }
        }
    }
}

@Composable
fun MdInlineText(text: String, fontSize: Int = 14, color: Color = TextMain,
                 fontWeight: FontWeight = FontWeight.Normal) {
    val annotated = remember(text, Palette) { inlineMarkdown(text) }
    val uriHandler = LocalUriHandler.current
    ClickableText(
        text = annotated,
        style = TextStyle(color = color, fontSize = fontSize.sp,
            lineHeight = (fontSize + 7).sp, fontWeight = fontWeight),
        onClick = { offset ->
            annotated.getStringAnnotations("URL", offset, offset)
                .firstOrNull()?.let { ann ->
                    try { uriHandler.openUri(ann.item) } catch (e: Exception) { }
                }
        }
    )
}

@Composable
fun MarkdownText(markdown: String, onCopy: (String) -> Unit) {
    val blocks = remember(markdown) { parseMarkdown(markdown) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        blocks.forEach { block ->
            when (block.kind) {
                "code" -> CodeBlockCard(block.text, block.lang, onCopy)
                "heading" -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.width(3.dp)
                        .height(if (block.level <= 1) 20.dp else 16.dp)
                        .background(AccentBrush, RoundedCornerShape(2.dp)))
                    Spacer(Modifier.width(8.dp))
                    MdInlineText(block.text,
                        fontSize = when (block.level) { 1 -> 18; 2 -> 16; else -> 15 },
                        fontWeight = FontWeight.Bold)
                }
                "bullet" -> Row(modifier = Modifier.padding(start = (block.level * 16).dp)) {
                    Box(modifier = Modifier.padding(top = 7.dp).size(6.dp)
                        .background(Teal, CircleShape))
                    Spacer(Modifier.width(9.dp))
                    Box(modifier = Modifier.weight(1f)) { MdInlineText(block.text) }
                }
                "numbered" -> Row(modifier = Modifier.padding(start = (block.level * 16).dp)) {
                    Text("${block.lang}.", color = Teal, fontWeight = FontWeight.Bold,
                        fontSize = 14.sp)
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) { MdInlineText(block.text) }
                }
                "quote" -> Row(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Teal.copy(alpha = 0.07f))
                        .padding(horizontal = 11.dp, vertical = 8.dp)
                ) {
                    Box(modifier = Modifier.width(3.dp).height(18.dp)
                        .background(Teal, RoundedCornerShape(2.dp)))
                    Spacer(Modifier.width(9.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        MdInlineText(block.text, color = Muted)
                    }
                }
                "rule" -> HorizontalDivider(color = CardBorder)
                "table" -> MdTable(block.text)
                else -> MdInlineText(block.text)
            }
        }
    }
}

@Composable
fun MdTable(raw: String) {
    val rows = remember(raw) {
        raw.split("\n").map { row ->
            row.trim().trim('|').split("|").map { it.trim() }
        }.filter { cells ->
            cells.any { it.isNotEmpty() } &&
                !cells.all { it.matches(Regex(""":?-{2,}:?""")) }
        }
    }
    if (rows.isEmpty()) return
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
    ) {
        rows.forEachIndexed { r, cells ->
            Row(
                modifier = Modifier.fillMaxWidth()
                    .background(if (r == 0) Teal.copy(alpha = 0.12f)
                                else if (r % 2 == 0) Surface2.copy(alpha = 0.5f)
                                else Color.Transparent)
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                cells.forEach { cell ->
                    Box(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        MdInlineText(cell, fontSize = 13,
                            fontWeight = if (r == 0) FontWeight.Bold
                                         else FontWeight.Normal)
                    }
                }
            }
            if (r < rows.lastIndex) HorizontalDivider(color = CardBorder)
        }
    }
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

/**
 * Live / saved model reasoning. While streaming it stays expanded and
 * auto-scrolls; afterwards it collapses to a one-line summary that can be
 * re-expanded from chat history.
 */
@Composable
fun ThinkingPanel(
    reasoning: String, live: Boolean, thinkingMs: Long, animMs: Int
) {
    if (reasoning.isBlank()) return
    var expanded by remember(live) { mutableStateOf(live) }
    val scroll = rememberScrollState()
    LaunchedEffect(reasoning.length, expanded) {
        if (live && expanded) scroll.scrollTo(scroll.maxValue)
    }
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Violet.copy(alpha = if (Palette.dark) 0.10f else 0.08f))
            .border(1.dp, Violet.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Psychology, contentDescription = null,
                tint = Violet, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                if (live) "Thinking\u2026 ${formatElapsed(thinkingMs)} \u2022 " +
                        "${formatCount(reasoning.length)} chars"
                    else "Thought for ${formatElapsed(thinkingMs)} \u2022 " +
                        "${formatCount(reasoning.length)} chars" +
                        if (expanded) "" else " \u2014 tap to expand",
                fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Violet,
                modifier = Modifier.weight(1f), maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (live) {
                TypingDots(animMs)
                Spacer(Modifier.width(6.dp))
            }
            Icon(
                if (expanded) Icons.Filled.KeyboardArrowUp
                else Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse thinking"
                                     else "Expand thinking",
                tint = Violet, modifier = Modifier.size(19.dp)
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column {
                HorizontalDivider(color = Violet.copy(alpha = 0.25f))
                Text(
                    reasoning.trim(),
                    fontSize = 13.sp, lineHeight = 19.sp,
                    fontStyle = FontStyle.Italic, color = Muted,
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(max = if (live) 220.dp else 340.dp)
                        .verticalScroll(scroll)
                        .padding(horizontal = 13.dp, vertical = 10.dp)
                )
            }
        }
    }
}

fun mimeTypeFor(name: String): String =
    when (name.substringAfterLast('.', "").lowercase()) {
        "html", "htm" -> "text/html"
        "css" -> "text/css"
        "js", "mjs" -> "text/javascript"
        "json" -> "application/json"
        "png" -> "image/png"
        "jpg", "jpeg" -> "image/jpeg"
        "gif" -> "image/gif"
        "svg" -> "image/svg+xml"
        "webp" -> "image/webp"
        "ico" -> "image/x-icon"
        "woff" -> "font/woff"
        "woff2" -> "font/woff2"
        "ttf" -> "font/ttf"
        "mp3" -> "audio/mpeg"
        "wav" -> "audio/wav"
        "ogg" -> "audio/ogg"
        "mp4" -> "video/mp4"
        "webm" -> "video/webm"
        "txt" -> "text/plain"
        else -> "application/octet-stream"
    }

/**
 * Full-screen HTML preview of the user's own code (including unsaved editor
 * content). Relative assets are served from sibling files in the same SAF
 * folder when [assetResolver] can resolve them; no JS bridge is exposed and
 * file/content access inside the WebView stays disabled.
 */
@Composable
fun HtmlPreviewDialog(
    title: String, html: String,
    assetResolver: ((String) -> Pair<String, java.io.InputStream>?)? = null,
    onClose: () -> Unit
) {
    var reloadKey by remember { mutableStateOf(0) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    BackHandler { onClose() }
    val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
    SideEffect {
        dialogWindow?.setLayout(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.MATCH_PARENT
        )
    }
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(modifier = Modifier.fillMaxSize().background(Bg)) {
            Row(
                modifier = Modifier.fillMaxWidth().background(HeaderBrush)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Visibility, contentDescription = null,
                    tint = Teal, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                        color = TextMain, maxLines = 1,
                        overflow = TextOverflow.Ellipsis)
                    Text("HTML preview", fontSize = 11.sp, color = Muted)
                }
                IconButton(onClick = { reloadKey++ }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reload preview",
                        tint = Muted)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close preview",
                        tint = Muted)
                }
            }
            HorizontalDivider(color = CardBorder)
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.mediaPlaybackRequiresUserGesture = false
                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView?, request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val url = request?.url ?: return null
                                if (url.host != "aprax.local") return null
                                val path = url.path?.removePrefix("/") ?: return null
                                if (path.isBlank()) return null
                                val resolved = try {
                                    assetResolver?.invoke(path)
                                } catch (e: Exception) { null } ?: return null
                                return WebResourceResponse(
                                    resolved.first, "UTF-8", resolved.second)
                            }
                        }
                        webView = this
                    }
                },
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        }
    }
    LaunchedEffect(html, reloadKey, webView) {
        webView?.loadDataWithBaseURL(
            "https://aprax.local/", html, "text/html", "UTF-8", null)
    }
    DisposableEffect(Unit) {
        onDispose {
            webView?.stopLoading()
            webView?.destroy()
            webView = null
        }
    }
}

@Composable
fun CodeBlockCard(code: String, lang: String, onCopy: (String) -> Unit) {
    var showPreview by remember(code) { mutableStateOf(false) }
    val isHtml = lang.lowercase() in setOf("html", "htm") ||
        code.trimStart().startsWith("<!DOCTYPE html", ignoreCase = true) ||
        code.trimStart().startsWith("<html", ignoreCase = true)
    if (showPreview) {
        HtmlPreviewDialog("AI code preview", code) { showPreview = false }
    }
    // Code always sits in a dark box, in both light and dark themes.
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0A0F16))
            .border(1.dp, Teal.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Color(0xFF141E2E))
                .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(8.dp).background(Teal, CircleShape))
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.Code, contentDescription = null,
                tint = Teal, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(7.dp))
            Text(lang, fontSize = 12.sp, color = Color(0xFFCBD5E1),
                fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            if (isHtml) {
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                        .clickable { showPreview = true }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Visibility, contentDescription = "Preview HTML",
                        tint = Teal, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Preview", fontSize = 12.sp, color = Teal,
                        fontWeight = FontWeight.Bold)
                }
            }
            Row(
                modifier = Modifier.clip(RoundedCornerShape(8.dp))
                    .clickable { onCopy(code) }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy code",
                    tint = Color(0xFF94A3B8), modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text("Copy", fontSize = 12.sp, color = Color(0xFF94A3B8),
                    fontWeight = FontWeight.SemiBold)
            }
        }
        HorizontalDivider(color = Color(0xFF22314A))
        val highlighted = remember(code) { highlightedCode(code) }
        val lineCount = remember(code) { code.count { it == '\n' } + 1 }
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            Text(
                text = (1..lineCount).joinToString("\n"),
                fontSize = 12.sp, lineHeight = 18.sp,
                fontFamily = FontFamily.Monospace, color = Color(0xFF475569),
                textAlign = TextAlign.End,
                modifier = Modifier.padding(start = 10.dp, end = 10.dp)
            )
            Box(modifier = Modifier.weight(1f)
                .horizontalScroll(rememberScrollState())) {
                Text(highlighted, fontSize = 13.sp, lineHeight = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(end = 14.dp))
            }
        }
    }
}

/** Compact one-line result of an automatic agent action. */
@Composable
fun AgentNoteLine(note: AgentNote, onOpen: (AgentNote) -> Unit) {
    val openable = note.documentId.isNotBlank() && note.uri.isNotBlank()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 43.dp)
            .clip(RoundedCornerShape(50))
            .background(Teal.copy(alpha = 0.10f))
            .then(
                if (openable) Modifier.clickable { onOpen(note) }
                else Modifier)
            .padding(horizontal = 11.dp, vertical = 6.dp)
    ) {
        Icon(
            if (openable) Icons.Filled.Description
            else Icons.Filled.Check,
            contentDescription = null, tint = Teal,
            modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(note.label, fontSize = 12.sp, color = TextMain,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (openable) {
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Filled.ChevronRight, contentDescription = "Open file",
                tint = Muted, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
fun AssistantBubble(
    text: String, model: String, streaming: Boolean, animMs: Int,
    hasTab: Boolean,
    reasoning: String = "", thinkingMs: Long = 0L, showThinking: Boolean = true,
    notes: List<AgentNote> = emptyList(),
    onOpenNote: (AgentNote) -> Unit = {},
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
            if (showThinking && reasoning.isNotBlank()) {
                Spacer(Modifier.height(7.dp))
                ThinkingPanel(reasoning, live = streaming && text.isBlank(),
                    thinkingMs = thinkingMs, animMs = animMs)
            }
            Spacer(Modifier.height(5.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Surface1),
                shape = RoundedCornerShape(
                    topStart = 6.dp, topEnd = 22.dp, bottomEnd = 22.dp, bottomStart = 22.dp
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(15.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    if (text.isBlank()) {
                        Text(
                            if (reasoning.isNotBlank())
                                "Thinking above \u2014 answer will appear here\u2026"
                            else "Waiting for the model\u2026",
                            color = Muted, fontSize = 14.sp)
                    } else {
                        MarkdownText(text, onCopy)
                        if (streaming) {
                            Text("▍", color = Teal, fontSize = 14.sp)
                        }
                    }
                }
            }
            if (notes.isNotEmpty()) {
                Spacer(Modifier.height(7.dp))
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    notes.forEach { note ->
                        // Notes inside the bubble align with its content.
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Teal.copy(alpha = 0.10f))
                                .then(
                                    if (note.documentId.isNotBlank())
                                        Modifier.clickable { onOpenNote(note) }
                                    else Modifier)
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                if (note.documentId.isNotBlank())
                                    Icons.Filled.Description
                                else Icons.Filled.Check,
                                contentDescription = null, tint = Teal,
                                modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(note.label, fontSize = 12.sp,
                                color = TextMain, maxLines = 2,
                                overflow = TextOverflow.Ellipsis)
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

/**
 * Chats home in the warm cream/rust design language: top icon row,
 * large serif title, search field, live status pill, session cards
 * with avatar tiles, and a floating "+ New session" gradient pill.
 */
@Composable
fun ChatsHome(
    sessions: List<ChatSession>,
    currentTitle: String?,
    currentCount: Int,
    search: String,
    onSearchChange: (String) -> Unit,
    modelLabel: String,
    hostLabel: String,
    onImport: () -> Unit,
    onRefresh: () -> Unit,
    onBrowser: () -> Unit,
    onSettings: () -> Unit,
    onNewSession: () -> Unit,
    onOpenCurrent: () -> Unit,
    onLoad: (ChatSession) -> Unit,
    onDelete: (ChatSession) -> Unit,
    onRename: (ChatSession, String) -> Unit,
    onExport: (ChatSession) -> Unit
) {
    var renameTarget by remember { mutableStateOf<ChatSession?>(null) }
    var renameText by remember { mutableStateOf("") }
    val query = search.trim().lowercase()
    val filtered = if (query.isEmpty()) sessions else sessions.filter { session ->
        session.title.lowercase().contains(query) ||
            session.messages.any { it.text.lowercase().contains(query) }
    }
    val showCurrent = currentCount > 0 &&
        (query.isEmpty() ||
            (currentTitle ?: "").lowercase().contains(query))

    Box(modifier = Modifier.fillMaxSize().background(Bg)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp, end = 20.dp, top = 18.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onImport) {
                        Icon(Icons.Filled.Upload,
                            contentDescription = "Import session",
                            tint = TextMain)
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh,
                            contentDescription = "Refresh chats",
                            tint = TextMain)
                    }
                    IconButton(onClick = onBrowser) {
                        Icon(Icons.Filled.Public,
                            contentDescription = "Browser", tint = TextMain)
                    }
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Filled.Settings,
                            contentDescription = "Settings", tint = TextMain)
                    }
                }
                Spacer(Modifier.height(26.dp))
                Text("Chats", fontFamily = DisplayFont, fontSize = 44.sp,
                    fontWeight = FontWeight.Medium, color = Teal)
                Spacer(Modifier.height(22.dp))
                OutlinedTextField(
                    value = search, onValueChange = onSearchChange,
                    placeholder = { Text("Search chats", color = Muted) },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null,
                            tint = Muted)
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Surface1,
                        unfocusedContainerColor = Surface1,
                        focusedBorderColor = Teal.copy(alpha = 0.6f),
                        unfocusedBorderColor = CardBorder
                    )
                )
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(50))
                        .background(Surface1)
                        .border(1.dp, CardBorder, RoundedCornerShape(50))
                        .padding(horizontal = 13.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(9.dp).background(
                                if (modelLabel.isBlank()) Amber
                                else Color(0xFF22A35A),
                                CircleShape)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (modelLabel.isBlank())
                                "setup needed \u2022 add your provider"
                            else "live \u2022 on-device \u2022 $modelLabel",
                            fontSize = 13.sp, color = TextMain, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            item {
                UpdateFlow(autoCheck = true, compact = true)
            }
            if (showCurrent) {
                item {
                    SessionCard(
                        title = currentTitle?.take(60)
                            ?: "Current session",
                        subtitle = listOf(
                            "Current session",
                            hostLabel.ifBlank { "custom provider" },
                            "$currentCount message(s)"
                        ).joinToString(" \u2022 "),
                        timeLabel = "now",
                        onClick = onOpenCurrent,
                        menu = null
                    )
                }
            }
            items(filtered) { session ->
                SessionCard(
                    title = session.title,
                    subtitle = listOf(
                        hostLabel.ifBlank { "custom provider" },
                        modelLabel.ifBlank { "no model set" },
                        "${session.messages.size} message(s)"
                    ).joinToString(" \u2022 "),
                    timeLabel = formatRelativeTime(session.createdAt),
                    onClick = { onLoad(session) },
                    menu = { dismiss ->
                        DropdownMenuItem(
                            text = { Text("Rename") },
                            leadingIcon = {
                                Icon(Icons.Filled.Edit,
                                    contentDescription = null)
                            },
                            onClick = {
                                dismiss()
                                renameTarget = session
                                renameText = session.title
                            })
                        DropdownMenuItem(
                            text = { Text("Export") },
                            leadingIcon = {
                                Icon(Icons.Filled.Share,
                                    contentDescription = null)
                            },
                            onClick = { dismiss(); onExport(session) })
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            leadingIcon = {
                                Icon(Icons.Filled.Delete,
                                    contentDescription = null, tint = RedSoft)
                            },
                            onClick = { dismiss(); onDelete(session) })
                    }
                )
            }
            if (!showCurrent && filtered.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .padding(top = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            if (query.isEmpty()) "No chats yet"
                            else "No chats match \"$search\"",
                            fontFamily = DisplayFont, fontSize = 22.sp,
                            color = TextMain)
                        Text(
                            if (query.isEmpty())
                                "Tap New session to start coding with your agent."
                            else "Try a different search.",
                            fontSize = 13.sp, color = Muted,
                            textAlign = TextAlign.Center)
                    }
                }
            }
        }
        // Floating "+ New session" gradient pill, bottom-right.
        Box(
            modifier = Modifier.align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 22.dp)
                .shadow(10.dp, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .background(AccentBrush)
                .clickable { onNewSession() }
                .padding(horizontal = 22.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Add, contentDescription = null,
                    tint = OnAccent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("New session", color = OnAccent, fontSize = 16.sp,
                    fontWeight = FontWeight.Bold)
            }
        }
    }

    renameTarget?.let { session ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename session") },
            text = {
                OutlinedTextField(
                    value = renameText, onValueChange = { renameText = it },
                    label = { Text("Title") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (renameText.isNotBlank()) {
                            onRename(session, renameText.trim())
                        }
                        renameTarget = null
                    },
                    enabled = renameText.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/** One session row: avatar tile, title, subtitle, time, optional menu. */
@Composable
fun SessionCard(
    title: String,
    subtitle: String,
    timeLabel: String,
    onClick: () -> Unit,
    menu: (@Composable (dismiss: () -> Unit) -> Unit)?
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Surface1)
            .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(
                    listOf(Sky, Teal, Violet))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                title.trim().firstOrNull()?.uppercase() ?: "A",
                color = Color.White, fontSize = 20.sp,
                fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                color = TextMain, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(3.dp))
            Text(subtitle, fontSize = 13.sp, color = Muted, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        Text(timeLabel, fontSize = 12.sp, color = Muted, maxLines = 1)
        if (menu != null) {
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert,
                        contentDescription = "Session options",
                        tint = Muted)
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false }
                ) {
                    menu { menuOpen = false }
                }
            }
        }
    }
}

@Composable
fun AiPane(
    settings: AiSettings, tab: TabState?,
    chat: MutableList<ChatMsg>, busy: Boolean, onBusy: (Boolean) -> Unit,
    activity: AiActivityState, animMs: Int, showThinking: Boolean = true,
    mcpServers: List<McpServer> = emptyList(),
    onSettingsChanged: (AiSettings) -> Unit = {},
    providersState: ProvidersState = ProvidersState(),
    onProvidersChange: (ProvidersState) -> Unit = {},
    customCommands: List<CustomCommand> = emptyList(),
    projectCommands: List<CustomCommand> = emptyList(),
    rootName: String = "Folder",
    rootUri: Uri? = null,
    browserController: BrowserController,
    onAiBrowsing: () -> Unit = {},
    onAgentFilesChanged: (List<AgentNote>) -> Unit = {},
    onOpenAgentNote: (AgentNote) -> Unit = {},
    onPickProjectFolder: () -> Unit = {},
    goEditor: () -> Unit = {},
    goBrowser: () -> Unit = {},
    goSettings: () -> Unit, snack: (String) -> Unit
) {
    val scope = rememberAppScope()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var sessionName by remember { mutableStateOf("") }
    var sessionEffort by remember { mutableStateOf<String?>(null) }
    var showNewSession by remember { mutableStateOf(false) }
    var includeFile by remember { mutableStateOf(true) }
    var applyConfirm by remember { mutableStateOf<String?>(null) }
    var showHistory by remember { mutableStateOf(false) }
    var showChats by remember { mutableStateOf(true) }
    var chatSearch by remember { mutableStateOf("") }
    var sessions by remember { mutableStateOf(ChatStore.loadSessions(context)) }
    val listState = rememberLazyListState()

    val importChatLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val raw = withContext(Dispatchers.IO) {
                        val stream = context.contentResolver.openInputStream(uri)
                            ?: throw IllegalStateException("Could not open that file.")
                        stream.use { inputStream ->
                            val bytes = inputStream.readBytes()
                            if (bytes.size > 2_000_000) throw IllegalStateException(
                                "That file is larger than 2 MB and was not imported."
                            )
                            String(bytes, Charsets.UTF_8)
                        }
                    }
                    val messages = ChatStore.parseImportedChat(raw)
                    if (messages.isEmpty()) {
                        snack("No chat messages found in that file")
                    } else {
                        ChatStore.archive(context, chat.toList())
                        sessions = ChatStore.loadSessions(context)
                        chat.clear()
                        chat.addAll(messages)
                        activity.visible = false
                        showChats = false
                        snack("Imported ${messages.size} message(s); previous chat saved to History")
                    }
                } catch (e: Exception) {
                    snack("Import failed: ${e.message ?: e.javaClass.simpleName}")
                }
            }
        }
    }

    fun newChatSession() {
        showNewSession = true
    }

    fun startNewSession(name: String, copyFrom: ChatSession?) {
        if (chat.isNotEmpty()) {
            ChatStore.archive(context, chat.toList())
            sessions = ChatStore.loadSessions(context)
            chat.clear()
        }
        if (copyFrom != null) chat.addAll(copyFrom.messages)
        activity.visible = false
        sessionName = name.trim()
        sessionEffort = null
        showNewSession = false
        showChats = false
        snack(
            if (sessionName.isNotBlank())
                "Session \"$sessionName\" started"
            else "New session started")
    }

    BackHandler(enabled = !showChats && !busy) {
        sessions = ChatStore.loadSessions(context)
        showChats = true
    }
    LaunchedEffect(showChats) {
        if (showChats) sessions = ChatStore.loadSessions(context)
    }

    // Live elapsed timer while a request runs.
    LaunchedEffect(busy) {
        while (busy) {
            if (activity.startedAt > 0) {
                activity.elapsedMs = System.currentTimeMillis() - activity.startedAt
            }
            delay(200)
        }
    }

    val showAgentHome = chat.isEmpty() && !busy && !activity.visible
    val itemCount = chat.size +
        (if (busy) 1 else 0) +
        (if (showAgentHome) 1 else 0) + 1
    LaunchedEffect(chat.size, activity.stage, activity.streamText.length / 600,
        activity.thinkingText.length / 600) {
        if ((chat.isNotEmpty() || busy) && itemCount > 1) {
            listState.animateScrollToItem(itemCount - 1)
        }
    }

    fun cancelAi() {
        activity.call?.cancel()
        activity.job?.cancel()
    }

    fun send(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || busy) return
        // Slash commands: /effort, built-ins, custom + project commands.
        var effective = trimmed
        if (trimmed.startsWith("/")) {
            val parts = trimmed.removePrefix("/").split(Regex("\\s+"), limit = 2)
            val cmdName = parts[0].lowercase()
            val cmdArgs = parts.getOrNull(1)?.trim() ?: ""
            when (cmdName) {
                "effort" -> {
                    val level = cmdArgs.lowercase()
                    if (level in setOf("auto", "low", "medium", "high")) {
                        sessionEffort = if (level == "auto") null else level
                        input = ""
                        snack("Reasoning effort: $level for this session")
                    } else {
                        snack("Usage: /effort low|medium|high|auto")
                    }
                    return
                }
                "init" -> effective =
                    "Explore this project and write an AGENTS.md-style " +
                    "summary: what it does, structure, how to build/run, " +
                    "key files and conventions. " + cmdArgs
                "explain" -> effective =
                    "Explain this code simply, step by step. " + cmdArgs
                "fix" -> effective =
                    "Find bugs and improve this code. Return the complete " +
                    "fixed file in one fenced code block, then briefly " +
                    "list what you changed. " + cmdArgs
                "tests" -> effective =
                    "Write tests for this code. Return complete test " +
                    "code in one fenced code block and explain how to " +
                    "run them. " + cmdArgs
                else -> {
                    val custom = (customCommands + projectCommands)
                        .firstOrNull { it.name.lowercase() == cmdName }
                    if (custom != null) {
                        effective = expandCommand(custom.template, cmdArgs)
                    } else {
                        snack("Unknown command /$cmdName — add it in " +
                            "Settings > Skills, commands & MCP")
                        return
                    }
                }
            }
        }
        showChats = false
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
        activity.notes.clear()
        activity.streamText = ""
        activity.thinkingText = ""
        activity.thinkingChars = 0
        activity.thinkingStartedAt = 0L
        activity.thinkingMs = 0L
        activity.receivedChars = 0
        activity.startedAt = System.currentTimeMillis()
        activity.elapsedMs = 0
        onBusy(true)

        fun markCancelled() {
            activity.failedStage = activity.stage.coerceIn(0, 3)
            activity.stage = 6
            activity.elapsedMs = System.currentTimeMillis() - activity.startedAt
            val partial = activity.streamText
            val partialThinking = activity.thinkingText
            if (activity.thinkingStartedAt > 0 && activity.thinkingMs == 0L) {
                activity.thinkingMs =
                    System.currentTimeMillis() - activity.thinkingStartedAt
            }
            if (partial.isNotBlank() || partialThinking.isNotBlank()) {
                chat.add(ChatMsg(
                    "assistant",
                    if (partial.isNotBlank()) partial + "\n\n[Cancelled by you]"
                    else "[Cancelled by you]",
                    reasoning = partialThinking,
                    thinkingMs = activity.thinkingMs,
                    notes = activity.notes.toList()
                ))
            }
            activity.streamText = ""
            activity.thinkingText = ""
            activity.visible = false
        }

        val job = scope.launch {
            try {
                val userContent = buildString {
                    append(effective)
                    if (includeFile && tab != null) {
                        val code = tab.value.text
                        val capped = if (code.length > 30_000)
                            code.take(30_000) + "\n... [truncated for context size]" else code
                        append("\n\nCurrent file: ${tab.name} (${languageOf(tab.name)})\n")
                        append("```\n").append(capped).append("\n```")
                    }
                }
                val system = AGENT_SYSTEM_PROMPT + BROWSER_SYSTEM_PROMPT +
                    " Project folder: $rootName." +
                    if (rootUri == null)
                        " No project folder is selected yet, so file " +
                        "actions will fail until the user picks one."
                    else ""
                val fileTools = AgentFileTools(
                    context.contentResolver, rootUri)
                activity.stage = 1
                val call = AiStreamCall()
                activity.call = call
                val sb = StringBuilder()
                val thinkSb = StringBuilder()
                var lastUi = 0L
                var usedFallback = false
                var modelFallbackUsed = false
                var answerStarted = false
                var mcpToolsUsed = 0
                var mcpUsed = false
                var browserToolsUsed = 0
                // Pool status (cooldowns, last used) is persisted as
                // rotation happens, without interrupting the request.
                var liveSettings = settings
                var liveProviders = providersState
                var currentProviderId = providersState.activeProviderId
                fun poolChanged(pool: List<ApiKeyEntry>) {
                    liveSettings = liveSettings.copy(
                        apiKeys = pool,
                        apiKey = pool.firstOrNull()?.key ?: "")
                    liveProviders = liveProviders.copy(
                        providers = liveProviders.providers.map {
                            if (it.id == currentProviderId)
                                it.copy(apiKeys = pool) else it
                        })
                    onProvidersChange(liveProviders)
                    if (currentProviderId ==
                        providersState.activeProviderId) {
                        onSettingsChanged(liveSettings)
                    }
                }
                fun keyEvent(note: String) { activity.addNote(note) }
                fun pushThinkingUi() {
                    activity.thinkingText = synchronized(thinkSb) { thinkSb.toString() }
                    activity.thinkingChars = thinkSb.length
                    if (activity.thinkingStartedAt > 0 && !answerStarted) {
                        activity.thinkingMs =
                            System.currentTimeMillis() - activity.thinkingStartedAt
                    }
                }
                suspend fun attempt(usedSettings: AiSettings, userOverride: String = userContent): AiReply {
                    return try {
                    withContext(Dispatchers.IO) {
                        AiClient.chatStreamWithRotation(
                            usedSettings,
                            system = system, user = userOverride, call = call,
                            onKeyEvent = ::keyEvent,
                            onPoolChanged = ::poolChanged,
                            onConnected = { activity.stage = 2 },
                            onFirstToken = {
                                answerStarted = true
                                if (activity.thinkingStartedAt > 0) {
                                    activity.thinkingMs = System.currentTimeMillis() -
                                        activity.thinkingStartedAt
                                }
                                activity.stage = 3
                            },
                            onReasoning = { delta ->
                                if (activity.thinkingStartedAt == 0L) {
                                    activity.thinkingStartedAt =
                                        System.currentTimeMillis()
                                }
                                synchronized(thinkSb) { thinkSb.append(delta) }
                                val now = System.currentTimeMillis()
                                if (now - lastUi >= 80) {
                                    lastUi = now
                                    pushThinkingUi()
                                }
                            },
                            onDelta = { delta ->
                                synchronized(sb) { sb.append(delta) }
                                val now = System.currentTimeMillis()
                                if (now - lastUi >= 80) {
                                    lastUi = now
                                    activity.streamText = synchronized(sb) { sb.toString() }
                                    activity.receivedChars = sb.length
                                    pushThinkingUi()
                                }
                            }
                        )
                    }
                } catch (e: StreamUnavailableException) {
                    if (call.cancelled) throw CancellationException()
                    usedFallback = true
                    activity.addNote(
                        "Streaming unavailable — retrying without streaming")
                    activity.stage = 2
                    synchronized(sb) { sb.setLength(0) }
                    activity.streamText = ""
                    activity.receivedChars = 0
                    // Partial thinking already shown stays; fallback reasoning
                    // is merged below without duplicating it.
                    pushThinkingUi()
                    withContext(Dispatchers.IO) {
                        AiClient.chatWithRotation(
                            usedSettings,
                            system = system, user = userOverride, call = call,
                            onKeyEvent = ::keyEvent,
                            onPoolChanged = ::poolChanged)
                    }
                    }
                }
                suspend fun plainAttempt(userOverride: String = userContent): AiReply {
                    // Auto-switch chain: active provider (all its keys
                    // rotate inside attempt), then fallback order.
                    val effort = sessionEffort ?: providersState.reasoningEffort
                    data class ChainEntry(
                        val label: String, val providerId: String,
                        val cfg: AiSettings
                    )
                    val chain = mutableListOf<ChainEntry>()
                    val active = liveProviders.active()
                    if (active != null) {
                        chain += ChainEntry(
                            "${active.name} / ${active.displayModel()}",
                            active.id,
                            active.toAiSettings()
                                .copy(reasoningEffort = effort))
                    } else {
                        chain += ChainEntry(
                            settings.model, "",
                            settings.copy(reasoningEffort = effort))
                    }
                    if (liveProviders.autoSwitch) {
                        liveProviders.fallbackOrder.forEach { entry ->
                            liveProviders.providers
                                .firstOrNull { it.id == entry.providerId }
                                ?.let { provider ->
                                    chain += ChainEntry(
                                        "${provider.name} / ${entry.model}",
                                        provider.id,
                                        provider.toAiSettings().copy(
                                            model = entry.model,
                                            reasoningEffort = effort))
                                }
                        }
                        // Legacy single fallback model still honoured.
                        val legacy = settings.fallbackModel.trim()
                        if (liveProviders.fallbackOrder.isEmpty() &&
                            legacy.isNotEmpty() &&
                            legacy != settings.model.trim() && active != null
                        ) {
                            chain += ChainEntry(
                                "${active.name} / $legacy", active.id,
                                active.toAiSettings().copy(
                                    model = legacy,
                                    reasoningEffort = effort))
                        }
                    }
                    var lastError: Exception? = null
                    for ((index, entry) in chain.withIndex()) {
                        if (call.cancelled) throw CancellationException()
                        currentProviderId = entry.providerId
                        if (index > 0) {
                            modelFallbackUsed = true
                            activity.addNote(
                                "Auto-switched to ${entry.label}")
                            activity.stage = 2
                            synchronized(sb) { sb.setLength(0) }
                            synchronized(thinkSb) { thinkSb.setLength(0) }
                            activity.streamText = ""
                            activity.thinkingText = ""
                            activity.thinkingChars = 0
                            activity.receivedChars = 0
                            answerStarted = false
                        }
                        try {
                            return attempt(entry.cfg, userOverride)
                        } catch (e: Exception) {
                            if (call.cancelled ||
                                e is CancellationException) throw e
                            lastError = e
                            if (index == chain.lastIndex) throw e
                        }
                    }
                    throw lastError
                        ?: IllegalStateException("No provider configured")
                }

                /**
                 * Agent tool loop: local file tools (when a project
                 * folder is selected) plus enabled MCP servers' tools,
                 * offered as functions; tool calls execute automatically
                 * and results feed back, up to 8 rounds. Returns null
                 * when no tools are available (plain chat continues).
                 */
                suspend fun mcpAttempt(): AiReply? {
                    val enabled = mcpServers.filter {
                        it.enabled && it.url.isNotBlank()
                    }
                    // Browser tools are always available, so the tool
                    // loop runs even without MCP servers / project.
                    activity.stage = 1
                    val sessions = mutableMapOf<String, McpSession>()
                    val discovered = mutableListOf<McpTool>()
                    val failures = mutableListOf<String>()
                    withContext(Dispatchers.IO) {
                        for (server in enabled) {
                            if (call.cancelled) throw InterruptedException("Cancelled")
                            try {
                                val session = McpSession(server, call)
                                val tools = session.listTools()
                                sessions[server.id] = session
                                discovered += tools
                            } catch (e: Exception) {
                                if (call.cancelled) throw e
                                failures += "${server.displayName()}: " +
                                    (e.message ?: e.javaClass.simpleName)
                            }
                        }
                    }
                    if (discovered.isEmpty() && failures.isNotEmpty()) {
                        activity.addNote(
                            "MCP unavailable: " +
                                failures.joinToString("; "))
                    }
                    mcpUsed = discovered.isNotEmpty()
                    if (failures.isNotEmpty()) {
                        activity.addNote(
                            "MCP server(s) unavailable: " +
                                failures.joinToString("; "))
                    }
                    // OpenAI function names: [a-zA-Z0-9_-]{1,64}.
                    val byFunctionName = mutableMapOf<String, McpTool>()
                    val toolsJson = JSONArray()
                    if (rootUri != null) {
                        val defs = AgentFileTools.definitions()
                        for (i in 0 until defs.length()) {
                            toolsJson.put(defs.optJSONObject(i))
                        }
                    }
                    val browserDefs = BrowserController.definitions()
                    for (i in 0 until browserDefs.length()) {
                        toolsJson.put(browserDefs.optJSONObject(i))
                    }
                    discovered.forEachIndexed { idx, tool ->
                        val safe = tool.name.replace(
                            Regex("[^A-Za-z0-9_-]"), "_").take(48)
                        var fnName = "mcp${idx}_$safe"
                        var suffix = 2
                        while (byFunctionName.containsKey(fnName)) {
                            fnName = "mcp${idx}_${safe}_${suffix++}"
                        }
                        byFunctionName[fnName] = tool
                        val schema = try {
                            JSONObject(tool.inputSchemaJson)
                        } catch (e: Exception) {
                            JSONObject().put("type", "object")
                                .put("properties", JSONObject())
                        }
                        if (!schema.has("type")) schema.put("type", "object")
                        if (!schema.has("properties")) {
                            schema.put("properties", JSONObject())
                        }
                        toolsJson.put(JSONObject().apply {
                            put("type", "function")
                            put("function", JSONObject().apply {
                                put("name", fnName)
                                put("description",
                                    "[${tool.serverName}] " + tool.description)
                                put("parameters", schema)
                            })
                        })
                    }
                    val messages = JSONArray().apply {
                        put(JSONObject().put("role", "system").put("content",
                            system + " Use the file tools to create and " +
                                "edit files directly whenever the user " +
                                "asks for code changes. MCP tools, when " +
                                "present, help with live/external data."))
                        put(JSONObject().put("role", "user")
                            .put("content", userContent))
                    }
                    var round = 0
                    while (round <= 8) {
                        if (call.cancelled) throw CancellationException()
                        activity.stage = 2
                        val message = withContext(Dispatchers.IO) {
                            AiClient.chatWithTools(
                                settings.copy(apiKeys = liveSettings.apiKeys,
                                    reasoningEffort = sessionEffort
                                        ?: providersState.reasoningEffort),
                                messages, toolsJson, call,
                                onKeyEvent = ::keyEvent,
                                onPoolChanged = ::poolChanged)
                        }
                        val reasoning = AiClient.messageReasoning(message)
                        if (reasoning.isNotBlank()) {
                            if (activity.thinkingStartedAt == 0L) {
                                activity.thinkingStartedAt =
                                    System.currentTimeMillis()
                            }
                            synchronized(thinkSb) { thinkSb.append(reasoning) }
                            pushThinkingUi()
                        }
                        val toolCalls = message.optJSONArray("tool_calls")
                        if (toolCalls == null || toolCalls.length() == 0) {
                            val content = message.opt("content") as? String ?: ""
                            val split = AiClient.splitThinkTags(content, "")
                            if (split.reasoning.isNotBlank()) {
                                synchronized(thinkSb) {
                                    thinkSb.append(split.reasoning)
                                }
                                pushThinkingUi()
                            }
                            activity.stage = 3
                            return AiReply(split.text, "")
                        }
                        if (round == 8) {
                            throw IllegalStateException(
                                "Tool round limit (8) reached without " +
                                    "a final answer. Try a narrower request.")
                        }
                        messages.put(message)
                        for (i in 0 until toolCalls.length()) {
                            if (call.cancelled) throw CancellationException()
                            val tc = toolCalls.optJSONObject(i) ?: continue
                            val fn = tc.optJSONObject("function")
                            val fnName = fn?.optString("name") ?: ""
                            val argsRaw = fn?.optString("arguments") ?: "{}"
                            val tool = byFunctionName[fnName]
                            val args = try {
                                if (argsRaw.isBlank()) JSONObject()
                                else JSONObject(argsRaw)
                            } catch (e: Exception) { JSONObject() }
                            val resultText: String = try {
                                when {
                                    fnName in AgentFileTools.TOOL_NAMES -> {
                                        val before = fileTools.actions.size
                                        val out = withContext(Dispatchers.IO) {
                                            fileTools.execute(fnName, args)
                                        }
                                        // Compact result lines in chat;
                                        // read/list stay silent.
                                        val fresh = fileTools.actions
                                            .drop(before)
                                        activity.notes.addAll(fresh)
                                        if (fresh.isNotEmpty()) {
                                            onAgentFilesChanged(fresh)
                                        }
                                        out.take(8000)
                                    }
                                    fnName in BrowserController.TOOL_NAMES -> {
                                        val (out, note) =
                                            browserController.execute(
                                                fnName, args,
                                                isCancelled = { call.cancelled },
                                                onAiUse = {
                                                    browserController.aiBrowsing = true
                                                    onAiBrowsing()
                                                })
                                        browserToolsUsed++
                                        if (note != null) {
                                            activity.notes.add(note)
                                        }
                                        out.take(8000)
                                    }
                                    tool != null -> {
                                        val out = withContext(Dispatchers.IO) {
                                            val session = sessions[tool.serverId]
                                                ?: McpSession(
                                                    enabled.first {
                                                        it.id == tool.serverId
                                                    }, call).also {
                                                    sessions[tool.serverId] = it
                                                }
                                            session.callTool(tool.name, args)
                                        }
                                        mcpToolsUsed++
                                        activity.addNote(
                                            "${tool.serverName} \u2022 " +
                                                "${tool.name} done")
                                        out.take(8000)
                                    }
                                    else -> throw IllegalStateException(
                                        "Unknown tool: $fnName")
                                }
                            } catch (e: Exception) {
                                if (call.cancelled) throw e
                                activity.addNote(
                                    "$fnName failed: " + (e.message
                                        ?: e.javaClass.simpleName).take(120))
                                "Error: " + (e.message
                                    ?: e.javaClass.simpleName)
                            }
                            messages.put(JSONObject().apply {
                                put("role", "tool")
                                put("tool_call_id", tc.optString("id"))
                                put("content", resultText)
                            })
                        }
                        round++
                    }
                    throw IllegalStateException("Tool loop ended unexpectedly.")
                }

                var reply: AiReply = try {
                    mcpAttempt() ?: plainAttempt()
                } catch (e: ProviderHttpException) {
                    // Provider/model rejects tools: fall back to plain
                    // chat + aprax action blocks (only before any tool
                    // actually ran).
                    if ((e.code == 400 || e.code == 422) &&
                        mcpToolsUsed == 0 && browserToolsUsed == 0 &&
                        fileTools.actions.isEmpty() && !call.cancelled
                    ) {
                        activity.addNote(
                            "Tools not supported by this model — " +
                                "using action blocks instead")
                        plainAttempt()
                    } else throw e
                }
                if (call.cancelled) throw CancellationException()
                // Fallback protocol for models without tool calling:
                // aprax-browser blocks execute in the inbuilt browser,
                // page results go back to the model, up to 3 rounds.
                var browserRounds = 0
                while (true) {
                    val (noBrowserText, browserActions) =
                        parseApraxBrowserBlocks(reply.text)
                    if (browserActions.isEmpty()) break
                    if (browserRounds >= 3 || call.cancelled) {
                        reply = AiReply(noBrowserText, reply.reasoning)
                        break
                    }
                    browserRounds++
                    val results = StringBuilder()
                    for (action in browserActions.take(6)) {
                        if (call.cancelled) throw CancellationException()
                        val mapped = browserActionToTool(action)
                        if (mapped == null) {
                            results.append("Unknown browser action: ")
                                .append(action.toString()).append("\n")
                            continue
                        }
                        val (out, note) = browserController.execute(
                            mapped.first, mapped.second,
                            isCancelled = { call.cancelled },
                            onAiUse = {
                                browserController.aiBrowsing = true
                                onAiBrowsing()
                            })
                        browserToolsUsed++
                        if (note != null) activity.notes.add(note)
                        results.append("[").append(mapped.first)
                            .append(" result]\n").append(out)
                            .append("\n\n")
                    }
                    activity.addNote("Browser results sent to the model")
                    reply = plainAttempt(
                        userContent +
                            "\n\n[Inbuilt browser results]\n" +
                            results.toString().take(12000) +
                            "\nContinue the task using these results. " +
                            "If you need more browsing, emit another " +
                            "aprax-browser block; otherwise give the " +
                            "final answer and cite source URLs.")
                    if (call.cancelled) throw CancellationException()
                }
                // Merge reasoning: streamed thinking wins; append fallback
                // reasoning only when it adds something new.
                synchronized(thinkSb) {
                    if (reply.reasoning.isNotBlank() &&
                        !thinkSb.toString().contains(reply.reasoning.trim())) {
                        if (thinkSb.isNotEmpty()) thinkSb.append("\n")
                        thinkSb.append(reply.reasoning)
                    }
                }
                if (activity.thinkingStartedAt == 0L && thinkSb.isNotEmpty()) {
                    activity.thinkingStartedAt = activity.startedAt
                }
                pushThinkingUi()
                // Fallback protocol: execute aprax-file / aprax-edit
                // blocks automatically, hide the raw blocks.
                val (cleanedText, blockActions) = parseApraxBlocks(reply.text)
                if (blockActions.isNotEmpty()) {
                    val fresh = withContext(Dispatchers.IO) {
                        executeApraxBlocks(fileTools, blockActions)
                    }
                    activity.notes.addAll(fresh)
                    if (fresh.isNotEmpty()) onAgentFilesChanged(fresh)
                }
                val finalText = cleanedText.ifBlank {
                    if (fileTools.actions.isNotEmpty() ||
                        browserToolsUsed > 0) "Done."
                    else reply.text
                }
                if (finalText.isBlank()) {
                    throw IllegalStateException(
                        "The provider sent thinking but no answer text. " +
                            "Try again or pick another model.")
                }
                activity.stage = 4
                activity.elapsedMs = System.currentTimeMillis() - activity.startedAt
                if (activity.thinkingStartedAt > 0 && activity.thinkingMs == 0L) {
                    activity.thinkingMs =
                        System.currentTimeMillis() - activity.thinkingStartedAt
                }
                chat.add(ChatMsg(
                    "assistant", finalText,
                    reasoning = synchronized(thinkSb) { thinkSb.toString() },
                    thinkingMs = activity.thinkingMs,
                    notes = activity.notes.toList()
                ))
                activity.streamText = ""
                activity.thinkingText = ""
                activity.visible = false
            } catch (e: CancellationException) {
                markCancelled()
                throw e
            } catch (e: InterruptedException) {
                if (activity.call?.cancelled == true) markCancelled()
                else {
                    activity.stage = 5
                    activity.visible = false
                    chat.add(ChatMsg(
                        "assistant",
                        "Interrupted: ${e.message ?: "unknown"}",
                        notes = activity.notes.toList()))
                }
            } catch (e: Exception) {
                if (activity.call?.cancelled == true) {
                    markCancelled()
                } else {
                    activity.stage = 5
                    activity.elapsedMs = System.currentTimeMillis() - activity.startedAt
                    val partial = activity.streamText
                    val partialThinking = activity.thinkingText
                    if (activity.thinkingStartedAt > 0 &&
                        activity.thinkingMs == 0L) {
                        activity.thinkingMs =
                            System.currentTimeMillis() - activity.thinkingStartedAt
                    }
                    if (partial.isNotBlank() || partialThinking.isNotBlank()) {
                        chat.add(ChatMsg(
                            "assistant",
                            partial.ifBlank { "[No answer received]" },
                            reasoning = partialThinking,
                            thinkingMs = activity.thinkingMs,
                            notes = activity.notes.toList()
                        ))
                        activity.streamText = ""
                        activity.thinkingText = ""
                    }
                    chat.add(
                        ChatMsg(
                            "assistant",
                            "Could not get a reply from your provider.\n\n" +
                                (e.message ?: e.javaClass.simpleName) +
                                "\n\nCheck Settings: base URL, API key and model name.",
                            notes = if (partial.isBlank() &&
                                partialThinking.isBlank())
                                activity.notes.toList() else emptyList()
                        )
                    )
                    activity.visible = false
                }
            } finally {
                if (activity.call?.cancelled == true) {
                    browserController.stopLoading()
                }
                browserController.aiBrowsing = false
                onBusy(false)
                activity.call = null
            }
        }
        activity.job = job
    }

    if (showChats && !busy) {
        ChatsHome(
            sessions = sessions,
            currentTitle = chat.firstOrNull { it.role == "user" }?.text,
            currentCount = chat.size,
            search = chatSearch,
            onSearchChange = { chatSearch = it },
            modelLabel = settings.model,
            hostLabel = AiClient.normalizeBase(settings.baseUrl)
                .substringAfter("://").substringBefore("/"),
            onImport = {
                importChatLauncher.launch(
                    arrayOf("text/plain", "text/markdown",
                        "application/json", "*/*"))
            },
            onRefresh = {
                sessions = ChatStore.loadSessions(context)
                snack("Chats refreshed")
            },
            onBrowser = goBrowser,
            onSettings = goSettings,
            onNewSession = { newChatSession() },
            onOpenCurrent = { showChats = false },
            onLoad = { session ->
                ChatStore.archive(context, chat.toList())
                chat.clear()
                chat.addAll(session.messages)
                sessions = ChatStore.loadSessions(context)
                activity.visible = false
                showChats = false
            },
            onDelete = { session ->
                sessions = sessions.filter { it.id != session.id }
                ChatStore.saveSessions(context, sessions)
                snack("Session deleted")
            },
            onRename = { session, title ->
                sessions = sessions.map {
                    if (it.id == session.id) it.copy(title = title) else it
                }
                ChatStore.saveSessions(context, sessions)
            },
            onExport = { session ->
                shareText(context, session.title,
                    ChatStore.exportMarkdown(session.messages))
            }
        )
    } else Column(modifier = Modifier.fillMaxSize().background(Bg).imePadding()) {
        // Conversation header: back to Chats, session actions, model selector
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    sessions = ChatStore.loadSessions(context)
                    showChats = true
                }, enabled = !busy) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Chats", tint = TextMain)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        sessionName.ifBlank {
                            rootName.uppercase()
                        },
                        fontSize = 19.sp, fontWeight = FontWeight.Bold,
                        color = TextMain, maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        when {
                            busy -> "Your agent is working\u2026"
                            tab != null -> "Working on ${tab.name}"
                            else -> "Ask, generate and fix code with your provider"
                        },
                        fontSize = 13.sp, color = Muted, maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape)
                        .background(Surface1)
                        .border(1.dp, CardBorder, CircleShape)
                        .clickable(enabled = !busy) {
                            sessions = ChatStore.loadSessions(context)
                            showHistory = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.History, contentDescription = "Session history",
                        tint = Muted, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(9.dp))
                GradientButton("New session", Icons.Filled.Add,
                    enabled = !busy, compact = true) { newChatSession() }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(50))
                        .background(Teal.copy(alpha = 0.18f))
                        .clickable { goEditor() }
                        .padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Code, contentDescription = null,
                            tint = Teal, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Studio", fontSize = 13.sp,
                            fontWeight = FontWeight.Bold, color = Teal)
                    }
                }
                // Model / provider selector chip (opens Settings)
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(50))
                        .background(Surface1)
                        .border(1.dp,
                            if (settings.model.isBlank()) Amber.copy(alpha = 0.55f)
                            else CardBorder,
                            RoundedCornerShape(50))
                        .clickable { goSettings() }
                        .padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Psychology, contentDescription = null,
                            tint = Violet, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(7.dp))
                        Text(
                            settings.model.ifBlank { "Set up your provider" },
                            fontSize = 13.sp, fontWeight = FontWeight.Medium,
                            color = TextMain, maxLines = 1
                        )
                        val host = AiClient.normalizeBase(settings.baseUrl)
                            .substringAfter("://").substringBefore("/")
                        if (host.isNotBlank()) {
                            Text("  \u2022  $host", fontSize = 12.sp, color = Muted,
                                maxLines = 1)
                        }
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Change model in Settings",
                            tint = Muted, modifier = Modifier.size(17.dp))
                    }
                }
                if (sessions.isNotEmpty()) {
                    PillAction(Icons.Filled.Comment,
                        "${sessions.size} saved session(s)", tint = Sky) {
                        sessions = ChatStore.loadSessions(context)
                        showHistory = true
                    }
                }
                if (tab != null) {
                    PillAction(Icons.Filled.Description, tab.name, tint = Sky) { }
                }
            }
        }
        if (settings.model.isBlank() || settings.baseUrl.isBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Surface1),
                shape = RoundedCornerShape(24.dp),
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
            QuickAction(Icons.Filled.Share, "Export session", chat.isNotEmpty() && !busy) {
                shareText(context, "Aprax Code chat",
                    ChatStore.exportMarkdown(chat.toList()))
            }
            QuickAction(Icons.Filled.Download, "Import session", !busy) {
                importChatLauncher.launch(
                    arrayOf("text/plain", "text/markdown", "application/json", "*/*")
                )
            }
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
                QuickAction(Icons.Filled.Delete, "Clear session", !busy) {
                    chat.clear()
                    activity.visible = false
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (showAgentHome) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                                .padding(top = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(84.dp)
                                    .clip(CircleShape)
                                    .background(AccentBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(40.dp))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "What do you want to build today?",
                                fontFamily = DisplayFont, fontSize = 27.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextMain,
                                textAlign = TextAlign.Center)
                            Text(
                                "Turn an idea into your next project.",
                                fontSize = 14.sp, color = Muted,
                                textAlign = TextAlign.Center)
                            Spacer(Modifier.height(14.dp))
                            listOf(
                                "Explain this project" to
                                    "Explain this project: structure, " +
                                    "purpose and key files.",
                                "Find and fix bugs" to
                                    "Find bugs in this code and return " +
                                    "the complete fixed file in one " +
                                    "fenced code block.",
                                "Write tests for this code" to
                                    "/tests",
                                "/init" to "/init"
                            ).forEach { (label, prompt) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Surface1)
                                        .border(1.dp, CardBorder,
                                            RoundedCornerShape(18.dp))
                                        .clickable { send(prompt) }
                                        .padding(horizontal = 16.dp,
                                            vertical = 15.dp),
                                    verticalAlignment =
                                        Alignment.CenterVertically
                                ) {
                                    Text(label, fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextMain,
                                        modifier = Modifier.weight(1f))
                                    Icon(Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = Teal,
                                        modifier = Modifier.size(20.dp))
                                }
                            }
                            Text(
                                "The agent creates and edits files in " +
                                    "your project automatically. Your " +
                                    "code is sent only to your own provider.",
                                color = Muted, fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                }
                items(chat) { msg ->
                    if (msg.role == "user") {
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End) {
                            Column(
                                modifier = Modifier.fillMaxWidth(0.85f)
                                    .clip(RoundedCornerShape(
                                        topStart = 22.dp, topEnd = 22.dp,
                                        bottomEnd = 6.dp, bottomStart = 22.dp))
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
                            reasoning = msg.reasoning, thinkingMs = msg.thinkingMs,
                            showThinking = showThinking,
                            notes = msg.notes,
                            onOpenNote = onOpenAgentNote,
                            onApply = { applyConfirm = it },
                            onInsert = { code ->
                                if (tab != null) {
                                    val sel = tab.value.selection
                                    val t = tab.value.text
                                    val start = sel.start.coerceIn(0, t.length)
                                    val end = sel.end.coerceIn(start, t.length)
                                    val newText = t.substring(0, start) + code +
                                        t.substring(end)
                                    tab.edit(
                                        TextFieldValue(
                                            newText,
                                            selection = TextRange(start + code.length)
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
                if (busy) {
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (activity.streamText.isNotEmpty() ||
                                activity.thinkingText.isNotEmpty()) {
                                AssistantBubble(
                                    text = activity.streamText,
                                    model = settings.model,
                                    streaming = true, animMs = animMs,
                                    hasTab = tab != null,
                                    reasoning = activity.thinkingText,
                                    thinkingMs = activity.thinkingMs,
                                    showThinking = showThinking,
                                    notes = activity.notes.toList(),
                                    onOpenNote = onOpenAgentNote,
                                    onApply = {}, onInsert = {},
                                    onCopy = { code ->
                                        clipboard.setText(
                                            AnnotatedString(code))
                                        snack("Code copied")
                                    }
                                )
                            } else {
                                Row(
                                    verticalAlignment =
                                        Alignment.CenterVertically,
                                    modifier = Modifier.padding(
                                        start = 43.dp, top = 2.dp)
                                ) {
                                    TypingDots(animMs)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Working\u2026 " +
                                            formatElapsed(activity.elapsedMs),
                                        fontSize = 12.sp, color = Muted)
                                }
                                activity.notes.forEach { note ->
                                    AgentNoteLine(note, onOpenAgentNote)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(2.dp)) }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Surface1)
                .border(1.dp, CardBorder, RoundedCornerShape(28.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // File-context toggle, integrated into the composer
                val contextOn = includeFile && tab != null
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(50))
                        .background(
                            if (contextOn) Teal.copy(alpha = 0.16f) else Surface2
                        )
                        .border(1.dp,
                            if (contextOn) Teal.copy(alpha = 0.5f) else CardBorder,
                            RoundedCornerShape(50))
                        .clickable(enabled = tab != null) {
                            includeFile = !includeFile
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Description, contentDescription = null,
                            tint = if (contextOn) Teal else Muted,
                            modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (tab != null) tab.name else "No file context",
                            fontSize = 12.sp,
                            color = if (contextOn) TextMain else Muted,
                            fontWeight = FontWeight.Medium, maxLines = 1
                        )
                        if (contextOn) {
                            Spacer(Modifier.width(5.dp))
                            Icon(Icons.Filled.Check, contentDescription = "Context on",
                                tint = Teal, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                Text(
                    if (tab == null) "Open a file to give the agent context"
                    else if (contextOn) "File included as context"
                    else "File not included",
                    fontSize = 11.sp, color = Muted, maxLines = 1
                )
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape)
                        .background(Surface2)
                        .border(1.dp, CardBorder, CircleShape)
                        .clickable(enabled = !busy) {
                            if (tab != null) includeFile = !includeFile
                            else importChatLauncher.launch(
                                arrayOf("text/plain", "text/markdown",
                                    "application/json", "*/*"))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Add,
                        contentDescription = "Attach context or import",
                        tint = TextMain, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(6.dp))
                OutlinedTextField(
                    value = input, onValueChange = { input = it },
                    placeholder = {
                        Text("Type a message...", color = Muted)
                    },
                    modifier = Modifier.weight(1f),
                    maxLines = 5,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )
                Spacer(Modifier.width(8.dp))
                if (busy) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape)
                            .background(RedSoft.copy(alpha = 0.16f))
                            .border(1.dp, RedSoft.copy(alpha = 0.55f), CircleShape)
                            .clickable { cancelAi() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = "Cancel request",
                            tint = RedSoft, modifier = Modifier.size(23.dp))
                    }
                } else {
                    val canSend = input.isNotBlank()
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape)
                            .background(
                                if (canSend) AccentBrush
                                else Brush.linearGradient(listOf(Surface2, Surface2))
                            )
                            .clickable(enabled = canSend) { send(input) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = "Send",
                            tint = if (canSend) Color.White else Muted,
                            modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
    }

    if (showNewSession) {
        var projectName by remember { mutableStateOf("") }
        var copyFrom by remember { mutableStateOf<ChatSession?>(null) }
        var showCopyList by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showNewSession = false },
            containerColor = Surface1,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text("New session", fontFamily = DisplayFont,
                    fontSize = 26.sp, fontWeight = FontWeight.Medium,
                    color = Teal)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(50))
                            .background(Teal.copy(alpha = 0.18f))
                            .clickable { onPickProjectFolder() }
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Choose project folder", color = Teal,
                            fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    OutlinedTextField(
                        value = if (rootUri != null)
                            "/storage/emulated/0/Projects/$rootName"
                            else "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Project folder (optional)") },
                        placeholder = { Text("No folder chosen") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(
                        value = projectName,
                        onValueChange = { projectName = it },
                        label = { Text("Project name") },
                        placeholder = { Text(rootName) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp))
                    TextButton(onClick = { showCopyList = !showCopyList }) {
                        Text(
                            copyFrom?.let {
                                "Copying from: ${it.title.take(40)}"
                            } ?: "Copy from another project (optional)",
                            color = Teal, fontWeight = FontWeight.Bold)
                    }
                    if (showCopyList) {
                        if (sessions.isEmpty()) {
                            Text("No saved sessions to copy from.",
                                fontSize = 12.sp, color = Muted)
                        }
                        sessions.take(6).forEach { session ->
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (copyFrom?.id == session.id)
                                            Teal.copy(alpha = 0.14f)
                                        else Surface2)
                                    .clickable {
                                        copyFrom = session
                                        showCopyList = false
                                    }
                                    .padding(horizontal = 12.dp,
                                        vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(session.title, fontSize = 13.sp,
                                    color = TextMain, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f))
                                Text(
                                    formatRelativeTime(session.createdAt),
                                    fontSize = 11.sp, color = Muted)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    startNewSession(
                        projectName.ifBlank { rootName }, copyFrom)
                }) {
                    Text("Start", color = Teal,
                        fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewSession = false }) {
                    Text("Cancel", color = Muted)
                }
            }
        )
    }

    if (showHistory) {
        ChatHistoryDialog(
            sessions = sessions,
            onLoad = { session ->
                ChatStore.archive(context, chat.toList())
                chat.clear()
                chat.addAll(session.messages)
                sessions = ChatStore.loadSessions(context)
                activity.visible = false
                showChats = false
                snack("Loaded \"${session.title}\"")
            },
            onDelete = { session ->
                sessions = sessions.filter { it.id != session.id }
                ChatStore.saveSessions(context, sessions)
            },
            onDismiss = { showHistory = false }
        )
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
                        tab.edit(TextFieldValue(code))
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
    mcpServers: List<McpServer> = emptyList(),
    onMcpServersChange: (List<McpServer>) -> Unit = {},
    providersState: ProvidersState = ProvidersState(),
    onProvidersChange: (ProvidersState) -> Unit = {},
    customCommands: List<CustomCommand> = emptyList(),
    projectCommands: List<CustomCommand> = emptyList(),
    onCommandsChange: (List<CustomCommand>) -> Unit = {},
    rootName: String = "Folder",
    rootUri: Uri? = null,
    onPickProjectFolder: () -> Unit = {},
    goBrowser: () -> Unit = {},
    onKeyPoolChange: (List<ApiKeyEntry>) -> Unit = {},
    appearance: AppearanceSettings,
    onAppearanceChange: (AppearanceSettings) -> Unit,
    editorSettings: EditorSettings = EditorSettings(),
    onEditorSettingsChange: (EditorSettings) -> Unit = {},
    snack: (String) -> Unit, onError: (String) -> Unit
) {
    val scope = rememberAppScope()
    var subPage by remember { mutableStateOf("home") }
    BackHandler(enabled = subPage != "home") { subPage = "home" }
    var baseUrl by remember(settings.baseUrl) { mutableStateOf(settings.baseUrl) }
    var keyPool by remember(settings.apiKeys) {
        mutableStateOf(settings.effectiveKeys())
    }
    var newKeyLabel by remember { mutableStateOf("") }
    var newKeyValue by remember { mutableStateOf("") }
    var showNewKey by remember { mutableStateOf(false) }
    var model by remember(settings.model) { mutableStateOf(settings.model) }
    var fallbackModel by remember(settings.fallbackModel) {
        mutableStateOf(settings.fallbackModel)
    }
    var pickTarget by remember { mutableStateOf("model") }
    var temperature by remember(settings.temperature) {
        mutableStateOf(settings.temperature)
    }
    // MCP server form + per-server test results (tools shown after Test).
    var mcpName by remember { mutableStateOf("") }
    var mcpUrl by remember { mutableStateOf("") }
    var mcpToken by remember { mutableStateOf("") }
    var showMcpToken by remember { mutableStateOf(false) }
    var mcpTools by remember { mutableStateOf<Map<String, List<McpTool>>>(emptyMap()) }
    var mcpStatus by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var mcpWorking by remember { mutableStateOf<Set<String>>(emptySet()) }
    var models by remember { mutableStateOf<List<String>>(emptyList()) }
    var showModels by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var working by remember { mutableStateOf(false) }

    fun current() = AiSettings(
        baseUrl.trim(), keyPool.firstOrNull()?.key ?: "", model.trim(),
        temperature,
        fallbackModel = fallbackModel.trim(),
        apiKeys = keyPool
    )

    /** Pool edits persist immediately (encrypted), like appearance. */
    fun updatePool(pool: List<ApiKeyEntry>) {
        keyPool = pool
        onKeyPoolChange(pool)
    }

    fun testMcpServer(server: McpServer) {
        if (server.id in mcpWorking) return
        mcpWorking = mcpWorking + server.id
        mcpStatus = mcpStatus + (server.id to "Connecting\u2026")
        scope.launch {
            try {
                val tools = withContext(Dispatchers.IO) {
                    McpClient.testAndList(server)
                }
                mcpTools = mcpTools + (server.id to tools)
                mcpStatus = mcpStatus + (server.id to
                    "Connected \u2022 ${tools.size} tool(s) available")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mcpStatus = mcpStatus + (server.id to
                    "Failed: " + (e.message ?: e.javaClass.simpleName))
            } finally {
                mcpWorking = mcpWorking - server.id
            }
        }
    }

    fun fetchModels(testOnly: Boolean) {
        if (working) return
        working = true
        status = if (testOnly) "Testing connection…" else "Fetching models…"
        scope.launch {
            try {
                val (list, usedKey) = withContext(Dispatchers.IO) {
                    AiClient.fetchModelsWithKey(
                        current(),
                        onPoolChanged = { pool ->
                            // Persist cooldowns from the IO thread via
                            // the same callback the UI uses.
                            keyPool = pool
                            onKeyPoolChange(pool)
                        })
                }
                models = list
                val keyNote = usedKey?.let { entry ->
                    val idx = keyPool.indexOfFirst { it.id == entry.id }
                    " with ${entry.displayLabel(if (idx >= 0) idx else 0)}" +
                        " (${entry.masked()})"
                } ?: ""
                status = if (list.isEmpty())
                    "Connected$keyNote, but the provider returned no models. Type the model name manually."
                else "Connected$keyNote. ${list.size} model(s) available."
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
        if (subPage == "home") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Settings", fontSize = 38.sp, fontFamily = DisplayFont,
                    fontWeight = FontWeight.Medium, color = Teal)
                Text("Everything stays on this phone.",
                    fontSize = 13.sp, color = Muted)
            }
            CreamCard {
                SettingsNavRow(Icons.Filled.Psychology, Teal,
                    "AI models & providers",
                    "API keys, providers, auto-switch, reasoning") {
                    subPage = "providers"
                }
                HorizontalDivider(color = CardBorder)
                SettingsNavRow(Icons.Filled.Extension, Violet,
                    "Skills, commands & MCP",
                    "Reusable skills, slash commands, MCP servers") {
                    subPage = "skills"
                }
                HorizontalDivider(color = CardBorder)
                SettingsNavRow(Icons.Filled.Public, Sky,
                    "Browser", "Inbuilt browser next to your code") {
                    goBrowser()
                }
            }
            CreamCard {
                SettingsNavRow(Icons.Filled.Palette, Amber,
                    "Appearance", "Theme, dynamic color") {
                    subPage = "appearance"
                }
                HorizontalDivider(color = CardBorder)
                SettingsNavRow(Icons.Filled.Code, Sky,
                    "Editor", "Font size, wrap, line numbers, autosave") {
                    subPage = "editor"
                }
                HorizontalDivider(color = CardBorder)
                SettingsNavRow(Icons.Filled.Tune, Teal,
                    "Permissions & background",
                    "Thinking display, autosave, auto-switch") {
                    subPage = "permissions"
                }
            }
            CreamCard {
                SettingsNavRow(Icons.Filled.Link, Violet,
                    "Connection & about",
                    "Project folder, storage, version") {
                    subPage = "connection"
                }
            }
        }
        if (subPage == "providers") {
            SubScreenHeader("AI models & providers") { subPage = "home" }
            ProvidersScreen(
                state = providersState, onChange = onProvidersChange,
                snack = snack, onError = onError)
        }
        if (subPage == "skills") {
            SubScreenHeader("Skills, commands & MCP") { subPage = "home" }
            SkillsMcpScreen(
                commands = customCommands,
                projectCommands = projectCommands,
                onCommandsChange = onCommandsChange,
                mcpServers = mcpServers,
                onMcpServersChange = onMcpServersChange,
                snack = snack, onError = onError)
        }
        if (subPage == "permissions") {
            SubScreenHeader("Permissions & background") { subPage = "home" }
            CreamCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Show model thinking",
                            fontWeight = FontWeight.Bold, color = TextMain)
                        Text("Live reasoning panel in chat",
                            fontSize = 12.sp, color = Muted)
                    }
                    RustToggle(checked = appearance.showThinking) {
                        onAppearanceChange(
                            appearance.copy(showThinking = it))
                    }
                }
                HorizontalDivider(color = CardBorder)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Autosave editor",
                            fontWeight = FontWeight.Bold, color = TextMain)
                        Text("Save dirty files after a short pause",
                            fontSize = 12.sp, color = Muted)
                    }
                    RustToggle(checked = editorSettings.autosave) {
                        onEditorSettingsChange(
                            editorSettings.copy(autosave = it))
                    }
                }
                HorizontalDivider(color = CardBorder)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto-switch providers",
                            fontWeight = FontWeight.Bold, color = TextMain)
                        Text("Continue on the next key/provider at limits",
                            fontSize = 12.sp, color = Muted)
                    }
                    RustToggle(checked = providersState.autoSwitch) {
                        onProvidersChange(
                            providersState.copy(autoSwitch = it))
                    }
                }
                Text(
                    "Folder access uses Android's picker — the app has " +
                        "no broad storage permission. AI requests run " +
                        "only when you send a message.",
                    fontSize = 12.sp, color = Muted)
            }
        }
        if (subPage == "appearance") {
            SubScreenHeader("Appearance") { subPage = "home" }
            SectionBarLabel("THEME")
        }
        if (subPage == "appearance") {
        SectionLabel("Appearance")

        // Appearance card: mode, preset themes, custom accent
        Card(
            colors = CardDefaults.cardColors(containerColor = Surface1),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconChip(Icons.Filled.Palette, Teal, size = 38)
                    Spacer(Modifier.width(11.dp))
                    Text("Appearance", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                // Dark / Light / System switcher
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Surface2)
                        .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        Triple("system", "System", Icons.Filled.BrightnessAuto),
                        Triple("dark", "Dark", Icons.Filled.DarkMode),
                        Triple("light", "Light", Icons.Filled.LightMode)
                    ).forEach { (mode, label, icon) ->
                        val selected = appearance.mode == mode
                        Box(
                            modifier = Modifier.weight(1f)
                                .clip(RoundedCornerShape(11.dp))
                                .background(if (selected) AccentBrush
                                    else Brush.linearGradient(
                                        listOf(Color.Transparent, Color.Transparent)))
                                .clickable {
                                    onAppearanceChange(appearance.copy(mode = mode))
                                }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(icon, contentDescription = null,
                                    tint = if (selected) OnAccent else Muted,
                                    modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(label, fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) OnAccent else Muted)
                            }
                        }
                    }
                }

                Text("Theme", fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    color = Muted)
                ThemePresets.chunked(2).forEach { rowPresets ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowPresets.forEach { preset ->
                            val pc = preset.colors(Palette.dark)
                            val selected = migratePresetId(appearance.preset) ==
                                preset.id
                            Column(
                                modifier = Modifier.weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Surface2)
                                    .border(
                                        if (selected) 2.dp else 1.dp,
                                        if (selected) pc.accent else CardBorder,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        onAppearanceChange(appearance.copy(
                                            preset = preset.id, customColor = 0L))
                                    }
                                    .padding(9.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Mini preview: theme bg, surface card, accents.
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(46.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(pc.bg)
                                        .border(1.dp, pc.border,
                                            RoundedCornerShape(10.dp))
                                        .padding(7.dp)
                                ) {
                                    Column(
                                        verticalArrangement =
                                            Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxWidth(0.72f)
                                                .height(9.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(pc.surface2)
                                        )
                                        Row(
                                            horizontalArrangement =
                                                Arrangement.spacedBy(5.dp),
                                            verticalAlignment =
                                                Alignment.CenterVertically
                                        ) {
                                            listOf(pc.accent, pc.accent2,
                                                pc.accent3).forEach { dot ->
                                                Box(
                                                    modifier = Modifier.size(11.dp)
                                                        .background(dot, CircleShape)
                                                )
                                            }
                                            Box(
                                                modifier = Modifier.weight(1f)
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(pc.muted
                                                        .copy(alpha = 0.55f))
                                            )
                                        }
                                    }
                                    if (selected) {
                                        Box(
                                            modifier = Modifier.size(19.dp)
                                                .align(Alignment.TopEnd)
                                                .background(pc.accent, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }
                                Text(preset.name, fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold
                                                 else FontWeight.Medium,
                                    color = TextMain, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (rowPresets.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Psychology, contentDescription = null,
                        tint = Violet, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(9.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Show model thinking", fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, color = TextMain)
                        Text("Live reasoning panel when the model shares it",
                            fontSize = 12.sp, color = Muted)
                    }
                    Switch(
                        checked = appearance.showThinking,
                        onCheckedChange = {
                            onAppearanceChange(appearance.copy(showThinking = it))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Teal,
                            uncheckedThumbColor = Muted,
                            uncheckedTrackColor = Surface2
                        )
                    )
                }

                Text("Custom accent color", fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, color = Muted)
                val swatches = listOf(
                    0xFF2DD4BF, 0xFF38BDF8, 0xFF2563EB, 0xFF8B5CF6,
                    0xFFEC4899, 0xFFF43F5E, 0xFFFB923C, 0xFFF59E0B,
                    0xFF84CC16, 0xFF22C55E, 0xFF14B8A6, 0xFF64748B
                )
                swatches.chunked(6).forEach { rowColors ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowColors.forEach { argb ->
                            val selected = appearance.customColor == argb
                            Box(
                                modifier = Modifier.size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb.toInt()))
                                    .border(
                                        if (selected) 3.dp else 1.dp,
                                        if (selected) TextMain else CardBorder,
                                        CircleShape
                                    )
                                    .clickable {
                                        onAppearanceChange(
                                            appearance.copy(customColor = argb))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) Icon(Icons.Filled.Check,
                                    contentDescription = null, tint = Color.White,
                                    modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Fine-tune with RGB sliders (sets a custom accent).
                val currentAccent = if (appearance.customColor != 0L)
                    Color(appearance.customColor.toInt())
                else (ThemePresets.firstOrNull {
                    it.id == migratePresetId(appearance.preset)
                } ?: ThemePresets[0]).colors(Palette.dark).accent
                fun setChannel(r: Float, g: Float, b: Float) {
                    val c = Color(r, g, b)
                    val argb = (0xFF000000L) or
                        ((c.red * 255).toInt().toLong() shl 16) or
                        ((c.green * 255).toInt().toLong() shl 8) or
                        (c.blue * 255).toInt().toLong()
                    onAppearanceChange(appearance.copy(customColor = argb))
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("R", fontSize = 12.sp, color = Muted,
                            modifier = Modifier.width(16.dp))
                        Slider(value = currentAccent.red,
                            onValueChange = {
                                setChannel(it, currentAccent.green, currentAccent.blue)
                            },
                            valueRange = 0f..1f, modifier = Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("G", fontSize = 12.sp, color = Muted,
                            modifier = Modifier.width(16.dp))
                        Slider(value = currentAccent.green,
                            onValueChange = {
                                setChannel(currentAccent.red, it, currentAccent.blue)
                            },
                            valueRange = 0f..1f, modifier = Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("B", fontSize = 12.sp, color = Muted,
                            modifier = Modifier.width(16.dp))
                        Slider(value = currentAccent.blue,
                            onValueChange = {
                                setChannel(currentAccent.red, currentAccent.green, it)
                            },
                            valueRange = 0f..1f, modifier = Modifier.weight(1f))
                    }
                    if (appearance.customColor != 0L) {
                        TextButton(onClick = {
                            onAppearanceChange(appearance.copy(customColor = 0L))
                        }) { Text("Reset to preset accent") }
                    }
                }
            }
        }

        }
        if (subPage == "editor") {
            SubScreenHeader("Editor") { subPage = "home" }
        SectionLabel("Editor")

        // Editor card
        Card(
            colors = CardDefaults.cardColors(containerColor = Surface1),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconChip(Icons.Filled.Code, Teal, size = 38)
                    Spacer(Modifier.width(11.dp))
                    Text("Editor", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Column {
                    Text(
                        "Font size: ${editorSettings.fontSizeSp.toInt()} sp",
                        fontSize = 14.sp
                    )
                    Slider(
                        value = editorSettings.fontSizeSp,
                        onValueChange = {
                            onEditorSettingsChange(
                                editorSettings.copy(fontSizeSp = it)
                            )
                        },
                        valueRange = 11f..20f, steps = 8
                    )
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("11 sp", fontSize = 11.sp, color = Muted)
                        Text("20 sp", fontSize = 11.sp, color = Muted)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Word wrap", fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, color = TextMain)
                        Text("Wrap long lines instead of scrolling sideways",
                            fontSize = 12.sp, color = Muted)
                    }
                    Switch(
                        checked = editorSettings.wordWrap,
                        onCheckedChange = {
                            onEditorSettingsChange(
                                editorSettings.copy(wordWrap = it)
                            )
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Teal,
                            uncheckedThumbColor = Muted,
                            uncheckedTrackColor = Surface2
                        )
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Line numbers", fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, color = TextMain)
                        Text("Show the number gutter in the editor",
                            fontSize = 12.sp, color = Muted)
                    }
                    Switch(
                        checked = editorSettings.showLineNumbers,
                        onCheckedChange = {
                            onEditorSettingsChange(
                                editorSettings.copy(showLineNumbers = it)
                            )
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Teal,
                            uncheckedThumbColor = Muted,
                            uncheckedTrackColor = Surface2
                        )
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Autosave", fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, color = TextMain)
                        Text("Save the open file after about 2 seconds " +
                            "without edits",
                            fontSize = 12.sp, color = Muted)
                    }
                    Switch(
                        checked = editorSettings.autosave,
                        onCheckedChange = {
                            onEditorSettingsChange(
                                editorSettings.copy(autosave = it)
                            )
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Teal,
                            uncheckedThumbColor = Muted,
                            uncheckedTrackColor = Surface2
                        )
                    )
                }
            }
        }

        }
        if (subPage == "legacy-provider") {
        SectionLabel("Providers & API keys")
        Text(
            "Works with OpenAI, OpenRouter, Groq, Together, DeepSeek, local " +
                "Ollama / LM Studio, or any endpoint that speaks the OpenAI " +
                "chat API. Replies stream in live, step by step.",
            color = Muted, fontSize = 13.sp
        )

        // Provider card
        Card(
            colors = CardDefaults.cardColors(containerColor = Surface1),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconChip(Icons.Filled.Link, Sky, size = 38)
                    Spacer(Modifier.width(11.dp))
                    Text("Provider connection", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Text("Provider presets", fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, color = Muted)
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProviderPresets.forEach { preset ->
                        val selected = baseUrl.trim() == preset.baseUrl
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) Teal.copy(alpha = 0.18f)
                                    else Surface2
                                )
                                .border(1.dp,
                                    if (selected) Teal else CardBorder,
                                    RoundedCornerShape(50))
                                .clickable {
                                    baseUrl = preset.baseUrl
                                    status = "${preset.name}: ${preset.note}. " +
                                        "Add your own API key and model, " +
                                        "then tap Fetch models."
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(preset.name, fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold
                                else FontWeight.Normal,
                                color = if (selected) Teal else TextMain)
                        }
                    }
                }
                OutlinedTextField(
                    value = baseUrl, onValueChange = { baseUrl = it },
                    label = { Text("Base URL") },
                    placeholder = { Text("https://api.openai.com/v1") },
                    supportingText = {
                        Text("With or without /v1 both work. Local example: http://192.168.1.10:11434/v1")
                    },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                AnimatedVisibility(baseUrl.isNotBlank()) {
                    Text("Will call: ${AiClient.normalizeBase(baseUrl)}/chat/completions",
                        fontSize = 12.sp, color = Teal, fontFamily = FontFamily.Monospace)
                }
                HorizontalDivider(color = CardBorder)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = null,
                        tint = Teal, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(9.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("API keys (${keyPool.size})",
                            fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Add several keys for this provider. When one " +
                            "hits its limit, Aprax switches to the next " +
                            "automatically and keeps working.",
                            fontSize = 12.sp, color = Muted)
                    }
                    if (keyPool.any { it.cooldownUntil > 0 || it.flagged }) {
                        TextButton(onClick = {
                            updatePool(keyPool.map {
                                it.copy(cooldownUntil = 0L, flagged = false,
                                    lastError = "")
                            })
                            snack("All keys reset")
                        }) { Text("Reset all") }
                    }
                }
                if (keyPool.isEmpty()) {
                    Text("No API key yet. Add one below (local providers " +
                        "like Ollama usually need none).",
                        fontSize = 13.sp, color = Amber)
                }
                keyPool.forEachIndexed { index, entry ->
                    val now = System.currentTimeMillis()
                    val cooling = entry.cooldownUntil > now
                    val statusText = when {
                        !entry.enabled -> "Disabled"
                        cooling && entry.flagged ->
                            "Needs attention \\u2022 retry in " +
                                formatElapsed(entry.cooldownUntil - now)
                        cooling -> "Cooling down \\u2022 " +
                            formatElapsed(entry.cooldownUntil - now) + " left"
                        else -> "Active"
                    }
                    val statusColor = when {
                        !entry.enabled -> Muted
                        cooling -> Amber
                        else -> Teal
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface2)
                            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.displayLabel(index),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp, color = TextMain,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                                Text(entry.masked(),
                                    fontSize = 12.sp, color = Muted,
                                    fontFamily = FontFamily.Monospace)
                            }
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(50))
                                    .background(statusColor.copy(alpha = 0.14f))
                                    .border(1.dp,
                                        statusColor.copy(alpha = 0.45f),
                                        RoundedCornerShape(50))
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text(statusText, fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor)
                            }
                            Spacer(Modifier.width(6.dp))
                            Switch(
                                checked = entry.enabled,
                                onCheckedChange = { on ->
                                    updatePool(keyPool.map {
                                        if (it.id == entry.id)
                                            it.copy(enabled = on) else it
                                    })
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Teal,
                                    uncheckedThumbColor = Muted,
                                    uncheckedTrackColor = Surface1
                                )
                            )
                        }
                        if (entry.lastError.isNotBlank()) {
                            Text(entry.lastError, fontSize = 11.sp,
                                color = RedSoft, maxLines = 2,
                                overflow = TextOverflow.Ellipsis)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (entry.lastUsedAt > 0)
                                    "Last used " + formatElapsed(
                                        now - entry.lastUsedAt) + " ago"
                                else "Never used yet",
                                fontSize = 11.sp, color = Muted,
                                modifier = Modifier.weight(1f))
                            if (cooling || entry.flagged ||
                                entry.lastError.isNotBlank()) {
                                TextButton(onClick = {
                                    updatePool(keyPool.map {
                                        if (it.id == entry.id) it.copy(
                                            cooldownUntil = 0L,
                                            flagged = false, lastError = "")
                                        else it
                                    })
                                }) {
                                    Icon(Icons.Filled.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Reset", fontSize = 12.sp)
                                }
                            }
                            IconButton(onClick = {
                                updatePool(keyPool.filter { it.id != entry.id })
                                snack("${entry.displayLabel(index)} removed")
                            }) {
                                Icon(Icons.Filled.Delete,
                                    contentDescription =
                                        "Remove ${entry.displayLabel(index)}",
                                    tint = RedSoft,
                                    modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = newKeyLabel, onValueChange = { newKeyLabel = it },
                    label = { Text("Key label (optional)") },
                    placeholder = { Text("e.g. Main, Backup, Work") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newKeyValue,
                        onValueChange = { newKeyValue = it },
                        label = { Text("New API key") },
                        placeholder = { Text("sk-\\u2026") },
                        supportingText = {
                            Text("Stored encrypted on this phone only " +
                                "(Android Keystore), shown masked.")
                        },
                        singleLine = true,
                        visualTransformation = if (showNewKey)
                            VisualTransformation.None
                            else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showNewKey = !showNewKey }) {
                                Icon(
                                    if (showNewKey) Icons.Filled.VisibilityOff
                                    else Icons.Filled.Visibility,
                                    contentDescription =
                                        if (showNewKey) "Hide key" else "Show key"
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    GradientButton("Add key", Icons.Filled.Add,
                        enabled = newKeyValue.isNotBlank(), compact = true) {
                        val entry = ApiKeyEntry(
                            label = newKeyLabel.trim(),
                            key = newKeyValue.trim())
                        updatePool(keyPool + entry)
                        newKeyLabel = ""
                        newKeyValue = ""
                        showNewKey = false
                        snack("Key added (${entry.masked()})")
                    }
                }
            }
        }

        // Model card
        Card(
            colors = CardDefaults.cardColors(containerColor = Surface1),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconChip(Icons.Filled.Tune, Violet, size = 38)
                    Spacer(Modifier.width(11.dp))
                    Text("Model", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = model, onValueChange = { model = it },
                        label = { Text("Model") },
                        placeholder = { Text("gpt-4o-mini") },
                        singleLine = true, modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = { fetchModels(testOnly = false) },
                        enabled = !working, shape = RoundedCornerShape(16.dp)) {
                        Text("Fetch models")
                    }
                }
                if (models.isNotEmpty()) {
                    TextButton(onClick = {
                        pickTarget = "model"; showModels = true
                    }) {
                        Text("Pick from ${models.size} fetched model(s)")
                    }
                }
                OutlinedTextField(
                    value = fallbackModel,
                    onValueChange = { fallbackModel = it },
                    label = { Text("Fallback model (optional)") },
                    placeholder = { Text("e.g. a smaller / cheaper model") },
                    supportingText = {
                        Text("If the main model request fails, Aprax retries " +
                            "once with this model on the same provider and key.")
                    },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                if (models.isNotEmpty()) {
                    TextButton(onClick = {
                        pickTarget = "fallback"; showModels = true
                    }) {
                        Text("Pick fallback from fetched model(s)")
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

        SectionLabel("MCP servers (legacy)")
        Text(
            "Connect remote MCP (Model Context Protocol) servers over " +
                "HTTP. Their tools are offered to your model during chat; " +
                "each tool call shows as a note in chat. " +
                "Local stdio servers are not supported on Android.",
            color = Muted, fontSize = 13.sp
        )
        Card(
            colors = CardDefaults.cardColors(containerColor = Surface1),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconChip(Icons.Filled.Extension, Sky, size = 38)
                    Spacer(Modifier.width(11.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("MCP servers (${mcpServers.size})",
                            fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Only servers you add here are contacted.",
                            fontSize = 12.sp, color = Muted)
                    }
                }
                if (mcpServers.isEmpty()) {
                    Text("No MCP server yet. Add a remote HTTP MCP " +
                        "endpoint below, then tap Test to see its tools.",
                        fontSize = 13.sp, color = Muted)
                }
                mcpServers.forEach { server ->
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface2)
                            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(server.displayName(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp, color = TextMain,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                                Text(server.url, fontSize = 11.sp,
                                    color = Muted, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontFamily = FontFamily.Monospace)
                                if (server.authToken.isNotBlank()) {
                                    Text("Auth token saved (••••)",
                                        fontSize = 11.sp, color = Muted)
                                }
                            }
                            Switch(
                                checked = server.enabled,
                                onCheckedChange = { on ->
                                    onMcpServersChange(mcpServers.map {
                                        if (it.id == server.id)
                                            it.copy(enabled = on) else it
                                    })
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Teal,
                                    uncheckedThumbColor = Muted,
                                    uncheckedTrackColor = Surface1
                                )
                            )
                        }
                        mcpStatus[server.id]?.let { st ->
                            Text(st, fontSize = 12.sp,
                                color = if (st.startsWith("Failed"))
                                    RedSoft else Teal)
                        }
                        mcpTools[server.id]?.let { tools ->
                            if (tools.isEmpty()) {
                                Text("Server connected but exposes no tools.",
                                    fontSize = 12.sp, color = Muted)
                            } else {
                                Column(
                                    verticalArrangement =
                                        Arrangement.spacedBy(5.dp)
                                ) {
                                    tools.take(30).forEach { tool ->
                                        Column {
                                            Text(tool.name, fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextMain,
                                                fontFamily = FontFamily.Monospace)
                                            if (tool.description.isNotBlank()) {
                                                Text(tool.description,
                                                    fontSize = 11.sp,
                                                    color = Muted,
                                                    maxLines = 2,
                                                    overflow =
                                                        TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                    if (tools.size > 30) {
                                        Text("\\u2026and ${tools.size - 30} more",
                                            fontSize = 11.sp, color = Muted)
                                    }
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { testMcpServer(server) },
                                enabled = server.id !in mcpWorking,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                if (server.id in mcpWorking) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(15.dp),
                                        color = Teal, strokeWidth = 2.dp)
                                    Spacer(Modifier.width(7.dp))
                                } else {
                                    Icon(Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                }
                                Text("Test connection", fontSize = 13.sp)
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = {
                                onMcpServersChange(
                                    mcpServers.filter { it.id != server.id })
                                mcpTools = mcpTools - server.id
                                mcpStatus = mcpStatus - server.id
                                snack("${server.displayName()} removed")
                            }) {
                                Icon(Icons.Filled.Delete,
                                    contentDescription =
                                        "Remove ${server.displayName()}",
                                    tint = RedSoft,
                                    modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
                HorizontalDivider(color = CardBorder)
                Text("Add a server", fontSize = 13.sp,
                    fontWeight = FontWeight.Bold, color = Muted)
                OutlinedTextField(
                    value = mcpName, onValueChange = { mcpName = it },
                    label = { Text("Name (optional)") },
                    placeholder = { Text("e.g. Docs search") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                OutlinedTextField(
                    value = mcpUrl, onValueChange = { mcpUrl = it },
                    label = { Text("MCP server URL (HTTP)") },
                    placeholder = { Text("https://example.com/mcp") },
                    supportingText = {
                        Text("Streamable HTTP endpoint. stdio/local " +
                            "servers cannot run on Android.")
                    },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = mcpToken, onValueChange = { mcpToken = it },
                        label = { Text("Auth token (optional)") },
                        placeholder = { Text("Bearer token or Header: value") },
                        supportingText = {
                            Text("Stored encrypted; sent only to this server.")
                        },
                        singleLine = true,
                        visualTransformation = if (showMcpToken)
                            VisualTransformation.None
                            else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = {
                                showMcpToken = !showMcpToken
                            }) {
                                Icon(
                                    if (showMcpToken) Icons.Filled.VisibilityOff
                                    else Icons.Filled.Visibility,
                                    contentDescription =
                                        if (showMcpToken) "Hide token"
                                        else "Show token"
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    GradientButton("Add server", Icons.Filled.Add,
                        enabled = mcpUrl.isNotBlank(), compact = true) {
                        val server = McpServer(
                            name = mcpName.trim(), url = mcpUrl.trim(),
                            authToken = mcpToken.trim())
                        onMcpServersChange(mcpServers + server)
                        mcpName = ""; mcpUrl = ""; mcpToken = ""
                        showMcpToken = false
                        snack("MCP server added \\u2014 tap Test connection")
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

        }
        if (subPage == "connection") {
            SubScreenHeader("Connection & about") { subPage = "home" }
            CreamCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Project folder",
                            fontWeight = FontWeight.Bold, color = TextMain)
                        Text(
                            if (rootUri != null)
                                "/storage/emulated/0/Projects/$rootName"
                            else "No folder chosen yet",
                            fontSize = 12.sp, color = Muted)
                    }
                    PeachButton("Choose") { onPickProjectFolder() }
                }
                HorizontalDivider(color = CardBorder)
                Text(
                    "Storage: settings, keys (encrypted), chats and " +
                        "commands stay in private app storage on this " +
                        "device.",
                    fontSize = 12.sp, color = Muted)
            }
            UpdateFlow(autoCheck = false)
        SectionLabel("About")

        Card(colors = CardDefaults.cardColors(containerColor = Surface1),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconChip(Icons.Filled.AutoAwesome, Teal, size = 42)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Aprax Code 1.9", fontWeight = FontWeight.Bold,
                            fontSize = 16.sp)
                        Text("Agent-first coding on your phone. " +
                            "Bring your own provider.",
                            fontSize = 12.sp, color = Muted)
                    }
                }
                HorizontalDivider(color = CardBorder)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Lock, contentDescription = null,
                        tint = Teal, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(9.dp))
                    Text("Privacy", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Text(
                    "• Your API keys and MCP tokens stay on this device, encrypted.\n" +
                        "• Code is sent only to the provider above, only when you ask the AI.\n" +
                        "• Folder access uses Android's picker — the app has no broad storage permission.",
                    color = Muted, fontSize = 13.sp
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        }
    }

    if (showModels) {
        AlertDialog(
            onDismissRequest = { showModels = false },
            title = {
                Text(
                    if (pickTarget == "fallback") "Choose a fallback model"
                    else "Choose a model"
                )
            },
            text = {
                LazyColumn(modifier = Modifier.fillMaxWidth().height(380.dp)) {
                    items(models) { m ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clickable {
                                    if (pickTarget == "fallback") fallbackModel = m
                                    else model = m
                                    showModels = false
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(m, modifier = Modifier.weight(1f), fontSize = 14.sp)
                            if (m == if (pickTarget == "fallback") fallbackModel
                                else model
                            ) Icon(Icons.Filled.Check, null, tint = Teal)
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
