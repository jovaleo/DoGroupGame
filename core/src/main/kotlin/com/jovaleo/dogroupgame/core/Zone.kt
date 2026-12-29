package com.jovaleo.dogroupgame.core

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class Punto(val x: Float, val y: Float)

/** Quanto è grande lo schermo, e quanto ne coprono in alto e in basso fotocamera e barre. */
data class Misure(val l: Float, val a: Float, val sopra: Float = 0f, val sotto: Float = 0f)

/**
 * La parte di schermo di un giocatore. Il telefono sta sul tavolo: [gradi] dice da che lato
 * lo guarda chi gioca lì, e nella zona tutto si disegna dritto per lui.
 */
data class Zona(val giocatore: Giocatore, val x: Float, val y: Float, val l: Float, val a: Float, val gradi: Int) {
    val cx get() = x + l / 2
    val cy get() = y + a / 2

    /** Larghezza e altezza come le vede chi gioca qui. */
    val larghezza get() = if (gradi % 180 == 0) l else a
    val altezza get() = if (gradi % 180 == 0) a else l

    fun contiene(px: Float, py: Float) = px >= x && px < x + l && py >= y && py < y + a

    /** Da un punto dello schermo al punto della zona, visto da chi gioca qui. */
    fun locale(px: Float, py: Float): Punto {
        val r = -gradi * PI.toFloat() / 180
        val dx = px - cx
        val dy = py - cy
        return Punto(dx * cos(r) - dy * sin(r) + larghezza / 2, dx * sin(r) + dy * cos(r) + altezza / 2)
    }
}

/** Disegna in una zona, con l'origine nell'angolo in alto a sinistra di chi gioca lì. */
inline fun Tela.inZona(z: Zona, disegno: () -> Unit) =
    con(z.cx, z.cy, z.gradi.toFloat()) { con(-z.larghezza / 2, -z.altezza / 2, disegno = disegno) }

/**
 * Divide lo schermo tra i giocatori. Fino a quattro stanno sui due lati opposti;
 * in cinque o sei due giocano dai lati lunghi.
 */
fun zone(giocatori: Int, l: Float, a: Float): List<Zona> {
    val file = when (giocatori) {
        2 -> listOf(1, 1)
        3 -> listOf(2, 1)
        4 -> listOf(2, 2)
        5 -> listOf(2, 2, 1)
        6 -> listOf(2, 2, 2)
        else -> error("I giocatori vanno da 2 a 6, non $giocatori")
    }
    val alta = a / file.size
    val zone = mutableListOf<Zona>()
    file.forEachIndexed { fila, quanti ->
        val mezzo = file.size == 3 && fila == 1
        repeat(quanti) { colonna ->
            val gradi = when {
                mezzo -> if (colonna == 0) 90 else -90
                fila == 0 -> 180
                else -> 0
            }
            val larga = l / quanti
            zone += Zona(Giocatore.entries[zone.size], colonna * larga, fila * alta, larga, alta, gradi)
        }
    }
    return zone
}
