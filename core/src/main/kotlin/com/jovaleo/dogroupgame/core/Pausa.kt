package com.jovaleo.dogroupgame.core

/** La partita si ferma: si riprende da dov'era o si torna ai giochi. */
class Pausa(tavolo: Tavolo, private val partita: Partita) : Menu(tavolo) {
    private lateinit var riprendi: Pulsante
    private lateinit var esci: Pulsante

    init {
        misurata()
    }

    override fun misurata() {
        partita.misurata()
        val x = l / 2 - 130
        val y = a / 2
        riprendi = Pulsante(x, y - 30, 260f, 60f) { tavolo.riprendi(partita) }
        esci = Pulsante(x, y + 42, 260f, 60f) { tavolo.vai(Elenco(tavolo)) }
        pulsanti = listOf(riprendi, esci)
    }

    override fun disegna(tela: Tela) = with(tela) {
        partita.disegna(this)
        rettangolo(0f, 0f, l, a, 0f, Colori.VELO)
        rettangolo(l / 2 - 154, a / 2 - 118, 308f, 244f, 28f, Colori.BIANCO)
        scritta("Pausa", l / 2, a / 2 - 72, 40f, Colori.INCHIOSTRO, Carattere.TITOLO)
        bottone(riprendi, "Riprendi", Colori.BLU, Colori.BIANCO)
        bottone(esci, "Esci dal gioco", Colori.BIANCO, Colori.INCHIOSTRO, Colori.INCHIOSTRO)
    }

    override fun indietro(): Boolean {
        tavolo.riprendi(partita)
        return true
    }
}
