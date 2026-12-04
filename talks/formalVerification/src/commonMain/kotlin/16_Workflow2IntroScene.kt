import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import templates.TitleSceneTemplate

fun StoryboardBuilder.Scene16_Workflow2IntroScene() {
    TitleSceneTemplate(
        title = llmGenerated("Workflow 2 (Experimental)"),
        subtitle = llmGenerated("Generating Kotlin from Lean \u2014 and optimizing with proofs"),
    )
}
