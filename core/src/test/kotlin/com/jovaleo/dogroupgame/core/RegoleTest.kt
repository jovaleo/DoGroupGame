package com.jovaleo.dogroupgame.core

import com.jovaleo.dogroupgame.core.giochi.CalcoloLampo
import com.jovaleo.dogroupgame.core.giochi.Bocce
import com.jovaleo.dogroupgame.core.giochi.CinqueSecondi
import com.jovaleo.dogroupgame.core.giochi.ColoreGiusto
import com.jovaleo.dogroupgame.core.giochi.Coppie
import com.jovaleo.dogroupgame.core.giochi.DOMANDE
import com.jovaleo.dogroupgame.core.giochi.DadiBugiardi
import com.jovaleo.dogroupgame.core.giochi.Domanda
import com.jovaleo.dogroupgame.core.giochi.Fune
import com.jovaleo.dogroupgame.core.giochi.GaraDiCarte
import com.jovaleo.dogroupgame.core.giochi.Hockey
import com.jovaleo.dogroupgame.core.giochi.Impostore
import com.jovaleo.dogroupgame.core.giochi.Ludo
import com.jovaleo.dogroupgame.core.giochi.PAROLE
import com.jovaleo.dogroupgame.core.giochi.Quadratini
import com.jovaleo.dogroupgame.core.giochi.Quadratini.Linea
import com.jovaleo.dogroupgame.core.giochi.Quiz
import com.jovaleo.dogroupgame.core.giochi.Racchette
import com.jovaleo.dogroupgame.core.giochi.Riflessi
import com.jovaleo.dogroupgame.core.giochi.Salta
import com.jovaleo.dogroupgame.core.giochi.Scie
import com.jovaleo.dogroupgame.core.giochi.Stella
import com.jovaleo.dogroupgame.core.giochi.Sumo
import com.jovaleo.dogroupgame.core.giochi.TrovaSimbolo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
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

class SumoTest {
    private fun Sumo.finoAlVia() {
        repeat(200) { if (avanza(ISTANTE) == Sumo.Evento.VIA) return }
        error("Il via non arriva")
    }

    /** Di quanto la freccia di uno è lontana dalla direzione che porta a un punto. */
    private fun Sumo.Lottatore.scarto(x: Float, y: Float): Float {
        val verso = Math.toDegrees(atan2(y - this.y, x - this.x).toDouble()).toFloat()
        return abs((gradi - verso + 540).mod(360f) - 180)
    }

    @Test
    fun `si parte tutti alla stessa distanza e con la stessa freccia`() {
        for (n in 2..4) repeat(20) { seme ->
            val gara = Sumo(n, Random(seme))
            for (w in gara.lottatori) {
                assertEquals(Sumo.PARTENZA, hypot(w.x, w.y), 0.01f)
                assertEquals(gara.lottatori[0].scarto(0f, 0f), w.scarto(0f, 0f), 0.05f)
            }
            assertFalse("prima del via non ci si lancia", gara.lancia(0))
        }
    }

    @Test
    fun `chi si lancia fuori cade, e l'ultimo in piedi vince il giro`() {
        val gara = Sumo(2, Random(1))
        gara.finoAlVia()
        // Due lanci verso il bordo, dalla parte opposta al centro.
        repeat(3000) {
            val w = gara.lottatori[0]
            if (w.pronto && w.scarto(0f, 0f) > 170) gara.lancia(0)
            if (gara.primo == null) gara.avanza(ISTANTE)
        }
        assertFalse(gara.lottatori[0].inPiedi)
        assertEquals(1, gara.primo)
        assertEquals(listOf(0, 1), gara.punti.toList())
        gara.finoAlVia()
        assertTrue("nel giro nuovo ci sono tutti", gara.lottatori.all { it.inPiedi })
    }

    @Test
    fun `se cadono tutti insieme il giro si rifà`() {
        val gara = Sumo(4, Random(1))
        gara.finoAlVia()
        // Nessuno si muove: la pedana si stringe e li lascia tutti fuori nello stesso momento.
        repeat(60 * 40) { if (gara.lottatori[0].inPiedi) gara.avanza(ISTANTE) }
        assertTrue(gara.lottatori.none { it.inPiedi })
        gara.finoAlVia()
        assertEquals(0, gara.punti.sum())
        assertEquals(Sumo.RAGGIO, gara.raggio, 0f)
    }

    /** Una partita intera tra giocatori tutti uguali, e chi l'ha vinta. */
    private fun vince(n: Int, seme: Int): Int {
        val caso = Random(seme)
        val gara = Sumo(n, caso)
        var secondi = 0f
        while (!gara.finita) {
            val primo = caso.nextInt(n)
            for (i in 0 until n) {
                val w = gara.lottatori[(primo + i) % n]
                if (!w.pronto || caso.nextFloat() > 0.08f) continue
                // Chi è sul bordo torna verso il centro, gli altri mirano a uno a caso.
                val altri = gara.lottatori.filter { it.inPiedi && it != w }
                val bersaglio = altri.randomOrNull(caso) ?: continue
                val alBordo = hypot(w.x, w.y) > gara.raggio - 45
                if ((if (alBordo) w.scarto(0f, 0f) else w.scarto(bersaglio.x, bersaglio.y)) < 25) gara.lancia(w.chi)
            }
            gara.avanza(ISTANTE)
            secondi += ISTANTE
            check(secondi < 600) { "Partita infinita" }
        }
        return gara.vincitore!!
    }

    @Test
    fun `chi gioca allo stesso modo vince allo stesso modo, da ogni posto`() {
        for (n in 2..4) {
            val vinte = IntArray(n)
            List(240) { it }.parallelStream().map { vince(n, it) }.toList().forEach { vinte[it]++ }
            val attese = 240 / n
            assertTrue("$n: ${vinte.toList()}", vinte.all { abs(it - attese) < attese * 0.4f })
        }
    }
}

class SaltaTest {
    private fun Salta.finoAlVia() {
        repeat(200) { if (avanza(ISTANTE) == Salta.Evento.VIA) return }
        error("Il via non arriva")
    }

    /** Salta in modo da passare sul mezzo dell'ostacolo nel punto più alto. */
    private fun Salta.gioca(chi: Int) {
        val o = ostacoli.first { it.da + it.lungo > strada - Salta.MEZZO }
        if ((o.da + o.lungo / 2 - strada) / velocita < Salta.DURATA / 2) salta(chi)
    }

