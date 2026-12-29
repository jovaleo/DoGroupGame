package com.jovaleo.dogroupgame.core

/**
 * I giocatori, nell'ordine in cui siedono: chi gioca in quattro usa i primi quattro.
 * Ognuno si riconosce dal colore e anche dalla forma, per chi distingue male i colori.
 */
enum class Giocatore(
    val nome: String,
    val colore: Int,
    val chiaro: Int,
    val scuro: Int,
    /** Colore delle scritte sopra [colore]. */
    val scritte: Int,
    svg: String,
    private val occhi: Float = 46f,
) {
    TONDO(
        "Tondo", Colori.BLU, Colori.BLU_CHIARO, Colori.BLU_SCURO, Colori.BIANCO,
        "M50 6a44 44 0 1 1 0 88a44 44 0 1 1 0-88z",
    ),
    SPIGOLO(
        "Spigolo", Colori.ARANCIO, Colori.ARANCIO_CHIARO, Colori.ARANCIO_SCURO, Colori.INCHIOSTRO,
        "M50 8c5 0 9 3 12 8l31 56c5 9-1 20-12 20H19C8 92 2 81 7 72l31-56c3-5 7-8 12-8z", 60f,
    ),
    QUADRO(
        "Quadro", Colori.GIALLO, Colori.GIALLO_CHIARO, Colori.GIALLO_SCURO, Colori.INCHIOSTRO,
        "M24 9h52a15 15 0 0 1 15 15v52a15 15 0 0 1-15 15H24A15 15 0 0 1 9 76V24A15 15 0 0 1 24 9z",
    ),
    FIORE(
        "Fiore", Colori.VERDE, Colori.VERDE_CHIARO, Colori.VERDE_SCURO, Colori.INCHIOSTRO,
        "M50 22a22 22 0 1 1 28 28a22 22 0 1 1-28 28a22 22 0 1 1-28-28a22 22 0 1 1 28-28z",
    ),
    DUNA(
        "Duna", Colori.ROSA, Colori.ROSA_CHIARO, Colori.ROSA_SCURO, Colori.INCHIOSTRO,
        "M6 60a44 44 0 0 1 88 0c0 14-7 24-20 24H26C13 84 6 74 6 60z", 54f,
    ),
    BULLONE(
        "Bullone", Colori.VIOLA, Colori.VIOLA_CHIARO, Colori.VIOLA_SCURO, Colori.BIANCO,
        "M33 9h34q6 0 9 5l18 31q3 5 0 10L76 86q-3 5-9 5H33q-6 0-9-5L6 55q-3-5 0-10l18-31q3-5 9-5z",
    );

    val forma: Tracciato = Tracciato.da(svg)

    internal fun faccia(tela: Tela, chiara: Boolean, umore: Umore) {
        val ink = Colori.INCHIOSTRO
        if (umore == Umore.FURBO) {
            tela.con(50f, occhi) {
                tela.forma(MASCHERA, ink)
                for (x in OCCHI) {
                    tela.rettangolo(x - 58, -4f, 16f, 13f, 6.5f, Colori.BIANCO)
                    tela.cerchio(x - 47, 2.5f, 4.5f, ink)
                }
            }
            return
        }
        when (umore) {
            Umore.FUORI -> for (x in OCCHI) {
                tela.linea(x - 7, occhi - 7, x + 7, occhi + 7, 6f, ink)
                tela.linea(x + 7, occhi - 7, x - 7, occhi + 7, 6f, ink)
            }
            Umore.BEATO -> for (x in OCCHI) tela.con(x - 7, occhi) { tela.contorno(ARCO, 5f, ink) }
            else -> if (chiara) {
                for (x in OCCHI) tela.rettangolo(x - 5, occhi - 7, 10f, 14f, 5f, ink)
            } else {
                for (x in OCCHI) {
                    val fuori = if (x < 50) -1f else 1f
                    tela.rettangolo(x + fuori - 10, occhi - 12, 20f, 24f, 10f, Colori.BIANCO)
                    tela.cerchio(x - fuori, occhi + 2, 6f, ink)
                }
            }
        }
        if (!chiara && umore == Umore.CALMO) return
        when (umore) {
            Umore.CALMO, Umore.BEATO -> tela.con(42f, occhi + 14) { tela.contorno(SORRISO, 4.5f, ink) }
            Umore.FELICE -> tela.con(38f, occhi + 13) { tela.forma(RISATA, ink); tela.contorno(RISATA, 4.5f, ink) }
            Umore.ZITTO -> tela.linea(43f, occhi + 17, 57f, occhi + 17, 5f, ink)
            Umore.STUPITO, Umore.FUORI -> tela.rettangolo(44f, occhi + 13, 12f, 13f, 6f, ink)
            Umore.FURBO -> Unit
        }
    }

    private companion object {
        val OCCHI = floatArrayOf(37f, 63f)
        val ARCO = Tracciato.da("M0 0q7 6 14 0")
        val SORRISO = Tracciato.da("M0 0q8 7 16 0")
        val RISATA = Tracciato.da("M0 0q12 15 24 0z")
        val MASCHERA = Tracciato.da("M-30-11Q0-5 30-11L35 7Q19 22 7 10Q0 5-7 10Q-19 22-35 7z")
    }
}

/** La faccia che fa un giocatore. Quello [FURBO] ha la maschera. */
enum class Umore { CALMO, FELICE, BEATO, ZITTO, STUPITO, FUORI, FURBO }

/**
 * Disegna un giocatore largo [lato], centrato in un punto.
 * Si usa [chiara] sopra il suo stesso colore, dove quella normale non si vedrebbe.
 */
fun Tela.pedina(
    g: Giocatore, cx: Float, cy: Float, lato: Float,
    chiara: Boolean = false, gradi: Float = 0f, umore: Umore = Umore.CALMO, ombra: Boolean = false,
) = con(cx, cy, gradi, lato / 100f) {
    con(-50f, -50f) {
        if (ombra) con(5f, 7f) { forma(g.forma, g.scuro) }
        forma(g.forma, if (chiara) g.chiaro else g.colore)
        g.faccia(this, chiara, umore)
    }
}
