package com.jovaleo.dogroupgame.core

import com.jovaleo.dogroupgame.core.giochi.DOMANDE
import com.jovaleo.dogroupgame.core.giochi.PAROLE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Disegna ogni schermata in `core/build/schermate`: si guardano lì, senza installare niente.
 * I formati si disegnano insieme, perché le immagini sono tante.
 */
class DisegniTest {
    @Test
    fun `ogni schermata si disegna in ogni formato e con ogni numero di giocatori`() {
        val prove = FORMATI.keys.flatMap { formato -> (2..6).map { formato to it } }
        prove.parallelStream().forEach { (formato, n) ->
            fun nuovo() = Tavolo(Random(7), "1.0.1").apply { misura(FORMATI.getValue(formato)); scegliGiocatori(n) }
            nuovo().foto("$formato/$n-inizio")
            nuovo().apply { aggiornamento = Aggiornamento("1.0.10") {} }.foto("$formato/$n-inizio-nuova")
            nuovo().apply { vai(Elenco(this)) }.foto("$formato/$n-elenco", scorre = true)
            for (gioco in Gioco.entries.filter { n in it.giocatori }) {
                val nome = gioco.name.lowercase()
                if (gioco.modo == Modo.SCHERMO_DIVISO) nuovo().apply { vai(Posti(this, gioco)) }.foto("$formato/$n-$nome-posti")
                val tavolo = nuovo().apply { comincia(gioco) }
                tavolo.foto("$formato/$n-$nome-prima").separate("$formato/$n-$nome-prima")
                tavolo.passa(2.5f)
                tavolo.foto("$formato/$n-$nome-durante").separate("$formato/$n-$nome-durante")
                val dita = Random(n)
                repeat(150) { tavolo.mossaACaso(dita) }
                tavolo.foto("$formato/$n-$nome-dopo").separate("$formato/$n-$nome-dopo")
            }
            nuovo().apply { comincia(Gioco.QUADRATINI); indietro() }.foto("$formato/$n-pausa")
            val classifica = nuovo().apply { finita(Gioco.QUADRATINI, List(n) { (it * 3 % 5).toFloat() }); passa(0.2f) }
            classifica.foto("$formato/$n-classifica-prima")
            classifica.passa(1f)
            classifica.foto("$formato/$n-classifica")
            nuovo().apply { finita(Gioco.STELLA, List(n) { 1f }); passa(1f) }.foto("$formato/$n-pari")
            nuovo().apply { vai(Informazioni(this)) }.foto("$formato/$n-informazioni")
        }
    }

    @Test
    fun `le copertine non escono dal loro riquadro`() {
        val margine = 20
        for (gioco in Gioco.entries) {
            val tela = TelaImmagine(Misure(COPERTINA_L + 2 * margine, COPERTINA_A + 2 * margine), ingrandita = 1f)
            tela.rettangolo(0f, 0f, 400f, 400f, 0f, Colori.BIANCO)
            tela.con(margine.toFloat(), margine.toFloat()) { tela.copertina(gioco) }
            val dentroX = margine..margine + COPERTINA_L.toInt()
            val dentroY = margine..margine + COPERTINA_A.toInt()
            for (y in 0 until tela.immagine.height) for (x in 0 until tela.immagine.width) {
                if (x in dentroX && y in dentroY) continue
                assertEquals("$gioco esce in $x, $y", -1, tela.immagine.getRGB(x, y))
            }
        }
    }

