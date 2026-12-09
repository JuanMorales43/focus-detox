package com.focusdetox.app

import android.app.role.RoleManager
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun rememberHomeRoleRequest(): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { }
    return {
        val rm = context.getSystemService(RoleManager::class.java)
        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME)) {
            try {
                launcher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
            } catch (_: Exception) {
                openIntent(context, Intent(Settings.ACTION_HOME_SETTINGS))
            }
        } else {
            openIntent(context, Intent(Settings.ACTION_HOME_SETTINGS))
        }
    }
}

@Composable
fun DetoxScreen() {
    val context = LocalContext.current
    refreshTick()
    var showPicker by remember { mutableStateOf(false) }
    val requestHome = rememberHomeRoleRequest()

    val on = Prefs.detoxMode
    val isHome = Launchers.isDefaultHome(context)
    val apps = Prefs.detoxApps

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ModeHeader(
            "Modo detox", on,
            "Cambia tu pantalla de inicio por una lista de texto con pocas apps, en blanco y negro.",
        ) {
            Modes.setDetox(context, !on)
            if (!on && Launchers.isDefaultHome(context)) Launchers.goHome(context)
        }

        if (!isHome) {
            Section("Paso necesario") {
                Hint(
                    "Para que el modo detox funcione, Focus Detox tiene que ser tu app de inicio. " +
                        "Cuando el detox esta apagado, te lleva directo a tu inicio normal de Samsung, " +
                        "asi que no notaras diferencia.",
                    Warn,
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = requestHome) { Text("Usar Focus Detox como app de inicio") }
            }
        }

        Section("Apps en tu inicio minimalista") {
            if (apps.isEmpty()) {
                Hint("Elige pocas: telefono, mensajes, mapas, camara... Las demas quedan detras de \"Todas las apps\".")
            } else {
                apps.forEach { Text(Apps.label(context, it), Modifier.padding(vertical = 2.dp)) }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { showPicker = true }) { Text("Elegir apps") }
        }

        Section("Que hace este modo") {
            SwitchRow(
                "Blanco y negro", Prefs.detoxGrayscale,
                warning = if (!Grayscale.hasPermission(context)) "Falta un permiso de una sola vez. Ver pestaña Permisos." else null,
            ) { Prefs.detoxGrayscale = it; if (Prefs.detoxMode) Modes.apply(context) }
        }

        if (isHome) {
            Section("App de inicio") {
                Hint("Si algun dia quieres volver a la pantalla de inicio de Samsung de forma permanente, cambiala aqui.")
                OutlinedButton(onClick = { openIntent(context, Intent(Settings.ACTION_HOME_SETTINGS)) }) {
                    Text("Cambiar app de inicio")
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showPicker) {
        AppPickerDialog(
            title = "Apps del inicio minimalista",
            selected = apps.toSet(),
            onDismiss = { showPicker = false },
            onConfirm = { chosen ->
                val kept = apps.filter { it in chosen }
                val added = (chosen - kept.toSet()).sortedBy { Apps.label(context, it).lowercase() }
                Prefs.detoxApps = kept + added
                showPicker = false
            },
        )
    }
}
