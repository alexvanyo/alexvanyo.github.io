import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import components.LatexText
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.LocalCodeStyle
import theme.highlightLean
import theme.jetBrainsMono

private data class LeanProofStep(
    val code: String,
    val comment: String,
)

private val SQRT2_STEPS = listOf(
    LeanProofStep(
        code = "import Mathlib",
        comment = "-- Mathlib: Real.sqrt, Irrational, Rat, …",
    ),
    LeanProofStep(
        code = "theorem sqrt_two_irrational : Irrational (Real.sqrt 2) := by",
        comment = "-- Spec: √2 is irrational; start tactic proof",
    ),
    LeanProofStep(
        code = """
            |  rintro ⟨r, hr⟩
            |  set p := r.num.natAbs
            |  set q := r.den
        """.trimMargin(),
        comment = """
            |-- English: "Suppose √2 = p/q"
            |-- Assume rational r with (r : ℝ) = √2
            |-- Set p = |r.num| and q = r.den
        """.trimMargin(),
    ),
    LeanProofStep(
        code = """
            |  have hsq : p ^ 2 = 2 * q ^ 2 := by
            |    have h : (r : ℝ) ^ 2 = 2 := by rw [hr]; norm_num
            |    rw [Rat.cast_def] at h; field_simp at h
            |    have hZ : r.num ^ 2 = 2 * (q : ℤ) ^ 2 := by exact_mod_cast h
            |    zify; simpa [p] using hZ
        """.trimMargin(),
        comment = """
            |-- English: "Multiply & square: p² = 2q²"
            |-- Square hr to get r² = 2
            |-- Clear denominator q
            |-- Lift equality to ℤ
            |-- Cast back to ℕ using p = |r.num|
        """.trimMargin(),
    ),
    LeanProofStep(
        code = """
            |  have hp : 2 ∣ p := Nat.prime_two.dvd_of_dvd_pow ⟨q ^ 2, hsq⟩
            |  have ⟨k, hk⟩ := hp
        """.trimMargin(),
        comment = """
            |-- English: "So p² is even → p = 2k"
            |-- Prime 2 ∣ p² implies 2 ∣ p; unpack k
        """.trimMargin(),
    ),
    LeanProofStep(
        code = """
            |  have hq_sq : q ^ 2 = 2 * k ^ 2 := by grind
            |  have hq : 2 ∣ q := Nat.prime_two.dvd_of_dvd_pow ⟨k ^ 2, hq_sq⟩
        """.trimMargin(),
        comment = """
            |-- English: "Substitute: q² = 2k², so 2 ∣ q"
            |-- grind automates algebra (kernel-checked)
        """.trimMargin(),
    ),
    LeanProofStep(
        code = """
            |  have h2 : 2 ∣ Nat.gcd p q := Nat.dvd_gcd hp hq
            |  have hcoprime : Nat.gcd p q = 1 := r.reduced
            |  omega
        """.trimMargin(),
        comment = """
            |-- English: "Contradiction with gcd(p, q) = 1"
            |-- Both 2 ∣ gcd and gcd = 1
            |-- omega closes the contradiction
        """.trimMargin(),
    ),
)

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene07_Sqrt2LeanScene() {
    scene(
        frameCount = SQRT2_STEPS.size,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val codeStyle = LocalCodeStyle.current
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono
        val density = LocalDensity.current

        val highlightedCode = remember(codeStyle) {
            SQRT2_STEPS.map { it.code.highlightLean(codeStyle) }
        }
        val commentColor = MaterialTheme.colors.onSurface.copy(alpha = 0.88f)
        val codeTextStyle = TextStyle(
            fontFamily = monoFont,
            fontSize = 11.sp,
            lineHeight = 21.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None,
            ),
        )

        // Track each step's exact vertical bounds inside the code Column so the highlight ring glides smoothly.
        val stepBoundsPx = remember { mutableStateMapOf<Int, Pair<Float, Float>>() }
        val activeIndex = state.currentState.coerceIn(0, SQRT2_STEPS.lastIndex)
        val activeBounds = stepBoundsPx[activeIndex]

        val ringTop by animateDpAsState(
            targetValue = with(density) { (activeBounds?.first ?: 0f).toDp() },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
        val ringHeight by animateDpAsState(
            targetValue = with(density) { (activeBounds?.second ?: 0f).toDp() },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )

        SceneCaption {
            Text(
                "Step-by-step walkthrough of our first Lean 4 proof, mapping each block of Lean directly to the " +
                    "English proof from the previous slide: (1) import Mathlib, (2) theorem statement & `:= by` tactic script " +
                    "(in VS Code, Lean's live Infoview shows remaining proof goals after every line, which is why it's an " +
                    "interactive theorem prover), (3) assume √2 = p/q via `rintro`, (4) derive p² = 2q², (5) 2 ∣ p and p = 2k, " +
                    "(6) substitute via `grind` to get 2 ∣ q, (7) contradiction with `r.reduced` closed by `omega`. " +
                    "Emphasize that tactics like `grind` and `omega` cannot cheat: they emit a low-level proof term checked by Lean's small kernel."
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 20.dp).fillMaxSize(),
        ) {
            LatexText(
                text = $$"""$\sqrt{2}$ is irrational: Lean 4""",
                style = MaterialTheme.typography.h4,
            )
            Spacer(Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                backgroundColor = Color.White.copy(alpha = 0.03f),
                border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.35f)),
                elevation = 0.dp,
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
                ) {
                    // Gliding highlight ring overlay (never alters line spacing)
                    if (activeBounds != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = ringTop)
                                .height(ringHeight)
                                .background(highlight.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                                .border(1.5.dp, highlight, RoundedCornerShape(6.dp)),
                        )
                    }

                    // Unified Lean code + aligned Lean `--` comments with strictly uniform line pitch
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SQRT2_STEPS.forEachIndexed { index, _ ->
                            val isRevealed = state.currentState >= index
                            val stepAlpha by animateFloatAsState(if (isRevealed) 1f else 0f)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { coords ->
                                        stepBoundsPx[index] = coords.positionInParent().y to coords.size.height.toFloat()
                                    }
                                    .alpha(stepAlpha)
                                    .padding(horizontal = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Text(
                                    text = highlightedCode[index],
                                    style = codeTextStyle,
                                    modifier = Modifier.weight(1.32f),
                                )
                                Text(
                                    text = SQRT2_STEPS[index].comment,
                                    style = codeTextStyle,
                                    color = commentColor,
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            if (index == 0) {
                                // Standard blank line between `import Mathlib` and `theorem ...`
                                Spacer(Modifier.height(21.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
