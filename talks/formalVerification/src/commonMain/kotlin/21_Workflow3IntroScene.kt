import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import templates.TitleSceneTemplate

fun StoryboardBuilder.Scene21_Workflow3IntroScene() {
    TitleSceneTemplate(
        title = llmGenerated("Workflow 3 (Experimental)"),
        subtitle = llmGenerated("Proving JVM bytecode directly using a Lean JVM semantic model"),
    )
}
