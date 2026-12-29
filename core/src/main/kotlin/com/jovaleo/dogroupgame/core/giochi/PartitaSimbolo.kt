package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.min

class PartitaSimbolo(tavolo: Tavolo) : Partita(tavolo, Gioco.SIMBOLO) {
    private val gara = TrovaSimbolo(giocatori, tavolo.caso)

    override val inMovimento get() = true

    override fun avanza(secondi: Float) {
        if (gara.avanza(secondi)) tavolo.effetto(Effetto.VIA)
        if (gara.finita) finita(gara.punti.map { it.toFloat() })
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        val z = zone.firstOrNull { it.contiene(x, y) } ?: return
        val chi = z.giocatore.ordinal
        val p = z.locale(x, y)
        val quale = Griglia(z).quale(p) ?: return
        when (gara.tocca(chi, gara.carte[chi][quale])) {
            true -> tavolo.effetto(if (gara.vincitore != null) Effetto.VITTORIA else Effetto.PUNTO)
            false -> tavolo.effetto(Effetto.ERRORE)
            null -> Unit
        }
    }

    /** Dove stanno le sei carte nella zona di un giocatore, sotto al simbolo comune. */
    private class Griglia(z: Zona) {
        private val larga = z.larghezza > 300
        private val colonne = if (larga) 3 else 2
        private val file = TrovaSimbolo.SIMBOLI / colonne
        private val inizio = if (larga) 98f else 88f
        val l = min(110f, (z.larghezza - 28 - (colonne - 1) * SPAZIO) / colonne)
        val a = min(if (larga) 100f else 80f, (z.altezza - inizio - 68 - (file - 1) * SPAZIO) / file)
        private val sinistra = (z.larghezza - colonne * l - (colonne - 1) * SPAZIO) / 2
        val fine = inizio + file * a + (file - 1) * SPAZIO

        fun x(i: Int) = sinistra + i % colonne * (l + SPAZIO)
        fun y(i: Int) = inizio + i / colonne * (a + SPAZIO)

        fun quale(p: Punto) = (0 until TrovaSimbolo.SIMBOLI).firstOrNull { i ->
            // Lo spazio tra le carte si divide tra le vicine: un tocco un po' storto vale.
            p.x >= x(i) - SPAZIO / 2 && p.x < x(i) + l + SPAZIO / 2 && p.y >= y(i) - SPAZIO / 2 && p.y < y(i) + a + SPAZIO / 2
        }

        private companion object {
            const val SPAZIO = 9f
        }
    }

    override fun disegna(tela: Tela) = with(tela) {
        for (z in zone) inZona(z) { zona(z) }
        cerchio(l / 2, a / 2, 82f, Colori.INCHIOSTRO)
        val preso = gara.preso
        cerchio(l / 2, a / 2, 72f, if (preso != null) Giocatore.entries[preso].chiaro else Colori.BIANCO)
        val mira = gara.mira
        if (mira != null) {
            simbolo(mira, l / 2, a / 2, 96f, Colori.INCHIOSTRO, gara.giro)
        } else {
            for (i in -1..1) cerchio(l / 2 + i * 26, a / 2, 7f, Colori.INCHIOSTRO)
        }
    }

    private fun Tela.zona(z: Zona) {
        val g = z.giocatore
        val chi = g.ordinal
        val griglia = Griglia(z)
        rettangolo(0f, 0f, z.larghezza + 1, z.altezza + 1, 0f, g.colore)
        gara.carte[chi].forEachIndexed { i, s ->
            val giusta = gara.preso == chi && s == gara.mira
            val sbagliata = gara.errori[chi] == s
            val x = griglia.x(i)
            val y = griglia.y(i)
            when {
                giusta -> rettangolo(x, y, griglia.l, griglia.a, 20f, Colori.INCHIOSTRO)
                sbagliata -> bordo(x + 2, y + 2, griglia.l - 4, griglia.a - 4, 18f, 4f, Colori.INCHIOSTRO)
                gara.errori[chi] != null -> rettangolo(x, y, griglia.l, griglia.a, 20f, Colori.velato(Colori.BIANCO, 0.45f))
                else -> rettangolo(x, y, griglia.l, griglia.a, 20f, Colori.BIANCO)
            }
            val lato = min(griglia.a * 0.64f, 54f)
            simbolo(s, x + griglia.l / 2, y + griglia.a / 2, lato, if (giusta) g.chiaro else Colori.INCHIOSTRO)
        }
        val titolo = when {
            gara.vincitore == chi -> "Vince!"
            gara.preso == chi -> "Preso!"
            gara.errori[chi] != null -> "Sbagliato"
            else -> g.nome
        }
        val cx = z.larghezza / 2
        scritta(titolo, cx, griglia.fine + 24, 26f, g.scritte, Carattere.TITOLO)
        for (i in 0 until TrovaSimbolo.TRAGUARDO) {
            val x = cx + (i - (TrovaSimbolo.TRAGUARDO - 1) / 2f) * 24
            if (i < gara.punti[chi]) cerchio(x, griglia.fine + 52, 8.5f, g.scritte)
            else anello(x, griglia.fine + 52, 7.5f, 2.5f, g.scritte)
        }
    }
}
