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
    /** Vero mentre ci si tiene sopra il dito. */
    var premuto = false
        internal set

    fun contiene(px: Float, py: Float) = px >= x && px <= x + l && py >= y && py <= y + a
}

/** I pulsanti di una schermata: valgono quando il dito si alza dov'era sceso. */
class Pulsantiera(private val tavolo: Tavolo) {
    private var premuto: Pulsante? = null

    /** Si possono rifare a ogni disegno: quello premuto resta premuto, se è ancora allo stesso posto. */
    var pulsanti: List<Pulsante> = emptyList()
        set(nuovi) {
            field = nuovi
            val p = premuto ?: return
            premuto = nuovi.firstOrNull { it.x == p.x && it.y == p.y && it.l == p.l && it.a == p.a }?.also { it.premuto = true }
        }
    private var dito = -1

    fun giu(dito: Int, x: Float, y: Float) {
        if (premuto != null) return
        premuto = pulsanti.lastOrNull { it.contiene(x, y) }?.also { it.premuto = true }
        this.dito = dito
    }

    fun su(dito: Int, x: Float, y: Float) {
        if (dito != this.dito) return
        val p = premuto
        lasciaStare()
        if (p != null && p.contiene(x, y)) {
            tavolo.effetto(Effetto.TOCCO)
            p.azione()
        }
    }

    /** Il dito non sta più premendo: per esempio perché scorre l'elenco. */
    fun lasciaStare() {
        premuto?.premuto = false
        premuto = null
        dito = -1
    }
}

/** Una schermata con dei pulsanti. */
abstract class Menu(tavolo: Tavolo) : Schermata(tavolo) {
    private val pulsantiera = Pulsantiera(tavolo)
    protected var pulsanti by pulsantiera::pulsanti

    override fun giu(dito: Int, x: Float, y: Float) = pulsantiera.giu(dito, x, y)

    override fun su(dito: Int, x: Float, y: Float) = pulsantiera.su(dito, x, y)

    protected fun lasciaStare() = pulsantiera.lasciaStare()

    override fun staccaDita() = lasciaStare()
}

fun Tela.bottone(p: Pulsante, testo: String, fondo: Int, scritte: Int, bordo: Int = 0, corpo: Float = 19f) {
    val dentro = if (p.premuto) 3f else 0f
    rettangolo(p.x + dentro, p.y + dentro, p.l - 2 * dentro, p.a - 2 * dentro, 18f, fondo)
    if (bordo != 0) bordo(p.x + dentro + 1, p.y + dentro + 1, p.l - 2 * dentro - 2, p.a - 2 * dentro - 2, 17f, 2f, bordo)
    scritta(testo, p.x + p.l / 2, p.y + p.a / 2, corpoCheSta(testo, p.l - 24, corpo, Carattere.FORTE), scritte)
}

private val FRECCIA = Tracciato.da("M12.5 3.5L6 10l6.5 6.5")

/** Il pulsante per tornare indietro. */
fun Tela.freccia(p: Pulsante) {
    rettangolo(p.x, p.y, p.l, p.a, 14f, Colori.INCHIOSTRO)
    con(p.x + p.l / 2 - 10, p.y + p.a / 2 - 10) { contorno(FRECCIA, 3f, Colori.BIANCO) }
}
