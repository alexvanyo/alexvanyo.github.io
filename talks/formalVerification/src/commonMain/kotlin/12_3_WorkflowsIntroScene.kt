import androidx.compose.ui.text.AnnotatedString
import dev.bnorm.storyboard.StoryboardBuilder
import templates.TitleSceneTemplate

fun StoryboardBuilder.Scene12_3_WorkflowsIntroScene() {
    TitleSceneTemplate(
        title = AnnotatedString("Workflows"),
        subtitle = AnnotatedString("Ideas to connect Lean 4 to Kotlin & Android"),
        caption = "All of these workflows are things I have been experimenting with recently that I want to share. " +
            "None of them is a silver bullet; each makes a different trade-off in what sits inside your Trusted Computing Base, " +
            "how closely Lean is tied to production Kotlin, and how much tooling it requires.",
    )
}
