import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.fadeIn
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.text.highlight.Language
import dev.bnorm.storyboard.text.highlight.highlight
import dev.bnorm.storyboard.toValue
import theme.LocalCodeStyle
import theme.highlightLean
import theme.jetBrainsMono

private val COMPOSE_CONSTRAINTS_KOTLIN = """
// androidx.compose.ui.unit.Constraints (packed 64-bit Long)
fun Constraints.constrainWidth(width: Int): Int =
    width.fastCoerceIn(minWidth, maxWidth)
""".trimIndent()

private val COMPOSE_BYTECODE_LEAN = """
-- Lifted from ConstraintsKt.constrainWidth-K40F9xA(JI)I:
def constrainWidth_prog : List JvmInstr := [
  .lload 0,
  .invokestatic "…/Constraints" "getMinWidth-impl" "(J)I",
  .istore 4,
  .lload 0,
  .invokestatic "…/Constraints" "getMaxWidth-impl" "(J)I",
  .istore 5,
  .iload 2, .iload 4, .if_icmpge 11,
  .iload 4, .goto 12,
  .iload 2, .istore 7,
  .iload 7, .iload 5, .if_icmple 18,
  .iload 5, .goto 19,
  .iload 7, .ireturn
]
""".trimIndent()

private val COMPOSE_THEOREMS_LEAN = """
-- Pure Lean specification of Constraints.constrainWidth:
def constrainWidthModel (c : Int64) (w : Int32) : Int32 :=
  let lo := minWidthModel c; let hi := maxWidthModel c
  let w' := if w < lo then lo else w
  if w' > hi then hi else w'

-- Bytecode matches the model for ALL 64-bit Constraints & 32-bit Ints:
theorem constrainWidth_equiv (c : Int64) (w : Int32) :
    runJvm 25 constrainWidth_prog
      (initJvmState [(0, .i64 c), (2, .i32 w)]) =
    some (.i32 (constrainWidthModel c w)) := Impl

-- Clamping invariant (for any valid Constraints):
theorem constrainWidth_in_bounds (c : Int64) (w : Int32)
    (h : minWidthModel c ≤ maxWidthModel c) :
    minWidthModel c ≤ constrainWidthModel c w ∧
    constrainWidthModel c w ≤ maxWidthModel c := Impl
""".trimIndent()

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene22_Workflow3ExampleScene() {
    scene(
        frameCount = 3,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val highlight = LocalHighlightColor.current.invoke()
        val codeStyle = LocalCodeStyle.current
        val monoFont = jetBrainsMono

        val kotlinCode = remember(codeStyle) {
            COMPOSE_CONSTRAINTS_KOTLIN.highlight(codeStyle, language = Language.Kotlin)
        }
        val bytecodeCode = remember(codeStyle) {
            COMPOSE_BYTECODE_LEAN.highlightLean(codeStyle)
        }
        val theoremsCode = remember(codeStyle) {
            COMPOSE_THEOREMS_LEAN.highlightLean(codeStyle)
        }

        val inactiveBorder = Color.Gray.copy(alpha = 0.55f)
        val inactiveBg = Color.White.copy(alpha = 0.04f)
        val activeBg = highlight.copy(alpha = 0.08f)

        val step = state.currentState
        val card1Border by animateColorAsState(if (step == 0) highlight else inactiveBorder)
        val card1Bg by animateColorAsState(if (step == 0) activeBg else inactiveBg)
        val card2Border by animateColorAsState(if (step == 1) highlight else inactiveBorder)
        val card2Bg by animateColorAsState(if (step == 1) activeBg else inactiveBg)
        val card3Border by animateColorAsState(if (step >= 2) highlight else inactiveBorder)
        val card3Bg by animateColorAsState(if (step >= 2) activeBg else inactiveBg)

        val codeTextStyle = TextStyle(
            fontFamily = monoFont,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        )

        SceneCaption {
            Text(
                "Real Jetpack Compose example (`androidx.compose.ui.unit.Constraints.constrainWidth`): " +
                    "Frame 0 highlights the production Kotlin (`Constraints` is a `@JvmInline value class` packing 4 variable-width bounds into a 64-bit `Long`, " +
                    "and `fastCoerceIn` is inlined by `kotlinc`). " +
                    "Frame 1 reveals and highlights the lifted JVM bytecode (two `invokestatic` calls and two conditional branches `if_icmpge` / `if_icmple`). " +
                    "Frame 2 reveals and highlights the pure Lean model (`constrainWidthModel`) and Lean JVM proofs verifying exact bytecode equivalence " +
                    "across all 64-bit `Constraints` and 32-bit `Int` inputs plus the clamping bounds invariant."
            )
        }

        Column(
            modifier = Modifier.padding(28.dp).fillMaxSize(),
        ) {
            Text(
                "Workflow 3: Verifying Compose bytecode",
                style = MaterialTheme.typography.h4,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Kotlin Source \u2192 kotlinc \u2192 .class / JVM Bytecode \u2192 Lean JVM \u2192 Proofs",
                style = MaterialTheme.typography.h6,
                color = highlight,
            )
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        backgroundColor = card1Bg,
                        border = BorderStroke(if (step == 0) 1.5.dp else 1.dp, card1Border),
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                "1. Production Kotlin (Compose UI)",
                                style = MaterialTheme.typography.subtitle2,
                                color = highlight,
                            )
                            Text(
                                text = kotlinCode,
                                style = codeTextStyle,
                            )
                        }
                    }

                    state.AnimatedVisibility(
                        visible = { it >= 1 },
                        enter = fadeIn(),
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            backgroundColor = card2Bg,
                            border = BorderStroke(if (step == 1) 1.5.dp else 1.dp, card2Border),
                            elevation = 0.dp,
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Text(
                                    "2. Lifted JVM Bytecode",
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
                }

                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = fadeIn(),
                    modifier = Modifier.weight(1.1f),
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        backgroundColor = card3Bg,
                        border = BorderStroke(if (step >= 2) 1.5.dp else 1.dp, card3Border),
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                "3. Lean Model & JVM Proofs",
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
}
