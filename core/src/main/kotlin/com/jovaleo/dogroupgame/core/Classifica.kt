package com.jovaleo.dogroupgame.core

import kotlin.math.max
import kotlin.math.min

/** A fine partita: chi ha vinto e i punti di tutta la serata. */
class Classifica(tavolo: Tavolo, private val gioco: Gioco, private val vincitori: List<Giocatore>) : Menu(tavolo) {
    private lateinit var rivincita: Pulsante
    private lateinit var cambia: Pulsante
    private var cresciuta = 0f

    /** La frenata finale: le colonne partono svelte e si fermano piano. */
    private val quanto get() = 1 - (1 - cresciuta) * (1 - cresciuta)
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
        val sotto = alto + titolo.size * corpo * 0.98f + 26
        val quando = "Classifica dopo " + if (tavolo.partite == 1) "1 gioco" else "${tavolo.partite} giochi"
        val base = rivincita.y - 24
        val colonne = colonne(x, base - sotto - 40)
        val occupati = titolo.mapIndexed { i, riga ->
            Riquadro(x, alto + i * corpo * 0.98f, x + larghezza(riga, corpo, Carattere.TITOLO), alto + (i + 1) * corpo * 0.98f)
        } + Riquadro(x, sotto - 18, x + larghezza(quando, 19f, Carattere.TESTO), sotto + 6) +
            colonne.map { Riquadro(it.x, base - it.alta - it.lato - 30, it.x + it.larga, base) }
        coriandoli(occupati)
        titolo.forEachIndexed { i, riga ->
            testo(riga, x, alto + corpo * 0.86f + i * corpo * 0.98f, corpo, scritte, Carattere.TITOLO, Allinea.SINISTRA)
        }
        testo(quando, x, sotto, 19f, scritte, Carattere.TESTO, Allinea.SINISTRA)

        rettangolo(0f, base, l, a - base, 0f, Colori.BIANCO)
        for (c in colonne) colonna(c, base)
        bottone(rivincita, "Rivincita", Colori.INCHIOSTRO, Colori.BIANCO)
        bottone(cambia, "Cambia gioco", Colori.BIANCO, Colori.INCHIOSTRO, Colori.INCHIOSTRO)
    }

    /** La colonna di un giocatore: [alta] è l'altezza a cui si ferma, [lato] quanto è grande la pedina che ci sta sopra. */
    private class Colonna(val g: Giocatore, val x: Float, val larga: Float, val alta: Float, val lato: Float)

    private fun colonne(x: Float, spazio: Float): List<Colonna> {
        val chi = Giocatore.entries.take(tavolo.giocatori)
        val passo = 8f
        val larga = min((rivincita.l * 2 + 12 - passo * (chi.size - 1)) / chi.size, 104f)
        val lato = min(larga * 1.06f, 92f)
        val massima = min(spazio - lato - 34, 270f)
        val primi = max(1, tavolo.punti.max())
        return chi.mapIndexed { i, g ->
            Colonna(g, x + i * (larga + passo), larga, BASSA + (massima - BASSA) * tavolo.punti[i] / primi, lato)
        }
    }

    private fun Tela.colonna(c: Colonna, base: Float) {
        val g = c.g
        val punti = tavolo.punti[g.ordinal]
        val cx = c.x + c.larga / 2
        val alta = BASSA + (c.alta - BASSA) * quanto
        val stesso = g.colore == fondo
        val colore = if (stesso) Colori.INCHIOSTRO else g.colore
        val sopra = if (stesso) g.colore else g.scritte
        rettangolo(c.x, base - alta, c.larga, alta, 16f, colore)
        rettangolo(c.x, base - 20, c.larga, 20f, 0f, colore)
        pedina(g, cx, base - alta - c.lato * 0.45f, c.lato, chiara = stesso, umore = if (g in vincitori) Umore.FELICE else Umore.CALMO)
        if (punti > 0 && punti == tavolo.punti.max()) corona(cx, base - alta - c.lato * 0.93f, if (stesso) Colori.INCHIOSTRO else scritte)
        scritta("$punti", cx, base - alta + 32, 38f, sopra, Carattere.TITOLO)
        scritta(g.nome, cx, base - alta + 64, corpoCheSta(g.nome, c.larga - 8, 16f, Carattere.FORTE), sopra)
    }

    /** Cadono mentre crescono le colonne e si fermano dove non coprono niente. */
    private fun Tela.coriandoli(occupati: List<Riquadro>) {
        val tinte = Giocatore.entries.map { it.colore }.filter { it != fondo }
        val sinistra = rivincita.x
        val destra = cambia.x + cambia.l
        for (c in CORIANDOLI) {
            // Quelli della metà destra seguono il bordo destro, se lo schermo è più largo.
            val x = if (c.x < 175) sinistra + c.x else destra - 350 + c.x
            val y = misure.sopra + c.y
            if (occupati.any { it.tocca(x, y, c.lato / 2 + 4) }) continue
            val manca = 1 - quanto
            con(x, y - manca * (y + 60), c.gradi + manca * 220, c.lato / 30f) {
                val tinta = tinte[c.tinta]
                when (c.taglio) {
                    Taglio.TONDO -> cerchio(0f, 0f, 15f, tinta)
                    Taglio.QUADRATO -> rettangolo(-15f, -15f, 30f, 30f, 6f, tinta)
                    Taglio.TRIANGOLO -> {
                        forma(TRIANGOLO, tinta)
                        contorno(TRIANGOLO, 4f, tinta)
                    }
                }
            }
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

    private class Riquadro(val x1: Float, val y1: Float, val x2: Float, val y2: Float) {
        fun tocca(x: Float, y: Float, raggio: Float) = x + raggio > x1 && x - raggio < x2 && y + raggio > y1 && y - raggio < y2
    }

    private enum class Taglio { TONDO, TRIANGOLO, QUADRATO }

    /** [x] va da 0 a 350, da un pulsante all'altro; [tinta] è uno dei cinque colori diversi dal fondo. */
    private class Coriandolo(val taglio: Taglio, val x: Float, val y: Float, val lato: Float, val gradi: Float, val tinta: Int)

    private companion object {
        /** L'altezza della colonna di chi non ha punti: ci stanno il numero e il nome. */
        const val BASSA = 84f
        val CORONA = Tracciato.da("M5 30V8l12 9L27 4l10 13 12-9v22z")
        val TRIANGOLO = Tracciato.da("M0-13L13 9H-13z")
        val CORIANDOLI = listOf(
            Coriandolo(Taglio.TONDO, 332f, 56f, 34f, 0f, 0),
            Coriandolo(Taglio.TRIANGOLO, 276f, 55f, 44f, 0f, 1),
            Coriandolo(Taglio.QUADRATO, 313f, 127f, 30f, 20f, 2),
            Coriandolo(Taglio.QUADRATO, 351f, 189f, 26f, -14f, 3),
            Coriandolo(Taglio.TONDO, 282f, 196f, 20f, 0f, 4),
            Coriandolo(Taglio.QUADRATO, 327f, 271f, 18f, 30f, 0),
            Coriandolo(Taglio.TRIANGOLO, 42f, 264f, 28f, 0f, 0),
            Coriandolo(Taglio.TONDO, 8f, 300f, 24f, 0f, 3),
        )
    }
}
