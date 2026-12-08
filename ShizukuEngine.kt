package com.mike.displaylinkbridge

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

data class ResolutionProfile(
    val id: String,
    val title: String,
    val size: String,
    val density: Int,
    val description: String
)

object ShizukuEngine {

    val profiles = listOf(
        ResolutionProfile(
            id = "1080",
            title = "1080p Nitidez Máxima",
            size = "1080x1920",
            density = 240,
            description = "Llena el monitor de 24\" sin franjas negras. Ideal para lectura y documentos."
        ),
        ResolutionProfile(
            id = "900",
            title = "900p Equilibrado USB 2.0",
            size = "900x1600",
            density = 200,
            description = "Relación 16:9 exacta con ~30% menos tráfico sobre el bus USB 2.0."
        ),
        ResolutionProfile(
            id = "720",
            title = "720p Fluidez Total",
            size = "720x1280",
            density = 160,
            description = "Cero latencia en video o multitarea intensa con dock + teclado + mouse."
        )
    )

    fun isShizukuReady(): Boolean {
        return try {
            Shizuku.pingBinder() &&
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (e: Exception) {
            false
        }
    }

    fun executeShell(command: String): Pair<Boolean, String> {
        if (!isShizukuReady()) {
            return Pair(false, "ERROR: Shizuku no está activo o falta permiso.")
        }
        return try {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            val process = method.invoke(null, arrayOf("sh", "-c", command), null, null) as Process

            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val errReader = BufferedReader(InputStreamReader(process.errorStream))
            val output = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                output.append(line).append("\n")
            }
            while (errReader.readLine().also { line = it } != null) {
                output.append(line).append("\n")
            }
            val exitCode = process.waitFor()
            Pair(exitCode == 0, output.toString().trim().ifEmpty { "OK" })
        } catch (e: Exception) {
            Pair(false, "Excepción: ${e.message}")
        }
    }

    fun enforceZeroAnimations(): String {
        val cmd = """
            settings put global window_animation_scale 0
            settings put global transition_animation_scale 0
            settings put global animator_duration_scale 0
        """.trimIndent()
        val res = executeShell(cmd)
        return if (res.first) "Animaciones fijadas permanentemente en 0.0x" else res.second
    }

    fun activateMonitorMode(
        context: Context,
        profile: ResolutionProfile,
        lockHorizontal: Boolean,
        keepUsbAwake: Boolean,
        hideVirtualKeyboard: Boolean,
        launchDisplayLink: Boolean,
        onLog: (String) -> Unit
    ) {
        onLog(enforceZeroAnimations())

        if (lockHorizontal) {
            val r = executeShell("settings put system accelerometer_rotation 0 && settings put system user_rotation 1")
            onLog(if (r.first) "Rotación bloqueada en Horizontal fijo (user_rotation=1)" else r.second)
        }

        if (keepUsbAwake) {
            val r = executeShell("svc power stayon usb")
            onLog(if (r.first) "Puerto USB anclado activo con carga PD" else r.second)
        }

        if (hideVirtualKeyboard) {
            val r = executeShell("settings put secure show_ime_with_hard_keyboard 0")
            onLog(if (r.first) "Teclado virtual ocultado para uso con teclado físico" else r.second)
        }

        val dispRes = executeShell("wm size ${profile.size} && wm density ${profile.density}")
        onLog(
            if (dispRes.first) "Salida ajustada a ${profile.title} (${profile.size} @ ${profile.density} DPI)"
            else dispRes.second
        )

        if (launchDisplayLink) {
            try {
                val launchIntent: Intent? =
                    context.packageManager.getLaunchIntentForPackage("com.displaylink.presenter")
                if (launchIntent != null) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launchIntent)
                    onLog("Lanzando DisplayLink Presenter...")
                } else {
                    onLog("Aviso: DisplayLink Presenter no está instalado en este dispositivo.")
                }
            } catch (e: Exception) {
                onLog("Error al abrir DisplayLink: ${e.message}")
            }
        }
    }

    fun rescueCursor(currentDensity: Int, onLog: (String) -> Unit) {
        val tempDensity = currentDensity + 1
        val cmd = """
            input keyevent KEYCODE_WAKEUP
            wm density $tempDensity
            wm density $currentDensity
        """.trimIndent()
        val r = executeShell(cmd)
        onLog(
            if (r.first) "InputManager refrescado ($currentDensity DPI): puntero USB reactivado."
            else r.second
        )
    }

    fun restoreTabletDefaults(onLog: (String) -> Unit) {
        val cmd = """
            wm size reset
            wm density reset
            settings put system accelerometer_rotation 1
            settings put secure show_ime_with_hard_keyboard 1
            settings put global window_animation_scale 0
            settings put global transition_animation_scale 0
            settings put global animator_duration_scale 0
        """.trimIndent()
        val r = executeShell(cmd)
        onLog(
            if (r.first) "Tablet restaurada a 16:10 nativo. Animaciones intactas en 0.0x."
            else r.second
        )
    }
}
