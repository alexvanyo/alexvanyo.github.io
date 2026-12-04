package components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.LocalContentColor
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import theme.mathSerif
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Alignment line representing the typographic math baseline of a rendered LaTeX node.
 */
val MathBaseline = HorizontalAlignmentLine(::minOf)

private fun Placeable.mathBaseline(): Int {
    val custom = this[MathBaseline]
    if (custom != AlignmentLine.Unspecified) return custom
    val first = this[FirstBaseline]
    if (first != AlignmentLine.Unspecified) return first
    return (height * 0.78f).roundToInt()
}

// --- AST ---

private enum class MathSpacing {
    Ordinary,
    BinaryOp,
    Relation,
    Punctuation,
    Open,
    Close,
}

private sealed interface LatexNode {
    data class Sequence(val nodes: List<LatexNode>) : LatexNode
    data class Symbol(
        val text: String,
        val italic: Boolean = false,
        val bold: Boolean = false,
        val spacing: MathSpacing = MathSpacing.Ordinary,
    ) : LatexNode
    data class TextRun(
        val text: String,
        val italic: Boolean = false,
        val bold: Boolean = false,
    ) : LatexNode
    data class Space(val widthEm: Float) : LatexNode
    data class Script(
        val base: LatexNode,
        val sup: LatexNode? = null,
        val sub: LatexNode? = null,
    ) : LatexNode
    data class Fraction(
        val numerator: LatexNode,
        val denominator: LatexNode,
    ) : LatexNode
    data class Sqrt(
        val radicand: LatexNode,
        val index: LatexNode? = null,
    ) : LatexNode
    data class Delimited(
        val open: String,
        val close: String,
        val inner: LatexNode,
    ) : LatexNode
    data object Therefore : LatexNode
}

// --- Parser ---

private class LatexParser(private val input: String) {
    private var pos = 0

    fun parse(): LatexNode = parseSequence(stopAt = null)

    private fun parseSequence(stopAt: Set<String>?): LatexNode {
        val nodes = mutableListOf<LatexNode>()
        while (pos < input.length) {
            skipWhitespace()
            if (pos >= input.length) break
            if (stopAt != null) {
                val ch = input[pos].toString()
                if (ch in stopAt) break
                if (input[pos] == '\\' && peekCommand() in stopAt) break
            }
            val atom = parseAtom() ?: break
            nodes.add(parseScripts(atom))
        }
        return if (nodes.size == 1) nodes[0] else LatexNode.Sequence(nodes)
    }

    private fun parseScripts(base: LatexNode): LatexNode {
        var sup: LatexNode? = null
        var sub: LatexNode? = null
        while (true) {
            skipWhitespace()
            if (pos >= input.length) break
            when (input[pos]) {
                '^' -> {
                    pos++
                    sup = parseGroupOrAtom()
                }
                '_' -> {
                    pos++
                    sub = parseGroupOrAtom()
                }
                else -> break
            }
        }
        return if (sup != null || sub != null) {
            LatexNode.Script(base = base, sup = sup, sub = sub)
        } else {
            base
        }
    }

    private fun parseGroupOrAtom(): LatexNode {
        skipWhitespace()
        if (pos >= input.length) return LatexNode.Sequence(emptyList())
        return if (input[pos] == '{') {
            pos++
            val inner = parseSequence(stopAt = setOf("}"))
            if (pos < input.length && input[pos] == '}') pos++
            inner
        } else {
            parseAtom() ?: LatexNode.Sequence(emptyList())
        }
    }

    private fun parseRawGroup(): String {
        skipWhitespace()
        if (pos >= input.length) return ""
        if (input[pos] != '{') {
            return input[pos++].toString()
        }
        pos++
        val start = pos
        var depth = 1
        while (pos < input.length && depth > 0) {
            when (input[pos]) {
                '{' -> depth++
                '}' -> depth--
            }
            if (depth > 0) pos++
        }
        val content = input.substring(start, pos)
        if (pos < input.length && input[pos] == '}') pos++
        return content
    }

