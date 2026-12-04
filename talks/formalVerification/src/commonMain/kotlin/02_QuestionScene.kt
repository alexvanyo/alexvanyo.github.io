import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit

fun StoryboardBuilder.Scene02_QuestionScene() {
    scene(
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                "A thought experiment:",
                style = MaterialTheme.typography.h4,
                color = LocalHighlightColor.current.invoke(),
            )
            Spacer(Modifier.height(24.dp))
            Text(
                "You have a piece of code you can't read or understand.",
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(24.dp))
            Text(
                "How could you trust it?",
                style = MaterialTheme.typography.h3,
            )
        }
    }
}
