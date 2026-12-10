import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import components.BulletText
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.jetBrainsMono

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene21_1_Workflow3TheoryScene() {
    scene(
        frameCount = 5,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val highlight = LocalHighlightColor.current.invoke()

        SceneCaption {
            Text(
                "Theoretical foundation for Workflow 3: JVM bytecode is a self-contained description of what " +
                    "a program will do post-compilation (after kotlinc desugaring, inlining, and lowering). " +
                    "If we implement a JVM interpreter in Lean (a Lean JVM), then running bytecode is just a " +
                    "pure Lean function we can write theorems about."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                "What is a Lean JVM?",
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(24.dp))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "JVM bytecode is a concrete description of what a program will do post-compilation",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "If we write a JVM interpreter in Lean (a Lean JVM), bytecode execution becomes a pure Lean function",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "We can then state and prove theorems directly about how that bytecode behaves for all inputs",
                        style = MaterialTheme.typography.h5,
                        color = highlight,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            state.AnimatedVisibility(
                visible = { it >= 4 },
                enter = expandVertically(expandFrom = Alignment.Top),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        backgroundColor = Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.5.dp, Color.Gray.copy(alpha = 0.6f)),
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                "JVM Bytecode",
                                style = MaterialTheme.typography.h6,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "Post-compilation spec",
                                style = MaterialTheme.typography.caption,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    Text(
                        "\u2192",
                        style = MaterialTheme.typography.h4,
                        fontFamily = jetBrainsMono,
                        color = highlight,
                    )

                    Card(
                        modifier = Modifier.weight(1.15f),
                        shape = RoundedCornerShape(10.dp),
                        backgroundColor = highlight.copy(alpha = 0.10f),
                        border = BorderStroke(1.5.dp, highlight),
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                "Lean JVM",
                                style = MaterialTheme.typography.h6,
                                fontWeight = FontWeight.Bold,
                                color = highlight,
                            )
                            Text(
                                "JVM interpreter written in Lean",
                                style = MaterialTheme.typography.caption,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    Text(
                        "\u2192",
                        style = MaterialTheme.typography.h4,
                        fontFamily = jetBrainsMono,
                        color = highlight,
                    )

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        backgroundColor = Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.5.dp, Color.Gray.copy(alpha = 0.6f)),
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                "Formal Proofs",
                                style = MaterialTheme.typography.h6,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "Validated bytecode behavior",
                                style = MaterialTheme.typography.caption,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}
