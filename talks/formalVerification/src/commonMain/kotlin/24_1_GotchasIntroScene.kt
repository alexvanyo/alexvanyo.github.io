import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import templates.TitleSceneTemplate

fun StoryboardBuilder.Scene24_1_GotchasIntroScene() {
    TitleSceneTemplate(
        title = llmGenerated("Gotchas & pitfalls"),
        subtitle = llmGenerated("How formal verification can still fool you"),
    )
}
