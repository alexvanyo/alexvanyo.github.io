import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.MaterialTheme
import androidx.compose.ui.unit.dp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import templates.HeaderBodySceneTemplate

fun StoryboardBuilder.Scene15_Workflow1TcbScene() {
    HeaderBodySceneTemplate(
        header = llmGenerated("Workflow 1: What's in the TCB?"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BulletText(
                llmGenerated("TCB: Lean kernel + spec + the translation from Lean to Kotlin"),
                style = MaterialTheme.typography.h5,
                color = LocalHighlightColor.current.invoke(),
            )
            BulletText(
                llmGenerated("Works today \u2014 no custom compiler or runtime changes required"),
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                llmGenerated("Produces 100% idiomatic Kotlin & Android code"),
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                llmGenerated("Trade-off: Kotlin can still subtly diverge or drift from the Lean model"),
                style = MaterialTheme.typography.h5,
            )
        }
    }
}
