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
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import components.Arrow
import components.BulletText
import components.LayoutCoordinatesHolder
import components.LineCanvas
import components.layoutCoordinates
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene18_1_Workflow2BackToKotlinScene() {
    scene(
        frameCount = 4,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val highlight = LocalHighlightColor.current.invoke()
        val leanBox = remember { LayoutCoordinatesHolder() }
        val kotlinBox = remember { LayoutCoordinatesHolder() }

        SceneCaption {
            Text(
                "Make an important clarification before showing the benchmark numbers: " +
                    "we used the experimental Lean-to-Kotlin compiler to iterate, prove, and benchmark the optimizations in Lean, " +
                    "and then reapplied every single proven optimization back to the direct Kotlin sources in `androidx.collection` " +
                    "(`aosp/4358867` and `aosp/4335656`). That meant zero new compiler or runtime dependencies shipped to AndroidX."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                "Bringing proven wins back to Kotlin",
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(28.dp))

            Box(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(80.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Card(
                        modifier = Modifier.weight(1f).fillMaxHeight().layoutCoordinates(leanBox),
                        shape = RoundedCornerShape(10.dp),
                        backgroundColor = Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.5.dp, highlight.copy(alpha = 0.6f)),
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp).fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                        ) {
                            Text(
                                "Optimized & proved in Lean",
                                style = MaterialTheme.typography.h6,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                "Experimental Lean-to-Kotlin compiler for fast iteration",
                                style = MaterialTheme.typography.body2,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f).fillMaxHeight().layoutCoordinates(kotlinBox),
                        shape = RoundedCornerShape(10.dp),
                        backgroundColor = highlight.copy(alpha = 0.10f),
                        border = BorderStroke(1.5.dp, highlight),
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp).fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                        ) {
                            Text(
                                "Direct Kotlin sources",
                                style = MaterialTheme.typography.h6,
                                fontWeight = FontWeight.Bold,
                                color = highlight,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                "Reapplied to androidx.collection ScatterMap / ScatterSet",
                                style = MaterialTheme.typography.body2,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                LineCanvas(
                    lines = listOfNotNull(
                        if (leanBox.coordinates != null && kotlinBox.coordinates != null) {
                            Arrow(
                                start = leanBox,
                                startAlignment = Alignment.CenterEnd,
                                end = kotlinBox,
                                endAlignment = Alignment.CenterStart,
                                color = highlight,
                                lineEndSize = 14.dp,
                            )
                        } else null,
                    ),
                    modifier = Modifier.matchParentSize(),
                )
            }

            Spacer(Modifier.height(32.dp))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "All proven optimizations were reapplied back to the direct Kotlin sources (Workflow 1)",
                        style = MaterialTheme.typography.h5,
                        color = highlight,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "No need to ship an experimental compiler backend to production to capture the wins",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        buildAnnotatedString {
                            append("Landed directly in AndroidX: ")
                            withLink(
                                LinkAnnotation.Url("https://android-review.googlesource.com/c/platform/frameworks/support/+/4358867")
                            ) { append("aosp/4358867") }
                            append(" & ")
                            withLink(
                                LinkAnnotation.Url("https://android-review.googlesource.com/c/platform/frameworks/support/+/4335656")
                            ) { append("aosp/4335656") }
                        },
                        style = MaterialTheme.typography.h5,
                    )
                }
            }
        }
    }
}
