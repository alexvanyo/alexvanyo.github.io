import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import components.BulletText
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.LocalCodeStyle
import theme.highlightLean
import theme.jetBrainsMono

private val FAILING_CLOSED_LEAN = """
#eval 5 / 0                     -- 0  (no exception!)
#eval (3 : Nat) - 5             -- 0  (truncating subtraction!)

theorem div_zero (x : Nat) : x / 0 = 0 := Impl
theorem average_nonneg (sum count : Nat) : sum / count ≥ 0 := Impl
-- Proves cleanly even when count = 0!
""".trimIndent()

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene24_2b_GotchaFailingClosedScene() {
    scene(
        frameCount = 4,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val codeStyle = LocalCodeStyle.current
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono

        val code = remember(codeStyle) { FAILING_CLOSED_LEAN.highlightLean(codeStyle) }

        SceneCaption {
            Text(
                "Gotcha #3: Failing closed vs. Lean 4's total functions. In Kotlin/JVM, dividing by zero throws " +
                    "`ArithmeticException` (failing closed). In Lean 4, every function must be total, so `x / 0 = 0` " +
                    "by definition! A theorem can succeed silently for `count = 0` while production Kotlin crashes."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                "Gotcha 3: \"Failing closed\" & total functions",
                style = MaterialTheme.typography.h4,
            )
            Spacer(Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                backgroundColor = highlight.copy(alpha = 0.08f),
                border = BorderStroke(1.5.dp, highlight),
                elevation = 0.dp,
            ) {
                Text(
                    text = code,
                    style = TextStyle(
                        fontFamily = monoFont,
                        fontSize = 13.sp,
                        lineHeight = 18.5.sp,
                    ),
                    modifier = Modifier.padding(14.dp),
                )
            }

            Spacer(Modifier.height(18.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "Lean functions are total: every input returns a value, with no runtime exceptions",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        buildAnnotatedString {
                            append("Lean doesn't \"fail closed\" as you might expect: ")
                            withStyle(SpanStyle(fontFamily = monoFont)) { append("x / 0 = 0") }
                            append(" by definition")
                        },
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        buildAnnotatedString {
                            append("Your proof may rely on ")
                            withStyle(SpanStyle(fontFamily = monoFont)) { append("x / 0 = 0") }
                            append(" while Kotlin/JVM throws, so prove ")
                            withStyle(SpanStyle(fontFamily = monoFont)) { append("denom \u2260 0") }
                            append(" explicitly")
                        },
                        style = MaterialTheme.typography.h5,
                        color = highlight,
                    )
                }
            }
        }
    }
}
