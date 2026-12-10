package dev.mcmarin21.diferenciales.domain

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle

class Ecuacion(
    val a2: Double,
    val a1: Double,
    val a0: Double
) {
    fun solve(): List<AnnotatedString> {
        if (a2 == 0.0 && a1 != 0.0) {
            return listOf(
                buildAnnotatedString {
                    append("e")
                    exponent("${(-1) * (a0 / a1)}")
                }
            )
        }

        if (a2 == 0.0) {
            return listOf(AnnotatedString("0"))
        }

        val polCaract = PolinomioCaracteristico(a2, a1, a0)
        val raices = polCaract.solve()

        return if (raices[0].i == 0.0) {
            if (raices[0] == raices[1]) {
                listOf(
                    buildAnnotatedString {
                        append("e")
                        exponent(raices[0].r.toString())
                    },
                    buildAnnotatedString {
                        append("xe")
                        exponent(raices[1].r.toString())
                    }
                )
            } else {
                listOf(
                    buildAnnotatedString {
                        append("e")
                        exponent(raices[0].r.toString())
                    },
                    buildAnnotatedString {
                        append("e")
                        exponent(raices[1].r.toString())
                    }
                )
            }
        } else {
            listOf(
                buildAnnotatedString {
                    append("e")
                    exponent(raices[0].r.toString())
                    append("cos(${raices[0].i}x)")
                },
                buildAnnotatedString {
                    append("e")
                    exponent(raices[0].r.toString())
                    append("sen(${raices[0].i})")
                }
            )
        }
    }

    private fun AnnotatedString.Builder.exponent(text: String) {
        withStyle(
            style = SpanStyle(
                baselineShift = BaselineShift.Superscript
            )
        ) {
            append(text)
        }
    }
}