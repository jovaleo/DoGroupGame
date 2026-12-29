package com.jovaleo.dogroupgame.core

import java.awt.BasicStroke
import java.awt.Color
import java.awt.Font
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.Shape
import java.awt.font.FontRenderContext
import java.awt.geom.AffineTransform
import java.awt.geom.Ellipse2D
import java.awt.geom.Line2D
import java.awt.geom.Path2D
import java.awt.geom.Rectangle2D
import java.awt.geom.RoundRectangle2D
import java.awt.image.BufferedImage
import java.io.File

/**
 * Disegna le schermate su un'immagine, con gli stessi caratteri dell'app.
 * Segna anche dove finisce ogni scritta, così i test trovano quelle tagliate.
 */
class TelaImmagine(private val misure: Misure, ingrandita: Float = 2f) : Tela {
    val immagine = BufferedImage(
        (misure.l * ingrandita).toInt(), (misure.a * ingrandita).toInt(), BufferedImage.TYPE_INT_RGB,
    )
    private val g: Graphics2D = immagine.createGraphics().apply {
        setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON)
        scale(ingrandita.toDouble(), ingrandita.toDouble())
    }
    private val base = g.transform
    private val pila = ArrayDeque<AffineTransform>()

    data class Scritta(val testo: String, val area: Rectangle2D)

    /** Le scritte e il rettangolo che occupano sullo schermo, in unità. */
    val scritte = mutableListOf<Scritta>()

    private fun riempi(forma: Shape, colore: Int) {
        g.color = Color(colore, true)
        g.fill(forma)
    }

    private fun ripassa(forma: Shape, spessore: Float, colore: Int, passo: Float) {
        g.color = Color(colore, true)
        g.stroke = if (passo > 0) {
            BasicStroke(spessore, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, floatArrayOf(0.1f, passo), 0f)
        } else {
            BasicStroke(spessore, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        }
        g.draw(forma)
    }

    override fun rettangolo(x: Float, y: Float, l: Float, a: Float, raggio: Float, colore: Int) =
        riempi(RoundRectangle2D.Float(x, y, l, a, raggio * 2, raggio * 2), colore)

    override fun bordo(x: Float, y: Float, l: Float, a: Float, raggio: Float, spessore: Float, colore: Int) =
        ripassa(RoundRectangle2D.Float(x, y, l, a, raggio * 2, raggio * 2), spessore, colore, 0f)

    override fun cerchio(x: Float, y: Float, r: Float, colore: Int) = riempi(Ellipse2D.Float(x - r, y - r, r * 2, r * 2), colore)

    override fun anello(x: Float, y: Float, r: Float, spessore: Float, colore: Int, passo: Float) =
        ripassa(Ellipse2D.Float(x - r, y - r, r * 2, r * 2), spessore, colore, passo)

    override fun linea(x1: Float, y1: Float, x2: Float, y2: Float, spessore: Float, colore: Int, passo: Float) =
        ripassa(Line2D.Float(x1, y1, x2, y2), spessore, colore, passo)

    override fun forma(tracciato: Tracciato, colore: Int) = riempi(java(tracciato), colore)

    override fun contorno(tracciato: Tracciato, spessore: Float, colore: Int, passo: Float) =
        ripassa(java(tracciato), spessore, colore, passo)

    private fun java(t: Tracciato): Path2D = t.pronto as? Path2D ?: Path2D.Float().also { p ->
        for (passo in t.passi) when (passo) {
            is Passo.Muovi -> p.moveTo(passo.x, passo.y)
            is Passo.Linea -> p.lineTo(passo.x, passo.y)
            is Passo.Curva -> p.curveTo(passo.x1, passo.y1, passo.x2, passo.y2, passo.x, passo.y)
            Passo.Chiudi -> p.closePath()
        }
        t.pronto = p
    }

    override fun testo(testo: String, x: Float, base: Float, corpo: Float, colore: Int, carattere: Carattere, allinea: Allinea) {
        val larga = larghezza(testo, corpo, carattere)
        val da = when (allinea) {
            Allinea.SINISTRA -> x
            Allinea.CENTRO -> x - larga / 2
            Allinea.DESTRA -> x - larga
        }
        g.color = Color(colore, true)
        g.font = CARATTERI.getValue(carattere).deriveFont(corpo)
        g.drawString(testo, da, base)
        val locale = Rectangle2D.Float(da, base - corpo * 0.75f, larga, corpo * 0.95f)
        val sullo = AffineTransform(this.base.createInverse()).apply { concatenate(g.transform) }
        scritte += Scritta(testo, sullo.createTransformedShape(locale).bounds2D)
    }

    override fun larghezza(testo: String, corpo: Float, carattere: Carattere): Float =
        CARATTERI.getValue(carattere).deriveFont(corpo).getStringBounds(testo, CONTESTO).width.toFloat()

    override fun salva() = pila.addLast(g.transform)
    override fun ripristina() {
        g.transform = pila.removeLast()
    }

    override fun sposta(dx: Float, dy: Float) = g.translate(dx.toDouble(), dy.toDouble())
    override fun ruota(gradi: Float) = g.rotate(Math.toRadians(gradi.toDouble()))
    override fun ingrandisci(fattore: Float) = g.scale(fattore.toDouble(), fattore.toDouble())

    private companion object {
        val CONTESTO = FontRenderContext(null, true, true)
        val CARATTERI = mapOf(
            Carattere.TITOLO to "dynapuff_bold", Carattere.TESTO to "rubik_medium", Carattere.FORTE to "rubik_bold",
        ).mapValues { (_, nome) -> Font.createFont(Font.TRUETYPE_FONT, File("../app/src/main/res/font/$nome.ttf")) }
    }
}

/** Non disegna niente, ma si accorge se le si chiede una cosa impossibile. */
object TelaVuota : Tela {
    private fun veri(vararg numeri: Float) = check(numeri.all { it.isFinite() }) { "Numeri impossibili: ${numeri.toList()}" }

    override fun rettangolo(x: Float, y: Float, l: Float, a: Float, raggio: Float, colore: Int) = veri(x, y, l, a, raggio)
    override fun bordo(x: Float, y: Float, l: Float, a: Float, raggio: Float, spessore: Float, colore: Int) = veri(x, y, l, a, raggio)
    override fun cerchio(x: Float, y: Float, r: Float, colore: Int) = veri(x, y, r)
    override fun anello(x: Float, y: Float, r: Float, spessore: Float, colore: Int, passo: Float) = veri(x, y, r)
    override fun linea(x1: Float, y1: Float, x2: Float, y2: Float, spessore: Float, colore: Int, passo: Float) = veri(x1, y1, x2, y2)
    override fun forma(tracciato: Tracciato, colore: Int) {}
    override fun contorno(tracciato: Tracciato, spessore: Float, colore: Int, passo: Float) {}
    override fun testo(testo: String, x: Float, base: Float, corpo: Float, colore: Int, carattere: Carattere, allinea: Allinea) = veri(x, base, corpo)
    override fun larghezza(testo: String, corpo: Float, carattere: Carattere) = testo.length * corpo * 0.6f
    override fun salva() {}
    override fun ripristina() {}
    override fun sposta(dx: Float, dy: Float) = veri(dx, dy)
    override fun ruota(gradi: Float) = veri(gradi)
    override fun ingrandisci(fattore: Float) = veri(fattore)
}
