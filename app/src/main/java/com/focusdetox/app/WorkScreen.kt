package com.focusdetox.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun ModeHeader(title: String, on: Boolean, description: String, onToggle: () -> Unit) {
    Section(title) {
        Text(if (on) "Activado" else "Desactivado", style = MaterialTheme.typography.headlineSmall)
        Hint(description)
        Spacer(Modifier.height(8.dp))
        if (on) {
            OutlinedButton(onClick = onToggle, modifier = Modifier.fillMaxWidth()) { Text("Desactivar") }
        } else {
            Button(onClick = onToggle, modifier = Modifier.fillMaxWidth()) { Text("Activar") }
        }
    }
}

@Composable
fun WorkScreen() {
    val context = LocalContext.current
    refreshTick()
    var showPicker by remember { mutableStateOf(false) }

    val workOn = Prefs.workMode
    val grayOk = Grayscale.hasPermission(context)
    val blockOk = Blocker.isServiceEnabled(context)
    val blocked = Prefs.blockedApps

    fun reapply() { if (Prefs.workMode) Modes.apply(context) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ModeHeader(
            "Modo trabajo de Focus Detox", workOn,
            "Opcional. Si ya usas el modo Trabajo de Samsung no lo necesitas; sirve como respaldo " +
                "con pantalla en blanco y negro y apps bloqueadas.",
        ) { Modes.setWork(context, !workOn) }

        Section("Modo Trabajo de Samsung") {
            Hint("Para encenderlo o apagarlo rapido: desliza dos veces desde arriba y toca Modos.")
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = { SamsungModes.open(context) }) { Text("Abrir Modos de Samsung") }
        }

        Section("Que hace este modo") {
            SwitchRow(
                "Blanco y negro", Prefs.workGrayscale,
                warning = if (!grayOk) "Falta un permiso de una sola vez. Ver pestaña Permisos." else null,
            ) { Prefs.workGrayscale = it; reapply() }
            SwitchRow(
                "Bloquear apps", Prefs.workBlockApps,
                warning = if (!blockOk) "Falta activar el bloqueo en Accesibilidad. Ver pestaña Permisos." else null,
            ) { Prefs.workBlockApps = it }
            SwitchRow(
                "Liberar las apps en los descansos",
                Prefs.unblockOnBreak,
                subtitle = "Durante los descansos del pomodoro puedes abrir las apps bloqueadas.",
            ) { Prefs.unblockOnBreak = it }
        }

        Section("Apps bloqueadas") {
            if (blocked.isEmpty()) {
                Hint("Todavia no elegiste ninguna.")
            } else {
                Text(blocked.map { Apps.label(context, it) }.sorted().joinToString(", "))
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { showPicker = true }) { Text("Elegir apps") }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showPicker) {
        AppPickerDialog(
            title = "Apps a bloquear",
            selected = blocked.toSet(),
            onDismiss = { showPicker = false },
            onConfirm = {
                Prefs.blockedApps = it.toList()
                showPicker = false
            },
        )
    }
}
