package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*

class PartitaRacchette(tavolo: Tavolo) : Partita(tavolo, Gioco.RACCHETTE) {
    private val fascia get() = 136f
    private val gara = Racchette(giocatori, l, a - 2 * fascia, tavolo.caso)

    /** Chi muove ogni dito appoggiato: conta la zona in cui è sceso. */
    private val dita = mutableMapOf<Int, Int>()
    private val scia = ArrayDeque<Punto>()
    private var festa = 0f

    override val inMovimento get() = true

    override fun misurata() {
        super.misurata()
        gara.ridimensiona(l, a - 2 * fascia)
    }

    override fun avanza(secondi: Float) {
        if (gara.vincitrice != null) {
            festa += secondi
            if (festa > FESTA) finita(List(giocatori) { gara.punti[gara.squadra(it)].toFloat() })
            return
        }
        scia.addLast(Punto(gara.x, gara.y))
        if (scia.size > SCIA) scia.removeFirst()
        when (gara.avanza(secondi)) {
            Racchette.Evento.RIMBALZO -> tavolo.effetto(Effetto.TOCCO)
            Racchette.Evento.PUNTO -> {
                scia.clear()
                tavolo.effetto(if (gara.vincitrice != null) Effetto.VITTORIA else Effetto.PUNTO)
            }
            null -> Unit
        }
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        val chi = zone.indexOfFirst { it.contiene(x, y) }
        if (chi < 0) return
        dita[dito] = chi
        gara.trascina(chi, x)
    }

    override fun giaGiu(dito: Int, x: Float, y: Float) = giu(dito, x, y)

    override fun muovi(dito: Int, x: Float, y: Float) {
        dita[dito]?.let { gara.trascina(it, x) }
    }

    override fun su(dito: Int, x: Float, y: Float) {
        dita -= dito
    }

    override fun staccaDita() = dita.clear()

    override fun disegna(tela: Tela) = with(tela) {
        val alto = gara.a
        con(0f, fascia) {
            rettangolo(0f, 0f, l, alto / 2, 0f, Colori.BLU_CHIARO)
            rettangolo(0f, alto / 2, l, alto / 2, 0f, Colori.GIALLO_CHIARO)
            if (giocatori == 4) {
                linea(l / 2, 16f, l / 2, 86f, 4f, Colori.INCHIOSTRO, 12f)
                linea(l / 2, alto - 86, l / 2, alto - 16, 4f, Colori.INCHIOSTRO, 12f)
            }
            rettangolo(0f, alto / 2 - 3, l, 6f, 0f, Colori.INCHIOSTRO)
            anello(l / 2, alto / 2, 46f, 6f, Colori.INCHIOSTRO)
            // Ogni squadra legge il suo punteggio dritto, nello stesso posto della sua metà.
            for (squadra in 0..1) con(l / 2, alto / 2, if (squadra == 0) 180f else 0f) {
                scritta("${gara.punti[squadra]}", -l / 4, alto * 0.21f, 140f, if (squadra == 0) Colori.BLU else Colori.GIALLO_SCURO, Carattere.TITOLO)
            }
            gara.racchette.forEachIndexed { chi, x -> racchetta(Giocatore.entries[chi], x, gara.squadra(chi), alto) }
            pallina()
        }
        for (z in zone) fasciaDi(z)
        val vince = gara.vincitrice ?: return@with
        for (squadra in 0..1) con(l / 2, fascia + alto / 2, if (squadra == 0) 180f else 0f) {
            con(0f, alto * 0.21f) {
                rettangolo(-120f, -38f, 240f, 76f, 22f, Colori.INCHIOSTRO)
                val parola = if (squadra == vince) (if (giocatori == 4) "Vincete voi!" else "Vinci tu!") else "Peccato!"
                scritta(parola, 0f, 0f, 32f, Colori.BIANCO, Carattere.TITOLO)
            }
        }
    }

    private fun Tela.racchetta(g: Giocatore, x: Float, squadra: Int, alto: Float) {
        val sinistra = x - Racchette.LARGA / 2
        val y = if (squadra == 0) Racchette.BORDO else alto - Racchette.BORDO - Racchette.SPESSORE
        rettangolo(sinistra, y + 6, Racchette.LARGA, Racchette.SPESSORE, 13f, g.scuro)
        rettangolo(sinistra, y, Racchette.LARGA, Racchette.SPESSORE, 13f, g.colore)
    }

    private fun Tela.pallina() {
        if (gara.vincitrice != null) return
        scia.forEachIndexed { i, p ->
            if (i % 2 == 0) cerchio(p.x, p.y, 3f + 9f * i / SCIA, Colori.velato(Colori.INCHIOSTRO, 0.06f + 0.22f * i / SCIA))
        }
        cerchio(gara.x, gara.y, Racchette.RAGGIO, Colori.INCHIOSTRO)
        cerchio(gara.x - 6, gara.y - 6, 4.5f, Colori.BIANCO)
    }

    /** La fascia sotto la racchetta: ci si trascina il dito senza coprire la pallina. */
    private fun Tela.fasciaDi(z: Zona) {
        val g = z.giocatore
        inZona(z) {
            con(0f, z.altezza - fascia) {
                rettangolo(0f, 0f, z.larghezza + 1, fascia + 1, 0f, g.colore)
                val cx = z.larghezza / 2
                pedina(g, cx, 54f, 78f, chiara = true, umore = umore(g))
                for (lato in listOf(-1f, 1f)) con(cx + lato * 68, 54f, fattore = 1f) {
                    linea(lato * 6, 0f, -lato * 6, -13f, 6f, g.scritte)
                    linea(lato * 6, 0f, -lato * 6, 13f, 6f, g.scritte)
                }
                // In due la scritta di chi sta in alto finirebbe sotto la fotocamera: bastano le frecce.
                if (giocatori == 4 || misure.sopra == 0f) scritta("Trascina", cx, 114f, 17f, g.scritte)
            }
        }
    }

    private fun umore(g: Giocatore) = when (gara.vincitrice) {
        null -> Umore.CALMO
        gara.squadra(g.ordinal) -> Umore.FELICE
        else -> Umore.ZITTO
    }

    private companion object {
        const val FESTA = 2f
        const val SCIA = 14
    }
}
