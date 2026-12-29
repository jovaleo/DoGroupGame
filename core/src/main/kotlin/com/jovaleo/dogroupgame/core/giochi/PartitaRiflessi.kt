package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.min

class PartitaRiflessi(tavolo: Tavolo) : Partita(tavolo, Gioco.RIFLESSI) {
    private val gara = Riflessi(giocatori, tavolo.caso)

    /** Vero mentre lo schermo è verde e nessuno ha ancora toccato. */
    private val acceso get() = gara.verde && gara.primi.isEmpty()

    override val inMovimento get() = true

    override fun avanza(secondi: Float) {
        when (gara.avanza(secondi)) {
            Riflessi.Evento.VERDE -> tavolo.effetto(Effetto.VIA)
            Riflessi.Evento.PRESO -> tavolo.effetto(if (gara.vincitori.isEmpty()) Effetto.PUNTO else Effetto.VITTORIA)
            null -> Unit
        }
        if (gara.finita) finita(gara.punti.map { it.toFloat() })
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        val chi = zone.indexOfFirst { it.contiene(x, y) }
        if (chi >= 0 && gara.tocca(chi)) tavolo.effetto(Effetto.ERRORE)
    }

    /** Finché si aspetta è tutto uguale per tutti: con il fondo del suo colore qualcuno vedrebbe il verde peggio. */
    override fun disegna(tela: Tela) = with(tela) {
        rettangolo(0f, 0f, l, a, 0f, if (acceso) Colori.SEGNALE else Colori.INCHIOSTRO)
        for (z in zone) inZona(z) { riquadro(z) }
    }

    private fun Tela.riquadro(z: Zona) {
        val g = z.giocatore
        val chi = g.ordinal
        val primo = chi in gara.primi
        val w = z.larghezza
        if (!acceso) rettangolo(6f, 6f, w - 12, z.altezza - 12, 26f, if (primo) g.colore else Colori.NOTTE)
        val scritte = if (acceso) Colori.INCHIOSTRO else if (primo) g.scritte else Colori.BIANCO
        // Chi sta sui lati corti ha la fotocamera dalla sua parte.
        val alta = z.altezza - if (z.gradi % 180 == 0) bordo else 0f
        val lato = min(120f, alta - 104)
        val cx = w / 2
        val cy = (alta - 74) / 2
        val umore = when {
            gara.fuori[chi] -> Umore.FUORI
            acceso -> Umore.STUPITO
            primo -> Umore.FELICE
            gara.primi.isNotEmpty() -> Umore.ZITTO
            else -> Umore.CALMO
        }
        if (acceso) cerchio(cx, cy, lato * 0.6f, Colori.BIANCO)
        pedina(g, cx, cy, lato, chiara = primo, umore = umore)
        val titolo = when {
            primo && chi in gara.vincitori -> "Vince!"
            primo -> "Preso!"
            gara.fuori[chi] -> "Troppo presto"
            acceso -> "Tocca!"
            gara.primi.isNotEmpty() -> "Peccato"
            else -> "Aspetta…"
        }
        val sotto = cy + lato / 2
        scritta(titolo, cx, sotto + 28, corpoCheSta(titolo, w - 40, 30f, Carattere.TITOLO), scritte, Carattere.TITOLO)
        if (primo) {
            scritta("in ${secondi(gara.tempo)} secondi", cx, sotto + 57, 17f, scritte)
        } else {
            pallini(cx, sotto + 58, gara.punti[chi], Riflessi.TRAGUARDO, scritte)
        }
    }
}
