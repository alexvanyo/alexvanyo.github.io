import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.MaterialTheme
import androidx.compose.ui.unit.dp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import templates.HeaderBodySceneTemplate

fun StoryboardBuilder.Scene25_GettingStartedScene() {
    HeaderBodySceneTemplate(
        header = llmGenerated("Starting your own foray"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BulletText(
                llmGenerated("Play The Natural Number Game to get a feel for tactics"),
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                llmGenerated("Install Lean 4 + the VS Code Infoview (instant feedback on every proof step)"),
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                llmGenerated("Use LLMs to draft proofs \u2014 let Lean's kernel be the uncompromising reviewer"),
                style = MaterialTheme.typography.h5,
                color = LocalHighlightColor.current.invoke(),
            )
            BulletText(
                llmGenerated("Start small: pure algorithms, bit-twiddling, parsers, or tricky state machines"),
                style = MaterialTheme.typography.h5,
            )
        }
    }
}