    private fun parseAtom(): LatexNode? {
        skipWhitespace()
        if (pos >= input.length) return null
        return when (val ch = input[pos]) {
            '{' -> {
                pos++
                val inner = parseSequence(stopAt = setOf("}"))
                if (pos < input.length && input[pos] == '}') pos++
                inner
            }
            '}' -> null
            '\\' -> parseCommand()
            else -> {
                pos++
                when (ch) {
                    in 'a'..'z', in 'A'..'Z' -> LatexNode.Symbol(ch.toString(), italic = true)
                    in '0'..'9' -> LatexNode.Symbol(ch.toString(), italic = false)
                    '+' -> LatexNode.Symbol("+", spacing = MathSpacing.BinaryOp)
                    '-' -> LatexNode.Symbol("\u2212", spacing = MathSpacing.BinaryOp)
                    '=' -> LatexNode.Symbol("=", spacing = MathSpacing.Relation)
                    '<' -> LatexNode.Symbol("<", spacing = MathSpacing.Relation)
                    '>' -> LatexNode.Symbol(">", spacing = MathSpacing.Relation)
                    ',' -> LatexNode.Symbol(",", spacing = MathSpacing.Punctuation)
                    ';' -> LatexNode.Symbol(";", spacing = MathSpacing.Punctuation)
                    ':' -> LatexNode.Symbol(":", spacing = MathSpacing.Relation)
                    '(', '[' -> LatexNode.Symbol(ch.toString(), spacing = MathSpacing.Open)
                    ')', ']' -> LatexNode.Symbol(ch.toString(), spacing = MathSpacing.Close)
                    '|' -> LatexNode.Symbol("|", spacing = MathSpacing.Relation)
                    '/' -> LatexNode.Symbol("/")
                    else -> LatexNode.Symbol(ch.toString())
                }
            }
        }
    }

    private fun peekCommand(): String {
        if (pos >= input.length || input[pos] != '\\') return ""
        var end = pos + 1
        if (end < input.length && !input[end].isLetter()) {
            return input.substring(pos, end + 1)
        }
        while (end < input.length && input[end].isLetter()) end++
        return input.substring(pos, end)
    }

    private fun parseCommand(): LatexNode {
        pos++ // skip '\'
        if (pos >= input.length) return LatexNode.Symbol("\\")

        // Single non-letter escaped command
        if (!input[pos].isLetter()) {
            val sym = input[pos++]
            return when (sym) {
                ',' -> LatexNode.Space(0.16f)
                ':' -> LatexNode.Space(0.22f)
                ';' -> LatexNode.Space(0.28f)
                '!' -> LatexNode.Space(-0.12f)
                ' ' -> LatexNode.Space(0.30f)
                '{' -> LatexNode.Symbol("{", spacing = MathSpacing.Open)
                '}' -> LatexNode.Symbol("}", spacing = MathSpacing.Close)
                '|' -> LatexNode.Symbol("\u2016")
                else -> LatexNode.Symbol(sym.toString())
            }
        }

        val start = pos
        while (pos < input.length && input[pos].isLetter()) pos++
        val cmd = input.substring(start, pos)

        return when (cmd) {
            "frac", "dfrac", "tfrac" -> {
                val num = parseGroupOrAtom()
                val den = parseGroupOrAtom()
                LatexNode.Fraction(num, den)
            }
            "sqrt" -> {
                skipWhitespace()
                val index = if (pos < input.length && input[pos] == '[') {
                    pos++
                    val idx = parseSequence(stopAt = setOf("]"))
                    if (pos < input.length && input[pos] == ']') pos++
                    idx
                } else {
                    null
                }
                val rad = parseGroupOrAtom()
                LatexNode.Sqrt(radicand = rad, index = index)
            }
            "left" -> {
                val open = parseDelimiter()
                val inner = parseSequence(stopAt = setOf("\\right"))
                if (peekCommand() == "\\right") {
                    pos += "\\right".length
                }
                val close = parseDelimiter()
                LatexNode.Delimited(open = open, close = close, inner = inner)
            }
            "text", "textrm", "mathrm", "operatorname" -> {
                LatexNode.TextRun(parseRawGroup(), italic = false)
            }
            "textit", "mathit" -> {
                LatexNode.TextRun(parseRawGroup(), italic = true)
            }
            "textbf", "mathbf" -> {
                LatexNode.TextRun(parseRawGroup(), bold = true)
            }
            "mathbb" -> {
                val raw = parseRawGroup()
                val mapped = buildString {
                    for (c in raw) {
                        append(BLACKBOARD_BOLD[c] ?: c.toString())
                    }
                }
                LatexNode.Symbol(mapped)
            }
            "therefore" -> LatexNode.Therefore
            "quad" -> LatexNode.Space(1.0f)
            "qquad" -> LatexNode.Space(2.0f)
            "enspace" -> LatexNode.Space(0.5f)
            "thinspace" -> LatexNode.Space(0.16f)
            // Named upright operators
            "gcd", "lcm", "log", "ln", "sin", "cos", "tan", "min", "max", "lim", "mod", "bmod" -> {
                LatexNode.TextRun(cmd, italic = false)
            }
            // Relations & arrows
            "implies", "Rightarrow" -> LatexNode.Symbol("\u21D2", spacing = MathSpacing.Relation)
            "impliedby", "Leftarrow" -> LatexNode.Symbol("\u21D0", spacing = MathSpacing.Relation)
            "iff", "Leftrightarrow" -> LatexNode.Symbol("\u21D4", spacing = MathSpacing.Relation)
            "to", "rightarrow" -> LatexNode.Symbol("\u2192", spacing = MathSpacing.Relation)
            "leftarrow", "gets" -> LatexNode.Symbol("\u2190", spacing = MathSpacing.Relation)
            "leftrightarrow" -> LatexNode.Symbol("\u2194", spacing = MathSpacing.Relation)
            "mapsto" -> LatexNode.Symbol("\u21A6", spacing = MathSpacing.Relation)
            "neq", "ne" -> LatexNode.Symbol("\u2260", spacing = MathSpacing.Relation)
            "le", "leq" -> LatexNode.Symbol("\u2264", spacing = MathSpacing.Relation)
            "ge", "geq" -> LatexNode.Symbol("\u2265", spacing = MathSpacing.Relation)
            "in" -> LatexNode.Symbol("\u2208", spacing = MathSpacing.Relation)
            "notin" -> LatexNode.Symbol("\u2209", spacing = MathSpacing.Relation)
            "subset" -> LatexNode.Symbol("\u2282", spacing = MathSpacing.Relation)
            "subseteq" -> LatexNode.Symbol("\u2286", spacing = MathSpacing.Relation)
            "approx" -> LatexNode.Symbol("\u2248", spacing = MathSpacing.Relation)
            "equiv" -> LatexNode.Symbol("\u2261", spacing = MathSpacing.Relation)
            "sim" -> LatexNode.Symbol("\u223C", spacing = MathSpacing.Relation)
            "mid" -> LatexNode.Symbol("\u2223", spacing = MathSpacing.Relation)
            "nmid" -> LatexNode.Symbol("\u2224", spacing = MathSpacing.Relation)
            // Binary operators & logic
            "cdot" -> LatexNode.Symbol("\u00B7", spacing = MathSpacing.BinaryOp)
            "times" -> LatexNode.Symbol("\u00D7", spacing = MathSpacing.BinaryOp)
            "div" -> LatexNode.Symbol("\u00F7", spacing = MathSpacing.BinaryOp)
            "pm" -> LatexNode.Symbol("\u00B1", spacing = MathSpacing.BinaryOp)
            "mp" -> LatexNode.Symbol("\u2213", spacing = MathSpacing.BinaryOp)
            "land", "wedge" -> LatexNode.Symbol("\u2227", spacing = MathSpacing.BinaryOp)
            "lor", "vee" -> LatexNode.Symbol("\u2228", spacing = MathSpacing.BinaryOp)
            "neg", "lnot" -> LatexNode.Symbol("\u00AC")
            "forall" -> LatexNode.Symbol("\u2200")
            "exists" -> LatexNode.Symbol("\u2203")
            "infty" -> LatexNode.Symbol("\u221E")
            "emptyset", "varnothing" -> LatexNode.Symbol("\u2205")
            "dots", "ldots" -> LatexNode.Symbol("\u2026")
            "cdots" -> LatexNode.Symbol("\u22EF")
            else -> GREEK_LETTERS[cmd] ?: LatexNode.TextRun(cmd)
        }
    }

