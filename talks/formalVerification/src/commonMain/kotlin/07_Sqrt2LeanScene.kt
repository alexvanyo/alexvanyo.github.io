import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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

private val IMPORT_LEAN = "import Mathlib"

private val THEOREM_STATEMENT_LEAN = "theorem sqrt_two_irrational : Irrational (Real.sqrt 2) := by"

private val THEOREM_PROOF_LEAN = """
  rintro ⟨r, hr⟩
  set p := r.num.natAbs
  set q := r.den
  have hsq : p ^ 2 = 2 * q ^ 2 := by
    have h : (r : ℝ) ^ 2 = 2 := by rw [hr]; norm_num
    rw [Rat.cast_def] at h; field_simp at h
    have hZ : r.num ^ 2 = 2 * (q : ℤ) ^ 2 := by exact_mod_cast h
    zify; simpa [p] using hZ
  have hp : 2 ∣ p := Nat.prime_two.dvd_of_dvd_pow ⟨q ^ 2, hsq⟩
  have ⟨k, hk⟩ := hp
  have hq_sq : q ^ 2 = 2 * k ^ 2 := by grind
  have hq : 2 ∣ q := Nat.prime_two.dvd_of_dvd_pow ⟨k ^ 2, hq_sq⟩
  have h2 : 2 ∣ Nat.gcd p q := Nat.dvd_gcd hp hq
  have hcoprime : Nat.gcd p q = 1 := r.reduced
  omega
""".trimIndent().prependIndent("  ")

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene07_Sqrt2LeanScene() {
    scene(
        frameCount = 3,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val codeStyle = LocalCodeStyle.current
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono

        val importCode = remember(codeStyle) { IMPORT_LEAN.highlightLean(codeStyle) }
        val statementCode = remember(codeStyle) { THEOREM_STATEMENT_LEAN.highlightLean(codeStyle) }
        val proofCode = remember(codeStyle) { THEOREM_PROOF_LEAN.highlightLean(codeStyle) }
        val codeTextStyle = TextStyle(
            fontFamily = monoFont,
            fontSize = 13.sp,
            lineHeight = 17.5.sp,
        )

        SceneCaption {
            Text(
                "Frame 1: explain `import Mathlib` — Lean's massive community-maintained math library providing `Real.sqrt`, " +
                    "`Irrational` (defined as `x ∉ Set.range ((↑) : ℚ → ℝ)`), `Rat.cast_def`, `Nat.prime_two.dvd_of_dvd_pow`, etc. " +
                    "(In practice Mathlib also ships `irrational_sqrt_two` directly!) " +
                    "Frame 2: highlight the Statement (what we claim) vs. the Proof (checked by Lean)."
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            LatexText(
                text = $$"""$\sqrt{2}$ is irrational: Lean 4""",
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val highlightMathlib = state.currentState == 1
                val showMathlibTooltip = state.currentState >= 1
                val showSpecAndProof = state.currentState >= 2

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    backgroundColor = when {
                        highlightMathlib -> highlight.copy(alpha = 0.08f)
                        showMathlibTooltip -> Color.White.copy(alpha = 0.03f)
                        else -> Color.Transparent
                    },
                    border = when {
                        highlightMathlib -> BorderStroke(1.5.dp, highlight)
                        showMathlibTooltip -> BorderStroke(1.dp, Color.Gray.copy(alpha = 0.45f))
                        else -> null
                    },
                    elevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = importCode,
                            style = codeTextStyle,
                        )
                        state.AnimatedVisibility(
                            visible = { it >= 1 },
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            Text(
                                text = llmGenerated("Mathlib \u2014 Lean's community math library (Real.sqrt, Irrational, Rat, \u2026)"),
                                style = MaterialTheme.typography.subtitle2,
                                color = if (highlightMathlib) highlight else Color.Gray,
                                modifier = Modifier.padding(start = 16.dp),
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    backgroundColor = if (showSpecAndProof) highlight.copy(alpha = 0.08f) else Color.Transparent,
                    border = if (showSpecAndProof) BorderStroke(1.5.dp, highlight) else null,
                    elevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = statementCode,
                            style = codeTextStyle,
                        )
                        state.AnimatedVisibility(
                            visible = { it >= 2 },
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            Text(
                                text = llmGenerated("Statement\n(the spec)"),
                                style = MaterialTheme.typography.subtitle1,
                                color = highlight,
                                modifier = Modifier.padding(start = 16.dp),
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    backgroundColor = if (showSpecAndProof) Color.White.copy(alpha = 0.04f) else Color.Transparent,
                    border = if (showSpecAndProof) BorderStroke(1.dp, Color.Gray.copy(alpha = 0.6f)) else null,
                    elevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = proofCode,
                            style = codeTextStyle,
                        )
                        state.AnimatedVisibility(
                            visible = { it >= 2 },
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            Text(
                                text = llmGenerated("Proof\n(checked by Lean)"),
                                style = MaterialTheme.typography.subtitle1,
                                color = Color.Gray,
                                modifier = Modifier.padding(start = 16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
