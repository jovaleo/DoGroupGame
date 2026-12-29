package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.max
import kotlin.math.min

class PartitaHockey(tavolo: Tavolo) : Partita(tavolo, Gioco.HOCKEY) {
    /** Dietro a ogni porta c'è una striscia, dove il dito può andare a finire quando si difende. */
    private val fascia get() = bordo + 40

    /** Il campo resta sempre più lungo che largo, anche sui tablet messi per il largo. */
    private val largo get() = min(l - 2 * ORLO, lungo * 0.8f)
    private val lungo get() = a - 2 * fascia
    private val gara = Hockey(giocatori, largo, lungo, tavolo.caso)

    /** Chi muove ogni dito appoggiato: conta la zona in cui è sceso. */
    private val dita = mutableMapOf<Int, Int>()
    private val scia = ArrayDeque<Punto>()
    private var festa = 0f

    /** La squadra che ha segnato per ultima, contenta finché il disco non riparte. */
    private var contenta: Int? = null

    override val inMovimento get() = true

    override fun misurata() {
        super.misurata()
        gara.ridimensiona(largo, lungo)
        scia.clear()
    }

    override fun avanza(secondi: Float) {
        scia.addLast(Punto(gara.x, gara.y))
        if (scia.size > SCIA) scia.removeFirst()
        val prima = gara.punti.copyOf()
        when (gara.avanza(secondi)) {
            Hockey.Evento.COLPO -> tavolo.effetto(Effetto.TOCCO)
            Hockey.Evento.GOL -> {
                contenta = gara.punti.indices.first { gara.punti[it] > prima[it] }
                tavolo.effetto(if (gara.vincitrice != null) Effetto.VITTORIA else Effetto.PUNTO)
            }
            null -> Unit
        }
        if (gara.inAttesa) scia.clear() else contenta = null
        if (gara.vincitrice == null) return
        festa += secondi
        if (festa > FESTA) finita(List(giocatori) { gara.punti[gara.squadra(it)].toFloat() })
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        val chi = zone.indexOfFirst { it.contiene(x, y) }
        if (chi < 0) return
        dita[dito] = chi
        muovi(dito, x, y)
    }

    override fun giaGiu(dito: Int, x: Float, y: Float) = giu(dito, x, y)

    /** La mazza sta un po' più avanti del dito, così si vede dove colpisce. */
    override fun muovi(dito: Int, x: Float, y: Float) {
        val chi = dita[dito] ?: return
        val avanti = if (gara.squadra(chi) == 0) AVANTI else -AVANTI
        gara.trascina(chi, x - (l - largo) / 2, y - fascia + avanti)
    }

    override fun su(dito: Int, x: Float, y: Float) {
        dita -= dito
    }

    override fun staccaDita() = dita.clear()

    override fun disegna(tela: Tela) = with(tela) {
        for (z in zone) rettangolo(z.x, z.y, z.l + 1, z.a + 1, 0f, z.giocatore.colore)
        val largo = largo
        val lungo = lungo
        con((l - largo) / 2, fascia) {
            campo(largo, lungo)
            if (gara.vincitrice == null) for (squadra in 0..1) punteggio(squadra, gara.punti[squadra], largo / 2, lungo / 2, largo, lungo, Colori.velato(Colori.VERDE, 0.5f))
            disco()
            for (m in gara.mazze) mazza(m)
            if (gara.vincitrice != null) verdetto(gara.punti, giocatori == 4, largo / 2, lungo / 2, lungo)
        }
    }

    private fun Tela.campo(largo: Float, lungo: Float) {
        val cx = largo / 2
        val riga = Colori.velato(Colori.VERDE, 0.6f)
        rettangolo(-7f, -7f, largo + 14, lungo + 14, 14f, Colori.INCHIOSTRO)
        rettangolo(0f, 0f, largo, lungo, 8f, Colori.VERDE_CHIARO)
        rettangolo(0f, lungo / 2 - 3, largo, 6f, 0f, riga)
        anello(cx, lungo / 2, 62f, 6f, riga)
        for (squadra in 0..1) con(cx, if (squadra == 0) 0f else lungo, if (squadra == 0) 180f else 0f) {
            val mezza = gara.porta / 2
            contorno(area(mezza), 6f, riga)
            // In quattro ognuno difende da un lato solo.
            if (giocatori == 4) linea(0f, -lungo / 2 + 74, 0f, -mezza * 0.62f - 12, 5f, riga, 14f)
            rettangolo(-mezza, -6f, mezza * 2, 32f, 8f, Colori.INCHIOSTRO)
        }
    }

    /** L'area davanti alla porta, da un palo all'altro. */
    private fun area(mezza: Float): Tracciato {
        if (area?.first != mezza) area = mezza to Tracciato.da("M${-mezza} 0A$mezza ${mezza * 0.62f} 0 0 1 $mezza 0")
        return area!!.second
    }

    private var area: Pair<Float, Tracciato>? = null

    private fun Tela.disco() {
        if (gara.vincitrice != null) return
        scia.forEachIndexed { i, p ->
            if (i % 2 == 0) cerchio(p.x, p.y, 3f + 9f * i / SCIA, Colori.velato(Colori.INCHIOSTRO, 0.06f + 0.2f * i / SCIA))
        }
        // Prima di ripartire spunta in mezzo al campo.
        val grande = min(1f, max(0f, (0.7f - gara.attesa) * 5))
        cerchio(gara.x, gara.y, Hockey.DISCO * grande, Colori.INCHIOSTRO)
        anello(gara.x, gara.y, 10f * grande, 3f * grande, Colori.BIANCO)
    }

    private fun Tela.mazza(m: Hockey.Mazza) {
        val g = Giocatore.entries[m.chi]
        val squadra = gara.squadra(m.chi)
        val umore = when {
            gara.vincitrice == squadra || contenta == squadra -> Umore.FELICE
            gara.vincitrice != null || contenta != null -> Umore.ZITTO
            else -> Umore.CALMO
        }
        cerchio(m.x, m.y + 6, Hockey.MAZZA, g.scuro)
        cerchio(m.x, m.y, Hockey.MAZZA, g.colore)
        pedina(g, m.x, m.y, 44f, chiara = true, gradi = if (squadra == 0) 180f else 0f, umore = umore)
    }

    private companion object {
        const val FESTA = 2f
        const val SCIA = 12
        const val ORLO = 10f
        const val AVANTI = 30f
    }
}
