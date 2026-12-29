package com.jovaleo.dogroupgame.core

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min

/** L'elenco dei giochi, in due gruppi. Quelli che non vanno bene per quanti siete restano sbiaditi. */
class Elenco(tavolo: Tavolo) : Menu(tavolo) {
    private lateinit var torna: Pulsante
    private lateinit var quanti: Pulsante
    private lateinit var schede: Map<Gioco, Pulsante>
    private lateinit var aCaso: Pulsante

    /** A che altezza comincia ogni gruppo. */
    private val gruppi = mutableMapOf<Modo, Float>()
    private var scorso = 0f
    private var massimo = 0f

    /** Il dito che può far scorrere l'elenco, o -1, e da dove è partito. */
    private var dito = -1
    private var daY = 0f
    private var daScorso = 0f
    private var scorre = false

    /** Quanto corre l'elenco: lasciandolo in corsa si ferma piano, come ci si aspetta da un telefono. */
    private var velocita = 0f
    private var prima = 0f

    override val inMovimento get() = scorre || velocita != 0f

    init {
        misurata()
    }

    override fun misurata() {
        val larga = min(l - 40, 620f)
        val x = (l - larga) / 2
        val colonne = if (larga > 520) 3 else 2
        val scheda = (larga - (colonne - 1) * SPAZIO) / colonne
        val alta = scheda * COPERTINA_A / COPERTINA_L + SCRITTE
        // Prima quanto è lungo, poi dove sta ogni cosa.
        val righe = Modo.entries.sumOf { (quante(it) + colonne - 1) / colonne }
        val lungo = 128 + Modo.entries.size * GRUPPO + righe * (alta + SOTTO) + misure.sotto
        massimo = max(0f, misure.sopra + lungo - a)
        scorso = scorso.coerceIn(0f, massimo)
        val su = misure.sopra - scorso
        torna = Pulsante(x, su + 20, 44f, 44f) { tavolo.vai(Inizio(tavolo)) }
        quanti = Pulsante(x + larga - 128, su + 20, 128f, 44f) { tavolo.vai(Inizio(tavolo)) }
        var y = su + 128
        val posti = Modo.entries.associateWith { modo ->
            gruppi[modo] = y
            y += GRUPPO
            val da = y
            y += (quante(modo) + colonne - 1) / colonne * (alta + SOTTO)
            List(quante(modo)) { i -> Punto(x + i % colonne * (scheda + SPAZIO), da + i / colonne * (alta + SOTTO)) }
        }
        schede = Modo.entries.flatMap { modo ->
            Gioco.entries.filter { it.modo == modo }.zip(posti.getValue(modo)) { gioco, p ->
                gioco to Pulsante(p.x, p.y, scheda, alta) {
                    if (adatto(gioco)) tavolo.prepara(gioco) else tavolo.effetto(Effetto.ERRORE)
                }
            }
        }.toMap()
        val ultimo = posti.getValue(Modo.entries.last()).last()
        aCaso = Pulsante(ultimo.x, ultimo.y, scheda, alta) {
            tavolo.prepara(Gioco.entries.filter { adatto(it) }.random(tavolo.caso))
        }
        pulsanti = schede.values + aCaso + torna + quanti
    }

    /** Le schede di un gruppo: in fondo all'ultimo c'è anche «Scegli a caso». */
    private fun quante(modo: Modo) = Gioco.entries.count { it.modo == modo } + if (modo == Modo.entries.last()) 1 else 0

    private fun adatto(gioco: Gioco) = tavolo.giocatori in gioco.giocatori

