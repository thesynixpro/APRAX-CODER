package cyou.shanto.apraxcode

import android.content.ContentResolver
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

/** One compact result line shown in chat after an automatic file action. */
data class AgentNote(
    val label: String,
    val path: String = "",
    val documentId: String = "",
    val uri: String = "",
    val name: String = ""
)

/**
 * Local file tools for the AI agent. Everything is confined to the SAF
 * project folder the user picked; paths are relative, normalized, and
 * can never escape the root. Actions run automatically — no prompts.
 */
class AgentFileTools(
    private val resolver: ContentResolver,
    private val rootUri: Uri?
) {
    val actions = mutableListOf<AgentNote>()
    private var actionCount = 0

    companion object {
        const val MAX_CONTENT_BYTES = 512_000
        const val MAX_ACTIONS = 20
        val TOOL_NAMES = setOf(
            "list_files", "read_file", "create_file", "edit_file",
            "create_folder", "rename_file", "delete_file"
        )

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
            return JSONArray()
                .put(tool(
                    "list_files",
                    "List files and folders in the project folder (or a " +
                        "subfolder). Use before editing when unsure what exists.",
                    JSONObject().put("path", str(
                        "Relative folder path, empty for project root")),
                    emptyList()))
                .put(tool(
                    "read_file",
                    "Read a text file from the project folder.",
                    JSONObject().put("path", str("Relative file path")),
                    listOf("path")))
                .put(tool(
                    "create_file",
                    "Create a file with the given complete content, " +
                        "creating parent folders. Overwrites if it exists. " +
                        "Runs automatically, no confirmation.",
                    JSONObject()
                        .put("path", str("Relative file path"))
                        .put("content", str("Complete file content")),
                    listOf("path", "content")))
                .put(tool(
                    "edit_file",
                    "Edit an existing file: either replace an exact " +
                        "'find' text with 'replace', or pass 'content' " +
                        "as the complete new file content. Runs " +
                        "automatically, no confirmation.",
                    JSONObject()
                        .put("path", str("Relative file path"))
                        .put("find", str("Exact text to find"))
                        .put("replace", str("Replacement text"))
                        .put("content", str("Complete new content")),
                    listOf("path")))
                .put(tool(
                    "create_folder",
                    "Create a folder (and parents) in the project.",
                    JSONObject().put("path", str("Relative folder path")),
                    listOf("path")))
                .put(tool(
                    "rename_file",
                    "Rename or move a file/folder inside the project.",
                    JSONObject()
                        .put("path", str("Current relative path"))
                        .put("new_path", str("New relative path")),
                    listOf("path", "new_path")))
                .put(tool(
                    "delete_file",
                    "Delete a file or folder inside the project. " +
                        "The project root itself can never be deleted.",
                    JSONObject().put("path", str("Relative path")),
                    listOf("path")))
        }
    }

    private fun root(): Uri = rootUri ?: throw IllegalStateException(
        "No project folder is selected. Ask the user to pick a project " +
            "folder first (Projects tab), then retry.")

    /** Normalize a relative path; rejects absolute and escaping paths. */
    private fun segments(path: String): List<String> {
        val clean = path.trim().replace('\\', '/')
        if (clean.startsWith("/") || clean.contains("://")) {
            throw IllegalArgumentException(
                "Path must be relative to the project folder: $path")
        }
        val out = mutableListOf<String>()
        for (part in clean.split('/')) {
            when {
                part.isEmpty() || part == "." -> Unit
                part == ".." -> {
                    if (out.isEmpty()) throw IllegalArgumentException(
                        "Path escapes the project folder: $path")
                    out.removeAt(out.lastIndex)
                }
                else -> out += part
            }
        }
        return out
    }

    private fun children(parentDocId: String): List<DocNode> =
        SafRepo.listChildren(resolver, root(), parentDocId)

    private fun child(parentDocId: String, name: String): DocNode? {
        val kids = children(parentDocId)
        return kids.firstOrNull { it.name == name }
            ?: kids.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }

    /** Resolve segments to a node, or null if any part is missing. */
    private fun resolve(segs: List<String>): DocNode? {
        var parentId = SafRepo.rootDocumentId(root())
        var node: DocNode? = null
        for (seg in segs) {
            node = child(parentId, seg) ?: return null
            parentId = node.documentId
        }
        return node
    }

    /** Ensure parent folders for [segs] exist; returns parent document id. */
    private fun ensureParents(segs: List<String>): String {
        var parentId = SafRepo.rootDocumentId(root())
        for (seg in segs.dropLast(1)) {
            val existing = child(parentId, seg)
            parentId = when {
                existing == null -> {
                    val uri = SafRepo.create(
                        resolver, root(), parentId, seg, isDirectory = true)
                        ?: throw IllegalStateException(
                            "Could not create folder $seg")
                    // Re-list to learn the new document id.
                    child(parentId, seg)?.documentId
                        ?: throw IllegalStateException(
                            "Created folder $seg but could not open it")
                }
                existing.isDirectory -> existing.documentId
                else -> throw IllegalStateException(
                    "$seg exists and is a file, not a folder")
            }
        }
        return parentId
    }

    private fun checkBudget(content: String) {
        if (content.toByteArray(Charsets.UTF_8).size > MAX_CONTENT_BYTES) {
            throw IllegalArgumentException(
                "Content is larger than 512 KB and was not written. " +
                    "Split it into smaller files.")
        }
        if (++actionCount > MAX_ACTIONS) {
            throw IllegalStateException(
                "File action limit ($MAX_ACTIONS) reached for this reply.")
        }
    }

    private fun note(label: String, path: String, node: DocNode?) {
        actions += AgentNote(
            label = label, path = path,
            documentId = node?.documentId ?: "",
            uri = node?.uri?.toString() ?: "",
            name = node?.name ?: path.substringAfterLast('/'))
    }

    /** Execute one tool call; returns text for the model. Never throws
     *  for expected failures — errors are returned so the model retries. */
    fun execute(name: String, args: JSONObject): String {
        return try {
            when (name) {
                "list_files" -> listFiles(args.optString("path", ""))
                "read_file" -> readFile(args.optString("path", ""))
                "create_file" -> writeFile(
                    args.optString("path", ""),
                    args.optString("content", ""), mustExist = false)
                "edit_file" -> editFile(args)
                "create_folder" -> createFolder(args.optString("path", ""))
                "rename_file" -> renameFile(
                    args.optString("path", ""),
                    args.optString("new_path", ""))
                "delete_file" -> deleteFile(args.optString("path", ""))
                else -> "Error: unknown file tool $name"
            }
        } catch (e: Exception) {
            "Error: ${e.message ?: e.javaClass.simpleName}"
        }
    }

    private fun listFiles(path: String): String {
        val segs = segments(path)
        val parentId = if (segs.isEmpty()) SafRepo.rootDocumentId(root())
        else {
            val node = resolve(segs)
                ?: return "Error: folder not found: $path"
            if (!node.isDirectory) return "Error: $path is a file, not a folder"
            node.documentId
        }
        val kids = children(parentId)
        if (kids.isEmpty()) return "(empty folder)"
        return kids.joinToString("\n") { node ->
            if (node.isDirectory) "${node.name}/"
            else "${node.name} (${SafRepo.formatSize(node.size)})"
        }.take(8000)
    }

    private fun readFile(path: String): String {
        val segs = segments(path)
        if (segs.isEmpty()) return "Error: path is required"
        val node = resolve(segs) ?: return "Error: file not found: $path"
        if (node.isDirectory) return "Error: $path is a folder; use list_files"
        return SafRepo.readText(resolver, node).take(60_000)
    }

    fun writeFile(path: String, content: String, mustExist: Boolean): String {
        val segs = segments(path)
        if (segs.isEmpty()) return "Error: path is required"
        checkBudget(content)
        val existing = resolve(segs)
        if (existing != null && existing.isDirectory) {
            return "Error: $path is a folder"
        }
        if (mustExist && existing == null) {
            return "Error: file not found: $path (use create_file)"
        }
        val node: DocNode = if (existing != null) {
            SafRepo.writeText(resolver, existing.uri, content)
            existing
        } else {
            val parentId = ensureParents(segs)
            val uri = SafRepo.create(
                resolver, root(), parentId, segs.last(), isDirectory = false)
                ?: return "Error: could not create $path"
            SafRepo.writeText(resolver, uri, content)
            child(parentId, segs.last())
                ?: DocNode("", segs.last(), SafRepo.mimeForName(segs.last()),
                    content.length.toLong(), uri)
        }
        val rel = segs.joinToString("/")
        note(
            if (existing != null) "Edited $rel" else "Created $rel",
            rel, node)
        return "OK: ${if (existing != null) "updated" else "created"} $rel " +
            "(${content.length} chars)"
    }

    private fun editFile(args: JSONObject): String {
        val path = args.optString("path", "")
        val segs = segments(path)
        if (segs.isEmpty()) return "Error: path is required"
        if (args.has("content") && !args.isNull("content")) {
            return writeFile(path, args.optString("content", ""),
                mustExist = true)
        }
        val find = args.optString("find", "")
        if (find.isEmpty()) {
            return "Error: edit_file needs 'find'+'replace' or 'content'"
        }
        val node = resolve(segs) ?: return "Error: file not found: $path"
        if (node.isDirectory) return "Error: $path is a folder"
        val current = SafRepo.readText(resolver, node)
        val count = current.split(find).size - 1
        if (count == 0) {
            return "Error: the 'find' text was not found in $path. " +
                "Read the file and retry with exact text."
        }
        val updated = current.replaceFirst(find, args.optString("replace", ""))
        checkBudget(updated)
        SafRepo.writeText(resolver, node.uri, updated)
        val rel = segs.joinToString("/")
        note("Edited $rel", rel, node)
        return "OK: edited $rel (replaced 1 of $count match(es))"
    }

    private fun createFolder(path: String): String {
        val segs = segments(path)
        if (segs.isEmpty()) return "Error: path is required"
        checkBudget("")
        val existing = resolve(segs)
        if (existing != null) {
            return if (existing.isDirectory) "OK: folder already exists: $path"
            else "Error: $path exists and is a file"
        }
        val parentId = ensureParents(segs + "x")
        val node = child(parentId, segs.last())
        val rel = segs.joinToString("/")
        note("Created folder $rel", rel, node)
        return "OK: created folder $rel"
    }

    private fun renameFile(path: String, newPath: String): String {
        val segs = segments(path)
        val newSegs = segments(newPath)
        if (segs.isEmpty() || newSegs.isEmpty()) {
            return "Error: path and new_path are required"
        }
        checkBudget("")
        val node = resolve(segs) ?: return "Error: not found: $path"
        if (resolve(newSegs) != null) {
            return "Error: destination already exists: $newPath"
        }
        // Same-folder rename via SAF; cross-folder = copy + delete (files).
        return if (segs.dropLast(1) == newSegs.dropLast(1)) {
            val uri = SafRepo.rename(resolver, node, newSegs.last())
                ?: return "Error: rename failed for $path"
            val rel = newSegs.joinToString("/")
            note("Renamed ${segs.joinToString("/")} to $rel", rel,
                node.copy(name = newSegs.last(), uri = uri))
            "OK: renamed to $rel"
        } else {
            if (node.isDirectory) {
                return "Error: moving folders between directories is " +
                    "not supported; create the folder and move files."
            }
            val content = SafRepo.readText(resolver, node)
            val written = writeFile(newPath, content, mustExist = false)
            if (written.startsWith("Error")) return written
            SafRepo.delete(resolver, node)
            "OK: moved ${segs.joinToString("/")} to " +
                newSegs.joinToString("/")
        }
    }

    private fun deleteFile(path: String): String {
        val segs = segments(path)
        if (segs.isEmpty()) {
            return "Error: the project root can never be deleted"
        }
        checkBudget("")
        val node = resolve(segs) ?: return "Error: not found: $path"
        val rel = segs.joinToString("/")
        return if (SafRepo.delete(resolver, node)) {
            note("Deleted $rel", rel, null)
            "OK: deleted $rel"
        } else "Error: could not delete $rel"
    }
}

