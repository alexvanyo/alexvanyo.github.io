import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import theme.jetBrainsMono

private data class BenchmarkRow(
    val name: String,
    val timeDelta: String,
    val insnDelta: String,
)

private val SCATTER_MAP_BENCHMARKS = listOf(
    BenchmarkRow("ScatterSet.forEach (aosp/4335656)", "-42.7%", "-37.6% insns"),
    BenchmarkRow("ScatterMap.forEach (aosp/4335656)", "-35.0%", "-28.6% insns"),
    BenchmarkRow("ScatterMap.putAll (aosp/4358867)", "-16.0%", "-17.2% insns"),
    BenchmarkRow("ScatterSet.insert (aosp/4358867)", "-13.4%", "-16.0% insns"),
    BenchmarkRow("ScatterMap.getOrPut_insert", "-11.5%", "-17.4% insns"),
    BenchmarkRow("ScatterMap.insert_remove", "-10.7%", "-10.8% insns"),
    BenchmarkRow("ScatterMap.remove", "-10.3%", "-4.7% insns"),
    BenchmarkRow("ScatterMap.insert", "-10.0%", "-15.9% insns"),
)

fun StoryboardBuilder.Scene19_Workflow2BenchmarksScene() {
    scene(
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val highlight = LocalHighlightColor.current.invoke()
        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("Pixel 7 Pro benchmark wins"),
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                llmGenerated("Clocks locked, JIT disabled, R8-minified, size = 1,000"),
                style = MaterialTheme.typography.body1,
            )
            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Divider()
                SCATTER_MAP_BENCHMARKS.forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = llmGenerated(row.name),
                            style = MaterialTheme.typography.body1,
                            fontFamily = jetBrainsMono,
                            modifier = Modifier.weight(2.2f),
                        )
                        Text(
                            text = llmGenerated(row.timeDelta),
                            style = MaterialTheme.typography.body1,
                            fontFamily = jetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            color = highlight,
                            modifier = Modifier.weight(0.9f),
                        )
                        Text(
                            text = llmGenerated(row.insnDelta),
                            style = MaterialTheme.typography.body1,
                            fontFamily = jetBrainsMono,
                            modifier = Modifier.weight(1.2f),
                        )
                    }
                    Divider()
                }
            }
        }
    }
}
