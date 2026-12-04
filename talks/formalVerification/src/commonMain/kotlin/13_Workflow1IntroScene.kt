import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import templates.TitleSceneTemplate

fun StoryboardBuilder.Scene13_Workflow1IntroScene() {
    TitleSceneTemplate(
        title = llmGenerated("Workflow 1"),
        subtitle = llmGenerated("Using a Lean 4 model to guide LLM-written Kotlin"),
    )
}
