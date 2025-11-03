package com.example.calculadorasalarioneto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

data class CamposSalario(
    val salarioBrutoAnual: Double = 30000.0,
    val numeroPagas: Int = 14,
    val estadoCivil: EstadoCivil = EstadoCivil.SOLTERO, //Valor de variable tipo enum
    val numeroHijos: Int = 0,
    val discapacidad: Boolean = false,
    val anticiposMensuales: Double = 0.0, //Se consideran los anticipos como deducciones en la nómina
    val plusTransporteMensual: Double = 0.0
)

data class ResultadoNomina(
    val salarioBrutoAnual: Double,
    val salarioBrutoPorPaga: Double,
    val irpfAnual: Double,
    val irpfPorPaga: Double,
    val deduccionesAnuales: Double,
    val deduccionesPorPaga: Double,
    val salarioNetoAnual: Double,
    val salarioNetoPorPaga: Double
)

enum class EstadoCivil { SOLTERO, CASADO } //Clase de tipo enum. 2 valores posibles para el Estado
                                            //civil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MyApp { AppContenido() } }
    }
}

@Composable
fun MyApp(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = lightColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize()) { content() }
    }
}

private sealed class Screen {
    data object Input: Screen()
    data class Result(val result: ResultadoNomina): Screen()
}

@Composable
fun AppContenido() {
    var screen by remember { mutableStateOf<Screen>(Screen.Input) }
    when (val s = screen) {
        Screen.Input -> PantallaPeticionDatos(
            onCalcular = { input -> screen = Screen.Result(calcularNomina(input)) }
        )
        is Screen.Result -> PantallaResultados(
            result = s.result,
            onVolver = { screen = Screen.Input }
        )
    }
}

@Composable
fun PantallaPeticionDatos(onCalcular: (CamposSalario) -> Unit) {
    var form by remember { mutableStateOf(CamposSalario()) }
    val scroll = rememberScrollState()

    Scaffold(topBar = { SmallTopAppBar(title = { Text("Calculadora de salario neto") }) }) {
        padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CajaTexto(
                        "Salario bruto anual (€)",
                        form.salarioBrutoAnual.toString(),
                        { v -> v.toDoubleOrNull()?.let { form = form.copy(salarioBrutoAnual = it) } },
                        KeyboardType.Number
                    )
                    FilaSelector(
                        "Número de pagas",
                        listOf("12", "14"),
                        form.numeroPagas.toString()
                    ) { sel -> form = form.copy(numeroPagas = sel.toInt()) }
                    FilaSelector(
                        "Estado civil",
                        listOf("Soltero", "Casado"),
                        form.estadoCivil.name.lowercase().replaceFirstChar(Char::titlecase)
                    ) { sel -> form = form.copy(estadoCivil = if (sel == "Casado") EstadoCivil.CASADO else EstadoCivil.SOLTERO) }
                    CajaTexto(
                        "Número de hijos",
                        form.numeroHijos.toString(),
                        { v -> v.toIntOrNull()?.let { form = form.copy(numeroHijos = it) } },
                        KeyboardType.Number
                    )
                    FilaCheck("Discapacidad", form.discapacidad) { form = form.copy(discapacidad = it) }
                    CajaTexto(
                        "Anticipos / deducciones mensuales (€)",
                        form.anticiposMensuales.toString(),
                        { v -> v.toDoubleOrNull()?.let { form = form.copy(anticiposMensuales = it) } },
                        KeyboardType.Number
                    )
                    CajaTexto(
                        "Plus transporte mensual (neto) (€)",
                        form.plusTransporteMensual.toString(),
                        { v -> v.toDoubleOrNull()?.let { form = form.copy(plusTransporteMensual = it) } },
                        KeyboardType.Number
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(onClick = { onCalcular(form) }) { Text("Calcular") }
                    }
                }
            }
        }
    }
}

@Composable
fun SmallTopAppBar(title: @Composable () -> Unit) {

}

