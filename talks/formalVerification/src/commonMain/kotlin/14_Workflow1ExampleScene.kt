import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.text.highlight.Language
import dev.bnorm.storyboard.text.highlight.highlight
import templates.HeaderBodySceneTemplate
import theme.LocalCodeStyle
import theme.jetBrainsMono

private val SIEVE_CACHE_BUG_KOTLIN = """
// androidx.collection SieveCache.createLinks (aosp/4444056)
// Bug: Kotlin infix `or` and `shl` have equal precedence (left-to-right)!
(node and NodeMetaMask) or prev shl 31 or next
// Parsed as: (((node and NodeMetaMask) or prev) shl 31) or next
// → shifts NodeMetaMask (visited bit) out of the 64-bit Long!

// Fix: parenthesize the shifted link term
(node and NodeMetaMask) or ((prev and NodeLinkMask) shl 31) or (next and NodeLinkMask)
""".trimIndent()

fun StoryboardBuilder.Scene14_Workflow1ExampleScene() {
    HeaderBodySceneTemplate(
        header = llmGenerated("Workflow 1: Lean as an executable spec"),
    ) {
        val highlight = LocalHighlightColor.current.invoke()
        val codeStyle = LocalCodeStyle.current
        val monoFont = jetBrainsMono
        val highlightedCode = remember(codeStyle) {
            SIEVE_CACHE_BUG_KOTLIN.highlight(codeStyle, language = Language.Kotlin)
        }

        SceneCaption {
            Text(
                "Real AndroidX example: `aosp/4444056` in `androidx.collection.SieveCache.createLinks`. " +
                    "Modeling the existing Kotlin bit-packing logic in Lean with Kotlin's actual operator precedence " +
                    "broke the visited-bit preservation proof: in Kotlin, infix `or` and `shl` share equal precedence " +
                    "and associate left-to-right, shifting `NodeMetaMask` (the visited bit) off the top of the 64-bit Long on resize/compaction."
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                llmGenerated("Requirements \u2192 Lean 4 Model & Proofs \u2192 Idiomatic Kotlin (+ Tests)"),
                style = MaterialTheme.typography.h6,
                color = highlight,
            )
            BulletText(
                llmGenerated("Formalizing the model surfaces edge cases and gives humans & LLMs an unambiguous, verified blueprint"),
                style = MaterialTheme.typography.body1,
            )
            BulletText(
                llmGenerated("Modeling Kotlin's exact precedence in Lean broke the visited-bit proof on SieveCache.createLinks (aosp/4444056)"),
                style = MaterialTheme.typography.body1,
                color = highlight,
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                backgroundColor = highlight.copy(alpha = 0.08f),
                border = BorderStroke(1.5.dp, highlight),
                elevation = 0.dp,
            ) {
                Text(
                    text = highlightedCode,
                    style = TextStyle(
                        fontFamily = monoFont,
                        fontSize = 12.sp,
                        lineHeight = 16.5.sp,
                    ),
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}
