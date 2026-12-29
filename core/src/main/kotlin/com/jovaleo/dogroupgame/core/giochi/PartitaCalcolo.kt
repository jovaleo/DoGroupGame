package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.min

class PartitaCalcolo(tavolo: Tavolo) : PartitaDiCarte<String, Int>(tavolo, Gioco.CALCOLO) {
    override val gara = CalcoloLampo(giocatori, tavolo.caso)

    override fun griglia(z: Zona) = quattro(z)

    /** Il conto è ripetuto in ogni zona, perché ognuno lo legga dritto. Alla fine c'è anche il risultato. */
    override fun Tela.sfondo(z: Zona) {
        rettangolo(0f, 0f, z.larghezza + 1, z.altezza + 1, 0f, z.giocatore.colore)
        val larga = min(z.larghezza - 28, 309f)
        val cx = z.larghezza / 2
        rettangolo(cx - larga / 2, 14f, larga, 86f, 20f, Colori.INCHIOSTRO)
        val domanda = gara.domanda ?: return puntini(cx, 57f, Colori.BIANCO)
        val conto = if (gara.svelata) "$domanda = ${gara.giusta}" else domanda
        scritta(conto, cx, 57f, corpoCheSta(conto, larga - 24, 46f, Carattere.TITOLO), Colori.BIANCO, Carattere.TITOLO)
    }

    override fun Tela.carta(carta: Int, x: Float, y: Float, griglia: Griglia, stato: Stato, g: Giocatore) {
        val colore = cartoncino(x, y, griglia, stato, g)
        scritta("$carta", x + griglia.l / 2, y + griglia.a / 2, 38f, colore, Carattere.TITOLO)
    }
}
