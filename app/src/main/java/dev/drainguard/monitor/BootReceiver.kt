package dev.drainguard.monitor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.drainguard.data.DrainGuardStore

/** Restores only monitoring explicitly enabled by the user before reboot. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val store = DrainGuardStore(context)
        if (store.monitoringRequested() && store.slots().any { it.enabled }) {
            context.startForegroundService(Intent(context, BatteryMonitorService::class.java))
        }
    }
}
