package com.jovaleo.dogroupgame.core

import com.jovaleo.dogroupgame.core.giochi.CalcoloLampo
import com.jovaleo.dogroupgame.core.giochi.ColoreGiusto
import com.jovaleo.dogroupgame.core.giochi.GaraDiCarte
import com.jovaleo.dogroupgame.core.giochi.Quadratini
import com.jovaleo.dogroupgame.core.giochi.Quadratini.Linea
import com.jovaleo.dogroupgame.core.giochi.Racchette
import com.jovaleo.dogroupgame.core.giochi.Riflessi
import com.jovaleo.dogroupgame.core.giochi.Stella
import com.jovaleo.dogroupgame.core.giochi.TrovaSimbolo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class EquitaTest {
    @Test
    fun `fino a quattro giocatori l'immagine comune è sempre di traverso`() {
        val caso = Random(1)
        for (n in 2..4) {
            val giri = List(2000) { Equita.giro(n, caso) }
            assertEquals(setOf(90f, 270f), giri.toSet())
            assertTrue(abs(giri.count { it == 90f } - 1000) < 120)
        }
    }

    @Test
    fun `in cinque o sei l'angolo è del tutto casuale`() {
        val caso = Random(1)
        val giri = List(4000) { Equita.giro(6, caso) }
        assertTrue(giri.toSet().size > 300)
        for (quarto in 0..3) assertTrue(abs(giri.count { it.toInt() / 90 == quarto } - 1000) < 150)
    }

    @Test
    fun `i punti sono quanti giocatori si battono`() {
        assertEquals(listOf(3, 1, 2, 0), Equita.punti(listOf(9f, 3f, 5f, 1f)))
        assertEquals("a pari merito gli stessi punti", listOf(2, 2, 0, 0), Equita.punti(listOf(7f, 7f, 4f, 4f)))
        assertEquals(listOf(0, 0, 0), Equita.punti(listOf(2f, 2f, 2f)))
    }
}

class ZoneTest {
    @Test
    fun `le zone coprono lo schermo senza sovrapporsi`() {
        for (n in 2..6) {
            val zone = zone(n, 390f, 844f)
            assertEquals(Giocatore.entries.take(n), zone.map { it.giocatore })
            for (x in 5..385 step 20) for (y in 5..840 step 20) {
                assertEquals("$n giocatori in $x,$y", 1, zone.count { it.contiene(x.toFloat(), y.toFloat()) })
            }
        }
    }

    @Test
    fun `ognuno vede la sua zona dritta, con il centro dello schermo in alto`() {
        for (n in 2..6) for (z in zone(n, 390f, 844f)) {
            val centro = z.locale(z.cx, z.cy)
            assertEquals(z.larghezza / 2, centro.x, 0.01f)
            assertEquals(z.altezza / 2, centro.y, 0.01f)
            assertTrue("$n: ${z.giocatore}", z.locale(195f, 422f).y < centro.y)
        }
    }
}

class RiflessiTest {
    private fun Riflessi.finoAlVerde(): Float {
        var secondi = 0f
        while (!verde || primi.isNotEmpty()) {
            avanza(ISTANTE)
            secondi += ISTANTE
            check(secondi < 20) { "Il verde non arriva" }
        }
        return secondi
    }

    @Test
    fun `prende il punto chi tocca per primo dopo il verde`() {
        val gara = Riflessi(3, Random(2))
        gara.finoAlVerde()
        repeat(12) { assertNull(gara.avanza(ISTANTE)) }
        gara.tocca(2)
        assertEquals(Riflessi.Evento.PRESO, gara.avanza(ISTANTE))
        gara.tocca(0)
        gara.avanza(ISTANTE)
        assertEquals(setOf(2), gara.primi)
        assertEquals(listOf(0, 0, 1), gara.punti.toList())
        assertEquals(0.2f, gara.tempo, 0.03f)
    }

    @Test
    fun `due dita nello stesso istante prendono il punto insieme`() {
        val gara = Riflessi(4, Random(2))
        gara.finoAlVerde()
        gara.tocca(3)
        gara.tocca(1)
        gara.avanza(ISTANTE)
        assertEquals(setOf(1, 3), gara.primi)
        assertEquals(listOf(0, 1, 0, 1), gara.punti.toList())
    }