    @Test
    fun `prima del via non si salta, e in aria non si salta di nuovo`() {
        val gara = Salta(2, Random(1))
        assertFalse(gara.salta(0))
        gara.finoAlVia()
        assertTrue(gara.salta(0))
        assertFalse(gara.salta(0))
        gara.passa(Salta.DURATA / 2)
        assertEquals(Salta.SALTO, gara.corridori[0].altezza, 1f)
        assertEquals(0f, gara.corridori[1].altezza, 0f)
        assertFalse("a mezz'aria un tocco non vale", gara.salta(0))
        gara.passa(Salta.DURATA / 2 + ISTANTE)
        assertEquals(null, gara.corridori[0].salto)
    }

    @Test
    fun `un tocco appena prima di atterrare vale per il salto dopo`() {
        val gara = Salta(2, Random(1))
        gara.finoAlVia()
        gara.salta(0)
        gara.passa(Salta.DURATA - Salta.ANTICIPO / 2)
        assertFalse(gara.salta(0))
        gara.passa(Salta.ANTICIPO)
        assertTrue(gara.corridori[0].altezza > 0)
    }

    @Test
    fun `ogni ostacolo si può saltare, anche quando si va al massimo`() {
        repeat(40) { seme ->
            val gara = Salta(2, Random(seme))
            repeat((90 / ISTANTE).toInt()) {
                gara.gioca(0)
                gara.gioca(1)
                gara.avanza(ISTANTE)
            }
            assertEquals(Salta.MASSIMA, gara.velocita, 0f)
            assertEquals("seme $seme", listOf(Salta.VITE, Salta.VITE), gara.corridori.map { it.vite })
        }
    }

    @Test
    fun `chi prende tre ostacoli è fuori, e chi resta vince`() {
        val gara = Salta(3, Random(2))
        // Il primo salta sempre, il secondo solo per i primi dieci secondi, il terzo mai.
        var t = 0f
        while (!gara.finita) {
            gara.gioca(0)
            if (t < 10) gara.gioca(1)
            gara.avanza(ISTANTE)
            t += ISTANTE
        }
        val (primo, secondo, terzo) = gara.risultati
        assertTrue("$primo $secondo $terzo", primo > secondo && secondo > terzo)
        assertEquals(Salta.VITE, gara.corridori[0].vite)
        assertFalse("chi è fuori non salta più", gara.salta(2))
    }

    @Test
    fun `chi cade sullo stesso ostacolo è alla pari`() {
        val gara = Salta(3, Random(3))
        while (!gara.finita) {
            gara.gioca(2)
            gara.avanza(ISTANTE)
        }
        assertEquals(gara.risultati[0], gara.risultati[1], 0f)
        assertTrue(gara.risultati[2] > gara.risultati[0])
    }

    private fun Salta.passa(secondi: Float) = repeat((secondi / ISTANTE).toInt()) { avanza(ISTANTE) }
}

class FuneTest {
    private fun Fune.finoAlVia() {
        repeat(400) { if (avanza(ISTANTE) == Fune.Evento.VIA) return }
        error("Il via non arriva")
    }

    /** Ognuno tocca con la sua frequenza finché il giro non finisce: quanti secondi è durato. */
    private fun Fune.giro(vararg alSecondo: Float): Float {
        finoAlVia()
        val tocchi = FloatArray(giocatori)
        var secondi = 0f
        while (true) {
            for (i in tocchi.indices) {
                tocchi[i] += alSecondo[i] * ISTANTE
                if (tocchi[i] >= 1) {
                    tocchi[i] -= 1f
                    tira(i)
                }
            }
            secondi += ISTANTE
            if (avanza(ISTANTE) == Fune.Evento.GIRO) return secondi
            check(secondi < 60) { "Il giro non finisce" }
        }
    }

    @Test
    fun `prima del via i tocchi non tirano`() {
        val gara = Fune(2)
        assertFalse(gara.tira(0))
        gara.finoAlVia()
        assertEquals(0f, gara.posto, 0f)
        assertTrue(gara.tira(0))
        assertEquals(-Fune.PASSO, gara.posto, 1e-6f)
        assertFalse("due tocchi nello stesso momento valgono come uno", gara.tira(0))
    }

    @Test
    fun `vince chi tocca più in fretta, e servono due giri`() {
        val gara = Fune(2)
        gara.giro(9f, 6f)
        assertEquals(listOf(1, 0), gara.punti.toList())
        assertEquals(null, gara.vincitrice)
        gara.giro(5f, 8f)
        assertEquals(listOf(1, 1), gara.punti.toList())
        gara.giro(7f, 8f)
        assertEquals(1, gara.vincitrice)
        assertEquals(null, gara.avanza(ISTANTE))
        assertFalse(gara.tira(0))
    }

    @Test
    fun `con la stessa frequenza la fune non si sposta, da nessuna parte`() {
        for (n in listOf(2, 4)) {
            val gara = Fune(n)
            gara.finoAlVia()
            repeat(60 * 10) { i ->
                if (i % 8 == 0) for (chi in 0 until n) assertTrue(gara.tira(chi))
                assertEquals(null, gara.avanza(ISTANTE))
                assertEquals(0f, gara.posto, 1e-5f)
            }
        }
    }

    @Test
    fun `un giro quasi alla pari finisce lo stesso, perché le linee si avvicinano`() {
        val durata = Fune(2).giro(7f, 7.2f)
        assertTrue("$durata", durata > Fune.PAZIENZA && durata < Fune.PAZIENZA + Fune.STRINGE + 1)
    }

    @Test
    fun `in quattro conta la squadra intera`() {
        val gara = Fune(4)
        // In alto uno velocissimo e uno lento, in basso due nella media, che insieme toccano di più.
        gara.giro(10f, 3f, 8f, 8f)
        assertEquals(listOf(0, 1), gara.punti.toList())
    }
}

class ScieTest {
    private fun Scie.finoA(evento: Scie.Evento) {
        repeat(6000) { if (avanza(ISTANTE) == evento) return }
        error("$evento non arriva")
    }

    /** Va avanti finché una linea non cambia casella. */
    private fun Scie.unPasso() {
        val prima = linee.map { it.x to it.y }
        repeat(60) { if (linee.map { it.x to it.y } == prima) avanza(ISTANTE) }
    }