    private fun parseDelimiter(): String {
        skipWhitespace()
        if (pos >= input.length) return ""
        return if (input[pos] == '\\') {
            pos++
            if (pos < input.length) {
                val c = input[pos++]
                if (c == '.') "" else c.toString()
            } else {
                ""
            }
        } else {
            val c = input[pos++]
            if (c == '.') "" else c.toString()
        }
    }

    private fun skipWhitespace() {
        while (pos < input.length && input[pos].isWhitespace()) pos++
    }

    companion object {
        private val BLACKBOARD_BOLD = mapOf(
            'N' to "\u2115",
            'Z' to "\u2124",
            'Q' to "\u211A",
            'R' to "\u211D",
            'C' to "\u2102",
        )

        private val GREEK_LETTERS = mapOf(
            "alpha" to LatexNode.Symbol("\u03B1", italic = true),
            "beta" to LatexNode.Symbol("\u03B2", italic = true),
            "gamma" to LatexNode.Symbol("\u03B3", italic = true),
            "delta" to LatexNode.Symbol("\u03B4", italic = true),
            "epsilon" to LatexNode.Symbol("\u03B5", italic = true),
            "varepsilon" to LatexNode.Symbol("\u03B5", italic = true),
            "zeta" to LatexNode.Symbol("\u03B6", italic = true),
            "eta" to LatexNode.Symbol("\u03B7", italic = true),
            "theta" to LatexNode.Symbol("\u03B8", italic = true),
            "lambda" to LatexNode.Symbol("\u03BB", italic = true),
            "mu" to LatexNode.Symbol("\u03BC", italic = true),
            "pi" to LatexNode.Symbol("\u03C0", italic = true),
            "rho" to LatexNode.Symbol("\u03C1", italic = true),
            "sigma" to LatexNode.Symbol("\u03C3", italic = true),
            "tau" to LatexNode.Symbol("\u03C4", italic = true),
            "phi" to LatexNode.Symbol("\u03C6", italic = true),
            "omega" to LatexNode.Symbol("\u03C9", italic = true),
            "Gamma" to LatexNode.Symbol("\u0393"),
            "Delta" to LatexNode.Symbol("\u0394"),
            "Theta" to LatexNode.Symbol("\u0398"),
            "Lambda" to LatexNode.Symbol("\u039B"),
            "Pi" to LatexNode.Symbol("\u03A0"),
            "Sigma" to LatexNode.Symbol("\u03A3"),
            "Phi" to LatexNode.Symbol("\u03A6"),
            "Omega" to LatexNode.Symbol("\u03A9"),
        )
    }
}

