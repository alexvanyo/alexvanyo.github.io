import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import components.BulletText
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import templates.HeaderBodySceneTemplate

fun StoryboardBuilder.Scene25_GettingStartedScene() {
    HeaderBodySceneTemplate(
        header = AnnotatedString("Starting your own foray"),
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
            )
            BulletText(
                "Build up proven areas, try to make assumptions low and reviewable",
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                "Use LLMs to write proofs, keep them separate from definitions and theorems",
                style = MaterialTheme.typography.h5,
            )
        }
    }
}
