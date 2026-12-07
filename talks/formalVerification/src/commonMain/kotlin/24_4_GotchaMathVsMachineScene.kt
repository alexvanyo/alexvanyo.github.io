import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import components.BulletText
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.jetBrainsMono

private data class TypeMappingRow(
    val leanType: String,
    val kotlinType: String?,
    val notes: String,
)

private val TYPE_MAPPING_ROWS = listOf(
    TypeMappingRow(
        leanType = "Nat",
        kotlinType = null,
        notes = "Unbounded non-negative integers (0, 1, 2, …); never overflows",
    ),
    TypeMappingRow(
        leanType = "Int",
        kotlinType = null,
        notes = "Unbounded mathematical integers; never overflows",
    ),
    TypeMappingRow(
        leanType = "Real / Rat",
        kotlinType = null,
        notes = "Exact real & rational numbers; associative, no rounding error",
    ),
    TypeMappingRow(
        leanType = "Int32 / Int64",
        kotlinType = "Int / Long",
        notes = "Fixed-width signed; Int.MAX_VALUE + 1 == Int.MIN_VALUE",
    ),
    TypeMappingRow(
        leanType = "UInt32 / UInt64",
        kotlinType = "UInt / ULong",
        notes = "Fixed-width unsigned; wraps modulo 2^32 / 2^64",
    ),
    TypeMappingRow(
        leanType = "Float32 / Float",
        kotlinType = "Float / Double",
        notes = "IEEE 754: 0.1 + 0.2 != 0.3, NaN != NaN, non-associative",
    ),
)

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene24_4_GotchaMathVsMachineScene() {
    scene(
        frameCount = 2,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono
        val headerColor = MaterialTheme.colors.onSurface.copy(alpha = 0.65f)
        val mutedColor = MaterialTheme.colors.onSurface.copy(alpha = 0.45f)

        SceneCaption {
            Text(
                "Gotcha #5: Idealized math types in Lean (Nat, Int, Real, Rat) have NO Kotlin equivalent because " +
                    "production Kotlin/JVM runs on fixed-width Int/Long and IEEE 754 Float/Double. " +
                    "Classic example: binary search `(lo + hi) / 2` overflows 32-bit Int even though it's trivial to prove " +
                    "over Lean's unbounded Nat/Int. Use Lean's machine primitives (`Int32`, `Int64`, `UInt32`, `Float32`, `Float`) to match Kotlin."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                "Gotcha 5: Idealized math vs machine primitives",
                style = MaterialTheme.typography.h4,
            )
            Spacer(Modifier.height(18.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Lean",
                        style = MaterialTheme.typography.subtitle2,
                        fontWeight = FontWeight.Bold,
                        color = highlight,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "Kotlin",
                        style = MaterialTheme.typography.subtitle2,
                        fontWeight = FontWeight.Bold,
                        color = highlight,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "Notes",
                        style = MaterialTheme.typography.subtitle2,
                        fontWeight = FontWeight.Bold,
                        color = headerColor,
                        modifier = Modifier.weight(2.2f),
                    )
                }
                Divider()

                TYPE_MAPPING_ROWS.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = row.leanType,
                            fontFamily = monoFont,
                            fontSize = 13.5.sp,
                            color = if (row.kotlinType != null) highlight else MaterialTheme.colors.onSurface,
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                        )
                        if (row.kotlinType != null) {
                            Text(
                                text = row.kotlinType,
                                fontFamily = monoFont,
                                fontSize = 13.5.sp,
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                            )
                        } else {
                            Text(
                                text = "(no equivalent)",
                                style = MaterialTheme.typography.body2,
                                fontStyle = FontStyle.Italic,
                                color = mutedColor,
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                            )
                        }
                        Text(
                            text = row.notes,
                            style = MaterialTheme.typography.body2,
                            modifier = Modifier.weight(2.2f),
                        )
                    }
                    Divider()
                }
            }

            Spacer(Modifier.weight(1f))

            state.AnimatedVisibility(
                visible = { it >= 1 },
                enter = expandVertically(expandFrom = Alignment.Top),
            ) {
                BulletText(
                    buildAnnotatedString {
                        append("Model fixed-width types (")
                        withStyle(SpanStyle(fontFamily = monoFont)) { append("Int32, Int64, Float32, Float") }
                        append(") explicitly; proofs over unbounded math don't automatically survive machine arithmetic")
                    },
                    style = MaterialTheme.typography.h6,
                    color = highlight,
                )
            }
        }
    }
}
