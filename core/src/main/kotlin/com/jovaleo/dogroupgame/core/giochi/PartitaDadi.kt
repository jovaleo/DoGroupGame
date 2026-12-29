package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.max
import kotlin.math.min

class PartitaDadi(tavolo: Tavolo) : PartitaATurno(tavolo, Gioco.DADI) {
    private val gara = DadiBugiardi(giocatori, primo = tavolo.caso.nextInt(giocatori), caso = tavolo.caso)

    /** Il dito che tiene scoperti i propri dadi. */
    private var guarda = -1

    /** La dichiarazione che si sta preparando. Il numero sale da solo se con quella faccia ne servono di più. */
    private var faccia = 1
    private var voluti = giocatori
    private val quanti get() = max(voluti, gara.minimo(faccia) ?: voluti)

    /** Quanti dadi sono già contati, e tra quanto si conta il prossimo. */
    private var contati = 0
    private var attesa = 0f

    override val inMovimento get() = gara.fase == DadiBugiardi.Fase.CONTA

    private val gettoniY get() = a - misure.sotto - 16 - altiGettoni
    private val regolaY get() = gettoniY - 14
    private val tastiY get() = regolaY - 14 - 60
    private val facceY get() = tastiY - 8 - 52
    private val quantiY get() = facceY - 6 - 56
    private val strisciaY get() = fineTestata + 10
    private val inizio get() = strisciaY + 66
    private val manoAlta get() = min(quantiY - 10 - inizio, 190f)
    private val manoY get() = inizio + (quantiY - 10 - inizio - manoAlta) / 2

    override fun avanza(secondi: Float) {
        if (gara.fase != DadiBugiardi.Fase.CONTA) return
        attesa -= secondi
        if (attesa > 0) return
        if (contati < gara.veri) {
            contati++
            attesa = CONTA
            tavolo.effetto(Effetto.TOCCO)
        } else {
            gara.conclude()
            tavolo.effetto(if (gara.punti.max() == gara.traguardo) Effetto.VITTORIA else Effetto.PUNTO)
        }
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        val suiDadi = x in sinistra..sinistra + larga && y in manoY..manoY + manoAlta
        if (gara.fase == DadiBugiardi.Fase.DICHIARA && suiDadi) guarda = dito else super.giu(dito, x, y)
    }

    override fun su(dito: Int, x: Float, y: Float) {
        if (dito == guarda) guarda = -1 else super.su(dito, x, y)
    }

    override fun staccaDita() {
        super.staccaDita()
        guarda = -1
    }

    private fun dichiara() {
        if (!gara.dichiara(quanti, faccia)) return
        // Chi viene dopo parte dalla stessa faccia, con uno in più.
        voluti = 1
        guarda = -1
        if (gara.minimo(faccia) == null) faccia = 6
    }

    private fun dubita() {
        if (!gara.dubita()) return
        guarda = -1
        contati = 0
        attesa = PRIMA
        tavolo.effetto(Effetto.FERMI)
    }

    private fun avanti() {
        gara.avanti()
        voluti = giocatori
        faccia = 1
        if (gara.fase == DadiBugiardi.Fase.FINITA) finita(gara.risultati)
    }

    override fun disegna(tela: Tela) = with(tela) {
        rettangolo(0f, 0f, l, a, 0f, Colori.BIANCO)
        val g = Giocatore.entries[gara.turno]
        if (gara.fase == DadiBugiardi.Fase.DICHIARA) turno(g) else conta(g)
        scritta("Vince chi ha ragione ${if (gara.traguardo == 3) "tre" else "due"} volte", l / 2, regolaY, 16f, Colori.GRIGIO, Carattere.TESTO)
        gettoniConPallini(gettoniY, if (gara.fase == DadiBugiardi.Fase.DICHIARA) g else null, gara.traguardo) { gara.punti[it.ordinal] }
    }

