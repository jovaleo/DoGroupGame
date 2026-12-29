package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.min

class PartitaImpostore(tavolo: Tavolo) : PartitaATurno(tavolo, Gioco.IMPOSTORE) {
    private val gara = Impostore(giocatori, tavolo.pesca(PAROLE), tavolo.caso)

    /** Chi si sta per accusare. */
    private var scelto: Giocatore? = null

    private val tastoY get() = a - misure.sotto - 100

    /** In pausa, o se si interrompe il tocco, la parola non resta in vista. */
    override fun staccaDita() {
        super.staccaDita()
        gara.copri()
    }

    override fun disegna(tela: Tela) = with(tela) {
        when (gara.fase) {
            Impostore.Fase.GUARDA -> guarda(Giocatore.entries[gara.chi])
            Impostore.Fase.INDIZI -> indizi(Giocatore.entries[gara.primo])
            Impostore.Fase.VOTO -> voto()
            Impostore.Fase.ULTIMA -> ultima(Giocatore.entries[gara.impostore])
            Impostore.Fase.FINE -> fine(Giocatore.entries[gara.impostore])
        }
    }

    private fun Tela.titolo(prima: String, seconda: String, cy: Float, colore: Int) {
        val corpo = min(corpoCheSta(prima, larga, 44f, Carattere.TITOLO), corpoCheSta(seconda, larga, 44f, Carattere.TITOLO))
        righe(listOf(prima, seconda), l / 2, cy, corpo, 45f, colore, Carattere.TITOLO)
    }

    /** L'unico pulsante della schermata, in basso. */
    private fun Tela.tasto(testo: String, azione: () -> Unit) {
        val p = Pulsante(sinistra, tastoY, larga, 66f, azione)
        pulsanti = listOf(p)
        bottone(p, testo, Colori.INCHIOSTRO, Colori.BIANCO)
    }

    /** Uno per volta si guarda la carta, e poi la si copre. */
    private fun Tela.guarda(g: Giocatore) {
        rettangolo(0f, 0f, l, a, 0f, g.colore)
        val passo = min(76f, larga / giocatori)
        for (i in 0 until giocatori) {
            val x = l / 2 + (i - (giocatori - 1) / 2f) * passo
            val y = misure.sopra + 62
            val chi = Giocatore.entries[i]
            if (chi == g) cerchio(x, y, passo * 0.42f, Colori.INCHIOSTRO)
            pedina(chi, x, y, passo * 0.6f)
            if (i < gara.chi) con(x + passo * 0.27f, y + passo * 0.24f, fattore = passo / 76) {
                cerchio(0f, 0f, 12f, Colori.INCHIOSTRO)
                contorno(SPUNTA, 3f, Colori.BIANCO)
            }
        }
        titolo("${g.nome},", "guarda solo tu", misure.sopra + 161, g.scritte)
        val inizio = misure.sopra + 218
        val fine = tastoY - 128
        val fattore = min(1f, (fine - inizio) / 366)
        val cy = (inizio + fine) / 2
        val sotto =
            if (gara.scoperta) listOf("Copri la parola prima di passare il", "telefono. Gli indizi si danno a voce.")
            else listOf("Tocca la carta quando nessun altro", "può vedere lo schermo.")
        righe(sotto, l / 2, tastoY - 101, 17f, 25f, g.scritte, Carattere.TESTO)
        if (gara.scoperta) {
            con(l / 2, cy, -4f, fattore) { scoperta(gara.chi == gara.impostore) }
            val prossimo = Giocatore.entries.take(giocatori).getOrNull(gara.chi + 1)
            tasto(if (prossimo == null) "Copri e cominciate" else "Copri e passa a ${prossimo.nome}", gara::passa)
        } else {
            pulsanti = listOf(Pulsante(l / 2 - 160 * fattore, cy - 172 * fattore, 320 * fattore, 345 * fattore, gara::scopri))
            con(l / 2, cy, -4f, fattore) {
                rettangolo(-160f, -172f, 320f, 345f, 36f, Colori.INCHIOSTRO)
                scritta("?", 0f, -22f, 170f, Colori.BIANCO, Carattere.TITOLO)
                scritta("Tocca per scoprirla", 0f, 122f, 19f, Colori.BIANCO)
            }
        }
    }

