package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.min

/**
 * La domanda è scritta in ogni zona, con gli stessi a capo per tutti. Mentre uno risponde non la
 * vede nessuno: chi si prenota senza averla letta non ci guadagna.
 */
class PartitaQuiz(tavolo: Tavolo) : Partita(tavolo, Gioco.QUIZ) {
    private val gara = Quiz(giocatori, tavolo.caso) { tavolo.pesca(DOMANDE) }

    override val inMovimento get() = true

    override fun avanza(secondi: Float) {
        when (gara.avanza(secondi)) {
            Quiz.Evento.DOMANDA -> tavolo.effetto(Effetto.VIA)
            Quiz.Evento.PRENOTATO -> tavolo.effetto(Effetto.FERMI)
            Quiz.Evento.SCADUTO -> tavolo.effetto(Effetto.ERRORE)
            Quiz.Evento.SVELATA, null -> Unit
        }
        if (gara.finita) finita(gara.punti.map { it.toFloat() })
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        val z = zone.firstOrNull { it.contiene(x, y) } ?: return
        val chi = z.giocatore.ordinal
        val p = z.locale(x, y)
        // Il pulsante e le risposte sono larghi quasi quanto la zona: di lato non si sbaglia.
        if (gara.fase == Quiz.Fase.LETTURA) {
            if (p.y >= sottoY(z) - SPAZIO) gara.prenota(chi)
            return
        }
        val quale = gara.risposte.indices.firstOrNull { p.y >= rispostaY(z, it) - SPAZIO / 2 && p.y < rispostaY(z, it + 1) - SPAZIO / 2 } ?: return
        when (gara.rispondi(chi, gara.risposte[quale])) {
            true -> tavolo.effetto(if (gara.vincitore != null) Effetto.VITTORIA else Effetto.PUNTO)
            false -> tavolo.effetto(Effetto.ERRORE)
            null -> Unit
        }
    }

    private val piccole get() = giocatori > 4

    /** Dove finisce quello che si usa di una zona. Chi sta sui lati corti ha la fotocamera dalla sua parte. */
    private fun fondo(z: Zona) = min(z.altezza - if (z.gradi % 180 == 0) bordo else 0f, 420f) - 8

    /** Il pulsante sta sempre lì, che la domanda sia lunga o corta. */
    private val altoBottone get() = if (piccole) 54f else 100f
    private fun sottoY(z: Zona) = fondo(z) - 28 - altoBottone

    /** Le risposte sono grandi uguali per tutti: decide la zona più bassa. */
    private val altoRisposta get() = min(84f, (zone.minOf { fondo(it) } - 12 - 2 * SPAZIO - if (piccole) 0 else 30) / 3)
    private fun rispostaY(z: Zona, i: Int): Float {
        val tutte = 3 * altoRisposta + 2 * SPAZIO
        val libero = fondo(z) - if (piccole) 0 else 30
        return 6 + (libero - tutte) / 2 + i * (altoRisposta + SPAZIO)
    }

    /** La domanda divisa in righe: va bene per tutte le zone, finché non cambia lei o lo schermo. */
    private class Pagina(val domanda: Domanda, val righe: List<String>, val corpo: Float)

    private var pagina: Pagina? = null

    override fun misurata() {
        super.misurata()
        pagina = null
    }

    private fun Tela.pagina(): Pagina {
        val domanda = gara.domanda
        pagina?.let { if (it.domanda == domanda) return it }
        val larga = min(zone.minOf { it.larghezza } - 26, 480f)
        val alta = zone.minOf { sottoY(it) } - 14
        var corpo = if (piccole) 19f else if (larga > 300) 30f else 23f
        fun righe() = aCapo(domanda.testo, larga, corpo, Carattere.FORTE)
        while (corpo > 13 && righe().size * corpo * RIGA > alta) corpo--
        return Pagina(domanda, righe(), corpo).also { pagina = it }
    }

