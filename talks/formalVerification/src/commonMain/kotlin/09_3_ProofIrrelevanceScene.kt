import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.ExperimentalTransitionApi
import androidx.compose.animation.core.createChildTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.ProvideTextStyle
import androidx.compose.material.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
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
import theme.PROOF_IMPL_STYLE
import theme.highlightLean
import theme.jetBrainsMono

private const val SQRT2_THEOREM_HEADER = "theorem sqrt_two_irrational : Irrational (Real.sqrt 2) := "

private val SQRT2_PROOF_BODY = """
by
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

private fun List<String>.highlightLeanTokens(codeStyle: CodeStyle): List<AnnotatedString> {
    val highlighted = joinToString("").highlightLean(codeStyle)
    return buildList {
        var index = 0
        for (token in this@highlightLeanTokens) {
            add(highlighted.subSequence(index, index + token.length))
            index += token.length
        }
    }
}

@OptIn(ExperimentalTransitionApi::class)
fun StoryboardBuilder.Scene09_3_ProofIrrelevanceScene() {
    scene(
        frameCount = 5,
        enterTransition = SceneEnter(Alignment.CenterEnd),
        exitTransition = SceneExit(Alignment.CenterEnd),
    ) {
        val state = transition.createChildTransition { it.toValue() }
        val isCollapsed = state.createChildTransition { it >= 1 }
        val codeStyle = LocalCodeStyle.current
        val highlight = LocalHighlightColor.current.invoke()
        val monoFont = jetBrainsMono

        val fullTokens = remember(codeStyle) {
            listOf(SQRT2_THEOREM_HEADER, SQRT2_PROOF_BODY).highlightLeanTokens(codeStyle)
        }
        val collapsedTokens = remember(codeStyle) {
            listOf(SQRT2_THEOREM_HEADER, "Impl").highlightLeanTokens(codeStyle)
        }
        val codeTransition = isCollapsed.createChildTransition { collapsed ->
            if (collapsed) collapsedTokens else fullTokens
        }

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
                ProvideTextStyle(
                    TextStyle(
                        fontFamily = monoFont,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .padding(16.dp)
                            .animateContentSize(
                                animationSpec = tween(
                                    durationMillis = DefaultMoveDurationMillis,
                                    delayMillis = DefaultFadeDurationMillis,
                                    easing = EaseInOut,
                                ),
                                clip = false,
                            ),
                    ) {
                        MagicText(codeTransition)
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                state.AnimatedVisibility(
                    visible = { it >= 1 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "You don't need to care about the proof if you know what is being proved",
                        style = MaterialTheme.typography.h5,
                        color = highlight,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 2 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        "In Lean 4, all proofs of a proposition (Prop) are indistinguishable and erased when compiled to runnable code",
                        style = MaterialTheme.typography.h5,
                    )
                }
                state.AnimatedVisibility(
                    visible = { it >= 3 },
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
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
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                ) {
                    BulletText(
                        buildAnnotatedString {
                            append("You can have an LLM write the proof ")
                            withStyle(PROOF_IMPL_STYLE.copy(fontFamily = monoFont)) {
                                append("Impl")
                            }
                            append(", and as long as it compiles you don't have to care what is in it ")
                            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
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