    /** Da lontano la carta dell'impostore sembra come le altre. */
    private fun Tela.scoperta(impostore: Boolean) {
        val argomento = gara.parola.argomento
        val parola = if (impostore) "Tu no!" else gara.parola.testo
        rettangolo(-160f, -172f, 320f, 345f, 36f, Colori.BIANCO)
        scritta(if (impostore) "Tutti sanno la parola" else "La parola segreta è", 0f, -134f, 17f, Colori.INCHIOSTRO, Carattere.TESTO)
        simbolo(argomento.simbolo, 0f, -60f, 98f, Colori.BLU)
        scritta(argomento.nome, 0f, 13f, 17f, Colori.GRIGIO, Carattere.TESTO)
        scritta(parola, 0f, 63f, corpoCheSta(parola, 284f, 50f, Carattere.TITOLO), Colori.INCHIOSTRO, Carattere.TITOLO)
        scritta(if (impostore) "Sei l'impostore: fai finta di niente" else "Non sei l'impostore", 0f, 124f, if (impostore) 16f else 17f, Colori.INCHIOSTRO)
    }

    /** Il telefono sta in mezzo al tavolo e ognuno parla. */
    private fun Tela.indizi(g: Giocatore) {
        rettangolo(0f, 0f, l, a, 0f, Colori.BIANCO)
        testata(g, listOf("Comincia", g.nome), "Un indizio a testa, a voce")
        val centro = (fineTestata + tastoY - 40) / 2
        val passo = min(76f, larga / giocatori)
        for (i in 0 until giocatori) {
            val x = l / 2 + (i - (giocatori - 1) / 2f) * passo
            pedina(Giocatore.entries[(gara.primo + i) % giocatori], x, centro - 108, passo * 0.76f)
            scritta("${i + 1}", x, centro - 108 + passo * 0.38f + 17, 19f, Colori.INCHIOSTRO, Carattere.TITOLO)
        }
        rettangolo(sinistra, centro - 34, larga, 168f, 24f, Colori.CREMA)
        righe(
            listOf("Di' una parola che c'entra", "con quella segreta.", "Non troppo chiara, però:", "l'impostore ti ascolta!"),
            l / 2, centro + 50, 19f, 32f, Colori.INCHIOSTRO, Carattere.FORTE,
        )
        scritta("Se non basta, fate un altro giro", l / 2, tastoY - 24, 16f, Colori.GRIGIO, Carattere.TESTO)
        tasto("Adesso si vota", gara::vota)
    }

    private fun Tela.voto() {
        rettangolo(0f, 0f, l, a, 0f, Colori.INCHIOSTRO)
        titolo("Chi è", "l'impostore?", misure.sopra + 86, Colori.BIANCO)
        righe(listOf("Al tre indicatelo tutti insieme,", "poi toccate chi ha più voti"), l / 2, misure.sopra + 167, 17f, 25f, Colori.BIANCO, Carattere.TESTO)
        val w = (larga - 12) / 2
        val righe = (giocatori + 1) / 2
        val alta = min(100f, (tastoY - 20 - misure.sopra - 210) / righe)
        val inizio = misure.sopra + 206 + (tastoY - 16 - misure.sopra - 206 - alta * righe) / 2
        val chi = Giocatore.entries.take(giocatori)
        val schede = chi.map { g ->
            // In numero dispari l'ultimo sta in mezzo.
            val x = if (g.ordinal == giocatori - 1 && giocatori % 2 == 1) l / 2 - w / 2 else sinistra + g.ordinal % 2 * (w + 12)
            Pulsante(x, inizio + g.ordinal / 2 * alta, w, alta - 12) { scelto = g }
        }
        val accusa = Pulsante(sinistra, tastoY, larga, 66f, ::accusa)
        pulsanti = if (scelto == null) schede else schede + accusa
        for ((g, p) in chi zip schede) {
            val suo = g == scelto
            rettangolo(p.x, p.y, p.l, p.a, 22f, if (suo) g.colore else g.chiaro)
            if (suo) bordo(p.x + 2, p.y + 2, p.l - 4, p.a - 4, 20f, 4f, Colori.BIANCO)
            pedina(g, p.x + 38, p.y + p.a / 2, 50f, chiara = suo, umore = if (suo) Umore.STUPITO else Umore.CALMO)
            testo(g.nome, p.x + 70, p.y + p.a / 2 + 7, 19f, if (suo) g.scritte else Colori.INCHIOSTRO, Carattere.FORTE, Allinea.SINISTRA)
        }
        val g = scelto
        bottone(accusa, if (g == null) "Chi ha più voti?" else "È ${g.nome}!", if (g == null) Colori.NOTTE else Colori.BIANCO, if (g == null) Colori.BIANCO else Colori.INCHIOSTRO)
    }