private fun LatexNode.spacingKind(): MathSpacing = when (this) {
    is LatexNode.Symbol -> spacing
    is LatexNode.Script -> base.spacingKind()
    else -> MathSpacing.Ordinary
}

// --- Public Composables ---

/**
 * Renders a LaTeX math expression natively in Compose Multiplatform (JVM + WasmJS)
 * with proper math baseline alignment, fractions, vector square roots, and scripts.
 */
@Composable
fun Latex(
    latex: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
) {
    val ast = remember(latex) { LatexParser(latex).parse() }
    val resolvedColor = when {
        color != Color.Unspecified -> color
        style.color != Color.Unspecified -> style.color
        else -> LocalContentColor.current
    }
    val fontSize = if (style.fontSize != TextUnit.Unspecified) style.fontSize else 20.sp
    val mathFont = mathSerif

    RenderLatexNode(
        node = ast,
        fontSize = fontSize,
        color = resolvedColor,
        mathFont = mathFont,
        modifier = modifier,
    )
}

/**
 * Renders mixed prose and inline `$...$` LaTeX math with shared baseline alignment and line wrapping.
 */
@Composable
fun LatexText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    llmGenerated: Boolean = false,
) {
    val segments = remember(text) { parseInlineSegments(text) }
    val resolvedColor = when {
        color != Color.Unspecified -> color
        style.color != Color.Unspecified -> style.color
        else -> LocalContentColor.current
    }
    val fontSize = if (style.fontSize != TextUnit.Unspecified) style.fontSize else 20.sp
    val density = LocalDensity.current
    val lineGapPx = with(density) { (fontSize * 0.35f).toPx().roundToInt() }
    val badgeGapPx = with(density) { (fontSize * 0.30f).toPx().roundToInt() }

    Layout(
        modifier = modifier,
        content = {
            if (llmGenerated) {
                LlmGeneratedBadge()
            }
            for (segment in segments) {
                when (segment) {
                    is InlineSegment.Prose -> {
                        Text(
                            text = segment.text,
                            style = style,
                            color = resolvedColor,
                        )
                    }
                    is InlineSegment.Math -> {
                        Latex(
                            latex = segment.latex,
                            style = style,
                            color = resolvedColor,
                        )
                    }
                }
            }
        },
    ) { measurables, constraints ->
        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = measurables.map { it.measure(childConstraints) }
        val maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else Int.MAX_VALUE

        data class LineItem(val placeable: Placeable, val extraRightGap: Int)

        val lines = mutableListOf<MutableList<LineItem>>()
        var currentLine = mutableListOf<LineItem>()
        var currentLineWidth = 0

        for ((idx, p) in placeables.withIndex()) {
            val extraGap = if (llmGenerated && idx == 0) badgeGapPx else 0
            if (currentLine.isNotEmpty() && currentLineWidth + p.width > maxWidth) {
                lines.add(currentLine)
                currentLine = mutableListOf()
                currentLineWidth = 0
            }
            currentLine.add(LineItem(p, extraGap))
            currentLineWidth += p.width + extraGap
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine)
        }

        val lineBaselines = lines.map { line -> line.maxOf { it.placeable.mathBaseline() } }
        val lineHeights = lines.mapIndexed { idx, line ->
            val base = lineBaselines[idx]
            val maxBelow = line.maxOf { it.placeable.height - it.placeable.mathBaseline() }
            base + maxBelow
        }
        val totalWidth = lines.maxOfOrNull { line ->
            line.sumOf { it.placeable.width + it.extraRightGap }
        }?.coerceAtLeast(constraints.minWidth) ?: constraints.minWidth
        val totalHeight = (lineHeights.sum() + max(0, lines.size - 1) * lineGapPx)
            .coerceAtLeast(constraints.minHeight)
        val firstLineBaseline = lineBaselines.firstOrNull() ?: 0

        layout(
            width = totalWidth,
            height = totalHeight,
            alignmentLines = mapOf(MathBaseline to firstLineBaseline),
        ) {
            var y = 0
            lines.forEachIndexed { lineIdx, line ->
                val baseline = lineBaselines[lineIdx]
                var x = 0
                for (item in line) {
                    val p = item.placeable
                    val itemY = y + (baseline - p.mathBaseline())
                    p.placeRelative(x, itemY)
                    x += p.width + item.extraRightGap
                }
                y += lineHeights[lineIdx] + lineGapPx
            }
        }
    }
}

