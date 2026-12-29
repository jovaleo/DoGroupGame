package com.jovaleo.dogroupgame.core

import com.jovaleo.dogroupgame.core.giochi.Simbolo

const val COPERTINA_L = 169f
const val COPERTINA_A = 150f

val STELLA_A_CINQUE_PUNTE =
    Tracciato.da("M0-92L33.5-46.2 87.5-28.4 54.3 17.7 54.1 74.4 0 57-54.1 74.4-54.3 17.7-87.5-28.4-33.5-46.2z")

/** Disegna una stella dalle punte tonde, larga circa due volte [raggio]. */
fun Tela.stella(cx: Float, cy: Float, raggio: Float, colore: Int, gradi: Float = 0f, orlo: Float = 22f) =
    con(cx, cy, gradi, raggio / 100f) {
        forma(STELLA_A_CINQUE_PUNTE, colore)
        contorno(STELLA_A_CINQUE_PUNTE, orlo, colore)
    }

fun Tela.simbolo(simbolo: Simbolo, cx: Float, cy: Float, lato: Float, colore: Int, gradi: Float = 0f) =
    con(cx, cy, gradi, lato / 48f) { con(-24f, -24f) { forma(simbolo.forma, colore) } }

/** Il disegno di un gioco nell'elenco, in un rettangolo di 169 per 150. */
fun Tela.copertina(gioco: Gioco) {
    val ink = Colori.INCHIOSTRO
    val fondo = when (gioco) {
        Gioco.STELLA -> Colori.GIALLO
        Gioco.SIMBOLO -> Colori.ARANCIO
        Gioco.RACCHETTE -> Colori.ROSA
        Gioco.QUADRATINI -> Colori.BLU_CHIARO
    }
    rettangolo(0f, 0f, COPERTINA_L, COPERTINA_A, 18f, fondo)
    when (gioco) {
        Gioco.STELLA -> {
            for (y in listOf(33f, 75f, 117f)) linea(26f, y, 100f, y, 5f, ink, 12f)
            pedina(Giocatore.TONDO, 36f, 33f, 36f)
            pedina(Giocatore.SPIGOLO, 82f, 75f, 36f)
            pedina(Giocatore.FIORE, 54f, 117f, 36f)
            stella(131f, 77f, 27f, ink, 8f)
        }
        Gioco.SIMBOLO -> {
            val angoli = listOf(Simbolo.LUNA, Simbolo.CUORE, Simbolo.OMBRELLO, Simbolo.CASA)
            angoli.forEachIndexed { i, s ->
                val x = if (i % 2 == 0) 34f else 135f
                val y = if (i < 2) 33f else 117f
                rettangolo(x - 22, y - 22, 44f, 44f, 12f, Colori.BIANCO)
                simbolo(s, x, y, 28f, ink)
            }
            cerchio(84.5f, 75f, 38f, ink)
            cerchio(84.5f, 75f, 32f, Colori.BIANCO)
            simbolo(Simbolo.OMBRELLO, 84.5f, 75f, 40f, ink, 90f)
        }
        Gioco.RACCHETTE -> {
            linea(10f, 75f, 159f, 75f, 4f, Colori.BIANCO, 14f)
            rettangolo(16f, 16f, 54f, 14f, 7f, Colori.BLU)
            rettangolo(100f, 16f, 54f, 14f, 7f, Colori.ARANCIO_SCURO)
            rettangolo(30f, 120f, 54f, 14f, 7f, Colori.GIALLO)
            rettangolo(104f, 120f, 54f, 14f, 7f, Colori.VERDE_SCURO)
            linea(58f, 112f, 100f, 60f, 5f, ink, 12f)
            cerchio(108f, 50f, 12f, Colori.BIANCO)
        }
        Gioco.QUADRATINI -> {
            fun x(c: Int) = 20.5f + c * 32
            fun y(r: Int) = 27f + r * 32
            rettangolo(x(1), y(0), 32f, 32f, 0f, Colori.GIALLO)
            rettangolo(x(2), y(1), 32f, 32f, 0f, Colori.ARANCIO)
            rettangolo(x(1), y(1), 32f, 32f, 0f, Colori.BLU)
            for ((r, c) in listOf(0 to 1, 1 to 1, 1 to 2, 2 to 1, 2 to 2, 3 to 0)) linea(x(c), y(r), x(c + 1), y(r), 5f, ink)
            for ((r, c) in listOf(0 to 1, 0 to 2, 1 to 1, 1 to 2, 1 to 3, 2 to 0, 0 to 4)) linea(x(c), y(r), x(c), y(r + 1), 5f, ink)
            for (r in 0..3) for (c in 0..4) cerchio(x(c), y(r), 5f, ink)
        }
    }
}