    /** Chi è di turno guarda i suoi dadi e dichiara, o non ci crede. */
    private fun Tela.turno(g: Giocatore) {
        testata(g, listOf("Tocca a", g.nome), if (gara.detta == null) "Guarda i tuoi dadi e comincia" else "Rilancia, o non crederci")
        striscia()
        mano(g)
        val puo = gara.minimo(faccia) != null
        val passo = larga / 6
        val meno = Pulsante(sinistra, quantiY, 72f, 56f) { voluti = quanti - 1 }
        val piu = Pulsante(sinistra + larga - 72, quantiY, 72f, 56f) { voluti = quanti + 1 }
        val facce = (1..6).map { f -> Pulsante(sinistra + (f - 1) * passo, facceY, passo, 52f) { faccia = f } }
        val meta = (larga - 10) / 2
        val nonCrede = Pulsante(sinistra, tastiY, meta, 60f, ::dubita)
        val dice = if (gara.detta == null) Pulsante(sinistra, tastiY, larga, 60f, ::dichiara) else Pulsante(sinistra + meta + 10, tastiY, meta, 60f, ::dichiara)
        val menoSi = puo && quanti > gara.minimo(faccia)!!
        val piuSi = puo && quanti < gara.quantiDadi
        pulsanti = listOfNotNull(
            meno.takeIf { menoSi }, piu.takeIf { piuSi }, dice.takeIf { puo }, nonCrede.takeIf { gara.detta != null },
        ) + facce.filterIndexed { i, _ -> gara.minimo(i + 1) != null }
        bottone(meno, "–", if (menoSi) Colori.BLU_CHIARO else SPENTO, if (menoSi) Colori.INCHIOSTRO else Colori.VELO, corpo = 34f)
        bottone(piu, "+", if (piuSi) Colori.BLU_CHIARO else SPENTO, if (piuSi) Colori.INCHIOSTRO else Colori.VELO, corpo = 34f)
        if (puo) dichiarazione(DadiBugiardi.Dichiarazione(quanti, faccia), l / 2, quantiY + 28, 46f)
        facce.forEachIndexed { i, p ->
            val x = p.x + p.l / 2
            val y = p.y + p.a / 2
            val scelta = i + 1 == faccia
            if (!scelta) rettangolo(x - 23, y - 23, 46f, 46f, 12f, if (p in pulsanti) Colori.INCHIOSTRO else SPENTO)
            dado(i + 1, x, y, if (scelta) 50f else 41f, if (scelta) Colori.INCHIOSTRO else Colori.BIANCO, if (scelta) Colori.BIANCO else if (p in pulsanti) Colori.INCHIOSTRO else SPENTO)
        }
        if (gara.detta != null) bottone(nonCrede, "Non ci credo!", Colori.BIANCO, Colori.INCHIOSTRO, Colori.INCHIOSTRO)
        if (puo) bottone(dice, "Dichiara", Colori.INCHIOSTRO, Colori.BIANCO)
    }

    /** L'ultima dichiarazione, che bisogna superare. */
    private fun Tela.striscia() {
        val detta = gara.detta
        if (detta == null) {
            rettangolo(sinistra, strisciaY, larga, 56f, 18f, Colori.CREMA)
            val domanda = "Quanti dadi uguali avete in tutto?"
            scritta(domanda, l / 2, strisciaY + 28, corpoCheSta(domanda, larga - 24, 19f, Carattere.FORTE), Colori.INCHIOSTRO)
            return
        }
        val g = Giocatore.entries[gara.haDetto]
        rettangolo(sinistra, strisciaY, larga, 56f, 18f, g.chiaro)
        pedina(g, sinistra + 30, strisciaY + 28, 38f)
        testo("${g.nome} dice almeno", sinistra + 57, strisciaY + 34, 17f, Colori.INCHIOSTRO, Carattere.FORTE, Allinea.SINISTRA)
        dichiarazione(detta, sinistra + larga - 58, strisciaY + 28, 34f)
    }

    /** Un numero di dadi e la loro faccia: «4 ×» e il dado. */
    private fun Tela.dichiarazione(d: DadiBugiardi.Dichiarazione, cx: Float, cy: Float, lato: Float) {
        val numero = "${d.quanti} ×"
        val largo = larghezza(numero, lato * 0.86f, Carattere.TITOLO)
        val x = cx - (largo + lato * 1.25f) / 2
        testo(numero, x, cy + lato * 0.31f, lato * 0.86f, Colori.INCHIOSTRO, Carattere.TITOLO, Allinea.SINISTRA)
        dado(d.faccia, x + largo + lato * 0.75f, cy, lato, Colori.INCHIOSTRO, Colori.BIANCO)
    }

