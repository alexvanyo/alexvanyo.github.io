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
import theme.jetBrainsMono

private val PARANOID_CHECK_CLI = """
# lake (Lean's build tool) rechecks exported proofs with independent kernels (v4.35+):
$ lake check             # leanchecker in a bubblewrap sandbox
$ lake check --paranoid  # cross-checks all bundled independent kernels!
""".trimIndent()

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene24_6_GotchaBugsInLeanScene() {
    scene(
        frameCount = 4,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono

        SceneCaption {
            Text(
                "Gotcha #1: Bugs in Lean itself. Emphasize up front that this is very unlikely at this point! " +
                    "Mention the July 2026 fake 'disproof of the Collatz conjecture' (`CollatzLean`): an AI-assisted, " +
                    "`sorry`-free proof exploited a kernel soundness bug in nested inductive types (Lean #14576) to derive `False`. " +
                    "Lean devs patched it in #14577 within one hour, and incidents like it motivated `lake check --paranoid` " +
                    "(v4.35+), which exports proof terms and rechecks them across multiple independent, more paranoid kernels: " +
                    "`leanchecker-paranoid` (memory-hardened allocator), `nanoda` (Rust), `lean4lean` (written in Lean), " +
                    "`con-leche` (verified in Lean), and `con-ron`."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("Gotcha 1: Bugs in Lean itself"),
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
                    text = PARANOID_CHECK_CLI,
                    style = TextStyle(
                        fontFamily = monoFont,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    ),
                    modifier = Modifier.padding(14.dp),
                )
            }

            Spacer(Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("Lean's reference kernel is small, but it's still C++ code in your Trusted Computing Base, so soundness & memory bugs happen"),
                        style = MaterialTheme.typography.h6,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BulletText(
                            llmGenerated("Defense: independent, more paranoid kernels check exported proof terms:"),
                            style = MaterialTheme.typography.h6,
                        )
                        Column(
                            modifier = Modifier.padding(start = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            BulletText(
                                llmGenerated(
                                    buildAnnotatedString {
                                        withStyle(SpanStyle(fontFamily = monoFont)) { append("leanchecker-paranoid") }
                                        append(": official kernel with a memory-hardened allocator")
                                    }
                                ),
                                style = MaterialTheme.typography.body1,
                                bulletGap = 8.dp,
                            )
                            BulletText(
                                llmGenerated(
                                    buildAnnotatedString {
                                        withStyle(SpanStyle(fontFamily = monoFont)) { append("nanoda") }
                                        append(" (Rust), ")
                                        withStyle(SpanStyle(fontFamily = monoFont)) { append("lean4lean") }
                                        append(" (Lean), ")
                                        withStyle(SpanStyle(fontFamily = monoFont)) { append("con-leche") }
                                        append(" (formally verified in Lean) & ")
                                        withStyle(SpanStyle(fontFamily = monoFont)) { append("con-ron") }
                                    }
                                ),
                                style = MaterialTheme.typography.body1,
                                bulletGap = 8.dp,
                            )
                        }
                    }
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated(
                            buildAnnotatedString {
                                append("Run ")
                                withStyle(SpanStyle(fontFamily = monoFont)) { append("lake check --paranoid") }
                                append(": a proof is accepted only when every independent kernel agrees")
                            }
                        ),
                        style = MaterialTheme.typography.h6,
                        color = highlight,
                    )
                }
            }
        }
    }
}
