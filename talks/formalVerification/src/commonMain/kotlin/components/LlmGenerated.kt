package components

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp

val LlmGeneratedTagStyle = SpanStyle(
    color = Color(0xFFFF6EC7),
    background = Color(0x33FF6EC7),
    fontSize = 11.sp,
    fontStyle = FontStyle.Normal,
    fontWeight = FontWeight.Medium,
)

@Composable
fun LlmGeneratedBadge(modifier: Modifier = Modifier) {
    Text(
        text = buildAnnotatedString {
            withStyle(LlmGeneratedTagStyle) {
                append("[LLM generated]")
            }
        },
        modifier = modifier,
    )
}

/**
 * Marks user-visible slide text as LLM-generated until it has been manually confirmed or rewritten.
 * Remove this wrapper once the wording has been reviewed.
 */
fun llmGenerated(text: String): AnnotatedString =
    llmGenerated(AnnotatedString(text))

/**
 * Marks user-visible slide text as LLM-generated until it has been manually confirmed or rewritten.
 * Remove this wrapper once the wording has been reviewed.
 */
fun llmGenerated(text: AnnotatedString): AnnotatedString = buildAnnotatedString {
    withStyle(LlmGeneratedTagStyle) {
        append("[LLM generated]")
    }
    append(" ")
    append(text)
}
