package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.min

/**
 * Le partite a chi tocca per primo la carta giusta: nella sua zona ognuno ha le carte in una griglia,
 * e sotto il nome e i punti. Ogni gioco disegna la domanda e quello che c'è sulle carte.
 */
abstract class PartitaDiCarte<D, T>(tavolo: Tavolo, gioco: Gioco) : Partita(tavolo, gioco) {
    protected abstract val gara: GaraDiCarte<D, T>

    /** Che cosa è successo a una carta in questo turno. */
    protected enum class Stato { SCOPERTA, PRESA, SBAGLIATA, SPENTA }

    protected abstract fun griglia(z: Zona): Griglia

    /** Tutto quello che nella zona sta dietro o sopra alle carte. */
    protected abstract fun Tela.sfondo(z: Zona)
    protected abstract fun Tela.carta(carta: T, x: Float, y: Float, griglia: Griglia, stato: Stato, g: Giocatore)
    protected open fun scritte(g: Giocatore) = g.scritte

    override val inMovimento get() = true

    override fun avanza(secondi: Float) {
        when (gara.avanza(secondi)) {
            GaraDiCarte.Evento.DOMANDA -> tavolo.effetto(Effetto.VIA)
            GaraDiCarte.Evento.PRESA -> tavolo.effetto(if (gara.vincitore != null) Effetto.VITTORIA else Effetto.PUNTO)
            null -> Unit
        }
        if (gara.finita) finita(gara.punti.map { it.toFloat() })
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        val z = zone.firstOrNull { it.contiene(x, y) } ?: return
        val chi = z.giocatore.ordinal
        val quale = griglia(z).quale(z.locale(x, y)) ?: return
        if (gara.tocca(chi, gara.carte[chi][quale]) == false) tavolo.effetto(Effetto.ERRORE)
    }

    override fun disegna(tela: Tela) = with(tela) {
        for (z in zone) inZona(z) {
            val g = z.giocatore
            val chi = g.ordinal
            val griglia = griglia(z)
            sfondo(z)
            gara.carte[chi].forEachIndexed { i, c -> carta(c, griglia.x(i), griglia.y(i), griglia, stato(chi, c), g) }
            val titolo = when {
                gara.vincitore == chi -> "Vince!"
                gara.preso == chi -> "Preso!"
                gara.errori[chi] != null -> "Sbagliato"
                else -> g.nome
            }
            val cx = z.larghezza / 2
            scritta(titolo, cx, griglia.fine + 24, 26f, scritte(g), Carattere.TITOLO)
            pallini(cx, griglia.fine + 52, gara.punti[chi], GaraDiCarte.TRAGUARDO, scritte(g))
        }
    }

    private fun stato(chi: Int, carta: T) = when {
        gara.preso == chi && carta == gara.giusta -> Stato.PRESA
        gara.errori[chi] == carta -> Stato.SBAGLIATA
        gara.errori[chi] != null -> Stato.SPENTA
        else -> Stato.SCOPERTA
    }

    /** Il fondo di una carta bianca, e il colore di quello che ci sta sopra. */
    protected fun Tela.cartoncino(x: Float, y: Float, griglia: Griglia, stato: Stato, g: Giocatore): Int {
        val l = griglia.l
        val a = griglia.a
        when (stato) {
            Stato.PRESA -> rettangolo(x, y, l, a, 20f, Colori.INCHIOSTRO)
            Stato.SBAGLIATA -> bordo(x + 2, y + 2, l - 4, a - 4, 18f, 4f, Colori.INCHIOSTRO)
            Stato.SPENTA -> rettangolo(x, y, l, a, 20f, Colori.velato(Colori.BIANCO, 0.45f))
            Stato.SCOPERTA -> rettangolo(x, y, l, a, 20f, Colori.BIANCO)
        }
        return if (stato == Stato.PRESA) g.chiaro else Colori.INCHIOSTRO
    }

    /** I tre puntini di quando la domanda non è ancora uscita. */
    protected fun Tela.puntini(cx: Float, cy: Float, colore: Int) {
        for (i in -1..1) cerchio(cx + i * 26, cy, 7f, colore)
    }

    /** Quattro carte, due per fila. In tre, chi ha più posto le ha comunque grandi come gli altri. */
    protected fun quattro(z: Zona) =
        Griglia(z, 4, 2, 112f, min(150f, (zone.minOf { it.larghezza } - 37) / 2), min(92f, (z.altezza - bordo - 189) / 2))

    /** Dove stanno le carte nella zona di un giocatore, sotto alla domanda. */
    protected class Griglia(z: Zona, private val carte: Int, private val colonne: Int, private val inizio: Float, larga: Float, alta: Float) {
        private val file = carte / colonne
        val l = min(larga, (z.larghezza - 28 - (colonne - 1) * SPAZIO) / colonne)
        val a = min(alta, (z.altezza - inizio - 68 - (file - 1) * SPAZIO) / file)
        private val sinistra = (z.larghezza - colonne * l - (colonne - 1) * SPAZIO) / 2
        val fine = inizio + file * a + (file - 1) * SPAZIO

        fun x(i: Int) = sinistra + i % colonne * (l + SPAZIO)
        fun y(i: Int) = inizio + i / colonne * (a + SPAZIO)

        fun quale(p: Punto) = (0 until carte).firstOrNull { i ->
            // Lo spazio tra le carte si divide tra le vicine: un tocco un po' storto vale.
            p.x >= x(i) - SPAZIO / 2 && p.x < x(i) + l + SPAZIO / 2 && p.y >= y(i) - SPAZIO / 2 && p.y < y(i) + a + SPAZIO / 2
        }

        private companion object {
            const val SPAZIO = 9f
        }
    }
}
