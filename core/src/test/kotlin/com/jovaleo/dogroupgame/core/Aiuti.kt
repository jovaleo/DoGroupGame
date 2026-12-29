package com.jovaleo.dogroupgame.core

import org.junit.Assert.assertTrue
import java.io.File
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import kotlin.random.Random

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
    // Quelle dei tablet sono già grandi così.
    val tela = TelaImmagine(misure, ingrandita = if (misure.l > 400) 1f else 2f)
    disegna(tela)
    tela.controlla(misure, nome, scorre)
    val file = File("build/schermate/$nome.png")
    file.parentFile.mkdirs()
    // Le immagini sono centinaia: si stringono poco, così le prove durano meno.
    val penna = ImageIO.getImageWritersByFormatName("png").next()
    val poco = penna.defaultWriteParam.apply { compressionMode = ImageWriteParam.MODE_EXPLICIT; compressionQuality = 0.9f }
    ImageIO.createImageOutputStream(file.apply { delete() }).use {
        penna.output = it
        penna.write(null, IIOImage(tela.immagine, null, null), poco)
    }
    penna.dispose()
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

/** Nessuna scritta finisce sopra un'altra. */
fun TelaScritte.separate(nome: String) {
    for (i in scritte.indices) for (j in 0 until i) {
        val sopra = scritte[i].area.createIntersection(scritte[j].area)
        assertTrue("$nome: «${scritte[i].testo}» sta sopra «${scritte[j].testo}»", sopra.width <= 2 || sopra.height <= 2)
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

/** Un dito fa una cosa qualunque in un punto qualunque, oppure passa un momento. */
fun Tavolo.mossaACaso(caso: Random) {
    val dito = caso.nextInt(6)
    val x = caso.nextFloat() * misure.l
    val y = caso.nextFloat() * misure.a
    when (caso.nextInt(100)) {
        in 0..19 -> tocca(x, y, dito)
        in 20..39 -> giu(dito, x, y)
        in 40..54 -> muovi(dito, x, y)
        in 55..74 -> su(dito, x, y)
        else -> passa(0.1f)
    }
}

/** Una mossa a caso, tranne dove a caso non si finirebbe mai. */
fun Tavolo.mossa(gioco: Gioco, caso: Random) = when (gioco) {
    // Chi non si ferma con la stella torna sempre alla partenza.
    Gioco.STELLA -> {
        val via = legge("Via!") != null
        zone(giocatori, misure.l, misure.a).forEachIndexed { i, z -> if (via) giu(i, z.cx, z.cy) else su(i, z.cx, z.cy) }
        avanza(ISTANTE)
    }
    // Più in basso c'è il pulsante per annullare: a caso si disferebbe più di quanto si fa.
    Gioco.QUADRATINI -> tocca(caso.nextFloat() * misure.l, caso.nextFloat() * (misure.a - misure.sotto - 90))
    // Si tira il dado, poi si tocca il percorso finché non si trova una pedina.
    Gioco.LUDO -> {
        if (legge("Tira!") != null) toccaScritta("Tira!") else tocca(caso.nextFloat() * misure.l, misure.a * (0.2f + 0.8f * caso.nextFloat()))
        passa(0.3f)
    }
    Gioco.BOCCE -> {
        val x = caso.nextFloat() * misure.l
        val y = misure.a - misure.sotto - 100
        giu(0, x, y)
        repeat(5) {
            avanza(ISTANTE)
            muovi(0, x, y - (it + 1) * caso.nextFloat() * 60)
        }
        su(0, x, y - caso.nextFloat() * 300)
        passa(0.5f)
    }
    else -> if (gioco.modo == Modo.A_TURNO) toccoACaso(caso) else mossaACaso(caso)
}

/** Un tocco intero, su una scritta o in un punto qualunque: a turno si gioca così, con i pulsanti. */
fun Tavolo.toccoACaso(caso: Random) {
    val scritta = if (caso.nextBoolean()) TelaScritte().also { disegna(it) }.scritte.random(caso).area else null
    if (scritta != null) tocca(scritta.centerX.toFloat(), scritta.centerY.toFloat()) else tocca(caso.nextFloat() * misure.l, caso.nextFloat() * misure.a)
    passa(0.1f)
}

fun Tavolo.finoA(testo: String) {
    repeat(600) { if (legge(testo) == null) avanza(ISTANTE) else return }
    error("Non esce mai «$testo»")
}