private sealed interface InlineSegment {
    data class Prose(val text: String) : InlineSegment
    data class Math(val latex: String) : InlineSegment
}

private fun parseInlineSegments(text: String): List<InlineSegment> {
    val result = mutableListOf<InlineSegment>()
    var i = 0
    while (i < text.length) {
        val dollar = text.indexOf('$', i)
        if (dollar == -1) {
            addProseTokens(text.substring(i), result)
            break
        }
        if (dollar > i) {
            addProseTokens(text.substring(i, dollar), result)
        }
        val close = text.indexOf('$', dollar + 1)
        if (close == -1) {
            addProseTokens(text.substring(dollar), result)
            break
        }
        val mathContent = text.substring(dollar + 1, close)
        result.add(InlineSegment.Math(mathContent))
        i = close + 1
    }
    return result
}

private fun addProseTokens(prose: String, out: MutableList<InlineSegment>) {
    // Split on spaces while keeping trailing space attached to each token so wrapping feels natural.
    var start = 0
    while (start < prose.length) {
        val spaceIdx = prose.indexOf(' ', start)
        if (spaceIdx == -1) {
            out.add(InlineSegment.Prose(prose.substring(start)))
            break
        }
        out.add(InlineSegment.Prose(prose.substring(start, spaceIdx + 1)))
        start = spaceIdx + 1
    }
}

// --- Internal Node Renderer ---

@Composable
private fun RenderLatexNode(
    node: LatexNode,
    fontSize: TextUnit,
    color: Color,
    mathFont: FontFamily,
    modifier: Modifier = Modifier,
) {
    when (node) {
        is LatexNode.Sequence -> RenderSequence(node.nodes, fontSize, color, mathFont, modifier)
        is LatexNode.Symbol -> RenderSymbol(node, fontSize, color, mathFont, modifier)
        is LatexNode.TextRun -> RenderTextRun(node, fontSize, color, mathFont, modifier)
        is LatexNode.Space -> RenderSpace(node.widthEm, fontSize, modifier)
        is LatexNode.Script -> RenderScript(node, fontSize, color, mathFont, modifier)
        is LatexNode.Fraction -> RenderFraction(node, fontSize, color, mathFont, modifier)
        is LatexNode.Sqrt -> RenderSqrt(node, fontSize, color, mathFont, modifier)
        is LatexNode.Delimited -> RenderDelimited(node, fontSize, color, mathFont, modifier)
        LatexNode.Therefore -> RenderTherefore(fontSize, color, modifier)
    }
}

@Composable
private fun RenderSymbol(
    node: LatexNode.Symbol,
    fontSize: TextUnit,
    color: Color,
    mathFont: FontFamily,
    modifier: Modifier,
) {
    Text(
        text = node.text,
        color = color,
        fontSize = fontSize,
        fontFamily = mathFont,
        fontStyle = if (node.italic) FontStyle.Italic else FontStyle.Normal,
        fontWeight = if (node.bold) FontWeight.Bold else FontWeight.Normal,
        modifier = modifier,
    )
}

@Composable
private fun RenderTextRun(
    node: LatexNode.TextRun,
    fontSize: TextUnit,
    color: Color,
    mathFont: FontFamily,
    modifier: Modifier,
) {
    Text(
        text = node.text,
        color = color,
        fontSize = fontSize,
        fontFamily = mathFont,
        fontStyle = if (node.italic) FontStyle.Italic else FontStyle.Normal,
        fontWeight = if (node.bold) FontWeight.Bold else FontWeight.Normal,
        modifier = modifier,
    )
}

@Composable
private fun RenderSpace(
    widthEm: Float,
    fontSize: TextUnit,
    modifier: Modifier,
) {
    val density = LocalDensity.current
    val widthPx = with(density) { (fontSize * widthEm).toPx().roundToInt() }.coerceAtLeast(0)
    Layout(modifier = modifier, content = {}) { _, _ ->
        layout(widthPx, 0, alignmentLines = mapOf(MathBaseline to 0)) {}
    }
}

