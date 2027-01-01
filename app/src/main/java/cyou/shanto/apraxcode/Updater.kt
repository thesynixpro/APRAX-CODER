package cyou.shanto.apraxcode

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

// ------------------------------------------------------------ In-app updater
// Checks the latest GitHub Release of thesynixpro/APRAX-CODER, downloads
// ApraxCode.apk and hands it to the Android installer. Because CI now signs
// every build with the same keystore (see app/build.gradle.kts), the new APK
// installs over the old one in place — no uninstall, data preserved.
// Release tags are v1.0.<github run number> and CI versionCode is
// 1000 + run number, so "newer" is a plain versionCode comparison.

data class UpdateInfo(
    val tag: String,
    val runNumber: Int,
    val latestCode: Long,
    val name: String,
    val notes: String,
    val apkUrl: String,
    val apkSize: Long,
    val publishedAt: String
)

object AppUpdater {
    private const val API_URL =
        "https://api.github.com/repos/thesynixpro/APRAX-CODER/releases/latest"
    private const val PREFS = "aprax_settings"
    private const val KEY_LAST_CHECK = "update_last_check_ms"
    private const val KEY_AUTO = "update_auto_check"
    private const val KEY_DISMISSED = "update_dismissed_tag"
    private const val DAY_MS = 24L * 60 * 60 * 1000