    /** I dadi di chi è di turno: coperti finché non ci tiene il dito. */
    private fun Tela.mano(g: Giocatore) {
        val scoperti = guarda >= 0
        rettangolo(sinistra, manoY, larga, manoAlta, 22f, if (scoperti) g.colore else g.chiaro)
        val passo = (larga - 24) / 5
        val lato = min(passo - 10, manoAlta - 70)
        val y = manoY + (manoAlta - 48) / 2
        gara.dadi[gara.turno].forEachIndexed { i, faccia ->
            val x = l / 2 + (i - 2) * passo
            dado(if (scoperti) faccia else 0, x, y, lato, if (scoperti) Colori.BIANCO else g.colore, Colori.INCHIOSTRO)
            if (!scoperti) scritta("?", x, y, lato * 0.6f, g.scritte, Carattere.TITOLO)
        }
        val scritta = if (scoperti) "Alza il dito per coprirli" else "Tieni premuto: li vedi solo tu"
        scritta(scritta, l / 2, manoY + manoAlta - 25, 17f, if (scoperti) g.scritte else Colori.INCHIOSTRO)
    }

    /** Tutti i dadi scoperti: si accendono uno per volta quelli con la faccia dichiarata. */
    private fun Tela.conta(g: Giocatore) {
        val detta = gara.detta!!
        val finito = gara.fase != DadiBugiardi.Fase.CONTA
        val vince = Giocatore.entries[gara.vince]
        if (finito) {
            val ne = if (gara.veri == 1) "Ce n'è 1" else "Ce ne sono ${gara.veri}"
            testata(vince, listOf(vince.nome, "ha ragione!"), if (gara.veri >= detta.quanti) "$ne: era vero" else "$ne: era una bugia", Umore.FELICE)
        } else {
            testata(g, listOf(g.nome, "non ci crede!"), "Si scoprono i dadi e si contano", Umore.STUPITO)
        }
        striscia()
        val alta = min((tastiY - 10 - inizio) / giocatori, 76f)
        val sopra = inizio + (tastiY - 10 - inizio - alta * giocatori) / 2
        val passo = min((larga - 66) / 5, alta + 6)
        val lato = min(passo - 8, alta - 14)
        var visti = 0
        gara.dadi.forEachIndexed { i, mano ->
            val chi = Giocatore.entries[i]
            val y = sopra + i * alta
            rettangolo(sinistra, y, larga, alta - 6, 16f, chi.chiaro)
            pedina(chi, sinistra + 32, y + alta / 2 - 3, min(40f, alta - 12))
            mano.forEachIndexed { k, faccia ->
                val acceso = faccia == detta.faccia && ++visti <= contati
                dado(faccia, sinistra + larga - 10 - passo * (4.5f - k), y + alta / 2 - 3, lato, if (acceso) Colori.INCHIOSTRO else Colori.BIANCO, if (acceso) Colori.BIANCO else Colori.INCHIOSTRO)
            }
        }
        if (finito) {
            val avanti = Pulsante(sinistra, tastiY, larga, 60f, ::avanti)
            pulsanti = listOf(avanti)
            val ultima = gara.punti.max() == gara.traguardo
            bottone(avanti, if (ultima) "Vediamo chi ha vinto" else "Ricomincia ${Giocatore.entries[gara.perde].nome}", Colori.INCHIOSTRO, Colori.BIANCO)
        } else {
            pulsanti = emptyList()
            scritta("$contati", l / 2, tastiY + 30, 56f, Colori.INCHIOSTRO, Carattere.TITOLO)
        }
    }

    private companion object {
        /** Quanti secondi si guardano i dadi prima di contarli, e tra uno e l'altro. */
        const val PRIMA = 1f
        const val CONTA = 0.35f

        /** Il grigio di quello che adesso non si può scegliere. */
        val SPENTO = 0xFFECEAF2.toInt()
    }
}
