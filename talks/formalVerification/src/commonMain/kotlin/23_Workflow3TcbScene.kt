import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.MaterialTheme
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import components.BulletText
import dev.bnorm.storyboard.StoryboardBuilder
import templates.HeaderBodySceneTemplate
import theme.jetBrainsMono

fun StoryboardBuilder.Scene23_Workflow3TcbScene() {
    HeaderBodySceneTemplate(
        header = AnnotatedString("Workflow 3: Trusted Computing Base"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BulletText(
                "Trusted Computing Base: Lean kernel + spec + Lean JVM semantic model (+ JVM/ART runtime)",
                style = MaterialTheme.typography.h5,
                color = LocalHighlightColor.current.invoke(),
            )
            BulletText(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontFamily = jetBrainsMono)) { append("kotlinc") }
                    append(" and the Kotlin source itself drop out of the Trusted Computing Base!")
                },
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                "Trade-off: any bytecode change requires new proofs (more expensive to make changes)",
                style = MaterialTheme.typography.h5,
            )
        }
    }
}
