package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class PartitaCoppie(tavolo: Tavolo) : PartitaATurno(tavolo, Gioco.COPPIE) {
    private val gara = Coppie(giocatori, primo = tavolo.caso.nextInt(giocatori), caso = tavolo.caso)

    /** A che punto è ogni carta mentre si gira: 0 è coperta, 1 è scoperta. */
    private val giri = FloatArray(gara.carte.size)

    /** Da quanti secondi ogni carta è stata presa: per un po' resta in vista, poi si fa da parte. */
    private val daPresa = FloatArray(gara.carte.size)
    private var trovata = false
    private var festa = 0f

    override val inMovimento
        get() = gara.finita || gara.inAttesa || giri.indices.any {
            giri[it] != (if (gara.scoperta(it)) 1f else 0f) || gara.chi(it) != null && daPresa[it] < SVANISCE
        }

    override fun avanza(secondi: Float) {
        for (i in giri.indices) {
            val verso = if (gara.scoperta(i)) 1f else 0f
            giri[i] += (verso - giri[i]).coerceIn(-secondi * GIRA, secondi * GIRA)
            if (gara.chi(i) != null) daPresa[i] += secondi
        }
        if (gara.avanza(secondi)) trovata = false
        if (!gara.finita) return
        festa += secondi
        if (festa > FESTA) finita(List(giocatori) { gara.punti(it).toFloat() })
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        val carta = gara.carte.indices.firstOrNull { val c = casella(it); abs(x - c.x) <= passoX / 2 && abs(y - c.y) <= passoY / 2 } ?: return
        val aMeta = gara.aMeta
        if (!gara.scopri(carta)) return
        trovata = aMeta && !gara.inAttesa
        tavolo.effetto(if (gara.finita) Effetto.VITTORIA else if (trovata) Effetto.PUNTO else Effetto.TOCCO)
    }

    private val gettoniY get() = a - misure.sotto - 16 - altiGettoni
    private val regolaY get() = gettoniY - 24
    private val alta get() = regolaY - 20 - fineTestata - 14
    private val larghe get() = min(l - 32, alta * 1.9f)

    /** Quante carte per riga: quelle che le fanno venire più grandi. Se si gira lo schermo non cambiano posto. */
    private val colonne = listOf(4, 6, 8).maxBy { min(larghe / it, alta * it / gara.carte.size) }
    private val passoX get() = min(larghe / colonne, passoY * 1.3f)
    private val passoY get() = min(alta * colonne / gara.carte.size, larghe / colonne * 1.25f)

    /** Il centro di una carta. */
    private fun casella(i: Int): Punto {
        val righe = gara.carte.size / colonne
        return Punto(
            l / 2 + (i % colonne - (colonne - 1) / 2f) * passoX,
            fineTestata + 14 + alta / 2 + (i / colonne - (righe - 1) / 2f) * passoY,
        )
    }

    override fun disegna(tela: Tela) = with(tela) {
        val g = Giocatore.entries[gara.turno]
        rettangolo(0f, 0f, l, a, 0f, Colori.BIANCO)
        when {
            gara.finita -> testata(g, listOf("Tutte", "trovate!"), "Contiamo le coppie", Umore.FELICE)
            gara.inAttesa -> testata(g, listOf("Non sono", "uguali"), "Ricordatevi dove sono", Umore.STUPITO)
            trovata -> testata(g, listOf("Coppia!", "Ancora tu"), "Scopri altre due carte", Umore.FELICE)
            else -> testata(g, listOf("Tocca a", g.nome), if (gara.aMeta) "Dov'è quella uguale?" else "Scopri due carte")
        }
        for (i in gara.carte.indices) carta(i)
        scritta("Chi trova una coppia gioca ancora", l / 2, regolaY, 16f, Colori.GRIGIO, Carattere.TESTO)
        gettoni(gettoniY, if (gara.finita) null else g) { "${gara.punti(it.ordinal)}" }
    }

    private fun Tela.carta(i: Int) {
        val c = casella(i)
        val w = passoX - 8
        val h = passoY - 8
        val lato = min(w, h)
        val padrone = gara.chi(i)?.let { Giocatore.entries[it] }
        // Chi l'ha presa se la tiene lì, del suo colore.
        val passata = if (padrone == null) 0f else ((daPresa[i] - SVANISCE + 0.4f) / 0.4f).coerceIn(0f, 1f)
        if (padrone != null && passata >= 1) {
            rettangolo(c.x - w / 2, c.y - h / 2, w, h, 14f, padrone.chiaro)
            pedina(padrone, c.x, c.y, lato * 0.42f)
            return
        }
        con(c.x, c.y) {
            val scoperta = giri[i] > 0.5f
            // Mentre si gira si vede di taglio.
            val largo = max(6f, w * abs(2 * giri[i] - 1))
            rettangolo(-largo / 2, -h / 2 + 4, largo, h, 14f, if (scoperta) Colori.velato(Colori.INCHIOSTRO, 0.18f) else Colori.NOTTE)
            rettangolo(-largo / 2, -h / 2, largo, h, 14f, if (scoperta) Colori.BIANCO else Colori.INCHIOSTRO)
            val dentro = largo / w
            if (scoperta) {
                val figura = gara.carte[i]
                bordo(-largo / 2 + 1, -h / 2 + 1, largo - 2, h - 2, 13f, 2.5f, padrone?.colore ?: Colori.INCHIOSTRO)
                simbolo(figura, 0f, 0f, lato * 0.66f * dentro, COLORI[figura.ordinal % COLORI.size])
            } else {
                anello(0f, 0f, lato * 0.17f * dentro, lato * 0.09f * dentro, Colori.NOTTE)
            }
        }
    }

    private companion object {
        const val FESTA = 2f

        /** Quanti giri di carta al secondo. */
        const val GIRA = 5f
        const val SVANISCE = 1f

        /** Un colore per simbolo, che aiuta a ricordare. A distinguerli basta la forma. */
        val COLORI = listOf(
            Colori.BLU, Colori.ROSA_SCURO, Colori.BLU_ACCESO, Colori.VIOLA, Colori.ARANCIO, Colori.ARANCIO_SCURO,
            Colori.VERDE, Colori.VERDE_SCURO, Colori.GIALLO_SCURO, Colori.ROSA_SCURO, Colori.GRIGIO, Colori.VIOLA_SCURO,
        )
    }
}
