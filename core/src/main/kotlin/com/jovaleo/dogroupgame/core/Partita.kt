package com.jovaleo.dogroupgame.core

import kotlin.math.max
import kotlin.math.min

/** Una partita in corso. Quando finisce, consegna i risultati e il tavolo mostra la classifica. */
abstract class Partita(tavolo: Tavolo, val gioco: Gioco) : Schermata(tavolo) {
    protected val giocatori = tavolo.giocatori
    protected var zone: List<Zona> = zone(giocatori, l, a)
        private set

    /** Quanto stare lontani dai lati corti per la fotocamera: lo stesso di qua e di là, che il campo resti simmetrico. */
    protected val bordo get() = max(misure.sopra, misure.sotto)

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

/**
 * Una partita in cui si gioca uno per volta e il telefono passa di mano: in alto una fascia dice
 * di chi è il turno, e i pulsanti valgono quando il dito si alza dov'era sceso.
 */
abstract class PartitaATurno(tavolo: Tavolo, gioco: Gioco) : Partita(tavolo, gioco) {
    private val pulsantiera = Pulsantiera(tavolo)
    protected var pulsanti by pulsantiera::pulsanti

    /** La colonna al centro in cui sta tutto, anche sugli schermi più larghi di un telefono. */
    protected val larga get() = min(l - 40, 460f)
    protected val sinistra get() = (l - larga) / 2

    /** Dove finisce la fascia in alto. */
    protected val fineTestata get() = misure.sopra + 150f
    private val colonne get() = if (giocatori > 4) 3 else 2

    /** Quanto spazio prendono i gettoni di tutti, con quello che ci sta sotto. */
    protected val altiGettoni get() = (giocatori + colonne - 1) / colonne * 72f

    override fun giu(dito: Int, x: Float, y: Float) = pulsantiera.giu(dito, x, y)

    override fun su(dito: Int, x: Float, y: Float) = pulsantiera.su(dito, x, y)

    override fun staccaDita() = pulsantiera.lasciaStare()

    /** La fascia in alto, con il colore e la pedina di chi gioca. */
    protected fun Tela.testata(g: Giocatore, titolo: List<String>, sotto: String, umore: Umore = Umore.CALMO) {
        rettangolo(0f, 0f, l, fineTestata, 0f, g.colore)
        val x = sinistra + 4
        val alto = misure.sopra
        titolo.forEachIndexed { i, riga ->
            val corpo = corpoCheSta(riga, larga - 118, 38f, Carattere.TITOLO)
            testo(riga, x, alto + 56 + i * 40, corpo, g.scritte, Carattere.TITOLO, Allinea.SINISTRA)
        }
        testo(sotto, x, alto + 126, corpoCheSta(sotto, larga - 118, 17f, Carattere.TESTO), g.scritte, Carattere.TESTO, Allinea.SINISTRA)
        pedina(g, sinistra + larga - 56, alto + 76, 100f, chiara = true, umore = umore, ombra = true)
    }

    /**
     * Un gettone per giocatore, con quello che ha fatto finora. Quello di chi [tocca] ha il bordo.
     * Le scritte [lunghe], come un tempo, vanno sotto al nome.
     */
    protected fun Tela.gettoni(y: Float, tocca: Giocatore?, lunghe: Boolean = false, quanto: (Giocatore) -> String) {
        // Tutti i numeri sono grandi uguali: quanto basta perché ci stia il più lungo.
        fun spazio(g: Giocatore) = largoGettone - 14 - when {
            !conNome || lunghe -> accanto
            else -> accanto + larghezza(g.nome, 17f, Carattere.FORTE) + 4
        }
        val corpo = Giocatore.entries.take(giocatori).minOf { corpoCheSta(quanto(it), spazio(it), if (conNome && lunghe) 23f else 30f, Carattere.TITOLO) }
        gettoni(y, tocca, nomeSopra = lunghe) { g, x, alto ->
            if (conNome && lunghe) {
                testo(quanto(g), x, alto + 50, corpo, Colori.INCHIOSTRO, Carattere.TITOLO, Allinea.SINISTRA)
            } else {
                testo(quanto(g), x - accanto + largoGettone - 14, alto + 31 + corpo * 11 / 30, corpo, Colori.INCHIOSTRO, Carattere.TITOLO, Allinea.DESTRA)
            }
        }
    }

    /** I gettoni di tutti con un pallino per ogni punto che serve a vincere, pieno se è già preso. */
    protected fun Tela.gettoniConPallini(y: Float, tocca: Giocatore?, traguardo: Int, punti: (Giocatore) -> Int) =
        gettoni(y, tocca, nomeSopra = true) { g, x, alto ->
            val cx = if (conNome) x + 10 * traguardo - 3 else x + (largoGettone - accanto - 8) / 2
            pallini(cx, alto + if (conNome) 43 else 31, punti(g), traguardo, Colori.INCHIOSTRO, 20f)
        }

    private val conNome get() = colonne == 2
    private val largoGettone get() = (larga - (colonne - 1) * 10) / colonne

    /** Dove comincia quello che sta accanto alla pedina. */
    private val accanto get() = if (conNome) 59f else 48f

    private fun Tela.gettoni(y: Float, tocca: Giocatore?, nomeSopra: Boolean, dentro: Tela.(g: Giocatore, x: Float, alto: Float) -> Unit) {
        for (g in Giocatore.entries.take(giocatori)) {
            val x = sinistra + g.ordinal % colonne * (largoGettone + 10)
            val alto = y + g.ordinal / colonne * 72
            val lato = if (conNome) 40f else 34f
            rettangolo(x, alto, largoGettone, 62f, 18f, g.chiaro)
            if (g == tocca) bordo(x + 1.5f, alto + 1.5f, largoGettone - 3, 59f, 17f, 3f, Colori.INCHIOSTRO)
            pedina(g, x + 11 + lato / 2, alto + 31, lato)
            if (conNome) testo(g.nome, x + accanto, alto + if (nomeSopra) 26 else 37, if (nomeSopra) 15f else 17f, Colori.INCHIOSTRO, Carattere.FORTE, Allinea.SINISTRA)
            dentro(g, x + accanto, alto)
        }
    }
}
