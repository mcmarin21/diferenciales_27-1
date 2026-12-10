package dev.mcmarin21.diferenciales.domain

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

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
                    exponent("${((-1) * (a0 / a1)).f2()}x")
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
                        exponent("${raices[0].r.f2()}x")
                    },
                    buildAnnotatedString {
                        append("xe")
                        exponent("${raices[1].r.f2()}x")
                    }
                )
            } else {
                listOf(
                    buildAnnotatedString {
                        append("e")
                        exponent("${raices[0].r.f2()}x")
                    },
                    buildAnnotatedString {
                        append("e")
                        exponent("${raices[1].r.f2()}x")
                    }
                )
            }
        } else {
            listOf(
                buildAnnotatedString {
                    append("e")
                    exponent("${raices[0].r.f2()}x")
                    append("cos(${raices[0].i.f2()}x)")
                },
                buildAnnotatedString {
                    append("e")
                    exponent("${raices[0].r.f2()}x")
                    append("sen(${raices[0].i.f2()}x)")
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

    /** Máximo 2 decimales, sin ceros sobrantes (2, 1.5, 0.33) y sin "-0". */
    private fun Double.f2(): String {
        val s = formato.format(this)
        return if (s == "-0") "0" else s
    }

    private companion object {
        val formato = DecimalFormat("0.##", DecimalFormatSymbols(Locale.US))
    }
}