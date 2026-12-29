package com.jovaleo.dogroupgame

import android.content.Intent
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import com.jovaleo.dogroupgame.core.*
import org.junit.Test
import java.io.File

class FotoTest {
    private val strumenti = InstrumentationRegistry.getInstrumentation()

    @Test
    fun tutte() {
        val intento = Intent(strumenti.targetContext, GiocoActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val attivita = strumenti.startActivitySync(intento) as GiocoActivity
        SystemClock.sleep(1500)
        val tavolo = attivita.vista.tavolo
        fun sul(azione: Tavolo.() -> Unit) = strumenti.runOnMainSync { tavolo.azione(); attivita.vista.invalidate() }
        fun foto(nome: String, attesa: Long = 400) {
            SystemClock.sleep(attesa)
            val cartella = File(checkNotNull(InstrumentationRegistry.getArguments().getString("additionalTestOutputDir"))).apply { mkdirs() }
            val intera = strumenti.uiAutomation.takeScreenshot()
            val l = 270
            val piccola = Bitmap.createScaledBitmap(intera.copy(Bitmap.Config.ARGB_8888, false), l, intera.height * l / intera.width, true)
            File(cartella, "$nome.jpg").outputStream().use { piccola.compress(Bitmap.CompressFormat.JPEG, 72, it) }
        }
        for (n in listOf(2, 4, 6)) {
            sul { scegliGiocatori(n); vai(Inizio(this)) }
            foto("$n-0-inizio")
            sul { vai(Elenco(this)) }
            foto("$n-1-elenco")
            for (g in Gioco.entries.filter { n in it.giocatori }) {
                if (g.modo == Modo.SCHERMO_DIVISO) { sul { vai(Posti(this, g)) }; foto("$n-${g.name}-posti") }
                sul { comincia(g) }
                foto("$n-${g.name}-gioco", 2600)
            }
        }
        sul { scegliGiocatori(4); finita(Gioco.QUADRATINI, listOf(5f, 3f, 8f, 1f)) }
        foto("7-classifica", 1200)
        sul { vai(Informazioni(this)) }
        foto("8-informazioni")
        attivita.finish()
    }
}
