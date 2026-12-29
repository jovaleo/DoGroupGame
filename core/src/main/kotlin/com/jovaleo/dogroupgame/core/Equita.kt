package com.jovaleo.dogroupgame.core

import kotlin.random.Random

/** Le regole perché nessuno parta avvantaggiato dal posto in cui siede. */
object Equita {
    /**
     * Di quanto girare un'immagine che guardano tutti.
     *
     * Fino a quattro giocatori si sta su due lati opposti: di traverso l'immagine è storta
     * allo stesso modo per tutti, a ogni turno, e il verso si sorteggia. In cinque o sei
     * c'è chi gioca dai lati lunghi e nessun angolo va bene per tutti: si sorteggia l'angolo,
     * così i vantaggi si compensano.
     */
    fun giro(giocatori: Int, caso: Random): Float =
        if (giocatori <= 4) (if (caso.nextBoolean()) 90f else 270f) else caso.nextInt(360).toFloat()

    /**
     * I punti di una partita: uno per ogni giocatore battuto.
     * Chi fa lo stesso risultato prende gli stessi punti.
     */
    fun punti(risultati: List<Float>): List<Int> = risultati.map { mio -> risultati.count { it < mio } }
}
