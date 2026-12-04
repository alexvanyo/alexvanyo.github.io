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

fun StoryboardBuilder.Scene22_Workflow3ExampleScene() {
    HeaderBodySceneTemplate(
        header = llmGenerated("Workflow 3: Verifying the compiled bytecode"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                llmGenerated("Kotlin Source \u2192 kotlinc \u2192 .class / JVM Bytecode \u2192 Lean JVM Model \u2192 Proofs"),
                style = MaterialTheme.typography.h5,
                color = LocalHighlightColor.current.invoke(),
            )
            BulletText(
                llmGenerated("Models JVM operand stack, local variables, control flow, and instructions in Lean 4"),
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                llmGenerated("Proves properties directly on the compiled bytecode that executes"),
                style = MaterialTheme.typography.h5,
            )
            Text(
                llmGenerated("TODO: Add small Kotlin function \u2192 JVM bytecode \u2192 Lean JVM theorem snippet"),
                style = MaterialTheme.typography.body1,
                fontFamily = jetBrainsMono,
            )
        }
    }
}
