package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.min

class PartitaStella(tavolo: Tavolo) : Partita(tavolo, Gioco.STELLA) {
    private val gara = Stella(giocatori, tavolo.caso)

    /** Per ogni giocatore, le dita che tiene premute nella sua zona. */
    private val dita = List(giocatori) { mutableSetOf<Int>() }
    private var grande = 0f
    private var festa = 0f

    override val inMovimento get() = true

    override fun avanza(secondi: Float) {
        val verso = if (gara.iniziata && !gara.via) 1f else 0f
        grande += (verso - grande) * min(1f, secondi * 22)
        if (gara.finita) {
            festa += secondi
            if (festa > FESTA) finita(gara.strada.toList())
            return
        }
        val prima = gara.via
        val tornati = gara.avanza(secondi)
        if (gara.via != prima) tavolo.effetto(if (gara.via) Effetto.VIA else Effetto.FERMI)
        if (tornati.isNotEmpty()) tavolo.effetto(Effetto.ERRORE)
        if (gara.finita) tavolo.effetto(Effetto.VITTORIA)
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        val chi = zone.indexOfFirst { it.contiene(x, y) }
        if (chi < 0) return
        dita[chi] += dito
        gara.premi(chi)
    }

    override fun giaGiu(dito: Int, x: Float, y: Float) = giu(dito, x, y)

    override fun su(dito: Int, x: Float, y: Float) = dita.forEachIndexed { chi, sue ->
        if (sue.remove(dito) && sue.isEmpty()) gara.lascia(chi)
    }

    override fun staccaDita() = dita.forEachIndexed { chi, sue ->
        sue.clear()
        gara.lascia(chi)
    }

    override fun disegna(tela: Tela) = with(tela) {
        for (z in zone) inZona(z) { corsia(z) }
        centro()
    }

    private fun Tela.corsia(z: Zona) {
        val g = z.giocatore
        val chi = g.ordinal
        val w = z.larghezza
        val h = z.altezza
        val cx = w / 2
        val fermi = gara.iniziata && !gara.via && !gara.finita
        val vince = gara.finita && gara.strada[chi] >= 1f
        rettangolo(0f, 0f, w + 1, h + 1, 0f, g.colore)
        // Nelle zone larghe la pista arriva dritta sulla stella, che la copre di più.
        val arrivo = if (w > 300) 158f else 104f
        val partenza = h - 138
        linea(cx, arrivo - 40, cx, partenza, 30f, g.scuro)
        for (i in 0..4) cerchio(cx, partenza + (arrivo - partenza) * i / 4, 6f, g.chiaro)
        if (fermi) rettangolo(0f, 0f, w + 1, h + 1, 0f, Colori.velato(Colori.INCHIOSTRO, 0.22f))
        val umore = when {
            vince -> Umore.FELICE
            gara.tornato[chi] -> Umore.STUPITO
            fermi -> Umore.ZITTO
            else -> Umore.CALMO
        }
        val y = partenza + (arrivo - partenza) * gara.strada[chi]
        if (gara.premuto[chi] && gara.via) cerchio(cx, y, 56f, Colori.velato(g.chiaro, 0.4f))
        if (gara.tornato[chi]) ritorno(g, cx, partenza + (arrivo - partenza) * gara.daDove[chi], partenza)
        pedina(g, cx, y, 92f, chiara = true, umore = umore)
        val righe = when {
            vince -> listOf("Primo!")
            gara.finita -> listOf("Finito")
            !gara.iniziata -> listOf("Pronti…")
            gara.via && gara.premuto[chi] -> listOf("Vai!")
            gara.via -> listOf("Tieni premuto")
            gara.tornato[chi] -> listOf("Ti sei mosso:", "riparti da qui")
            gara.premuto[chi] && gara.strada[chi] > 0 -> listOf("Stacca il dito!")
            else -> listOf("Fermo")
        }
        righe(righe, cx, h - 48, 20f, 25f, g.scritte, Carattere.FORTE)
    }

    /** Dov'era chi si è mosso con la stella, a puntini, e la freccia che lo riporta alla partenza. */
    private fun Tela.ritorno(g: Giocatore, cx: Float, prima: Float, partenza: Float) {
        if (partenza - prima < 45) return
        con(cx, prima, fattore = 0.8f) { con(-50f, -50f) { contorno(g.forma, 5f, g.scritte, 11f) } }
        if (partenza - prima < 80) return
        val da = prima + 6
        val fine = partenza - 18
        val freccia = Tracciato(
            listOf(
                Passo.Muovi(cx + 63, da),
                Passo.Curva(cx + 81, da + (fine - da) * 0.36f, cx + 77, da + (fine - da) * 0.75f, cx + 53, fine),
                Passo.Muovi(cx + 67, fine - 20),
                Passo.Linea(cx + 52, fine + 2),
                Passo.Linea(cx + 79, fine + 4),
            ),
        )
        contorno(freccia, 6f, g.scritte)
    }

    /** Il segnale per tutti: cambia grandezza, colore e parola, e si legge da due lati. */
    private fun Tela.centro() {
        val raggio = 66f + 36f * grande
        val fermi = grande > 0.5f
        con(l / 2, a / 2) {
            stella(0f, 4f, raggio, Colori.INCHIOSTRO, orlo = 42f)
            stella(0f, 4f, raggio, if (fermi) Colori.BIANCO else Colori.VERDE_CHIARO)
            val parola = when {
                gara.finita -> "Fine!"
                !gara.iniziata -> "Pronti"
                fermi -> "Stella!"
                else -> "Via!"
            }
            val corpo = if (fermi) 33f else if (parola == "Via!") 27f else 21f
            val scosta = corpo * 0.6f
            scritta(parola, 0f, scosta, corpo, Colori.INCHIOSTRO, Carattere.TITOLO)
            con(gradi = 180f) { scritta(parola, 0f, scosta, corpo, Colori.INCHIOSTRO, Carattere.TITOLO) }
        }
    }

    private companion object {
        const val FESTA = 1.8f
    }
}