    private fun accusa() {
        gara.accusa(scelto?.ordinal ?: return)
        tavolo.effetto(if (gara.vinceImpostore) Effetto.ERRORE else Effetto.PUNTO)
    }

    private fun prova(giusta: Boolean) {
        gara.prova(giusta)
        tavolo.effetto(Effetto.VITTORIA)
    }

    /** L'impostore è stato scoperto, ma può ancora dire la parola. */
    private fun Tela.ultima(g: Giocatore) {
        rettangolo(0f, 0f, l, a, 0f, g.colore)
        titolo("Preso!", "È ${g.nome}", misure.sopra + 96, g.scritte)
        val giusta = Pulsante(sinistra, tastoY - 78, larga, 66f) { prova(true) }
        val sbagliata = Pulsante(sinistra, tastoY, larga, 66f) { prova(false) }
        val centro = (misure.sopra + 150 + giusta.y - 90) / 2
        pedina(g, l / 2, centro, 170f, chiara = true, umore = Umore.FURBO, ombra = true)
        righe(listOf("Ultima possibilità: se adesso", "dice la parola giusta, vince"), l / 2, giusta.y - 52, 19f, 28f, g.scritte, Carattere.FORTE)
        pulsanti = listOf(giusta, sbagliata)
        bottone(giusta, "È giusta", Colori.BIANCO, Colori.INCHIOSTRO)
        bottone(sbagliata, "È sbagliata", Colori.INCHIOSTRO, Colori.BIANCO)
    }

    private fun Tela.fine(g: Giocatore) {
        val preso = gara.accusato == gara.impostore
        rettangolo(0f, 0f, l, a, 0f, g.colore)
        when {
            !preso -> titolo("L'ha fatta franca!", "Era ${g.nome}", misure.sopra + 96, g.scritte)
            gara.vinceImpostore -> titolo("L'ha indovinata!", "Vince ${g.nome}", misure.sopra + 96, g.scritte)
            else -> titolo("Smascherato!", "Vincono gli altri", misure.sopra + 96, g.scritte)
        }
        val inizio = misure.sopra + 160
        val fine = tastoY - 26
        val fattore = min(1f, (fine - inizio) / 400)
        con(l / 2, (inizio + fine) / 2, fattore = fattore) {
            pedina(g, 0f, -118f, 150f, chiara = true, umore = if (gara.vinceImpostore) Umore.FURBO else Umore.FUORI, ombra = true)
            con(0f, 82f, -4f) {
                rettangolo(-150f, -96f, 300f, 192f, 32f, Colori.BIANCO)
                scritta("La parola era", 0f, -66f, 17f, Colori.INCHIOSTRO, Carattere.TESTO)
                simbolo(gara.parola.argomento.simbolo, 0f, -10f, 70f, Colori.BLU)
                scritta(gara.parola.testo, 0f, 58f, corpoCheSta(gara.parola.testo, 260f, 44f, Carattere.TITOLO), Colori.INCHIOSTRO, Carattere.TITOLO)
            }
        }
        tasto("Vediamo i punti") { finita(gara.risultati) }
    }

    private companion object {
        val SPUNTA = Tracciato.da("M-5 0l3.5 3.5 7-7")
    }
}