    override fun disegna(tela: Tela) = with(tela) {
        for (z in zone) inZona(z) {
            val g = z.giocatore
            rettangolo(0f, 0f, z.larghezza + 1, z.altezza + 1, 0f, g.colore)
            if (gara.fase == Quiz.Fase.LETTURA || gara.fase == Quiz.Fase.RISPOSTA) tempo(z)
            when (gara.fase) {
                Quiz.Fase.ATTESA -> attesa(z, g, g.nome, Umore.CALMO)
                Quiz.Fase.LETTURA -> {
                    domanda(z)
                    when (gara.fuori[g.ordinal]) {
                        null -> sotto(z, "La so!", Colori.INCHIOSTRO, Colori.BIANCO)
                        Quiz.Errore.SBAGLIATA -> sotto(z, "Sbagliato", Colori.velato(Colori.BIANCO, 0.35f), Colori.INCHIOSTRO)
                        Quiz.Errore.SCADUTA -> sotto(z, "Troppo tardi", Colori.velato(Colori.BIANCO, 0.35f), Colori.INCHIOSTRO)
                    }
                }
                Quiz.Fase.RISPOSTA -> {
                    val risponde = Giocatore.entries[gara.tocca!!]
                    if (risponde == g) risposte(z) else attesa(z, risponde, "Risponde ${risponde.nome}", Umore.ZITTO)
                }
                Quiz.Fase.SVELATA -> {
                    val indovina = gara.tocca == g.ordinal
                    if (indovina) attesa(z, g, if (gara.vincitore != null) "Vince!" else "Giusto!", Umore.FELICE) else domanda(z)
                    sotto(z, gara.domanda.giusta, if (indovina) Colori.INCHIOSTRO else Colori.BIANCO, if (indovina) g.chiaro else Colori.INCHIOSTRO)
                }
            }
            // Nelle zone piccole le risposte prendono anche il posto dei punti.
            val risponde = gara.fase == Quiz.Fase.RISPOSTA && gara.tocca == g.ordinal
            if (!piccole || !risponde) pallini(z.larghezza / 2, fondo(z) - 11, gara.punti[g.ordinal], Quiz.TRAGUARDO, g.scritte)
        }
    }

    /** La striscia in alto, che si accorcia. */
    private fun Tela.tempo(z: Zona) {
        val larga = z.larghezza * gara.tempo
        rettangolo((z.larghezza - larga) / 2, 0f, larga, 6f, 0f, z.giocatore.scritte)
    }

    private fun Tela.domanda(z: Zona) {
        val p = pagina()
        righe(p.righe, z.larghezza / 2, 6 + (sottoY(z) - 6) / 2, p.corpo, p.corpo * RIGA, z.giocatore.scritte, Carattere.FORTE)
    }

    /** Il riquadro sotto alla domanda: il pulsante per prenotarsi, o la risposta giusta. */
    private fun Tela.sotto(z: Zona, testo: String, fondo: Int, scritte: Int) {
        val larga = min(z.larghezza - 26, 340f)
        val y = sottoY(z)
        rettangolo((z.larghezza - larga) / 2, y, larga, altoBottone, 20f, fondo)
        val corpo = corpoCheSta(testo, larga - 20, if (piccole) 26f else 34f, Carattere.TITOLO)
        scritta(testo, z.larghezza / 2, y + altoBottone / 2, corpo, scritte, Carattere.TITOLO)
    }

    private fun Tela.attesa(z: Zona, chi: Giocatore, parola: String, umore: Umore) {
        val libera = if (gara.fase == Quiz.Fase.SVELATA) sottoY(z) else fondo(z) - 24
        val lato = min(100f, libera - 52)
        val cy = (libera - lato - 34) / 2 + lato / 2 + 4
        pedina(chi, z.larghezza / 2, cy, lato, chiara = chi == z.giocatore, umore = umore)
        val corpo = corpoCheSta(parola, z.larghezza - 26, 26f, Carattere.TITOLO)
        scritta(parola, z.larghezza / 2, cy + lato / 2 + 20, corpo, z.giocatore.scritte, Carattere.TITOLO)
    }

    private fun Tela.risposte(z: Zona) {
        val larga = min(z.larghezza - 26, 340f)
        val x = (z.larghezza - larga) / 2
        gara.risposte.forEachIndexed { i, risposta ->
            val scartata = risposta in gara.scartate
            val y = rispostaY(z, i)
            rettangolo(x, y, larga, altoRisposta, 18f, if (scartata) Colori.velato(Colori.BIANCO, 0.35f) else Colori.BIANCO)
            val corpo = corpoCheSta(risposta, larga - 24, if (piccole) 19f else 24f, Carattere.FORTE)
            scritta(risposta, z.larghezza / 2, y + altoRisposta / 2, corpo, Colori.INCHIOSTRO)
            if (scartata) linea(x + 20, y + altoRisposta / 2, x + larga - 20, y + altoRisposta / 2, 3f, Colori.INCHIOSTRO)
        }
    }

    private companion object {
        const val SPAZIO = 9f
        const val RIGA = 1.22f
    }
}
