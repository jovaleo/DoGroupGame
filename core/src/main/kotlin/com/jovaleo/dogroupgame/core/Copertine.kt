package com.jovaleo.dogroupgame.core

import com.jovaleo.dogroupgame.core.giochi.Simbolo

const val COPERTINA_L = 169f
const val COPERTINA_A = 104f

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

private val PEDANA = Tracciato.da("M14 55A70 49 0 0 1 154 55A70 49 0 0 1 14 55z")
private val ORLO = Tracciato.da("M21 55A63 42.5 0 0 1 147 55A63 42.5 0 0 1 21 55z")

private val SALTO = Tracciato.da("M22 77Q36 32 80 30Q112 32 122 71")

private val RIGA = Tracciato.da("M-20 9A26 26 0 0 0 20 9")
private val LUCE = Tracciato.da("M-14-9A17 17 0 0 1 -4-16")

private val BICCHIERE = Tracciato.da("M-32-33H32L24 34H-24z")
private val FASCIA = Tracciato.da("M-30.8-23H30.8L29.4-11H-29.4z")

private val STRADA_CHIARA = 0xFFECE8F4.toInt()
private val STRADA_SCURA = 0xFFB3AEC5.toInt()
private val PUNTI_DEL_LUDO = listOf(
    75 to 10, 93 to 10, 75 to 26, 93 to 78, 75 to 94, 93 to 94, 14 to 44, 32 to 44, 50 to 44, 14 to 60, 155 to 44, 119 to 60, 137 to 60,
).map { (x, y) -> Punto(x.toFloat(), y.toFloat()) }

private val GAGLIARDETTO = Tracciato.da("M56 58H82L69 87z")

private class Giro(val colore: Int, val scuro: Int, vararg punti: Punto) {
    val punti = punti.asList()
}

private val GIRI_DELLE_SCIE = listOf(
    Giro(Colori.BLU, Colori.BLU_SCURO, Punto(0f, 22f), Punto(50f, 22f), Punto(50f, 50f), Punto(86f, 50f)),
    Giro(Colori.ARANCIO, Colori.ARANCIO_SCURO, Punto(169f, 18f), Punto(131f, 18f), Punto(131f, 62f), Punto(96f, 62f), Punto(96f, 30f)),
    Giro(Colori.GIALLO, Colori.GIALLO_SCURO, Punto(0f, 86f), Punto(70f, 86f), Punto(70f, 70f), Punto(106f, 70f)),
    Giro(Colori.VERDE, Colori.VERDE_SCURO, Punto(169f, 84f), Punto(124f, 84f)),
)

/** Copre di bianco quello che esce dagli angoli tondi, perché su una [Tela] non si può ritagliare. */
private val CORNICE = Tracciato.da(
    "M-6-6H175V110H-6z M18 0A18 18 0 0 0 0 18V86A18 18 0 0 0 18 104H151A18 18 0 0 0 169 86V18A18 18 0 0 0 151 0z",
)

private inline fun Tela.incorniciata(fondo: Int, disegno: () -> Unit) {
    rettangolo(0f, 0f, COPERTINA_L, COPERTINA_A, 0f, fondo)
    disegno()
    forma(CORNICE, Colori.BIANCO)
}

