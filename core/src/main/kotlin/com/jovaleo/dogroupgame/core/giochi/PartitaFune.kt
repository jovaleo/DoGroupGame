package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.max
import kotlin.math.min

class PartitaFune(tavolo: Tavolo) : Partita(tavolo, Gioco.FUNE) {
    private val gara = Fune(giocatori)

    /** Dove si vede il fiocco: segue quello vero senza scatti. */
    private var visto = 0f

    /** Lo strattone di ognuno, che passa subito, e da che parte si piega. */
    private val strattoni = FloatArray(giocatori)
    private val lati = FloatArray(giocatori) { 1f }
    private var festa = 0f

    override val inMovimento get() = true

    override fun avanza(secondi: Float) {
        when (gara.avanza(secondi)) {
            Fune.Evento.VIA -> tavolo.effetto(Effetto.VIA)
            Fune.Evento.GIRO -> tavolo.effetto(if (gara.vincitrice != null) Effetto.VITTORIA else Effetto.PUNTO)
            null -> Unit
        }
        // Finito il giro, la fune scappa dalla parte di chi ha vinto.
        val verso = gara.vinto?.let { if (it == 0) -1f else 1f } ?: gara.posto
        visto += (verso - visto) * min(1f, secondi * 12)
        for (i in strattoni.indices) strattoni[i] = max(0f, strattoni[i] - secondi * 7)
        if (gara.vincitrice == null) return
        festa += secondi
        if (festa > FESTA) finita(List(giocatori) { gara.punti[gara.squadra(it)].toFloat() })
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        val chi = zone.indexOfFirst { it.contiene(x, y) }
        if (chi < 0 || !gara.tira(chi)) return
        strattoni[chi] = 1f
        lati[chi] = -lati[chi]
    }

    /** Quanto si sposta il fiocco: la fune, tirata fino in fondo, non deve coprire le scritte. */
    private val viaggio get() = min(116f, (a / 2 - bordo - 70 - CODA - PEDINA - RIPA - 8) / 2)

    override fun disegna(tela: Tela) = with(tela) {
        for (z in zone) inZona(z) {
            rettangolo(0f, 0f, z.larghezza + 1, z.altezza + 1, 0f, z.giocatore.colore)
            scritte(z)
        }
        con(l / 2, a / 2) {
            campo()
            val y = visto * viaggio
            val mano = viaggio + RIPA + PEDINA / 2 + 8
            val capo = mano + PEDINA / 2 + CODA
            linea(0f, y - capo, 0f, y + capo, 9f, Colori.INCHIOSTRO)
            for (z in zone) tiratore(z.giocatore, y, mano)
            con(0f, y) {
                forma(FIOCCO, Colori.INCHIOSTRO)
                contorno(FIOCCO, 9f, Colori.INCHIOSTRO)
                forma(FIOCCO, Colori.BIANCO)
                cerchio(0f, 0f, 11f, Colori.INCHIOSTRO)
            }
        }
    }

    /** Il campo in mezzo, con le due linee da passare, dei colori di chi le deve raggiungere. */
    private fun Tela.campo() {
        val alto = viaggio + RIPA
        rettangolo(-l / 2, -alto, l, alto * 2, 0f, Colori.ROSA)
        for (squadra in 0..1) {
            val y = gara.linea * viaggio * if (squadra == 0) -1 else 1
            val sue = zone.filter { gara.squadra(it.giocatore.ordinal) == squadra }
            for (z in sue) rettangolo(z.x - l / 2, y - 4, z.l, 8f, 0f, z.giocatore.scuro)
        }
        var x = -l / 2 + 12
        while (x < l / 2) {
            rettangolo(x, -2.5f, 16f, 5f, 2.5f, Colori.BIANCO)
            x += 32
        }
    }

    private fun Tela.tiratore(g: Giocatore, y: Float, mano: Float) {
        val i = g.ordinal
        val verso = if (gara.squadra(i) == 0) -1 else 1
        // In quattro si tira in due, uno per parte della fune.
        val x = if (giocatori == 2) 0f else if (i % 2 == 0) -PEDINA / 2 - 3 else PEDINA / 2 + 3
        val umore = when (gara.vinto) {
            null -> if (gara.inAttesa) Umore.CALMO else Umore.STUPITO
            gara.squadra(i) -> Umore.FELICE
            else -> Umore.FUORI
        }
        val gradi = (if (verso < 0) 180f else 0f) + lati[i] * 11 * strattoni[i]
        pedina(g, x, y + verso * (mano + 9 * strattoni[i]), PEDINA, chiara = true, gradi = gradi, umore = umore)
    }

    private fun Tela.scritte(z: Zona) {
        val g = z.giocatore
        val squadra = gara.squadra(g.ordinal)
        val cx = z.larghezza / 2
        val y = z.altezza - bordo - 26
        val vinti = gara.vincitrice
        val testo = when {
            vinti == squadra -> if (giocatori == 4) "Vincete voi!" else "Vinci tu!"
            vinti != null -> "Peccato!"
            gara.vinto == squadra -> "Giro vinto!"
            gara.vinto != null -> "Giro perso"
            gara.inAttesa -> "Pronti…"
            else -> "Tira! Tira!"
        }
        scritta(testo, cx, y, 21f, g.scritte)
        pallini(cx, y - 27, gara.punti[squadra], Fune.TRAGUARDO, g.scritte)
    }

    private companion object {
        const val FESTA = 2f
        const val PEDINA = 78f

        /** Quanta fune avanza dietro le pedine. */
        const val CODA = 12f

        /** Quanto campo c'è oltre le linee. */
        const val RIPA = 30f
        val FIOCCO = Tracciato.da("M0 0L-30-15V15zM0 0L30-15V15z")
    }
}
