import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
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
        frameCount = 5,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val codeStyle = LocalCodeStyle.current
        val highlight = LocalHighlightColor.current.invoke()
        val sortedTheorem = remember(codeStyle) {
            """
                |theorem mergesort_sorted (xs : List Item) :
                |    let ys := mergesort xs
                |    ∀ i (h : i + 1 < ys.length), ys[i].key ≤ ys[i + 1].key := Impl
            """.trimMargin().highlightLean(codeStyle)
        }
        val badsortDef = remember(codeStyle) {
            "def badsort (_ : List Item) : List Item := []".highlightLean(codeStyle)
        }
        val permTheorem = remember(codeStyle) {
            """
                |theorem mergesort_permutation (xs : List Item) :
                |    ∀ x, (mergesort xs).count x = xs.count x := Impl
            """.trimMargin().highlightLean(codeStyle)
        }
        val stableTheorem = remember(codeStyle) {
            """
                |theorem mergesort_stable (xs : List Item) :
                |    ∀ k, (mergesort xs).filter (fun x => x.key == k) =
                |         xs.filter (fun x => x.key == k) := Impl
            """.trimMargin().highlightLean(codeStyle)
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                "What does \"correct\" even mean?",
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(28.dp))
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontFamily = jetBrainsMono)) {
                            append(sortedTheorem)
                        }
                    },
                    style = MaterialTheme.typography.h6,
                )
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    Text(
                        buildAnnotatedString {
                            append("Wait: ")
                            withStyle(SpanStyle(fontFamily = jetBrainsMono)) {
                                append(badsortDef)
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
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    Text(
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
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontFamily = jetBrainsMono)) {
                                append(stableTheorem)
                            }
                        },
                        style = MaterialTheme.typography.h6,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 4 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    Text(
                        "A proof is only as strong as the specification you write",
                        style = MaterialTheme.typography.h5,
                        color = highlight,
                    )
                }
            }
        }
    }
}
