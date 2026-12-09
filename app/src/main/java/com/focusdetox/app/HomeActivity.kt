package com.focusdetox.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Pantalla de inicio. Con el detox encendido muestra el inicio minimalista;
 * con el detox apagado salta de inmediato al inicio normal de Samsung.
 */
class HomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { FocusTheme { DetoxHome(onForward = ::forwardToNormalLauncher) } }
    }

    override fun onResume() {
        super.onResume()
        if (!Prefs.detoxMode) forwardToNormalLauncher()
    }

    private fun forwardToNormalLauncher() {
        val cn = Launchers.normalLauncher(this) ?: return
        try {
            startActivity(
                Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_HOME)
                    .setComponent(cn)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        } catch (_: Exception) {
        }
    }
}

private val es = Locale.forLanguageTag("es")
private val timeFmt = DateTimeFormatter.ofPattern("HH:mm", es)
private val dateFmt = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", es)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DetoxHome(onForward: () -> Unit) {
    val context = LocalContext.current
    refreshTick()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showAll by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = System.currentTimeMillis()
        }
    }

    val detox = Prefs.detoxMode
    LaunchedEffect(detox) { if (!detox) onForward() }
    if (!detox) return

    BackHandler(enabled = true) { showAll = false }

    val openMain = { openIntent(context, Intent(context, MainActivity::class.java)) }
    val dt = LocalDateTime.now()
    val apps = Prefs.detoxApps
    val phase = Pomodoro.phase

    Box(Modifier.fillMaxSize().background(Color.Black).systemBarsPadding()) {
        if (showAll) {
            AllApps(onClose = { showAll = false })
        } else {
            Column(Modifier.fillMaxSize().padding(horizontal = 32.dp)) {
                Spacer(Modifier.height(48.dp))
                Text(
                    dt.format(timeFmt),
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Thin,
                    color = Color.White,
                    modifier = Modifier.combinedClickable(onClick = {}, onLongClick = openMain),
                )
                Text(dt.format(dateFmt), fontSize = 18.sp, color = Color(0xFFAAAAAA))
                if (phase != Phase.IDLE) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${phase.label}  ${Pomodoro.format(Pomodoro.remainingMs(now))}",
                        fontSize = 16.sp,
                        color = Color(0xFFAAAAAA),
                        modifier = Modifier.clickable { openMain() },
                    )
                }
                Spacer(Modifier.height(56.dp))
                if (apps.isEmpty()) {
                    Text(
                        "Elige tus apps en Focus Detox > Detox.",
                        color = Color(0xFF888888),
                        modifier = Modifier.clickable { openMain() },
                    )
                }
                apps.forEach { pkg ->
                    Text(
                        Apps.label(context, pkg),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Light,
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { Apps.launch(context, pkg) }
                            .padding(vertical = 10.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                Row(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    TextButton(onClick = { showAll = true }) { Text("Todas las apps", color = Color(0xFF888888)) }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = openMain) { Text("Focus Detox", color = Color(0xFF888888)) }
                }
            }
        }
    }
}

@Composable
private fun AllApps(onClose: () -> Unit) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { apps = withContext(Dispatchers.IO) { Apps.launchable(context) } }
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Buscar app") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        LazyColumn(Modifier.weight(1f)) {
            items(apps.filter { query.isBlank() || it.label.contains(query, ignoreCase = true) }, key = { it.pkg }) { app ->
                Text(
                    app.label,
                    fontSize = 20.sp,
                    color = Color(0xFFDDDDDD),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onClose()
                            Apps.launch(context, app.pkg)
                        }
                        .padding(vertical = 10.dp),
                )
            }
        }
        TextButton(onClick = onClose) { Text("Volver", color = Color(0xFF888888)) }
    }
}
