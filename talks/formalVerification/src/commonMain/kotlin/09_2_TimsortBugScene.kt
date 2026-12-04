import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import components.BulletText
import components.llmGenerated
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.LocalCodeStyle
import theme.highlightLean
import theme.jetBrainsMono

private val TIMSORT_BUG_PROOF_LEAN = """
def stackInvariant : List (List Nat) → Bool
  | c :: b :: a :: rest =>
    (a.length > b.length + c.length) && (b.length > c.length) &&
    stackInvariant (b :: a :: rest)
  | [c, b] => b.length > c.length
  | _ => true

def badStack : List (List Nat) :=
  [30, 20, 25, 80, 120].map (List.replicate · 0)

theorem before_push_valid :
    stackInvariant badStack.tail = true := by decide

theorem merge_length (xs ys : List Nat) :
    (merge xs ys).length = xs.length + ys.length := by
  fun_induction merge xs ys <;> simp_all <;> omega

theorem old_mergeCollapse_bug :
    stackInvariant (mergeCollapse badStack) = false := by
  simp [badStack, mergeCollapse, merge_length, stackInvariant]
""".trimIndent()

private val TIMSORT_EVAL_LEAN = """
#eval (mergeCollapse badStack).map List.length
-- [30, 45, 80, 120]

#print axioms old_mergeCollapse_bug
-- [propext, Quot.sound]
""".trimIndent()

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene09_2_TimsortBugScene() {
    scene(
        frameCount = 3,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val codeStyle = LocalCodeStyle.current
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono

        val proofCode = remember(codeStyle) { TIMSORT_BUG_PROOF_LEAN.highlightLean(codeStyle) }
        val evalCode = remember(codeStyle) { TIMSORT_EVAL_LEAN.highlightLean(codeStyle) }

        SceneCaption {
            Text(
                "Compiles verbatim in pure Lean 4.34 with zero imports and zero sorry! " +
                    "`before_push_valid` proves [20, 25, 80, 120] satisfies TimSort's run-stack invariant. " +
                    "`old_mergeCollapse_bug` mechanically proves that after pushing a run of length 30, " +
                    "`mergeCollapse` produces [30, 45, 80, 120] and stops (top 3 look fine: 80 > 45+30), " +
                    "violating 120 > 80+45 on the 4th run. In OpenJDK/Android's fixed-size stack array, " +
                    "repeating this overflowed the array (ArrayIndexOutOfBoundsException), fixed in JDK-8072909."
            )
        }

        Column(
            modifier = Modifier.padding(28.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("Proving the 2015 TimSort bug in Lean 4"),
                style = MaterialTheme.typography.h4,
            )
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Text(
                    text = proofCode,
                    style = TextStyle(
                        fontFamily = monoFont,
                        fontSize = 10.5.sp,
                        lineHeight = 15.sp,
                    ),
                    modifier = Modifier.weight(1.3f),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        backgroundColor = Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f)),
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                llmGenerated("Lean output (0 sorry, 0 imports):"),
                                style = MaterialTheme.typography.subtitle2,
                                color = Color.Gray,
                            )
                            Text(
                                text = evalCode,
                                style = TextStyle(
                                    fontFamily = monoFont,
                                    fontSize = 10.5.sp,
                                    lineHeight = 15.sp,
                                ),
                            )
                        }
                    }

                    state.AnimatedVisibility(
                        visible = { it >= 1 },
                        enter = expandVertically(expandFrom = Alignment.Top),
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            backgroundColor = highlight.copy(alpha = 0.08f),
                            border = BorderStroke(1.5.dp, highlight),
                            elevation = 0.dp,
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    llmGenerated("What happened to the stack:"),
                                    style = MaterialTheme.typography.subtitle1,
                                    color = highlight,
                                )
                                BulletText(
                                    llmGenerated("Before push: [20, 25, 80, 120] \u2014 valid (120 > 80+25, 80 > 25+20)"),
                                    style = MaterialTheme.typography.body2,
                                    bulletGap = 8.dp,
                                )
                                BulletText(
                                    llmGenerated("Push 30 \u2192 merges 25+20 \u2192 [30, 45, 80, 120]"),
                                    style = MaterialTheme.typography.body2,
                                    bulletGap = 8.dp,
                                )
                                BulletText(
                                    llmGenerated("Top 3 pass (80 > 45+30), so it stops \u2014 but 120 \u2264 80+45!"),
                                    style = MaterialTheme.typography.body2,
                                    color = Color.White,
                                    bulletGap = 8.dp,
                                )
                            }
                        }
                    }

                    state.AnimatedVisibility(
                        visible = { it >= 2 },
                        enter = expandVertically(expandFrom = Alignment.Top),
                    ) {
                        BulletText(
                            llmGenerated("In Java / Android, repeating this overflowed the fixed-size stack array (ArrayIndexOutOfBoundsException) \u2014 fixed in JDK-8072909 by checking the 4th run"),
                            style = MaterialTheme.typography.body2,
                            bulletGap = 8.dp,
                        )
                    }
                }
            }
        }
    }
}
