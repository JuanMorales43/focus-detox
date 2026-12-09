package com.focusdetox.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Dim = Color(0xFF8A8A8A)

@Composable
fun PomodoroScreen() {
    val context = LocalContext.current
    refreshTick()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var askStart by remember { mutableStateOf(false) }
    var askStop by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(250)
            now = System.currentTimeMillis()
        }
    }

    val phase = Pomodoro.phase

    fun start() {
        if (Prefs.askSamsungMode) askStart = true else Pomodoro.startOrResume(context)
    }

    fun stop() {
        Pomodoro.stop(context)
        if (Prefs.askSamsungMode) askStop = true
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { OptionsMenu() }
        if (phase == Phase.IDLE) {
            SetupView(onStart = ::start)
        } else {
            RunningView(now = now, onStop = ::stop)
        }
    }

    if (askStart) {
        AlertDialog(
            onDismissRequest = { askStart = false },
            title = { Text("Activa el modo Trabajo") },
            text = {
                Text(
                    "Antes de empezar, enciende tu modo Trabajo de Samsung. Lo mas rapido: desliza dos veces " +
                        "desde arriba y toca Modos > Trabajo. Tambien puedes abrir Modos desde aqui."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    askStart = false
                    Pomodoro.startOrResume(context)
                }) { Text("Ya esta, empezar") }
            },
            dismissButton = {
                TextButton(onClick = {
                    askStart = false
                    Pomodoro.startOrResume(context)
                    SamsungModes.open(context)
                }) { Text("Abrir Modos y empezar") }
            },
        )
    }

    if (askStop) {
        AlertDialog(
            onDismissRequest = { askStop = false },
            title = { Text("Pomodoro detenido") },
            text = { Text("Recuerda apagar el modo Trabajo de Samsung si ya terminaste.") },
            confirmButton = { TextButton(onClick = { askStop = false }) { Text("Listo") } },
            dismissButton = {
                TextButton(onClick = {
                    askStop = false
                    SamsungModes.open(context)
                }) { Text("Abrir Modos") }
            },
        )
    }
}

/** Menu de tres puntos con las opciones secundarias. */
@Composable
private fun OptionsMenu() {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) { Icon(Icons.Filled.MoreVert, contentDescription = "Opciones") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            CheckItem("Empezar el siguiente bloque solo", Prefs.autoStart) { Prefs.autoStart = it }
            CheckItem("Recordarme el modo Trabajo de Samsung", Prefs.askSamsungMode) { Prefs.askSamsungMode = it }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text("Restablecer tiempos (25:00 y 05:00)") },
                onClick = {
                    Prefs.workSec = 25 * 60
                    Prefs.breakSec = 5 * 60
                    open = false
                },
            )
            DropdownMenuItem(
                text = { Text("Bloques de trabajo completados: ${Prefs.completed}", color = Dim) },
                onClick = { },
                enabled = false,
            )
        }
    }
}

@Composable
private fun CheckItem(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    DropdownMenuItem(
        text = { Text(text) },
        onClick = { onChange(!checked) },
        leadingIcon = {
            if (checked) Icon(Icons.Filled.Check, contentDescription = null)
            else Spacer(Modifier.size(24.dp))
        },
    )
}

/** Antes de empezar: ruedas de minutos y segundos para elegir el tiempo de trabajo y de descanso. */
@Composable
private fun SetupView(onStart: () -> Unit) {
    var editing by remember { mutableStateOf(Phase.WORK) }
    val total = if (editing == Phase.WORK) Prefs.workSec else Prefs.breakSec
    val minutes = total / 60
    val seconds = total % 60

    fun save(m: Int, s: Int) {
        val sec = (m * 60 + (if (m >= 90) 0 else s)).coerceIn(Pomodoro.MIN_SEC, Pomodoro.MAX_SEC)
        if (editing == Phase.WORK) Prefs.workSec = sec else Prefs.breakSec = sec
    }

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PhaseChip("Trabajo  ${Pomodoro.format(Prefs.workSec * 1000L)}", editing == Phase.WORK) { editing = Phase.WORK }
            PhaseChip("Descanso  ${Pomodoro.format(Prefs.breakSec * 1000L)}", editing == Phase.BREAK) { editing = Phase.BREAK }
        }
        Spacer(Modifier.height(32.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Minutos", Modifier.width(120.dp), color = Dim, fontSize = 16.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.width(32.dp))
            Text("Segundos", Modifier.width(120.dp), color = Dim, fontSize = 16.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
        key(editing) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                WheelPicker(range = 0..90, value = minutes, onValueChange = { save(it, seconds) })
                Text(":", Modifier.width(32.dp), fontSize = 56.sp, color = Color.White,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                WheelPicker(range = 0..59, value = seconds, onValueChange = { save(minutes, it) })
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Maximo 90 minutos por bloque", color = Dim, fontSize = 13.sp)
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onStart,
            shape = CircleShape,
            modifier = Modifier.size(120.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A), contentColor = Color.White),
        ) { Text("Iniciar", fontSize = 20.sp) }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun PhaseChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontSize = 15.sp) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF2A2A2A),
            selectedLabelColor = Color.White,
            labelColor = Dim,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Color(0xFF2A2A2A),
        ),
    )
}

/** Con el pomodoro en marcha: el reloj grande es lo principal. */
@Composable
private fun RunningView(now: Long, onStop: () -> Unit) {
    val context = LocalContext.current
    val phase = Pomodoro.phase
    val running = Prefs.running
    val remaining = Pomodoro.remainingMs(now)
    val total = Pomodoro.durationMs(phase).coerceAtLeast(1)
    val progress = (remaining.toFloat() / total).coerceIn(0f, 1f)

    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(8.dp))
        Text(phase.label, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(24.dp))
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(300.dp),
                strokeWidth = 6.dp,
                color = Color(0xFFEDEDED),
                trackColor = Color(0xFF2A2A2A),
            )
            Text(Pomodoro.format(remaining), fontSize = 72.sp, fontWeight = FontWeight.Light)
        }
        Spacer(Modifier.height(16.dp))
        Text(if (running) "En curso" else "En pausa", color = Dim)
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            OutlinedButton(onClick = onStop, border = BorderStroke(1.dp, Color(0xFF3A3A3A))) { Text("Detener") }
            Button(
                onClick = { if (running) Pomodoro.pause(context) else Pomodoro.startOrResume(context) },
                shape = CircleShape,
                modifier = Modifier.size(112.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A2A), contentColor = Color.White),
            ) { Text(if (running) "Pausar" else "Seguir", fontSize = 18.sp) }
            OutlinedButton(onClick = { Pomodoro.skip(context) }, border = BorderStroke(1.dp, Color(0xFF3A3A3A))) { Text("Saltar") }
        }
        Spacer(Modifier.height(32.dp))
    }
}
