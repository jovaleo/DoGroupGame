package com.jovaleo.dogroupgame

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.jovaleo.dogroupgame.core.Aggiornamento
import com.jovaleo.dogroupgame.core.Pubblicate
import java.io.IOException
import kotlin.concurrent.thread

/**
 * Cerca su GitHub una versione più nuova dell'app e, quando l'ha [trovata], la fa scaricare dal browser.
 * L'app non la scarica e non la installa da sé: per il permesso che ci vuole Play Protect può bloccarla come dannosa.
 */
class Aggiornamenti(private val contesto: Context, private val trovata: (Aggiornamento) -> Unit) {
    private var ricerca: Thread? = null

    /** Non fa aspettare chi gioca. Senza rete si gioca lo stesso, e si riprova quando l'app si riapre. */
    fun cerca() {
        if (ricerca?.isAlive == true) return
        ricerca = thread(name = "aggiornamenti", priority = Thread.MIN_PRIORITY) {
            try {
                val questa = contesto.packageManager.getPackageInfo(contesto.packageName, 0).versionName.orEmpty()
                val nuova = Pubblicate().dopo(questa) ?: return@thread
                val aggiornamento = Aggiornamento(nuova) { apri(Pubblicate().apk(nuova)) }
                Handler(Looper.getMainLooper()).post { trovata(aggiornamento) }
            } catch (errore: IOException) {
                Log.i("DoGroupGame", "Non si sa se c'è una versione nuova", errore)
            }
        }
    }

    private fun apri(indirizzo: String) {
        val pagina = Intent(Intent.ACTION_VIEW, Uri.parse(indirizzo)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        // Solo un browser: l'app di GitHub apre i suoi indirizzi, ma non scarica i file.
        pagina.selector = Intent(Intent.ACTION_VIEW, Uri.fromParts("https", "", null)).addCategory(Intent.CATEGORY_BROWSABLE)
        try {
            contesto.startActivity(pagina)
        } catch (errore: ActivityNotFoundException) {
            Log.w("DoGroupGame", "Non c'è un browser", errore)
        }
    }
}
