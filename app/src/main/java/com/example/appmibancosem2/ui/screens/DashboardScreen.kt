package com.example.appmibancosem2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import com.example.appmibancosem2.data.model.Cuenta
import com.example.appmibancosem2.data.model.DemoData
import com.example.appmibancosem2.navigation.Screen
import com.example.appmibancosem2.ui.theme.*

@Composable
fun DashboardScreen(
    onNavigateTo: (Screen) -> Unit,
    onLogout: () -> Unit
) {
    val cuentaPrincipal = DemoData.cuenta

    val cuentaSecundaria = Cuenta(
        numero = "003-987654321",
        tipo = "Cuenta Ahorro",
        saldo = 3250.40,
        titular = "Carlos Mendoza Ríos"
    )

    Scaffold(
        topBar = { MiBancoTopBar(titulo = "Mi Banco") }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = null,
                    tint = NavyPrimary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Bienvenido, ${DemoData.cuenta.titular.split(" ").first()}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyDark
                )
            }

            TarjetaCuenta(cuenta = cuentaPrincipal)
            TarjetaCuenta(cuenta = cuentaSecundaria)

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Accesos rápidos",
                        fontWeight = FontWeight.SemiBold,
                        color = NavyDark,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        BotonAccesoRapido(
                            icono = Icons.Default.Receipt,
                            etiqueta = "Movimientos",
                            color = NavyPrimary,
                            onClick = { onNavigateTo(Screen.Transacciones) }
                        )
                        BotonAccesoRapido(
                            icono = Icons.Default.Payment,
                            etiqueta = "Pagar",
                            color = GreenPositive,
                            onClick = { onNavigateTo(Screen.Pagos) }
                        )
                        BotonAccesoRapido(
                            icono = Icons.Default.AccountBalance,
                            etiqueta = "Préstamos",
                            color = GoldAccent,
                            onClick = { onNavigateTo(Screen.Prestamos) }
                        )
                        BotonAccesoRapido(
                            icono = Icons.Default.Savings,
                            etiqueta = "Ahorro",
                            color = NavyLight,
                            onClick = { onNavigateTo(Screen.Ahorro) }
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Últimos movimientos",
                            fontWeight = FontWeight.SemiBold,
                            color = NavyDark
                        )
                        TextButton(onClick = { onNavigateTo(Screen.Transacciones) }) {
                            Text("Ver todos", color = GoldAccent, fontSize = 12.sp)
                        }
                    }

                    DemoData.transacciones.take(3).forEach { tx ->
                        FilaTransaccion(transaccion = tx)
                    }
                }
            }

            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Cerrar sesión")
            }
        }
    }
}