package com.jovaleo.dogroupgame.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.imageio.ImageIO
import kotlin.random.Random

private const val ISTANTE = 1 / 60f

/**
 * Prova l'app come la userebbero le dita, e disegna ogni schermata in `core/build/schermate`:
 * si guardano lì, senza installare niente.
 */
class SchermateTest {
    private val telefono = Misure(390f, 844f)
    private val formati = mapOf(
        "telefono" to telefono,
        "corto" to Misure(390f, 760f, sopra = 24f),
        "lungo" to Misure(390f, 890f, sopra = 40f, sotto = 24f),
        "tablet" to Misure(507f, 760f),
        "orizzontale" to Misure(1216f, 760f),
    )

    private fun Tavolo.passa(secondi: Float) = repeat((secondi / ISTANTE).toInt()) { avanza(ISTANTE) }

    private fun Tavolo.tocca(x: Float, y: Float, dito: Int = 0) {
        giu(dito, x, y)
        su(dito, x, y)
    }

    /** Disegna la schermata, controlla che le scritte ci stiano e salva l'immagine. */
    private fun Tavolo.foto(nome: String): TelaImmagine {
        val tela = TelaImmagine(misure)
        disegna(tela)
        for (s in tela.scritte) {
            val dentro = s.area.minX >= -0.5 && s.area.minY >= -0.5 && s.area.maxX <= misure.l + 0.5 && s.area.maxY <= misure.a + 0.5
            assertTrue("$nome: «${s.testo}» esce dallo schermo (${s.area})", dentro)
        }
        val file = File("build/schermate/$nome.png")
        file.parentFile.mkdirs()
        ImageIO.write(tela.immagine, "png", file)
        return tela
    }

    private fun Tavolo.legge(testo: String) = TelaImmagine(misure, 1f).also { disegna(it) }.scritte.firstOrNull { it.testo == testo }

    private fun Tavolo.scritte() = TelaImmagine(misure, 1f).also { disegna(it) }.scritte.map { it.testo }

    /** Tocca il centro di una scritta, come farebbe chi gioca. */
    private fun Tavolo.toccaScritta(testo: String) {
        val area = checkNotNull(legge(testo)) { "Non c'è «$testo»" }.area
        tocca(area.centerX.toFloat(), area.centerY.toFloat())
    }

    private fun Tavolo.siedono() {
        zone(giocatori, misure.l, misure.a).forEachIndexed { i, z -> giu(i, z.cx, z.cy) }
        passa(1f)
        zone(giocatori, misure.l, misure.a).forEachIndexed { i, z -> su(i, z.cx, z.cy) }
    }

    @Test
    fun `ogni schermata si disegna in ogni formato e con ogni numero di giocatori`() {
        for ((formato, misure) in formati) for (n in 2..6) {
            fun nuovo() = Tavolo(Random(7), "1.0.1").apply { misura(misure); scegliGiocatori(n) }
            nuovo().foto("$formato/$n-inizio")
            nuovo().apply { vai(Elenco(this)) }.foto("$formato/$n-elenco")
            for (gioco in Gioco.entries.filter { n in it.giocatori }) {
                val nome = gioco.name.lowercase()
                if (gioco.modo == Modo.SCHERMO_DIVISO) nuovo().apply { vai(Posti(this, gioco)) }.foto("$formato/$n-$nome-posti")
                val tavolo = nuovo().apply { comincia(gioco) }
                tavolo.foto("$formato/$n-$nome-prima")
                tavolo.passa(2.5f)
                tavolo.foto("$formato/$n-$nome-durante")
                assertTrue(tavolo.indietro())
                tavolo.foto("$formato/$n-$nome-pausa")
            }
            val classifica = nuovo().apply { finita(Gioco.QUADRATINI, List(n) { (it * 3 % 5).toFloat() }); passa(0.2f) }
            classifica.foto("$formato/$n-classifica-prima")
            classifica.passa(1f)
            classifica.foto("$formato/$n-classifica")
            nuovo().apply { finita(Gioco.STELLA, List(n) { 1f }); passa(1f) }.foto("$formato/$n-pari")
            nuovo().apply { vai(Informazioni(this)) }.foto("$formato/$n-informazioni")
        }
    }

