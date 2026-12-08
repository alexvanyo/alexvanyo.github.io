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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import components.BulletLatexText
import components.LatexText
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene06_Sqrt2EnglishScene() {
    scene(
        frameCount = 8,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            LatexText(
                text = $$"""$\sqrt{2}$ is irrational: English""",
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletLatexText(
                        text = $$"""Suppose not. That is, suppose $\sqrt{2}$ is rational, therefore $\sqrt{2} = \frac{p}{q}$ where $p$ and $q$ are integers, $q \ne 0$, and they don't share any factors except $1$""",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletLatexText(
                        text = $$"""Multiply and square both sides: $2q^2 = p^2$""",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletLatexText(
                        text = $$"""So $p^2$ is even, which means $p$ is even: $p = 2k$""",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 4 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletLatexText(
                        text = $$"""Substitute back: $2q^2 = 4k^2 \implies q^2 = 2k^2$""",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 5 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletLatexText(
                        text = $$"""So $q^2$ is even, which means $q$ is even""",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 6 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletLatexText(
                        text = $$"""Therefore, $p$ and $q$ are both divisible by $2$""",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 7 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletLatexText(
                        text = $$"""Contradiction since $p$ and $q$ don't share any factors except $1$, therefore $\sqrt{2}$ is irrational""",
                        style = MaterialTheme.typography.h5,
                        color = LocalHighlightColor.current.invoke(),
                    )
                }
            }
        }
    }
}