// ------------------------------------------------- fallback action blocks

data class ParsedFileAction(
    val path: String,
    val content: String?,
    val edits: List<Pair<String, String>>
)

/**
 * Fallback protocol for models without tool calling:
 * ```aprax-file path="src/app.js"  ...complete content... ```
 * ```aprax-edit path="index.html"
 * <<<<<<< FIND
 * old text
 * =======
 * new text
 * >>>>>>> REPLACE
 * ```
 * Returns the display text with blocks removed, plus parsed actions.
 */
fun parseApraxBlocks(text: String): Pair<String, List<ParsedFileAction>> {
    val actions = mutableListOf<ParsedFileAction>()
    val blockRegex = Regex(
        """```aprax-(file|edit)\s+path="([^"]+)"[^\n]*\n(.*?)```""",
        RegexOption.DOT_MATCHES_ALL)
    val cleaned = blockRegex.replace(text) { match ->
        val kind = match.groupValues[1]
        val path = match.groupValues[2].trim()
        val body = match.groupValues[3].removeSuffix("\n")
        if (kind == "file") {
            actions += ParsedFileAction(path, body, emptyList())
        } else {
            val edits = mutableListOf<Pair<String, String>>()
            val editRegex = Regex(
                """<<<<<<< FIND\n(.*?)\n=======\n(.*?)\n>>>>>>> REPLACE""",
                RegexOption.DOT_MATCHES_ALL)
            editRegex.findAll(body).forEach { e ->
                edits += e.groupValues[1] to e.groupValues[2]
            }
            if (edits.isNotEmpty()) {
                actions += ParsedFileAction(path, null, edits)
            }
        }
        ""
    }
    return cleaned.trim() to actions
}

