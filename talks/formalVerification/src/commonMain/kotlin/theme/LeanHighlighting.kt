package theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import dev.bnorm.storyboard.text.highlight.CodeStyle

val PROOF_IMPL_STYLE = SpanStyle(
    color = Color(0xFFE8EAED),
    background = Color(0x33FFFFFF),
    fontStyle = FontStyle.Italic,
    fontWeight = FontWeight.Medium,
)

private val LEAN_KEYWORDS = setOf(
    "theorem", "lemma", "def", "abbrev", "structure", "inductive", "class", "instance", "deriving",
    "prefix", "infix", "infixl", "infixr", "notation",
    "termination_by", "decreasing_by",
    "by", "have", "show", "obtain", "rcases", "cases", "induction", "with", "at",
    "match", "if", "then", "else", "fun", "let", "mut", "in", "do", "for", "return", "where",
    "namespace", "section", "end", "open", "import", "variable", "universe",
    "private", "protected", "noncomputable", "partial", "opaque", "axiom", "sorry", "unsafe",
)

private val LEAN_TACTICS = setOf(
    "exact", "exact_mod_cast", "apply", "intro", "intros", "rintro", "rw", "simp", "simpa", "simp_all",
    "omega", "grind", "decide", "native_decide", "contradiction", "rfl", "constructor", "refine", "calc",
    "ring", "linarith", "nlinarith", "norm_num", "field_simp", "zify", "set", "fun_induction",
)

private val LEAN_TYPES = setOf(
    "Nat", "Int", "Int32", "Int64", "UInt32", "UInt64", "BitVec", "Float", "Bool", "String",
    "List", "Array", "Option", "Prop", "Type", "Sort", "True", "False", "Unit", "BEq",
    "Real", "Rat", "Even", "Irrational", "Membership", "Sqrt", "ℕ", "ℤ", "ℚ", "ℝ",
)

fun String.highlightLean(codeStyle: CodeStyle): AnnotatedString {
    val source = this
    val n = source.length
    return buildAnnotatedString {
        var i = 0
        var expectDeclName = false

        while (i < n) {
            val ch = source[i]

            // Line comment: -- ...
            if (ch == '-' && i + 1 < n && source[i + 1] == '-') {
                val end = source.indexOf('\n', i).let { if (it == -1) n else it }
                withStyle(codeStyle.comment) { append(source.substring(i, end)) }
                i = end
                continue
            }

            // Block comment: /- ... -/
            if (ch == '/' && i + 1 < n && source[i + 1] == '-') {
                val end = source.indexOf("-/", i + 2).let { if (it == -1) n else it + 2 }
                withStyle(codeStyle.comment) { append(source.substring(i, end)) }
                i = end
                continue
            }

            // String literal
            if (ch == '"') {
                var end = i + 1
                while (end < n) {
                    if (source[end] == '\\' && end + 1 < n) {
                        end += 2
                    } else if (source[end] == '"') {
                        end++
                        break
                    } else {
                        end++
                    }
                }
                withStyle(codeStyle.string) { append(source.substring(i, end)) }
                i = end
                continue
            }

            // Attribute: @[...]
            if (ch == '@' && i + 1 < n && source[i + 1] == '[') {
                val end = source.indexOf(']', i + 2).let { if (it == -1) n else it + 1 }
                withStyle(codeStyle.annotation) { append(source.substring(i, end)) }
                i = end
                continue
            }

            // Command directive: #eval, #print, #check
            if (ch == '#' && i + 1 < n && source[i + 1].isLetter()) {
                var end = i + 1
                while (end < n && (source[end].isLetterOrDigit() || source[end] == '_')) end++
                withStyle(codeStyle.keyword) { append(source.substring(i, end)) }
                i = end
                continue
            }

            // Number literal
            if (ch.isDigit()) {
                var end = i + 1
                while (end < n && (source[end].isDigit() || source[end] == '_')) end++
                withStyle(codeStyle.number) { append(source.substring(i, end)) }
                i = end
                expectDeclName = false
                continue
            }

            // Identifier / keyword / tactic / type
            if (ch.isLetter() || ch == '_') {
                var end = i + 1
                while (end < n && (source[end].isLetterOrDigit() || source[end] == '_' || source[end] == '\'')) {
                    end++
                }
                val word = source.substring(i, end)
                val style = when {
                    expectDeclName -> {
                        expectDeclName = false
                        codeStyle.functionDeclaration
                    }
                    word == "Impl" -> PROOF_IMPL_STYLE
                    word in LEAN_KEYWORDS -> {
                        if (word == "theorem" || word == "lemma" || word == "def" || word == "abbrev") {
                            expectDeclName = true
                        }
                        codeStyle.keyword
                    }
                    word in LEAN_TACTICS -> codeStyle.extensionFunctionCall
                    word in LEAN_TYPES -> codeStyle.typeParameters
                    else -> codeStyle.simple
                }
                withStyle(style) {
                    append(word)
                }
                i = end
                continue
            }

            // Whitespace
            if (ch.isWhitespace()) {
                append(ch)
                i++
                continue
            }

            // Punctuation / symbols
            withStyle(codeStyle.simple) { append(ch) }
            i++
        }
    }
}