    /** Le immagini che si vedono nel LEGGIMI, a metà di una partita vera. */
    @Test
    fun `immagini per il LEGGIMI`() {
        val inizio = Tavolo(Random(4)).apply { misura(TELEFONO) }
        inizio.foto("leggimi/inizio")
        inizio.apply { vai(Elenco(this)) }.foto("leggimi/elenco", scorre = true)
        inizio.apply { vai(Posti(this, Gioco.STELLA)) }
        zone(4, 390f, 844f).take(3).forEachIndexed { i, z -> inizio.giu(i, z.cx, z.cy) }
        inizio.foto("leggimi/posti")

        val stella = Tavolo(Random(12)).apply { misura(TELEFONO); comincia(Gioco.STELLA) }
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
        val simbolo = Tavolo(Random(5)).apply { misura(TELEFONO); comincia(Gioco.SIMBOLO) }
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

        val racchette = Tavolo(Random(6)).apply { misura(TELEFONO); comincia(Gioco.RACCHETTE) }
        for (i in 0..3) racchette.giu(i, zone[i].cx, zone[i].cy)
        repeat(60 * 40) { p ->
            for (i in 0..3) racchette.muovi(i, zone[i].cx + 60 * kotlin.math.sin(p / 40f + i), zone[i].cy)
            racchette.avanza(ISTANTE)
        }
        racchette.foto("leggimi/racchette")

        val quadratini = Tavolo(Random(8)).apply { misura(TELEFONO); comincia(Gioco.QUADRATINI) }
        repeat(170) { quadratini.tocca(caso.nextFloat() * 390, 170 + caso.nextFloat() * 350) }
        quadratini.foto("leggimi/quadratini")

        // Partite giocate a caso, fermate dove si vede bene come si gioca.
        for ((gioco, seme, mosse) in listOf(Triple(Gioco.SUMO, 3, 260), Triple(Gioco.LUDO, 4, 1500), Triple(Gioco.BOCCE, 1, 34))) {
            val dita = Random(seme)
            val tavolo = Tavolo(Random(seme)).apply { misura(TELEFONO); comincia(gioco) }
            repeat(mosse) { tavolo.mossa(gioco, dita) }
            tavolo.staccaDita()
            tavolo.passa(0.7f)
            tavolo.foto("leggimi/${gioco.name.lowercase()}")
        }

        val impostore = Tavolo(Random(3)).apply { misura(TELEFONO); comincia(Gioco.IMPOSTORE) }
        impostore.toccaScritta("Tocca per scoprirla")
        impostore.foto("leggimi/impostore")

        val fine = Tavolo(Random(8)).apply { misura(TELEFONO) }
        listOf(listOf(2, 0, 3, 1), listOf(3, 1, 2, 0), listOf(1, 0, 3, 2), listOf(3, 0, 2, 1), listOf(0, 1, 3, 2)).forEach { giro ->
            fine.finita(Gioco.QUADRATINI, giro.map { it.toFloat() })
        }
        fine.passa(1f)
        fine.foto("leggimi/classifica")
    }
}

/** Prova l'app come la userebbero le dita. */
class SchermateTest {
    @Test
    fun `dall'inizio a un gioco e ritorno, toccando i pulsanti`() {
        val tavolo = Tavolo(Random(7)).apply { misura(TELEFONO) }
        tavolo.toccaScritta("2")
        assertEquals(2, tavolo.giocatori)
        tavolo.toccaScritta("4")
        tavolo.toccaScritta("Scegli tra ${Gioco.entries.count { 4 in it.giocatori }} giochi")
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
        val tavolo = Tavolo(Random(7)).apply { misura(TELEFONO); scegliGiocatori(3) }
        tavolo.vai(Elenco(tavolo))
        tavolo.scorriFinoA("Racchette")
        tavolo.toccaScritta("Racchette")
        assertTrue(tavolo.schermata is Elenco)
        tavolo.scorriFinoA("Quadratini")
        tavolo.toccaScritta("Quadratini")
        assertTrue(tavolo.schermata is Partita)
    }

    @Test
    fun `chi non decide lascia scegliere al telefono, tra i giochi adatti`() {
        for (n in 2..6) {
            val usciti = List(60) { seme ->
                val tavolo = Tavolo(Random(seme)).apply { misura(TELEFONO); scegliGiocatori(n); vai(Elenco(this)) }
                tavolo.scorriFinoA("Scegli a caso")
                tavolo.toccaScritta("Scegli a caso")
                if (tavolo.schermata is Posti) tavolo.siedono()
                (tavolo.schermata as Partita).gioco
            }.toSet()
            assertTrue("$n: $usciti", usciti.all { n in it.giocatori })
            assertEquals(Gioco.entries.filter { n in it.giocatori }.size > 1, usciti.size > 1)
        }
    }

