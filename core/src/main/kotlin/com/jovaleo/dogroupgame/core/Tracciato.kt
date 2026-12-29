package com.jovaleo.dogroupgame.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.acos

/** Un pezzo di contorno. Le curve sono tutte cubiche: sia Android sia Java le disegnano da sole. */
sealed interface Passo {
    data class Muovi(val x: Float, val y: Float) : Passo
    data class Linea(val x: Float, val y: Float) : Passo
    data class Curva(val x1: Float, val y1: Float, val x2: Float, val y2: Float, val x: Float, val y: Float) : Passo
    data object Chiudi : Passo
}

/** Una forma da riempire o da ripassare. */
class Tracciato(val passi: List<Passo>) {
    /** La stessa forma già convertita da chi disegna, che così la prepara una volta sola. */
    var pronto: Any? = null

    companion object {
        /** Legge una forma scritta come nell'attributo `d` di un file SVG. */
        fun da(svg: String): Tracciato = LettoreSvg(svg).leggi()
    }
}

private class LettoreSvg(private val testo: String) {
    private var i = 0
    private var x = 0.0
    private var y = 0.0
    private var inizioX = 0.0
    private var inizioY = 0.0
    private val passi = mutableListOf<Passo>()

    fun leggi(): Tracciato {
        var comando = ' '
        while (true) {
            saltaSpazi()
            if (i >= testo.length) break
            if (testo[i].isLetter()) comando = testo[i++]
            esegui(comando)
            // Dopo il primo punto, altre coppie di numeri sono linee.
            if (comando == 'M') comando = 'L'
            if (comando == 'm') comando = 'l'
        }
        return Tracciato(passi)
    }

    private fun esegui(comando: Char) {
        val dx = if (comando.isLowerCase()) x else 0.0
        val dy = if (comando.isLowerCase()) y else 0.0
        when (comando.uppercaseChar()) {
            'M' -> {
                x = dx + numero(); y = dy + numero()
                inizioX = x; inizioY = y
                passi += Passo.Muovi(x.toFloat(), y.toFloat())
            }
            'L' -> linea(dx + numero(), dy + numero())
            'H' -> linea(dx + numero(), y)
            'V' -> linea(x, dy + numero())
            'C' -> curva(dx + numero(), dy + numero(), dx + numero(), dy + numero(), dx + numero(), dy + numero())
            'Q' -> {
                val qx = dx + numero(); val qy = dy + numero()
                val fx = dx + numero(); val fy = dy + numero()
                curva(x + (qx - x) * 2 / 3, y + (qy - y) * 2 / 3, fx + (qx - fx) * 2 / 3, fy + (qy - fy) * 2 / 3, fx, fy)
            }
            'A' -> {
                val rx = numero(); val ry = numero(); val gradi = numero()
                val grande = numero() != 0.0; val orario = numero() != 0.0
                arco(rx, ry, gradi, grande, orario, dx + numero(), dy + numero())
            }
            'Z' -> {
                passi += Passo.Chiudi
                x = inizioX; y = inizioY
            }
            else -> error("Comando SVG non previsto: $comando")
        }
    }

    private fun linea(nx: Double, ny: Double) {
        x = nx; y = ny
        passi += Passo.Linea(x.toFloat(), y.toFloat())
    }

    private fun curva(x1: Double, y1: Double, x2: Double, y2: Double, nx: Double, ny: Double) {
        passi += Passo.Curva(x1.toFloat(), y1.toFloat(), x2.toFloat(), y2.toFloat(), nx.toFloat(), ny.toFloat())
        x = nx; y = ny
    }

    /** Trasforma un arco in curve, un quarto di giro alla volta, con le formule della specifica SVG. */
    private fun arco(rx0: Double, ry0: Double, gradi: Double, grande: Boolean, orario: Boolean, fx: Double, fy: Double) {
        if (rx0 == 0.0 || ry0 == 0.0) return linea(fx, fy)
        val a = gradi * PI / 180
        val ca = cos(a); val sa = sin(a)
        val mx = (x - fx) / 2; val my = (y - fy) / 2
        val px = ca * mx + sa * my; val py = -sa * mx + ca * my
        val stretto = px * px / (rx0 * rx0) + py * py / (ry0 * ry0)
        val allarga = if (stretto > 1) sqrt(stretto) else 1.0
        val rx = abs(rx0) * allarga; val ry = abs(ry0) * allarga
        val sotto = rx * rx * py * py + ry * ry * px * px
        val k = sqrt(max(0.0, (rx * rx * ry * ry - sotto) / sotto)) * if (grande == orario) -1 else 1
        val cxp = k * rx * py / ry; val cyp = -k * ry * px / rx
        val cx = ca * cxp - sa * cyp + (x + fx) / 2; val cy = sa * cxp + ca * cyp + (y + fy) / 2
        fun angolo(ux: Double, uy: Double, vx: Double, vy: Double): Double {
            val coseno = (ux * vx + uy * vy) / (sqrt(ux * ux + uy * uy) * sqrt(vx * vx + vy * vy))
            return acos(coseno.coerceIn(-1.0, 1.0)) * if (ux * vy - uy * vx < 0) -1 else 1
        }
        val ux = (px - cxp) / rx; val uy = (py - cyp) / ry
        val parte = angolo(1.0, 0.0, ux, uy)
        var giro = angolo(ux, uy, (-px - cxp) / rx, (-py - cyp) / ry)
        if (!orario && giro > 0) giro -= 2 * PI
        if (orario && giro < 0) giro += 2 * PI
        val pezzi = max(1, ceil(abs(giro) / (PI / 2) - 1e-9).toInt())
        val passo = giro / pezzi
        val t = 4.0 / 3 * tan(passo / 4)
        fun punto(ex: Double, ey: Double) = Pair(cx + ca * rx * ex - sa * ry * ey, cy + sa * rx * ex + ca * ry * ey)
        for (n in 0 until pezzi) {
            val da = parte + n * passo; val a2 = da + passo
            val (x1, y1) = punto(cos(da) - t * sin(da), sin(da) + t * cos(da))
            val (x2, y2) = punto(cos(a2) + t * sin(a2), sin(a2) - t * cos(a2))
            val (nx, ny) = if (n == pezzi - 1) Pair(fx, fy) else punto(cos(a2), sin(a2))
            curva(x1, y1, x2, y2, nx, ny)
        }
    }

    private fun saltaSpazi() {
        while (i < testo.length && (testo[i].isWhitespace() || testo[i] == ',')) i++
    }

    private fun numero(): Double {
        saltaSpazi()
        val da = i
        if (i < testo.length && (testo[i] == '-' || testo[i] == '+')) i++
        var punto = false
        while (i < testo.length && (testo[i].isDigit() || (testo[i] == '.' && !punto))) {
            if (testo[i] == '.') punto = true
            i++
        }
        return testo.substring(da, i).toDouble()
    }
}
