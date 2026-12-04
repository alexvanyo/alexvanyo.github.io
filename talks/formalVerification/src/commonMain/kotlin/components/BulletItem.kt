package components

import androidx.compose.material.LocalContentAlpha
import androidx.compose.material.LocalContentColor
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Renders a bullet (`•`) with proper hanging indentation so wrapped lines align with the
 * start of the bullet content, while aligning the bullet to the first line's baseline
 * (supporting both [Text] via [FirstBaseline] and [LatexText] via [MathBaseline]).
 */
@Composable
fun BulletItem(
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.h5,
    color: Color = Color.Unspecified,
    bulletGap: Dp = 12.dp,
    content: @Composable () -> Unit,
) {
    val resolvedColor = when {
        color != Color.Unspecified -> color
        style.color != Color.Unspecified -> style.color
        else -> LocalContentColor.current.copy(alpha = LocalContentAlpha.current)
    }

    Layout(
        modifier = modifier,
        content = {
            Text(
                text = "\u2022",
                style = style,
                color = resolvedColor,
            )
            content()
        },
    ) { measurables, constraints ->
        val gapPx = bulletGap.roundToPx()
        val bulletPlaceable = measurables[0].measure(constraints.copy(minWidth = 0, minHeight = 0))
        val contentMaxWidth = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth - bulletPlaceable.width - gapPx).coerceAtLeast(0)
        } else {
            constraints.maxWidth
        }
        val contentPlaceable = measurables[1].measure(
            constraints.copy(minWidth = 0, minHeight = 0, maxWidth = contentMaxWidth),
        )

        val bulletBaseline = bulletPlaceable[FirstBaseline].let {
            if (it != AlignmentLine.Unspecified) it else (bulletPlaceable.height * 0.78f).roundToInt()
        }
        val contentBaseline = contentPlaceable[MathBaseline].takeIf { it != AlignmentLine.Unspecified }
            ?: contentPlaceable[FirstBaseline].takeIf { it != AlignmentLine.Unspecified }
            ?: bulletBaseline

        val baseline = max(bulletBaseline, contentBaseline)
        val bulletY = baseline - bulletBaseline
        val contentY = baseline - contentBaseline
        val totalHeight = max(bulletY + bulletPlaceable.height, contentY + contentPlaceable.height)
            .coerceAtLeast(constraints.minHeight)
        val totalWidth = (bulletPlaceable.width + gapPx + contentPlaceable.width)
            .coerceAtLeast(constraints.minWidth)

        layout(totalWidth, totalHeight) {
            bulletPlaceable.placeRelative(0, bulletY)
            contentPlaceable.placeRelative(bulletPlaceable.width + gapPx, contentY)
        }
    }
}

@Composable
fun BulletText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.h5,
    color: Color = Color.Unspecified,
    bulletGap: Dp = 12.dp,
) {
    BulletItem(
        modifier = modifier,
        style = style,
        color = color,
        bulletGap = bulletGap,
    ) {
        Text(
            text = text,
            style = style,
            color = color,
        )
    }
}

@Composable
fun BulletText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.h5,
    color: Color = Color.Unspecified,
    bulletGap: Dp = 12.dp,
) {
    BulletItem(
        modifier = modifier,
        style = style,
        color = color,
        bulletGap = bulletGap,
    ) {
        Text(
            text = text,
            style = style,
            color = color,
        )
    }
}

@Composable
fun BulletLatexText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.h5,
    color: Color = Color.Unspecified,
    llmGenerated: Boolean = false,
    bulletGap: Dp = 12.dp,
) {
    BulletItem(
        modifier = modifier,
        style = style,
        color = color,
        bulletGap = bulletGap,
    ) {
        LatexText(
            text = text,
            style = style,
            color = color,
            llmGenerated = llmGenerated,
        )
    }
}
