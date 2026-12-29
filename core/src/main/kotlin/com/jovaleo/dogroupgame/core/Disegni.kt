package com.jovaleo.dogroupgame.core

import kotlin.math.roundToInt

// I disegni che servono a più giochi. Le pedine sono in Giocatore.kt.

/** Un tempo in secondi, scritto con la virgola e due decimali. */
fun secondi(tempo: Float): String = secondi((tempo * 100).roundToInt())

fun secondi(centesimi: Int): String = "${centesimi / 100},${(centesimi % 100).toString().padStart(2, '0')}"

/** I punti di chi gioca: un pallino per ognuno di quelli che servono a vincere, pieno se è già preso. */
fun Tela.pallini(cx: Float, cy: Float, punti: Int, traguardo: Int, colore: Int) {
    for (i in 0 until traguardo) {
        val x = cx + (i - (traguardo - 1) / 2f) * 24
        if (i < punti) cerchio(x, cy, 8.5f, colore) else anello(x, cy, 7.5f, 2.5f, colore)
    }
}

/** Il punteggio di una squadra, grande, nello stesso posto della sua metà del campo: si legge dritto. */
fun Tela.punteggio(squadra: Int, punti: Int, cx: Float, cy: Float, larghezza: Float, altezza: Float, colore: Int) {
    con(cx, cy, if (squadra == 0) 180f else 0f) { scritta("$punti", -larghezza / 4, altezza * 0.21f, 140f, colore, Carattere.TITOLO) }
}

/** A gara finita, com'è andata a ognuna delle due squadre: prima i suoi punti e poi quelli degli altri. */
fun Tela.verdetto(punti: IntArray, inQuattro: Boolean, cx: Float, cy: Float, altezza: Float) {
    for (squadra in 0..1) con(cx, cy, if (squadra == 0) 180f else 0f) {
        con(0f, altezza * 0.21f) {
            val vince = punti[squadra] > punti[1 - squadra]
            rettangolo(-120f, -50f, 240f, 100f, 24f, Colori.INCHIOSTRO)
            val parola = if (!vince) "Peccato!" else if (inQuattro) "Vincete voi!" else "Vinci tu!"
            scritta(parola, 0f, -12f, 32f, Colori.BIANCO, Carattere.TITOLO)
            scritta("${punti[squadra]} a ${punti[1 - squadra]}", 0f, 25f, 20f, Colori.BIANCO)
        }
    }
}
