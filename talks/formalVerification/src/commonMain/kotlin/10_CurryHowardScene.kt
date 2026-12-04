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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import dev.bnorm.storyboard.StoryboardBuilder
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
                Text(
                    "Type-checking is proof-checking",
                    style = MaterialTheme.typography.h4,
                    fontStyle = FontStyle.Italic,
                    color = LocalHighlightColor.current.invoke(),
                    modifier = Modifier.padding(top = 48.dp),
                )
            }
        }
    }
}
