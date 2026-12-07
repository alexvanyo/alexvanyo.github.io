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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import theme.jetBrainsMono

private data class BenchmarkRow(
    val name: String,
    val timeDelta: String,
)

private val SCATTER_MAP_BENCHMARKS = listOf(
    BenchmarkRow("ScatterSet.forEach", "-42.7%"),
    BenchmarkRow("ScatterMap.forEach", "-35.0%"),
    BenchmarkRow("ScatterMap.putAll", "-16.0%"),
    BenchmarkRow("ScatterSet.insert", "-13.4%"),
    BenchmarkRow("FloatSet.insert", "-12.0%"),
    BenchmarkRow("ScatterMap.getOrPut_insert", "-11.5%"),
    BenchmarkRow("ScatterMap.insert_remove", "-10.7%"),
    BenchmarkRow("ScatterMap.remove", "-10.3%"),
    BenchmarkRow("ScatterMap.insert", "-10.0%"),
    BenchmarkRow("ScatterMap.compute", "-7.2%"),
    BenchmarkRow("ScatterMap.insert_bad_hash", "-7.0%"),
    BenchmarkRow("ScatterMap.insert_float", "-6.4%"),
    BenchmarkRow("ScatterMap.read_bad_hash", "-5.5%"),
    BenchmarkRow("ScatterMap.read", "-5.4%"),
    BenchmarkRow("ScatterMap.read_float", "-4.3%"),
    BenchmarkRow("FloatSet.contains", "-4.1%"),
    BenchmarkRow("ScatterSet.remove", "-2.9%"),
    BenchmarkRow("ScatterMap.getOrPut_read", "-2.1%"),
    BenchmarkRow("FloatSet.remove", "-0.7%"),
)

@Composable
private fun BenchmarkTableColumn(
    rows: List<BenchmarkRow>,
    modifier: Modifier = Modifier,
) {
    val headerColor = MaterialTheme.colors.onSurface.copy(alpha = 0.6f)
    val mono = jetBrainsMono

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Method",
                style = MaterialTheme.typography.caption,
                fontWeight = FontWeight.Bold,
                color = headerColor,
                modifier = Modifier.weight(2.4f),
            )
            Text(
                text = "Time",
                style = MaterialTheme.typography.caption,
                fontWeight = FontWeight.Bold,
                color = headerColor,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.8f),
            )
        }
        Divider()
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = row.name,
                    fontFamily = mono,
                    fontSize = 13.5.sp,
                    modifier = Modifier.weight(2.4f),
                )
                Text(
                    text = row.timeDelta,
                    fontFamily = mono,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(0.8f),
                )
            }
            Divider()
        }
    }
}

fun StoryboardBuilder.Scene19_Workflow2BenchmarksScene() {
    scene(
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val leftRows = SCATTER_MAP_BENCHMARKS.subList(0, 10)
        val rightRows = SCATTER_MAP_BENCHMARKS.subList(10, SCATTER_MAP_BENCHMARKS.size)

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                "Benchmark wins",
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(36.dp),
            ) {
                BenchmarkTableColumn(
                    rows = leftRows,
                    modifier = Modifier.weight(1f),
                )
                BenchmarkTableColumn(
                    rows = rightRows,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                "Pixel 7 Pro: clocks locked, JIT disabled, R8-minified, size = 1,000 (all 19 benchmarked methods, 0 regressions)",
                style = MaterialTheme.typography.caption,
                color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f),
            )
        }
    }
}
