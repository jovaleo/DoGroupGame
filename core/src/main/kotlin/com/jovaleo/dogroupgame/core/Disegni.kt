package com.jovaleo.dogroupgame.core

// I disegni che servono a più giochi. Le pedine sono in Giocatore.kt.

/** I punti di chi gioca: un pallino per ognuno di quelli che servono a vincere, pieno se è già preso. */
fun Tela.pallini(cx: Float, cy: Float, punti: Int, traguardo: Int, colore: Int) {
    for (i in 0 until traguardo) {
        val x = cx + (i - (traguardo - 1) / 2f) * 24
        if (i < punti) cerchio(x, cy, 8.5f, colore) else anello(x, cy, 7.5f, 2.5f, colore)
    }
}
