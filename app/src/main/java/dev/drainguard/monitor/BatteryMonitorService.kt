package dev.drainguard.monitor

import android.app.*
import android.content.*
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import dev.drainguard.MainActivity
import dev.drainguard.R
import dev.drainguard.data.BatterySample
import dev.drainguard.data.DrainGuardStore
import dev.drainguard.data.NotificationText
import dev.drainguard.data.RateReading
import dev.drainguard.data.SlotMetric
import dev.drainguard.widget.DrainGuardWidget
import kotlin.math.roundToInt

class BatteryMonitorService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var store: DrainGuardStore
    private val tick = object : Runnable {
        override fun run() { if (recordAndPublish()) handler.postDelayed(this, store.settings().sampleIntervalMinutes * 60_000L) }
    }

    override fun onCreate() {
        super.onCreate(); store = DrainGuardStore(this); createChannels()
        startForeground(ONGOING_ID, ongoingNotification("Сбор первых измерений…"))
        if (recordAndPublish()) handler.postDelayed(tick, store.settings().sampleIntervalMinutes * 60_000L)
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) { stopSelf(); return START_NOT_STICKY }
        return START_STICKY
    }
    override fun onDestroy() { handler.removeCallbacksAndMessages(null); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null

    private fun recordAndPublish(): Boolean {
        val activeSlots = store.slots().filter { it.enabled }
        if (activeSlots.isEmpty()) {
            stopSelf()
            return false
        }
        val sample = readBattery() ?: return true
        val settings = store.settings()
        store.add(sample, settings.historyRetentionDays)
        val readings = activeSlots.map { store.rate(it) }
        val primary = readings.firstOrNull { it.ratePerHour != null }
        val summary = if (sample.charging && primary == null) "Заряжается · ${sample.level}%" else primary?.let { "${format(it.ratePerHour!!)} · ${it.mahPerHour?.let(::formatMah)?.plus(" · ") ?: ""}${sample.level}%" } ?: "Накопление данных · ${sample.level}%"
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(ONGOING_ID, ongoingNotification(summary))
        readings.forEach { reading ->
            val breached = settings.globalAlertsEnabled && reading.slot.alertsEnabled && valueOf(reading)?.let { it >= reading.slot.thresholdPerHour } == true
            if (store.alertAllowed(reading.slot, breached, settings.alertConfirmations, sample.timestamp, settings.alertCooldownMinutes)) {
                manager.notify(ALERT_BASE_ID + reading.slot.id.toInt(), alertNotification(reading.slot.label, valueOf(reading)!!, reading.slot.thresholdPerHour, reading.slot.metric, settings))
            }
        }
        DrainGuardWidget.updateAll(this, summary, readings)
        return true
    }

    private fun readBattery(): BatterySample? {
        val intent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return null
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        if (level < 0 || scale <= 0) return null
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val counterMicroAh = getSystemService(BatteryManager::class.java).getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
        val chargeMah = counterMicroAh.takeIf { it > 0 }?.div(1000L)
        return BatterySample(System.currentTimeMillis(), (level * 100f / scale).roundToInt(), charging, intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0), chargeMah)
    }

    private fun ongoingNotification(text: String): Notification = NotificationCompat.Builder(this, CHANNEL_MONITOR)
        .setSmallIcon(android.R.drawable.ic_menu_manage).setContentTitle("DrainGuard").setContentText(text)
        .setOngoing(true).setContentIntent(PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
        .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Остановить", PendingIntent.getService(this, 9, Intent(this, BatteryMonitorService::class.java).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
        .build()

    private fun createChannels() {
        getSystemService(NotificationManager::class.java).createNotificationChannels(listOf(
                NotificationChannel(CHANNEL_MONITOR, "Мониторинг расхода", NotificationManager.IMPORTANCE_LOW),
                NotificationChannel(CHANNEL_ALERT, "Предупреждения о расходе", NotificationManager.IMPORTANCE_HIGH),
        ))
    }
    private fun valueOf(reading: RateReading): Double? = if (reading.slot.metric == SlotMetric.PERCENT) reading.ratePerHour else reading.mahPerHour
    private fun alertNotification(label: String, rate: Double, threshold: Double, metric: SlotMetric, settings: dev.drainguard.data.AppSettings): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ALERT)
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle(NotificationText.render(settings.alertTitleTemplate, label, format(rate, metric), format(threshold, metric)))
            .setContentText(NotificationText.render(settings.alertMessageTemplate, label, format(rate, metric), format(threshold, metric)))
            .setAutoCancel(true).setPriority(NotificationCompat.PRIORITY_HIGH).build()
    }
    private fun format(value: Double, metric: SlotMetric) = if (metric == SlotMetric.PERCENT) format(value) else formatMah(value)
    private fun format(value: Double) = String.format(java.util.Locale.US, "%.1f%%/ч", value)
    private fun formatMah(value: Double) = String.format(java.util.Locale.US, "%.0f mAh/ч", value)
    companion object {
        const val ACTION_STOP = "dev.drainguard.STOP"
        private const val CHANNEL_MONITOR = "monitor"; private const val CHANNEL_ALERT = "alerts"
        private const val ONGOING_ID = 1; private const val ALERT_BASE_ID = 10_000
    }
}
