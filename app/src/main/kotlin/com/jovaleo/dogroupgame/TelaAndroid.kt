package com.jovaleo.dogroupgame

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import com.jovaleo.dogroupgame.core.Allinea
import com.jovaleo.dogroupgame.core.Carattere
import com.jovaleo.dogroupgame.core.Passo
import com.jovaleo.dogroupgame.core.Tela
import com.jovaleo.dogroupgame.core.Tracciato

/** Disegna sul Canvas di Android quello che il modulo core chiede a una [Tela]. */
class TelaAndroid(contesto: Context) : Tela {
    lateinit var canvas: Canvas

    private val pieno = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tratto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val penna = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG or Paint.LINEAR_TEXT_FLAG)
    private val puntini = HashMap<Float, DashPathEffect>()
    private val caratteri = mapOf(
        Carattere.TITOLO to contesto.resources.getFont(R.font.dynapuff_bold),
        Carattere.TESTO to contesto.resources.getFont(R.font.rubik_medium),
        Carattere.FORTE to contesto.resources.getFont(R.font.rubik_bold),
    )

    private fun pieno(colore: Int) = pieno.apply { color = colore }

    private fun tratto(spessore: Float, colore: Int, passo: Float = 0f) = tratto.apply {
        color = colore
        strokeWidth = spessore
        // Trattini quasi lunghi zero: con le estremità tonde diventano puntini.
        pathEffect = if (passo > 0) puntini.getOrPut(passo) { DashPathEffect(floatArrayOf(0.1f, passo), 0f) } else null
    }

    override fun rettangolo(x: Float, y: Float, l: Float, a: Float, raggio: Float, colore: Int) =
        canvas.drawRoundRect(x, y, x + l, y + a, raggio, raggio, pieno(colore))

    override fun bordo(x: Float, y: Float, l: Float, a: Float, raggio: Float, spessore: Float, colore: Int) =
        canvas.drawRoundRect(x, y, x + l, y + a, raggio, raggio, tratto(spessore, colore))

    override fun cerchio(x: Float, y: Float, r: Float, colore: Int) = canvas.drawCircle(x, y, r, pieno(colore))

    override fun anello(x: Float, y: Float, r: Float, spessore: Float, colore: Int, passo: Float) =
        canvas.drawCircle(x, y, r, tratto(spessore, colore, passo))

    override fun linea(x1: Float, y1: Float, x2: Float, y2: Float, spessore: Float, colore: Int, passo: Float) =
        canvas.drawLine(x1, y1, x2, y2, tratto(spessore, colore, passo))

    override fun forma(tracciato: Tracciato, colore: Int) = canvas.drawPath(percorso(tracciato), pieno(colore))

    override fun contorno(tracciato: Tracciato, spessore: Float, colore: Int, passo: Float) =
        canvas.drawPath(percorso(tracciato), tratto(spessore, colore, passo))

    private fun percorso(t: Tracciato): Path = t.pronto as? Path ?: Path().also { p ->
        for (passo in t.passi) when (passo) {
            is Passo.Muovi -> p.moveTo(passo.x, passo.y)
            is Passo.Linea -> p.lineTo(passo.x, passo.y)
            is Passo.Curva -> p.cubicTo(passo.x1, passo.y1, passo.x2, passo.y2, passo.x, passo.y)
            Passo.Chiudi -> p.close()
        }
        t.pronto = p
    }

    private fun penna(corpo: Float, carattere: Carattere) = penna.apply {
        textSize = corpo
        typeface = caratteri.getValue(carattere)
    }

    override fun testo(testo: String, x: Float, base: Float, corpo: Float, colore: Int, carattere: Carattere, allinea: Allinea) {
        val p = penna(corpo, carattere)
        p.color = colore
        p.textAlign = when (allinea) {
            Allinea.SINISTRA -> Paint.Align.LEFT
            Allinea.CENTRO -> Paint.Align.CENTER
            Allinea.DESTRA -> Paint.Align.RIGHT
        }
        canvas.drawText(testo, x, base, p)
    }

    override fun larghezza(testo: String, corpo: Float, carattere: Carattere) = penna(corpo, carattere).measureText(testo)

    override fun salva() {
        canvas.save()
    }

    override fun ripristina() = canvas.restore()
    override fun sposta(dx: Float, dy: Float) = canvas.translate(dx, dy)
    override fun ruota(gradi: Float) = canvas.rotate(gradi)
    override fun ingrandisci(fattore: Float) = canvas.scale(fattore, fattore)
}
