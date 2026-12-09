package com.focusdetox.app

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.mutableIntStateOf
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
    var favRefresh by remember { mutableIntStateOf(0) }
    var showPicker by remember { mutableStateOf(false) }

    val contactsPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        favRefresh++
    }
    val pickContact = rememberLauncherForActivityResult(ActivityResultContracts.PickContact()) { uri ->
        if (uri != null) {
            Favorites.idFromUri(context, uri)?.let { Favorites.setStarred(context, it, true) }
            favRefresh++
        }
    }

    val workOn = Prefs.workMode
    val grayOk = Grayscale.hasPermission(context)
    val dndOk = Dnd.hasAccess(context)
    val blockOk = Blocker.isServiceEnabled(context)
    val blocked = Prefs.blockedApps
    val contactsOk = Favorites.hasPermission(context)
    val favs = remember(favRefresh, contactsOk) { Favorites.list(context) }

    fun reapply() { if (Prefs.workMode) Modes.apply(context) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        ModeHeader(
            "Modo trabajo", workOn,
            "Pantalla en blanco y negro, No molestar con excepciones y apps bloqueadas.",
        ) { Modes.setWork(context, !workOn) }

        Section("Que hace este modo") {
            SwitchRow(
                "Blanco y negro", Prefs.workGrayscale,
                warning = if (!grayOk) "Falta un permiso de una sola vez. Ver pestaña Permisos." else null,
            ) { Prefs.workGrayscale = it; reapply() }
            SwitchRow(
                "No molestar", Prefs.workDnd,
                subtitle = "Solo pasan llamadas y mensajes de las personas de abajo, y las alarmas.",
                warning = if (!dndOk) "Falta dar acceso a No molestar. Ver pestaña Permisos." else null,
            ) { Prefs.workDnd = it; reapply() }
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

        Section("Personas que si pueden contactarte") {
            Hint(
                "Con el No molestar activo, solo entran llamadas y SMS de tus contactos favoritos " +
                    "(los que tienen estrella en Contactos). En WhatsApp y otras apps de chat, marca esos " +
                    "chats como conversacion prioritaria para que sus mensajes tambien entren."
            )
            Spacer(Modifier.height(8.dp))
            if (!contactsOk) {
                Button(onClick = {
                    contactsPerm.launch(arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS))
                }) { Text("Dar permiso de contactos") }
            } else {
                if (favs.isEmpty()) Hint("No tienes favoritos todavia.")
                favs.forEach { f ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(f.name, Modifier.weight(1f))
                        TextButton(onClick = {
                            Favorites.setStarred(context, f.id, false)
                            favRefresh++
                        }) { Text("Quitar") }
                    }
                }
                OutlinedButton(onClick = { pickContact.launch(null) }) { Text("Agregar persona") }
            }
            SwitchRow(
                "Dejar pasar llamadas repetidas",
                Prefs.allowRepeatCallers,
                subtitle = "Si alguien te llama dos veces en 15 minutos, la segunda suena.",
            ) { Prefs.allowRepeatCallers = it; reapply() }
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
