package com.jovaleo.dogroupgame.core

import kotlin.random.Random

/**
 * Il telefono sul tavolo: sa quanti giocano, che schermata si vede e i punti della serata.
 * L'app gli passa le dita e il tempo, e gli chiede di disegnarsi.
 */
class Tavolo(
    val caso: Random = Random.Default,
    val versione: String = "",
    val effetto: (Effetto) -> Unit = {},
) {
    var misure = Misure(390f, 844f)
        private set
    var giocatori = 4
        private set

    /** I punti di ognuno in tutte le partite fatte da quando si è scelto in quanti si gioca. */
    var punti: List<Int> = List(giocatori) { 0 }
        private set
    var partite = 0
        private set

    var schermata: Schermata = Inizio(this)
        private set

    /** La versione nuova dell'app, quando ce n'è una pronta da installare. */
    var aggiornamento: Aggiornamento? = null

    /** Dove sono adesso le dita sullo schermo. */
    private val dita = mutableMapOf<Int, Punto>()

    /** Le domande e le parole uscite finora. */
    private val uscite = mutableSetOf<Any>()

    val inMovimento get() = schermata.inMovimento

    fun misura(nuove: Misure) {
        if (nuove == misure) return
        misure = nuove
        schermata.misurata()
    }

    fun disegna(tela: Tela) = schermata.disegna(tela)

    /** Quanti secondi sono passati mentre qualcosa si muoveva, tutti quanti: per i giochi che misurano il tempo. */
    var orologio = 0.0
        private set

    /** Fin dove è già andata avanti la schermata. */
    private var visto = 0.0

    /**
     * Un telefono lento salta qualche immagine: quello che si muove non deve saltare con lui. I secondi
     * possono anche essere meno di zero, perché un tocco può arrivare dopo un'immagine più recente di
     * lui: l'orologio torna a quando il dito ha toccato, e quello che si muove aspetta. Se non è passato
     * niente non si muove niente, e due dita nello stesso istante restano insieme.
     */
    fun avanza(secondi: Float) {
        orologio += secondi
        if (orologio <= visto) return
        schermata.avanza((orologio - visto).toFloat().coerceAtMost(0.05f))
        visto = orologio
    }

    fun giu(dito: Int, x: Float, y: Float) {
        dita[dito] = Punto(x, y)
        schermata.giu(dito, x, y)
    }

    fun muovi(dito: Int, x: Float, y: Float) {
        dita[dito] = Punto(x, y)
        schermata.muovi(dito, x, y)
    }

    fun su(dito: Int, x: Float, y: Float) {
        dita -= dito
        schermata.su(dito, x, y)
    }

    fun staccaDita() {
        dita.clear()
        schermata.staccaDita()
    }

    fun indietro() = schermata.indietro()

    /** L'app non è più in vista: una partita in corso aspetta in pausa. */
    fun sospendi() {
        staccaDita()
        if (schermata is Partita) schermata.indietro()
    }

    fun scegliGiocatori(quanti: Int) {
        if (quanti == giocatori) return
        giocatori = quanti
        punti = List(quanti) { 0 }
        partite = 0
    }

    fun vai(nuova: Schermata) {
        schermata = nuova
    }

    /** Con lo schermo diviso prima ognuno prende posto; a turno si comincia subito. */
    fun prepara(gioco: Gioco) =
        if (gioco.modo == Modo.SCHERMO_DIVISO) vai(Posti(this, gioco)) else comincia(gioco)

    fun comincia(gioco: Gioco) = riprendi(gioco.crea(this))

    /** Chi ha già il dito sullo schermo, per esempio perché ha appena preso posto, non deve staccarlo. */
    fun riprendi(partita: Partita) {
        vai(partita)
        for ((dito, dove) in dita) partita.giaGiu(dito, dove.x, dove.y)
    }

    fun pausa(partita: Partita) = vai(Pausa(this, partita))

    /** Una a caso, tra quelle che non sono ancora uscite: per tutta la serata non se ne ripete nessuna finché ce ne sono. */
    fun <T : Any> pesca(mazzo: List<T>): T {
        if (uscite.containsAll(mazzo)) uscite.removeAll(mazzo.toSet())
        return mazzo.filter { it !in uscite }.random(caso).also { uscite.add(it) }
    }

    fun finita(gioco: Gioco, risultati: List<Float>) {
        val guadagnati = Equita.punti(risultati)
        punti = punti.zip(guadagnati) { prima, ora -> prima + ora }
        partite++
        val migliore = risultati.max()
        vai(Classifica(this, gioco, Giocatore.entries.take(giocatori).filterIndexed { i, _ -> risultati[i] == migliore }))
    }
}
