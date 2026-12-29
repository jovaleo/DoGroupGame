package com.jovaleo.dogroupgame.core

import kotlin.math.roundToInt

// I disegni che servono a più giochi. Le pedine sono in Giocatore.kt.

/** Un tempo in secondi, scritto con la virgola e due decimali. */
fun secondi(tempo: Float): String {
    val centesimi = (tempo * 100).roundToInt()
    return "${centesimi / 100},${(centesimi % 100).toString().padStart(2, '0')}"
}

/** I punti di chi gioca: un pallino per ognuno di quelli che servono a vincere, pieno se è già preso. */
fun Tela.pallini(cx: Float, cy: Float, punti: Int, traguardo: Int, colore: Int) {
    for (i in 0 until traguardo) {
        val x = cx + (i - (traguardo - 1) / 2f) * 24
        if (i < punti) cerchio(x, cy, 8.5f, colore) else anello(x, cy, 7.5f, 2.5f, colore)
    }
}