    @Test
    fun `chi tocca troppo presto salta il turno, e se lo fanno tutti si ricomincia`() {
        val gara = Riflessi(2, Random(2))
        assertFalse("i tocchi del turno prima non contano", gara.tocca(0))
        repeat(40) { gara.avanza(ISTANTE) }
        assertTrue(gara.tocca(0))
        gara.finoAlVerde()
        gara.tocca(0)
        assertNull(gara.avanza(ISTANTE))
        gara.tocca(1)
        gara.avanza(ISTANTE)
        assertEquals(listOf(0, 1), gara.punti.toList())
        repeat(200) { if (gara.primi.isNotEmpty()) gara.avanza(ISTANTE) }
        assertFalse("nel turno nuovo gioca di nuovo", gara.fuori[0])
        repeat(40) { gara.avanza(ISTANTE) }
        gara.tocca(0)
        gara.tocca(1)
        assertTrue(gara.fuori.all { it })
        repeat(130) { gara.avanza(ISTANTE) }
        assertFalse(gara.verde)
        assertTrue(gara.fuori.none { it })
        assertEquals(listOf(0, 1), gara.punti.toList())
    }

    @Test
    fun `quando esce il verde non si indovina, e si vince a cinque`() {
        val gara = Riflessi(2, Random(4))
        val attese = mutableListOf<Float>()
        while (!gara.finita) {
            attese += gara.finoAlVerde()
            gara.tocca(1)
            gara.avanza(ISTANTE)
            if (gara.vincitori.isNotEmpty()) repeat(130) { gara.avanza(ISTANTE) }
        }
        assertEquals(listOf(1), gara.vincitori)
        assertEquals(5, gara.punti[1])
        assertTrue("$attese", attese.max() - attese.min() > 1)
        assertTrue("$attese", attese.min() > 1.5f)
    }
}

class StellaTest {
    private fun Stella.fino(via: Boolean) {
        repeat(2000) {
            if (this.via == via && iniziata) return
            avanza(ISTANTE)
        }
        error("La fase non cambia")
    }

    @Test
    fun `chi tiene premuto con la stella torna alla partenza, chi stacca resta dov'è`() {
        val gara = Stella(2, Random(3))
        gara.fino(via = true)
        gara.premi(0)
        gara.premi(1)
        repeat(20) { gara.avanza(ISTANTE) }
        assertTrue(gara.strada[0] > 0 && gara.strada[0] == gara.strada[1])
        gara.fino(via = false)
        gara.lascia(1)
        val dove = gara.strada[1]
        var tornati = emptyList<Int>()
        repeat(40) { tornati = tornati + gara.avanza(ISTANTE) }
        assertEquals(listOf(0), tornati)
        assertEquals(0f, gara.strada[0], 0f)
        assertEquals("si ricorda da dove è tornato", dove, gara.daDove[0], 0f)
        assertEquals(dove, gara.strada[1], 0f)
    }

    @Test
    fun `staccare entro la tolleranza non costa nulla`() {
        val gara = Stella(2, Random(3))
        gara.premi(0)
        gara.fino(via = true)
        gara.fino(via = false)
        val dove = gara.strada[0]
        repeat((Stella.TOLLERANZA / ISTANTE).toInt() - 3) { gara.avanza(ISTANTE) }
        gara.lascia(0)
        repeat(20) { gara.avanza(ISTANTE) }
        assertTrue(dove > 0)
        assertEquals(dove, gara.strada[0], 0f)
    }

    @Test
    fun `chi rispetta la stella arriva in fondo, chi non stacca mai no`() {
        repeat(20) { seme ->
            val gara = Stella(2, Random(seme))
            gara.premi(1)
            var secondi = 0f
            while (!gara.finita && secondi < 120) {
                if (gara.via) gara.premi(0) else gara.lascia(0)
                gara.avanza(ISTANTE)
                secondi += ISTANTE
            }
            assertEquals("seme $seme", 1f, gara.strada[0], 0f)
            assertTrue(gara.strada[1] < 1f)
            assertTrue("dura $secondi secondi", secondi in 8f..40f)
        }
    }
}

class TrovaSimboloTest {
    private fun GaraDiCarte<*, *>.esce() {
        repeat(400) { if (giusta == null || svelata) avanza(ISTANTE) }
    }

