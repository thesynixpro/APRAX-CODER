package cyou.shanto.apraxcode

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

// Lightweight regex syntax highlighting. Capped by file size so typing in a
// large file never janks on low-end phones; above the cap text stays plain.
const val HIGHLIGHT_MAX_CHARS = 60_000

private val KEYWORDS = setOf(
    "fun", "val", "var", "class", "object", "interface", "import", "package", "return",
    "if", "else", "when", "for", "while", "do", "try", "catch", "finally", "throw",
    "public", "private", "protected", "static", "void", "int", "long", "float", "double",
    "boolean", "char", "new", "this", "super", "extends", "implements", "async", "await",
    "def", "lambda", "None", "True", "False", "null", "true", "false", "const", "let",
    "function", "typeof", "instanceof", "switch", "case", "break", "continue", "default",
    "struct", "enum", "impl", "fn", "mut", "pub", "use", "in", "is", "as", "not", "and",
    "or", "from", "with", "pass", "yield", "echo", "print", "require", "include",
    "SELECT", "FROM", "WHERE", "INSERT", "UPDATE", "DELETE", "CREATE", "TABLE"
)

private val TOKEN_REGEX = Regex(
    """(//[^\n]*|#[^\n]*|/\*[\s\S]*?\*/)|("(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'|`(?:\\.|[^`\\])*`)|\b(\d+(?:\.\d+)?)\b|\b([A-Za-z_][A-Za-z0-9_]*)\b"""
)

class CodeHighlightTransformation(private val enabled: Boolean) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (!enabled || raw.length > HIGHLIGHT_MAX_CHARS) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val keyword = SpanStyle(color = Color(0xFFC792EA))
        val string = SpanStyle(color = Color(0xFF9ECE6A))
        val comment = SpanStyle(color = Color(0xFF5C6773), fontStyle = FontStyle.Italic)
        val number = SpanStyle(color = Color(0xFFFF9E64))
        val type = SpanStyle(color = Color(0xFF7DCFFF))
        val annotated = buildAnnotatedString {
            append(raw)
            for (m in TOKEN_REGEX.findAll(raw)) {
                val style = when {
                    m.groups[1] != null -> comment
                    m.groups[2] != null -> string
                    m.groups[3] != null -> number
                    m.groups[4] != null -> {
                        val word = m.groups[4]!!.value
                        when {
                            word in KEYWORDS -> keyword
                            word.firstOrNull()?.isUpperCase() == true -> type
                            else -> null
                        }
                    }
                    else -> null
                }
                if (style != null) addStyle(style, m.range.first, m.range.last + 1)
            }
        }
        return TransformedText(annotated, OffsetMapping.Identity)
    }
}

/** Static syntax-highlighted code for chat code blocks (always-dark surface). */
fun highlightedCode(code: String): AnnotatedString {
    val base = SpanStyle(color = Color(0xFFE2E8F0))
    if (code.length > HIGHLIGHT_MAX_CHARS) {
        return buildAnnotatedString { pushStyle(base); append(code); pop() }
    }
    val keyword = SpanStyle(color = Color(0xFFC792EA))
    val string = SpanStyle(color = Color(0xFF9ECE6A))
    val comment = SpanStyle(color = Color(0xFF5C6773), fontStyle = FontStyle.Italic)
    val number = SpanStyle(color = Color(0xFFFF9E64))
    val type = SpanStyle(color = Color(0xFF7DCFFF))
    return buildAnnotatedString {
        pushStyle(base); append(code); pop()
        for (m in TOKEN_REGEX.findAll(code)) {
            val style = when {
                m.groups[1] != null -> comment
                m.groups[2] != null -> string
                m.groups[3] != null -> number
                m.groups[4] != null -> {
                    val word = m.groups[4]!!.value
                    when {
                        word in KEYWORDS -> keyword
                        word.firstOrNull()?.isUpperCase() == true -> type
                        else -> null
                    }
                }
                else -> null
            }
            if (style != null) addStyle(style, m.range.first, m.range.last + 1)
        }
    }
}
