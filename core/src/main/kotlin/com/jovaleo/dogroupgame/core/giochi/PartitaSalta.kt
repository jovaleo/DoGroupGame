package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class PartitaSalta(tavolo: Tavolo) : Partita(tavolo, Gioco.SALTA) {
    private val gara = Salta(giocatori, tavolo.caso)
    private var festa = 0f

    override val inMovimento get() = true

    override fun avanza(secondi: Float) {
        if (gara.finita) {
            festa += secondi
            if (festa > FESTA) finita(gara.risultati)
            return
        }
        when (gara.avanza(secondi)) {
            Salta.Evento.VIA -> tavolo.effetto(Effetto.VIA)
            Salta.Evento.COLPO -> tavolo.effetto(Effetto.ERRORE)
            Salta.Evento.FINE -> tavolo.effetto(Effetto.VITTORIA)
            null -> Unit
        }
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        val chi = zone.indexOfFirst { it.contiene(x, y) }
        if (chi >= 0) gara.salta(chi)
    }

    /** Quanta zona resta almeno sotto alla strada, per le vite e le parole. */
    private val terra get() = bordo + 102

    /**
     * Quanta strada si vede: la stessa in ogni zona, grande o piccola che sia, perché tutti
     * vedano arrivare gli ostacoli nello stesso momento.
     */
    private val vista get() = zone.minOf { it.larghezza * CIELO / (it.altezza - terra) }.coerceIn(200f, 260f)

    override fun disegna(tela: Tela) = with(tela) {
        val vista = vista
        for (z in zone) inZona(z) {
            rettangolo(0f, 0f, z.larghezza + 1, z.altezza + 1, 0f, z.giocatore.scuro)
            val k = min(z.larghezza / vista, (z.altezza - terra) / CIELO)
            // Nelle zone alte la strada sta lontana da chi gioca, così il dito non la copre.
            val y = min(z.altezza - terra, CIELO * k + 40)
            con((z.larghezza - vista * k) / 2, y, fattore = k) { corsa(z, vista, y / k) }
            sotto(z, y)
        }
    }

    /** La strada, con lo zero dove il corridore poggia i piedi e gli ostacoli tagliati ai lati. */
    private fun Tela.corsa(z: Zona, vista: Float, alta: Float) {
        val g = z.giocatore
        val c = gara.corridori[g.ordinal]
        val strada = if (c.inGara) gara.strada else c.fermo
        rettangolo(0f, -alta, vista + 1, alta, 0f, g.colore)
        fun pezzo(da: Float, lungo: Float, y: Float, alto: Float, colore: Int) {
            val x = max(0f, da)
            val fine = min(vista, da + lungo)
            if (fine > x) rettangolo(x, y, fine - x, alto, min(3f, (fine - x) / 2), colore)
        }
        // I segni sulla strada fanno vedere quanto si va forte.
        var segno = -(strada % 58)
        while (segno < vista) {
            pezzo(segno, 24f, 5f, 3.5f, g.colore)
            segno += 58
        }
        val vince = gara.finita && c.inGara
        if (!vince) for (o in gara.ostacoli) pezzo(PIEDI + o.da - strada, o.lungo, -o.alto, o.alto, g.scritte)
        // Dopo un colpo lampeggia, finché può passare attraverso agli ostacoli.
        if (c.inGara && !vince && c.colpito > 0 && (c.colpito * 10).toInt() % 2 == 0) return
        val gradi = if (!c.inGara) -14f else c.salto?.let { (it - 0.5f) * 44 } ?: 0f
        val umore = when {
            !c.inGara -> Umore.FUORI
            vince -> Umore.FELICE
            c.colpito > 0 -> Umore.STUPITO
            else -> Umore.CALMO
        }
        // Chi vince, quando è atterrato, saltella sul posto.
        val saltello = if (vince && c.salto == null) 16 * abs(sin(festa * 9)) else 0f
        pedina(g, PIEDI, -c.altezza - saltello - 20, 44f, chiara = true, gradi = gradi, umore = umore)
    }

    /** Sotto alla strada le vite che restano, e in fondo che cosa fare. */
    private fun Tela.sotto(z: Zona, strada: Float) {
        val g = z.giocatore
        val c = gara.corridori[g.ordinal]
        val cx = z.larghezza / 2
        for (i in 0 until Salta.VITE) simbolo(Simbolo.CUORE, cx + (i - 1) * 30, strada + 38, 24f, if (i < c.vite) g.scritte else Colori.velato(g.scritte, 0.25f))
        val testo = when {
            gara.finita && c.inGara -> "Vince!"
            !c.inGara -> "Fuori"
            gara.inAttesa -> "Pronti…"
            else -> "Tocca per saltare"
        }
        scritta(testo, cx, z.altezza - bordo - 32, corpoCheSta(testo, z.larghezza - 30, 19f, Carattere.FORTE), g.scritte)
    }

    private companion object {
        const val FESTA = 1.9f

        /** Quanto cielo serve per un salto intero. */
        const val CIELO = Salta.SALTO + 44

        /** Dove sta il corridore. */
        const val PIEDI = 38f
    }
}
