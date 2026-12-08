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
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import components.BulletText
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.LocalCodeStyle
import theme.highlightLean
import theme.jetBrainsMono

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene09_MergesortSpecScene() {
    scene(
        frameCount = 4,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val codeStyle = LocalCodeStyle.current
        val sortedTheorem = remember(codeStyle) {
            """
                |theorem mergesort_sorted (xs : List Nat) :
                |    let ys := mergesort xs
                |    ∀ i (h : i + 1 < ys.length), ys[i] ≤ ys[i + 1] := Impl
            """.trimMargin().highlightLean(codeStyle)
        }
        val permTheorem = remember(codeStyle) {
            """
                |theorem mergesort_permutation (xs : List Nat) :
                |    ∀ x, (mergesort xs).count x = xs.count x := Impl
            """.trimMargin().highlightLean(codeStyle)
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                "What does \"correct\" even mean?",
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(32.dp))
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                BulletText(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontFamily = jetBrainsMono)) {
                            append(sortedTheorem)
                        }
                    },
                    style = MaterialTheme.typography.h6,
                )
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        buildAnnotatedString {
                            append("Wait: ")
                            withStyle(SpanStyle(fontFamily = jetBrainsMono)) {
                                append("fun sort(xs: List<Int>) = emptyList<Int>()")
                            }
                            append(" is ")
                            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                                append("also")
                            }
                            append(" sorted!")
                        },
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontFamily = jetBrainsMono)) {
                                append(permTheorem)
                            }
                        },
                        style = MaterialTheme.typography.h6,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "A proof is only as strong as the specification you write",
                        style = MaterialTheme.typography.h5,
                    )
                }
            }
        }
    }
}