    @Test
    fun `si parte uno a specchio dell'altro, e prima del via non ci si muove`() {
        for (n in listOf(2, 4)) {
            val gara = Scie(n, 29, 45, Random(1))
            val inizio = gara.linee.map { Triple(it.x, it.y, it.verso) }.toSet()
            assertEquals(n, inizio.size)
            assertEquals(inizio, inizio.map { (x, y, verso) -> Triple(28 - x, y, verso) }.toSet())
            assertEquals(inizio, inizio.map { (x, y, verso) -> Triple(x, 44 - y, (verso + 2) % 4) }.toSet())
            assertFalse(gara.gira(0, aDestra = true))
            gara.avanza(1f)
            assertEquals(inizio, gara.linee.map { Triple(it.x, it.y, it.verso) }.toSet())
        }
    }

    @Test
    fun `si gira dalla parte del pulsante, e due volte di fila si torna indietro`() {
        val gara = Scie(2, 29, 45, Random(1))
        gara.finoA(Scie.Evento.VIA)
        val giu = gara.linee[0]
        val su = gara.linee[1]
        // Chi scende ha la destra a sinistra dello schermo, chi sale a destra.
        assertTrue(gara.gira(0, aDestra = true))
        assertTrue(gara.gira(1, aDestra = true))
        assertTrue(gara.gira(0, aDestra = true))
        assertFalse("ne tiene a mente due", gara.gira(0, aDestra = true))
        gara.unPasso()
        assertEquals(-1 to 0, giu.dx to giu.dy)
        assertEquals(1 to 0, su.dx to su.dy)
        gara.unPasso()
        assertEquals(0 to -1, giu.dx to giu.dy)
        assertEquals(1 to 0, su.dx to su.dy)
        assertEquals(listOf(3, 2), listOf(giu, su).map { it.angoli.size })
    }

    @Test
    fun `chi va contro il bordo è fuori, e l'altro vince il giro`() {
        val gara = Scie(2, 29, 45, Random(1))
        gara.finoA(Scie.Evento.VIA)
        gara.gira(0, aDestra = true)
        gara.gira(1, aDestra = true)
        gara.unPasso()
        gara.gira(1, aDestra = false)
        gara.finoA(Scie.Evento.GIRO)
        assertFalse(gara.linee[0].inGara)
        assertEquals(1, gara.primo)
        assertEquals(listOf(0, 1), gara.punti.toList())
        gara.finoA(Scie.Evento.VIA)
        assertTrue(gara.linee.all { it.inGara && it.angoli.size == 1 })
    }

    @Test
    fun `chi si scontra di testa esce insieme, e il giro si rifà`() {
        // In mezzo può restare una casella sola per tutti e due, oppure nessuna.
        for (righe in listOf(45, 44)) {
            val gara = Scie(2, 29, righe, Random(1))
            gara.finoA(Scie.Evento.GIRO)
            assertTrue(gara.linee.none { it.inGara })
            assertEquals(null, gara.primo)
            assertEquals(0, gara.punti.sum())
            gara.finoA(Scie.Evento.VIA)
        }
    }

    @Test
    fun `in tre, in tre giri ognuno parte una volta da ogni posto`() {
        val gara = Scie(3, 29, 45, Random(4))
        val partenze = List(3) { mutableSetOf<Pair<Int, Int>>() }
        repeat(3) {
            for (w in gara.linee) partenze[w.chi] += w.x to w.y
            gara.finoA(Scie.Evento.VIA)
            gara.finoA(Scie.Evento.GIRO)
            while (gara.giroFinito) gara.avanza(ISTANTE)
        }
        assertEquals(listOf(3, 3, 3), partenze.map { it.size })
    }

    @Test
    fun `il campo ha quasi le stesse caselle su ogni schermo`() {
        for (misure in FORMATI.values) {
            val (colonne, righe) = Scie.griglia(misure.l, misure.a - 260)
            assertTrue("$colonne x $righe", colonne % 2 == 1 && righe % 2 == 1)
            assertEquals(Scie.CASELLE.toFloat(), (colonne * righe).toFloat(), Scie.CASELLE * 0.1f)
        }
    }

    /** Chi vince un giro tra giocatori tutti uguali, che evitano quello che hanno davanti. */
    private fun vince(n: Int, seme: Int): Int? {
        val caso = Random(seme)
        val gara = Scie(n, 29, 45, caso)
        fun libere(w: Scie.Linea, svolta: Int): Int {
            val verso = (w.verso + svolta) % 4
            val dx = listOf(0, 1, 0, -1)[verso]
            val dy = listOf(-1, 0, 1, 0)[verso]
            return generateSequence(1) { it + 1 }.first { !gara.libera(w.x + dx * it, w.y + dy * it) } - 1
        }
        gara.finoA(Scie.Evento.VIA)
        while (!gara.giroFinito) {
            for (w in gara.linee.shuffled(caso)) {
                if (!w.inGara || libere(w, 0) > caso.nextInt(1, 5) && caso.nextFloat() > 0.06f) continue
                if (caso.nextFloat() < 0.04f) continue
                val scarto = libere(w, 1) - libere(w, 3)
                gara.gira(w.chi, if (scarto == 0) caso.nextBoolean() else scarto > 0)
            }
            gara.unPasso()
        }
        return gara.primo
    }

    @Test
    fun `chi guida allo stesso modo vince allo stesso modo, da ogni posto`() {
        for (n in 2..4) {
            val vinti = IntArray(n)
            List(600) { it }.parallelStream().map { listOfNotNull(vince(n, it)) }.toList().flatten().forEach { vinti[it]++ }
            val attesi = vinti.sum() / n
            assertTrue("$n: ${vinti.toList()}", vinti.all { abs(it - attesi) < attesi * 0.25f })
        }
    }
}