    @Test
    fun `dall'inizio a un gioco e ritorno, toccando i pulsanti`() {
        val tavolo = Tavolo(Random(7)).apply { misura(telefono) }
        tavolo.toccaScritta("2")
        assertEquals(2, tavolo.giocatori)
        tavolo.toccaScritta("4")
        tavolo.toccaScritta("Scegli tra 4 giochi")
        tavolo.toccaScritta("Un, due, tre, stella")
        assertTrue(tavolo.schermata is Posti)
        tavolo.siedono()
        assertTrue(tavolo.schermata is Partita)
        assertTrue(tavolo.indietro())
        tavolo.toccaScritta("Riprendi")
        assertTrue(tavolo.schermata is Partita)
        tavolo.indietro()
        tavolo.toccaScritta("Esci dal gioco")
        assertTrue(tavolo.schermata is Elenco)
        assertTrue(tavolo.indietro())
        assertFalse("dalla prima schermata si esce dall'app", tavolo.indietro())
    }

    @Test
    fun `un gioco non adatto a quanti siete non parte`() {
        val tavolo = Tavolo(Random(7)).apply { misura(telefono); scegliGiocatori(3) }
        tavolo.vai(Elenco(tavolo))
        tavolo.toccaScritta("Racchette")
        assertTrue(tavolo.schermata is Elenco)
        tavolo.toccaScritta("Quadratini")
        assertTrue(tavolo.schermata is Partita)
    }

    @Test
    fun `se uno stacca il dito prima del via si aspetta ancora`() {
        val tavolo = Tavolo(Random(7)).apply { misura(telefono); prepara(Gioco.SIMBOLO) }
        val zone = zone(4, 390f, 844f)
        for (i in 0..3) tavolo.giu(i, zone[i].cx, zone[i].cy)
        tavolo.passa(0.5f)
        tavolo.su(2, zone[2].cx, zone[2].cy)
        tavolo.passa(2f)
        assertTrue(tavolo.schermata is Posti)
        tavolo.giu(7, zone[2].cx, zone[2].cy)
        tavolo.passa(1f)
        assertTrue(tavolo.schermata is Partita)
    }

    @Test
    fun `chi tiene il dito da quando ha preso posto gioca senza staccarlo`() {
        fun seduti(gioco: Gioco) = Tavolo(Random(7)).apply {
            misura(telefono)
            prepara(gioco)
            zone(giocatori, misure.l, misure.a).forEachIndexed { i, z -> giu(i, z.cx, z.cy) }
            passa(1f)
            assertTrue(schermata is Partita)
        }
        val stella = seduti(Gioco.STELLA)
        stella.passa(1.5f)
        assertEquals(4, stella.scritte().count { it == "Vai!" })
        stella.indietro()
        assertTrue(stella.indietro())
        assertEquals("dopo la pausa le dita ci sono ancora", 4, stella.scritte().count { it == "Vai!" })
        // Qui invece un dito fermo su una carta non è una risposta.
        val simbolo = seduti(Gioco.SIMBOLO)
        simbolo.passa(3f)
        assertEquals(0, simbolo.scritte().count { it == "Sbagliato" || it == "Preso!" })
    }

    @Test
    fun `chi si muove con la stella vede da dove è tornato`() {
        for ((formato, misure) in formati) for (n in 2..4) {
            val tavolo = Tavolo(Random(7)).apply { misura(misure); scegliGiocatori(n); comincia(Gioco.STELLA) }
            val zone = zone(n, misure.l, misure.a)
            // La prima volta tutti rispettano la stella, la seconda nessuno stacca il dito.
            repeat(2) { giro ->
                tavolo.finoA("Via!")
                zone.forEachIndexed { i, z -> tavolo.giu(i, z.cx, z.cy) }
                tavolo.finoA("Stella!")
                if (giro == 0) zone.forEachIndexed { i, z -> tavolo.su(i, z.cx, z.cy) }
            }
            tavolo.finoA("Ti sei mosso:")
            assertEquals(n, tavolo.scritte().count { it == "Ti sei mosso:" })
            tavolo.foto("$formato/$n-stella-tornato")
        }
    }

