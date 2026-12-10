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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import components.BulletText
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.jetBrainsMono

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene11_TheoremVsProofTCBScene() {
    scene(
        frameCount = 5,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }

        SceneCaption {
            Text(
                "Now that the previous slide introduced the Trusted Computing Base, break down exactly what is inside it " +
                    "(and what isn't): the theorem statement, Lean's own Trusted Computing Base (small kernel + standard axioms, " +
                    "0 `sorry` (Lean's `TODO()` for skipped proofs), and whatever bridges Lean to Kotlin. " +
                    "Crucially, the proof body itself is NOT in the Trusted Computing Base."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                "What's in the Trusted Computing Base?",
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(32.dp))
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "The theorem statements (the spec you review and trust)",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        buildAnnotatedString {
                            append("The Lean Trusted Computing Base: Lean's small kernel + standard axioms\n(0 ")
                            withStyle(SpanStyle(fontFamily = jetBrainsMono)) {
                                append("sorry")
                            }
                            append(")")
                        },
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "The connection between Lean and Kotlin",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 4 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                                append("Not")
                            }
                            append(" the proof body: you do not have to trust (or even read) it")
                        },
                        style = MaterialTheme.typography.h5,
                        color = LocalHighlightColor.current.invoke(),
                    )
                }
            }
        }
    }
}
