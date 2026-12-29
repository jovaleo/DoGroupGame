package com.jovaleo.dogroupgame.core

/** Una partita in corso. Quando finisce, consegna i risultati e il tavolo mostra la classifica. */
abstract class Partita(tavolo: Tavolo, val gioco: Gioco) : Schermata(tavolo) {
    protected val giocatori = tavolo.giocatori
    protected var zone: List<Zona> = zone(giocatori, l, a)
        private set

    override fun misurata() {
        zone = zone(giocatori, l, a)
    }

    /**
     * Un dito che stava sullo schermo già prima che si cominciasse. Lo ascoltano i giochi
     * dove si tiene premuto o si trascina: negli altri non è un tocco, e non conta.
     */
    open fun giaGiu(dito: Int, x: Float, y: Float) {}

    /** Un risultato per giocatore: più è alto, meglio è andata. */
    protected fun finita(risultati: List<Float>) = tavolo.finita(gioco, risultati)

    override fun indietro(): Boolean {
        // Con la pausa non si saprebbe quando si alzano.
        staccaDita()
        tavolo.pausa(this)
        return true
    }
}
