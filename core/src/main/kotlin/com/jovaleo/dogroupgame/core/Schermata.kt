package com.jovaleo.dogroupgame.core

/** Quello che il telefono fa sentire con una vibrazione. */
enum class Effetto { TOCCO, VIA, FERMI, PUNTO, ERRORE, VITTORIA }

/** Una schermata: si disegna, riceve le dita e va avanti nel tempo. */
abstract class Schermata(protected val tavolo: Tavolo) {
    protected val misure get() = tavolo.misure
    protected val l get() = misure.l
    protected val a get() = misure.a

    /** Vero se va ridisegnata di continuo, anche quando nessuno tocca lo schermo. */
    open val inMovimento get() = false

    abstract fun disegna(tela: Tela)
    open fun misurata() {}
    open fun avanza(secondi: Float) {}
    open fun giu(dito: Int, x: Float, y: Float) {}
    open fun muovi(dito: Int, x: Float, y: Float) {}
    open fun su(dito: Int, x: Float, y: Float) {}

    /** Dimentica le dita appoggiate: Android ha interrotto i tocchi, o l'app non è più in vista. */
    open fun staccaDita() {}

    /** Il tasto indietro di Android. Restituisce falso se deve chiudere l'app. */
    abstract fun indietro(): Boolean
}

/** Un punto della schermata che si può toccare. */
class Pulsante(val x: Float, val y: Float, val l: Float, val a: Float, val azione: () -> Unit) {
    fun contiene(px: Float, py: Float) = px >= x && px <= x + l && py >= y && py <= y + a
}

/** Una schermata con dei pulsanti: valgono quando il dito si alza dov'era sceso. */
abstract class Menu(tavolo: Tavolo) : Schermata(tavolo) {
    protected var pulsanti: List<Pulsante> = emptyList()
    protected var premuto: Pulsante? = null
        private set
    private var dito = -1

    protected fun premuto(p: Pulsante) = p === premuto

    override fun giu(dito: Int, x: Float, y: Float) {
        if (premuto != null) return
        premuto = pulsanti.lastOrNull { it.contiene(x, y) }
        this.dito = dito
    }

    override fun su(dito: Int, x: Float, y: Float) {
        if (dito != this.dito) return
        val p = premuto
        lasciaStare()
        if (p != null && p.contiene(x, y)) {
            tavolo.effetto(Effetto.TOCCO)
            p.azione()
        }
    }

    /** Il dito non sta più premendo: per esempio perché scorre l'elenco. */
    protected fun lasciaStare() {
        premuto = null
        dito = -1
    }

    override fun staccaDita() = lasciaStare()

    protected fun Tela.bottone(p: Pulsante, testo: String, fondo: Int, scritte: Int, bordo: Int = 0) {
        val dentro = if (premuto(p)) 3f else 0f
        rettangolo(p.x + dentro, p.y + dentro, p.l - 2 * dentro, p.a - 2 * dentro, 18f, fondo)
        if (bordo != 0) bordo(p.x + dentro + 1, p.y + dentro + 1, p.l - 2 * dentro - 2, p.a - 2 * dentro - 2, 17f, 2f, bordo)
        val corpo = corpoCheSta(testo, p.l - 24, 19f, Carattere.FORTE)
        scritta(testo, p.x + p.l / 2, p.y + p.a / 2, corpo, scritte)
    }

    protected fun Tela.freccia(p: Pulsante) {
        rettangolo(p.x, p.y, p.l, p.a, 14f, Colori.INCHIOSTRO)
        con(p.x + p.l / 2 - 10, p.y + p.a / 2 - 10) { contorno(FRECCIA, 3f, Colori.BIANCO) }
    }

    private companion object {
        val FRECCIA = Tracciato.da("M12.5 3.5L6 10l6.5 6.5")
    }
}