class HockeyTest {
    /** Il disco parte sempre con lo stesso angolo e dalla stessa parte. */
    private class Lancio(private val angolo: Float, private val inBasso: Boolean) : Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextFloat() = angolo
        override fun nextBoolean() = inBasso
    }

    /** Sposta tutte le mazze in un angolo della loro parte, lontano dalla strada del disco. */
    private fun Hockey.faiPosto() = mazze.forEach { trascina(it.chi, 0f, if (squadra(it.chi) == 0) 0f else a) }

    private fun Hockey.finoAlGol(): Int {
        repeat(60 * 30) { if (avanza(ISTANTE) == Hockey.Evento.GOL) return it }
        error("Nessuno segna")
    }

    @Test
    fun `il disco entra nella porta in basso, e il punto è di chi gioca in alto`() {
        val gara = Hockey(2, 374f, 764f, Lancio(0.5f, inBasso = true))
        gara.faiPosto()
        gara.finoAlGol()
        assertEquals(listOf(1, 0), gara.punti.toList())
        assertEquals(374f / 2 to 764f / 2, gara.x to gara.y)
        assertTrue(gara.inAttesa)
        repeat(Hockey.TRAGUARDO - 1) { gara.finoAlGol() }
        assertEquals(0, gara.vincitrice)
        assertEquals(null, gara.avanza(1f))
    }

    @Test
    fun `quello che succede in alto succede uguale in basso`() {
        val caso = Random(3)
        for (n in listOf(2, 4)) {
            // Quando il disco rimbalza fitto anche un millesimo di differenza nei conti cresce: capita di rado.
            val diverse = (1..200).count { !aSpecchio(n, caso) }
            assertTrue("in $n: $diverse", diverse < 10)
        }
    }

    /** Due partite corte, una con le mosse di chi sta in alto e una con le stesse mosse fatte da sotto. */
    private fun aSpecchio(n: Int, caso: Random): Boolean {
        val angolo = caso.nextFloat()
        val sopra = Hockey(n, 374f, 764f, Lancio(angolo, inBasso = false))
        val sotto = Hockey(n, 374f, 764f, Lancio(angolo, inBasso = true))
        repeat(130) { i ->
            if (i % 9 == 0) for (chi in 0 until n) {
                val x = caso.nextFloat() * 374
                val y = caso.nextFloat() * 764
                sopra.trascina(chi, x, y)
                sotto.trascina(if (n == 2) 1 - chi else (chi + 2) % 4, x, 764 - y)
            }
            sopra.avanza(ISTANTE)
            sotto.avanza(ISTANTE)
        }
        return abs(sopra.x - sotto.x) < 1 && abs(764 - sopra.y - sotto.y) < 1
    }

    @Test
    fun `stretto tra due mazze il disco resta in mezzo`() {
        for (inBasso in listOf(true, false)) {
            val gara = Hockey(2, 374f, 764f, Lancio(0.5f, inBasso))
            for (m in gara.mazze) gara.trascina(m.chi, 187f, 382f)
            repeat(60 * 4) {
                gara.avanza(ISTANTE)
                assertEquals(382f, gara.y, 6f)
            }
        }
    }

    @Test
    fun `ogni mazza resta dalla sua parte`() {
        for (n in listOf(2, 4)) {
            val gara = Hockey(n, 374f, 764f, Random(1))
            val caso = Random(2)
            repeat(2000) {
                for (m in gara.mazze) gara.trascina(m.chi, caso.nextFloat() * 500 - 50, caso.nextFloat() * 900 - 50)
                gara.avanza(ISTANTE)
                for (m in gara.mazze) {
                    val da = if (gara.squadra(m.chi) == 0) 0f else 382f
                    assertTrue("${m.y}", m.y in da + Hockey.MAZZA - 0.1f..da + 382 - Hockey.MAZZA + 0.1f)
                    if (n == 4) assertEquals(m.chi % 2 == 0, m.x < 187)
                }
            }
        }
    }

    @Test
    fun `il disco non esce dal campo e non attraversa le mazze`() {
        repeat(30) { seme ->
            val caso = Random(seme)
            val n = if (seme % 2 == 0) 2 else 4
            val gara = Hockey(n, 374f, 764f, caso)
            var y = gara.y
            repeat(60 * 60) {
                if (it % 7 == 0) for (m in gara.mazze) gara.trascina(m.chi, caso.nextFloat() * 374, caso.nextFloat() * 764)
                val gol = gara.avanza(ISTANTE) == Hockey.Evento.GOL
                assertTrue("${gara.x}", gara.x in Hockey.DISCO - 0.1f..374 - Hockey.DISCO + 0.1f)
                assertTrue("${gara.y}", gara.y in -Hockey.DISCO - 1..764 + Hockey.DISCO + 1)
                assertTrue(hypot(gara.vx, gara.vy) <= Hockey.MASSIMA + 0.1f)
                if (!gol && !gara.inAttesa) assertTrue(abs(gara.y - y) < 60)
                y = gara.y
            }
        }
    }

    @Test
    fun `un disco che nessuno tocca torna in mezzo`() {
        val soli = (0..20).count { i ->
            val gara = Hockey(2, 374f, 764f, Lancio(i / 20f, inBasso = true))
            gara.faiPosto()
            while (gara.inAttesa) gara.avanza(ISTANTE)
            var secondi = 0f
            while (!gara.inAttesa) {
                gara.avanza(ISTANTE)
                secondi += ISTANTE
            }
            assertTrue("$secondi", gara.punti.sum() > 0 || secondi > Hockey.PAZIENZA - 0.1f)
            gara.punti.sum() == 0
        }
        assertTrue("$soli", soli > 5)
    }
}

class QuizTest {
    private fun quiz(giocatori: Int, seme: Int = 1) = Quiz(giocatori, Random(seme)) { Domanda("Quanto fa due più due?", "4", listOf("3", "5")) }

    private fun Quiz.fino(fase: Quiz.Fase) {
        repeat(60 * 30) { if (this.fase != fase) avanza(ISTANTE) }
        assertEquals(fase, this.fase)
    }

    /** Si prenota e aspetta il momento in cui la risposta vale. */
    private fun Quiz.siPrenota(chi: Int) {
        fino(Quiz.Fase.LETTURA)
        assertTrue(prenota(chi))
        repeat(30) { avanza(ISTANTE) }
        assertEquals(chi, tocca)
    }

    @Test
    fun `risponde solo chi si è prenotato, e se indovina prende il punto`() {
        val gara = quiz(3)
        assertFalse("la domanda non è ancora uscita", gara.prenota(0))
        gara.siPrenota(1)
        assertFalse("è tardi", gara.prenota(2))
        assertNull(gara.rispondi(2, "4"))
        assertEquals(true, gara.rispondi(1, "4"))
        assertEquals(Quiz.Fase.SVELATA, gara.fase)
        assertEquals(listOf(0, 1, 0), gara.punti.toList())
        gara.fino(Quiz.Fase.LETTURA)
        assertTrue(gara.fuori.all { it == null })
    }

