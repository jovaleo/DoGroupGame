package com.jovaleo.dogroupgame.core

import kotlin.math.roundToInt

// I disegni che servono a più giochi. Le pedine sono in Giocatore.kt.

/** Un tempo in secondi, scritto con la virgola e due decimali. */
fun secondi(tempo: Float): String = secondi((tempo * 100).roundToInt())

fun secondi(centesimi: Int): String = "${centesimi / 100},${(centesimi % 100).toString().padStart(2, '0')}"

/** Dove sono i puntini su ogni faccia di un dado, dal centro. */
private val PUNTINI = (0..6).map { faccia ->
    buildList {
        if (faccia % 2 == 1) add(Punto(0f, 0f))
        if (faccia > 1) addAll(listOf(Punto(-1f, -1f), Punto(1f, 1f)))
        if (faccia > 3) addAll(listOf(Punto(1f, -1f), Punto(-1f, 1f)))
        if (faccia == 6) addAll(listOf(Punto(-1f, 0f), Punto(1f, 0f)))
    }
}

/** La faccia di un dado. */
fun Tela.dado(faccia: Int, cx: Float, cy: Float, lato: Float, fondo: Int, puntini: Int, gradi: Float = 0f) = con(cx, cy, gradi, lato / 100) {
    rettangolo(-50f, -50f, 100f, 100f, 24f, fondo)
    for (p in PUNTINI[faccia]) cerchio(p.x * 25, p.y * 25, 9.5f, puntini)
}

/** I punti di chi gioca: un pallino per ognuno di quelli che servono a vincere, pieno se è già preso. */
fun Tela.pallini(cx: Float, cy: Float, punti: Int, traguardo: Int, colore: Int, passo: Float = 24f) {
    for (i in 0 until traguardo) {
        val x = cx + (i - (traguardo - 1) / 2f) * passo
        if (i < punti) cerchio(x, cy, passo * 0.355f, colore) else anello(x, cy, passo * 0.31f, passo * 0.105f, colore)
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
