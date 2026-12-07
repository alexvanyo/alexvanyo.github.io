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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.jetBrainsMono

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene18_Workflow2PerfLoopScene() {
    scene(
        frameCount = 5,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }

        SceneCaption {
            Text(
                "Clarify the workflow: we iterated on tricky bit-twiddling in Lean with the custom Kotlin backend until " +
                    "both the benchmarks and the complete Lean proofs passed, then applied those exact proven algorithmic " +
                    "optimizations in idiomatic AndroidX Kotlin (`aosp/4335656` and `aosp/4358867`)."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("Optimizing with a safety net"),
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                llmGenerated("Benchmark \u2192 Optimize tricky algorithm / bit-twiddling \u2192 Re-prove correctness"),
                style = MaterialTheme.typography.h5,
                color = LocalHighlightColor.current.invoke(),
            )
            Spacer(Modifier.height(24.dp))
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("Single-pass insertion probing: eliminates redundant second probe pass"),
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
                                append("Mask-free shift in ")
                                withStyle(SpanStyle(fontFamily = jetBrainsMono)) { append("group()") }
                                append(": ")
                                withStyle(SpanStyle(fontFamily = jetBrainsMono)) { append("((hi shl 1) shl b.inv())") }
                                append(" \u2192 ARM64 ")
                                withStyle(SpanStyle(fontFamily = jetBrainsMono)) { append("mvn") }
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
                        llmGenerated("Hoisted H2 pattern replication & branchless metadata clone mirroring"),
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 4 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Vectorized bitmask iteration (")
                                    withStyle(SpanStyle(fontFamily = jetBrainsMono)) {
                                        append("countTrailingZeroBits() ushr 3")
                                    }
                                    append(")")
                                }
                            ),
                            style = MaterialTheme.typography.h5,
                        )
                        Text(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Merged in AndroidX: ")
                                    withLink(
                                        LinkAnnotation.Url("https://android-review.googlesource.com/c/platform/frameworks/support/+/4358867")
                                    ) { append("aosp/4358867") }
                                    append(" & ")
                                    withLink(
                                        LinkAnnotation.Url("https://android-review.googlesource.com/c/platform/frameworks/support/+/4335656")
                                    ) { append("aosp/4335656") }
                                }
                            ),
                            style = MaterialTheme.typography.body1,
                        )
                    }
                }
            }
        }
    }
}
