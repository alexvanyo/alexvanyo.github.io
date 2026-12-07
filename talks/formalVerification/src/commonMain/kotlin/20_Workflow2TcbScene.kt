import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.MaterialTheme
import androidx.compose.ui.unit.dp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import templates.HeaderBodySceneTemplate

fun StoryboardBuilder.Scene20_Workflow2TcbScene() {
    HeaderBodySceneTemplate(
        header = llmGenerated("Workflow 2: Trusted Computing Base"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BulletText(
                llmGenerated("Trusted Computing Base: Lean kernel + spec + Lean-to-Kotlin backend (+ kotlinc + JVM/ART)"),
                style = MaterialTheme.typography.h5,
                color = LocalHighlightColor.current.invoke(),
            )
            BulletText(
                llmGenerated("Eliminates manual/LLM drift between verified spec and Kotlin code"),
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                llmGenerated("Unlocks fearless, benchmark-driven performance optimization"),
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                llmGenerated("Trade-off: experimental backend, constrained Lean/Kotlin subset, ART/ARM64 tuning needed"),
                style = MaterialTheme.typography.h5,
            )
        }
    }
}
