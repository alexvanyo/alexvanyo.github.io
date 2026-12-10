import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.createChildTransition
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import components.Arrow
import components.LayoutCoordinatesHolder
import components.LineCanvas
import components.layoutCoordinates
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.jetBrainsMono

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene17_1_Workflow2ScatterMapArchScene() {
    scene(
        frameCount = 3,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono

        val primBox = remember { LayoutCoordinatesHolder() }
        val codeBox = remember { LayoutCoordinatesHolder() }
        val defsBox = remember { LayoutCoordinatesHolder() }
        val proofsBox = remember { LayoutCoordinatesHolder() }
        val theoremsBox = remember { LayoutCoordinatesHolder() }

        val kotlinOutBox = remember { LayoutCoordinatesHolder() }
        val isAMapBox = remember { LayoutCoordinatesHolder() }

        val showKotlinArrow = state.currentState >= 1
        val showTheoremsLabel = state.currentState >= 2
        val kotlinAlpha by animateFloatAsState(if (showKotlinArrow) 1f else 0f)
        val theoremsAlpha by animateFloatAsState(if (showTheoremsLabel) 1f else 0f)

        val layers = listOf(
            primBox to "Primitives",
            codeBox to "Code",
            defsBox to "Definitions",
            proofsBox to "Proofs",
            theoremsBox to "Theorems",
        )

        SceneCaption {
            Text(
                "Walk through the 5-layer Lean architecture for ScatterMap: " +
                    "Primitives (typed arrays, bit ops) → Code (the actual implementation) → Definitions (abstract model & invariants) → Proofs (tactics, not in the Trusted Computing Base) → Theorems (the public contract). " +
                    "Frame 1: `Code` compiles directly to Kotlin via the experimental Lean-to-Kotlin compiler. " +
                    "Frame 2: `Theorems` states what the user actually cares about — that the implementation behaves like a `Map` (`ScatterMap_Complete_Spec`: 0 sorry, 0 extra axioms, 0 warnings)."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontFamily = monoFont)) {
                        append("ScatterMap")
                    }
                    append(": 5-layer Lean architecture")
                },
                style = MaterialTheme.typography.h3,
            )
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                    // Row 1: 5 architecture layers
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        layers.forEachIndexed { idx, (holder, label) ->
                            val isEmphasized = (idx == 1 && showKotlinArrow) || (idx == 4 && showTheoremsLabel)
                            Card(
                                modifier = Modifier.weight(1f).fillMaxHeight().layoutCoordinates(holder),
                                shape = RoundedCornerShape(10.dp),
                                backgroundColor = if (isEmphasized) highlight.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.04f),
                                border = BorderStroke(
                                    width = if (isEmphasized) 1.5.dp else 1.dp,
                                    color = if (isEmphasized) highlight else highlight.copy(alpha = 0.45f),
                                ),
                                elevation = 0.dp,
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 18.dp).fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = monoFont,
                                        style = MaterialTheme.typography.subtitle1,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isEmphasized) highlight else MaterialTheme.colors.onSurface,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(56.dp))

                    // Row 2: callouts aligned directly beneath Code (col 1) and Theorems (col 4)
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Spacer(Modifier.weight(1f))

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .layoutCoordinates(kotlinOutBox)
                                .graphicsLayer { alpha = kotlinAlpha },
                            shape = RoundedCornerShape(10.dp),
                            backgroundColor = highlight.copy(alpha = 0.12f),
                            border = BorderStroke(1.5.dp, highlight),
                            elevation = 0.dp,
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp).fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "compiles to Kotlin",
                                    style = MaterialTheme.typography.subtitle1,
                                    fontWeight = FontWeight.Medium,
                                    color = highlight,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }

                        Spacer(Modifier.weight(1f))
                        Spacer(Modifier.weight(1f))

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .layoutCoordinates(isAMapBox)
                                .graphicsLayer { alpha = theoremsAlpha },
                            shape = RoundedCornerShape(10.dp),
                            backgroundColor = highlight.copy(alpha = 0.12f),
                            border = BorderStroke(1.5.dp, highlight),
                            elevation = 0.dp,
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp).fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "\"is a Map\"",
                                    fontFamily = monoFont,
                                    style = MaterialTheme.typography.subtitle1,
                                    fontWeight = FontWeight.Bold,
                                    color = highlight,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                // Arrows connecting layers horizontally + downward arrows from Code & Theorems
                LineCanvas(
                    lines = buildList {
                        val layerPairs = listOf(
                            primBox to codeBox,
                            codeBox to defsBox,
                            defsBox to proofsBox,
                            proofsBox to theoremsBox,
                        )
                        layerPairs.forEach { (from, to) ->
                            if (from.coordinates != null && to.coordinates != null) {
                                add(
                                    Arrow(
                                        start = from,
                                        startAlignment = Alignment.CenterEnd,
                                        end = to,
                                        endAlignment = Alignment.CenterStart,
                                        color = highlight,
                                        lineEndSize = 10.dp,
                                    )
                                )
                            }
                        }
                        if (showKotlinArrow && codeBox.coordinates != null && kotlinOutBox.coordinates != null) {
                            add(
                                Arrow(
                                    start = codeBox,
                                    startAlignment = Alignment.BottomCenter,
                                    end = kotlinOutBox,
                                    endAlignment = Alignment.TopCenter,
                                    color = highlight,
                                    lineEndSize = 12.dp,
                                )
                            )
                        }
                        if (showTheoremsLabel && theoremsBox.coordinates != null && isAMapBox.coordinates != null) {
                            add(
                                Arrow(
                                    start = theoremsBox,
                                    startAlignment = Alignment.BottomCenter,
                                    end = isAMapBox,
                                    endAlignment = Alignment.TopCenter,
                                    color = highlight,
                                    lineEndSize = 12.dp,
                                )
                            )
                        }
                    },
                    modifier = Modifier.matchParentSize(),
                )
                }
            }
        }
    }
}
