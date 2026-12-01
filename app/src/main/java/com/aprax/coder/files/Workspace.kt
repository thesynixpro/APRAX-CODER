package com.aprax.coder.files

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import java.io.IOException

class Workspace(private val context: Context) {
    private var root: DocumentFile? = null
    fun attach(uri: Uri) {
        root = DocumentFile.fromTreeUri(context, uri)
            ?: throw IOException("Cannot open selected workspace")
    }
    fun isReady() = root?.canRead() == true && root?.canWrite() == true
    fun name() = root?.name ?: "No workspace"
    fun list(): List<DocumentFile> = root?.listFiles()?.sortedBy { it.name?.lowercase() } ?: emptyList()
    private fun safe(path: String): List<String> {
        val parts = path.replace('\\', '/').split('/').filter { it.isNotBlank() }
        require(parts.isNotEmpty() && parts.none { it == "." || it == ".." || it.contains(':') }) {
            "Invalid file path"
        }
        return parts
    }
    fun find(path: String): DocumentFile? {
        var current = root ?: return null
        for (part in safe(path)) current = current.findFile(part) ?: return null
        return current
    }
    fun read(path: String): String {
        val file = find(path) ?: throw IOException("File not found: $path")
        require(file.isFile) { "Not a file" }
        return context.contentResolver.openInputStream(file.uri)?.bufferedReader()?.use { it.readText() }
            ?: throw IOException("Unable to read file")
    }
    fun write(path: String, content: String) {
        val parts = safe(path)
        var parent = root ?: throw IOException("Select a workspace first")
        parts.dropLast(1).forEach { part ->
            parent = parent.findFile(part) ?: parent.createDirectory(part)
                ?: throw IOException("Cannot create folder: $part")
        }
        val name = parts.last()
        val file = parent.findFile(name) ?: parent.createFile(mime(name), name)
            ?: throw IOException("Cannot create file: $name")
        context.contentResolver.openOutputStream(file.uri, "wt")?.bufferedWriter()?.use { it.write(content) }
            ?: throw IOException("Unable to write file")
    }
    fun createFolder(path: String) {
        val parts = safe(path)
        var parent = root ?: throw IOException("Select a workspace first")
        parts.forEach { part -> parent = parent.findFile(part) ?: parent.createDirectory(part)
            ?: throw IOException("Cannot create folder") }
    }
    fun delete(path: String) {
        val f = find(path) ?: throw IOException("File not found")
        require(f.uri != root?.uri) { "Cannot delete workspace root" }
        if (!f.delete()) throw IOException("Delete failed")
    }
    fun tree(): List<String> {
        val result = mutableListOf<String>()
        fun walk(dir: DocumentFile, prefix: String, depth: Int) {
            if (depth > 5 || result.size > 500) return
            dir.listFiles().sortedBy { it.name }.forEach { f ->
                val p = if (prefix.isEmpty()) (f.name ?: "") else "$prefix/${f.name}"
                result += p + if (f.isDirectory) "/" else ""
                if (f.isDirectory) walk(f, p, depth + 1)
            }
        }
        root?.let { walk(it, "", 0) }
        return result
    }
    private fun mime(name: String) = when (name.substringAfterLast('.', "").lowercase()) {
        "html", "htm" -> "text/html"; "css" -> "text/css"; "js" -> "text/javascript"
        "json" -> "application/json"; "xml" -> "text/xml"; "png" -> "image/png"
        else -> "text/plain"
    }
}
