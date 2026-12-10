import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import dev.bnorm.storyboard.ContentDecorator
import dev.bnorm.storyboard.Storyboard
import theme.LocalCodeStyle
import theme.LocalXmlHighlighting
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

// Material 3 Google Tonal: Sky Blue, Soft Coral, Warm Butter, Mint Green
private val ACCENT_COLORS = listOf(
    Color(0xFF8AB4F8),
    Color(0xFFF28B82),
    Color(0xFFFDD663),
    Color(0xFF81C995),
)

@Composable
fun createStoryboard(
    targetSceneIndex: () -> Int,
): Storyboard {
    val xmlHighlighting = LocalXmlHighlighting.current
    val kotlinHighlighting = LocalCodeStyle.current
    val currentTargetSceneIndex by rememberUpdatedState(targetSceneIndex)
    return remember(xmlHighlighting, kotlinHighlighting) {
        Storyboard.build(
            title = "A Foray into Formal Verification",
            decorator = ContentDecorator { content ->
                val sceneIndex = currentTargetSceneIndex()
                val highlightColor by animateColorAsState(
                    targetValue = ACCENT_COLORS[sceneIndex.mod(ACCENT_COLORS.size)],
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessVeryLow,
                    ),
                )
                val companionColor by animateColorAsState(
                    targetValue = ACCENT_COLORS[(sceneIndex + 1).mod(ACCENT_COLORS.size)],
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessVeryLow,
                    ),
                )
                // Continuous angular phase so gradient accents glide smoothly along curved arcs
                // around the edges of the slide when transitioning between scenes.
                val orbitPhase by animateFloatAsState(
                    targetValue = sceneIndex * 0.85f + 0.35f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessVeryLow,
                    ),
                )

                CompositionLocalProvider(LocalHighlightColor provides { highlightColor }) {
                    Surface {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .drawBehind {
                                    val maxDim = max(size.width, size.height)

                                    // Primary soft ambient glow orbiting near the perimeter
                                    val primaryCenter = Offset(
                                        x = size.width * (0.5f + 0.45f * cos(orbitPhase)),
                                        y = size.height * (0.5f + 0.45f * sin(orbitPhase)),
                                    )
                                    drawRect(
                                        brush = Brush.radialGradient(
                                            colorStops = arrayOf(
                                                0.00f to highlightColor.copy(alpha = 0.24f),
                                                0.40f to highlightColor.copy(alpha = 0.10f),
                                                0.75f to highlightColor.copy(alpha = 0.025f),
                                                1.00f to Color.Transparent,
                                            ),
                                            center = primaryCenter,
                                            radius = maxDim * 0.62f,
                                        ),
                                    )

                                    // Secondary gentle companion glow gliding in smooth opposition
                                    val secondaryAngle = orbitPhase + (PI * 0.88).toFloat()
                                    val secondaryCenter = Offset(
                                        x = size.width * (0.5f + 0.48f * cos(secondaryAngle)),
                                        y = size.height * (0.5f + 0.48f * sin(secondaryAngle)),
                                    )
                                    drawRect(
                                        brush = Brush.radialGradient(
                                            colorStops = arrayOf(
                                                0.00f to companionColor.copy(alpha = 0.15f),
                                                0.45f to companionColor.copy(alpha = 0.05f),
                                                0.80f to Color.Transparent,
                                                1.00f to Color.Transparent,
                                            ),
                                            center = secondaryCenter,
                                            radius = maxDim * 0.50f,
                                        ),
                                    )
                                },
                        ) {
                            content()
                        }
                    }
                }
            },
        ) {
            Scene01_TitleScene()
            Scene02_QuestionScene()
            Scene03_TrustToolboxScene()
            Scene04_WhyNowScene()
            Scene05_MeetLeanScene()
            Scene06_Sqrt2EnglishScene()
            Scene07_Sqrt2LeanScene()
            Scene10_CurryHowardScene()
            Scene09_3_ProofIrrelevanceScene()
            Scene08_MergesortImplScene()
            Scene09_MergesortSpecScene()
            Scene09_1_TimsortScene()
            Scene09_2_TimsortBugScene()
            Scene12_TheKotlinGapScene()
            Scene11_TheoremVsProofTCBScene()
            Scene12_3_WorkflowsIntroScene()
            Scene13_Workflow1IntroScene()
            Scene14_Workflow1ExampleScene()
            Scene15_Workflow1TcbScene()
            Scene12_1_BeyondOneTimeProofsScene()
            Scene12_2_IterativeChangesLoopScene()
            Scene16_Workflow2IntroScene()
            Scene17_Workflow2ScatterMapScene()
            Scene17_1_Workflow2ScatterMapArchScene()
            Scene18_Workflow2PerfLoopScene()
            Scene18_1_Workflow2BackToKotlinScene()
            Scene19_Workflow2BenchmarksScene()
            Scene20_Workflow2TcbScene()
            Scene21_Workflow3IntroScene()
            Scene21_1_Workflow3TheoryScene()
            Scene22_Workflow3ExampleScene()
            Scene23_Workflow3TcbScene()
            Scene24_WorkflowComparisonScene()
            Scene24_1_GotchasIntroScene()
            Scene24_6_GotchaBugsInLeanScene()
            Scene24_2_GotchaBadSpecScene()
            Scene24_2b_GotchaFailingClosedScene()
            Scene24_3_GotchaAxiomsScene()
            Scene24_4_GotchaMathVsMachineScene()
            Scene24_5_GotchaLanguageSemanticsScene()
            Scene25_GettingStartedScene()
            Scene98_ConclusionScene()
            Scene99_ThankYouScene()
        }
    }
}

val LocalHighlightColor: ProvidableCompositionLocal<() -> Color> = compositionLocalOf {
    error("highlightColor not set")
}
