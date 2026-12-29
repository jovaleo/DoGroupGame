package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.max
import kotlin.math.min

class PartitaScie(tavolo: Tavolo) : Partita(tavolo, Gioco.SCIE) {
    /** La striscia di ognuno, con i due pulsanti. */
    private val fascia get() = 124f + bordo
    private val gara: Scie = Scie.griglia(l - 2 * ORLO, a - 2 * (fascia + ORLO)).let { (colonne, righe) ->
        Scie(giocatori, colonne, righe, tavolo.caso)
    }

    /** I pulsanti appena toccati, sinistra e destra di ognuno: si illuminano un attimo. */
    private val premuti = FloatArray(giocatori * 2)
    private var festa = 0f

    override val inMovimento get() = true

    override fun avanza(secondi: Float) {
        for (i in premuti.indices) premuti[i] = max(0f, premuti[i] - secondi)
        when (gara.avanza(secondi)) {
            Scie.Evento.VIA -> tavolo.effetto(Effetto.VIA)
            Scie.Evento.FUORI -> tavolo.effetto(Effetto.ERRORE)
            Scie.Evento.GIRO -> tavolo.effetto(
                when {
                    gara.vincitore != null -> Effetto.VITTORIA
                    gara.primo != null -> Effetto.PUNTO
                    else -> Effetto.ERRORE
                },
            )
            null -> Unit
        }
        if (gara.vincitore == null) return
        festa += secondi
        if (festa > FESTA) finita(gara.punti.map { it.toFloat() })
    }

    /** Vale tutta la zona: a sinistra si gira a sinistra, a destra a destra. */
    override fun giu(dito: Int, x: Float, y: Float) {
        val z = zone.firstOrNull { it.contiene(x, y) } ?: return
        val aDestra = z.locale(x, y).x > z.larghezza / 2
        val chi = z.giocatore.ordinal
        if (gara.gira(chi, aDestra)) premuti[chi * 2 + if (aDestra) 1 else 0] = LUCE
    }

    override fun disegna(tela: Tela) = with(tela) {
        rettangolo(0f, 0f, l, a, 0f, Colori.BLU_CHIARO)
        val lato = min((l - 2 * ORLO) / gara.colonne, (a - 2 * (fascia + ORLO)) / gara.righe)
        con((l - gara.colonne * lato) / 2, (a - gara.righe * lato) / 2) { campo(lato) }
        for (z in zone) inZona(z) { con(0f, z.altezza - fascia) { fasciaDi(z) } }
    }

    private fun Tela.campo(lato: Float) {
        bordo(-6f, -6f, gara.colonne * lato + 12, gara.righe * lato + 12, 10f, 6f, Colori.INCHIOSTRO)
        // Il centro di una casella, o di un punto tra due caselle.
        fun Float.punto() = (this + 0.5f) * lato
        for (w in gara.linee) {
            val colore = Giocatore.entries[w.chi].colore
            val punti = w.angoli + testa(w)
            for ((da, fine) in punti.zipWithNext()) linea(da.x.punto(), da.y.punto(), fine.x.punto(), fine.y.punto(), lato * 0.62f, colore)
        }
        for (w in gara.linee) {
            val z = zone[w.chi]
            val p = testa(w)
            val umore = when {
                gara.primo == w.chi -> Umore.FELICE
                !w.inGara -> Umore.FUORI
                else -> Umore.CALMO
            }
            // Prima del via sono grandi, con la freccia: si vede da dove si parte e verso dove.
            val grande = max(min(1f, gara.attesa * 3), if (gara.primo == w.chi) 0.7f else 0f)
            con(p.x.punto(), p.y.punto()) {
                if (gara.inAttesa) con(0f, 0f, gradi = w.verso * 90f) { con(0f, -36f) { forma(PUNTA, Colori.INCHIOSTRO) } }
                pedina(z.giocatore, 0f, 0f, 27 + 23 * grande, gradi = z.gradi.toFloat(), umore = umore)
            }
        }
    }

    /** Dove si vede la testa: tra la casella di prima e quella in cui è appena arrivata. */
    private fun testa(w: Scie.Linea): Punto {
        val manca = if (w.inGara && !gara.giroFinito && w.angoli.last() != Punto(w.x.toFloat(), w.y.toFloat())) 1 - gara.passo.coerceIn(0f, 1f) else 0f
        return Punto(w.x - w.dx * manca, w.y - w.dy * manca)
    }

    private fun Tela.fasciaDi(z: Zona) {
        val g = z.giocatore
        val i = g.ordinal
        val w = gara.linee[i]
        val cx = z.larghezza / 2
        rettangolo(0f, 0f, z.larghezza + 1, fascia + 1, 0f, g.colore)
        val largo = min(cx - 12, 186f)
        for (destra in 0..1) {
            val x = if (destra == 0) cx - 4 - largo else cx + 4
            rettangolo(x, 9f, largo, 72f, 18f, if (premuti[i * 2 + destra] > 0) Colori.BIANCO else g.chiaro)
            con(x + largo / 2, 45f, fattore = 1.15f) {
                contorno(if (destra == 0) GOMITO_A_SINISTRA else GOMITO_A_DESTRA, 7f, Colori.INCHIOSTRO)
                forma(if (destra == 0) PUNTA_A_SINISTRA else PUNTA_A_DESTRA, Colori.INCHIOSTRO)
            }
        }
        val y = fascia - bordo - 22
        val umore = when {
            gara.primo == i -> Umore.FELICE
            !w.inGara -> Umore.FUORI
            else -> Umore.CALMO
        }
        pallini(cx - 56, y, gara.punti[i], Scie.TRAGUARDO, g.scritte)
        pedina(g, cx, y, 32f, chiara = true, umore = umore)
        val testo = when {
            gara.vincitore == i -> "Vince!"
            gara.primo == i -> "Primo!"
            !w.inGara -> "Fuori"
            gara.inAttesa -> "Pronti…"
            else -> return
        }
        scritta(testo, cx + 56, y, 17f, g.scritte)
    }

    private companion object {
        const val FESTA = 2f
        const val LUCE = 0.12f

        /** Quanto resta tra il campo e le strisce, o i lati dello schermo. */
        const val ORLO = 12f
        val PUNTA = Tracciato.da("M0-15L15 4H-15z")
        val GOMITO_A_DESTRA = Tracciato.da("M-13 17V3A12 12 0 0 1 -1 -9H5")
        val GOMITO_A_SINISTRA = Tracciato.da("M13 17V3A12 12 0 0 0 1 -9H-5")
        val PUNTA_A_DESTRA = Tracciato.da("M4-21L21-9L4 3z")
        val PUNTA_A_SINISTRA = Tracciato.da("M-4-21L-21-9L-4 3z")
    }
}
