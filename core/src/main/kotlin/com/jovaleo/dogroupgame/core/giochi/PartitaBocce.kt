package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.min

class PartitaBocce(tavolo: Tavolo) : PartitaATurno(tavolo, Gioco.BOCCE) {
    private val gara = Bocce(giocatori, List(giocatori) { it }.shuffled(tavolo.caso), tavolo.caso)
    private var dito = -1

    /** Dove è passato il dito da poco, e quando: serve a sapere quanto era svelto. */
    private val traccia = ArrayDeque<Pair<Double, Punto>>()

    /** Da che punto della linea parte la prossima boccia. */
    private var partenza = Bocce.LARGO / 2
    private var piano = false
    private var festa = 0f

    override val inMovimento get() = gara.inMoto || gara.finita || dito >= 0

    private val gettoniY get() = a - misure.sotto - 16 - altiGettoni
    private val regolaY get() = gettoniY - 20
    private val alta get() = regolaY - 18 - fineTestata - 12

    /** Quanto è ingrandito il campo, e dove comincia. */
    private val k get() = min((l - 24) / Bocce.LARGO, alta / Bocce.LUNGO)
    private val x0 get() = (l - Bocce.LARGO * k) / 2
    private val y0 get() = fineTestata + 12 + (alta - Bocce.LUNGO * k) / 2

    override fun avanza(secondi: Float) {
        when (gara.avanza(secondi)) {
            Bocce.Evento.URTO -> tavolo.effetto(Effetto.TOCCO)
            Bocce.Evento.FERME -> {
                partenza = Bocce.LARGO / 2
                tavolo.effetto(if (gara.finita) Effetto.VITTORIA else Effetto.PUNTO)
            }
            null -> Unit
        }
        if (!gara.finita) return
        festa += secondi
        if (festa > FESTA) finita(gara.risultati)
    }

    /** Il dito prende la boccia da qualunque punto della parte bassa, e la sposta lungo la linea. */
    override fun giu(dito: Int, x: Float, y: Float) {
        if (this.dito >= 0 || gara.inMoto || gara.finita || y < y0 + (Bocce.LINEA - PRESA) * k) return
        this.dito = dito
        piano = false
        traccia.clear()
        segui(x, y)
    }

    override fun muovi(dito: Int, x: Float, y: Float) {
        if (dito == this.dito) segui(x, y)
    }

    private fun segui(x: Float, y: Float) {
        traccia.addLast(tavolo.orologio to Punto((x - x0) / k, (y - y0) / k))
        while (traccia.size > 2 && traccia.first().first < tavolo.orologio - FINESTRA) traccia.removeFirst()
        // La boccia segue il dito solo finché resta vicino alla linea: oltre, è già un lancio.
        val p = traccia.last().second
        if (p.y > Bocce.LINEA - Bocce.BOCCIA * 2) partenza = p.x.coerceIn(Bocce.BOCCIA, Bocce.LARGO - Bocce.BOCCIA)
    }

    override fun su(dito: Int, x: Float, y: Float) {
        if (dito != this.dito) return
        segui(x, y)
        val (quando, da) = traccia.first()
        val (adesso, a) = traccia.last()
        staccaDita()
        val secondi = (adesso - quando).toFloat().coerceAtLeast(0.01f)
        if (gara.lancia(partenza, (a.x - da.x) / secondi, (a.y - da.y) / secondi)) tavolo.effetto(Effetto.VIA) else piano = true
    }

    override fun staccaDita() {
        dito = -1
        traccia.clear()
    }

    override fun disegna(tela: Tela) = with(tela) {
        rettangolo(0f, 0f, l, a, 0f, Colori.BIANCO)
        val chi = gara.turno?.let { Giocatore.entries[it] }
        when {
            gara.finita -> {
                val primo = Giocatore.entries[gara.risultati.indices.maxBy { gara.risultati[it] }]
                testata(primo, listOf("Bocce", "finite!"), "Vediamo chi è più vicino", Umore.FELICE)
            }
            gara.inMoto -> testata(Giocatore.entries[gara.tirate.last().chi!!], listOf("Rotola,", "rotola…"), "Aspettate che si fermi", Umore.STUPITO)
            chi != null -> {
                val quale = gara.aTesta - gara.restano(chi.ordinal) + 1
                testata(chi, listOf("Tocca a", chi.nome), if (piano) "Più forte!" else "Boccia $quale di ${gara.aTesta}: lanciala in su")
            }
        }
        con(x0, y0, fattore = k) { campo(chi) }
        scritta("Tira sempre chi è più lontano", l / 2, regolaY, 16f, Colori.GRIGIO, Carattere.TESTO)
        gettoni(gettoniY, if (gara.inMoto) null else chi, lunghe = true) { g -> gara.migliore(g.ordinal)?.let { "${gara.distanza(it)} cm" } ?: "–" }
    }

    private fun Tela.campo(chi: Giocatore?) {
        rettangolo(-6f, -6f, Bocce.LARGO + 12, Bocce.LUNGO + 12, 20f, Colori.SABBIA_SCURA)
        rettangolo(0f, 0f, Bocce.LARGO, Bocce.LUNGO, 14f, Colori.SABBIA)
        linea(16f, Bocce.LINEA, Bocce.LARGO - 16, Bocce.LINEA, 4f, Colori.SABBIA_SCURA, 12f)
        // A ognuno una riga dalla sua boccia più vicina al pallino.
        if (!gara.inMoto) for (i in 0 until giocatori) gara.migliore(i)?.let { b ->
            linea(b.x, b.y, gara.pallino.x, gara.pallino.y, 3f, Colori.velato(Giocatore.entries[i].scuro, 0.7f), 8f)
        }
        for (b in gara.tirate) boccia(Giocatore.entries[b.chi!!], b.x, b.y)
        val p = gara.pallino
        cerchio(p.x + 2, p.y + 4, p.raggio, Colori.SABBIA_SCURA)
        cerchio(p.x, p.y, p.raggio, Colori.BIANCO)
        anello(p.x, p.y, p.raggio, 2f, Colori.INCHIOSTRO)
        if (chi == null || gara.inMoto) return
        val y = Bocce.LINEA
        if (dito < 0) anello(partenza, y, Bocce.BOCCIA + 9, 3f, Colori.INCHIOSTRO, 7f)
        boccia(chi, partenza, y)
        if (dito < 0) con(partenza, y - 46) { contorno(FRECCIA, 5f, Colori.INCHIOSTRO) }
    }

    /** Ogni boccia ha il colore e la forma di chi l'ha tirata. */
    private fun Tela.boccia(g: Giocatore, x: Float, y: Float) {
        val r = Bocce.BOCCIA
        cerchio(x + 3, y + 5, r, Colori.SABBIA_SCURA)
        cerchio(x, y, r, g.colore)
        con(x, y, fattore = r * 1.15f / 100) { con(-50f, -50f) { forma(g.forma, g.chiaro) } }
    }

    private companion object {
        const val FESTA = 2.6f

        /** Quanto sopra alla linea si può prendere la boccia. */
        const val PRESA = 60f

        /** Quanti secondi prima di alzare il dito contano per la velocità. */
        const val FINESTRA = 0.08
        val FRECCIA = Tracciato.da("M0 14V-10M-9-2L0-11 9-2")
    }
}
