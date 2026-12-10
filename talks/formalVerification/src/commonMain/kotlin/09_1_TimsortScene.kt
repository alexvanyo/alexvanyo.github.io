import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.LocalCodeStyle
import theme.highlightLean
import theme.jetBrainsMono

private val TIMSORT_ENTRY = """
def timsort (xs : List Nat) : List Nat :=
  runSortLoop (maxStack xs.length) [] xs
""".trimIndent()

private val TIMSORT_LOOP = """
def splitRun (x : Nat) (xs : List Nat) : List Nat × List Nat := -- ...

def runSortLoop (cap : Nat) (stack : List (List Nat)) : List Nat → List Nat
  | [] => stack.foldl (fun acc r => merge r acc) []
  | x :: xs => let (run, rem) := splitRun x xs
               if stack.length + 1 > cap then []
               else runSortLoop cap (mergeCollapse (run :: stack)) rem
""".trimIndent()

private val RUNSORT_MERGE_COLLAPSE = """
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

private val TIMSORT_GOAL_LEAN = """
theorem timsort_sorted (xs : List Nat) :
    let ys := timsort xs
    ∀ i (h : i + 1 < ys.length), ys[i] ≤ ys[i + 1] := by ...

theorem timsort_permutation (xs : List Nat) :
    ∀ x, (timsort xs).count x = xs.count x := by ...
""".trimIndent()

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene09_1_TimsortScene() {
    scene(
        frameCount = 4,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val codeStyle = LocalCodeStyle.current
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono

        val entryCode = remember(codeStyle) { TIMSORT_ENTRY.highlightLean(codeStyle) }
        val loopCode = remember(codeStyle) { TIMSORT_LOOP.highlightLean(codeStyle) }
        val mergeCollapseCode = remember(codeStyle) { RUNSORT_MERGE_COLLAPSE.highlightLean(codeStyle) }
        val goalCode = remember(codeStyle) { TIMSORT_GOAL_LEAN.highlightLean(codeStyle) }

        val zoomedIn = state.currentState >= 3
        val focusFontSize by animateFloatAsState(if (zoomedIn) 13.sp.value else 10.5.sp.value)
        val focusLineHeight by animateFloatAsState(if (zoomedIn) 18.sp.value else 14.sp.value)
        val focusBorderColor by animateColorAsState(if (zoomedIn) highlight else Color.Gray.copy(alpha = 0.45f))
        val focusBgColor by animateColorAsState(
            if (zoomedIn) highlight.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.03f)
        )

        val entryFontSize by animateFloatAsState(if (state.currentState == 0) 15.sp.value else 10.sp.value)
        val entryLineHeight by animateFloatAsState(if (state.currentState == 0) 21.sp.value else 14.sp.value)

        val smallCodeStyle = TextStyle(
            fontFamily = monoFont,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        )

        SceneCaption {
            Text(
                "Build up Timsort piece by piece (save the 2015 bug reveal for the next slide!). " +
                    "Frame 0: Anchor on `def timsort (xs : List Nat) : List Nat` — find natural sorted runs and push onto a fixed-size stack (`cap = maxStack xs.length`). " +
                    "Frame 1: Reveal `splitRun` and `runSortLoop` — push each run, call `mergeCollapse`, and bail out if the stack ever exceeds `cap`. " +
                    "Frame 2: Reveal the run-length invariant (every run's length > sum of the two run lengths above it, keeping stack height Fibonacci-bounded) and `mergeCollapse`. " +
                    "Frame 3: Focus on `mergeCollapse` and state the exact same sorting correctness goals we wrote for Mergesort (`timsort_sorted` and `timsort_permutation`)."
            )
        }

        Column(
            modifier = Modifier.padding(28.dp).fillMaxSize(),
        ) {
            Text(
                "Timsort",
                style = MaterialTheme.typography.h4,
            )
            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.AnimatedVisibility(
                    visible = { it <= 2 },
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BulletText(
                            "Find natural sorted runs and push onto a fixed-size stack",
                            style = MaterialTheme.typography.body1,
                            bulletGap = 8.dp,
                        )
                        Text(
                            text = entryCode,
                            style = TextStyle(
                                fontFamily = monoFont,
                                fontSize = entryFontSize.sp,
                                lineHeight = entryLineHeight.sp,
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                }

                state.AnimatedVisibility(
                    visible = { it in 1..2 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Text(
                        text = loopCode,
                        style = smallCodeStyle,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }

                state.AnimatedVisibility(
                    visible = { it == 2 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    BulletText(
                        "Invariant: every run's length > sum of the two run lengths above it",
                        style = MaterialTheme.typography.body1,
                        color = highlight,
                        bulletGap = 8.dp,
                    )
                }

                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(focusBgColor, RoundedCornerShape(8.dp))
                            .border(1.5.dp, focusBorderColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = mergeCollapseCode,
                            style = TextStyle(
                                fontFamily = monoFont,
                                fontSize = focusFontSize.sp,
                                lineHeight = focusLineHeight.sp,
                            ),
                        )
                    }
                }

                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        backgroundColor = Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.55f)),
                        elevation = 0.dp,
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                "Goal: prove timsort is a proper sorting method (just like mergesort)",
                                style = MaterialTheme.typography.subtitle2,
                                color = highlight,
                            )
                            Text(
                                text = goalCode,
                                style = TextStyle(
                                    fontFamily = monoFont,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
