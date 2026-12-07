import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import components.LatexText
import components.llmGenerated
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
    val annotation: String,
)

private val SQRT2_STEPS = listOf(
    LeanProofStep(
        code = "import Mathlib",
        annotation = "Import Lean's community math library (Real.sqrt, Irrational, Rat, …)",
    ),
    LeanProofStep(
        code = "theorem sqrt_two_irrational : Irrational (Real.sqrt 2) := by",
        annotation = "Statement (the spec): √2 is irrational; `:= by` starts a tactic script (commands that build a kernel-checked proof)",
    ),
    LeanProofStep(
        code = """
            |  rintro ⟨r, hr⟩
            |  set p := r.num.natAbs
            |  set q := r.den
        """.trimMargin(),
        annotation = "English: \"Suppose √2 = p/q\". Assume rational r with (r : ℝ) = √2",
    ),
    LeanProofStep(
        code = """
            |  have hsq : p ^ 2 = 2 * q ^ 2 := by
            |    have h : (r : ℝ) ^ 2 = 2 := by rw [hr]; norm_num
            |    rw [Rat.cast_def] at h; field_simp at h
            |    have hZ : r.num ^ 2 = 2 * (q : ℤ) ^ 2 := by exact_mod_cast h
            |    zify; simpa [p] using hZ
        """.trimMargin(),
        annotation = "English: \"Multiply & square both sides: p² = 2q²\". Square hr, clear denom, cast to ℕ",
    ),
    LeanProofStep(
        code = """
            |  have hp : 2 ∣ p := Nat.prime_two.dvd_of_dvd_pow ⟨q ^ 2, hsq⟩
            |  have ⟨k, hk⟩ := hp
        """.trimMargin(),
        annotation = "English: \"So p² is even → p = 2k\". Prime 2 ∣ p² implies 2 ∣ p; unpack k",
    ),
    LeanProofStep(
        code = """
            |  have hq_sq : q ^ 2 = 2 * k ^ 2 := by grind
            |  have hq : 2 ∣ q := Nat.prime_two.dvd_of_dvd_pow ⟨k ^ 2, hq_sq⟩
        """.trimMargin(),
        annotation = "English: \"Substitute back: q² = 2k², so q is even\". `grind` automates the algebra (still kernel-checked)",
    ),
    LeanProofStep(
        code = """
            |  have h2 : 2 ∣ Nat.gcd p q := Nat.dvd_gcd hp hq
            |  have hcoprime : Nat.gcd p q = 1 := r.reduced
            |  omega
        """.trimMargin(),
        annotation = "English: \"Contradiction with gcd(p, q) = 1\". 2 ∣ gcd and gcd = 1; `omega` closes it",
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

        val highlightedSteps = remember(codeStyle) {
            SQRT2_STEPS.map { it.code.highlightLean(codeStyle) }
        }
        val codeTextStyle = TextStyle(
            fontFamily = monoFont,
            fontSize = 11.5.sp,
            lineHeight = 18.sp,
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

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.Top,
            ) {
                // Left: unified Lean code block with strictly uniform line pitch
                Card(
                    modifier = Modifier.weight(1.38f),
                    shape = RoundedCornerShape(8.dp),
                    backgroundColor = Color.White.copy(alpha = 0.03f),
                    border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.35f)),
                    elevation = 0.dp,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    ) {
                        SQRT2_STEPS.forEachIndexed { index, _ ->
                            val isActive = state.currentState == index
                            val isRevealed = state.currentState >= index
                            val stepAlpha by animateFloatAsState(if (isRevealed) 1f else 0f)
                            val activeBg by animateColorAsState(
                                if (isActive) highlight.copy(alpha = 0.13f) else Color.Transparent
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(stepAlpha)
                                    .background(activeBg)
                                    .padding(horizontal = 14.dp),
                            ) {
                                Text(
                                    text = highlightedSteps[index],
                                    style = codeTextStyle,
                                )
                            }
                            if (index == 0) {
                                // Standard blank line between `import Mathlib` and `theorem ...`
                                Spacer(Modifier.height(18.dp))
                            }
                        }
                    }
                }

                // Right: per-step annotations fading in together with their Lean code
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SQRT2_STEPS.forEachIndexed { index, step ->
                        val isActive = state.currentState == index

                        state.AnimatedVisibility(
                            visible = { it >= index },
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(6.dp),
                                backgroundColor = if (isActive) highlight.copy(alpha = 0.11f) else Color.White.copy(alpha = 0.03f),
                                border = BorderStroke(
                                    width = if (isActive) 1.5.dp else 1.dp,
                                    color = if (isActive) highlight else Color.Gray.copy(alpha = 0.3f),
                                ),
                                elevation = 0.dp,
                            ) {
                                Text(
                                    text = llmGenerated(step.annotation),
                                    style = TextStyle(
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.sp,
                                    ),
                                    color = if (isActive) highlight else MaterialTheme.colors.onSurface.copy(alpha = 0.78f),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
