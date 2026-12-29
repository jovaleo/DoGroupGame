package com.jovaleo.dogroupgame.core

object Colori {
    val INCHIOSTRO = 0xFF1B1730.toInt()
    val BIANCO = 0xFFFFFFFF.toInt()
    val GRIGIO = 0xFF5A5570.toInt()
    val VELO = 0xB31B1730.toInt()
    val CREMA = 0xFFFFE9A6.toInt()

    /** Uno scuro un po' più chiaro dell'inchiostro, per i riquadri che ci stanno sopra. */
    val NOTTE = 0xFF3F3862.toInt()

    /** Il verde del via: più acceso di quello di Fiore, che altrimenti lo vedrebbe peggio degli altri. */
    val SEGNALE = 0xFF3DDB6E.toInt()

    val BLU = 0xFF2B50E0.toInt()
    val BLU_CHIARO = 0xFFC3D0FF.toInt()
    val BLU_SCURO = 0xFF1D39AD.toInt()

    /** Un blu che si legge anche sull'inchiostro. */
    val BLU_ACCESO = 0xFF4272FF.toInt()
    val ARANCIO = 0xFFFF7A33.toInt()
    val ARANCIO_CHIARO = 0xFFFFE2D0.toInt()
    val ARANCIO_SCURO = 0xFFD9571A.toInt()
    val GIALLO = 0xFFFFCB3D.toInt()
    val GIALLO_CHIARO = 0xFFFFF3CC.toInt()
    val GIALLO_SCURO = 0xFFE0A416.toInt()
    val VERDE = 0xFF12B39A.toInt()
    val VERDE_CHIARO = 0xFFC6F3EA.toInt()
    val VERDE_SCURO = 0xFF0B8A77.toInt()
    val ROSA = 0xFFFF9EC4.toInt()
    val ROSA_CHIARO = 0xFFFFE6F0.toInt()
    val ROSA_SCURO = 0xFFDB6B97.toInt()
    val VIOLA = 0xFF8A5BEF.toInt()
    val VIOLA_CHIARO = 0xFFE3D8FF.toInt()
    val VIOLA_SCURO = 0xFF6A3FCB.toInt()

    /** Il campo da bocce. */
    val SABBIA = 0xFFE9CB8B.toInt()
    val SABBIA_SCURA = 0xFFCAA354.toInt()

    /** Lo stesso colore, più o meno trasparente: [quanto] va da 0 a 1. */
    fun velato(colore: Int, quanto: Float): Int =
        (colore and 0x00FFFFFF) or ((quanto.coerceIn(0f, 1f) * 255).toInt() shl 24)
}
