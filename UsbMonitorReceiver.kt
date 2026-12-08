package com.mike.displaylinkbridge

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build

class UsbMonitorReceiver : BroadcastReceiver() {

    companion object {
        const val DISPLAYLINK_VENDOR_ID = 6121
    }

    override fun onReceive(context: Context, intent: Intent) {
        val device: UsbDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
        }

        if (device == null || device.vendorId != DISPLAYLINK_VENDOR_ID) return

        val prefs = context.getSharedPreferences("dl_bridge_prefs", Context.MODE_PRIVATE)
        val autoTrigger = prefs.getBoolean("auto_trigger_usb", true)
        if (!autoTrigger || !ShizukuEngine.isShizukuReady()) return

        when (intent.action) {
            UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                val profileId = prefs.getString("selected_profile", "1080") ?: "1080"
                val profile = ShizukuEngine.profiles.find { it.id == profileId }
                    ?: ShizukuEngine.profiles.first()
                val lockRot = prefs.getBoolean("lock_rot", true)
                val usbStay = prefs.getBoolean("usb_stay", true)
                val hideIme = prefs.getBoolean("hide_ime", true)

                ShizukuEngine.activateMonitorMode(
                    context = context,
                    profile = profile,
                    lockHorizontal = lockRot,
                    keepUsbAwake = usbStay,
                    hideVirtualKeyboard = hideIme,
                    launchDisplayLink = true
                ) {}
            }

            UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                ShizukuEngine.restoreTabletDefaults {}
            }
        }
    }
}