    @Test
    fun `stessi simboli per tutti, e quello da trovare c'è sempre`() {
        val gara = TrovaSimbolo(4, Random(5))
        var prima: Any? = null
        repeat(500) {
            gara.esce()
            val mira = gara.giusta!!
            assertNotEquals("mai due volte di fila", prima, mira)
            assertEquals(1, gara.carte.map { it.toSet() }.toSet().size)
            for (mie in gara.carte) assertTrue(mira in mie && mie.toSet().size == 6)
            prima = mira
            // Sbagliano tutti: nessun punto e si passa al simbolo dopo.
            for (chi in 0..3) assertEquals(false, gara.tocca(chi, gara.carte[chi].first { it != mira }))
            repeat(100) { gara.avanza(ISTANTE) }
        }
        assertEquals(0, gara.punti.sum())
    }

    @Test
    fun `chi sbaglia salta il turno e conta solo il primo`() {
        val gara = TrovaSimbolo(3, Random(5))
        val prima = gara.carte[0][0]
        assertNull("prima che esca non vale", gara.tocca(0, prima))
        gara.esce()
        val mira = gara.giusta!!
        assertEquals(false, gara.tocca(0, gara.carte[0].first { it != mira }))
        assertNull(gara.tocca(0, mira))
        assertEquals(true, gara.tocca(1, mira))
        assertNull(gara.tocca(2, mira))
        assertEquals(listOf(0, 1, 0), gara.punti.toList())
    }

    @Test
    fun `si vince a cinque punti, dopo aver visto l'ultimo simbolo`() {
        val gara = TrovaSimbolo(2, Random(5))
        repeat(GaraDiCarte.TRAGUARDO) {
            assertNull(gara.vincitore)
            gara.esce()
            gara.tocca(1, gara.giusta!!)
        }
        assertEquals(1, gara.vincitore)
        assertFalse(gara.finita)
        repeat(100) { gara.avanza(ISTANTE) }
        assertTrue(gara.finita)
    }
}

class CalcoloLampoTest {
    @Test
    fun `i conti sono giusti, e i risultati sono quattro e tutti diversi`() {
        val caso = Random(3)
        // Quante volte il risultato giusto è il più piccolo dei quattro, il secondo e così via.
        val posti = IntArray(4)
        repeat(4000) {
            val mano = CalcoloLampo.conto(caso)
            val (a, segno, b) = mano.domanda.split(' ')
            val vero = when (segno) {
                "+" -> a.toInt() + b.toInt()
                "−" -> a.toInt() - b.toInt()
                "×" -> a.toInt() * b.toInt()
                else -> a.toInt() / b.toInt().also { assertEquals(0, a.toInt() % it) }
            }
            assertEquals(mano.domanda, vero, mano.giusta)
            assertEquals("${mano.domanda}: ${mano.carte}", 4, mano.carte.toSet().size)
            assertTrue(mano.giusta in mano.carte && mano.carte.all { it in 1..109 })
            posti[mano.carte.count { it < mano.giusta }]++
        }
        assertTrue("non si indovina dalla grandezza: ${posti.toList()}", posti.all { it in 850..1150 })
    }

    @Test
    fun `non esce mai due volte di fila lo stesso conto`() {
        val gara = CalcoloLampo(2, Random(5))
        var prima: String? = null
        repeat(300) {
            repeat(400) { if (gara.domanda == null || gara.svelata) gara.avanza(ISTANTE) }
            assertNotEquals(prima, gara.domanda)
            prima = gara.domanda
            for (chi in 0..1) gara.tocca(chi, gara.carte[chi].first { it != gara.giusta })
        }
    }
}

class ColoreGiustoTest {
    @Test
    fun `la parola dice un altro colore, e tra le carte ci sono tutti e due`() {
        val gara = ColoreGiusto(3, Random(5))
        repeat(300) {
            repeat(400) { if (gara.domanda == null || gara.svelata) gara.avanza(ISTANTE) }
            val parola = gara.domanda!!
            val inchiostro = gara.giusta!!
            assertNotEquals(parola, inchiostro)
            for (mie in gara.carte) assertTrue(mie.toSet().size == 4 && parola in mie && inchiostro in mie)
            for (chi in 0..2) assertEquals("chi legge la parola sbaglia", false, gara.tocca(chi, parola))
        }
    }
}

