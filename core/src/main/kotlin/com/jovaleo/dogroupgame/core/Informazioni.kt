package com.jovaleo.dogroupgame.core

import kotlin.math.min

/** Che cos'è l'app, con che licenza e di chi sono i caratteri. */
class Informazioni(tavolo: Tavolo) : Menu(tavolo) {
    private lateinit var torna: Pulsante

    init {
        misurata()
    }

    override fun misurata() {
        val larga = min(l - 40, 460f)
        torna = Pulsante((l - larga) / 2, misure.sopra + 20, 44f, 44f) { indietro() }
        pulsanti = listOf(torna)
    }

    override fun disegna(tela: Tela) = with(tela) {
        rettangolo(0f, 0f, l, a, 0f, Colori.BIANCO)
        freccia(torna)
        val x = torna.x
        var y = torna.y + 97
        testo("DoGroupGame", x, y, 38f, Colori.INCHIOSTRO, Carattere.TITOLO, Allinea.SINISTRA)
        if (tavolo.versione.isNotEmpty()) {
            y += 28
            testo("Versione ${tavolo.versione}", x, y, 15f, Colori.GRIGIO, Carattere.TESTO, Allinea.SINISTRA)
        }
        y += 18
        for ((titolo, testo) in TESTI) {
            y += 30
            testo(titolo, x, y, 18f, Colori.INCHIOSTRO, Carattere.FORTE, Allinea.SINISTRA)
            for (riga in aCapo(testo, l - 2 * x, 16f, Carattere.TESTO)) {
                y += 23
                testo(riga, x, y, 16f, Colori.GRIGIO, Carattere.TESTO, Allinea.SINISTRA)
            }
        }
        val passo = (l - 2 * x) / Giocatore.entries.size
        for (g in Giocatore.entries) pedina(g, x + passo * (g.ordinal + 0.5f), y + 70, min(passo * 0.86f, 64f))
    }

    override fun indietro(): Boolean {
        tavolo.vai(Inizio(tavolo))
        return true
    }

    private companion object {
        val TESTI = listOf(
            "Giochi di gruppo" to "Da 2 a 6 persone su un telefono solo, senza pubblicità e senza raccogliere dati. Per giocare non serve internet.",
            "Aggiornamenti" to "Quando c'è rete l'app cerca su GitHub la sua versione nuova e te la offre nella prima schermata. Toccala: la scarica il browser, poi apri il file.",
            "Per uscire da un gioco" to "Usa il gesto o il tasto indietro del telefono: il gioco va in pausa.",
            "Open source" to "Il codice è libero, con licenza MIT. Si trova su github.com/jovaleo/DoGroupGame, dove si possono proporre giochi e correzioni.",
            "Caratteri" to "DynaPuff e Rubik, con licenza SIL Open Font 1.1.",
        )
    }
}
