package com.example.appmibancosem2.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appmibancosem2.data.model.DemoData
import com.example.appmibancosem2.data.model.SimuladorPrestamo
import com.example.appmibancosem2.ui.theme.*

// ═══════════════════════════════════════════════════════════════
// M3 - HU-06: Historial de Transacciones
// ═══════════════════════════════════════════════════════════════

@Composable
fun TransaccionesScreen(onBack: () -> Unit) {
    var filtroSeleccionado by remember { mutableStateOf("todos") }

    val transaccionesFiltradas = when (filtroSeleccionado) {
        "debito" -> DemoData.transacciones.filter { it.esDebito() }
        "credito" -> DemoData.transacciones.filter { !it.esDebito() }
        else -> DemoData.transacciones
    }

    val totalDebitos = DemoData.transacciones.count { it.esDebito() }
    val totalCreditos = DemoData.transacciones.count { !it.esDebito() }

    Scaffold(
        topBar = {
            MiBancoTopBar(
                titulo = "Movimientos",
                mostrarBack = true,
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                TarjetaCuenta(cuenta = DemoData.cuenta)
                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Historial de Movimientos",
                    fontWeight = FontWeight.Bold,
                    color = NavyDark,
                    fontSize = 16.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "$totalDebitos débitos | $totalCreditos créditos",
                    color = GrayMedium,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filtroSeleccionado == "todos",
                        onClick = { filtroSeleccionado = "todos" },
                        label = { Text("Todos") }
                    )

                    FilterChip(
                        selected = filtroSeleccionado == "debito",
                        onClick = { filtroSeleccionado = "debito" },
                        label = { Text("Débitos") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RedNegative.copy(alpha = 0.15f),
                            selectedLabelColor = RedNegative
                        )
                    )

                    FilterChip(
                        selected = filtroSeleccionado == "credito",
                        onClick = { filtroSeleccionado = "credito" },
                        label = { Text("Créditos") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenPositive.copy(alpha = 0.15f),
                            selectedLabelColor = GreenPositive
                        )
                    )
                }

                Spacer(Modifier.height(12.dp))
            }

            items(transaccionesFiltradas) { tx ->
                FilaTransaccion(transaccion = tx)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// M4 - HU-08: Pago de Servicios
// ═══════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PagosScreen(onBack: () -> Unit) {
    var servicioSeleccionado by remember { mutableStateOf("") }
    var expandido by remember { mutableStateOf(false) }
    var numeroContrato by remember { mutableStateOf("") }
    var monto by remember { mutableStateOf("") }
    var mostrarErrores by remember { mutableStateOf(false) }
    var mostrarModal by remember { mutableStateOf(false) }
    var pagoRealizado by remember { mutableStateOf(false) }

    val servicioValido = servicioSeleccionado.isNotBlank()
    val contratoValido = numeroContrato.trim().length >= 6
    val montoDouble = monto.toDoubleOrNull()
    val montoValido = montoDouble != null && montoDouble > 0
    val formularioValido = servicioValido && contratoValido && montoValido

    Scaffold(
        topBar = {
            MiBancoTopBar(
                titulo = "Pago de Servicios",
                mostrarBack = true,
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (pagoRealizado) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, null, tint = GreenPositive)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "¡Pago realizado con éxito!",
                            color = GreenPositive,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = "Datos del servicio",
                fontWeight = FontWeight.SemiBold,
                color = NavyDark
            )

            ExposedDropdownMenuBox(
                expanded = expandido,
                onExpandedChange = { expandido = !expandido }
            ) {
                OutlinedTextField(
                    value = servicioSeleccionado,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Servicio") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido)
                    },
                    isError = mostrarErrores && !servicioValido,
                    supportingText = {
                        if (mostrarErrores && !servicioValido) {
                            Text("Selecciona un servicio")
                        }
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expandido,
                    onDismissRequest = { expandido = false }
                ) {
                    DemoData.servicios.forEach { srv ->
                        DropdownMenuItem(
                            text = { Text(srv.nombre) },
                            onClick = {
                                servicioSeleccionado = srv.nombre
                                expandido = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = numeroContrato,
                onValueChange = {
                    numeroContrato = it
                },
                label = { Text("Número de contrato") },
                leadingIcon = {
                    Icon(Icons.Default.Article, null, tint = NavyPrimary)
                },
                singleLine = true,
                isError = mostrarErrores && !contratoValido,
                supportingText = {
                    if (mostrarErrores && !contratoValido) {
                        Text("El contrato debe tener al menos 6 caracteres")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = monto,
                onValueChange = {
                    monto = it
                },
                label = { Text("Monto a pagar (S/)") },
                leadingIcon = {
                    Icon(Icons.Default.AttachMoney, null, tint = NavyPrimary)
                },
                singleLine = true,
                isError = mostrarErrores && !montoValido,
                supportingText = {
                    if (mostrarErrores && !montoValido) {
                        Text("Ingresa un monto válido mayor a 0")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (formularioValido) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F8FF)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Resumen del pago",
                            fontWeight = FontWeight.Bold,
                            color = NavyDark
                        )
                        Text("Servicio: $servicioSeleccionado", color = NavyDark)
                        Text("Contrato: $numeroContrato", color = NavyDark)
                        Text(
                            text = "Monto: S/ %,.2f".format(montoDouble ?: 0.0),
                            color = NavyPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Button(
                onClick = {
                    mostrarErrores = true
                    if (formularioValido) {
                        mostrarModal = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = formularioValido,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (formularioValido) NavyPrimary else Color.Gray
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Confirmar Pago",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (mostrarModal) {
        AlertDialog(
            onDismissRequest = { mostrarModal = false },
            title = { Text("Confirmar pago", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Servicio: $servicioSeleccionado")
                    Text("Contrato: $numeroContrato")
                    Text("Monto: S/ %,.2f".format(montoDouble ?: 0.0))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarModal = false
                        pagoRealizado = true
                        servicioSeleccionado = ""
                        numeroContrato = ""
                        monto = ""
                        mostrarErrores = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { mostrarModal = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// M5 - HU-10: Simulador de Préstamos
// ═══════════════════════════════════════════════════════════════
data class CuotaPrestamo(
    val mes: Int,
    val cuota: Double,
    val capital: Double,
    val interes: Double
)

fun generarPrimerasCuotas(
    monto: Double,
    tasaAnual: Double,
    cuotas: Int,
    cantidadMostrar: Int = 6
): List<CuotaPrestamo> {
    val r = tasaAnual / 100.0 / 12.0
    val cuotaFija = SimuladorPrestamo(
        monto = monto,
        tasaAnual = tasaAnual,
        cuotas = cuotas
    ).calcularCuota()

    var saldoPendiente = monto
    val resultado = mutableListOf<CuotaPrestamo>()

    for (mes in 1..minOf(cuotas, cantidadMostrar)) {
        val interesMes = saldoPendiente * r
        val capitalMes = cuotaFija - interesMes
        saldoPendiente -= capitalMes

        resultado.add(
            CuotaPrestamo(
                mes = mes,
                cuota = cuotaFija,
                capital = capitalMes,
                interes = interesMes
            )
        )
    }

    return resultado
}

@Composable
fun PrestamosScreen(onBack: () -> Unit) {
    var monto by remember { mutableStateOf(5000f) }
    var plazoIndex by remember { mutableStateOf(1) }
    var tasaIndex by remember { mutableStateOf(0) }

    val plazos = listOf(6, 12, 18, 24, 36, 48)
    val tasas = listOf(18.0, 24.0, 30.0, 36.0)

    val cuota by remember(monto, plazoIndex, tasaIndex) {
        derivedStateOf {
            SimuladorPrestamo(
                monto = monto.toDouble(),
                tasaAnual = tasas[tasaIndex],
                cuotas = plazos[plazoIndex]
            ).calcularCuota()
        }
    }

    val primerasCuotas = generarPrimerasCuotas(
        monto = monto.toDouble(),
        tasaAnual = tasas[tasaIndex],
        cuotas = plazos[plazoIndex]
    )

    Scaffold(
        topBar = {
            MiBancoTopBar(
                titulo = "Simulador de Préstamos",
                mostrarBack = true,
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyPrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Cuota mensual estimada", color = GoldLight, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "S/ %,.2f".format(cuota),
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "por ${plazos[plazoIndex]} meses",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Monto del préstamo", fontWeight = FontWeight.Medium, color = NavyDark)
                    Text("S/ %,.0f".format(monto), fontWeight = FontWeight.Bold, color = NavyPrimary)
                }

                Slider(
                    value = monto,
                    onValueChange = { monto = it },
                    valueRange = 1000f..50000f,
                    steps = 48,
                    colors = SliderDefaults.colors(
                        activeTrackColor = NavyPrimary,
                        thumbColor = NavyPrimary
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("S/ 1,000", fontSize = 11.sp, color = GrayMedium)
                    Text("S/ 50,000", fontSize = 11.sp, color = GrayMedium)
                }
            }

            Column {
                Text("Plazo", fontWeight = FontWeight.Medium, color = NavyDark)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    plazos.forEachIndexed { i, p ->
                        FilterChip(
                            selected = plazoIndex == i,
                            onClick = { plazoIndex = i },
                            label = { Text("${p}m", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Column {
                Text("Tasa anual", fontWeight = FontWeight.Medium, color = NavyDark)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tasas.forEachIndexed { i, t ->
                        FilterChip(
                            selected = tasaIndex == i,
                            onClick = { tasaIndex = i },
                            label = { Text("${t.toInt()}%", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldAccent,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4FF)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Resumen", fontWeight = FontWeight.SemiBold, color = NavyDark)

                    val totalPagar = cuota * plazos[plazoIndex]
                    val intereses = totalPagar - monto

                    FilaResumen("Monto solicitado", "S/ %,.2f".format(monto))
                    FilaResumen("Total intereses", "S/ %,.2f".format(intereses))
                    FilaResumen("Total a pagar", "S/ %,.2f".format(totalPagar))
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Primeras 6 cuotas",
                        fontWeight = FontWeight.SemiBold,
                        color = NavyDark
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Mes",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = GrayMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "Cuota",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = GrayMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "Capital",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = GrayMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "Interés",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = GrayMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    primerasCuotas.forEach { fila ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = fila.mes.toString(),
                                fontSize = 12.sp,
                                color = NavyDark,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "S/ %,.2f".format(fila.cuota),
                                fontSize = 12.sp,
                                color = NavyPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "S/ %,.2f".format(fila.capital),
                                fontSize = 12.sp,
                                color = GreenPositive,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "S/ %,.2f".format(fila.interes),
                                fontSize = 12.sp,
                                color = GoldAccent,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        HorizontalDivider(color = Color(0xFFEEEEEE))
                    }
                }
            }

            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Solicitar préstamo", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FilaResumen(label: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = GrayMedium, fontSize = 13.sp)
        Text(valor, fontWeight = FontWeight.Medium, color = NavyDark, fontSize = 13.sp)
    }
}

// ═══════════════════════════════════════════════════════════════
// M6 - HU-12: Meta de Ahorro
// ═══════════════════════════════════════════════════════════════

data class ProyeccionMes(
    val mes: Int,
    val deposito: Double,
    val interes: Double,
    val saldoProyectado: Double
)

fun calcularMesesParaMeta(
    saldoActual: Double,
    metaAhorro: Double,
    tasaAnual: Double,
    depositoMensual: Double
): Int {
    val tasaMensual = tasaAnual / 100.0 / 12.0
    var saldo = saldoActual
    var meses = 0

    while (saldo < metaAhorro && meses < 360) {
        val interes = saldo * tasaMensual
        saldo += interes + depositoMensual
        meses++
    }

    return meses
}

fun generarProyeccion6Meses(
    saldoActual: Double,
    tasaAnual: Double,
    depositoMensual: Double
): List<ProyeccionMes> {
    val tasaMensual = tasaAnual / 100.0 / 12.0
    val lista = mutableListOf<ProyeccionMes>()
    var saldo = saldoActual

    for (mes in 1..6) {
        val interes = saldo * tasaMensual
        saldo += interes + depositoMensual
        lista.add(
            ProyeccionMes(
                mes = mes,
                deposito = depositoMensual,
                interes = interes,
                saldoProyectado = saldo
            )
        )
    }

    return lista
}

@Composable
fun AhorroScreen(onBack: () -> Unit) {
    val ahorro = DemoData.cuentaAhorro
    val pct = ahorro.porcentaje()

    val tasaInteres = 3.5
    val depositoMensual = 500.0

    val falta = (ahorro.meta - ahorro.saldo).coerceAtLeast(0.0)
    val mesesMeta = calcularMesesParaMeta(
        saldoActual = ahorro.saldo,
        metaAhorro = ahorro.meta,
        tasaAnual = tasaInteres,
        depositoMensual = depositoMensual
    )
    val proyeccion = generarProyeccion6Meses(
        saldoActual = ahorro.saldo,
        tasaAnual = tasaInteres,
        depositoMensual = depositoMensual
    )

    val mensajeMotivacional = when {
        pct > 0.75f -> "¡Casi lo logras!"
        pct > 0.50f -> "¡Vas muy bien!"
        pct > 0.25f -> "¡Buen comienzo!"
        else -> "Cada sol cuenta!"
    }

    Scaffold(
        topBar = {
            MiBancoTopBar(
                titulo = "Cuenta de Ahorro",
                mostrarBack = true,
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = NavyPrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = ahorro.nombre,
                            color = GoldLight,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = ahorro.plazo,
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Ahorrado", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                            Text(
                                text = "S/ %,.2f".format(ahorro.saldo),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Meta", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                            Text(
                                text = "S/ %,.2f".format(ahorro.meta),
                                color = GoldLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp),
                        color = GreenPositive,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "%.0f%% completado".format(pct * 100),
                        color = GoldLight,
                        fontSize = 12.sp
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = mensajeMotivacional,
                        fontWeight = FontWeight.Bold,
                        color = NavyDark,
                        fontSize = 16.sp
                    )

                    Text(
                        text = "Te faltan S/ %,.2f para tu meta".format(falta),
                        color = NavyDark
                    )

                    Text(
                        text = "Alcanzarás tu meta en $mesesMeta meses (aprox.)",
                        color = NavyPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F8FF)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Proyección próximos 6 meses",
                        fontWeight = FontWeight.Bold,
                        color = NavyDark
                    )

                    proyeccion.forEach { fila ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Mes ${fila.mes}", color = GrayMedium, fontSize = 13.sp)
                            Text("Dep: S/ %,.0f".format(fila.deposito), fontSize = 13.sp, color = NavyDark)
                            Text("Int: S/ %,.2f".format(fila.interes), fontSize = 13.sp, color = GreenPositive)
                            Text("Saldo: S/ %,.2f".format(fila.saldoProyectado), fontSize = 13.sp, color = NavyPrimary)
                        }
                    }
                }
            }
        }
    }
}