/** Execute parsed fallback actions; returns result notes for chat. */
fun executeApraxBlocks(
    tools: AgentFileTools, actions: List<ParsedFileAction>
): List<AgentNote> {
    val start = tools.actions.size
    for (action in actions.take(AgentFileTools.MAX_ACTIONS)) {
        if (action.content != null) {
            val result = tools.writeFile(
                action.path, action.content, mustExist = false)
            if (result.startsWith("Error")) {
                tools.actions += AgentNote(
                    "Could not write ${action.path}: " +
                        result.removePrefix("Error: "), action.path)
            }
        } else {
            for ((find, replace) in action.edits) {
                val result = tools.execute(
                    "edit_file",
                    JSONObject().put("path", action.path)
                        .put("find", find).put("replace", replace))
                if (result.startsWith("Error")) {
                    tools.actions += AgentNote(
                        "Could not edit ${action.path}: " +
                            result.removePrefix("Error: "), action.path)
                }
            }
        }
    }
    return tools.actions.drop(start)
}

const val AGENT_SYSTEM_PROMPT =
    "You are an autonomous coding agent inside the user's project folder " +
    "on their phone. You can create and edit files DIRECTLY and " +
    "automatically — never ask the user to copy code or confirm changes. " +
    "When the user asks you to build, create, fix or change something, " +
    "use the file tools (list_files, read_file, create_file, edit_file, " +
    "create_folder) to do it in the project folder. Read existing files " +
    "before editing when unsure. Write complete file contents, not " +
    "snippets or placeholders. If file tools are unavailable, emit " +
    "action blocks instead: ```aprax-file path=\"relative/path.ext\" " +
    "followed by the complete content and a closing fence to create or " +
    "overwrite a file; or ```aprax-edit path=\"relative/path.ext\" with " +
    "<<<<<<< FIND / ======= / >>>>>>> REPLACE sections to edit. " +
    "Paths are relative to the project folder. After acting, briefly " +
    "summarize what you created or changed. Be concise and practical."
