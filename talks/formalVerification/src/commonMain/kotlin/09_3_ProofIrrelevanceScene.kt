import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import components.BulletText
import dev.bnorm.storyboard.StoryboardBuilder
import dev.bnorm.storyboard.easel.assist.SceneCaption
import dev.bnorm.storyboard.layout.template.SceneEnter
import dev.bnorm.storyboard.layout.template.SceneExit
import dev.bnorm.storyboard.toValue
import theme.LocalCodeStyle
import theme.PROOF_IMPL_STYLE
import theme.highlightLean
import theme.jetBrainsMono

private val SQRT2_FULL_LEAN = """
theorem sqrt_two_irrational : Irrational (Real.sqrt 2) := by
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
""".trimIndent()

private val SQRT2_COLLAPSED_LEAN = """
theorem sqrt_two_irrational : Irrational (Real.sqrt 2) := Impl
""".trimIndent()

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene09_3_ProofIrrelevanceScene() {
    scene(
        frameCount = 5,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val codeStyle = LocalCodeStyle.current
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono

        val fullCode = remember(codeStyle) { SQRT2_FULL_LEAN.highlightLean(codeStyle) }
        val collapsedCode = remember(codeStyle) { SQRT2_COLLAPSED_LEAN.highlightLean(codeStyle) }

        SceneCaption {
            Text(
                "Under Curry-Howard, a theorem statement is a type (interface) and a proof is an implementation. " +
                    "Proof irrelevance in Lean (∀ {P : Prop} (h1 h2 : P), h1 = h2) means that once Lean's kernel " +
                    "checks a proof, you never need to read or care about the proof body; all proofs of a Prop are " +
                    "indistinguishable and erased at runtime. For the rest of this talk, we'll collapse verified proofs to `Impl`. " +
                    "You can have an LLM write the proof `Impl`, and as long as it compiles you don't have to care what is in it at all. " +
                    "And you definitely should not ever write a proof here yourself in practice!"
            )
        }

        Column(
            modifier = Modifier.padding(32.dp).fillMaxSize(),
        ) {
            Text(
                "Proof Irrelevance",
                style = MaterialTheme.typography.h3,
            )
            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                backgroundColor = highlight.copy(alpha = 0.08f),
                border = BorderStroke(1.5.dp, highlight),
                elevation = 0.dp,
            ) {
                state.AnimatedContent(
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                ) { frame ->
                    if (frame == 0) {
                        Text(
                            text = fullCode,
                            style = TextStyle(
                                fontFamily = monoFont,
                                fontSize = 11.5.sp,
                                lineHeight = 15.5.sp,
                            ),
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        Text(
                            text = collapsedCode,
                            style = TextStyle(
                                fontFamily = monoFont,
                                fontSize = 15.sp,
                                lineHeight = 22.sp,
                            ),
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "You don't need to care about the proof if you know what is being proved",
                        style = MaterialTheme.typography.h5,
                        color = highlight,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "In Lean 4, all proofs of a proposition (Prop) are indistinguishable and erased when compiled to runnable code",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        buildAnnotatedString {
                            append("For the rest of this talk, we'll collapse verified proofs to ")
                            withStyle(PROOF_IMPL_STYLE.copy(fontFamily = monoFont)) {
                                append("Impl")
                            }
                        },
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 4 },
                    enter = expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        buildAnnotatedString {
                            append("You can have an LLM write the proof ")
                            withStyle(PROOF_IMPL_STYLE.copy(fontFamily = monoFont)) {
                                append("Impl")
                            }
                            append(", and as long as it compiles you don't have to care what is in it ")
                            withStyle(androidx.compose.ui.text.SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)) {
                                append("at all")
                            }
                            append(" (with proper guardrails)")
                        },
                        style = MaterialTheme.typography.h5,
                        color = highlight,
                    )
                }
            }
        }
    }
}
