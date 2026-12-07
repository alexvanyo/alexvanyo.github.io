import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene97_QuestionScene2() {
    scene(
        frameCount = 3,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated(
                    "If you had a function whose internals you couldn't see whatsoever,\n" +
                        "what would you want in place to trust what it does?"
                ),
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(48.dp))

            state.AnimatedVisibility(
                visible = { it >= 1 },
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Row {
                    Text(
                        llmGenerated("Answer: "),
                        style = MaterialTheme.typography.h4,
                    )
                    state.AnimatedVisibility(
                        visible = { it >= 2 },
                        enter = fadeIn() + expandHorizontally(),
                        exit = fadeOut() + shrinkHorizontally(),
                    ) {
                        Text(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("A clear specification you trust, a machine-checked proof over a Trusted Computing Base you ")
                                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                                        append("understand")
                                    }
                                    append(", and tests & benchmarks for everything outside it")
                                }
                            ),
                            style = MaterialTheme.typography.h4,
                        )
                    }
                }
            }
        }
    }
}
