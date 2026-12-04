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
import androidx.compose.ui.unit.dp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene03_TrustToolboxScene() {
    scene(
        frameCount = 5,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("How do we usually trust a black box?"),
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(32.dp))
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                BulletText(
                    llmGenerated("Types & signatures \u2014 compile-time shape"),
                    style = MaterialTheme.typography.h5,
                )
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("Unit tests \u2014 specific point examples"),
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("Property-based tests \u2014 sampled inputs"),
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("Code review & documentation \u2014 human effort"),
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 4 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("Formal verification \u2014 machine-checked proofs for all inputs"),
                        style = MaterialTheme.typography.h5,
                        color = LocalHighlightColor.current.invoke(),
                    )
                }
            }
        }
    }
}
