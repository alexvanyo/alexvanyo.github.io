import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import theme.LocalCodeStyle
import theme.highlightLean
import theme.jetBrainsMono

private val MERGESORT_LEAN = """
structure Item where
  key : Nat
  value : String
deriving BEq

def merge : List Item → List Item → List Item
  | [], ys => ys
  | xs, [] => xs
  | x :: xs, y :: ys =>
    if x.key ≤ y.key then x :: merge xs (y :: ys)
    else y :: merge (x :: xs) ys

def mergesort (xs : List Item) : List Item :=
  if h : xs.length ≤ 1 then xs
  else
    let mid := xs.length / 2
    merge (mergesort (xs.take mid)) (mergesort (xs.drop mid))
termination_by xs.length
""".trimIndent()

fun StoryboardBuilder.Scene08_MergesortImplScene() {
    scene(
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val codeStyle = LocalCodeStyle.current
        val monoFont = jetBrainsMono
        val highlightedCode = remember(codeStyle) { MERGESORT_LEAN.highlightLean(codeStyle) }

        SceneCaption {
            Text(
                "Talk through what Lean code looks like in practice: lots and lots of recursion (pure, total functions instead of mutable loops), " +
                    "pattern matching on lists (`[]` for empty, `x :: xs` for head + tail), and `termination_by xs.length` to prove that the recursion always ends " +
                    "(Lean checks that every recursive call strictly shrinks `xs.length`). " +
                    "Compiles verbatim in pure Lean 4.34 with zero imports (`#eval mergesort [5,2,9,1,5,6] = [1,2,5,5,6,9]`)."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                "From math to code: Mergesort",
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(20.dp))

            Text(
                text = highlightedCode,
                style = TextStyle(
                    fontFamily = monoFont,
                    fontSize = 14.5.sp,
                    lineHeight = 20.5.sp,
                ),
            )
        }
    }
}
