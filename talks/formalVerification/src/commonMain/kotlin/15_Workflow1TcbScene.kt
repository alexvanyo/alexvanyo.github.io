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
        header = llmGenerated("Workflow 1: Trusted Computing Base"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BulletText(
                llmGenerated("Trusted Computing Base: Lean kernel + spec + the translation from Lean to Kotlin"),
                style = MaterialTheme.typography.h5,
                color = LocalHighlightColor.current.invoke(),
            )
            BulletText(
                llmGenerated("Works today with no custom compiler or runtime changes required"),
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                "Doesn't change how production code is written and shipped",
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                "Trade-off: Kotlin can diverge from Lean model",
                style = MaterialTheme.typography.h5,
            )
        }
    }
}
