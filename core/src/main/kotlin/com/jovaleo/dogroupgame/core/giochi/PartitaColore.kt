package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.min

class PartitaColore(tavolo: Tavolo) : PartitaDiCarte<Tinta, Tinta>(tavolo, Gioco.COLORE) {
    override val gara = ColoreGiusto(giocatori, tavolo.caso)

    override fun griglia(z: Zona) = quattro(z)

    /** Il fondo è scuro per tutti: sul colore di un giocatore si vedrebbe male proprio quella carta. */
    override fun Tela.sfondo(z: Zona) {
        rettangolo(0f, 0f, z.larghezza + 1, z.altezza + 1, 0f, z.giocatore.colore)
        rettangolo(8f, 8f, z.larghezza - 16, z.altezza - 16, 20f, Colori.INCHIOSTRO)
        val cx = z.larghezza / 2
        val parola = gara.domanda ?: return puntini(cx, 57f, Colori.BIANCO)
        val inchiostro = gara.giusta ?: return
        // A turno finito la parola dice la verità.
        val nome = if (gara.svelata) inchiostro.nome else parola.nome
        scritta(nome, cx, 57f, corpoCheSta(nome, z.larghezza - 44, 54f, Carattere.TITOLO), inchiostro.colore, Carattere.TITOLO)
    }

    override fun scritte(g: Giocatore) = Colori.BIANCO

    override fun Tela.carta(carta: Tinta, x: Float, y: Float, griglia: Griglia, stato: Stato, g: Giocatore) {
        val l = griglia.l
        val a = griglia.a
        rettangolo(x, y, l, a, 20f, if (stato == Stato.SPENTA) Colori.velato(carta.colore, 0.3f) else carta.colore)
        val cx = x + l / 2
        val cy = y + a / 2
        if (stato == Stato.PRESA) {
            bordo(x + 3, y + 3, l - 6, a - 6, 17f, 6f, Colori.BIANCO)
            cerchio(cx, cy, 21f, Colori.INCHIOSTRO)
            linea(cx - 9, cy + 1, cx - 3, cy + 7, 5f, Colori.BIANCO)
            linea(cx - 3, cy + 7, cx + 9, cy - 7, 5f, Colori.BIANCO)
        } else if (stato == Stato.SBAGLIATA) {
            val lungo = min(l, a) * 0.22f
            linea(cx - lungo, cy - lungo, cx + lungo, cy + lungo, 8f, Colori.INCHIOSTRO)
            linea(cx + lungo, cy - lungo, cx - lungo, cy + lungo, 8f, Colori.INCHIOSTRO)
        }
    }
}