    private fun Tavolo.finoA(testo: String) {
        repeat(600) { if (legge(testo) == null) avanza(ISTANTE) else return }
        error("Non esce mai «$testo»")
    }

    @Test
    fun `dita a caso, pause e giri di schermo non rompono nessun gioco`() {
        for (gioco in Gioco.entries) for (n in gioco.giocatori) {
            val caso = Random(n)
            val tavolo = Tavolo(caso).apply { misura(telefono) }
            repeat(4000) {
                val dito = caso.nextInt(6)
                val x = caso.nextFloat() * tavolo.misure.l
                val y = caso.nextFloat() * tavolo.misure.a
                when (caso.nextInt(100)) {
                    0 -> tavolo.indietro()
                    1 -> tavolo.sospendi()
                    2 -> tavolo.staccaDita()
                    3 -> tavolo.misura(formati.values.random(caso))
                    in 4..34 -> tavolo.giu(dito, x, y)
                    in 35..54 -> tavolo.muovi(dito, x, y)
                    in 55..74 -> tavolo.su(dito, x, y)
                    else -> tavolo.passa(0.1f)
                }
                tavolo.disegna(TelaVuota)
                if (tavolo.schermata !is Partita && caso.nextInt(30) == 0) {
                    tavolo.scegliGiocatori(n)
                    tavolo.comincia(gioco)
                }
            }
        }
    }

    @Test
    fun `se l'app va in secondo piano la partita aspetta in pausa`() {
        val tavolo = Tavolo(Random(7)).apply { misura(telefono); comincia(Gioco.STELLA) }
        val partita = tavolo.schermata
        tavolo.giu(0, 100f, 700f)
        tavolo.sospendi()
        assertTrue(tavolo.schermata is Pausa)
        tavolo.toccaScritta("Riprendi")
        assertTrue(tavolo.schermata === partita)
        tavolo.vai(Posti(tavolo, Gioco.STELLA))
        tavolo.sospendi()
        assertTrue(tavolo.schermata is Posti)
    }

    @Test
    fun `una partita a Quadratini con le dita finisce in classifica`() {
        for (n in listOf(2, 5)) for (misure in formati.values) {
            val caso = Random(n)
            val tavolo = Tavolo(Random(7)).apply { misura(misure); scegliGiocatori(n); comincia(Gioco.QUADRATINI) }
            var tocchi = 0
            while (tavolo.schermata is Partita && tocchi++ < 20000) {
                val x = caso.nextFloat() * misure.l
                // Sopra al pulsante per annullare, che altrimenti disferebbe il gioco.
                val y = caso.nextFloat() * (misure.a - misure.sotto - 90)
                tavolo.tocca(x, y)
                tavolo.passa(0.05f)
            }
            assertTrue("$n giocatori, $misure", tavolo.schermata is Classifica)
            assertEquals(1, tavolo.partite)
        }
    }

    @Test
    fun `una partita a Trova il simbolo con le dita finisce in classifica`() {
        val tavolo = Tavolo(Random(7)).apply { misura(telefono); comincia(Gioco.SIMBOLO) }
        val caso = Random(3)
        var tocchi = 0
        while (tavolo.schermata is Partita && tocchi++ < 20000) {
            tavolo.tocca(caso.nextFloat() * 390, caso.nextFloat() * 844)
            tavolo.passa(0.1f)
        }
        assertTrue(tavolo.schermata is Classifica)
        assertTrue(tavolo.punti.sum() in 3..6)
    }

    @Test
    fun `i punti si sommano e ripartono se cambia il numero di giocatori`() {
        val tavolo = Tavolo(Random(7)).apply { misura(telefono) }
        tavolo.finita(Gioco.STELLA, listOf(0.2f, 1f, 0.5f, 0f))
        tavolo.finita(Gioco.RACCHETTE, listOf(7f, 7f, 3f, 3f))
        assertEquals(listOf(3, 5, 2, 0), tavolo.punti)
        assertEquals(2, tavolo.partite)
        tavolo.scegliGiocatori(3)
        assertEquals(listOf(0, 0, 0), tavolo.punti)
    }

