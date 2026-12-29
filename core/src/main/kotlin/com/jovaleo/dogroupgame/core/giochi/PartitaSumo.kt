package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

class PartitaSumo(tavolo: Tavolo) : Partita(tavolo, Gioco.SUMO) {
    private val gara = Sumo(giocatori, tavolo.caso)

    override val inMovimento get() = true

    override fun avanza(secondi: Float) {
        when (gara.avanza(secondi)) {
            Sumo.Evento.VIA -> tavolo.effetto(Effetto.VIA)
            Sumo.Evento.URTO -> tavolo.effetto(Effetto.TOCCO)
            Sumo.Evento.CADUTA -> tavolo.effetto(Effetto.ERRORE)
            Sumo.Evento.GIRO -> tavolo.effetto(if (gara.vincitore != null) Effetto.VITTORIA else Effetto.PUNTO)
            null -> Unit
        }
        if (gara.finita) finita(gara.punti.map { it.toFloat() })
    }

    /** Vale tutta la zona: per lanciarsi non serve guardare il pulsante. */
    override fun giu(dito: Int, x: Float, y: Float) {
        val chi = zone.indexOfFirst { it.contiene(x, y) }
        if (chi >= 0 && gara.lancia(chi)) tavolo.effetto(Effetto.TOCCO)
    }

    /** Il raggio dei pulsanti: più grande dove la fotocamera ne copre un pezzo. */
    private val pulsante get() = 164f + bordo / 2

    /** Chi ha tutto un lato per sé ha il pulsante al centro, gli altri nell'angolo. */
    private fun solo(z: Zona) = z.larghezza > l * 0.9f

    /** Quanto ingrandire la pedana perché stia tra i pulsanti. */
    private val grande: Float
        get() {
            val dalPulsante = if (zone.any { solo(it) }) a / 2 else hypot(l / 2, a / 2)
            return minOf((l / 2 - 11) / Sumo.RAGGIO, (a / 2 - bordo - 8) / (Sumo.RAGGIO + 14), (dalPulsante - pulsante - 24) / Sumo.RAGGIO)
        }

    override fun disegna(tela: Tela) = with(tela) {
        rettangolo(0f, 0f, l, a, 0f, Colori.ROSA)
        for (z in zone) inZona(z) { angolo(z) }
        con(l / 2, a / 2, fattore = grande) {
            cerchio(0f, 14f, gara.raggio, Colori.ROSA_SCURO)
            cerchio(0f, 0f, gara.raggio, Colori.GIALLO_CHIARO)
            anello(0f, 0f, gara.raggio - 20, 10f, Colori.ARANCIO)
            for (w in gara.lottatori) if (!w.inPiedi) caduto(w)
            for (w in gara.lottatori) if (w.inPiedi) freccia(w)
            for (w in gara.lottatori) if (w.inPiedi) {
                val umore = if (gara.primo == w.chi) Umore.FELICE else Umore.CALMO
                lottatore(w, w.x, w.y, 96f, diritta(w), umore)
            }
        }
    }

    /** Ognuno vede dritto il suo, che ondeggia mentre la freccia gira. */
    private fun diritta(w: Sumo.Lottatore) = zone[w.chi].gradi + 9 * sin(w.gradi * PI.toFloat() / 180)

    /** L'ombra cade dalla stessa parte per tutti, anche se le pedine sono girate. */
    private fun Tela.lottatore(w: Sumo.Lottatore, x: Float, y: Float, lato: Float, gradi: Float, umore: Umore) {
        val g = Giocatore.entries[w.chi]
        con(x + 5, y + 7, gradi, lato / 100) { con(-50f, -50f) { forma(g.forma, g.scuro) } }
        pedina(g, x, y, lato, gradi = gradi, umore = umore)
    }

    private fun Tela.freccia(w: Sumo.Lottatore) {
        if (!w.pronto || gara.primo != null) return
        con(w.x, w.y, w.gradi) { con(56f) { forma(FRECCIA, Colori.INCHIOSTRO); contorno(FRECCIA, 5f, Colori.INCHIOSTRO) } }
    }

