import androidx.compose.ui.text.AnnotatedString
import dev.bnorm.storyboard.StoryboardBuilder
import templates.TitleSceneTemplate

fun StoryboardBuilder.Scene21_Workflow3IntroScene() {
    TitleSceneTemplate(
        title = AnnotatedString("Workflow 3"),
        subtitle = AnnotatedString("Proving JVM bytecode directly using a Lean JVM semantic model"),
    )
}
