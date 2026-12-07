import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import templates.HeaderBodySceneTemplate

private data class WorkflowSummary(
    val title: String,
    val direction: String,
    val tcb: String,
    val readiness: String,
    val bestFor: String,
)

private val WORKFLOW_SUMMARIES = listOf(
    WorkflowSummary(
        title = "1. Lean Spec \u2192 Kotlin",
        direction = "Model \u2192 Spec / Context \u2192 Kotlin",
        tcb = "Lean kernel + spec + translation gap",
        readiness = "Pragmatic today",
        bestFor = "Idiomatic Kotlin / Android apps with zero runtime coupling",
    ),
    WorkflowSummary(
        title = "2. Lean \u2192 Kotlin",
        direction = "Verified Lean \u2192 Codegen",
        tcb = "Lean kernel + spec + Kotlin backend",
        readiness = "Experimental (proven on ScatterMap)",
        bestFor = "Perf-critical data structures & algorithms",
    ),
    WorkflowSummary(
        title = "3. JVM Bytecode",
        direction = "Kotlin \u2192 .class \u2192 Lean JVM",
        tcb = "Lean kernel + spec + JVM model",
        readiness = "Early / research",
        bestFor = "True black-box verification (kotlinc out of the Trusted Computing Base)",
    ),
)

fun StoryboardBuilder.Scene24_WorkflowComparisonScene() {
    HeaderBodySceneTemplate(
        header = llmGenerated("Comparing the three workflows"),
    ) {
        val highlight = LocalHighlightColor.current.invoke()
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            WORKFLOW_SUMMARIES.forEach { workflow ->
                Card(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(2.dp, highlight),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = llmGenerated(workflow.title),
                            style = MaterialTheme.typography.h6,
                            fontWeight = FontWeight.Bold,
                            color = highlight,
                        )
                        Divider()
                        Text(
                            text = llmGenerated("Flow: ${workflow.direction}"),
                            style = MaterialTheme.typography.body2,
                        )
                        Text(
                            text = llmGenerated("Trusted Computing Base: ${workflow.tcb}"),
                            style = MaterialTheme.typography.body2,
                        )
                        Text(
                            text = llmGenerated("Status: ${workflow.readiness}"),
                            style = MaterialTheme.typography.body2,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = llmGenerated(workflow.bestFor),
                            style = MaterialTheme.typography.body2,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}
