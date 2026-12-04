import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.ui.unit.dp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import templates.HeaderBodySceneTemplate
import theme.jetBrainsMono

fun StoryboardBuilder.Scene14_Workflow1ExampleScene() {
    HeaderBodySceneTemplate(
        header = llmGenerated("Workflow 1: Lean as an executable spec"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                llmGenerated("Requirements \u2192 Lean 4 Model & Proofs \u2192 LLM Context \u2192 Idiomatic Kotlin (+ Tests)"),
                style = MaterialTheme.typography.h5,
                color = LocalHighlightColor.current.invoke(),
            )
            BulletText(
                llmGenerated("Formalizing the model surfaces edge cases before Kotlin is written"),
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                llmGenerated("Gives the LLM an unambiguous, verified blueprint instead of vague prose"),
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                llmGenerated("Kotlin implementation stays decoupled from Lean (zero runtime coupling)"),
                style = MaterialTheme.typography.h5,
            )
            Text(
                llmGenerated("TODO: Add concrete Kotlin/Android example & differential test callout"),
                style = MaterialTheme.typography.body1,
                fontFamily = jetBrainsMono,
            )
        }
    }
}
