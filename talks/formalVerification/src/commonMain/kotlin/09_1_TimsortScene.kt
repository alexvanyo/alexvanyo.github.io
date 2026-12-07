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

private val RUNSORT_SPLIT_RUN = """
def splitRun (x : Nat) : (xs : List Nat) → List Nat × { r : List Nat // r.length ≤ xs.length }
  | [] => ([x], ⟨[], Nat.le_refl 0⟩)
  | y :: ys => if x ≤ y then let (run, ⟨rem, h⟩) := splitRun y ys; (x :: run, ⟨rem, Nat.le_succ_of_le h⟩)
               else ([x], ⟨y :: ys, Nat.le_refl _⟩)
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

private val RUNSORT_LOOP = """
def runSortLoop (stack : List (List Nat)) : List Nat → List Nat
  | [] => stack.foldl (fun acc r => merge r acc) []
  | x :: xs => let (run, ⟨rem, _⟩) := splitRun x xs; runSortLoop (mergeCollapse (run :: stack)) rem
""".trimIndent()

private val INVARIANT_GOAL_LEAN = """
def stackInv : List (List Nat) → Prop
  | c :: b :: a :: rest =>
    a.length > b.length + c.length ∧ b.length > c.length ∧ stackInv (b :: a :: rest)
  | [c, b] => b.length > c.length
  | _ => True

theorem push_preserves_inv (run : List Nat) (s : List (List Nat)) (h : stackInv s) :
    stackInv (mergeCollapse (run :: s)) := by ...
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

        val splitRunCode = remember(codeStyle) { RUNSORT_SPLIT_RUN.highlightLean(codeStyle) }
        val mergeCollapseCode = remember(codeStyle) { RUNSORT_MERGE_COLLAPSE.highlightLean(codeStyle) }
        val loopCode = remember(codeStyle) { RUNSORT_LOOP.highlightLean(codeStyle) }
        val goalCode = remember(codeStyle) { INVARIANT_GOAL_LEAN.highlightLean(codeStyle) }

        val zoomedIn = state.currentState >= 1
        val focusFontSize by animateFloatAsState(if (zoomedIn) 13.sp.value else 10.5.sp.value)
        val focusLineHeight by animateFloatAsState(if (zoomedIn) 18.sp.value else 14.sp.value)
        val focusBorderColor by animateColorAsState(if (zoomedIn) highlight else Color.Gray.copy(alpha = 0.35f))
        val focusBgColor by animateColorAsState(
            if (zoomedIn) highlight.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.03f)
        )

        val smallCodeStyle = TextStyle(
            fontFamily = monoFont,
            fontSize = 9.5.sp,
            lineHeight = 13.sp,
        )

        SceneCaption {
            Text(
                "Walk through Timsort as if we're implementing and trying to verify it ourselves (save the 2015 bug reveal for the next slide!). " +
                    "Frame 0 shows the whole implementation: split into natural sorted runs, push each run onto a stack, " +
                    "and collapse adjacent runs to keep the stack bounded (every run > sum of the two runs above it). " +
                    "Note on syntax: `{ r : List Nat // r.length ≤ xs.length }` is a subtype pairing `r` with a proof it didn't grow (not a `//` comment). " +
                    "Frame 1 zooms directly into `mergeCollapse` and states the invariant theorem we want to prove."
            )
        }

        Column(
            modifier = Modifier.padding(28.dp).fillMaxSize(),
        ) {
            Text(
                "Timsort",
                style = MaterialTheme.typography.h4,
            )
            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.AnimatedVisibility(
                    visible = { it == 0 },
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                        ) {
                            BulletText(
                                llmGenerated("Find natural sorted runs & push onto a stack"),
                                style = MaterialTheme.typography.body1,
                                bulletGap = 8.dp,
                                modifier = Modifier.weight(1f),
                            )
                            BulletText(
                                llmGenerated("Invariant: every run > sum of the two runs above it"),
                                style = MaterialTheme.typography.body1,
                                color = highlight,
                                bulletGap = 8.dp,
                                modifier = Modifier.weight(1.1f),
                            )
                        }
                        Text(
                            text = splitRunCode,
                            style = smallCodeStyle,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                }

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

                state.AnimatedVisibility(
                    visible = { it == 0 },
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Text(
                        text = loopCode,
                        style = smallCodeStyle,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }

                state.AnimatedVisibility(
                    visible = { it >= 1 },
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
                                llmGenerated("Goal: prove pushing a run onto a valid stack preserves stackInv"),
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