    @Test
    fun `chi sbaglia o ci pensa troppo è fuori, e tocca agli altri`() {
        val gara = quiz(4)
        gara.siPrenota(0)
        assertEquals(false, gara.rispondi(0, "3"))
        assertEquals(Quiz.Fase.LETTURA, gara.fase)
        assertFalse(gara.prenota(0))
        gara.siPrenota(1)
        assertNull("quella è già stata provata", gara.rispondi(1, "3"))
        gara.fino(Quiz.Fase.LETTURA)
        assertEquals(Quiz.Errore.SCADUTA, gara.fuori[1])
        gara.siPrenota(2)
        assertEquals(false, gara.rispondi(2, "5"))
        assertEquals("resta solo quella giusta", Quiz.Fase.SVELATA, gara.fase)
        assertNull(gara.tocca)
        assertEquals(0, gara.punti.sum())
    }

    @Test
    fun `un secondo tocco subito dopo la prenotazione non è una risposta`() {
        val gara = quiz(2)
        gara.fino(Quiz.Fase.LETTURA)
        gara.prenota(0)
        gara.avanza(ISTANTE)
        assertNull(gara.rispondi(0, "3"))
        assertEquals(Quiz.Fase.RISPOSTA, gara.fase)
    }

    @Test
    fun `tra due dita nello stesso istante sceglie il caso`() {
        val primi = (0 until 400).map { seme ->
            val gara = quiz(2, seme)
            gara.fino(Quiz.Fase.LETTURA)
            gara.prenota(0)
            gara.prenota(1)
            gara.avanza(ISTANTE)
            gara.tocca!!
        }
        assertTrue(primi.sum() in 150..250)
    }

    @Test
    fun `se nessuno la sa si svela, e si vince a cinque`() {
        val gara = quiz(2)
        gara.fino(Quiz.Fase.LETTURA)
        gara.fino(Quiz.Fase.SVELATA)
        repeat(5) {
            assertFalse(gara.finita)
            gara.siPrenota(1)
            gara.rispondi(1, "4")
        }
        assertEquals(1, gara.vincitore)
        repeat(200) { gara.avanza(ISTANTE) }
        assertTrue(gara.finita)
    }
}

class DomandeTest {
    @Test
    fun `ogni domanda ha tre risposte diverse e nessuna si ripete`() {
        assertTrue(DOMANDE.size > 250)
        assertEquals(DOMANDE.size, DOMANDE.map { it.testo }.toSet().size)
        for (d in DOMANDE) {
            assertEquals("$d", 3, (d.sbagliate + d.giusta).toSet().size)
            assertTrue("$d", (d.testo.endsWith("?") && d.testo.length <= 60) && (d.sbagliate + d.giusta).all { it.length in 1..19 })
        }
    }

    @Test
    fun `per tutta la serata non ne esce una due volte`() {
        val tavolo = Tavolo(Random(3))
        val uscite = List(DOMANDE.size) { tavolo.pesca(DOMANDE) }
        assertEquals(DOMANDE.toSet(), uscite.toSet())
        assertTrue("finite, si ricomincia", tavolo.pesca(DOMANDE) in DOMANDE)
        assertEquals("gli altri mazzi non c'entrano", 7, tavolo.pesca(listOf(7)))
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
        assertEquals(GaraDiCarte.Evento.PRESA, gara.avanza(ISTANTE))
        assertNull(gara.tocca(2, mira))
        assertEquals(listOf(0, 1, 0), gara.punti.toList())
    }

    @Test
    fun `tra due dita nello stesso istante sceglie il caso, e non il telefono`() {
        val vinti = IntArray(3)
        repeat(600) { seme ->
            val gara = TrovaSimbolo(3, Random(seme))
            gara.esce()
            for (chi in 0..2) gara.tocca(chi, gara.giusta!!)
            gara.avanza(ISTANTE)
            assertEquals("il punto è uno solo", 1, gara.punti.sum())
            vinti[gara.preso!!]++
        }
        assertTrue("${vinti.toList()}", vinti.all { it in 150..250 })
    }

