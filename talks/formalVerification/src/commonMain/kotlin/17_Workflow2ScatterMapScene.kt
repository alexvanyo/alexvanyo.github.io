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
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import theme.jetBrainsMono

fun StoryboardBuilder.Scene17_Workflow2ScatterMapScene() {
    scene(
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        SceneCaption {
            Text(
                "Explain for newcomers: Lean does not ship a Kotlin backend out of the box. In `aosp/4359667`, an experimental " +
                    "Lean-to-Kotlin compiler backend lowered pure Lean primitives and in-place typed arrays directly into Kotlin for " +
                    "benchmarking and iteration, and the proven algorithmic wins were then landed in AndroidX ScatterMap/ScatterSet " +
                    "(`aosp/4335656`, `aosp/4358867`)."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated(
                    buildAnnotatedString {
                        append("Case study: ")
                        withStyle(SpanStyle(fontFamily = jetBrainsMono)) {
                            append("ScatterMap")
                        }
                    }
                ),
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(32.dp))
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                BulletText(
                    llmGenerated("SwissTable open-addressing hash map in androidx.collection (used across Compose)"),
                    style = MaterialTheme.typography.h5,
                )
                BulletText(
                    llmGenerated("Custom Lean-to-Kotlin compiler backend mapping primitives & in-place typed arrays"),
                    style = MaterialTheme.typography.h5,
                )
                BulletText(
                    llmGenerated(
                        buildAnnotatedString {
                            append("5-layer Lean architecture: ")
                            withStyle(SpanStyle(fontFamily = jetBrainsMono)) {
                                append("Primitives \u2192 Code \u2192 Definitions \u2192 Proofs \u2192 Theorems")
                            }
                        }
                    ),
                    style = MaterialTheme.typography.h5,
                )
                BulletText(
                    llmGenerated(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontFamily = jetBrainsMono)) {
                                append("ScatterMap_Complete_Spec")
                            }
                            append(": 0 sorry, 0 extra axioms, 0 warnings")
                        }
                    ),
                    style = MaterialTheme.typography.h5,
                    color = LocalHighlightColor.current.invoke(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    llmGenerated(
                        buildAnnotatedString {
                            append("Gerrit: ")
                            withLink(
                                LinkAnnotation.Url("https://android-review.googlesource.com/c/platform/frameworks/support/+/4359667")
                            ) {
                                append("aosp/4359667")
                            }
                            append(" (Lean 4 formalization)")
                        }
                    ),
                    style = MaterialTheme.typography.body1,
                )
            }
        }
    }
}