    /** Le immagini che si vedono nel LEGGIMI, a metà di una partita vera. */
    @Test
    fun `immagini per il LEGGIMI`() {
        val inizio = Tavolo(Random(4)).apply { misura(telefono) }
        inizio.foto("leggimi/inizio")
        inizio.apply { vai(Elenco(this)) }.foto("leggimi/elenco")
        inizio.apply { vai(Posti(this, Gioco.STELLA)) }
        zone(4, 390f, 844f).take(3).forEachIndexed { i, z -> inizio.giu(i, z.cx, z.cy) }
        inizio.foto("leggimi/posti")

        val stella = Tavolo(Random(12)).apply { misura(telefono); comincia(Gioco.STELLA) }
        val zone = zone(4, 390f, 844f)
        // Ognuno gioca a modo suo, e uno si fa sorprendere dalla terza stella.
        val prudenza = listOf(3, 1, 0, 2)
        var stelle = 0
        var fermi = false
        for (passo in 0 until 60 * 30) {
            val via = stella.legge("Via!") != null
            if (stella.legge("Stella!") != null) {
                if (!fermi) stelle++
                fermi = true
                if (stella.legge("Ti sei mosso:") != null) break
                for (i in 0..3) if (i != 1 || stelle < 3) stella.su(i, zone[i].cx, zone[i].cy)
            } else if (via) {
                fermi = false
                for (i in 0..3) if (passo % 4 >= prudenza[i]) stella.giu(i, zone[i].cx, zone[i].cy) else stella.su(i, zone[i].cx, zone[i].cy)
                stella.giu(1, zone[1].cx, zone[1].cy)
            }
            stella.avanza(ISTANTE)
        }
        stella.passa(0.3f)
        stella.foto("leggimi/stella")

        // Si tiene l'ultima immagine in cui qualcuno ha preso il simbolo, prima di quella che fa vincere.
        val simbolo = Tavolo(Random(5)).apply { misura(telefono); comincia(Gioco.SIMBOLO) }
        val caso = Random(9)
        var tocchi = 0
        while (simbolo.legge("Vince!") == null) {
            check(tocchi++ < 5000 && simbolo.schermata is Partita) { "Nessuno trova il simbolo" }
            simbolo.tocca(caso.nextFloat() * 390, caso.nextFloat() * 844)
            if (simbolo.legge("Preso!") != null) {
                simbolo.foto("leggimi/simbolo")
                simbolo.passa(1.7f)
            }
            simbolo.passa(0.05f)
        }

        val racchette = Tavolo(Random(6)).apply { misura(telefono); comincia(Gioco.RACCHETTE) }
        for (i in 0..3) racchette.giu(i, zone[i].cx, zone[i].cy)
        repeat(60 * 40) { p ->
            for (i in 0..3) racchette.muovi(i, zone[i].cx + 60 * kotlin.math.sin(p / 40f + i), zone[i].cy)
            racchette.avanza(ISTANTE)
        }
        racchette.foto("leggimi/racchette")

        val quadratini = Tavolo(Random(8)).apply { misura(telefono); comincia(Gioco.QUADRATINI) }
        repeat(170) { quadratini.tocca(caso.nextFloat() * 390, 170 + caso.nextFloat() * 350) }
        quadratini.foto("leggimi/quadratini")

        val fine = Tavolo(Random(8)).apply { misura(telefono) }
        listOf(listOf(2, 0, 3, 1), listOf(3, 1, 2, 0), listOf(1, 0, 3, 2), listOf(3, 0, 2, 1), listOf(0, 1, 3, 2)).forEach { giro ->
            fine.finita(Gioco.QUADRATINI, giro.map { it.toFloat() })
        }
        fine.passa(1f)
        fine.foto("leggimi/classifica")
    }
}
