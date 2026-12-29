package com.jovaleo.dogroupgame

import android.content.Intent
import android.graphics.Bitmap
import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.test.platform.app.InstrumentationRegistry
import com.jovaleo.dogroupgame.core.Elenco
import com.jovaleo.dogroupgame.core.Gioco
import com.jovaleo.dogroupgame.core.Pausa
import com.jovaleo.dogroupgame.core.Posti
import com.jovaleo.dogroupgame.core.Punto
import com.jovaleo.dogroupgame.core.Tavolo
import com.jovaleo.dogroupgame.core.Tela
import com.jovaleo.dogroupgame.core.giochi.PartitaQuadratini
import com.jovaleo.dogroupgame.core.giochi.PartitaStella
import com.jovaleo.dogroupgame.core.zone
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.lang.reflect.Proxy

/**
 * Quello che senza Android non si può provare: lo schermo vero, più dita insieme e il tasto indietro.
 * Il resto si prova in core, che è molto più veloce.
 */
class GiocoActivityTest {
    private val strumenti = InstrumentationRegistry.getInstrumentation()
    private lateinit var attivita: GiocoActivity
    private val tavolo get() = attivita.vista.tavolo

    @Before
    fun apri() {
        val intento = Intent(strumenti.targetContext, GiocoActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        attivita = strumenti.startActivitySync(intento) as GiocoActivity
        SystemClock.sleep(1000)
    }

    @After
    fun chiudi() = attivita.finish()

    @Test
    fun quattroDitaInsiemeFannoPartireIlGioco() {
        foto("1-inizio")
        sulTavolo { vai(Elenco(this)) }
        foto("2-elenco")
        sulTavolo { prepara(Gioco.STELLA) }
        foto("3-posti")
        val posti = zone(tavolo.giocatori, tavolo.misure.l, tavolo.misure.a).map { Punto(it.cx, it.cy) }
        val inizio = SystemClock.uptimeMillis()
        for (i in 0..2) tocco(inizio, if (i == 0) MotionEvent.ACTION_DOWN else MotionEvent.ACTION_POINTER_DOWN, i, posti.take(i + 1))
        SystemClock.sleep(1500)
        assertTrue("Con tre dita su quattro non si parte", tavolo.schermata is Posti)
        tocco(inizio, MotionEvent.ACTION_POINTER_DOWN, 3, posti)
        SystemClock.sleep(3000)
        assertTrue("Con quattro dita si parte", tavolo.schermata is PartitaStella)
        foto("4-stella")
        for (i in 3 downTo 0) tocco(inizio, if (i == 0) MotionEvent.ACTION_UP else MotionEvent.ACTION_POINTER_UP, i, posti.take(i + 1))
        indietro()
        assertTrue("Indietro mette in pausa", tavolo.schermata is Pausa)
        foto("5-pausa")
    }

    @Test
    fun conUnDitoSiTracciaUnaLinea() {
        sulTavolo { prepara(Gioco.QUADRATINI) }
        val m = tavolo.misure
        val inizio = SystemClock.uptimeMillis()
        val passi = (0..10).map { Punto(m.l * (0.3f + 0.025f * it), m.a * 0.5f) }
        tocco(inizio, MotionEvent.ACTION_DOWN, 0, passi.take(1))
        for (p in passi) tocco(inizio, MotionEvent.ACTION_MOVE, 0, listOf(p))
        tocco(inizio, MotionEvent.ACTION_UP, 0, passi.takeLast(1))
        assertTrue(tavolo.schermata is PartitaQuadratini)
        foto("6-quadratini")
    }

    @Test
    fun conUnDitoSiFermaIlTempo() {
        sulTavolo { prepara(Gioco.CINQUE) }
        val m = tavolo.misure
        val cerchio = listOf(Punto(m.l / 2, m.a * 0.43f))
        val parte = tocca(cerchio)
        SystemClock.sleep(2300)
        val ferma = tocca(cerchio)
        val letto = scritte().firstNotNullOf { Regex("""\d+,\d\d""").matchEntire(it) }.value.replace(',', '.').toFloat()
        assertEquals("Il tempo va da un tocco all'altro", (ferma - parte) / 1000f, letto, 0.02f)
        foto("7-cinque")
    }

    @Test
    fun dallaPrimaSchermataIndietroChiudeLApp() {
        indietro()
        assertTrue(attivita.isFinishing)
    }

    private fun sulTavolo(azione: Tavolo.() -> Unit) = strumenti.runOnMainSync {
        tavolo.azione()
        attivita.vista.invalidate()
    }

    private fun indietro() {
        strumenti.sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        SystemClock.sleep(800)
    }

    /** Un dito che tocca e si alza subito. Restituisce il momento in cui è sceso, in millisecondi. */
    private fun tocca(dove: List<Punto>): Long {
        val inizio = SystemClock.uptimeMillis()
        val sceso = tocco(inizio, MotionEvent.ACTION_DOWN, 0, dove)
        tocco(inizio, MotionEvent.ACTION_UP, 0, dove)
        return sceso
    }

    /** Quello che si legge adesso sullo schermo: una tela finta segna le scritte senza disegnarle. */
    private fun scritte(): List<String> {
        val lette = mutableListOf<String>()
        val tela = Proxy.newProxyInstance(Tela::class.java.classLoader, arrayOf(Tela::class.java)) { _, metodo, dati ->
            if (metodo.name == "testo") lette.add(dati[0] as String)
            if (metodo.name == "larghezza") 10f else null
        } as Tela
        strumenti.runOnMainSync { tavolo.disegna(tela) }
        return lette
    }

    /**
     * Tutte le dita appoggiate in questo momento: Android le manda in un evento solo, e dice quale è cambiata.
     * Restituisce il momento del tocco, in millisecondi.
     */
    private fun tocco(inizio: Long, azione: Int, quale: Int, dita: List<Punto>): Long {
        val scala = attivita.vista.scala
        val chi = Array(dita.size) { i ->
            MotionEvent.PointerProperties().apply {
                id = i
                toolType = MotionEvent.TOOL_TYPE_FINGER
            }
        }
        val dove = Array(dita.size) { i ->
            MotionEvent.PointerCoords().apply {
                x = dita[i].x * scala
                y = dita[i].y * scala
                pressure = 1f
                size = 1f
            }
        }
        val adesso = SystemClock.uptimeMillis()
        val evento = MotionEvent.obtain(
            inizio, adesso, azione or (quale shl MotionEvent.ACTION_POINTER_INDEX_SHIFT),
            dita.size, chi, dove, 0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0,
        )
        strumenti.sendPointerSync(evento)
        evento.recycle()
        return adesso
    }

    /** Gradle porta le immagini in app/build/outputs/connected_android_test_additional_output. */
    private fun foto(nome: String) {
        SystemClock.sleep(500)
        val cartella = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir") ?: return
        val immagine = strumenti.uiAutomation.takeScreenshot() ?: return
        File(cartella).mkdirs()
        File(cartella, "$nome.png").outputStream().use { immagine.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
