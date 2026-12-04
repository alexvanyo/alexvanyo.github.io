import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import theme.LocalEmojiFontFamily

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene04_WhyNowScene() {
    scene(
        frameCount = 4,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val emojiFont = LocalEmojiFontFamily.current

        SceneCaption {
            Text(
                "Now that Slide 3 introduced formal verification on the trust spectrum, acknowledge why most engineers " +
                    "haven't used it (enormously expensive and specialized), then highlight how LLMs change the equation on both sides. " +
                    "Briefly mention recent theoretical mathematics results formalized and proved in Lean " +
                    "(including LLM-assisted proofs of frontier math) — demonstrating that pairing LLMs " +
                    "with a mechanical verifier already works at serious scale, motivating why we should " +
                    "explore applying this to Kotlin/Android code now."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("Formal verification \u2014 and why now?"),
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(28.dp))
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                BulletText(
                    llmGenerated("Formal verification: machine-checked mathematical proofs that code satisfies a specification"),
                    style = MaterialTheme.typography.h5,
                )
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("Historically, writing proofs was extremely expensive & difficult \u2014 reserved for kernels, compilers, & aerospace"),
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated(
                            buildAnnotatedString {
                                append("The elephant in the room ")
                                withStyle(SpanStyle(fontFamily = emojiFont)) {
                                    append("\uD83D\uDC18")
                                }
                                append(": LLMs have changed the equation massively")
                            }
                        ),
                        style = MaterialTheme.typography.h5,
                        color = LocalHighlightColor.current.invoke(),
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        llmGenerated("LLMs both create the bottleneck (more code than we can review) and slash the cost of proving it"),
                        style = MaterialTheme.typography.h5,
                    )
                }
            }
        }
    }
}
