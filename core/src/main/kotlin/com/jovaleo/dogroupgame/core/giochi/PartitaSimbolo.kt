package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.min

class PartitaSimbolo(tavolo: Tavolo) : PartitaDiCarte<Float, Simbolo>(tavolo, Gioco.SIMBOLO) {
    override val gara = TrovaSimbolo(giocatori, tavolo.caso)

    override fun griglia(z: Zona) = if (z.larghezza > 300) Griglia(z, 6, 3, 98f, 110f, 100f) else Griglia(z, 6, 2, 88f, 110f, 80f)

    override fun Tela.sfondo(z: Zona) = rettangolo(0f, 0f, z.larghezza + 1, z.altezza + 1, 0f, z.giocatore.colore)

    override fun Tela.carta(carta: Simbolo, x: Float, y: Float, griglia: Griglia, stato: Stato, g: Giocatore) {
        val colore = cartoncino(x, y, griglia, stato, g)
        simbolo(carta, x + griglia.l / 2, y + griglia.a / 2, min(griglia.a * 0.64f, 54f), colore)
    }

    override fun disegna(tela: Tela) = with(tela) {
        super.disegna(this)
        cerchio(l / 2, a / 2, 82f, Colori.INCHIOSTRO)
        val preso = gara.preso
        cerchio(l / 2, a / 2, 72f, if (preso != null) Giocatore.entries[preso].chiaro else Colori.BIANCO)
        val mira = gara.giusta
        if (mira != null) simbolo(mira, l / 2, a / 2, 96f, Colori.INCHIOSTRO, gara.giro) else puntini(l / 2, a / 2, Colori.INCHIOSTRO)
    }
}