    @Test
    fun `l'elenco lasciato in corsa si ferma piano, e un dito lo ferma senza scegliere`() {
        // Uno schermo così basso che l'elenco non ci sta mai tutto.
        val tavolo = Tavolo(Random(7)).apply { misura(Misure(390f, 500f)); vai(Elenco(this)) }
        fun titolo() = tavolo.legge("Schermo diviso")!!.area.minY
        fun lancia() {
            tavolo.giu(0, 200f, 400f)
            repeat(6) { tavolo.muovi(0, 200f, 400f - it * 12); tavolo.avanza(ISTANTE) }
            tavolo.su(0, 200f, 340f)
        }
        lancia()
        val lasciato = titolo()
        tavolo.passa(0.2f)
        assertTrue(titolo() < lasciato - 30)
        tavolo.passa(4f)
        assertFalse("poi sta fermo", tavolo.inMovimento)
        tavolo.vai(Elenco(tavolo))
        lancia()
        tavolo.avanza(ISTANTE)
        tavolo.tocca(110f, 200f)
        assertTrue(tavolo.schermata is Elenco)
        assertFalse(tavolo.inMovimento)
    }

    @Test
    fun `se uno stacca il dito prima del via si aspetta ancora`() {
        val tavolo = Tavolo(Random(7)).apply { misura(TELEFONO); prepara(Gioco.SIMBOLO) }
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
            misura(TELEFONO)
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
        for ((formato, misure) in FORMATI) for (n in 2..4) {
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

    @Test
    fun `se l'app va in secondo piano la partita aspetta in pausa`() {
        val tavolo = Tavolo(Random(7)).apply { misura(TELEFONO); comincia(Gioco.STELLA) }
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
    fun `ogni domanda del quiz sta sopra al pulsante, anche nelle zone più piccole`() {
        FORMATI.flatMap { (formato, misure) -> listOf(2, 4, 6).map { Triple(formato, misure, it) } }.parallelStream().forEach { (formato, misure, n) ->
            // A ogni partita esce una domanda nuova: con tante partite quante sono le domande escono tutte.
            val tavolo = Tavolo(Random(n)).apply { misura(misure); scegliGiocatori(n) }
            repeat(DOMANDE.size) {
                tavolo.comincia(Gioco.QUIZ)
                tavolo.passa(1.5f)
                val tela = TelaScritte().also { tavolo.disegna(it) }
                assertEquals(n, tela.scritte.count { it.testo == "La so!" })
                tela.controlla(misure, "$formato/$n")
                tela.separate("$formato/$n")
            }
        }
    }

    @Test
    fun `il tempo si misura giusto anche se il telefono salta qualche immagine`() {
        val tavolo = Tavolo(Random(1)).apply { misura(TELEFONO); comincia(Gioco.CINQUE) }
        tavolo.toccaScritta("Via!")
        repeat(4) { tavolo.avanza(1.2f) }
        // Si può fermare toccando ovunque, e un altro tocco subito dopo non fa sparire il risultato.
        tavolo.tocca(5f, 800f)
        assertNotNull(tavolo.legge("4,80"))
        assertNotNull(tavolo.legge("0,20 in anticipo"))
        repeat(20) { tavolo.tocca(it * 20f, 590f) }
        assertNotNull(tavolo.legge("4,80"))
        tavolo.passa(1f)
        // Il pulsante vale anche se, tra quando il dito scende e quando si alza, lo schermo si ridisegna.
        val area = tavolo.legge(tavolo.scritte().first { it.startsWith("Tocca a ") })!!.area
        tavolo.giu(0, area.centerX.toFloat(), area.centerY.toFloat())
        assertNotNull(tavolo.legge("4,80"))
        tavolo.su(0, area.centerX.toFloat(), area.centerY.toFloat())
        assertNotNull(tavolo.legge("Via!"))
    }

    @Test
    fun `due dita nello stesso istante restano insieme`() {
        val tavolo = Tavolo(Random(1)).apply { misura(TELEFONO); scegliGiocatori(2); comincia(Gioco.RIFLESSI) }
        tavolo.finoA("Tocca!")
        zone(2, 390f, 844f).forEachIndexed { i, z ->
            // L'app conta il tempo prima di ogni dito, anche quando non ne è passato.
            tavolo.avanza(0f)
            tavolo.giu(i, z.cx, z.cy)
        }
        tavolo.passa(0.1f)
        assertEquals(2, tavolo.scritte().count { it == "Preso!" })
    }

    @Test
    fun `un tocco vale da quando il dito ha toccato, anche se arriva dopo un'immagine`() {
        val tavolo = Tavolo(Random(1)).apply { misura(TELEFONO); comincia(Gioco.CINQUE) }
        tavolo.toccaScritta("Via!")
        repeat(5) { tavolo.avanza(1f) }
        tavolo.avanza(-0.03f)
        tavolo.tocca(5f, 800f)
        assertNotNull(tavolo.legge("4,97"))

        // Quello che si muove, invece, quel poco non lo conta due volte.
        var passati = 0f
        tavolo.vai(
            object : Schermata(tavolo) {
                override fun avanza(secondi: Float) {
                    passati += secondi
                }

                override fun disegna(tela: Tela) = Unit
                override fun indietro() = false
            },
        )
        tavolo.avanza(0.03f)
        val prima = passati
        for (secondi in listOf(0.03f, -0.01f, 0.03f)) tavolo.avanza(secondi)
        assertEquals(0.05f, passati - prima, 1e-4f)
    }

    @Test
    fun `i dadi si vedono solo tenendo premuto, e dopo una pausa sono coperti`() {
        val tavolo = Tavolo(Random(1)).apply { misura(TELEFONO); comincia(Gioco.DADI) }
        fun coperti() = tavolo.scritte().count { it == "?" }
        val area = tavolo.legge("Tieni premuto: li vedi solo tu")!!.area
        assertEquals(5, coperti())
        tavolo.giu(0, area.centerX.toFloat(), area.centerY.toFloat())
        assertEquals(0, coperti())
        tavolo.su(0, area.centerX.toFloat(), area.centerY.toFloat())
        assertEquals(5, coperti())
        tavolo.giu(0, area.centerX.toFloat(), area.centerY.toFloat())
        tavolo.sospendi()
        tavolo.toccaScritta("Riprendi")
        assertEquals(5, coperti())
        // Passando il telefono, i dadi del prossimo non si vedono anche se resta giù un dito.
        tavolo.giu(0, area.centerX.toFloat(), area.centerY.toFloat())
        val dichiara = tavolo.legge("Dichiara")!!.area
        tavolo.tocca(dichiara.centerX.toFloat(), dichiara.centerY.toFloat(), dito = 1)
        assertTrue(tavolo.scritte().any { it.endsWith("dice almeno") })
        assertEquals(5, coperti())
    }

    @Test
    fun `la parola segreta la vedono tutti tranne uno, e solo a carta scoperta`() {
        val parole = PAROLE.associateBy { it.testo }
        for (n in 3..6) {
            val tavolo = Tavolo(Random(n)).apply { misura(TELEFONO); scegliGiocatori(n); comincia(Gioco.IMPOSTORE) }
            fun parola() = tavolo.scritte().firstNotNullOfOrNull { parole[it] }
            val lette = List(n) { chi ->
                assertNotNull(tavolo.legge("${Giocatore.entries[chi].nome},"))
                assertEquals("a carta coperta non si legge niente", null, parola())
                tavolo.toccaScritta("Tocca per scoprirla")
                val letta = parola()
                assertEquals(letta == null, "Tu no!" in tavolo.scritte())
                // Se si mette in pausa la carta si copre, e poi si può riguardare.
                tavolo.sospendi()
                tavolo.toccaScritta("Riprendi")
                assertEquals(null, parola())
                assertTrue(tavolo.scritte().none { it == "Tu no!" })
                tavolo.toccaScritta("Tocca per scoprirla")
                assertEquals(letta, parola())
                val argomenti = PAROLE.map { it.argomento.nome }.filter { it in tavolo.scritte() }
                tavolo.toccaScritta(tavolo.scritte().first { it.startsWith("Copri e ") })
                letta to argomenti.distinct().single()
            }
            assertEquals(n - 1, lette.count { it.first != null })
            assertEquals("tutti gli altri leggono la stessa", 1, lette.mapNotNull { it.first }.distinct().size)
            assertEquals("l'argomento lo sanno tutti", 1, lette.map { it.second }.distinct().size)
            assertEquals("agli indizi la parola non si vede più", null, parola())
        }
    }

    @Test
    fun `i punti si sommano e ripartono se cambia il numero di giocatori`() {
        val tavolo = Tavolo(Random(7)).apply { misura(TELEFONO) }
        tavolo.finita(Gioco.STELLA, listOf(0.2f, 1f, 0.5f, 0f))
        tavolo.finita(Gioco.RACCHETTE, listOf(7f, 7f, 3f, 3f))
        assertEquals(listOf(3, 5, 2, 0), tavolo.punti)
        assertEquals(2, tavolo.partite)
        tavolo.scegliGiocatori(3)
        assertEquals(listOf(0, 0, 0), tavolo.punti)
    }
}

/** Dita che toccano dove capita, come quelle di un bambino. */
class DitaACasoTest {
    private val prove = Gioco.entries.flatMap { gioco -> gioco.giocatori.map { gioco to it } }

    @Test
    fun `ogni gioco, giocato con le dita, finisce in classifica`() {
        prove.flatMap { FORMATI.values.map { misure -> it to misure } }.parallelStream().forEach { (prova, misure) ->
            val (gioco, n) = prova
            val caso = Random(n)
            val tavolo = Tavolo(Random(7)).apply { misura(misure); scegliGiocatori(n); comincia(gioco) }
            var mosse = 0
            while (tavolo.schermata is Partita && mosse++ < 60_000) {
                tavolo.mossa(gioco, caso)
                // Ogni tanto tutti si fermano ad aspettare, come succede davvero.
                if (mosse % 40 == 0) tavolo.passa(if (gioco == Gioco.STELLA) 0f else 6f)
            }
            assertTrue("$gioco in $n, $misure: non finisce", tavolo.schermata is Classifica)
            assertEquals(1, tavolo.partite)
            assertTrue("$gioco in $n: ${tavolo.punti}", tavolo.punti.sum() <= n * (n - 1) / 2)
        }
    }

    @Test
    fun `dita a caso, pause e giri di schermo non rompono nessun gioco`() {
        prove.parallelStream().forEach { (gioco, n) ->
            val caso = Random(n)
            val tavolo = Tavolo(caso).apply { misura(TELEFONO) }
            repeat(4000) {
                when (caso.nextInt(100)) {
                    0 -> tavolo.indietro()
                    1 -> tavolo.sospendi()
                    2 -> tavolo.staccaDita()
                    3 -> tavolo.misura(FORMATI.values.random(caso))
                    else -> tavolo.mossaACaso(caso)
                }
                val tela = TelaScritte().also { tavolo.disegna(it) }
                tela.controlla(tavolo.misure, "$gioco in $n", scorre = tavolo.schermata is Elenco)
                if (tavolo.schermata !is Partita && caso.nextInt(30) == 0) {
                    tavolo.scegliGiocatori(n)
                    tavolo.comincia(gioco)
                }
            }
        }
    }
}
