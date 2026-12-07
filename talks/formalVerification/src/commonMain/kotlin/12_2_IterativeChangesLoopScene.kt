import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import components.Arrow
import components.BulletText
import components.LayoutCoordinatesHolder
import components.LineCanvas
import components.LineEnd
import components.layoutCoordinates
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.PROOF_IMPL_STYLE
import theme.jetBrainsMono

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene12_2_IterativeChangesLoopScene() {
    scene(
        frameCount = 4,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono

        val step1Box = remember { LayoutCoordinatesHolder() }
        val step2Box = remember { LayoutCoordinatesHolder() }
        val step3Box = remember { LayoutCoordinatesHolder() }
        val step4Box = remember { LayoutCoordinatesHolder() }

        SceneCaption {
            Text(
                "Connect this directly back to the opening thought experiment ('code you can't read or understand') " +
                    "and forward to the conclusion ('iteratively change provably correct codebases'). " +
                    "Because the spec stays fixed and Lean mechanically checks the updated proof body (`Impl`), " +
                    "you or an AI agent can iterate aggressively on optimizations and refactors while reviewers focus only on the spec and Trusted Computing Base."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("Making provably correct changes"),
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(24.dp))

            Box(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val steps: List<Pair<LayoutCoordinatesHolder, Pair<String, AnnotatedString>>> = listOf(
                        step1Box to ("1. Hold spec fixed" to AnnotatedString("Theorem & invariants")),
                        step2Box to ("2. Change code" to AnnotatedString("Refactor or optimize")),
                        step3Box to (
                            "3. Re-prove" to buildAnnotatedString {
                                append("Agent updates ")
                                withStyle(PROOF_IMPL_STYLE.copy(fontFamily = monoFont)) {
                                    append("Impl")
                                }
                            }
                        ),
                        step4Box to ("4. Ship & repeat" to AnnotatedString("Kernel verifies change")),
                    )

                    steps.forEachIndexed { idx, (holder, content) ->
                        val isHighlighted = idx == 1 || idx == 2
                        Card(
                            modifier = Modifier.weight(1f).fillMaxHeight().layoutCoordinates(holder),
                            shape = RoundedCornerShape(10.dp),
                            backgroundColor = if (isHighlighted) highlight.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.04f),
                            border = BorderStroke(
                                width = if (isHighlighted) 1.5.dp else 1.dp,
                                color = if (isHighlighted) highlight else highlight.copy(alpha = 0.45f),
                            ),
                            elevation = 0.dp,
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp).fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                            ) {
                                Text(
                                    text = llmGenerated(content.first),
                                    style = MaterialTheme.typography.subtitle1,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isHighlighted) highlight else MaterialTheme.colors.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = content.second,
                                    style = MaterialTheme.typography.body2,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                LineCanvas(
                    lines = listOfNotNull(
                        if (step1Box.coordinates != null && step2Box.coordinates != null) {
                            Arrow(
                                start = step1Box,
                                startAlignment = Alignment.CenterEnd,
                                end = step2Box,
                                endAlignment = Alignment.CenterStart,
                                color = highlight,
                                head = LineEnd.Triangle(size = 12.dp, color = highlight),
                            )
                        } else null,
                        if (step2Box.coordinates != null && step3Box.coordinates != null) {
                            Arrow(
                                start = step2Box,
                                startAlignment = Alignment.CenterEnd,
                                end = step3Box,
                                endAlignment = Alignment.CenterStart,
                                color = highlight,
                                head = LineEnd.Triangle(size = 12.dp, color = highlight),
                            )
                        } else null,
                        if (step3Box.coordinates != null && step4Box.coordinates != null) {
                            Arrow(
                                start = step3Box,
                                startAlignment = Alignment.CenterEnd,
                                end = step4Box,
                                endAlignment = Alignment.CenterStart,
                                color = highlight,
                                head = LineEnd.Triangle(size = 12.dp, color = highlight),
                            )
                        } else null,
                    ),
                    modifier = Modifier.matchParentSize(),
                )
            }

            Spacer(Modifier.height(28.dp))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("Fearless optimization & refactoring: prove a fast, tricky rewrite matches a simple reference"),
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("Safe agentic iteration: let agents attempt bold changes; only verified changes pass"),
                        style = MaterialTheme.typography.h5,
                        color = highlight,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("Low review burden: reviewers check the spec and Trusted Computing Base, not the proof body"),
                        style = MaterialTheme.typography.h5,
                    )
                }
            }
        }
    }
}
