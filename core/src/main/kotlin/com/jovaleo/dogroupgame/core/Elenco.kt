package com.jovaleo.dogroupgame.core

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** L'elenco dei giochi. Quelli che non vanno bene per quanti siete restano sbiaditi. */
class Elenco(tavolo: Tavolo) : Menu(tavolo) {
    private lateinit var torna: Pulsante
    private lateinit var quanti: Pulsante
    private lateinit var schede: Map<Gioco, Pulsante>
    private var scorso = 0f
    private var massimo = 0f
    private var daY = 0f
    private var daScorso = 0f
    private var scorre = false

    init {
        misurata()
    }

    override fun misurata() {
        val larga = min(l - 40, 620f)
        val x = (l - larga) / 2
        val colonne = if (larga > 520) 3 else 2
        val scheda = (larga - (colonne - 1) * SPAZIO) / colonne
        val alta = scheda * COPERTINA_A / COPERTINA_L + SCRITTE
        val inizio = misure.sopra + 142
        val file = (Gioco.entries.size + colonne - 1) / colonne
        massimo = max(0f, inizio + file * (alta + 20) + 12 + misure.sotto - a)
        scorso = scorso.coerceIn(0f, massimo)
        val su = misure.sopra + 20 - scorso
        torna = Pulsante(x, su, 44f, 44f) { tavolo.vai(Inizio(tavolo)) }
        quanti = Pulsante(x + larga - 128, su, 128f, 44f) { tavolo.vai(Inizio(tavolo)) }
        schede = Gioco.entries.mapIndexed { i, gioco ->
            gioco to Pulsante(
                x + i % colonne * (scheda + SPAZIO), inizio - scorso + i / colonne * (alta + 20), scheda, alta,
            ) { if (adatto(gioco)) tavolo.prepara(gioco) else tavolo.effetto(Effetto.ERRORE) }
        }.toMap()
        pulsanti = schede.values + torna + quanti
    }

    private fun adatto(gioco: Gioco) = tavolo.giocatori in gioco.giocatori

    override fun disegna(tela: Tela) = with(tela) {
        rettangolo(0f, 0f, l, a, 0f, Colori.BIANCO)
        freccia(torna)
        bordo(quanti.x + 1, quanti.y + 1, quanti.l - 2, quanti.a - 2, 13f, 2f, Colori.INCHIOSTRO)
        scritta("${tavolo.giocatori} giocatori", quanti.x + quanti.l / 2, quanti.y + 22, 15f, Colori.INCHIOSTRO)
        testo("Scegli il gioco", torna.x, torna.y + 97, 38f, Colori.INCHIOSTRO, Carattere.TITOLO, Allinea.SINISTRA)
        for ((gioco, p) in schede) {
            val dentro = if (premuto(p)) 0.97f else 1f
            con(p.x + p.l / 2, p.y + p.a / 2, fattore = dentro) {
                con(-p.l / 2, -p.a / 2) {
                    con(fattore = p.l / COPERTINA_L) { copertina(gioco) }
                    val sotto = p.a - SCRITTE
                    val corpo = corpoCheSta(gioco.titolo, p.l, 16f, Carattere.FORTE)
                    testo(gioco.titolo, 0f, sotto + 22, corpo, Colori.INCHIOSTRO, Carattere.FORTE, Allinea.SINISTRA)
                    testo(gioco.quanti, 0f, sotto + 41, 14f, Colori.GRIGIO, Carattere.TESTO, Allinea.SINISTRA)
                    if (!adatto(gioco)) rettangolo(-1f, -1f, p.l + 2, p.a + 2, 0f, Colori.velato(Colori.BIANCO, 0.66f))
                }
            }
        }
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        super.giu(dito, x, y)
        daY = y
        daScorso = scorso
        scorre = false
    }

    override fun muovi(dito: Int, x: Float, y: Float) {
        if (massimo == 0f) return
        if (!scorre && abs(y - daY) > 10) {
            scorre = true
            lasciaStare()
        }
        if (scorre) {
            scorso = (daScorso + daY - y).coerceIn(0f, massimo)
            misurata()
        }
    }

    override fun indietro(): Boolean {
        tavolo.vai(Inizio(tavolo))
        return true
    }

    private companion object {
        const val SPAZIO = 12f
        const val SCRITTE = 46f
    }
}