    @Test
    fun `si vince a cinque punti, dopo aver visto l'ultimo simbolo`() {
        val gara = TrovaSimbolo(2, Random(5))
        repeat(GaraDiCarte.TRAGUARDO) {
            assertNull(gara.vincitore)
            gara.esce()
            gara.tocca(1, gara.giusta!!)
            gara.avanza(ISTANTE)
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

class CinqueSecondiTest {
    /** Un tentativo intero, che dura quanto si vuole. */
    private fun CinqueSecondi.prova(secondi: Double) {
        assertTrue(tocca(100.0))
        assertTrue(tocca(100.0 + secondi))
        avanti()
    }

    @Test
    fun `due tentativi a testa, uno per giro, e vale il più vicino`() {
        val gara = CinqueSecondi(3, primo = 1)
        val ordine = mutableListOf<Int>()
        for (secondi in listOf(4.0, 5.2, 6.0, 4.9, 5.3, 8.0)) {
            ordine += gara.chi
            gara.prova(secondi)
        }
        assertEquals(listOf(1, 2, 0, 1, 2, 0), ordine)
        assertEquals(CinqueSecondi.Fase.FINITA, gara.fase)
        assertEquals(listOf(100, -10, 20), gara.migliori.toList())
        assertEquals(listOf(-100f, -10f, -20f), gara.risultati)
        assertFalse(gara.tocca(0.0))
    }

    @Test
    fun `prima e dopo contano uguale, e lo stesso centesimo è pari`() {
        val gara = CinqueSecondi(2, primo = 0)
        gara.prova(4.8)
        gara.prova(5.2)
        gara.prova(4.0)
        gara.prova(4.801)
        assertEquals(gara.risultati[0], gara.risultati[1], 0f)
    }

    @Test
    fun `due tocchi attaccati non fermano il tempo`() {
        val gara = CinqueSecondi(2, primo = 0)
        assertTrue(gara.tocca(10.0))
        assertFalse(gara.tocca(10.2))
        assertEquals(CinqueSecondi.Fase.CONTA, gara.fase)
        assertTrue(gara.tocca(14.96))
        assertEquals(496, gara.centesimi)
        assertEquals(-4, gara.scarto)
    }

    @Test
    fun `chi si dimentica si ferma da solo, e la pausa a metà fa ricominciare`() {
        val gara = CinqueSecondi(2, primo = 0)
        gara.tocca(0.0)
        gara.annulla()
        assertEquals(CinqueSecondi.Fase.PRONTO, gara.fase)
        assertEquals(0, gara.chi)
        gara.tocca(50.0)
        assertFalse(gara.avanza(50 + CinqueSecondi.MASSIMO - 0.1))
        assertTrue(gara.avanza(50 + CinqueSecondi.MASSIMO + 3))
        assertEquals((CinqueSecondi.MASSIMO * 100).toInt(), gara.centesimi)
        assertEquals(CinqueSecondi.Fase.ESITO, gara.fase)
    }
}

class CoppieTest {
    /** Dov'è l'altra carta uguale a questa. */
    private fun Coppie.gemella(carta: Int) = carte.indices.first { it != carta && carte[it] == carte[carta] }

    /** Una carta ancora coperta, e una diversa. */
    private fun Coppie.diverse(): Pair<Int, Int> {
        val prima = carte.indices.first { !scoperta(it) }
        return prima to carte.indices.first { !scoperta(it) && carte[it] != carte[prima] }
    }

    @Test
    fun `ci sono due carte per simbolo, mescolate`() {
        val gara = Coppie(4, 0, Random(1))
        assertEquals(24, gara.carte.size)
        assertTrue(gara.carte.groupingBy { it }.eachCount().values.all { it == 2 })
        assertNotEquals(gara.carte, Coppie(4, 0, Random(2)).carte)
    }

    @Test
    fun `chi trova una coppia la prende e gioca ancora`() {
        val gara = Coppie(3, 2, Random(1))
        assertTrue(gara.scopri(5))
        assertTrue(gara.aMeta)
        assertFalse("la stessa carta non vale due volte", gara.scopri(5))
        assertTrue(gara.scopri(gara.gemella(5)))
        assertEquals(1, gara.punti(2))
        assertEquals(2, gara.chi(5))
        assertEquals(2, gara.turno)
        assertFalse(gara.inAttesa)
        assertFalse("una carta presa non si gira più", gara.scopri(5))
    }

    @Test
    fun `due carte diverse si guardano, poi si ricoprono e tocca al prossimo`() {
        val gara = Coppie(3, 2, Random(1))
        val (prima, seconda) = gara.diverse()
        gara.scopri(prima)
        gara.scopri(seconda)
        assertTrue(gara.scoperta(prima) && gara.scoperta(seconda))
        assertFalse("mentre si guarda non se ne girano altre", gara.scopri(gara.gemella(prima)))
        assertFalse(gara.avanza(Coppie.GUARDA / 2))
        assertTrue(gara.avanza(Coppie.GUARDA))
        assertFalse(gara.scoperta(prima) || gara.scoperta(seconda))
        assertEquals(0, gara.turno)
    }

    @Test
    fun `finisce quando le coppie sono tutte prese`() {
        val gara = Coppie(2, 0, Random(3))
        while (!gara.finita) {
            // Il primo sbaglia una volta sola: il resto lo prende il secondo.
            if (gara.turno == 0) {
                val (prima, seconda) = gara.diverse()
                gara.scopri(prima)
                gara.scopri(seconda)
                gara.avanza(Coppie.GUARDA + 1)
            } else {
                val carta = gara.carte.indices.first { !gara.scoperta(it) }
                gara.scopri(carta)
                gara.scopri(gara.gemella(carta))
            }
        }
        assertEquals(listOf(0, Coppie.QUANTE), listOf(gara.punti(0), gara.punti(1)))
    }
}

class BocceTest {
    private fun Bocce.ferma() {
        repeat(4000) { if (inMoto) avanza(ISTANTE) }
        assertFalse("le bocce non si fermano più", inMoto)
    }

    private fun Bocce.tira(x: Float, dx: Float, dy: Float) {
        assertTrue(lancia(x, dx, dy))
        ferma()
    }

    /** Un campo con il pallino lontano da questa colonna, per tirare senza urtarlo. */
    private fun campoLibero(x: Float, ordine: List<Int> = listOf(0, 1)) =
        (0..200).map { Bocce(ordine.size, ordine, Random(it)) }.first { abs(it.pallino.x - x) > 60 }

    @Test
    fun `la boccia va lontano quanto è svelto il dito`() {
        for (svelto in listOf(500f, 1000f, 2000f)) {
            val gara = campoLibero(60f)
            gara.tira(60f, 0f, -svelto)
            assertEquals(Bocce.LINEA - svelto * Bocce.PORTATA, gara.tirate.single().y, 3f)
            assertEquals(60f, gara.tirate.single().x, 0.01f)
        }
    }

    @Test
    fun `un dito troppo lento o che torna indietro non tira`() {
        val gara = campoLibero(60f)
        assertFalse(gara.lancia(60f, 0f, -100f))
        assertFalse(gara.lancia(60f, 0f, 2000f))
        assertFalse(gara.lancia(60f, 2000f, 0f))
        assertTrue(gara.tirate.isEmpty())
        assertTrue(gara.lancia(60f, 0f, -1000f))
        assertFalse("mentre una boccia rotola non se ne tira un'altra", gara.lancia(60f, 0f, -1000f))
    }

    @Test
    fun `prima tirano tutti, poi sempre chi è più lontano`() {
        val gara = Bocce(3, listOf(2, 0, 1), Random(4))
        val primi = List(3) {
            val chi = gara.turno!!
            gara.tira(60f + it * 100, 0f, -800f - it * 200)
            chi
        }
        assertEquals(listOf(2, 0, 1), primi)
        while (!gara.finita) {
            val chi = gara.turno!!
            val possono = (0 until 3).filter { gara.restano(it) > 0 }
            assertEquals(possono.maxOf { gara.distanza(gara.migliore(it)!!) }, gara.distanza(gara.migliore(chi)!!))
            gara.tira(80f + gara.tirate.size * 25, 0f, -1200f)
        }
        assertEquals(List(3) { gara.aTesta }, List(3) { chi -> gara.tirate.count { it.chi == chi } })
        assertFalse(gara.lancia(60f, 0f, -1000f))
    }

    @Test
    fun `una boccia che urta il pallino lo sposta`() {
        val gara = Bocce(2, listOf(0, 1), Random(1))
        val prima = gara.pallino.y
        gara.tira(gara.pallino.x, 0f, -(Bocce.LINEA - prima + 60) / Bocce.PORTATA)
        assertTrue(gara.pallino.y < prima - 10)
        assertEquals(-gara.distanza(gara.tirate.single()).toFloat(), gara.risultati[0], 0f)
        assertTrue(gara.risultati[1] < gara.risultati[0])
    }

    @Test
    fun `le bocce restano nel campo e non stanno una sull'altra`() {
        for (seme in 0 until 200) {
            val caso = Random(seme)
            val n = 2 + seme % 5
            val gara = Bocce(n, List(n) { it }.shuffled(caso), caso)
            while (!gara.finita) gara.tira(caso.nextFloat() * Bocce.LARGO, (caso.nextFloat() - 0.5f) * 3000, -500 - caso.nextFloat() * 6000)
            val tutte = gara.tirate + gara.pallino
            for (b in tutte) {
                assertTrue(b.x in b.raggio - 0.5f..Bocce.LARGO - b.raggio + 0.5f && b.y in b.raggio - 0.5f..Bocce.LUNGO - b.raggio + 0.5f)
                for (c in tutte) if (c !== b) assertTrue(hypot(b.x - c.x, b.y - c.y) > b.raggio + c.raggio - 1.5f)
            }
        }
    }
}

class DadiBugiardiTest {
    @Test
    fun `ognuno ha cinque dadi, e a ogni mano si tirano di nuovo`() {
        val gara = DadiBugiardi(4, 0, Random(1))
        val prima = gara.dadi
        assertEquals(20, gara.quantiDadi)
        for (mano in prima) {
            assertEquals(5, mano.size)
            assertEquals(mano.sorted(), mano)
            assertTrue(mano.all { it in 1..6 })
        }
        gara.dichiara(20, 6)
        gara.dubita()
        gara.conclude()
        gara.avanti()
        assertNotEquals(prima, gara.dadi)
    }

    @Test
    fun `bisogna dire sempre di più`() {
        val gara = DadiBugiardi(3, 2, Random(1))
        assertFalse("il primo non ha niente da non credere", gara.dubita())
        assertTrue(gara.dichiara(3, 4))
        assertEquals(0, gara.turno)
        for ((quanti, faccia) in listOf(3 to 4, 3 to 3, 2 to 6, 16 to 5)) assertFalse("$quanti con il $faccia", gara.dichiara(quanti, faccia))
        assertEquals(listOf(4, 4, 4, 4, 3, 3), (1..6).map { gara.minimo(it) })
        assertTrue("gli stessi, con una faccia più alta", gara.dichiara(3, 5))
        assertTrue("uno in più, con qualunque faccia", gara.dichiara(4, 1))
        assertEquals(2, gara.turno)
        gara.dichiara(15, 5)
        assertEquals(listOf(null, null, null, null, null, 15), (1..6).map { gara.minimo(it) })
    }

    @Test
    fun `prende il punto chi aveva ragione, e chi aveva torto ricomincia`() {
        for (seme in 0..50) for (quanti in 1..6) {
            val gara = DadiBugiardi(3, 1, Random(seme))
            val veri = gara.dadi.flatten().count { it == 6 }
            gara.dichiara(quanti, 6)
            assertTrue(gara.dubita())
            assertFalse("con i dadi scoperti non si dichiara più", gara.dichiara(9, 6))
            assertEquals(veri, gara.veri)
            assertEquals(0, gara.punti.sum())
            gara.conclude()
            // Ha dichiarato 1, non ci crede 2.
            val vince = if (veri >= quanti) 1 else 2
            assertEquals(listOf(0, 1, 2).map { if (it == vince) 1 else 0 }, gara.punti.toList())
            gara.avanti()
            assertEquals(3 - vince, gara.turno)
            assertEquals(null, gara.detta)
        }
    }

    @Test
    fun `finisce quando uno arriva al traguardo, e vince da solo`() {
        for (n in 2..6) {
            val caso = Random(n)
            val gara = DadiBugiardi(n, 0, caso)
            while (gara.fase != DadiBugiardi.Fase.FINITA) {
                gara.dichiara(1 + caso.nextInt(n), 1 + caso.nextInt(6))
                if (gara.dubita()) gara.conclude()
                gara.avanti()
            }
            assertEquals(1, gara.risultati.count { it == gara.traguardo.toFloat() })
            assertEquals(gara.traguardo.toFloat(), gara.risultati.max(), 0f)
        }
    }
}

class ImpostoreTest {
    private fun gara(n: Int, seme: Int) = Impostore(n, PAROLE[0], Random(seme))

    /** Tutti guardano la carta e danno il loro indizio. */
    private fun Impostore.finoAlVoto() = apply {
        repeat(giocatori) {
            scopri()
            passa()
        }
        vota()
    }

    @Test
    fun `l'impostore e chi comincia si sorteggiano, senza legami tra loro`() {
        val volte = Array(4) { IntArray(4) }
        repeat(16_000) { seme -> gara(4, seme).let { volte[it.impostore][it.primo]++ } }
        for (riga in volte) for (quante in riga) assertTrue("${volte.map { it.toList() }}", quante in 850..1150)
    }

    @Test
    fun `la carta si passa solo dopo averla guardata, e coperta`() {
        val gara = gara(3, 1)
        gara.passa()
        assertEquals("non l'ha ancora guardata", 0, gara.chi)
        for (chi in 0 until 3) {
            assertEquals(chi, gara.chi)
            assertFalse(gara.scoperta)
            gara.scopri()
            gara.copri()
            gara.passa()
            assertEquals("l'ha coperta la pausa: deve poterla riguardare", chi, gara.chi)
            gara.scopri()
            gara.passa()
        }
        assertEquals(Impostore.Fase.INDIZI, gara.fase)
        gara.scopri()
        assertFalse(gara.scoperta)
    }

    @Test
    fun `se si accusa un altro vince l'impostore`() {
        val gara = gara(4, 2).finoAlVoto()
        gara.accusa((gara.impostore + 1) % 4)
        assertEquals(Impostore.Fase.FINE, gara.fase)
        assertEquals(List(4) { if (it == gara.impostore) 1f else 0f }, gara.risultati)
    }

    @Test
    fun `l'impostore scoperto si salva solo se indovina la parola`() {
        for (giusta in listOf(true, false)) {
            val gara = gara(5, 3).finoAlVoto()
            gara.accusa(gara.impostore)
            assertEquals(Impostore.Fase.ULTIMA, gara.fase)
            gara.accusa((gara.impostore + 1) % 5)
            assertEquals("si accusa una volta sola", gara.impostore, gara.accusato)
            gara.prova(giusta)
            assertEquals(Impostore.Fase.FINE, gara.fase)
            assertEquals(List(5) { if ((it == gara.impostore) == giusta) 1f else 0f }, gara.risultati)
        }
    }

    @Test
    fun `le parole sono tutte diverse, tante per ogni argomento e senza nomi dei giocatori`() {
        val parole = PAROLE.map { it.testo }
        assertEquals(parole.size, parole.distinct().size)
        assertEquals(emptySet<String>(), parole.toSet() intersect Giocatore.entries.map { it.nome }.toSet())
        for (parola in parole) assertTrue(parola, Regex("[A-Z][a-zà-ù]{1,14}").matches(parola))
        val argomenti = PAROLE.groupBy { it.argomento }
        assertEquals(12, argomenti.size)
        assertTrue(argomenti.values.all { it.size == 12 })
        assertEquals("un simbolo per argomento", 12, argomenti.keys.map { it.simbolo }.distinct().size)
    }
}

class LudoTest {
    /** Un caso che fa uscire questi numeri dal dado, uno dopo l'altro. */
    private class Truccato(private val numeri: List<Int>) : Random() {
        private var quale = 0
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int) = 0
        override fun nextInt(from: Int, until: Int) = numeri[quale++ % numeri.size]
    }

    /** In due, comincia Tondo, e il dado fa questi numeri. */
    private fun gara(vararg numeri: Int) = Ludo(2, Truccato(numeri.toList()))

    private fun Ludo.tiraEMuovi(numero: Int = 0): List<Ludo.Pedina>? {
        tira()
        return muovi(pedine.first { it.chi == turno && it.numero == numero })
    }

    @Test
    fun `una pedina è già fuori, le altre escono con il 6, che fa tirare di nuovo`() {
        val gara = gara(3, 5, 6, 2)
        assertEquals(listOf(0, -1, -1, -1), gara.pedine.filter { it.chi == 0 }.map { it.passo })
        gara.tira()
        assertEquals("con il 3 si muove solo quella fuori", listOf(0), gara.mosse.map { it.numero })
        assertEquals(null, gara.muovi(gara.pedine[1]))
        gara.muovi(gara.pedine[0])
        assertEquals(3, gara.pedine[0].passo)
        assertEquals(1, gara.turno)
        gara.tiraEMuovi()
        assertEquals(0, gara.turno)
        gara.tira()
        assertEquals("con il 6 si muovono tutte", 4, gara.mosse.size)
        gara.muovi(gara.pedine[2])
        assertEquals(0, gara.pedine[2].passo)
        assertEquals("tocca ancora a lui", 0, gara.turno)
        gara.tiraEMuovi(2)
        assertEquals(1, gara.turno)
    }

    @Test
    fun `chi arriva su un altro lo rimanda alla base, ma non sui suoi`() {
        // Tondo parte 26 caselle dietro a Spigolo, e lo raggiunge dopo che lui si è mosso di uno.
        val gara = gara(6, 6, 6, 6, 1, 1, 2, 1)
        repeat(4) { assertEquals(emptyList<Ludo.Pedina>(), gara.tiraEMuovi()) }
        gara.tiraEMuovi()
        assertEquals(25, gara.pedine[0].passo)
        gara.tiraEMuovi()
        assertEquals(gara.casella(0, 27), gara.casella(1, 1))
        val mangiate = gara.tiraEMuovi()!!
        assertEquals(listOf(1), mangiate.map { it.chi })
        assertEquals(Ludo.BASE, mangiate.single().passo)
        assertEquals("in base, e con l'1 non si esce", emptyList<Ludo.Pedina>(), gara.run { tira(); mosse })
        gara.passa()
        assertEquals(0, gara.turno)
    }

    @Test
    fun `ognuno fa lo stesso giro da un angolo suo`() {
        for (n in 2..4) {
            val gara = Ludo(n, Random(n))
            assertEquals("un angolo a testa", n, gara.angoli.distinct().size)
            for (chi in 0 until n) {
                val giro = (0..Ludo.GIRO).map { gara.casella(chi, it) }
                assertEquals(gara.angoli[chi] * Ludo.LATO, giro.first())
                assertEquals(Ludo.GIRO + 1, giro.distinct().size)
                assertTrue(giro.zipWithNext().all { (prima, dopo) -> dopo == (prima + 1) % (4 * Ludo.LATO) })
            }
        }
        assertEquals("in due si sta di fronte", 2, Ludo(2, Random(1)).angoli.let { abs(it[0] - it[1]) })
    }

    @Test
    fun `in tre il posto vicino all'angolo vuoto si sorteggia`() {
        val volte = IntArray(3)
        repeat(6000) { seme ->
            val angoli = Ludo(3, Random(seme)).angoli
            val vuoto = (0..3).first { it !in angoli }
            volte[angoli.indexOf((vuoto + 1) % 4)]++
        }
        assertTrue("${volte.toList()}", volte.all { it in 1850..2150 })
    }

    @Test
    fun `si gioca in senso orario, e vince chi arriva per primo a casa`() {
        for (n in 2..4) for (seme in 0 until 40) {
            val caso = Random(seme)
            val gara = Ludo(n, caso)
            var mosse = 0
            while (gara.vince == null && mosse++ < 20_000) {
                val chi = gara.turno
                val numero = gara.tira()
                assertEquals("finché non si muove il numero resta quello", numero, gara.tira())
                if (gara.mosse.isEmpty()) gara.passa() else gara.muovi(gara.mosse.random(caso))
                if (gara.vince != null) break
                val prossimo = if (numero == 6) chi else (1..3).map { (gara.angoli[chi] + it) % 4 }.first { it in gara.angoli }.let(gara.angoli::indexOf)
                assertEquals(prossimo, gara.turno)
            }
            val vince = gara.vince!!
            assertEquals(if (n == 2) 4 else 2, gara.aCasa(vince))
            assertEquals("chi vince ha il risultato più alto, da solo", listOf(vince), gara.risultati.indices.filter { gara.risultati[it] == gara.risultati.max() })
        }
    }

    @Test
    fun `per entrare in casa non serve il numero esatto`() {
        val gara = gara(6)
        // Con sempre 6 gioca sempre Tondo: nove passi da 6 fanno 54, e il decimo arriva a casa.
        repeat(9) { gara.tiraEMuovi() }
        assertEquals(54, gara.pedine[0].passo)
        gara.tiraEMuovi()
        assertEquals(Ludo.CASA, gara.pedine[0].passo)
        assertEquals(1, gara.aCasa(0))
        gara.tira()
        assertEquals("quella a casa non si muove più", listOf(1, 2, 3), gara.mosse.map { it.numero })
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
