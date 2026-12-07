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
fun StoryboardBuilder.Scene24_5_GotchaLanguageSemanticsScene() {
    scene(
        frameCount = 4,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono
        val card2Alpha by animateFloatAsState(if (state.currentState >= 1) 1f else 0f)
        val card3Alpha by animateFloatAsState(if (state.currentState >= 2) 1f else 0f)

        SceneCaption {
            Text(
                "Gotcha #6: Specific language semantics. Even once you model fixed-width types, subtle language " +
                    "differences still bite: integer division rounding (JVM truncates toward zero: `-3 / 2 == -1`, " +
                    "while Lean's default `Int.ediv` floors toward -∞: `-2`), unsigned operations (`shr` vs. `ushr`, " +
                    "shift-count masking `& 31`), and modulo (`-7 % 3 == -1` in Kotlin vs. `2` in Lean's `Int.emod`)."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("Gotcha 6: Specific language semantics"),
                style = MaterialTheme.typography.h4,
            )
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Card(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    shape = RoundedCornerShape(8.dp),
                    backgroundColor = Color.White.copy(alpha = 0.04f),
                    border = BorderStroke(1.dp, highlight.copy(alpha = 0.7f)),
                    elevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            llmGenerated("Rounding"),
                            style = MaterialTheme.typography.h6,
                            color = highlight,
                        )
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("JVM truncates toward 0: ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("-3 / 2 == -1") }
                                }
                            ),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Lean ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("Int.ediv") }
                                    append(" floors: ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("-3 / 2 = -2") }
                                }
                            ),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                        BulletText(
                            llmGenerated("Float rounding modes (half-even vs. truncation)"),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer { alpha = card2Alpha },
                    shape = RoundedCornerShape(8.dp),
                    backgroundColor = Color.White.copy(alpha = 0.04f),
                    border = BorderStroke(1.dp, highlight.copy(alpha = 0.7f)),
                    elevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            llmGenerated("Unsigned operations"),
                            style = MaterialTheme.typography.h6,
                            color = highlight,
                        )
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Sign-extending ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("shr") }
                                    append(" vs. zero-filling ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("ushr") }
                                }
                            ),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("JVM masks shift amounts (")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("1 shl 32 == 1") }
                                    append(")")
                                }
                            ),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                        BulletText(
                            llmGenerated("Signed vs. unsigned comparisons & widening casts"),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer { alpha = card3Alpha },
                    shape = RoundedCornerShape(8.dp),
                    backgroundColor = Color.White.copy(alpha = 0.04f),
                    border = BorderStroke(1.dp, highlight.copy(alpha = 0.7f)),
                    elevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            llmGenerated("Modulo"),
                            style = MaterialTheme.typography.h6,
                            color = highlight,
                        )
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Kotlin ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("%") }
                                    append(" is remainder: ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("-7 % 3 == -1") }
                                }
                            ),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Lean ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("Int.emod") }
                                    append(" is non-negative: ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("-7 % 3 = 2") }
                                }
                            ),
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                        BulletText(
                            llmGenerated(
                                buildAnnotatedString {
                                    append("Use ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("Int.tdiv") }
                                    append(" / ")
                                    withStyle(SpanStyle(fontFamily = monoFont)) { append("Int.tmod") }
                                    append(" to match JVM")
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
                visible = { it >= 3 },
                enter = expandVertically(expandFrom = Alignment.Top),
            ) {
                BulletText(
                    llmGenerated("Match the target language's exact operator semantics, or you're verifying a different language"),
                    style = MaterialTheme.typography.h6,
                    color = highlight,
                )
            }
        }
    }
}