/** Il disegno di un gioco nell'elenco, in un rettangolo di 169 per 104. */
fun Tela.copertina(gioco: Gioco) {
    val ink = Colori.INCHIOSTRO
    when (gioco) {
        Gioco.RIFLESSI -> incorniciata(ink) {
            for (x in listOf(14f, 87f)) for (y in listOf(12f, 55f)) rettangolo(x, y, 68f, 38f, 9f, Colori.NOTTE)
            rettangolo(87f, 55f, 68f, 38f, 9f, Colori.SEGNALE)
            anello(121f, 74f, 14.5f, 3f, ink)
            cerchio(121f, 74f, 9f, ink)
        }
        Gioco.STELLA -> incorniciata(Colori.GIALLO) {
            for (y in listOf(24f, 52f, 80f)) linea(34f, y, 95f, y, 5f, ink, 12f)
            pedina(Giocatore.TONDO, 35f, 23f, 30f)
            pedina(Giocatore.SPIGOLO, 81f, 51f, 30f)
            pedina(Giocatore.FIORE, 55f, 80f, 30f)
            stella(133f, 53f, 30f, ink, 8f)
        }
        Gioco.SUMO -> incorniciata(Colori.VERDE) {
            con(0f, 5f) { forma(PEDANA, Colori.VERDE_SCURO) }
            forma(PEDANA, Colori.GIALLO_CHIARO)
            contorno(ORLO, 4f, Colori.ARANCIO)
            pedina(Giocatore.TONDO, 66f, 49f, 48f)
            pedina(Giocatore.QUADRO, 104f, 54f, 48f, gradi = 12f)
        }
        Gioco.SALTA -> incorniciata(Colori.BLU) {
            rettangolo(0f, 84f, COPERTINA_L, 20f, 0f, Colori.BLU_SCURO)
            contorno(SALTO, 4f, Colori.BLU_CHIARO, 9f)
            rettangolo(78f, 57f, 22f, 27f, 3f, Colori.ARANCIO)
            rettangolo(134f, 65f, 19f, 19f, 3f, Colori.ARANCIO)
            pedina(Giocatore.QUADRO, 80f, 30f, 44f, gradi = 12f)
        }
        Gioco.FUNE -> incorniciata(Colori.ROSA) {
            for (i in 0..6) rettangolo(82f, i * 16f, 4f, 8f, 2f, Colori.BIANCO)
            linea(33f, 58f, 136f, 58f, 5.5f, Colori.INCHIOSTRO)
            forma(GAGLIARDETTO, Colori.ARANCIO_SCURO)
            pedina(Giocatore.TONDO, 33f, 55f, 50f, gradi = -8f)
            pedina(Giocatore.SPIGOLO, 136f, 54f, 50f, gradi = 10f)
        }
        Gioco.QUIZ -> incorniciata(Colori.VIOLA_SCURO) {
            for (g in 0..3) cerchio(if (g % 2 == 0) 17f else 152f, if (g < 2) 17f else 87f, 22.5f, Giocatore.entries[g].colore)
            scritta("?", 84f, 50f, 78f, Colori.BIANCO, Carattere.TITOLO)
        }
        Gioco.SIMBOLO -> incorniciata(Colori.CREMA) {
            val sei = listOf(Simbolo.LUNA, Simbolo.CUORE, Simbolo.GOCCIA, Simbolo.FULMINE, Simbolo.OMBRELLO, Simbolo.CASA)
            cerchio(84f, 78f, 22f, Colori.ARANCIO)
            sei.forEachIndexed { i, s -> simbolo(s, 34f + i % 3 * 50, if (i < 3) 27f else 78f, 32f, ink) }
        }
        Gioco.CALCOLO -> incorniciata(Colori.ARANCIO) {
            scritta("7×8", 84f, 35f, 46f, ink, Carattere.TITOLO)
            for ((i, n) in listOf("54", "56", "63").withIndex()) {
                val x = 16f + i * 48
                rettangolo(x, 64f, 42f, 28f, 8f, if (n == "56") ink else Colori.BIANCO)
                scritta(n, x + 21, 78f, 18f, if (n == "56") Colori.BIANCO else ink)
            }
        }
        Gioco.COLORE -> incorniciata(ink) { scritta("blu", 84f, 47f, 62f, Colori.GIALLO, Carattere.TITOLO) }
        Gioco.SCIE -> incorniciata(Colori.BLU_CHIARO) {
            for (g in GIRI_DELLE_SCIE) {
                for ((da, a) in g.punti.zipWithNext()) linea(da.x, da.y, a.x, a.y, 8f, g.colore)
                g.punti.last().let { cerchio(it.x, it.y, 8f, g.scuro) }
            }
        }
        Gioco.RACCHETTE -> incorniciata(Colori.ROSA) {
            for (i in 0..10) rettangolo(i * 16f, 50f, 8f, 4f, 0f, Colori.BIANCO)
            rettangolo(16f, 12f, 50f, 13f, 6.5f, Colori.BLU)
            rettangolo(104f, 12f, 50f, 13f, 6.5f, Colori.ARANCIO_SCURO)
            rettangolo(34f, 80f, 50f, 13f, 6.5f, Colori.GIALLO)
            rettangolo(108f, 80f, 50f, 13f, 6.5f, Colori.VERDE_SCURO)
            linea(58f, 74f, 100f, 43f, 5f, ink, 11f)
            cerchio(112f, 35f, 11f, Colori.BIANCO)
        }
        Gioco.HOCKEY -> incorniciata(Colori.VERDE_CHIARO) {
            rettangolo(82f, 0f, 4f, COPERTINA_A, 0f, Colori.VERDE_SCURO)
            anello(84f, 52f, 24f, 4f, Colori.VERDE_SCURO)
            rettangolo(0f, 28f, 12f, 48f, 0f, Colori.INCHIOSTRO)
            rettangolo(COPERTINA_L - 12, 28f, 12f, 48f, 0f, Colori.INCHIOSTRO)
            for ((x, y, g) in listOf(Triple(42f, 62f, Giocatore.TONDO), Triple(130f, 40f, Giocatore.SPIGOLO))) {
                cerchio(x, y + 4, 18f, g.scuro)
                cerchio(x, y, 18f, g.colore)
                cerchio(x, y, 7f, g.chiaro)
            }
            cerchio(78f, 46f, 10f, Colori.INCHIOSTRO)
        }
        Gioco.CINQUE -> incorniciata(Colori.ARANCIO) {
            rettangolo(77f, 4f, 14f, 16f, 3f, ink)
            cerchio(84f, 58f, 42f, ink)
            cerchio(84f, 58f, 34f, Colori.BIANCO)
            linea(84f, 58f, 84f, 34f, 6f, ink)
            linea(84f, 58f, 101f, 68f, 6f, Colori.ARANCIO)
            cerchio(84f, 58f, 6f, ink)
        }
        Gioco.QUADRATINI -> incorniciata(Colori.BLU_CHIARO) {
            fun x(c: Int) = 24f + c * 30
            fun y(r: Int) = 22f + r * 30
            rettangolo(x(1), y(0), 30f, 30f, 0f, Colori.GIALLO)
            rettangolo(x(2), y(0), 30f, 30f, 0f, Colori.BLU)
            rettangolo(x(2), y(1), 30f, 30f, 0f, Colori.ARANCIO)
            for ((r, c) in listOf(0 to 0, 0 to 1, 0 to 2, 1 to 1, 1 to 2, 1 to 3, 2 to 2)) linea(x(c), y(r), x(c + 1), y(r), 5f, ink)
            for ((r, c) in listOf(0 to 0, 0 to 1, 0 to 2, 0 to 3, 1 to 1, 1 to 2, 1 to 3)) linea(x(c), y(r), x(c), y(r + 1), 5f, ink)
            for (r in 0..2) for (c in 0..4) cerchio(x(c), y(r), 5f, ink)
        }
        Gioco.LUDO -> incorniciata(STRADA_CHIARA) {
            for ((x, y) in PUNTI_DEL_LUDO) cerchio(x, y, 6f, STRADA_SCURA)
            for ((i, colore) in listOf(Colori.BLU, Colori.ARANCIO, Colori.GIALLO, Colori.VERDE).withIndex()) {
                rettangolo(if (i % 2 == 0) -1f else 103f, if (i < 2) -1f else 69f, 67f, 36f, 0f, colore)
            }
            dado(5, 84.5f, 52f, 35f, ink, Colori.BIANCO)
        }
        Gioco.COPPIE -> incorniciata(Colori.VERDE) {
            for ((x, gradi) in listOf(50f to -8f, 119f to 8f)) con(x, 50f, gradi) {
                rettangolo(-25f, -30f, 50f, 68f, 9f, Colori.VERDE_SCURO)
                rettangolo(-25f, -34f, 50f, 68f, 9f, Colori.BIANCO)
                simbolo(Simbolo.CUORE, 0f, 0f, 34f, Colori.ARANCIO)
            }
        }
        Gioco.BOCCE -> incorniciata(Colori.SABBIA) {
            for ((x, y, r) in listOf(Triple(44f, 54f, 25f), Triple(124f, 36f, 21f), Triple(90f, 62f, 10f))) cerchio(x + 4, y + 6, r, Colori.SABBIA_SCURA)
            for ((x, y, g) in listOf(Triple(44f, 54f, Giocatore.TONDO), Triple(124f, 36f, Giocatore.SPIGOLO))) con(x, y, fattore = if (g == Giocatore.TONDO) 1f else 0.84f) {
                cerchio(0f, 0f, 25f, g.colore)
                contorno(RIGA, 4f, g.scuro)
                contorno(LUCE, 4f, g.chiaro)
            }
            cerchio(90f, 62f, 10f, Colori.BIANCO)
        }
        Gioco.IMPOSTORE -> incorniciata(Colori.BLU_CHIARO) {
            pedina(Giocatore.TONDO, 29f, 71f, 50f)
            pedina(Giocatore.QUADRO, 141f, 71f, 50f)
            pedina(Giocatore.SPIGOLO, 85f, 59f, 84f, umore = Umore.FURBO)
        }
        Gioco.DADI -> incorniciata(Colori.GIALLO) {
            rettangolo(0f, 86f, COPERTINA_L, 18f, 0f, Colori.GIALLO_SCURO)
            con(58f, 52f, -14f) {
                forma(BICCHIERE, ink)
                forma(FASCIA, Colori.ARANCIO)
            }
            dado(3, 125f, 69f, 37f, Colori.BIANCO, ink, 8f)
        }
    }
}

private val A_CASO = Tracciato.da("M34 33H56C78 33 82 71 104 71H120 M34 71H56C64 71 69 66 74 58 M90 47C94 38 98 33 108 33H120")
private val PUNTA = Tracciato.da("M0-12L17 0 0 12z")

/** L'ultima scheda dell'elenco: sceglie il telefono. */
fun Tela.copertinaACaso() = incorniciata(Colori.INCHIOSTRO) {
    contorno(A_CASO, 8f, Colori.BIANCO)
    for (y in listOf(33f, 71f)) con(120f, y) {
        forma(PUNTA, Colori.BIANCO)
        contorno(PUNTA, 4f, Colori.BIANCO)
    }
}
