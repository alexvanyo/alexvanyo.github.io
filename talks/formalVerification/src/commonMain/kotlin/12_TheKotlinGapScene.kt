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
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit

fun StoryboardBuilder.Scene12_TheKotlinGapScene() {
    scene(
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val leanBox = remember { LayoutCoordinatesHolder() }
        val kotlinBox = remember { LayoutCoordinatesHolder() }
        val highlight = LocalHighlightColor.current.invoke()

        Box(Modifier.fillMaxSize().padding(32.dp)) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    llmGenerated("Great \u2014 how do we use this for Kotlin & Android?"),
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
                                llmGenerated("Verified Lean 4"),
                                style = MaterialTheme.typography.h5,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                llmGenerated("???"),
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
                                llmGenerated("Production Kotlin / Android"),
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

                Spacer(Modifier.height(48.dp))
                Text(
                    llmGenerated("Whatever bridges this gap becomes part of your Trusted Computing Base"),
                    style = MaterialTheme.typography.h5,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
