import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.MaterialTheme
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import templates.HeaderBodySceneTemplate
import theme.jetBrainsMono

fun StoryboardBuilder.Scene23_Workflow3TcbScene() {
    HeaderBodySceneTemplate(
        header = llmGenerated("Workflow 3: Trusted Computing Base"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BulletText(
                llmGenerated("Trusted Computing Base: Lean kernel + spec + Lean JVM semantic model (+ JVM/ART runtime)"),
                style = MaterialTheme.typography.h5,
                color = LocalHighlightColor.current.invoke(),
            )
            BulletText(
                llmGenerated(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontFamily = jetBrainsMono)) { append("kotlinc") }
                        append(" and the Kotlin source itself drop out of the Trusted Computing Base!")
                    }
                ),
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                llmGenerated("Back to our thought experiment: the Kotlin implementation truly can be a black box"),
                style = MaterialTheme.typography.h5,
            )
            BulletText(
                llmGenerated("Trade-off: very experimental; modeling full JVM / stdlib / R8 / DEX is a huge surface area"),
                style = MaterialTheme.typography.h5,
            )
        }
    }
}
