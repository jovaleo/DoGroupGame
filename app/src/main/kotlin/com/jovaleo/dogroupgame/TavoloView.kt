package com.jovaleo.dogroupgame

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import com.jovaleo.dogroupgame.core.Aggiornamento
import com.jovaleo.dogroupgame.core.Effetto
import com.jovaleo.dogroupgame.core.Misure
import com.jovaleo.dogroupgame.core.Tavolo
import kotlin.math.min

/** Porta al [Tavolo] le dita e il tempo, e gli presta lo schermo per disegnarsi. */
class TavoloView(contesto: Context) : View(contesto) {
    private val tela = TelaAndroid(contesto)
    internal val tavolo = Tavolo(
        versione = contesto.packageManager.getPackageInfo(contesto.packageName, 0).versionName.orEmpty(),
        effetto = ::vibra,
    )

    /** Quanti pixel vale un'unità del tavolo. */
    internal var scala = 1f
        private set

    /** Fino a che momento il tavolo ha contato il tempo, in nanosecondi. Zero se non si muove niente. */
    private var ultimo = 0L

    override fun onSizeChanged(l: Int, a: Int, primaL: Int, primaA: Int) = misura(rootWindowInsets)

    override fun onApplyWindowInsets(bordi: WindowInsets): WindowInsets {
        misura(bordi)
        return super.onApplyWindowInsets(bordi)
    }

    private fun misura(bordi: WindowInsets?) {
        if (width == 0 || height == 0) return
        scala = min(width / 390f, height / 760f)
        val fotocamera = bordi?.getInsets(WindowInsets.Type.displayCutout())
        tavolo.misura(
            Misure(width / scala, height / scala, (fotocamera?.top ?: 0) / scala, (fotocamera?.bottom ?: 0) / scala),
        )
        invalidate()
    }

    /**
     * Fa qualcosa sul tavolo in un momento preciso: il tempo si conta fino a lì, e poi da lì. Così chi
     * ferma il tempo con il dito lo ferma quando tocca, e non all'immagine dopo. Se intanto se n'è già
     * disegnata una, si torna indietro di quel poco.
     */
    private inline fun nelMomento(ora: Long, cosa: () -> Unit) {
        if (ultimo != 0L) tavolo.avanza((ora - ultimo) / 1e9f)
        cosa()
        ultimo = if (tavolo.inMovimento) ora else 0L
    }

    override fun onDraw(canvas: Canvas) = nelMomento(System.nanoTime()) {
        canvas.save()
        canvas.scale(scala, scala)
        tela.canvas = canvas
        tavolo.disegna(tela)
        canvas.restore()
        if (tavolo.inMovimento) postInvalidateOnAnimation()
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(evento: MotionEvent): Boolean {
        // Il momento del tocco è in millisecondi, sullo stesso orologio delle immagini.
        nelMomento(evento.eventTime * 1_000_000) {
            when (evento.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> dito(evento, evento.actionIndex, tavolo::giu)
                MotionEvent.ACTION_MOVE -> for (i in 0 until evento.pointerCount) dito(evento, i, tavolo::muovi)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> dito(evento, evento.actionIndex, tavolo::su)
                MotionEvent.ACTION_CANCEL -> tavolo.staccaDita()
            }
        }
        invalidate()
        return true
    }

    private inline fun dito(evento: MotionEvent, indice: Int, a: (Int, Float, Float) -> Unit) =
        a(evento.getPointerId(indice), evento.getX(indice) / scala, evento.getY(indice) / scala)

    fun offri(aggiornamento: Aggiornamento) {
        tavolo.aggiornamento = aggiornamento
        invalidate()
    }

    fun indietro(): Boolean = tavolo.indietro().also { invalidate() }

    fun sospendi() {
        tavolo.sospendi()
        ultimo = 0L
        invalidate()
    }

    private fun vibra(effetto: Effetto) {
        performHapticFeedback(
            when (effetto) {
                Effetto.TOCCO -> HapticFeedbackConstants.VIRTUAL_KEY
                Effetto.VIA -> HapticFeedbackConstants.GESTURE_START
                Effetto.FERMI -> HapticFeedbackConstants.LONG_PRESS
                Effetto.PUNTO, Effetto.VITTORIA -> HapticFeedbackConstants.CONFIRM
                Effetto.ERRORE -> HapticFeedbackConstants.REJECT
            },
        )
    }
}
