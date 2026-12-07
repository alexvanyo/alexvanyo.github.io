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
                "Gotcha #4: Bad axioms & trust escapes. A single unchecked `axiom`, `sorry`, `unsafe`, or " +
                    "`@[implemented_by]` (which swaps in unchecked runtime code) can silently invalidate a whole proof tree. " +
                    "Even `native_decide` introduces `Lean.ofReduceBool` (executing compiled code instead of having the small " +
                    "kernel step through the proof). Always verify `#print axioms` in CI and allow only Lean's 3 standard axioms: " +
                    "`propext`, `Classical.choice`, and `Quot.sound`."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("Gotcha 4: Bad axioms & trust escapes"),
                style = MaterialTheme.typography.h4,
            )
            Spacer(Modifier.height(14.dp))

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
                        fontSize = 12.5.sp,
                        lineHeight = 17.5.sp,
                    ),
                    modifier = Modifier.padding(12.dp),
                )
            }

            Spacer(Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                append(" (unchecked runtime swap) silently bypass the kernel")
                            }
                        ),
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
                                withStyle(SpanStyle(fontFamily = monoFont)) { append("native_decide") }
                                append(" executes compiled code instead of stepping through the kernel")
                            }
                        ),
                        style = MaterialTheme.typography.h6,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Defend in CI with ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("#print axioms") }
                                    append(" and allow only Lean's 3 standard axioms:")
                                }
                            ),
                            style = MaterialTheme.typography.h6,
                            color = highlight,
                        )
                        Column(
                            modifier = Modifier.padding(start = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            BulletText(
                                llmGenerated(
                                    buildAnnotatedString {
                                        withStyle(SpanStyle(fontFamily = monoFont)) { append("propext") }
                                        append(": propositional extensionality (")
                                        withStyle(SpanStyle(fontFamily = monoFont)) { append("(p \u2194 q) \u2192 p = q") }
                                        append(")")
                                    }
                                ),
                                style = MaterialTheme.typography.body1,
                                bulletGap = 8.dp,
                            )
                            BulletText(
                                llmGenerated(
                                    buildAnnotatedString {
                                        withStyle(SpanStyle(fontFamily = monoFont)) { append("Classical.choice") }
                                        append(": axiom of choice (enables classical logic & excluded middle)")
                                    }
                                ),
                                style = MaterialTheme.typography.body1,
                                bulletGap = 8.dp,
                            )
                            BulletText(
                                llmGenerated(
                                    buildAnnotatedString {
                                        withStyle(SpanStyle(fontFamily = monoFont)) { append("Quot.sound") }
                                        append(": quotient soundness (equivalent elements map to equal quotients)")
                                    }
                                ),
                                style = MaterialTheme.typography.body1,
                                bulletGap = 8.dp,
                            )
                        }
                    }
                }
            }
        }
    }
}