@Composable
private fun RenderSequence(
    nodes: List<LatexNode>,
    fontSize: TextUnit,
    color: Color,
    mathFont: FontFamily,
    modifier: Modifier,
) {
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSize.toPx() }
    val relGap = (fontSizePx * 0.24f).roundToInt()
    val binGap = (fontSizePx * 0.18f).roundToInt()
    val punctGap = (fontSizePx * 0.16f).roundToInt()

    Layout(
        modifier = modifier,
        content = {
            for (child in nodes) {
                RenderLatexNode(child, fontSize, color, mathFont)
            }
        },
    ) { measurables, constraints ->
        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = measurables.map { it.measure(childConstraints) }
        if (placeables.isEmpty()) {
            return@Layout layout(0, 0, alignmentLines = mapOf(MathBaseline to 0)) {}
        }

        val gaps = IntArray(placeables.size)
        for (i in 0 until placeables.size - 1) {
            val leftKind = nodes[i].spacingKind()
            val rightKind = nodes[i + 1].spacingKind()
            val rightIsUnary = rightKind == MathSpacing.BinaryOp &&
                (leftKind == MathSpacing.Open || leftKind == MathSpacing.Relation || leftKind == MathSpacing.BinaryOp)

            gaps[i] = when {
                leftKind == MathSpacing.Relation || rightKind == MathSpacing.Relation -> relGap
                leftKind == MathSpacing.BinaryOp && !isUnaryAt(nodes, i) -> binGap
                rightKind == MathSpacing.BinaryOp && !rightIsUnary -> binGap
                leftKind == MathSpacing.Punctuation -> punctGap
                else -> 0
            }
        }

        val baselines = placeables.map { it.mathBaseline() }
        val maxBaseline = baselines.max()
        val maxBelow = placeables.indices.maxOf { i -> placeables[i].height - baselines[i] }
        val totalWidth = placeables.sumOf { it.width } + gaps.sum()
        val totalHeight = maxBaseline + maxBelow

        layout(
            width = totalWidth,
            height = totalHeight,
            alignmentLines = mapOf(MathBaseline to maxBaseline),
        ) {
            var x = 0
            for (i in placeables.indices) {
                val p = placeables[i]
                p.placeRelative(x, maxBaseline - baselines[i])
                x += p.width + gaps[i]
            }
        }
    }
}

private fun isUnaryAt(nodes: List<LatexNode>, index: Int): Boolean {
    if (index == 0) return true
    val prev = nodes[index - 1].spacingKind()
    return prev == MathSpacing.Open || prev == MathSpacing.Relation || prev == MathSpacing.BinaryOp
}

@Composable
private fun RenderScript(
    node: LatexNode.Script,
    fontSize: TextUnit,
    color: Color,
    mathFont: FontFamily,
    modifier: Modifier,
) {
    val scriptFontSize = fontSize * 0.68f
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSize.toPx() }
    val supShift = (fontSizePx * 0.42f).roundToInt()
    val subShift = (fontSizePx * 0.22f).roundToInt()
    val scriptGap = (fontSizePx * 0.04f).roundToInt()

    Layout(
        modifier = modifier,
        content = {
            RenderLatexNode(node.base, fontSize, color, mathFont)
            if (node.sup != null) {
                RenderLatexNode(node.sup, scriptFontSize, color, mathFont)
            }
            if (node.sub != null) {
                RenderLatexNode(node.sub, scriptFontSize, color, mathFont)
            }
        },
    ) { measurables, constraints ->
        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val base = measurables[0].measure(childConstraints)
        var nextIdx = 1
        val sup = if (node.sup != null) measurables[nextIdx++].measure(childConstraints) else null
        val sub = if (node.sub != null) measurables[nextIdx].measure(childConstraints) else null

        val baseBaseline = base.mathBaseline()
        val supY = sup?.let { (baseBaseline - supShift) - it.mathBaseline() } ?: 0
        val subY = sub?.let { (baseBaseline + subShift) - it.mathBaseline() } ?: 0

        val minTop = min(
            0,
            min(
                sup?.let { supY } ?: 0,
                sub?.let { subY } ?: 0,
            ),
        )
        val maxBottom = max(
            base.height,
            max(
                sup?.let { supY + it.height } ?: 0,
                sub?.let { subY + it.height } ?: 0,
            ),
        )

        val scriptWidth = max(sup?.width ?: 0, sub?.width ?: 0)
        val totalWidth = base.width + (if (scriptWidth > 0) scriptGap + scriptWidth else 0)
        val totalHeight = maxBottom - minTop
        val finalBaseline = baseBaseline - minTop

        layout(
            width = totalWidth,
            height = totalHeight,
            alignmentLines = mapOf(MathBaseline to finalBaseline),
        ) {
            base.placeRelative(0, -minTop)
            val scriptX = base.width + scriptGap
            sup?.placeRelative(scriptX, supY - minTop)
            sub?.placeRelative(scriptX, subY - minTop)
        }
    }
}

