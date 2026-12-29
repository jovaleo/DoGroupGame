package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min

class PartitaCinque(tavolo: Tavolo) : PartitaATurno(tavolo, Gioco.CINQUE) {
    private val gara = CinqueSecondi(giocatori, primo = tavolo.caso.nextInt(giocatori))
    private var daEsito = 0f

    // Mentre si conta lo schermo sta fermo: un disegno che si muove aiuterebbe a tenere il tempo.
    override val inMovimento get() = gara.fase == CinqueSecondi.Fase.CONTA || gara.fase == CinqueSecondi.Fase.ESITO && daEsito < ENTRA

    private val gettoniY get() = a - misure.sotto - 16 - altiGettoni
    private val regolaY get() = gettoniY - 24
    private val pulsanteY get() = regolaY - 24 - 60
    private val raggio get() = min(136f, (pulsanteY - fineTestata - 36) / 2)
    private val cerchioY get() = (fineTestata + pulsanteY) / 2

    override fun avanza(secondi: Float) {
        if (gara.fase == CinqueSecondi.Fase.ESITO) daEsito += secondi
        if (gara.avanza(tavolo.orologio)) esito()
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        when (gara.fase) {
            CinqueSecondi.Fase.PRONTO -> if (hypot(x - l / 2, y - cerchioY) <= raggio && gara.tocca(tavolo.orologio)) tavolo.effetto(Effetto.VIA)
            // Per fermarlo vale tutto lo schermo: chi conta può tenere gli occhi chiusi.
            CinqueSecondi.Fase.CONTA -> if (gara.tocca(tavolo.orologio)) esito()
            // Un secondo tocco subito dopo non deve far sparire il risultato.
            CinqueSecondi.Fase.ESITO -> if (daEsito >= ENTRA) super.giu(dito, x, y)
            CinqueSecondi.Fase.FINITA -> Unit
        }
    }

    private fun esito() {
        daEsito = 0f
        tavolo.effetto(if (abs(gara.scarto) <= VICINO) Effetto.VITTORIA else Effetto.PUNTO)
    }

    override fun staccaDita() {
        super.staccaDita()
        gara.annulla()
    }

    private fun avanti() {
        gara.avanti()
        if (gara.fase == CinqueSecondi.Fase.FINITA) finita(gara.risultati)
    }

    override fun disegna(tela: Tela) = with(tela) {
        val g = Giocatore.entries[gara.chi]
        rettangolo(0f, 0f, l, a, 0f, Colori.BIANCO)
        val quale = if (gara.tentativo == 0) "Primo tentativo" else "Secondo e ultimo tentativo"
        when (gara.fase) {
            CinqueSecondi.Fase.PRONTO -> testata(g, listOf("Tocca a", g.nome), quale)
            CinqueSecondi.Fase.CONTA -> testata(g, listOf("Tocca a", g.nome), "Gli altri zitti!", Umore.ZITTO)
            else -> testata(g, listOf("${g.nome},", commento()), quale, umore())
        }
        cerchio(l / 2 + 5, cerchioY + 8, raggio, if (gara.fase == CinqueSecondi.Fase.CONTA) Colori.GRIGIO else g.scuro)
        cerchio(l / 2, cerchioY, raggio, if (gara.fase == CinqueSecondi.Fase.CONTA) Colori.INCHIOSTRO else g.colore)
        when (gara.fase) {
            CinqueSecondi.Fase.PRONTO -> {
                scritta("Via!", l / 2, cerchioY, 72f, g.scritte, Carattere.TITOLO)
                scritta("Tocca e conta a mente fino a cinque", l / 2, pulsanteY + 30, 17f, Colori.INCHIOSTRO)
            }
            CinqueSecondi.Fase.CONTA -> {
                scritta("Stop!", l / 2, cerchioY, 72f, Colori.BIANCO, Carattere.TITOLO)
                scritta("Tocca quando sono passati", l / 2, pulsanteY + 30, 17f, Colori.INCHIOSTRO)
            }
            else -> risultato()
        }
        val prossimo = Giocatore.entries[(gara.chi + 1) % giocatori]
        pulsanti = if (gara.fase != CinqueSecondi.Fase.ESITO) emptyList() else listOf(Pulsante(sinistra, pulsanteY, larga, 60f, ::avanti))
        for (p in pulsanti) bottone(p, if (gara.ultimo) "Vediamo chi ha vinto" else "Tocca a ${prossimo.nome}", Colori.INCHIOSTRO, Colori.BIANCO)
        scritta("Vale il tentativo più vicino a 5,00", l / 2, regolaY, 16f, Colori.GRIGIO, Carattere.TESTO)
        gettoni(gettoniY, g, lunghe = true) { chi -> gara.migliori[chi.ordinal]?.let { segno(it) } ?: "–" }
    }

    private fun Tela.risultato() {
        cerchio(l / 2, cerchioY, raggio - 12, Colori.BIANCO)
        scritta(secondi(gara.centesimi), l / 2, cerchioY - 12, 76f, Colori.INCHIOSTRO, Carattere.TITOLO)
        val scarto = gara.scarto
        val parole = if (scarto == 0) "Esatti!" else "${secondi(abs(scarto))} ${if (scarto < 0) "in anticipo" else "in ritardo"}"
        scritta(parole, l / 2, cerchioY + 46, 19f, Colori.INCHIOSTRO)
    }

    /** Uno scarto con il segno: meno se si è fermato presto, più se tardi. */
    private fun segno(scarto: Int) = (if (scarto < 0) "−" else if (scarto > 0) "+" else "") + secondi(abs(scarto))

    private fun commento(): String {
        val scarto = gara.scarto
        return when {
            abs(scarto) <= VICINO -> "è un orologio!"
            abs(scarto) <= 40 -> "niente male"
            abs(scarto) <= 100 -> "quasi quasi"
            scarto < 0 -> "che fretta!"
            else -> "che sonno!"
        }
    }

    private fun umore() = when {
        abs(gara.scarto) <= VICINO -> Umore.BEATO
        abs(gara.scarto) <= 40 -> Umore.FELICE
        else -> Umore.STUPITO
    }

    private companion object {
        /** Quanti centesimi di scarto sono quasi niente. */
        const val VICINO = 10
        const val ENTRA = 0.5f
    }
}
