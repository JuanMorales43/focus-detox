package com.focusdetox.app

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
    val running = Prefs.running
    val remaining = Pomodoro.remainingMs(now)
    val total = Pomodoro.durationMs(if (phase == Phase.IDLE) Phase.WORK else phase).coerceAtLeast(1)
    val progress = (remaining.toFloat() / total).coerceIn(0f, 1f)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(16.dp))
        Text(phase.label, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(240.dp),
                strokeWidth = 6.dp,
                color = Color(0xFFEDEDED),
                trackColor = Color(0xFF2A2A2A),
            )
            Text(Pomodoro.format(remaining), fontSize = 56.sp, fontWeight = FontWeight.Light)
        }
        Spacer(Modifier.height(12.dp))
        Text("Bloques de trabajo completados: ${Prefs.completed}", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (running) {
                Button(onClick = { Pomodoro.pause(context) }) { Text("Pausar") }
            } else {
                Button(onClick = {
                    if (phase == Phase.IDLE && Prefs.askSamsungMode) askStart = true else Pomodoro.startOrResume(context)
                }) {
                    Text(if (phase == Phase.IDLE) "Empezar" else "Continuar")
                }
            }
            OutlinedButton(onClick = { Pomodoro.skip(context) }, enabled = phase != Phase.IDLE) { Text("Saltar") }
            OutlinedButton(onClick = {
                Pomodoro.stop(context)
                if (Prefs.askSamsungMode) askStop = true
            }, enabled = phase != Phase.IDLE) { Text("Detener") }
        }
        Spacer(Modifier.height(16.dp))

        Section("Tiempos") {
            NumberRow("Trabajo", Prefs.workMin, 1..180, "min") { Prefs.workMin = it }
            NumberRow("Descanso", Prefs.shortMin, 1..60, "min") { Prefs.shortMin = it }
            Hint("Los cambios aplican desde el siguiente bloque.")
        }
        Section("Comportamiento") {
            SwitchRow(
                "Empezar el siguiente bloque solo",
                Prefs.autoStart,
                subtitle = "Si lo apagas, al terminar cada bloque espera a que toques Continuar.",
            ) { Prefs.autoStart = it }
            SwitchRow(
                "Recordarme el modo Trabajo de Samsung",
                Prefs.askSamsungMode,
                subtitle = "Al empezar te pide encenderlo, y al detener te recuerda apagarlo.",
            ) { Prefs.askSamsungMode = it }
        }
        Spacer(Modifier.fillMaxWidth().height(24.dp))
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
