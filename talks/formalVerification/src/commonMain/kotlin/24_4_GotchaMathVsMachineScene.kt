import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.jetBrainsMono

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene24_4_GotchaMathVsMachineScene() {
    scene(
        frameCount = 3,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono
        val rightCardAlpha by animateFloatAsState(if (state.currentState >= 1) 1f else 0f)

        SceneCaption {
            Text(
                "Gotcha #3: Proving properties about idealized mathematical numbers (Nat, Int, Real, Rat) when " +
                    "production Kotlin/JVM code runs on fixed-width Int/Long and IEEE 754 Float/Double. " +
                    "Classic examples: binary search `(lo + hi) / 2` overflows 32-bit Int even though it's trivial to prove " +
                    "in Nat; Lean's Nat subtraction truncates `3 - 5 = 0`; and IEEE 754 floats break associativity and equality (`NaN != NaN`)."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("Gotcha 3: Ideal math vs. machine numbers"),
                style = MaterialTheme.typography.h4,
            )
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Card(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    shape = RoundedCornerShape(8.dp),
                    backgroundColor = Color.White.copy(alpha = 0.04f),
                    border = BorderStroke(1.dp, highlight.copy(alpha = 0.7f)),
                    elevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            llmGenerated("Nat / Int  vs.  32-bit Int / 64-bit Long"),
                            style = MaterialTheme.typography.h6,
                            color = highlight,
                        )
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Silent overflow: ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) {
                                        append("Int.MAX_VALUE + 1 == Int.MIN_VALUE")
                                    }
                                }
                            ),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Edge cases: ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) {
                                        append("Int.MIN_VALUE.absoluteValue < 0")
                                    }
                                }
                            ),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Lean's ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("Nat") }
                                    append(" subtraction truncates: ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("3 - 5 = 0") }
                                }
                            ),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer { alpha = rightCardAlpha },
                    shape = RoundedCornerShape(8.dp),
                    backgroundColor = Color.White.copy(alpha = 0.04f),
                    border = BorderStroke(1.dp, highlight.copy(alpha = 0.7f)),
                    elevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            llmGenerated("Real / Rat  vs.  IEEE 754 Float / Double"),
                            style = MaterialTheme.typography.h6,
                            color = highlight,
                        )
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Rounding error: ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("0.1 + 0.2 != 0.3") }
                                }
                            ),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Not associative: ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) {
                                        append("(a + b) + c != a + (b + c)")
                                    }
                                }
                            ),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Special values: ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) {
                                        append("NaN != NaN, -0.0, Infinity")
                                    }
                                }
                            ),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            state.AnimatedVisibility(
                visible = { it >= 2 },
                enter = expandVertically(expandFrom = Alignment.Top),
            ) {
                BulletText(
                    llmGenerated(
                        buildAnnotatedString {
                            append("Model fixed-width types (")
                            withStyle(SpanStyle(fontFamily = monoFont)) { append("Int32, Int64, BitVec") }
                            append(") explicitly \u2014 proofs over unbounded math don't automatically survive machine arithmetic")
                        }
                    ),
                    style = MaterialTheme.typography.h6,
                    color = highlight,
                )
            }
        }
    }
}
