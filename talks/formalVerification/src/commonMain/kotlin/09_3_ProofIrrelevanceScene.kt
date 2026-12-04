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
import androidx.compose.ui.text.TextStyle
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

private val TIMSORT_SPEC_LEAN = """
theorem timsort_correct (xs : List Nat) :
    Sorted (timsort xs) ∧ Perm xs (timsort xs) := by
  -- ... hundreds of lines of run-stack invariants & case analysis ...
""".trimIndent()

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene09_3_ProofIrrelevanceScene() {
    scene(
        frameCount = 4,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val codeStyle = LocalCodeStyle.current
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono

        val specCode = remember(codeStyle) { TIMSORT_SPEC_LEAN.highlightLean(codeStyle) }

        SceneCaption {
            Text(
                "Once Timsort is fixed and proved correct, its proof is vastly larger and harder than mergesort's. " +
                    "That's the payoff of proof irrelevance in Lean (∀ {P : Prop} (h1 h2 : P), h1 = h2): " +
                    "if you read and understand what `timsort_correct` claims, you never need to read or care about " +
                    "the proof body — Lean checks it mechanically and erases it completely at runtime."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("Proof irrelevance"),
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                backgroundColor = highlight.copy(alpha = 0.08f),
                border = BorderStroke(1.5.dp, highlight),
                elevation = 0.dp,
            ) {
                Text(
                    text = specCode,
                    style = TextStyle(
                        fontFamily = monoFont,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                    ),
                    modifier = Modifier.padding(20.dp),
                )
            }

            Spacer(Modifier.height(28.dp))

            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("Proving Timsort correct is far harder than mergesort"),
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("You don't need to care about the proof if you know what is being proved"),
                        style = MaterialTheme.typography.h5,
                        color = highlight,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("In Lean 4, all proofs of a Prop are indistinguishable and erased at runtime"),
                        style = MaterialTheme.typography.h5,
                    )
                }
            }
        }
    }
}