@Composable
private fun RenderFraction(
    node: LatexNode.Fraction,
    fontSize: TextUnit,
    color: Color,
    mathFont: FontFamily,
    modifier: Modifier,
) {
    val fracFontSize = fontSize * 0.82f
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSize.toPx() }
    val barThickness = (fontSizePx * 0.065f).coerceAtLeast(1.5f)
    val barThicknessPx = barThickness.roundToInt().coerceAtLeast(2)
    val vGap = (fontSizePx * 0.08f).roundToInt().coerceAtLeast(2)
    val hPad = (fontSizePx * 0.14f).roundToInt().coerceAtLeast(3)
    val axisOffset = (fontSizePx * 0.28f).roundToInt()

    var barCenterY = 0f

    Layout(
        modifier = modifier.drawBehind {
            drawLine(
                color = color,
                start = Offset(hPad * 0.35f, barCenterY),
                end = Offset(size.width - hPad * 0.35f, barCenterY),
                strokeWidth = barThickness,
                cap = StrokeCap.Butt,
            )
        },
        content = {
            RenderLatexNode(node.numerator, fracFontSize, color, mathFont)
            RenderLatexNode(node.denominator, fracFontSize, color, mathFont)
        },
    ) { measurables, constraints ->
        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val num = measurables[0].measure(childConstraints)
        val den = measurables[1].measure(childConstraints)

        val width = max(num.width, den.width) + 2 * hPad
        val barTop = num.height + vGap
        barCenterY = barTop + barThicknessPx / 2f
        val denTop = barTop + barThicknessPx + vGap
        val totalHeight = denTop + den.height
        val baseline = barCenterY.roundToInt() + axisOffset

        layout(
            width = width,
            height = totalHeight,
            alignmentLines = mapOf(MathBaseline to baseline),
        ) {
            num.placeRelative((width - num.width) / 2, 0)
            den.placeRelative((width - den.width) / 2, denTop)
        }
    }
}

@Composable
private fun RenderSqrt(
    node: LatexNode.Sqrt,
    fontSize: TextUnit,
    color: Color,
    mathFont: FontFamily,
    modifier: Modifier,
) {
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSize.toPx() }
    val strokeWidth = (fontSizePx * 0.06f).coerceAtLeast(1.5f)
    val topPad = (fontSizePx * 0.04f).roundToInt().coerceAtLeast(1)
    val hookWidth = (fontSizePx * 0.48f).roundToInt().coerceAtLeast(10)
    val rightPad = (fontSizePx * 0.08f).roundToInt().coerceAtLeast(2)
    val indexFontSize = fontSize * 0.56f

    var radStartX = 0f
    var overbarY = 0f
    var bottomY = 0f

    Layout(
        modifier = modifier.drawBehind {
            val leftX = radStartX - hookWidth
            val lipEndX = leftX + hookWidth * 0.24f
            val valleyX = leftX + hookWidth * 0.56f
            val midY = bottomY - (bottomY - overbarY) * 0.42f

            val path = Path().apply {
                moveTo(leftX + strokeWidth * 0.5f, midY + strokeWidth * 0.6f)
                lineTo(lipEndX, midY)
                lineTo(valleyX, bottomY - strokeWidth * 0.6f)
                lineTo(radStartX - strokeWidth * 0.4f, overbarY)
                lineTo(size.width - rightPad * 0.3f, overbarY)
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Miter,
                ),
            )
        },
        content = {
            RenderLatexNode(node.radicand, fontSize, color, mathFont)
            if (node.index != null) {
                RenderLatexNode(node.index, indexFontSize, color, mathFont)
            }
        },
    ) { measurables, constraints ->
        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val rad = measurables[0].measure(childConstraints)
        val idx = if (node.index != null) measurables[1].measure(childConstraints) else null

        val extraLeft = if (idx != null) max(0, idx.width - (hookWidth * 0.45f).roundToInt()) else 0
        val leftOffset = extraLeft + hookWidth
        val totalWidth = leftOffset + rad.width + rightPad
        val totalHeight = topPad + rad.height
        val baseline = topPad + rad.mathBaseline()

        radStartX = leftOffset.toFloat()
        // Hug just above the cap height rather than above empty font ascent leading.
        overbarY = (baseline - fontSizePx * 0.88f).coerceAtLeast(strokeWidth)
        bottomY = (baseline + fontSizePx * 0.14f).coerceAtMost(totalHeight.toFloat())

        layout(
            width = totalWidth,
            height = totalHeight,
            alignmentLines = mapOf(MathBaseline to baseline),
        ) {
            rad.placeRelative(leftOffset, topPad)
            idx?.placeRelative(
                x = max(0, leftOffset - hookWidth + (hookWidth * 0.32f).roundToInt() - idx.width),
                y = max(0, (totalHeight * 0.48f).roundToInt() - idx.height),
            )
        }
    }
}

