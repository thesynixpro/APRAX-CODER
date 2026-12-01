package com.aprax.coder.agent

import com.aprax.coder.files.Workspace

/** Local, bounded tool surface. Destructive operations are intentionally not exposed to the model. */
class AgentTools(private val workspace: Workspace) {
    fun listFiles() = workspace.tree().joinToString("\n").ifBlank { "(empty workspace)" }
    fun readFile(path: String) = workspace.read(path)
    fun writeFile(path: String, content: String) = workspace.write(path, content)
    fun searchFiles(query: String): String = workspace.tree()
        .filter { !it.endsWith("/") && it.contains(query, ignoreCase = true) }
        .take(100).joinToString("\n")
}
