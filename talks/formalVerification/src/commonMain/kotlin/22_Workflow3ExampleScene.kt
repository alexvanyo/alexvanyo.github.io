import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.text.highlight.Language
import dev.bnorm.storyboard.text.highlight.highlight
import theme.LocalCodeStyle
import theme.highlightLean
import theme.jetBrainsMono

private val COMPOSELIFE_KOTLIN = """
// composelife:geometry/GeometryExtensions.kt
// IntOffset is a Compose @JvmInline value class (packed 64-bit Long)
fun IntOffset.manhattanDistance(): Int = abs(x) + abs(y)
""".trimIndent()

private val COMPOSELIFE_BYTECODE_LEAN = """
-- Lifted from GeometryExtensionsKt.class via javap -v:
def manhattanDistance_prog : List JvmInstr := [
  .lload 0,
  .invokestatic "…/IntOffset" "getX-impl" "(J)I",
  .invokestatic "java/lang/Math" "abs" "(I)I",
  .lload 0,
  .invokestatic "…/IntOffset" "getY-impl" "(J)I",
  .invokestatic "java/lang/Math" "abs" "(I)I",
  .iadd,
  .ireturn
]
""".trimIndent()

private val COMPOSELIFE_THEOREMS_LEAN = """
-- Compiled bytecode matches the Lean model for all 64-bit IntOffsets:
theorem manhattanDistance_equiv (o : UInt64) :
    runJvm 15 manhattanDistance_prog
      (initJvmState [(0, .i64 o)]) =
    some (.i32 (manhattanDistanceModel o)) := Impl

-- Proven properties of the model (symmetry & exact overflow bounds):
theorem manhattanDistanceModel_neg (x y : Int32) :
    manhattanDistanceModel (packOffset (-x) (-y)) =
    manhattanDistanceModel (packOffset x y) := Impl
""".trimIndent()

fun StoryboardBuilder.Scene22_Workflow3ExampleScene() {
    scene(
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val highlight = LocalHighlightColor.current.invoke()
        val codeStyle = LocalCodeStyle.current
        val monoFont = jetBrainsMono

        val kotlinCode = remember(codeStyle) {
            COMPOSELIFE_KOTLIN.highlight(codeStyle, language = Language.Kotlin)
        }
        val bytecodeCode = remember(codeStyle) {
            COMPOSELIFE_BYTECODE_LEAN.highlightLean(codeStyle)
        }
        val theoremsCode = remember(codeStyle) {
            COMPOSELIFE_THEOREMS_LEAN.highlightLean(codeStyle)
        }

        val codeTextStyle = TextStyle(
            fontFamily = monoFont,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )

        SceneCaption {
            Text(
                "Real example from ComposeLife (`:geometry` module, `GeometryExtensions.kt`): " +
                    "Compose's `@JvmInline value class IntOffset` compiles down to a packed 64-bit `Long` (`.lload 0`), " +
                    "unpacking `x` and `y` via `IntOffset.getX-impl`/`getY-impl`, calling `Math.abs`, and returning `iadd`. " +
                    "A Python script (`jvm-bytecode2lean.py`) lifts `.class` files via `javap -v` into `List JvmInstr`, and " +
                    "`runJvm` executes them directly in Lean to prove equivalence with the Lean model. In ComposeLife's WIP branch, " +
                    "this same approach scales all the way up to 22+ `@Composable` UIs!"
            )
        }

        Column(
            modifier = Modifier.padding(28.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("Workflow 3: Verifying compiled bytecode (ComposeLife)"),
                style = MaterialTheme.typography.h4,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                llmGenerated("Kotlin Source \u2192 kotlinc \u2192 .class / JVM Bytecode \u2192 Lean JVM \u2192 Proofs"),
                style = MaterialTheme.typography.h6,
                color = highlight,
            )
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        backgroundColor = Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.55f)),
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                llmGenerated("1. Production Kotlin"),
                                style = MaterialTheme.typography.subtitle2,
                                color = highlight,
                            )
                            Text(
                                text = kotlinCode,
                                style = codeTextStyle,
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        backgroundColor = Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.55f)),
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                llmGenerated("2. Lifted JVM Bytecode"),
                                style = MaterialTheme.typography.subtitle2,
                                color = highlight,
                            )
                            Text(
                                text = bytecodeCode,
                                style = codeTextStyle,
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.weight(1.05f),
                    shape = RoundedCornerShape(8.dp),
                    backgroundColor = highlight.copy(alpha = 0.08f),
                    border = BorderStroke(1.5.dp, highlight),
                    elevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            llmGenerated("3. Lean JVM Proofs"),
                            style = MaterialTheme.typography.subtitle2,
                            color = highlight,
                        )
                        Text(
                            text = theoremsCode,
                            style = codeTextStyle,
                        )
                    }
                }
            }
        }
    }
}
