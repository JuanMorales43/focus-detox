package com.focusdetox.app

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

const val ADB_COMMAND = "adb shell pm grant com.focusdetox.app android.permission.WRITE_SECURE_SETTINGS"

@Composable
private fun PermissionItem(title: String, ok: Boolean, explanation: String, action: String?, onAction: () -> Unit) {
    Section(title) {
        Text(
            if (ok) "Listo" else "Falta",
            color = if (ok) Color(0xFFB9F6CA) else Warn,
            style = MaterialTheme.typography.bodyLarge,
        )
        Hint(explanation)
        if (!ok && action != null) {
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = onAction) { Text(action) }
        }
    }
}

@Composable
fun SetupScreen() {
    val context = LocalContext.current
    refreshTick()
    val clipboard = LocalClipboardManager.current
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val requestHome = rememberHomeRoleRequest()

    val notifOk = Build.VERSION.SDK_INT < 33 ||
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    val alarmsOk = Build.VERSION.SDK_INT < 31 ||
        context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Permisos", style = MaterialTheme.typography.headlineSmall)
        Hint("Cada funcion necesita un permiso distinto. Se dan una sola vez.")
        Spacer(Modifier.height(8.dp))

        PermissionItem(
            "Notificaciones", notifOk,
            "Para mostrar el reloj del pomodoro y avisarte cuando termina cada bloque.",
            "Permitir",
        ) {
            if (Build.VERSION.SDK_INT >= 33) notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        PermissionItem(
            "No molestar", Dnd.hasAccess(context),
            "Para encender y apagar el No molestar con tus excepciones. Busca Focus Detox en la lista y activalo.",
            "Abrir ajuste",
        ) { openIntent(context, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) }

        PermissionItem(
            "Bloqueo de apps (Accesibilidad)", Blocker.isServiceEnabled(context),
            "En Accesibilidad entra a \"Aplicaciones instaladas\", toca \"Focus Detox: bloqueo de apps\" y activalo. " +
                "Si Android dice que es un ajuste restringido, mira la guia (Ajustes > Aplicaciones > Focus Detox > " +
                "menu de tres puntos > Permitir ajustes restringidos).",
            "Abrir Accesibilidad",
        ) { openIntent(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }

        Section("Blanco y negro") {
            val ok = Grayscale.hasPermission(context)
            Text(
                if (ok) "Listo" else "Falta",
                color = if (ok) Color(0xFFB9F6CA) else Warn,
                style = MaterialTheme.typography.bodyLarge,
            )
            Hint(
                "Android no deja que una app cambie la pantalla a blanco y negro sin un permiso especial que " +
                    "solo se da desde un computador, una unica vez. Conecta el telefono por USB con la depuracion " +
                    "USB activada y ejecuta este comando (la guia explica paso a paso):"
            )
            Spacer(Modifier.height(6.dp))
            SelectionContainer {
                Text(ADB_COMMAND, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(onClick = { clipboard.setText(AnnotatedString(ADB_COMMAND)) }) { Text("Copiar comando") }
        }

        PermissionItem(
            "App de inicio (para el detox)", Launchers.isDefaultHome(context),
            "Necesario solo si vas a usar el modo detox.",
            "Usar como app de inicio",
        ) { requestHome() }

        if (!alarmsOk) {
            PermissionItem(
                "Alarmas exactas", false,
                "Para que el pomodoro termine justo a tiempo.",
                "Permitir",
            ) {
                openIntent(
                    context,
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")),
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        val version = try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        } catch (_: Exception) {
            "?"
        }
        Hint("Version $version")
        Spacer(Modifier.height(24.dp))
    }
}
