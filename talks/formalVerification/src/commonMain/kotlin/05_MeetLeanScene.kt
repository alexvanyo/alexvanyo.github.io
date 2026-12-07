import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import components.BulletText
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.jetBrainsMono

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene05_MeetLeanScene() {
    scene(
        frameCount = 4,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val highlight = LocalHighlightColor.current.invoke()

        SceneCaption {
            Text(
                "Note: 'kernel' here is Lean's tiny core type-checker (not an OS/Linux kernel) that mechanically " +
                    "validates every finished proof, separate from the editor and proof automation. " +
                    "Dependent types let types refer to runtime values, which is what allows Lean to express mathematical claims as types."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            state.AnimatedContent(
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                }
            ) {
                if (it < 3) {
                    Text(
                        text = "",
                        style = MaterialTheme.typography.h3,
                    )
                } else {
                    Text(
                        text = buildAnnotatedString {
                            append("Lean 4 (")
                            withLink(
                                LinkAnnotation.Url(
                                    url = "https://lean-lang.org",
                                    styles = TextLinkStyles(
                                        style = SpanStyle(
                                            color = highlight,
                                            textDecoration = TextDecoration.Underline,
                                        ),
                                    ),
                                ),
                            ) {
                                append("lean-lang.org")
                            }
                            append(")")
                        },
                        style = MaterialTheme.typography.h3,
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                BulletText(
                    "An interactive theorem prover with a small, mechanical type-checking kernel",
                    style = MaterialTheme.typography.h5,
                )
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "A functional programming language (sealed/data types, pattern matching, pure functions)",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        buildAnnotatedString {
                            append("A dependent type system: types can depend on values (like ")
                            withStyle(SpanStyle(fontFamily = jetBrainsMono)) {
                                append("NonEmptyList")
                            }
                            append(" or ")
                            withStyle(SpanStyle(fontFamily = jetBrainsMono)) {
                                append("PrimeNumber")
                            }
                            append(")")
                        },
                        style = MaterialTheme.typography.h5,
                    )
                }
            }
        }
    }
}
