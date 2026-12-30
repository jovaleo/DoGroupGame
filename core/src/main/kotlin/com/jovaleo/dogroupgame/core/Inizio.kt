package com.jovaleo.dogroupgame.core

import kotlin.math.min

/** La prima schermata: si sceglie in quanti si gioca e lo schermo si divide di conseguenza. */
class Inizio(tavolo: Tavolo) : Menu(tavolo) {
    private val pannello get() = 282f + misure.sotto
    private lateinit var scelte: List<Pulsante>
    private lateinit var avanti: Pulsante
    private lateinit var informazioni: Pulsante
    private lateinit var aggiorna: Pulsante

    init {
        misurata()
    }

    override fun misurata() {
        val larga = min(l - 48, 460f)
        val x = (l - larga) / 2
        val y = a - pannello
        val tasto = (larga - 4 * 8) / 5
        scelte = List(5) { i -> Pulsante(x + i * (tasto + 8), y + 70, tasto, 60f) { tavolo.scegliGiocatori(i + 2) } }
        avanti = Pulsante(x, y + 146, larga, 64f) { tavolo.vai(Elenco(tavolo)) }
        informazioni = Pulsante(x + larga - 44, y + 14, 44f, 44f) { tavolo.vai(Informazioni(tavolo)) }
        aggiorna = Pulsante(x, y + 222, larga, 44f) { tavolo.aggiornamento?.installa() }
        pulsanti = scelte + avanti + informazioni
    }

    override fun disegna(tela: Tela) = with(tela) {
        val alto = a - pannello
        rettangolo(0f, 0f, l, a, 0f, Colori.BIANCO)
        val posti = zone(tavolo.giocatori, l, alto)
        val inTre = tavolo.giocatori > 4
        val lato = min(min(l / 2, alto / if (inTre) 3 else 2) * if (inTre) 0.68f else 0.74f, 230f)
        for (z in posti) {
            rettangolo(z.x, z.y, z.l + 1, z.a + 1, 0f, z.giocatore.colore)
            // Chi sta sui lati lunghi si affaccia dal bordo: al centro c'è il titolo.
            val cx = when (z.gradi) {
                90 -> lato * 0.3f
                -90 -> l - lato * 0.3f
                else -> z.cx
            }
            pedina(z.giocatore, cx, z.cy, lato, chiara = true, gradi = z.gradi.toFloat(), ombra = true)
        }
        con(l / 2, alto / 2, -4f) {
            rettangolo(-126f, -62f, 252f, 124f, 22f, Colori.INCHIOSTRO)
            righe(listOf("DoGroup", "Game"), 0f, 0f, 43f, 46f, Colori.BIANCO, Carattere.TITOLO)
        }

        testo("In quanti siete?", scelte[0].x, alto + 44, 22f, Colori.INCHIOSTRO, Carattere.FORTE, Allinea.SINISTRA)
        anello(informazioni.x + 22, informazioni.y + 22, 14f, 2.5f, Colori.INCHIOSTRO)
        scritta("i", informazioni.x + 22, informazioni.y + 22, 17f, Colori.INCHIOSTRO)
        scelte.forEachIndexed { i, p ->
            val scelto = i + 2 == tavolo.giocatori
            rettangolo(p.x, p.y, p.l, p.a, 16f, if (scelto) Colori.INCHIOSTRO else Colori.BIANCO)
            bordo(p.x + 1, p.y + 1, p.l - 2, p.a - 2, 15f, 2f, Colori.INCHIOSTRO)
            scritta("${i + 2}", p.x + p.l / 2, p.y + p.a / 2, 28f, if (scelto) Colori.BIANCO else Colori.INCHIOSTRO, Carattere.TITOLO)
        }
        val adatti = Gioco.entries.count { tavolo.giocatori in it.giocatori }
        bottone(avanti, if (adatti == 1) "Scegli il gioco" else "Scegli tra $adatti giochi", Colori.BLU, Colori.BIANCO)
        val nuova = tavolo.aggiornamento
        if (nuova == null) {
            scritta("Basta questo telefono, anche senza internet.", l / 2, alto + 236, 15f, Colori.GRIGIO, Carattere.TESTO)
        } else {
            pulsanti = scelte + avanti + informazioni + aggiorna
            bottone(aggiorna, "Aggiorna alla versione ${nuova.versione}", Colori.CREMA, Colori.INCHIOSTRO, corpo = 17f)
        }
    }

    override fun indietro() = false
}
