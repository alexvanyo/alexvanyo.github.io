import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene12_1_BeyondOneTimeProofsScene() {
    scene(
        frameCount = 3,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val highlight = LocalHighlightColor.current.invoke()
        val mutedBorder = Color.Gray.copy(alpha = 0.45f)
        val mutedText = MaterialTheme.colors.onSurface.copy(alpha = 0.78f)

        SceneCaption {
            Text(
                "Pause before jumping into workflows to reframe what formal verification is actually for. " +
                    "People usually imagine formal verification as a one-time audit on frozen code: prove it once, then never dare touch it again. " +
                    "When LLMs can update proof bodies quickly and the proof body isn't in the Trusted Computing Base, proofs become something much better: " +
                    "a living safety net that unlocks fearless, iterative changes to real codebases."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("Not just a one-time audit"),
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Card(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    shape = RoundedCornerShape(10.dp),
                    backgroundColor = Color.White.copy(alpha = 0.03f),
                    border = BorderStroke(1.dp, mutedBorder),
                    elevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            llmGenerated("One-time correctness validation"),
                            style = MaterialTheme.typography.h5,
                            fontWeight = FontWeight.Medium,
                            color = mutedText,
                        )
                        BulletText(
                            llmGenerated("Write code once, freeze it, spend months proving it"),
                            style = MaterialTheme.typography.h6,
                            color = mutedText,
                        )
                        BulletText(
                            llmGenerated("Afraid to refactor or optimize because proofs break"),
                            style = MaterialTheme.typography.h6,
                            color = mutedText,
                        )
                        BulletText(
                            llmGenerated("Only practical for static, rarely changing systems"),
                            style = MaterialTheme.typography.h6,
                            color = mutedText,
                        )
                    }
                }

                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = fadeIn(),
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                ) {
                    Card(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(10.dp),
                        backgroundColor = highlight.copy(alpha = 0.08f),
                        border = BorderStroke(1.5.dp, highlight),
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(
                                llmGenerated("Iterative changes with proofs"),
                                style = MaterialTheme.typography.h5,
                                fontWeight = FontWeight.Medium,
                                color = highlight,
                            )
                            BulletText(
                                llmGenerated("Keep the theorem (spec) fixed as a permanent contract"),
                                style = MaterialTheme.typography.h6,
                            )
                            BulletText(
                                llmGenerated("Refactor, simplify, or optimize the implementation freely"),
                                style = MaterialTheme.typography.h6,
                            )
                            BulletText(
                                llmGenerated("Re-prove on every change: Lean catches regressions mechanically"),
                                style = MaterialTheme.typography.h6,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            state.AnimatedVisibility(
                visible = { it >= 2 },
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
            ) {
                Text(
                    llmGenerated("Proofs turn from a one-time stamp into a living safety net for changing code"),
                    style = MaterialTheme.typography.h5,
                    color = highlight,
                )
            }
        }
    }
}
