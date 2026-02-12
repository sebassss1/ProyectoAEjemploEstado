/**
 * ProyectoA - Estados en Jetpack Compose con cálculo de importe de beneficio
 * https://proyectoa.com
 */

package proyectoa.com.proyectoaejemploestado

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Context.CLIPBOARD_SERVICE
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import proyectoa.com.proyectoaejemploestado.ui.theme.ProyectoAEjemploEstadoTheme
import java.text.NumberFormat
import java.util.Locale

sealed class Screen {
    object Welcome : Screen()
    object Calculator : Screen()
}


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            ProyectoAEjemploEstadoTheme {
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Welcome) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (currentScreen) {
                        is Screen.Welcome -> WelcomeScreen(
                            onStartClick = { currentScreen = Screen.Calculator }
                        )
                        is Screen.Calculator -> EstadoLayout()
                    }
                }
            }
        }
    }
}

@Composable
fun WelcomeScreen(onStartClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.moneda),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Calculadora de Beneficios Pro",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Esta aplicación te permite calcular rápidamente el margen de beneficio de cualquier importe. Solo tienes que introducir el importe base y el porcentaje deseado.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(48.dp))

        ElevatedButton(
            onClick = onStartClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.elevatedButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = "Comenzar",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            )
        }
    }
}

// Mostrar el layout completo de la app
@Composable
fun EstadoLayout() {
    // Declaramos las variables mutables para controlar los estados de los controles
    // hay varios controles, así que necesitamos varias variables
    var importeEntrada by remember { mutableStateOf("") }
    var porcBeneficioEntrada by remember { mutableStateOf("") }
    var redondeoEntradaAlza by remember { mutableStateOf(false) }
    var redondeoEntradaNormal by remember { mutableStateOf(false) }
    var noRedondeoEntrada by remember { mutableStateOf(true)}

    // Convertimos los valores de entrada y realizamos los cálculos
    // para algunas hay que hacer una conversión
    val importe = importeEntrada.toDoubleOrNull() ?: 0.0
    val porcBeneficio = porcBeneficioEntrada.toDoubleOrNull() ?: 0.0
    val importeBeneficio = calcularBeneficio(importe, porcBeneficio,
        redondeoEntradaAlza, redondeoEntradaNormal)

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Cálculo de Beneficio",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = stringResource(R.string.texto_informativo),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        val focusManager = LocalFocusManager.current

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                CampoNumero(
                    label = R.string.importe_base,
                    leadingIcon = R.drawable.moneda,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    value = importeEntrada,
                    onValueChanged = { importeEntrada = it },
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .fillMaxWidth(),
                )

                CampoNumero(
                    label = R.string.porcentaje_beneficio,
                    leadingIcon = R.drawable.porcentaje,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }),
                    value = porcBeneficioEntrada,
                    onValueChanged = { porcBeneficioEntrada = it },
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .fillMaxWidth(),
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Opciones de Redondeo",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 8.dp, start = 4.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                CampoNoRedondeo(
                    roundUp = noRedondeoEntrada,
                    onRoundUpChanged = {
                        noRedondeoEntrada = it
                        if (noRedondeoEntrada) {
                            redondeoEntradaAlza = false
                            redondeoEntradaNormal = false
                        }
                        if (!noRedondeoEntrada && !redondeoEntradaAlza && !redondeoEntradaNormal)
                            redondeoEntradaAlza = true
                    }
                )
                CampoRedondeoAlza(
                    roundUp = redondeoEntradaAlza,
                    onRoundUpChanged = {
                        redondeoEntradaAlza = it
                        if (redondeoEntradaAlza) {
                            redondeoEntradaNormal = false
                            noRedondeoEntrada = false
                        }
                    }
                )
                CampoRedondeoNormal(
                    roundUp = redondeoEntradaNormal,
                    onRoundUpChanged = {
                        redondeoEntradaNormal = it
                        if (redondeoEntradaNormal) {
                            redondeoEntradaAlza = false
                            noRedondeoEntrada = false
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Beneficio Estimado",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = importeBeneficio,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Black,
                    fontSize = 36.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                BotonCopiar {
                    copiarTextoPortapapeles(importeBeneficio, context)
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

/**
 * Mostrar un campo de introducción de texto con teclado numérico
 * Reutilizable: esta función servirá para dibujar todos los cuadros que se necesiten
*/
@Composable
fun CampoNumero(
    @StringRes label: Int,
    @DrawableRes leadingIcon: Int,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    value: String,
    onValueChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        singleLine = true,
        leadingIcon = { Icon(painter = painterResource(id = leadingIcon), null) },
        modifier = modifier,
        onValueChange = onValueChanged,
        label = { Text(stringResource(label)) },
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        )
    )
}

/**
 * Mostrar un switch (interruptor) para redondear el beneficio
 * con redondeo al alza
*/
@Composable
fun CampoRedondeoAlza(
    roundUp: Boolean,
    onRoundUpChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = stringResource(R.string.redondear_beneficio_alza))
        Switch(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.End),
            checked = roundUp,
            onCheckedChange = onRoundUpChanged
        )
    }
}

/**
 * Mostrar un switch (interruptor) para redondear el beneficio
 * con redondeo normal
*/
@Composable
fun CampoRedondeoNormal(
    roundUp: Boolean,
    onRoundUpChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = stringResource(R.string.redondear_beneficio))
        Switch(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.End),
            checked = roundUp,
            onCheckedChange = onRoundUpChanged
        )
    }
}

/**
 * Mostrar un switch (interruptor) para no redondear el beneficio
*/
@Composable
fun CampoNoRedondeo(
    roundUp: Boolean,
    onRoundUpChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = stringResource(R.string.sin_redondeo))
        Switch(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.End),
            checked = roundUp,
            onCheckedChange = onRoundUpChanged
        )
    }
}

/**
 * Calcula el importe de beneficio de un importe dado, aplicando un porcentaje dado
 * Devolverá el valor en string formateado
*/
private fun calcularBeneficio(importe: Double,
                              porcentajeBeneficio: Double = 10.0,
                              redondearAlza: Boolean,
                              redondearNormal: Boolean): String {
    var beneficio = porcentajeBeneficio / 100 * importe
    if (redondearAlza) {
        beneficio = kotlin.math.ceil(beneficio)
    }
    if (redondearNormal) {
        beneficio = kotlin.math.round(beneficio)
    }
    val beneficioFormateado = formatearNumeroSeparadorMiles(beneficio,"€")
    return beneficioFormateado
}

/**
 * Botón para copiar el beneficio al portapapeles
 */
@Composable
fun BotonCopiar(onClick: () -> Unit) {
    ElevatedButton(
        onClick = { onClick() },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = R.drawable.moneda),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text("Copiar Resultado")
        }
    }
}

/**
 * Formatea un número para devolver separador de miles y decimal en ES
*/
fun formatearNumeroSeparadorMiles(numero: Double, moneda: String = "€"): String {
    try {
        val formato = NumberFormat.getNumberInstance(Locale("es", "ES"))
        formato.minimumFractionDigits = 2
        formato.maximumFractionDigits = 2

        val numFormateado = formato.format(numero) + moneda
        return  numFormateado
    } catch (e: Exception) {
        return "0,00"
    }
}

/**
 * Copia el texto pasado como parámetro al portapapeles
 */
fun copiarTextoPortapapeles (texto: String, context: Context) {
    val clipboard = context.getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
    val clipData = ClipData.newPlainText("label", texto)
    clipboard.setPrimaryClip(clipData)
}