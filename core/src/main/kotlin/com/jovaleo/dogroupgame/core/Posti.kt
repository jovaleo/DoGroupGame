package com.jovaleo.dogroupgame.core

import kotlin.math.max
import kotlin.math.min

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
        for (z in zone) inZona(z) {
            rettangolo(0f, 0f, z.larghezza + 1, z.altezza + 1, 0f, z.giocatore.colore)
            if (z.altezza > 370) posto(z) else postoStretto(z)
        }
        if (tavolo.giocatori > 4) cartellino() else cartello()
    }

    private fun Tela.posto(z: Zona) {
        val g = z.giocatore
        val pronto = dita[g.ordinal] >= 0
        val cx = z.larghezza / 2
        val raggio = if (z.altezza < 410) 78f else 88f
        val cy = 84 + raggio
        cerchioDaTenere(g, cx, cy, raggio, 6f, pronto)
        scritta(g.nome, cx, cy + raggio + 26, 29f, g.scritte, Carattere.TITOLO)
        scritta(if (pronto) "Pronto" else "Tocca e tieni", cx, cy + raggio + 53, 18f, g.scritte)
        regole(z.larghezza - 24, 14f, cx, cy + raggio + 80, 18f, g)
    }

    /** In cinque o sei le zone sono basse: il cerchio è più piccolo e, dove si può, sta accanto al nome. */
    private fun Tela.postoStretto(z: Zona) {
        val g = z.giocatore
        val pronto = dita[g.ordinal] >= 0
        val dito = if (pronto) "Pronto" else "Tocca e tieni"
        val cx = z.larghezza / 2
        val diLato = z.gradi % 180 != 0
        // Chi sta sui lati corti ha la fotocamera dalla sua parte, chi sta di lato il cartellino al centro.
        val sopra = if (diLato) -6f else (z.altezza - max(misure.sopra, misure.sotto)) / 2 - 104
        if (diLato || z.larghezza > 240) {
            cerchioDaTenere(g, cx - 66, sopra + 100, 40f, 4f, pronto)
            testo(g.nome, cx - 14, sopra + 99, 26f, g.scritte, Carattere.TITOLO, Allinea.SINISTRA)
            testo(dito, cx - 14, sopra + 122, 16f, g.scritte, Carattere.FORTE, Allinea.SINISTRA)
            regole(min(z.larghezza - 24, 300f), 13f, cx, sopra + 162, 16f, g)
        } else {
            cerchioDaTenere(g, cx, sopra + 48, 40f, 4f, pronto)
            scritta(g.nome, cx, sopra + 107, 25f, g.scritte, Carattere.TITOLO)
            scritta(dito, cx, sopra + 129, 16f, g.scritte)
            regole(z.larghezza - 22, 13f, cx, sopra + 154, 16f, g)
        }
    }

    private fun Tela.cerchioDaTenere(g: Giocatore, cx: Float, cy: Float, raggio: Float, spessore: Float, pronto: Boolean) {
        if (pronto) cerchio(cx, cy, raggio, g.scuro)
        anello(cx, cy, raggio - spessore / 2, spessore, g.scritte, if (pronto) 0f else spessore * 17 / 6)
        pedina(g, cx, cy, raggio * 1.36f, chiara = true, umore = if (pronto) Umore.BEATO else Umore.STUPITO, ombra = !pronto)
    }

    private fun Tela.regole(spazio: Float, corpo: Float, cx: Float, y: Float, passo: Float, g: Giocatore) =
        aCapo(gioco.regole, spazio, corpo, Carattere.TESTO).forEachIndexed { i, riga ->
            scritta(riga, cx, y + i * passo, corpo, g.scritte, Carattere.TESTO)
        }

    private fun Tela.cartello() = con(l / 2, a / 2, -4f) {
        rettangolo(-120f, -64f, 240f, 128f, 24f, Colori.INCHIOSTRO)
        if (tutti) {
            scritta("Via!", 0f, 0f, 58f, Colori.BIANCO, Carattere.TITOLO)
        } else {
            righe(listOf("Telefono", "sul tavolo"), 0f, -16f, 32f, 34f, Colori.BIANCO, Carattere.TITOLO)
            scritta("$pronti pronti su ${dita.size}", 0f, 40f, 16f, Colori.GIALLO_CHIARO, Carattere.TESTO)
        }
    }

    private fun Tela.cartellino() = con(l / 2, a / 2, -4f) {
        rettangolo(-42f, -34f, 84f, 68f, 20f, Colori.INCHIOSTRO)
        scritta(if (tutti) "Via!" else "$pronti su ${dita.size}", 0f, 0f, if (tutti) 32f else 22f, Colori.BIANCO, Carattere.TITOLO)
    }

    override fun indietro(): Boolean {
        tavolo.vai(Elenco(tavolo))
        return true
    }

    private companion object {
        const val ATTESA = 0.8f
    }
}
