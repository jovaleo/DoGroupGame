package com.jovaleo.dogroupgame.core

/**
 * Prima di un gioco a schermo diviso ognuno tiene il dito sulla sua pedina:
 * si parte quando ci sono tutti, e intanto si leggono le regole.
 */
class Posti(tavolo: Tavolo, private val gioco: Gioco) : Schermata(tavolo) {
    private var zone = zone(tavolo.giocatori, l, a)

    /** Il dito che ciascuno tiene premuto, o -1. */
    private val dita = IntArray(tavolo.giocatori) { -1 }
    private var insieme = 0f

    private val pronti get() = dita.count { it >= 0 }
    private val tutti get() = pronti == dita.size
    override val inMovimento get() = tutti

    override fun misurata() {
        zone = zone(tavolo.giocatori, l, a)
    }

    override fun avanza(secondi: Float) {
        insieme = if (tutti) insieme + secondi else 0f
        if (insieme >= ATTESA) {
            tavolo.effetto(Effetto.VIA)
            tavolo.comincia(gioco)
        }
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        val chi = zone.indexOfFirst { it.contiene(x, y) }
        if (chi < 0 || dita[chi] >= 0) return
        dita[chi] = dito
        tavolo.effetto(Effetto.TOCCO)
    }

    override fun muovi(dito: Int, x: Float, y: Float) {
        val chi = dita.indexOf(dito)
        if (chi >= 0 && !zone[chi].contiene(x, y)) su(dito, x, y)
    }

    override fun su(dito: Int, x: Float, y: Float) {
        val chi = dita.indexOf(dito)
        if (chi >= 0) dita[chi] = -1
        insieme = 0f
    }

    override fun staccaDita() {
        dita.fill(-1)
        insieme = 0f
    }

    override fun disegna(tela: Tela) = with(tela) {
        for (z in zone) {
            val g = z.giocatore
            val pronto = dita[g.ordinal] >= 0
            inZona(z) {
                val w = z.larghezza
                val cx = w / 2
                val raggio = if (z.altezza < 410) 78f else 88f
                val cy = 84 + raggio
                rettangolo(0f, 0f, w + 1, z.altezza + 1, 0f, g.colore)
                if (pronto) cerchio(cx, cy, raggio, g.scuro)
                anello(cx, cy, raggio - 3, 6f, g.scritte, if (pronto) 0f else 17f)
                val umore = if (pronto) Umore.BEATO else Umore.STUPITO
                pedina(g, cx, cy, raggio * 1.36f, chiara = true, umore = umore, ombra = !pronto)
                scritta(g.nome, cx, cy + raggio + 26, 29f, g.scritte, Carattere.TITOLO)
                scritta(if (pronto) "Pronto" else "Tocca e tieni", cx, cy + raggio + 53, 18f, g.scritte)
                val regole = aCapo(gioco.regole, w - 24, 14f, Carattere.TESTO)
                regole.forEachIndexed { i, riga -> scritta(riga, cx, cy + raggio + 80 + i * 18, 14f, g.scritte, Carattere.TESTO) }
            }
        }
        con(l / 2, a / 2, -4f) {
            rettangolo(-120f, -64f, 240f, 128f, 24f, Colori.INCHIOSTRO)
            if (tutti) {
                scritta("Via!", 0f, 0f, 58f, Colori.BIANCO, Carattere.TITOLO)
            } else {
                righe(listOf("Telefono", "sul tavolo"), 0f, -16f, 32f, 34f, Colori.BIANCO, Carattere.TITOLO)
                scritta("$pronti pronti su ${dita.size}", 0f, 40f, 16f, Colori.GIALLO_CHIARO, Carattere.TESTO)
            }
        }
    }

    override fun indietro(): Boolean {
        tavolo.vai(Elenco(tavolo))
        return true
    }

    private companion object {
        const val ATTESA = 0.8f
    }
}
