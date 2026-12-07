import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.LocalCodeStyle
import theme.highlightLean
import theme.jetBrainsMono

private val MERGESORT_LEAN = """
def merge : List Nat → List Nat → List Nat
  | [], ys => ys
  | xs, [] => xs
  | x :: xs, y :: ys =>
    if x ≤ y then x :: merge xs (y :: ys)
    else y :: merge (x :: xs) ys

def mergesort (xs : List Nat) : List Nat :=
  if h : xs.length ≤ 1 then xs
  else
    let mid := xs.length / 2
    merge (mergesort (xs.take mid)) (mergesort (xs.drop mid))
termination_by xs.length
""".trimIndent()

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene08_MergesortImplScene() {
    scene(
        frameCount = 3,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val codeStyle = LocalCodeStyle.current
        val monoFont = jetBrainsMono
        val highlightedCode = remember(codeStyle) { MERGESORT_LEAN.highlightLean(codeStyle) }

        SceneCaption {
            Text(
                "Compiles verbatim in pure Lean 4.34 with zero imports (#eval mergesort [5,2,9,1,5,6] = [1,2,5,5,6,9]). " +
                    "Point out pattern matching on List, pure/total semantics, and how `termination_by xs.length` " +
                    "lets Lean automatically verify that recursive calls strictly shrink the list."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("From math to code: Mergesort"),
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(20.dp))

            Text(
                text = highlightedCode,
                style = TextStyle(
                    fontFamily = monoFont,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                ),
            )

            Spacer(Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("Pure, total functions: every input halts and returns a value, with no side effects or exceptions"),
                        style = MaterialTheme.typography.h6,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated(
                            buildAnnotatedString {
                                append("Termination checking: ")
                                withStyle(SpanStyle(fontFamily = monoFont)) {
                                    append("termination_by xs.length")
                                }
                                append(" proves recursion always halts")
                            }
                        ),
                        style = MaterialTheme.typography.h6,
                        color = LocalHighlightColor.current.invoke(),
                    )
                }
            }
        }
    }
}
