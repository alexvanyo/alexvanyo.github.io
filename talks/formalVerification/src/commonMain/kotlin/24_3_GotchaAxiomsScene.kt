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
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.LocalCodeStyle
import theme.highlightLean
import theme.jetBrainsMono

private val BAD_AXIOMS_LEAN = """
axiom fast_path_ok : ∀ x, check x = true     -- unchecked assumption!
theorem quick : check 42 = true := by native_decide  -- trusts compiler!

-- Always audit in CI:
#print axioms my_theorem
-- 'my_theorem' depends on axioms: [propext, Classical.choice, Quot.sound]
""".trimIndent()

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene24_3_GotchaAxiomsScene() {
    scene(
        frameCount = 4,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val codeStyle = LocalCodeStyle.current
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono

        val code = remember(codeStyle) { BAD_AXIOMS_LEAN.highlightLean(codeStyle) }

        SceneCaption {
            Text(
                "Gotcha #2: Bad axioms & trust escapes. A single unchecked `axiom`, `sorry`, `unsafe`, or " +
                    "`@[implemented_by]` can silently invalidate a whole proof tree. Even `native_decide` introduces " +
                    "`Lean.ofReduceBool` (trusting the compiler/runtime rather than the small kernel). " +
                    "Always verify `#print axioms` in CI and allow only Lean's 3 standard axioms."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("Gotcha 2: Bad axioms & trust escapes"),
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
                        llmGenerated(
                            buildAnnotatedString {
                                append("Custom ")
                                withStyle(SpanStyle(fontFamily = monoFont)) { append("axiom") }
                                append(", ")
                                withStyle(SpanStyle(fontFamily = monoFont)) { append("sorry") }
                                append(", ")
                                withStyle(SpanStyle(fontFamily = monoFont)) { append("unsafe") }
                                append(", or ")
                                withStyle(SpanStyle(fontFamily = monoFont)) { append("@[implemented_by]") }
                                append(" silently bypass the kernel")
                            }
                        ),
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated(
                            buildAnnotatedString {
                                withStyle(SpanStyle(fontFamily = monoFont)) { append("native_decide") }
                                append(" trusts the compiler & runtime instead of kernel reduction")
                            }
                        ),
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated(
                            buildAnnotatedString {
                                append("Defend in CI with ")
                                withStyle(SpanStyle(fontFamily = monoFont)) { append("#print axioms") }
                                append(" \u2014 allow only Lean's 3 standard axioms")
                            }
                        ),
                        style = MaterialTheme.typography.h5,
                        color = highlight,
                    )
                }
            }
        }
    }
}
