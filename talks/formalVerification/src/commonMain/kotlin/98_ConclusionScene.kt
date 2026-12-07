import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.jetBrainsMono

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene98_ConclusionScene() {
    scene(
        frameCount = 3,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val highlight = LocalHighlightColor.current.invoke()

        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "We can prove code correct",
                style = MaterialTheme.typography.h3,
                textAlign = TextAlign.Center,
            )

            state.AnimatedVisibility(
                visible = { it >= 1 },
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut(),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "\u2193",
                        style = MaterialTheme.typography.h4,
                        fontFamily = jetBrainsMono,
                        color = highlight,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "We can make provably correct changes",
                        style = MaterialTheme.typography.h3,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            state.AnimatedVisibility(
                visible = { it >= 2 },
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut(),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "\u2193",
                        style = MaterialTheme.typography.h4,
                        fontFamily = jetBrainsMono,
                        color = highlight,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "We can iteratively change\nprovably correct codebases",
                        style = MaterialTheme.typography.h3,
                        color = highlight,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
