package dev.mcmarin21.diferenciales

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.mcmarin21.diferenciales.domain.Ecuacion
import dev.mcmarin21.diferenciales.domain.PolinomioCaracteristico
import dev.mcmarin21.diferenciales.ui.theme.DiferencialesTheme
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiferencialesTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PantallaEcuacion(Modifier.padding(innerPadding))
                }
            }
        }
    }
}

/* ---------------------------- Modelo de la UI ---------------------------- */

private data class Resultado(
    val polinomio: String,
    val raices: List<String>,
    val funciones: List<AnnotatedString>,
    val solucionGeneral: AnnotatedString,
)

/* ------------------------------ Pantalla ------------------------------ */

@Composable
fun PantallaEcuacion(modifier: Modifier = Modifier) {
    var a2 by rememberSaveable { mutableStateOf("") }
    var a1 by rememberSaveable { mutableStateOf("") }
    var a0 by rememberSaveable { mutableStateOf("") }
    var resultado by remember { mutableStateOf<Resultado?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Ecuación diferencial homogénea",
            style = MaterialTheme.typography.titleLarge
        )

        // a2 y'' + a1 y' + a0 y = 0
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CampoCoeficiente(a2, { a2 = it }, Modifier.weight(1f))
            Operador("y'' +")
            CampoCoeficiente(a1, { a1 = it }, Modifier.weight(1f))
            Operador("y' +")
            CampoCoeficiente(a0, { a0 = it }, Modifier.weight(1f))
            Operador("y = 0")
        }

        Button(onClick = {
            val v2 = aDouble(a2)
            val v1 = aDouble(a1)
            val v0 = aDouble(a0)
            when {
                v2 == null || v1 == null || v0 == null -> {
                    error = "Ingresa los tres coeficientes como números decimales válidos."
                    resultado = null
                }
                v2 == 0.0 && v1 == 0.0 -> {
                    error = "Los coeficientes de y'' y y' no pueden ser ambos cero."
                    resultado = null
                }
                else -> {
                    error = null
                    resultado = resolver(v2, v1, v0)
                }
            }
        }) {
            Text("Resolver")
        }

        error?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }

        resultado?.let { TarjetaResultado(it) }
    }
}

@Composable
private fun CampoCoeficiente(
    valor: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = valor,
        onValueChange = { nuevo ->
            // Solo dígitos, signo y separador decimal
            if (nuevo.all { it.isDigit() || it in "-.," }) onCambio(nuevo)
        },
        modifier = modifier,
        singleLine = true,
        textStyle = TextStyle(textAlign = TextAlign.Center, fontSize = 16.sp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}

@Composable
private fun Operador(texto: String) {
    Text(
        text = texto,
        fontSize = 18.sp,
        modifier = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
private fun TarjetaResultado(r: Resultado) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Seccion("Polinomio característico") {
                TextoResultado(AnnotatedString(r.polinomio))
            }
            HorizontalDivider()
            Seccion("Raíces") {
                r.raices.forEach { TextoResultado(AnnotatedString(it)) }
            }
            HorizontalDivider()
            Seccion("Funciones solución") {
                r.funciones.forEachIndexed { i, f ->
                    TextoResultado(buildAnnotatedString {
                        append("Y")
                        subindice("${i + 1}")
                        append(" = ")
                        append(f)
                    })
                }
            }
            HorizontalDivider()
            Seccion("Solución complementaria") {
                TextoResultado(r.solucionGeneral)
            }
        }
    }
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        contenido()
    }
}

@Composable
private fun TextoResultado(texto: AnnotatedString) {
    Text(text = texto, fontSize = 18.sp)
}

/* ------------------------------ Lógica ------------------------------ */

private fun aDouble(s: String): Double? =
    s.trim().replace(',', '.').toDoubleOrNull()

private fun resolver(a2: Double, a1: Double, a0: Double): Resultado {
    val funciones = Ecuacion(a2, a1, a0).solve()

    return if (a2 != 0.0) {
        val raices = PolinomioCaracteristico(a2, a1, a0).solve()
        Resultado(
            polinomio = polinomio(listOf(a2 to "m²", a1 to "m", a0 to "")),
            raices = raices.mapIndexed { i, raiz -> "m${subindiceTexto(i + 1)} = $raiz" },
            funciones = funciones,
            solucionGeneral = solucionGeneral(funciones)
        )
    } else {
        // Caso de primer orden: a1 y' + a0 y = 0
        Resultado(
            polinomio = polinomio(listOf(a1 to "m", a0 to "")),
            raices = listOf("m₁ = ${numero(-a0 / a1)}"),
            funciones = funciones,
            solucionGeneral = solucionGeneral(funciones)
        )
    }
}

/** Y_c = c₁Y₁ + c₂Y₂, sustituyendo cada Yᵢ por su función. */
private fun solucionGeneral(funciones: List<AnnotatedString>) = buildAnnotatedString {
    append("Y")
    subindice("c")
    append(" = ")
    funciones.forEachIndexed { i, f ->
        if (i > 0) append(" + ")
        append("c")
        subindice("${i + 1}")
        append(f)
    }
}

/** Construye p. ej. "2r² - 3r + 1 = 0", omitiendo términos nulos y coeficientes 1. */
private fun polinomio(terminos: List<Pair<Double, String>>): String {
    val sb = StringBuilder()
    terminos.filter { it.first != 0.0 }.forEachIndexed { idx, (coef, variable) ->
        if (idx == 0) {
            if (coef < 0) sb.append("-")
        } else {
            sb.append(if (coef < 0) " - " else " + ")
        }
        val absoluto = abs(coef)
        if (absoluto != 1.0 || variable.isEmpty()) sb.append(numero(absoluto))
        sb.append(variable)
    }
    if (sb.isEmpty()) sb.append("0")
    return sb.append(" = 0").toString()
}

/** Muestra enteros sin ".0" y evita "-0.0". */
private fun numero(d: Double): String {
    val v = if (d == 0.0) 0.0 else d
    return if (v % 1.0 == 0.0 && abs(v) < 1e15) v.toLong().toString() else v.toString()
}

private fun subindiceTexto(n: Int): String =
    n.toString().map { "₀₁₂₃₄₅₆₇₈₉"[it - '0'] }.joinToString("")

private fun AnnotatedString.Builder.subindice(texto: String) {
    withStyle(SpanStyle(baselineShift = BaselineShift.Subscript, fontSize = 0.75.em)) {
        append(texto)
    }
}

/* ------------------------------ Preview ------------------------------ */

@Preview(showBackground = true)
@Composable
private fun PantallaEcuacionPreview() {
    DiferencialesTheme {
        PantallaEcuacion()
    }
}