    override fun disegna(tela: Tela) = with(tela) {
        rettangolo(0f, 0f, l, a, 0f, Colori.BIANCO)
        freccia(torna)
        bordo(quanti.x + 1, quanti.y + 1, quanti.l - 2, quanti.a - 2, 13f, 2f, Colori.INCHIOSTRO)
        scritta("${tavolo.giocatori} giocatori", quanti.x + quanti.l / 2, quanti.y + 22, 15f, Colori.INCHIOSTRO)
        testo("Scegli il gioco", torna.x, torna.y + 97, 38f, Colori.INCHIOSTRO, Carattere.TITOLO, Allinea.SINISTRA)
        for ((modo, y) in gruppi) {
            testo(modo.titolo, torna.x, y + 45, 23f, Colori.INCHIOSTRO, Carattere.FORTE, Allinea.SINISTRA)
            testo(modo.sotto, torna.x, y + 67, 15f, Colori.GRIGIO, Carattere.TESTO, Allinea.SINISTRA)
        }
        for ((gioco, p) in schede) scheda(p, gioco.titolo, gioco.quanti, adatto(gioco)) { copertina(gioco) }
        scheda(aCaso, "Scegli a caso", "Per chi non decide", true) { copertinaACaso() }
    }

    private inline fun Tela.scheda(p: Pulsante, titolo: String, sotto: String, adatto: Boolean, copertina: () -> Unit) {
        // Quelle fuori dallo schermo non si disegnano.
        if (p.y > a || p.y + p.a < 0) return
        con(p.x + p.l / 2, p.y + p.a / 2, fattore = if (p.premuto) 0.97f else 1f) {
            con(-p.l / 2, -p.a / 2) {
                con(fattore = p.l / COPERTINA_L) { copertina() }
                val y = p.a - SCRITTE
                testo(titolo, 0f, y + 22, corpoCheSta(titolo, p.l, 16f, Carattere.FORTE), Colori.INCHIOSTRO, Carattere.FORTE, Allinea.SINISTRA)
                testo(sotto, 0f, y + 41, 14f, Colori.GRIGIO, Carattere.TESTO, Allinea.SINISTRA)
                if (!adatto) rettangolo(-1f, -1f, p.l + 2, p.a + 2, 0f, Colori.velato(Colori.BIANCO, 0.66f))
            }
        }
    }

    override fun avanza(secondi: Float) {
        if (secondi <= 0) return
        if (scorre) {
            velocita += ((scorso - prima) / secondi - velocita) * 0.35f
            prima = scorso
        } else if (velocita != 0f) {
            scorri(scorso + velocita * secondi)
            velocita *= exp(-3.2f * secondi)
            if (abs(velocita) < 15 || scorso == 0f || scorso == massimo) velocita = 0f
        }
    }

    private fun scorri(dove: Float) {
        scorso = dove.coerceIn(0f, massimo)
        misurata()
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        if (this.dito >= 0) return
        this.dito = dito
        daY = y
        daScorso = scorso
        // Un dito sull'elenco che corre lo ferma, e basta.
        if (velocita == 0f) super.giu(dito, x, y)
        velocita = 0f
    }

    override fun muovi(dito: Int, x: Float, y: Float) {
        if (dito != this.dito || massimo == 0f) return
        if (!scorre && abs(y - daY) > 10) {
            scorre = true
            prima = scorso
            lasciaStare()
        }
        if (scorre) scorri(daScorso + daY - y)
    }

    override fun su(dito: Int, x: Float, y: Float) {
        if (dito != this.dito) return
        this.dito = -1
        scorre = false
        super.su(dito, x, y)
    }

    override fun staccaDita() {
        super.staccaDita()
        dito = -1
        scorre = false
        velocita = 0f
    }

    override fun indietro(): Boolean {
        tavolo.vai(Inizio(tavolo))
        return true
    }

    private companion object {
        /** Tra una scheda e quella accanto, e tra una riga e quella sotto. */
        const val SPAZIO = 12f
        const val SOTTO = 18f

        /** Quanto prendono il titolo e i giocatori sotto ogni copertina, e il titolo di ogni gruppo. */
        const val SCRITTE = 46f
        const val GRUPPO = 86f
    }
}