    /** Chi è caduto scivola accanto alla pedana, con i puntini da dove è uscito. */
    private fun Tela.caduto(w: Sumo.Lottatore) {
        val passato = min(1f, (w.caduto ?: 0f) * 2.5f)
        val piano = 1 - (1 - passato) * (1 - passato)
        val (fx, fy) = accanto(w)
        val x = w.x + (fx - w.x) * piano
        val y = w.y + (fy - w.y) * piano
        linea(w.x, w.y, x, y, 7f, Colori.INCHIOSTRO, 14f)
        lottatore(w, x, y, 96f - 26 * piano, zone[w.chi].gradi + 24 * piano, Umore.FUORI)
    }

    /** Il punto più vicino a dov'è uscito che non è fuori dallo schermo né sopra un pulsante. */
    private fun accanto(w: Sumo.Lottatore): Punto {
        val lontano = Sumo.RAGGIO + 34
        val mezzaL = l / 2 / grande
        val mezzaA = a / 2 / grande
        var c = min(abs(w.x) / hypot(w.x, w.y), (mezzaL - 36) / lontano)
        var s = sqrt(1 - c * c)
        var massimo = (mezzaA - 36) / lontano
        if (zone.any { solo(it) && (it.gradi == 0) == (w.y > 0) }) {
            val libero = pulsante / grande + 38
            massimo = min(massimo, (lontano * lontano + mezzaA * mezzaA - libero * libero) / (2 * lontano * mezzaA))
        }
        if (s > massimo) {
            s = massimo
            c = sqrt(1 - s * s)
        }
        return Punto(if (w.x < 0) -c * lontano else c * lontano, if (w.y < 0) -s * lontano else s * lontano)
    }

    /** Il pulsante di ognuno: un quarto di cerchio nell'angolo, o una cupola per chi ha tutto il lato. */
    private fun Tela.angolo(z: Zona) {
        val g = z.giocatore
        val w = gara.lottatori[g.ordinal]
        val solo = solo(z)
        // Da che lato è l'angolo dello schermo, per chi guarda da qui.
        val sinistra = (z.x == 0f) == (z.gradi == 0)
        val x0 = if (solo) z.larghezza / 2 else if (sinistra) 0f else z.larghezza
        val dentro = if (solo) 0f else if (sinistra) 1f else -1f
        cerchio(x0, z.altezza, pulsante, g.colore)
        val cx = x0 + dentro * 66
        val sotto = z.altezza - bordo
        val umore = when {
            !w.inPiedi -> Umore.FUORI
            gara.primo == w.chi -> Umore.FELICE
            else -> Umore.CALMO
        }
        pedina(g, cx, sotto - 80, 60f, chiara = true, umore = umore)
        val parola = when {
            gara.vincitore == w.chi -> "Vince!"
            gara.primo == w.chi -> "Primo!"
            !w.inPiedi -> "Fuori"
            gara.inAttesa -> "Pronti"
            else -> "Lancia"
        }
        scritta(parola, cx, sotto - 33, 18f, g.scritte)
        for (i in 0 until Sumo.TRAGUARDO) {
            // Da sinistra a destra, per chi guarda da qui. Più in basso dove la fotocamera spinge in su la pedina.
            val gradi = if (solo) 90 - (i - 1) * 11f else 45 - bordo / 2 - dentro * (i - 1) * 11f
            val r = gradi * PI.toFloat() / 180
            val x = x0 + (if (solo) cos(r) else dentro * cos(r)) * (pulsante - 20)
            val y = z.altezza - sin(r) * (pulsante - 20)
            if (i < gara.punti[g.ordinal]) cerchio(x, y, 8.5f, g.scritte) else anello(x, y, 7.5f, 2.5f, g.scritte)
        }
    }

    private companion object {
        val FRECCIA = Tracciato.da("M0-3H14V-11L34 0 14 11V3H0z")
    }
}
