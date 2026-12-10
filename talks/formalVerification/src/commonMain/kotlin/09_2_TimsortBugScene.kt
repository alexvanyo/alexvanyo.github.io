import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.ProvideTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import components.BulletText
import components.animateContentSize
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.text.highlight.CodeStyle
import dev.bnorm.storyboard.text.magic.DefaultFadeDurationMillis
import dev.bnorm.storyboard.text.magic.DefaultMoveDurationMillis
import dev.bnorm.storyboard.text.magic.MagicText
import dev.bnorm.storyboard.toValue
import theme.LocalCodeStyle
import theme.highlightLean
import theme.jetBrainsMono

private val ERROR_COLOR = Color(0xFFF28B82)
private val SUCCESS_COLOR = Color(0xFF81C995)

private val ADDED_CODE_STYLE = SpanStyle(
    background = SUCCESS_COLOR.copy(alpha = 0.28f),
    fontWeight = FontWeight.SemiBold,
)

private fun List<Pair<String, Boolean>>.highlightDiffTokens(codeStyle: CodeStyle): List<AnnotatedString> {
    val highlighted = joinToString("") { it.first }.highlightLean(codeStyle)
    return buildList {
        var index = 0
        for ((token, isAdded) in this@highlightDiffTokens) {
            val slice = highlighted.subSequence(index, index + token.length)
            index += token.length
            if (isAdded) {
                add(
                    buildAnnotatedString {
                        withStyle(ADDED_CODE_STYLE) {
                            append(slice)
                        }
                    }
                )
            } else {
                add(slice)
            }
        }
    }
}

private val BUGGY_COLLAPSE_TOKENS: List<Pair<String, Boolean>> = listOf(
    "def mergeCollapse : List (List Nat) → List (List Nat)\n" to false,
    "  | c :: b :: a :: rest =>\n" to false,
    "    if a.length ≤ b.length + c.length" to false,
    " then\n" to false,
    "      if a.length < c.length then\n" to false,
    "        mergeCollapse (c :: merge a b :: rest)\n" to false,
    "      else mergeCollapse (merge b c :: a :: rest)\n" to false,
    "    else if b.length ≤ c.length then\n" to false,
    "      mergeCollapse (merge b c :: a :: rest)\n" to false,
    "    else c :: b :: a :: rest\n" to false,
    "  | [c, b] => if b.length ≤ c.length then [merge b c] else [c, b]\n" to false,
    "  | stack => stack" to false,
)

private val FIXED_COLLAPSE_TOKENS: List<Pair<String, Boolean>> = listOf(
    "def mergeCollapse : List (List Nat) → List (List Nat)\n" to false,
    "  | c :: b :: a :: rest =>\n" to false,
    "    if a.length ≤ b.length + c.length" to false,
    " ||\n       rest.head?.any (fun d => d.length ≤ a.length + b.length)" to true,
    " then\n" to false,
    "      if a.length < c.length then\n" to false,
    "        mergeCollapse (c :: merge a b :: rest)\n" to false,
    "      else mergeCollapse (merge b c :: a :: rest)\n" to false,
    "    else if b.length ≤ c.length then\n" to false,
    "      mergeCollapse (merge b c :: a :: rest)\n" to false,
    "    else c :: b :: a :: rest\n" to false,
    "  | [c, b] => if b.length ≤ c.length then [merge b c] else [c, b]\n" to false,
    "  | stack => stack" to false,
)

private val LEAN_ERROR_OUTPUT = """
error: timsort_permutation: cannot rule out stack.length + 1 > cap
  (omega could not prove run-length invariant is preserved)
a possible counterexample may satisfy the constraints
  f - g ≥ 1          -- b.length > c.length
  e - f - g ≥ 1      -- a.length > b.length + c.length
  e + f - i ≥ 0      -- d.length ≤ a.length + b.length !
where
  e := a.length, f := b.length,
  g := c.length, i := d.length
""".trimIndent()

