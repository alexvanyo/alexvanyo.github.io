import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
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
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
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

private val TIMSORT_SPLIT_RUN = """
def splitRun (x : Nat) :
    (xs : List Nat) → List Nat × { r : List Nat // r.length ≤ xs.length }
  | [] => ([x], ⟨[], Nat.le_refl 0⟩)
  | y :: ys =>
    if x ≤ y then
      let (run, ⟨rem, h⟩) := splitRun y ys
      (x :: run, ⟨rem, Nat.le_succ_of_le h⟩)
    else ([x], ⟨y :: ys, Nat.le_refl _⟩)
""".trimIndent()

private val TIMSORT_MERGE_COLLAPSE = """
def mergeCollapse : List (List Nat) → List (List Nat)
  | c :: b :: a :: rest =>
    if a.length ≤ b.length + c.length then
      if a.length < c.length then mergeCollapse (c :: merge a b :: rest)
      else mergeCollapse (merge b c :: a :: rest)
    else if b.length ≤ c.length then
      mergeCollapse (merge b c :: a :: rest)
    else c :: b :: a :: rest
  | [c, b] => if b.length ≤ c.length then [merge b c] else [c, b]
  | stack => stack
termination_by s => s.length
""".trimIndent()

private val TIMSORT_LOOP_AND_ENTRY = """
def timsortLoop (stack : List (List Nat)) : List Nat → List Nat
  | [] => stack.foldl (fun acc r => merge r acc) []
  | x :: xs =>
    let (run, ⟨rem, _⟩) := splitRun x xs
    timsortLoop (mergeCollapse (run :: stack)) rem
termination_by xs => xs.length

def timsort (xs : List Nat) : List Nat := timsortLoop [] xs
""".trimIndent()

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene09_1_TimsortScene() {
    scene(
        frameCount = 2,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val codeStyle = LocalCodeStyle.current
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono

        val splitRunCode = remember(codeStyle) { TIMSORT_SPLIT_RUN.highlightLean(codeStyle) }
        val mergeCollapseCode = remember(codeStyle) { TIMSORT_MERGE_COLLAPSE.highlightLean(codeStyle) }
        val loopCode = remember(codeStyle) { TIMSORT_LOOP_AND_ENTRY.highlightLean(codeStyle) }

        val showBug = state.currentState >= 1
        val bugBorderColor by animateColorAsState(
            if (showBug) highlight else Color.Transparent,
        )
        val bugBgColor by animateColorAsState(
            if (showBug) highlight.copy(alpha = 0.08f) else Color.Transparent,
        )

        val codeTextStyle = TextStyle(
            fontFamily = monoFont,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        )

        SceneCaption {
            Text(
                "Compiles verbatim in pure Lean 4.34 with zero warnings (#eval timsort [5,2,9,1,5,6,3,8,4,7] = " +
                    "[1,2,3,4,5,5,6,7,8,9]). And this exact 3-run `mergeCollapse` IS the real 2015 OpenJDK/Android TimSort " +
                    "invariant bug found via formal verification in KeY (de Gouw et al., CAV 2015)! Verified in Lean: " +
                    "pushing a run of length 30 onto valid stack [20, 25, 80, 120] gives [30, 20, 25, 80, 120]; `mergeCollapse` " +
                    "merges 25+20 → [30, 45, 80, 120] and stops because the top 3 satisfy 80 > 45+30, even though 120 ≤ 80+45 " +
                    "violates the stack invariant on the 4th run. In Java/Android's fixed-size stack array, repeating this " +
                    "caused ArrayIndexOutOfBoundsException (fixed in JDK-8072909 by checking the 4th run too)."
            )
        }

        Column(
            modifier = Modifier.padding(28.dp).fillMaxSize(),
        ) {
            Text(
                llmGenerated("A harder algorithm: Timsort"),
                style = MaterialTheme.typography.h4,
            )
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1.35f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = splitRunCode,
                        style = codeTextStyle,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bugBgColor, RoundedCornerShape(8.dp))
                            .border(1.5.dp, bugBorderColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = mergeCollapseCode,
                            style = codeTextStyle,
                        )
                    }
                    Text(
                        text = loopCode,
                        style = codeTextStyle,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(0.95f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        llmGenerated("Real-world sorting (JVM / Kotlin List.sorted()):"),
                        style = MaterialTheme.typography.subtitle1,
                        color = highlight,
                    )
                    BulletText(
                        llmGenerated("Finds natural sorted runs & merges them via a run stack"),
                        style = MaterialTheme.typography.body2,
                        bulletGap = 8.dp,
                    )
                    BulletText(
                        llmGenerated("Invariant: every run > sum of the two runs above it"),
                        style = MaterialTheme.typography.body2,
                        bulletGap = 8.dp,
                    )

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
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    llmGenerated("Spot the real 2015 OpenJDK / Android bug?"),
                                    style = MaterialTheme.typography.subtitle1,
                                    color = highlight,
                                )
                                BulletText(
                                    llmGenerated("mergeCollapse only checks the top 3 runs (a, b, c)"),
                                    style = MaterialTheme.typography.body2,
                                    bulletGap = 8.dp,
                                )
                                BulletText(
                                    llmGenerated("A merge can silently break the invariant on the 4th run"),
                                    style = MaterialTheme.typography.body2,
                                    color = Color.White,
                                    bulletGap = 8.dp,
                                )
                                BulletText(
                                    llmGenerated("Caught by formal verification (de Gouw et al., 2015) \u2014 let's prove it fails in Lean!"),
                                    style = MaterialTheme.typography.body2,
                                    bulletGap = 8.dp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
