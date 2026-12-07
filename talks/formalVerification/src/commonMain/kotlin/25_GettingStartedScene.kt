import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.ui.unit.dp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import templates.HeaderBodySceneTemplate

fun StoryboardBuilder.Scene25_GettingStartedScene() {
    HeaderBodySceneTemplate(
        header = llmGenerated("Starting your own foray"),
    ) {
        SceneCaption {
            Text(
                "My hope is that this allows you to think about verification of code differently than you did before. " +
                    "You don't need to verify your whole app or UI glue; start small on pure, high-leverage logic where " +
                    "invariants really matter."
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            BulletText(
                "Try verifying pure algorithms, data structures, parsers, or state machines",
                style = MaterialTheme.typography.h5,
                color = LocalHighlightColor.current.invoke(),
            )
            BulletText(
                llmGenerated("Focus on high-leverage invariants; keep UI & I/O glue covered by regular tests"),
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                llmGenerated("Let LLMs draft and iterate on proofs while you own the specification"),
                style = MaterialTheme.typography.h5,
            )
        }
    }
}