@Composable
fun PantallaResultados(result: ResultadoNomina, onVolver: () -> Unit) {
    Scaffold(topBar = { SmallTopAppBar(title = { Text("Resultados") }) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ResFila("Salario bruto anual", eur(result.salarioBrutoAnual))
                    ResFila("Salario bruto / paga", eur(result.salarioBrutoPorPaga))
                    ResFila("IRPF anual", eur(result.irpfAnual))
                    ResFila("IRPF / paga", eur(result.irpfPorPaga))
                    ResFila("Deducciones anuales", eur(result.deduccionesAnuales))
                    ResFila("Deducciones / paga", eur(result.deduccionesPorPaga))
                    ResFilaImportante("Salario NETO anual", eur(result.salarioNetoAnual))
                    ResFilaImportante("Salario NETO / paga", eur(result.salarioNetoPorPaga))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(onClick = onVolver) { Text("Volver") }
                    }
                }
            }
        }
    }
}

@Composable
fun CajaTexto(etiqueta: String, valor: String, onValor: (String) -> Unit, tipo: KeyboardType) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValor,
        label = { Text(etiqueta) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = tipo),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun FilaSelector(etiqueta: String, opciones: List<String>, seleccionado: String, onSeleccion: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(etiqueta, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            opciones.forEach { opt ->
                val isSel = opt == seleccionado
                if (isSel) Button(onClick = { onSeleccion(opt) }) { Text(opt) }
                else OutlinedButton(onClick = { onSeleccion(opt) }) { Text(opt) }
            }
        }
    }
}

@Composable
fun FilaCheck(texto: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onChecked)
        Text(texto)
    }
}

@Composable
fun ResFila(titulo: String, valor: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(titulo)
        Text(valor)
    }
}

@Composable
fun ResFilaImportante(titulo: String, valor: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(titulo, style = MaterialTheme.typography.titleMedium)
        Text(valor, style = MaterialTheme.typography.titleMedium)
    }
}

fun calcularNomina(input: CamposSalario): ResultadoNomina {
    val pagas = input.numeroPagas
    val bruto = input.salarioBrutoAnual
    val ssAnual = (bruto * 0.0635).coerceAtMost(4500.0) //los trabajadores aportan
    // aproximadamente un 6,35% de su salario bruto anual a la Seguridad Social (contingencias comunes),
    val baseIrpf = (bruto - ssAnual).coerceAtLeast(0.0)
    val irpfBruto = irpfFicticio(baseIrpf)
    val ajusteEstado = if (input.estadoCivil == EstadoCivil.CASADO) -600.0 else 0.0
    val ajusteHijos = (-300.0 * input.numeroHijos).coerceAtLeast(-1800.0)
    //Por cada hijo, se restan 300€ de la cantidad de IRPF que saldría.
    val ajusteDisc = if (input.discapacidad) -800.0 else 0.0
    val irpfAnual = (irpfBruto + ajusteEstado + ajusteHijos + ajusteDisc).coerceAtLeast(0.0)
    val deduccionesAnuales = (input.anticiposMensuales * 12).coerceAtLeast(0.0)
    val plusTransporteAnual = input.plusTransporteMensual * 12
    val netoAnual = (bruto - ssAnual - irpfAnual - deduccionesAnuales) + plusTransporteAnual
    return ResultadoNomina(
        bruto,
        bruto / pagas,
        irpfAnual,
        irpfAnual / pagas,
        deduccionesAnuales,
        deduccionesAnuales / pagas,
        netoAnual,
        netoAnual / pagas
    )
}

private fun irpfFicticio(base: Double): Double {
    var r = base
    var t = 0.0
    fun tramo(c: Double, p: Double) { val a = c.coerceAtMost(r); t += a*p; r -= a }
    //r = lo que queda por aplicar impuestos (restante)
    // c = cuánto abarca el tramo del IRPF
    // p = porcentaje aplicado en ese tramo
    // coerceAtMost significa que toma el valor más pequeño entre c y r.

    tramo(12000.0,0.0)
    if(r<=0) return t
    tramo(8000.0,0.09)
    if(r<=0) return t
    tramo(15000.0,0.15)
    if(r<=0) return t
    tramo(25000.0,0.22)
    if(r<=0) return t
    t += r * 0.30
    return t
}

private fun eur(v: Double) = "%.2f €".format(v)
//Convierte un número (Double) en un texto con formato moneda con dos decimales y el símbolo €

@Preview(showBackground = true)
@Composable
fun PreviewInput() {
    MyApp { PantallaPeticionDatos(onCalcular = {}) }
}

@Preview(showBackground = true)
@Composable
fun PreviewResultados() {
    val demo = ResultadoNomina(30000.0, 2142.86, 2500.0, 178.57, 600.0, 42.86, 25000.0, 1785.71)
    MyApp { PantallaResultados(result = demo, onVolver = {}) }
}