class RacchetteTest {
    @Test
    fun `la pallina resta in campo e si arriva sempre a sette`() {
        for (n in listOf(2, 4)) repeat(30) { seme ->
            val caso = Random(seme)
            val gara = Racchette(n, 390f, 572f, caso)
            var secondi = 0f
            while (gara.vincitrice == null) {
                // Tutti inseguono la pallina, ma un po' distratti.
                for (chi in 0 until n) if (caso.nextFloat() < 0.04f) gara.trascina(chi, gara.x + caso.nextInt(-75, 75))
                gara.avanza(ISTANTE)
                secondi += ISTANTE
                assertTrue(gara.x in Racchette.RAGGIO..390f - Racchette.RAGGIO)
                assertTrue("seme $seme: partita infinita", secondi < 3600)
            }
            assertEquals(Racchette.TRAGUARDO, gara.punti.max())
        }
    }

    @Test
    fun `chi segue bene la pallina non la perde mai`() {
        val gara = Racchette(2, 390f, 572f, Random(2))
        var rimbalzi = 0
        repeat(60 * 120) {
            gara.trascina(0, gara.x)
            gara.trascina(1, gara.x)
            if (gara.avanza(ISTANTE) == Racchette.Evento.RIMBALZO) rimbalzi++
        }
        assertEquals(0, gara.punti.sum())
        assertTrue(rimbalzi > 100)
    }

    @Test
    fun `in quattro ognuno resta nella sua metà`() {
        val gara = Racchette(4, 390f, 572f, Random(2))
        for (chi in 0..3) gara.trascina(chi, if (chi % 2 == 0) 390f else 0f)
        repeat(60) { gara.avanza(ISTANTE) }
        assertTrue(gara.racchette[0] <= 195 - Racchette.LARGA / 2 && gara.racchette[1] >= 195 + Racchette.LARGA / 2)
        assertEquals(gara.racchette[0], gara.racchette[2], 0f)
        assertEquals(listOf(0, 0, 1, 1), (0..3).map { gara.squadra(it) })
    }

    @Test
    fun `la prima battuta va metà delle volte di qua e metà di là`() {
        val giu = (0 until 1000).count { seme ->
            val gara = Racchette(2, 390f, 572f, Random(seme))
            repeat(80) { gara.avanza(ISTANTE) }
            gara.y > 286
        }
        assertTrue("$giu su 1000", abs(giu - 500) < 80)
    }
}

class QuadratiniTest {
    @Test
    fun `chi chiude un quadrato lo prende e gioca ancora`() {
        val gara = Quadratini(3, primo = 1)
        assertEquals(0, gara.traccia(Linea(true, 0, 0)))
        assertEquals(2, gara.turno)
        assertEquals(0, gara.traccia(Linea(false, 0, 0)))
        assertEquals(0, gara.traccia(Linea(false, 0, 1)))
        assertEquals(1, gara.turno)
        assertEquals(1, gara.traccia(Linea(true, 1, 0)))
        assertEquals("gioca ancora", 1, gara.turno)
        assertEquals(1, gara.padrone(0, 0))
        assertNull("linea già tracciata", gara.traccia(Linea(true, 1, 0)))
        assertNull("fuori dalla griglia", gara.traccia(Linea(true, 0, 5)))
        assertTrue(gara.annulla())
        assertEquals(-1, gara.padrone(0, 0))
        assertEquals(1, gara.turno)
        assertTrue(gara.libera(Linea(true, 1, 0)))
    }

    @Test
    fun `a caso si finisce sempre con tutti i quadrati presi`() {
        for (n in 2..6) repeat(40) { seme ->
            val caso = Random(seme)
            val gara = Quadratini(n, primo = caso.nextInt(n))
            val linee = buildList {
                for (r in 0..5) for (c in 0..4) add(Linea(true, r, c))
                for (r in 0..4) for (c in 0..5) add(Linea(false, r, c))
            }.shuffled(caso)
            for (linea in linee) {
                assertFalse(gara.finita)
                gara.traccia(linea)
            }
            assertTrue(gara.finita)
            assertEquals(25, (0 until n).sumOf { gara.punti(it) })
            while (gara.annulla()) Unit
            assertEquals(0, gara.linee.size)
            assertEquals(0, (0 until n).sumOf { gara.punti(it) })
        }
    }
}