@Composable
private fun RenderDelimited(
    node: LatexNode.Delimited,
    fontSize: TextUnit,
    color: Color,
    mathFont: FontFamily,
    modifier: Modifier,
) {
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSize.toPx() }
    val delimWidth = (fontSizePx * 0.32f).roundToInt().coerceAtLeast(6)
    val strokeWidth = (fontSizePx * 0.065f).coerceAtLeast(1.5f)
    val openWidth = if (node.open.isNotEmpty()) delimWidth else 0
    val closeWidth = if (node.close.isNotEmpty()) delimWidth else 0

    Layout(
        modifier = modifier.drawBehind {
            if (node.open.isNotEmpty()) {
                drawDelimiterGlyph(node.open, 0f, 0f, openWidth.toFloat(), size.height, color, strokeWidth)
            }
            if (node.close.isNotEmpty()) {
                drawDelimiterGlyph(
                    node.close,
                    size.width - closeWidth,
                    0f,
                    closeWidth.toFloat(),
                    size.height,
                    color,
                    strokeWidth,
                )
            }
        },
        content = {
            RenderLatexNode(node.inner, fontSize, color, mathFont)
        },
    ) { measurables, constraints ->
        val inner = measurables[0].measure(constraints.copy(minWidth = 0, minHeight = 0))
        val width = openWidth + inner.width + closeWidth
        layout(
            width = width,
            height = inner.height,
            alignmentLines = mapOf(MathBaseline to inner.mathBaseline()),
        ) {
            inner.placeRelative(openWidth, 0)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDelimiterGlyph(
    delim: String,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    color: Color,
    strokeWidth: Float,
) {
    val pad = strokeWidth
    val path = Path()
    when (delim) {
        "(" -> {
            path.moveTo(left + width - pad, top + pad)
            path.quadraticTo(left + pad * 0.5f, top + height / 2f, left + width - pad, top + height - pad)
        }
        ")" -> {
            path.moveTo(left + pad, top + pad)
            path.quadraticTo(left + width - pad * 0.5f, top + height / 2f, left + pad, top + height - pad)
        }
        "[" -> {
            path.moveTo(left + width - pad, top + pad)
            path.lineTo(left + pad, top + pad)
            path.lineTo(left + pad, top + height - pad)
            path.lineTo(left + width - pad, top + height - pad)
        }
        "]" -> {
            path.moveTo(left + pad, top + pad)
            path.lineTo(left + width - pad, top + pad)
            path.lineTo(left + width - pad, top + height - pad)
            path.lineTo(left + pad, top + height - pad)
        }
        "|" -> {
            val x = left + width / 2f
            path.moveTo(x, top + pad)
            path.lineTo(x, top + height - pad)
        }
        else -> {
            val x = left + width / 2f
            path.moveTo(x, top + pad)
            path.lineTo(x, top + height - pad)
        }
    }
    drawPath(path, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
}

@Composable
private fun RenderTherefore(
    fontSize: TextUnit,
    color: Color,
    modifier: Modifier,
) {
    val density = LocalDensity.current
    val boxDp = with(density) { (fontSize * 0.78f).toDp() }
    val baselinePx = with(density) { (fontSize * 0.72f).toPx().roundToInt() }

    Layout(
        modifier = modifier,
        content = {
            Box(Modifier.size(boxDp)) {
                Canvas(Modifier.size(boxDp)) {
                    val r = (size.minDimension * 0.11f).coerceAtLeast(1.8f)
                    val cx = size.width * 0.5f
                    val topY = size.height * 0.34f
                    val botY = size.height * 0.76f
                    val dx = size.width * 0.26f
                    drawCircle(color = color, radius = r, center = Offset(cx, topY))
                    drawCircle(color = color, radius = r, center = Offset(cx - dx, botY))
                    drawCircle(color = color, radius = r, center = Offset(cx + dx, botY))
                }
            }
        },
    ) { measurables, constraints ->
        val p = measurables[0].measure(constraints.copy(minWidth = 0, minHeight = 0))
        layout(
            width = p.width,
            height = p.height,
            alignmentLines = mapOf(MathBaseline to baselinePx),
        ) {
            p.placeRelative(0, 0)
        }
    }
}