    fun currentVersion(context: Context): Pair<String, Long> {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            val code = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode
            else @Suppress("DEPRECATION") info.versionCode.toLong()
            (info.versionName ?: "?") to code
        } catch (e: Exception) {
            "?" to 0L
        }
    }

    fun autoCheckEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO, true)

    fun setAutoCheck(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_AUTO, enabled).apply()
    }

    /** True when the daily auto-check is due (and records the check). */
    fun autoCheckDue(context: Context): Boolean {
        if (!autoCheckEnabled(context)) return false
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val last = prefs.getLong(KEY_LAST_CHECK, 0L)
        val now = System.currentTimeMillis()
        if (now - last < DAY_MS) return false
        prefs.edit().putLong(KEY_LAST_CHECK, now).apply()
        return true
    }

    fun dismissedTag(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DISMISSED, "") ?: ""

    fun dismiss(context: Context, tag: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_DISMISSED, tag).apply()
    }

    /** Blocking network call — run on Dispatchers.IO. */
    fun fetchLatest(): UpdateInfo {
        val conn = (URL(API_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "ApraxCode-Updater")
        }
        try {
            val code = conn.responseCode
            if (code != 200) throw Exception(
                "GitHub returned HTTP $code while checking for updates.")
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name")
            val run = Regex("""v1\.0\.(\d+)""").find(tag)
                ?.groupValues?.get(1)?.toIntOrNull()
                ?: Regex("""(\d+)\s*$""").find(tag)
                    ?.groupValues?.get(1)?.toIntOrNull()
                ?: throw Exception("Could not read the latest version ($tag).")
            val assets = json.optJSONArray("assets")
            var apkUrl = ""
            var apkSize = 0L
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val a = assets.optJSONObject(i) ?: continue
                    if (a.optString("name").equals("ApraxCode.apk", true)) {
                        apkUrl = a.optString("browser_download_url")
                        apkSize = a.optLong("size")
                        break
                    }
                }
            }
            if (apkUrl.isBlank()) throw Exception(
                "The latest release has no ApraxCode.apk attached yet.")
            return UpdateInfo(
                tag = tag,
                runNumber = run,
                latestCode = 1000L + run,
                name = json.optString("name").ifBlank { "Aprax Code $tag" },
                notes = json.optString("body").trim(),
                apkUrl = apkUrl,
                apkSize = apkSize,
                publishedAt = json.optString("published_at")
            )
        } finally {
            conn.disconnect()
        }
    }

    fun isNewer(context: Context, info: UpdateInfo): Boolean =
        info.latestCode > currentVersion(context).second

    /** Blocking download with progress 0f..1f (-1f when size unknown). */
    fun download(
        context: Context, info: UpdateInfo,
        onProgress: (Float) -> Unit
    ): File {
        val dir = File(
            context.getExternalFilesDir(null) ?: context.cacheDir, "updates")
        if (!dir.exists()) dir.mkdirs()
        // Clean older downloads so they don't pile up.
        dir.listFiles()?.forEach { if (it.name.endsWith(".apk")) it.delete() }
        val out = File(dir, "ApraxCode-${info.tag}.apk")
        val tmp = File(dir, out.name + ".part")
        var conn = (URL(info.apkUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 120_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "ApraxCode-Updater")
        }
        try {
            var redirects = 0
            while (conn.responseCode in 301..308 && redirects < 5) {
                val next = conn.getHeaderField("Location")
                    ?: throw Exception("Download redirect had no target.")
                conn.disconnect()
                conn = (URL(next).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 20_000
                    readTimeout = 120_000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "ApraxCode-Updater")
                }
                redirects++
            }
            if (conn.responseCode != 200) throw Exception(
                "Download failed (HTTP ${conn.responseCode}).")
            val total = if (info.apkSize > 0) info.apkSize
            else conn.contentLengthLong
            var done = 0L
            conn.inputStream.use { input ->
                tmp.outputStream().use { output ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        output.write(buf, 0, n)
                        done += n
                        onProgress(
                            if (total > 0) done.toFloat() / total else -1f)
                    }
                }
            }
            if (total > 0 && done < total) throw Exception(
                "Download was incomplete. Check your connection and retry.")
            if (!tmp.renameTo(out)) {
                tmp.copyTo(out, overwrite = true)
                tmp.delete()
            }
            return out
        } catch (e: Exception) {
            tmp.delete()
            throw e
        } finally {
            conn.disconnect()
        }
    }

    fun canInstall(context: Context): Boolean =
        Build.VERSION.SDK_INT < 26 ||
            context.packageManager.canRequestPackageInstalls()

    fun openUnknownSourcesSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            try {
                context.startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + context.packageName)
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (e: Exception) { /* fall through to app settings */ }
        }
        context.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + context.packageName)
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    /** Launches the system installer; the APK installs over the old app. */
    fun install(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(
            context, context.packageName + ".fileprovider", apk)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

private fun formatSize(bytes: Long): String = when {
    bytes <= 0 -> ""
    bytes >= 1024 * 1024 -> "%.1f MB".format(bytes / 1048576.0)
    else -> "${bytes / 1024} KB"
}

/**
 * Shared update flow UI: check → available card → download with progress →
 * install (with unknown-sources permission step on Android 8+).
 * Used full-size in Settings and as a compact banner on Chats home.
 */
@Composable
fun UpdateFlow(
    autoCheck: Boolean,
    compact: Boolean = false,
    onDismissBanner: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberAppScope()
    val (curName, curCode) = remember { AppUpdater.currentVersion(context) }
    var checking by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf<UpdateInfo?>(null) }
    var checked by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(-1f) }
    var downloaded by remember { mutableStateOf<File?>(null) }
    var needsPermission by remember { mutableStateOf(false) }
    var hidden by remember { mutableStateOf(false) }

    fun check(manual: Boolean) {
        if (checking) return
        checking = true
        error = null
        scope.launch {
            try {
                val latest = withContext(Dispatchers.IO) {
                    AppUpdater.fetchLatest()
                }
                info = latest
                checked = true
                if (!manual && AppUpdater.isNewer(context, latest) &&
                    AppUpdater.dismissedTag(context) == latest.tag
                ) hidden = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (manual) error = e.message ?: "Update check failed."
                checked = true
            } finally {
                checking = false
            }
        }
    }

    fun downloadAndInstall() {
        val latest = info ?: return
        if (downloading) return
        error = null
        val existing = downloaded
        if (existing != null && existing.exists()) {
            if (AppUpdater.canInstall(context)) {
                AppUpdater.install(context, existing)
            } else needsPermission = true
            return
        }
        downloading = true
        progress = -1f
        scope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    AppUpdater.download(context, latest) { p ->
                        progress = p
                    }
                }
                downloaded = file
                if (AppUpdater.canInstall(context)) {
                    AppUpdater.install(context, file)
                } else needsPermission = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.message ?: "Download failed."
            } finally {
                downloading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        if (autoCheck && AppUpdater.autoCheckDue(context)) check(manual = false)
    }

    val latest = info
    val updateAvailable = latest != null && AppUpdater.isNewer(context, latest)

    if (compact && (hidden || !updateAvailable)) return

    Column(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Surface1)
            .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconChip(Icons.Filled.SystemUpdate, Teal, size = 42)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (updateAvailable) "Update available"
                    else "App updates",
                    fontWeight = FontWeight.Bold, fontSize = 16.sp,
                    color = TextMain)
                Text(
                    "Installed: $curName (build $curCode)" +
                        if (latest != null)
                            " • Latest: ${latest.tag} (build ${latest.latestCode})"
                        else "",
                    fontSize = 12.sp, color = Muted)
            }
            if (compact && onDismissBanner != null && latest != null) {
                IconButton(onClick = {
                    AppUpdater.dismiss(context, latest.tag)
                    hidden = true
                    onDismissBanner()
                }) {
                    Icon(Icons.Filled.Close,
                        contentDescription = "Dismiss update",
                        tint = Muted)
                }
            }
        }

        when {
            checking -> Text("Checking GitHub for the latest release…",
                fontSize = 13.sp, color = Muted)
            updateAvailable && latest != null -> {
                Text(
                    "${latest.name} is ready" +
                        formatSize(latest.apkSize).let {
                            if (it.isBlank()) "" else " • $it"
                        } +
                        ". It installs over this version — no uninstall, " +
                        "your settings, keys and chats stay.",
                    fontSize = 13.sp, color = Muted)
                if (!compact && latest.notes.isNotBlank()) {
                    Text(
                        latest.notes.take(600),
                        fontSize = 12.sp, color = Muted, maxLines = 8)
                }
            }
            checked && latest != null -> Text(
                "You are on the latest version.",
                fontSize = 13.sp, color = Muted)
            !compact -> Text(
                "Update straight from the latest GitHub release, " +
                    "over the installed app.",
                fontSize = 13.sp, color = Muted)
        }

        if (downloading) {
            if (progress >= 0f) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = Teal)
                Text("Downloading… ${(progress * 100).toInt()}%",
                    fontSize = 12.sp, color = Muted)
            } else {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = Teal)
                Text("Downloading…", fontSize = 12.sp, color = Muted)
            }
        }

        if (needsPermission) {
            Text(
                "Android needs your permission to let Aprax Code install " +
                    "updates. Allow \"Install unknown apps\" for Aprax " +
                    "Code, come back, then tap Install again.",
                fontSize = 13.sp, color = Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PeachButton("Open permission settings",
                    modifier = Modifier.weight(1f)) {
                    AppUpdater.openUnknownSourcesSettings(context)
                }
                PeachButton("Install", modifier = Modifier.weight(1f)) {
                    needsPermission = false
                    downloadAndInstall()
                }
            }
        } else if (updateAvailable) {
            GradientButton(
                if (downloaded != null) "Install update"
                else "Download & install",
                Icons.Filled.Download,
                modifier = Modifier.fillMaxWidth()
            ) { if (!downloading) downloadAndInstall() }
        }

        if (error != null) {
            Text(error ?: "", fontSize = 13.sp, color = RedSoft)
            TextButton(onClick = {
                error = null
                if (updateAvailable) downloadAndInstall() else check(true)
            }) { Text("Retry", color = Teal) }
        } else if (!compact && !downloading) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { check(manual = true) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null,
                    tint = Teal, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(9.dp))
                Text("Check for updates", fontWeight = FontWeight.Bold,
                    fontSize = 14.sp, color = TextMain)
            }
            var auto by remember {
                mutableStateOf(AppUpdater.autoCheckEnabled(context))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Check automatically",
                        fontWeight = FontWeight.Bold, color = TextMain,
                        fontSize = 14.sp)
                    Text("Once a day, on the Chats screen",
                        fontSize = 12.sp, color = Muted)
                }
                RustToggle(checked = auto) {
                    auto = it
                    AppUpdater.setAutoCheck(context, it)
                }
            }
        }
    }
}