private val LEAN_SUCCESS_OUTPUT = """
✓ timsort_sorted & timsort_permutation compile cleanly!
  0 errors, 0 sorry
""".trimIndent()

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene09_2_TimsortBugScene() {
    scene(
        frameCount = 4,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val isFixedTransition = state.createChildTransition { it >= 2 }
        val codeStyle = LocalCodeStyle.current
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono

        val buggyTokens = remember(codeStyle) { BUGGY_COLLAPSE_TOKENS.highlightDiffTokens(codeStyle) }
        val fixedTokens = remember(codeStyle) { FIXED_COLLAPSE_TOKENS.highlightDiffTokens(codeStyle) }
        val codeTransition = isFixedTransition.createChildTransition { fixed ->
            if (fixed) fixedTokens else buggyTokens
        }

        val isFixed = state.currentState >= 2
        val statusBorderColor by animateColorAsState(if (isFixed) SUCCESS_COLOR else ERROR_COLOR)
        val statusBgColor by animateColorAsState(
            if (isFixed) SUCCESS_COLOR.copy(alpha = 0.09f) else ERROR_COLOR.copy(alpha = 0.09f)
        )

        val codeTextStyle = TextStyle(
            fontFamily = monoFont,
            fontSize = 10.5.sp,
            lineHeight = 14.5.sp,
        )

        SceneCaption {
            Text(
                "Walk through this as if we're debugging our own code! " +
                    "Frame 0: When we try to prove `timsort_permutation`, we must prove the fixed-size run stack never overflows `cap` " +
                    "(otherwise `timsort` bails out / throws `ArrayIndexOutOfBoundsException` instead of returning a permutation). " +
                    "Proving the stack stays bounded requires the run-length invariant, and `omega` fails: even when the top 3 runs pass " +
                    "(`b > c` and `a > b + c`), the 4th run can still violate `d ≤ a + b`! " +
                    "Frame 1: Plugging in run lengths satisfying Lean's constraints gives the concrete counterexample: stack of run lengths `[20, 25, 80, 120]`, " +
                    "push a run of length `30` → merges `25+20` → `[30, 45, 80, 120]` where top 3 lengths pass (`80 > 45+30`) but `120 ≤ 80+45`. " +
                    "Frame 2: Animate the fix (highlighting only the newly added 4th-run check `d.length ≤ a.length + b.length`), and both `timsort_sorted` and `timsort_permutation` compile with 0 errors and 0 `sorry`! " +
                    "Frame 3: THE REVEAL! This wasn't a toy bug we made up; this was the real 2015 OpenJDK / Android TimSort bug (JDK-8072909) found by formal verification (de Gouw et al., CAV 2015) after 6 years in production!"
            )
        }

        Column(
            modifier = Modifier.padding(28.dp).fillMaxSize(),
        ) {
            Text(
                text = "Timsort",
                style = MaterialTheme.typography.h4,
            )
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Left column: mergeCollapse with MagicText highlighting only the newly added code
                Box(
                    modifier = Modifier
                        .weight(1.22f)
                        .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                        .border(1.dp, Color.Gray.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .animateContentSize(
                            animationSpec = tween(
                                durationMillis = DefaultMoveDurationMillis,
                                delayMillis = DefaultFadeDurationMillis,
                                easing = EaseInOut,
                            ),
                            clip = false,
                        ),
                ) {
                    ProvideTextStyle(codeTextStyle) {
                        MagicText(codeTransition)
                    }
                }

                // Right column: Lean compiler output (no flicker on 0->1 or 2->3) + concrete counterexample
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        backgroundColor = statusBgColor,
                        border = BorderStroke(1.5.dp, statusBorderColor),
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = if (isFixed) "Lean 4 compiler:" else "Lean 4 compiler error:",
                                style = MaterialTheme.typography.subtitle2,
                                fontWeight = FontWeight.Bold,
                                color = statusBorderColor,
                            )
                            isFixedTransition.AnimatedContent(
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                            ) { fixed ->
                                Text(
                                    text = if (fixed) LEAN_SUCCESS_OUTPUT else LEAN_ERROR_OUTPUT,
                                    style = TextStyle(
                                        fontFamily = monoFont,
                                        fontSize = 9.5.sp,
                                        lineHeight = 13.5.sp,
                                    ),
                                    color = if (fixed) SUCCESS_COLOR else MaterialTheme.colors.onSurface,
                                )
                            }
                        }
                    }

                    state.AnimatedVisibility(
                        visible = { it == 1 },
                        enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            backgroundColor = Color.White.copy(alpha = 0.04f),
                            border = BorderStroke(1.dp, highlight.copy(alpha = 0.65f)),
                            elevation = 0.dp,
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    "Counterexample (run lengths on stack):",
                                    style = MaterialTheme.typography.subtitle2,
                                    color = highlight,
                                )
                                BulletText(
                                    "Run lengths [20, 25, 80, 120] + push run of length 30 \u2192 [30, 45, 80, 120]",
                                    style = MaterialTheme.typography.body2,
                                    bulletGap = 8.dp,
                                )
                                BulletText(
                                    "Top 3 lengths pass (80 > 45 + 30), so merging stops — but 120 \u2264 80 + 45!",
                                    style = MaterialTheme.typography.body2,
                                    bulletGap = 8.dp,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            state.AnimatedVisibility(
                visible = { it >= 3 },
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("This was the real 2015 OpenJDK & Android TimSort bug (")
                        withLink(
                            LinkAnnotation.Url("https://bugs.openjdk.org/browse/JDK-8072909")
                        ) {
                            append("JDK-8072909")
                        }
                        append("): 6 years in production, caught by trying to prove it correct (")
                        withLink(
                            LinkAnnotation.Url("https://doi.org/10.1007/978-3-319-21690-4_16")
                        ) {
                            append("de Gouw et al., 2015")
                        }
                        append(").")
                    },
                    style = MaterialTheme.typography.h5,
                    color = highlight,
                )
            }
        }
    }
}
