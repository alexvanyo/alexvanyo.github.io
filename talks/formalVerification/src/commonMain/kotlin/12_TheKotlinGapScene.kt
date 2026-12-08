import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import components.Arrow
import components.LayoutCoordinatesHolder
import components.LineCanvas
import components.LineEnd
import components.layoutCoordinates
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene12_TheKotlinGapScene() {
    scene(
        frameCount = 2,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val leanBox = remember { LayoutCoordinatesHolder() }
        val kotlinBox = remember { LayoutCoordinatesHolder() }
        val highlight = LocalHighlightColor.current.invoke()

        SceneCaption {
            Text(
                "Answer the natural audience question right here: why can't we just verify Kotlin directly or ship Lean in an Android app? " +
                    "Lean is a pure functional language that compiles to C, whereas production Kotlin/Android relies on mutable state, " +
                    "exceptions, concurrency, and the JVM/DEX/ART toolchain. Next we'll look at three concrete ways to bridge this gap."
            )
        }

        Box(Modifier.fillMaxSize().padding(32.dp)) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Using Lean with Kotlin and Android",
                    style = MaterialTheme.typography.h3,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(64.dp))

                Box(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Card(
                            modifier = Modifier.layoutCoordinates(leanBox),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(2.dp, highlight),
                        ) {
                            Text(
                                "Verified Lean 4",
                                style = MaterialTheme.typography.h5,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                "???",
                                style = MaterialTheme.typography.h5,
                                fontStyle = FontStyle.Italic,
                                color = highlight,
                            )
                            Spacer(Modifier.height(48.dp))
                        }

                        Card(
                            modifier = Modifier.layoutCoordinates(kotlinBox),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(2.dp, highlight),
                        ) {
                            Text(
                                "Production Kotlin / Android",
                                style = MaterialTheme.typography.h5,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                            )
                        }
                    }

                    LineCanvas(
                        lines = if (leanBox.coordinates != null && kotlinBox.coordinates != null) {
                            listOf(
                                Arrow(
                                    start = leanBox,
                                    startAlignment = Alignment.CenterEnd,
                                    end = kotlinBox,
                                    endAlignment = Alignment.CenterStart,
                                    color = highlight,
                                    tail = LineEnd.Triangle(size = 20.dp, color = highlight),
                                    head = LineEnd.Triangle(size = 20.dp, color = highlight),
                                )
                            )
                        } else {
                            emptyList()
                        },
                        modifier = Modifier.matchParentSize(),
                    )
                }

                Spacer(Modifier.height(44.dp))
                Text(
                    "Whatever bridges this gap becomes part of your Trusted Computing Base",
                    style = MaterialTheme.typography.h5,
                    textAlign = TextAlign.Center,
                )
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "Trusted Computing Base: the code, tools, and assumptions you must trust without proof for your guarantees to hold",
                            style = MaterialTheme.typography.h6,
                            color = highlight,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp),
                        )
                    }
                }
            }
        }
    }
}
