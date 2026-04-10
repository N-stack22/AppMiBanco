package com.example.appmibancosem2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appmibancosem2.data.model.Cuenta
import com.example.appmibancosem2.data.model.Transaccion
import com.example.appmibancosem2.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiBancoTopBar(
    titulo: String,
    mostrarBack: Boolean = false,
    onBack: () -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = titulo,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        },
        navigationIcon = {
            if (mostrarBack) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Regresar",
                        tint = Color.White
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = NavyPrimary
        )
    )
}

@Composable
fun TarjetaCuenta(cuenta: Cuenta, modifier: Modifier = Modifier) {
    val ultimos4 = cuenta.numero.takeLast(4)
    val numeroEnmascarado = "****$ultimos4"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(NavyPrimary, NavyLight)
                    )
                )
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldAccent.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = cuenta.tipo,
                            color = GoldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.CreditCard,
                        contentDescription = "Tarjeta",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column {
                    Text(
                        text = numeroEnmascarado,
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 14.sp,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Saldo disponible",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 12.sp
                    )

                    Text(
                        text = "S/ %,.2f".format(cuenta.saldo),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = cuenta.titular,
                        color = GoldLight,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun BotonAccesoRapido(
    icono: ImageVector,
    etiqueta: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledIconButton(
            onClick = onClick,
            modifier = Modifier.size(56.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = color.copy(alpha = 0.15f)
            )
        ) {
            Icon(
                imageVector = icono,
                contentDescription = etiqueta,
                tint = color,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = etiqueta,
            fontSize = 12.sp,
            color = NavyDark,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun FilaTransaccion(transaccion: Transaccion) {
    val esDebito = transaccion.esDebito()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(50),
            color = if (esDebito) RedNegative.copy(alpha = 0.12f)
            else GreenPositive.copy(alpha = 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (esDebito) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    contentDescription = if (esDebito) "Débito" else "Crédito",
                    tint = if (esDebito) RedNegative else GreenPositive
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaccion.descripcion,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = NavyDark
            )
            Text(
                text = transaccion.fecha,
                fontSize = 12.sp,
                color = GrayMedium
            )
        }

        Text(
            text = (if (esDebito) "- " else "+ ") + transaccion.montoFormateado(),
            color = if (esDebito) RedNegative else GreenPositive,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }

    HorizontalDivider(color = Color(0xFFEEEEEE))
}