package com.jovaleo.dogroupgame

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.window.OnBackInvokedDispatcher

/** L'unica schermata per Android: a tutto schermo, sempre accesa, disegnata da [TavoloView]. */
class GiocoActivity : Activity() {
    internal lateinit var vista: TavoloView
        private set
    private lateinit var aggiornamenti: Aggiornamenti

    override fun onCreate(stato: Bundle?) {
        super.onCreate(stato)
        vista = TavoloView(this)
        setContentView(vista)
        aggiornamenti = Aggiornamenti(applicationContext, vista::offri)
        @Suppress("DEPRECATION") // Da Android 15 è già così; prima bisogna chiederlo.
        window.setDecorFitsSystemWindows(false)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) { indietro() }
        }
    }

    override fun onStart() {
        super.onStart()
        aggiornamenti.cerca()
    }

    /** Con le barre nascoste il gesto indietro ne chiede due: chi gioca vicino al bordo non esce per sbaglio. */
    override fun onWindowFocusChanged(inPrimoPiano: Boolean) {
        super.onWindowFocusChanged(inPrimoPiano)
        if (!inPrimoPiano) return
        window.insetsController?.run {
            systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsets.Type.systemBars())
        }
    }

    override fun onPause() {
        vista.sospendi()
        super.onPause()
    }

    /** Serve solo prima di Android 13: dopo c'è la chiamata registrata in onCreate. */
    @SuppressLint("GestureBackNavigation")
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() = indietro()

    private fun indietro() {
        if (!vista.indietro()) finish()
    }
}
