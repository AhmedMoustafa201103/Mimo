package dev.mimo.pet.service

import android.app.*
import android.content.*
import android.graphics.PixelFormat
import android.os.*
import android.provider.Settings
import android.view.*
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import dev.mimo.pet.model.*
import dev.mimo.pet.render.DefaultSquareView
import dev.mimo.pet.storage.PetSettingsStore
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

class PetOverlayService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var manager: WindowManager
    private lateinit var pet: DefaultSquareView
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var store: PetSettingsStore
    private val machine = PetStateMachine()
    private var screenOn = true
    private var added = false
    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            screenOn = intent?.action != Intent.ACTION_SCREEN_OFF
            if (screenOn) pet.invalidate()
        }
    }
    override fun onCreate() {
        super.onCreate()
        store = PetSettingsStore(this)
        manager = getSystemService(WINDOW_SERVICE) as WindowManager
        createChannel()
        startForeground(41, notification())
        val filter = IntentFilter().apply { addAction(Intent.ACTION_SCREEN_OFF); addAction(Intent.ACTION_SCREEN_ON) }
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(screenReceiver, filter, RECEIVER_NOT_EXPORTED) else registerLegacyReceiver(filter)
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
        scope.launch { attach(store.settings.first()) }
    }
    private fun attach(s: PetSettings) {
        if (added) return
        val type = overlayWindowType()
        params = WindowManager.LayoutParams(dp(s.sizeDp), dp(s.sizeDp), type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.START; x = s.x; y = s.y }
        pet = DefaultSquareView(this) { if (s.touchEnabled) { machine.transition(PetStateMachine.Event.TAP); pet.render(machine.state, s.opacity); pet.postDelayed({ machine.transition(PetStateMachine.Event.TIMEOUT); pet.render(machine.state, s.opacity) }, 900) } }
        pet.render(if (s.paused) PetState.PAUSED else PetState.IDLE, s.opacity)
        pet.setOnTouchListener(object : View.OnTouchListener {
            var downX = 0f; var downY = 0f; var startX = 0; var startY = 0; var moved = false
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { downX=e.rawX; downY=e.rawY; startX=params.x; startY=params.y; moved=false; machine.transition(PetStateMachine.Event.DRAG_START); return true }
                    MotionEvent.ACTION_MOVE -> { val dx=(e.rawX-downX).toInt(); val dy=(e.rawY-downY).toInt(); if (kotlin.math.abs(dx)+kotlin.math.abs(dy)>8) moved=true; if(moved){params.x=(startX+dx).coerceAtLeast(0); params.y=(startY+dy).coerceAtLeast(0); manager.updateViewLayout(pet,params)}; return true }
                    MotionEvent.ACTION_UP -> { if(moved) scope.launch { store.update { it.copy(x=params.x,y=params.y) } } else pet.tap(); return true }
                }
                return true
            }
        })
        try { manager.addView(pet, params); added=true } catch (_: WindowManager.BadTokenException) { stopSelf() }
    }
    private fun notification(): Notification {
        val stop = PendingIntent.getBroadcast(this, 1, Intent(this, PetActionReceiver::class.java).setAction("dev.mimo.pet.HIDE"), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, "mimo_pet").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Mimo is here").setContentText("Tap Hide to pause your floating pet")
            .setOngoing(true).addAction(0, "Hide pet", stop).build()
    }
    private fun createChannel() { if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("mimo_pet", "Mimo pet", NotificationManager.IMPORTANCE_LOW)) }
    private fun dp(value:Int)=(value*resources.displayMetrics.density).toInt()
    private fun overlayWindowType() = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else legacyWindowType()
    @Suppress("DEPRECATION") private fun legacyWindowType() = WindowManager.LayoutParams.TYPE_PHONE
    @Suppress("DEPRECATION") private fun registerLegacyReceiver(filter: IntentFilter) { registerReceiver(screenReceiver, filter) }
    override fun onDestroy() { if (::pet.isInitialized && added) manager.removeView(pet); runCatching { unregisterReceiver(screenReceiver) }; scope.cancel(); super.onDestroy() }
    override fun onBind(intent: Intent?) = null
    companion object { fun start(context: Context) { ContextCompat.startForegroundService(context, Intent(context, PetOverlayService::class.java)) } }
}

class PetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) { if (intent?.action == "dev.mimo.pet.HIDE") context.stopService(Intent(context, PetOverlayService::class.java)) }
}
