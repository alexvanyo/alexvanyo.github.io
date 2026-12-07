import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.jetBrainsMono

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene10_CurryHowardScene() {
    scene(
        frameCount = 4,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }

        SceneCaption {
            Text(
                "Anchor this for Kotlin developers: in Kotlin, `Nothing` is an uninhabited type (you can never construct a value of it). " +
                    "In Lean, a false statement like `2 + 2 = 5` is like `Nothing`, while a true statement like `Irrational (Real.sqrt 2)` " +
                    "is a type you CAN construct a value for. Constructing a value (a program) IS proving the proposition, so " +
                    "Lean compiles only if the theorems have been proved true. " +
                    "Hint at the gotcha coming later: with a small caveat around `sorry` (Lean's `TODO()` for skipped proofs) and custom axioms, which we'll cover in Gotchas!"
            )
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "Curry-Howard Correspondence",
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(48.dp))

            state.AnimatedVisibility(
                visible = { it >= 1 },
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut(),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Types", style = MaterialTheme.typography.h4)
                    Text(
                        "\u2194",
                        style = MaterialTheme.typography.h4,
                        fontFamily = jetBrainsMono,
                        color = LocalHighlightColor.current.invoke(),
                    )
                    Text("Propositions", style = MaterialTheme.typography.h4)
                }
            }

            state.AnimatedVisibility(
                visible = { it >= 2 },
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut(),
            ) {
                Row(
                    modifier = Modifier.padding(top = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Programs", style = MaterialTheme.typography.h4)
                    Text(
                        "\u2194",
                        style = MaterialTheme.typography.h4,
                        fontFamily = jetBrainsMono,
                        color = LocalHighlightColor.current.invoke(),
                    )
                    Text("Proofs", style = MaterialTheme.typography.h4)
                }
            }

            state.AnimatedVisibility(
                visible = { it >= 3 },
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 40.dp),
                ) {
                    Text(
                        "Type-checking is proof-checking",
                        style = MaterialTheme.typography.h4,
                        fontStyle = FontStyle.Italic,
                        color = LocalHighlightColor.current.invoke(),
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Lean compiles only if the theorems have been proved true",
                        style = MaterialTheme.typography.h5,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colors.onSurface.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}
