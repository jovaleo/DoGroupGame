package com.jovaleo.dogroupgame.core

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import java.net.InetSocketAddress
import kotlin.random.Random

/** Cerca e scarica le versioni nuove da un server che risponde come GitHub. */
class AggiornamentoTest {
    @get:Rule
    val cartella = TemporaryFolder()

    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    private val casa = "http://127.0.0.1:${server.address.port}"
    private val pubblicate = Pubblicate("$casa/releases")
    private val apk = Random(1).nextBytes(300_000)
    private val dove get() = File(cartella.root, "aggiornamento.apk")

    @Before
    fun pubblica() {
        server.createContext("/releases/latest") { it.rimanda("/releases/tag/v1.0.10") }
        server.createContext("/releases/tag/") { it.risponde(200) }
        server.createContext("/releases/download/v1.0.10/DoGroupGame-1.0.10.apk") { it.rimanda("/file") }
        server.createContext("/file") { it.risponde(200, apk) }
        server.start()
    }

    @After
    fun chiudi() = server.stop(0)

    @Test
    fun `una versione viene dopo un'altra per i numeri, e non per le lettere`() {
        assertTrue(vieneDopo("1.0.10", "1.0.9"))
        assertTrue(vieneDopo("1.1", "1.0.99"))
        assertTrue(vieneDopo("1.0.1", "1.0"))
        assertFalse(vieneDopo("1.0.9", "1.0.10"))
        assertFalse(vieneDopo("1.0.9", "1.0.9"))
        assertFalse(vieneDopo("1.0", "1.0.0"))
        assertFalse("un nome che non è una versione", vieneDopo("prova", "1.0.9"))
        assertFalse(vieneDopo("", "1.0.9"))
    }

    @Test
    fun `si trova l'ultima versione solo se viene dopo quella installata`() {
        assertEquals("1.0.10", pubblicate.dopo("1.0.9"))
        assertNull(pubblicate.dopo("1.0.10"))
        assertNull(pubblicate.dopo("1.0.11"))
    }

    @Test
    fun `se non è pubblicato niente non si trova niente`() {
        server.removeContext("/releases/latest")
        server.createContext("/releases/latest") { it.rimanda("/releases") }
        assertNull(pubblicate.dopo("1.0.9"))
    }

    @Test
    fun `la versione nuova si scarica tutta, al posto di quella di prima`() {
        dove.writeText("vecchia")
        pubblicate.scarica("1.0.10", dove)
        assertArrayEquals(apk, dove.readBytes())
        assertEquals("non resta altro", listOf(dove.name), cartella.root.list()!!.toList())
    }

    @Test
    fun `quello che non arriva tutto non si tiene`() {
        dove.writeText("vecchia")
        server.removeContext("/file")
        server.createContext("/file") {
            it.sendResponseHeaders(200, apk.size.toLong())
            it.responseBody.write(apk, 0, 1000)
            it.responseBody.flush()
            // La rete cade a metà.
            it.httpContext.server.stop(0)
        }
        assertThrows(IOException::class.java) { pubblicate.scarica("1.0.10", dove) }
        assertEquals("vecchia", dove.readText())
        assertEquals(listOf(dove.name), cartella.root.list()!!.toList())
    }

    @Test
    fun `una versione senza il file e la mancanza di rete sono errori di rete`() {
        assertThrows(IOException::class.java) { pubblicate.scarica("1.0.11", dove) }
        assertFalse(dove.exists())
        server.stop(0)
        assertThrows(IOException::class.java) { pubblicate.dopo("1.0.9") }
        assertThrows(IOException::class.java) { pubblicate.scarica("1.0.10", dove) }
    }

    /** Se cambiano, le app già installate non trovano più le versioni nuove. */
    @Test
    fun `il flusso che pubblica usa i nomi che cerca l'app`() {
        val flusso = File("../.github/workflows/android.yml").readText().replace("\${{ github.run_number }}", "8")
        assertTrue("il nome della release", "gh release create \"v1.0.8\"" in flusso)
        assertTrue("il nome del file", "pubblica/DoGroupGame-1.0.8.apk" in flusso)
    }

    @Test
    fun `la prima schermata offre la versione nuova quando è pronta`() {
        for (misure in FORMATI.values) for (n in 2..6) {
            val tavolo = Tavolo(Random(7)).apply { misura(misure); scegliGiocatori(n) }
            var installata = 0
            tavolo.toccaScritta("Basta questo telefono, anche senza internet.")
            assertTrue(tavolo.schermata is Inizio)
            tavolo.aggiornamento = Aggiornamento("1.0.10") { installata++ }
            assertNull(tavolo.legge("Basta questo telefono, anche senza internet."))
            tavolo.toccaScritta("Aggiorna alla versione 1.0.10")
            assertEquals(1, installata)
            // Il resto della schermata funziona come prima.
            tavolo.toccaScritta("Scegli tra ${Gioco.entries.count { n in it.giocatori }} giochi")
            assertTrue(tavolo.schermata is Elenco)
            assertEquals(1, installata)
        }
    }

    private fun HttpExchange.rimanda(dove: String) {
        responseHeaders["Location"] = casa + dove
        risponde(302)
    }

    private fun HttpExchange.risponde(codice: Int, corpo: ByteArray = ByteArray(0)) {
        sendResponseHeaders(codice, if (corpo.isEmpty()) -1 else corpo.size.toLong())
        if (corpo.isNotEmpty()) responseBody.write(corpo)
        close()
    }
}
