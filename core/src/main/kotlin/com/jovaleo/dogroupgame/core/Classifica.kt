package com.jovaleo.dogroupgame.core

import kotlin.math.max
import kotlin.math.min

/** A fine partita: chi ha vinto e i punti di tutta la serata. */
class Classifica(tavolo: Tavolo, private val gioco: Gioco, private val vincitori: List<Giocatore>) : Menu(tavolo) {
    private lateinit var rivincita: Pulsante
    private lateinit var cambia: Pulsante
    private var cresciuta = 0f
    private val pari = vincitori.size == tavolo.giocatori
    private val fondo = if (pari) Colori.GIALLO else vincitori.first().colore
    private val scritte = if (pari) Colori.INCHIOSTRO else vincitori.first().scritte

    override val inMovimento get() = cresciuta < 1f

    init {
        tavolo.effetto(Effetto.VITTORIA)
        misurata()
    }

    override fun misurata() {
        val larga = min(l - 40, 460f)
        val x = (l - larga) / 2
        val y = a - misure.sotto - 110
        val tasto = (larga - 12) / 2
        rivincita = Pulsante(x, y, tasto, 64f) { tavolo.prepara(gioco) }
        cambia = Pulsante(x + tasto + 12, y, tasto, 64f) { tavolo.vai(Elenco(tavolo)) }
        pulsanti = listOf(rivincita, cambia)
    }

    override fun avanza(secondi: Float) {
        cresciuta = min(1f, cresciuta + secondi / 0.7f)
    }

    override fun disegna(tela: Tela) = with(tela) {
        rettangolo(0f, 0f, l, a, 0f, fondo)
        val x = rivincita.x
        val alto = misure.sopra + 40
        val nomi = vincitori.map { it.nome }
        val titolo = when {
            pari -> listOf("Pari!")
            vincitori.size == 1 -> listOf("Vince", "${nomi[0]}!")
            else -> listOf("Vincono", "${nomi.dropLast(1).joinToString(", ")} e ${nomi.last()}!")
        }
        val corpo = titolo.minOf { corpoCheSta(it, rivincita.l * 2 + 12, 66f, Carattere.TITOLO) }
        titolo.forEachIndexed { i, riga ->
            testo(riga, x, alto + corpo * 0.86f + i * corpo * 0.98f, corpo, scritte, Carattere.TITOLO, Allinea.SINISTRA)
        }
        val sotto = alto + titolo.size * corpo * 0.98f + 26
        val quante = if (tavolo.partite == 1) "1 gioco" else "${tavolo.partite} giochi"
        testo("Classifica dopo $quante", x, sotto, 19f, scritte, Carattere.TESTO, Allinea.SINISTRA)

        val base = rivincita.y - 24
        rettangolo(0f, base, l, a - base, 0f, Colori.BIANCO)
        colonne(this, x, base, base - sotto - 40)
        bottone(rivincita, "Rivincita", Colori.INCHIOSTRO, Colori.BIANCO)
        bottone(cambia, "Cambia gioco", Colori.BIANCO, Colori.INCHIOSTRO, Colori.INCHIOSTRO)
    }

    private fun colonne(tela: Tela, x: Float, base: Float, spazio: Float) = with(tela) {
        val chi = Giocatore.entries.take(tavolo.giocatori)
        val passo = 8f
        val larga = min((rivincita.l * 2 + 12 - passo * (chi.size - 1)) / chi.size, 104f)
        val primi = tavolo.punti.max()
        val lato = min(larga * 1.06f, 92f)
        val massima = min(spazio - lato - 34, 270f)
        // La frenata finale: le colonne partono svelte e si fermano piano.
        val quanto = 1 - (1 - cresciuta) * (1 - cresciuta)
        chi.forEachIndexed { i, g ->
            val sinistra = x + i * (larga + passo)
            val cx = sinistra + larga / 2
            val alta = 84 + (massima - 84) * tavolo.punti[i] / max(1, primi) * quanto
            val stesso = g.colore == fondo
            val colore = if (stesso) Colori.INCHIOSTRO else g.colore
            val sopra = if (stesso) g.colore else g.scritte
            rettangolo(sinistra, base - alta, larga, alta, 16f, colore)
            rettangolo(sinistra, base - 20, larga, 20f, 0f, colore)
            pedina(g, cx, base - alta - lato * 0.45f, lato, chiara = stesso, umore = if (g in vincitori) Umore.FELICE else Umore.CALMO)
            if (tavolo.punti[i] == primi && primi > 0) corona(cx, base - alta - lato * 0.93f, if (stesso) Colori.INCHIOSTRO else scritte)
            scritta("${tavolo.punti[i]}", cx, base - alta + 32, 38f, sopra, Carattere.TITOLO)
            scritta(g.nome, cx, base - alta + 64, corpoCheSta(g.nome, larga - 8, 16f, Carattere.FORTE), sopra)
        }
    }

    private fun Tela.corona(cx: Float, base: Float, colore: Int) = con(cx - 22, base - 24, fattore = 0.82f) {
        forma(CORONA, colore)
        contorno(CORONA, 5f, colore)
    }

    override fun indietro(): Boolean {
        tavolo.vai(Elenco(tavolo))
        return true
    }

    private companion object {
        val CORONA = Tracciato.da("M5 30V8l12 9L27 4l10 13 12-9v22z")
    }
}
