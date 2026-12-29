package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt

class PartitaQuadratini(tavolo: Tavolo) : Partita(tavolo, Gioco.QUADRATINI) {
    private val gara = Quadratini(giocatori, primo = tavolo.caso.nextInt(giocatori))
    private var dito = -1

    /** La linea sotto il dito: si vede prima di alzarlo, così si può correggere. */
    private var scelta: Quadratini.Linea? = null
    private var annullo = false
    private var chiusi = 0
    private var festa = 0f

    override val inMovimento get() = gara.finita

    private val testata get() = misure.sopra + 150f
    private val colonne get() = if (giocatori > 4) 3 else 2
    private val file get() = (giocatori + colonne - 1) / colonne
    private val larga get() = min(l - 40, 460f)
    private val pulsanteY get() = a - misure.sotto - 84
    private val gettoniY get() = pulsanteY - 6 - REGOLA - file * 72

    /** La distanza tra due punti e il primo punto in alto a sinistra. */
    private val passo get() = min((l - 90) / gara.lato, (gettoniY - testata - 58) / gara.lato)
    private val x0 get() = (l - passo * gara.lato) / 2
    private val y0 get() = testata + (gettoniY - testata - passo * gara.lato) / 2

    override fun avanza(secondi: Float) {
        if (!gara.finita) return
        festa += secondi
        if (festa > FESTA) finita(List(giocatori) { gara.punti(it).toFloat() })
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        if (this.dito >= 0 || gara.finita) return
        this.dito = dito
        annullo = suAnnulla(x, y)
        scelta = if (annullo) null else vicina(x, y)
    }

    override fun muovi(dito: Int, x: Float, y: Float) {
        if (dito == this.dito && !annullo) scelta = vicina(x, y)
    }

    override fun su(dito: Int, x: Float, y: Float) {
        if (dito != this.dito) return
        val linea = scelta
        val annulla = annullo && suAnnulla(x, y)
        staccaDita()
        if (annulla) {
            chiusi = 0
            tavolo.effetto(if (gara.annulla()) Effetto.TOCCO else Effetto.ERRORE)
        } else if (linea != null) {
            chiusi = gara.traccia(linea) ?: return
            tavolo.effetto(if (gara.finita) Effetto.VITTORIA else if (chiusi > 0) Effetto.PUNTO else Effetto.TOCCO)
        }
    }

    override fun staccaDita() {
        dito = -1
        scelta = null
        annullo = false
    }

    private fun suAnnulla(x: Float, y: Float) = y >= pulsanteY && y <= pulsanteY + 60 && abs(x - l / 2) <= larga / 2

    /** La linea libera più vicina al dito, se è abbastanza vicina. */
    private fun vicina(x: Float, y: Float): Quadratini.Linea? {
        val cx = (x - x0) / passo
        val cy = (y - y0) / passo
        val orizzontale = Quadratini.Linea(true, cy.roundToInt(), floor(cx).toInt())
        val verticale = Quadratini.Linea(false, floor(cy).toInt(), cx.roundToInt())
        val distanze = listOf(orizzontale to abs(cy - cy.roundToInt()), verticale to abs(cx - cx.roundToInt()))
        return distanze.filter { (linea, lontana) -> lontana < 0.46f && gara.libera(linea) }.minByOrNull { it.second }?.first
    }

    override fun disegna(tela: Tela) = with(tela) {
        val g = Giocatore.entries[gara.turno]
        rettangolo(0f, 0f, l, a, 0f, Colori.BIANCO)
        rettangolo(0f, 0f, l, testata, 0f, g.colore)
        val x = (l - larga) / 2 + 4
        val alto = misure.sopra
        val titolo = if (gara.finita) listOf("Tutto", "chiuso!") else listOf("Tocca a", g.nome)
        titolo.forEachIndexed { i, riga ->
            testo(riga, x, alto + 56 + i * 40, 38f, g.scritte, Carattere.TITOLO, Allinea.SINISTRA)
        }
        val sotto = when {
            gara.finita -> "Contiamo i quadrati"
            chiusi == 1 -> "Quadrato chiuso, ancora tu"
            chiusi == 2 -> "Due in un colpo, ancora tu"
            else -> "Traccia una linea"
        }
        testo(sotto, x, alto + 126, 17f, g.scritte, Carattere.TESTO, Allinea.SINISTRA)
        val umore = if (chiusi > 0) Umore.FELICE else Umore.CALMO
        pedina(g, (l + larga) / 2 - 56, alto + 76, 100f, chiara = true, umore = umore, ombra = true)
        griglia(g)
        Giocatore.entries.take(giocatori).forEach { gettone(it, it == g && !gara.finita) }
        val y = pulsanteY
        scritta("Chi chiude un quadrato gioca ancora", l / 2, y - 8 - REGOLA / 2, 16f, Colori.GRIGIO, Carattere.TESTO)
        rettangolo(l / 2 - larga / 2, y, larga, 60f, 18f, if (annullo) Colori.BLU_CHIARO else Colori.BIANCO)
        bordo(l / 2 - larga / 2 + 1, y + 1, larga - 2, 58f, 17f, 2f, Colori.INCHIOSTRO)
        scritta("Annulla la mossa", l / 2, y + 30, 18f, Colori.INCHIOSTRO)
    }

    private fun Tela.griglia(g: Giocatore) {
        for (r in 0 until gara.lato) for (c in 0 until gara.lato) {
            val padrone = Giocatore.entries.getOrNull(gara.padrone(r, c)) ?: continue
            rettangolo(x0 + c * passo, y0 + r * passo, passo, passo, 0f, padrone.chiaro)
            pedina(padrone, x0 + (c + 0.5f) * passo, y0 + (r + 0.5f) * passo, passo * 0.7f)
        }
        for (linea in gara.linee) if (linea != gara.ultima) segmento(linea, 7f, Colori.INCHIOSTRO)
        gara.ultima?.let { segmento(it, 10f, Colori.ROSA_SCURO) }
        scelta?.let { segmento(it, 12f, g.scuro) }
        for (r in 0..gara.lato) for (c in 0..gara.lato) cerchio(x0 + c * passo, y0 + r * passo, 7f, Colori.INCHIOSTRO)
    }

    private fun Tela.segmento(linea: Quadratini.Linea, spessore: Float, colore: Int) {
        val x = x0 + linea.colonna * passo
        val y = y0 + linea.riga * passo
        if (linea.orizzontale) linea(x, y, x + passo, y, spessore, colore) else linea(x, y, x, y + passo, spessore, colore)
    }

    private fun Tela.gettone(g: Giocatore, tocca: Boolean) {
        val i = g.ordinal
        val w = (larga - (colonne - 1) * 10) / colonne
        val x = (l - larga) / 2 + i % colonne * (w + 10)
        val y = gettoniY + i / colonne * 72
        rettangolo(x, y, w, 62f, 18f, g.chiaro)
        if (tocca) bordo(x + 1.5f, y + 1.5f, w - 3, 59f, 17f, 3f, Colori.INCHIOSTRO)
        pedina(g, x + 31, y + 31, 40f)
        if (colonne == 2) testo(g.nome, x + 59, y + 37, 17f, Colori.INCHIOSTRO, Carattere.FORTE, Allinea.SINISTRA)
        testo("${gara.punti(i)}", x + w - 16, y + 42, 30f, Colori.INCHIOSTRO, Carattere.TITOLO, Allinea.DESTRA)
    }

    private companion object {
        const val FESTA = 2f

        /** Quanto spazio prende la riga con la regola, tra i punteggi e il pulsante. */
        const val REGOLA = 30f
    }
}
