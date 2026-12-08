package com.mike.displaylinkbridge

import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rikka.shizuku.Shizuku
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {

    private val shizukuGrantedState = mutableStateOf(false)

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        shizukuGrantedState.value = grantResult == PackageManager.PERMISSION_GRANTED
        if (shizukuGrantedState.value) {
            ShizukuEngine.enforceZeroAnimations()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        checkShizukuStatus()

        setContent {
            DisplayLinkBridgeApp(
                shizukuReady = shizukuGrantedState.value,
                onRequestShizuku = { requestShizukuPermission() }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        checkShizukuStatus()
    }

    override fun onDestroy() {
        super.onDestroy()
        Shizuku.removeRequestPermissionResultListener(permissionListener)
    }

    private fun checkShizukuStatus() {
        val ready = ShizukuEngine.isShizukuReady()
        shizukuGrantedState.value = ready
        if (ready) {
            ShizukuEngine.enforceZeroAnimations()
        }
    }

    private fun requestShizukuPermission() {
        try {
            if (Shizuku.pingBinder()) {
                if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                    Shizuku.requestPermission(1001)
                } else {
                    shizukuGrantedState.value = true
                }
            }
        } catch (_: Exception) {
        }
    }
}

@Composable
fun DisplayLinkBridgeApp(
    shizukuReady: Boolean,
    onRequestShizuku: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("dl_bridge_prefs", Context.MODE_PRIVATE) }

    val bgMain = Color(0xFF0B0D14)
    val bgCard = Color(0xFF131724)
    val bgCardElevated = Color(0xFF191F30)
    val borderSubtle = Color(0xFF262E47)
    val purple = Color(0xFF9D4EDD)
    val cyan = Color(0xFF00F5D4)
    val greenSoft = Color(0xFF70E000)
    val amber = Color(0xFFFFBE0B)
    val redSoft = Color(0xFFFF4D6D)

    var selectedProfileId by remember {
        mutableStateOf(prefs.getString("selected_profile", "1080") ?: "1080")
    }
    var lockRot by remember { mutableStateOf(prefs.getBoolean("lock_rot", true)) }
    var usbStay by remember { mutableStateOf(prefs.getBoolean("usb_stay", true)) }
    var hideIme by remember { mutableStateOf(prefs.getBoolean("hide_ime", true)) }
    var autoTriggerUsb by remember { mutableStateOf(prefs.getBoolean("auto_trigger_usb", true)) }
    var modeActive by remember { mutableStateOf(false) }

    var expandProfiles by remember { mutableStateOf(true) }
    var expandPeripherals by remember { mutableStateOf(true) }
    var expandLogs by remember { mutableStateOf(true) }

    val logs = remember { mutableStateListOf<String>() }

    fun appendLog(msg: String) {
        val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        logs.add("[$time] $msg")
    }

    LaunchedEffect(shizukuReady) {
        if (shizukuReady) {
            appendLog("Shizuku autorizado. Animaciones verificadas en 0.0x.")
        } else {
            appendLog("Esperando autorización de Shizuku...")
        }
    }

    val currentProfile = ShizukuEngine.profiles.find { it.id == selectedProfileId }
        ?: ShizukuEngine.profiles.first()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = bgMain
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = bgCard),
                    border = BorderStroke(1.dp, borderSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFFB565F2), Color(0xFF5A189A))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🐻", fontSize = 24.sp)
                            }
                            Column {
                                Text(
                                    "DisplayLink Pro 16:9",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                )
                                Text(
                                    "Alldocube iPlay 80 Mini Turbo",
                                    color = cyan,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(purple.copy(alpha = 0.18f))
                                .border(1.dp, purple, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                "Creador: Mike 🐻",
                                color = Color(0xFFE0AAFF),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = bgCard),
                    border = BorderStroke(1.dp, if (shizukuReady) greenSoft else amber)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (shizukuReady) "Shizuku Conectado • Animaciones 0.0x"
                                else "Shizuku Requiere Permiso",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                if (shizukuReady) "Control privilegiado listo para monitor 24\" y mouse USB"
                                else "Abre Shizuku e inicia el servicio antes de autorizar",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp
                            )
                        }
                        if (!shizukuReady) {
                            Button(
                                onClick = onRequestShizuku,
                                colors = ButtonDefaults.buttonColors(containerColor = purple),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Autorizar", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = bgCard),
                    border = BorderStroke(1.dp, purple)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Modo Clase Monitor 24\" (Anti-Pérdida de Cursor)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            "1° Fija horizontal → 2° Aplica 16:9 (${currentProfile.size}) → 3° Ancla mouse/teclado USB → 4° Abre DisplayLink.",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )

                        Button(
                            onClick = {
                                if (!modeActive) {
                                    modeActive = true
                                    ShizukuEngine.activateMonitorMode(
                                        context = context,
                                        profile = currentProfile,
                                        lockHorizontal = lockRot,
                                        keepUsbAwake = usbStay,
                                        hideVirtualKeyboard = hideIme,
                                        launchDisplayLink = true,
                                        onLog = { appendLog(it) }
                                    )
                                } else {
                                    modeActive = false
                                    ShizukuEngine.restoreTabletDefaults { appendLog(it) }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (modeActive) Color(0xFF2B9348) else purple
                            )
                        ) {
                            Text(
                                if (modeActive) "■ Detener y Restaurar Tablet 16:10"
                                else "▶ Activar Monitor 24\" + Abrir DisplayLink",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    ShizukuEngine.rescueCursor(currentProfile.density) {
                                        appendLog(it)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, cyan)
                            ) {
                                Text("🖱️ Rescatar Cursor", color = cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    modeActive = false
                                    ShizukuEngine.restoreTabletDefaults { appendLog(it) }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, redSoft)
                            ) {
                                Text("↺ Restaurar Todo", color = redSoft, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                CollapsibleCard(
                    title = "🖥️ Perfil de Resolución 16:9 (USB 2.0)",
                    expanded = expandProfiles,
                    onToggle = { expandProfiles = !expandProfiles },
                    bgCard = bgCard,
                    bgHeader = bgCardElevated,
                    borderColor = borderSubtle
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShizukuEngine.profiles.forEach { prof ->
                            val isSelected = prof.id == selectedProfileId
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedProfileId = prof.id
                                        prefs.edit().putString("selected_profile", prof.id).apply()
                                        appendLog("Perfil seleccionado: ${prof.title} (${prof.size})")
                                        if (modeActive) {
                                            ShizukuEngine.activateMonitorMode(
                                                context = context,
                                                profile = prof,
                                                lockHorizontal = lockRot,
                                                keepUsbAwake = usbStay,
                                                hideVirtualKeyboard = hideIme,
                                                launchDisplayLink = false,
                                                onLog = { appendLog(it) }
                                            )
                                        }
                                    },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) cyan.copy(alpha = 0.08f) else Color(0xFF101420)
                                ),
                                border = BorderStroke(1.dp, if (isSelected) cyan else borderSubtle)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(prof.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("${prof.size} • ${prof.density} DPI", color = cyan, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(prof.description, color = Color(0xFF94A3B8), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            item {
                CollapsibleCard(
                    title = "⌨️ Periféricos USB & Automatización",
                    expanded = expandPeripherals,
                    onToggle = { expandPeripherals = !expandPeripherals },
                    bgCard = bgCard,
                    bgHeader = bgCardElevated,
                    borderColor = borderSubtle
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingSwitchRow(
                            title = "Auto-activar al conectar Hub DisplayLink",
                            subtitle = "Detecta VID 0x17E9 y ejecuta todo antes de abrir DisplayLink.",
                            checked = autoTriggerUsb,
                            cyan = cyan
                        ) {
                            autoTriggerUsb = it
                            prefs.edit().putBoolean("auto_trigger_usb", it).apply()
                        }
                        SettingSwitchRow(
                            title = "Bloqueo Horizontal Pre-DisplayLink",
                            subtitle = "Fija user_rotation=1 para que no desaparezca el cursor del mouse.",
                            checked = lockRot,
                            cyan = cyan
                        ) {
                            lockRot = it
                            prefs.edit().putBoolean("lock_rot", it).apply()
                        }
                        SettingSwitchRow(
                            title = "Mantener Bus USB Activo con Carga PD",
                            subtitle = "Evita microcortes en mouse y teclado alámbrico durante la clase.",
                            checked = usbStay,
                            cyan = cyan
                        ) {
                            usbStay = it
                            prefs.edit().putBoolean("usb_stay", it).apply()
                        }
                        SettingSwitchRow(
                            title = "Ocultar Teclado Virtual con Teclado Físico",
                            subtitle = "Desactiva IME en pantalla cuando usas teclado alámbrico.",
                            checked = hideIme,
                            cyan = cyan
                        ) {
                            hideIme = it
                            prefs.edit().putBoolean("hide_ime", it).apply()
                        }
                    }
                }
            }

            item {
                CollapsibleCard(
                    title = "⚡ Consola de Ejecución Shizuku",
                    expanded = expandLogs,
                    onToggle = { expandLogs = !expandLogs },
                    bgCard = bgCard,
                    bgHeader = bgCardElevated,
                    borderColor = borderSubtle
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF06080D))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        logs.takeLast(12).forEach { entry ->
                            Text(
                                text = entry,
                                color = Color(0xFFA5F3FC),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CollapsibleCard(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    bgCard: Color,
    bgHeader: Color,
    borderColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bgCard),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgHeader)
                    .clickable { onToggle() }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(if (expanded) "▲" else "▼", color = Color(0xFF94A3B8), fontSize = 12.sp)
            }
            AnimatedVisibility(visible = expanded) {
                Box(modifier = Modifier.padding(14.dp)) {
                    content()
                }
            }
        }
    }
}

@Composable
fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    cyan: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(subtitle, color = Color(0xFF94A3B8), fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = cyan)
        )
    }
}
