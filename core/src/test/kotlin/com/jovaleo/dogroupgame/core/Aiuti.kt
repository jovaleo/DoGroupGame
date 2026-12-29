package com.jovaleo.dogroupgame.core

import org.junit.Assert.assertTrue
import java.io.File
import javax.imageio.ImageIO

// Quello che serve a tutte le prove che giocano con le dita e guardano le schermate.

const val ISTANTE = 1 / 60f

val TELEFONO = Misure(390f, 844f)
val FORMATI = mapOf(
    "telefono" to TELEFONO,
    "corto" to Misure(390f, 760f, sopra = 24f),
    "lungo" to Misure(390f, 890f, sopra = 40f, sotto = 24f),
    "tablet" to Misure(507f, 760f),
    "orizzontale" to Misure(1216f, 760f),
)

fun Tavolo.passa(secondi: Float) = repeat((secondi / ISTANTE).toInt()) { avanza(ISTANTE) }

fun Tavolo.tocca(x: Float, y: Float, dito: Int = 0) {
    giu(dito, x, y)
    su(dito, x, y)
}

/**
 * Disegna la schermata, controlla che le scritte ci stiano e salva l'immagine in `core/build/schermate`.
 * Se la schermata [scorre], in alto e in basso le scritte possono uscire.
 */
fun Tavolo.foto(nome: String, scorre: Boolean = false): TelaImmagine {
    val tela = TelaImmagine(misure)
    disegna(tela)
    tela.controlla(misure, nome, scorre)
    val file = File("build/schermate/$nome.png")
    file.parentFile.mkdirs()
    ImageIO.write(tela.immagine, "png", file)
    return tela
}

/** Le scritte di una schermata non escono dallo schermo. */
fun TelaScritte.controlla(misure: Misure, nome: String, scorre: Boolean = false) {
    for (s in scritte) {
        val dentro = s.area.minX >= -0.5 && s.area.maxX <= misure.l + 0.5 &&
            (scorre || s.area.minY >= -0.5 && s.area.maxY <= misure.a + 0.5)
        assertTrue("$nome: «${s.testo}» esce dallo schermo (${s.area})", dentro)
    }
}

fun Tavolo.legge(testo: String) = TelaScritte().also { disegna(it) }.scritte.firstOrNull { it.testo == testo }

fun Tavolo.scritte() = TelaScritte().also { disegna(it) }.scritte.map { it.testo }

/** Tocca il centro di una scritta, come farebbe chi gioca. */
fun Tavolo.toccaScritta(testo: String) {
    val area = checkNotNull(legge(testo)) { "Non c'è «$testo»" }.area
    tocca(area.centerX.toFloat(), area.centerY.toFloat())
}

/** Trascina l'elenco verso l'alto finché una scritta non si vede tutta. */
fun Tavolo.scorriFinoA(testo: String) {
    repeat(60) {
        val area = legge(testo)?.area
        if (area != null && area.minY > 0 && area.maxY < misure.a) return
        giu(0, misure.l / 2, misure.a * 0.8f)
        muovi(0, misure.l / 2, misure.a * 0.8f - 80)
        su(0, misure.l / 2, misure.a * 0.8f - 80)
    }
    error("«$testo» non c'è, nemmeno scorrendo")
}

fun Tavolo.siedono() {
    zone(giocatori, misure.l, misure.a).forEachIndexed { i, z -> giu(i, z.cx, z.cy) }
    passa(1f)
    zone(giocatori, misure.l, misure.a).forEachIndexed { i, z -> su(i, z.cx, z.cy) }
}

fun Tavolo.finoA(testo: String) {
    repeat(600) { if (legge(testo) == null) avanza(ISTANTE) else return }
    error("Non esce mai «$testo»")
}
