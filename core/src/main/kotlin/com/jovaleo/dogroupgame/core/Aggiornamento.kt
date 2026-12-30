package com.jovaleo.dogroupgame.core

import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Una versione nuova dell'app, già scaricata: la prima schermata offre di installarla. */
class Aggiornamento(val versione: String, val installa: () -> Unit)

/**
 * Le versioni dell'app pubblicate su GitHub. Le trova dal nome che gli dà `android.yml`: se lì cambia,
 * le app già installate non trovano più quelle nuove.
 */
class Pubblicate(private val pagina: String = "https://github.com/jovaleo/DoGroupGame/releases") {
    /** L'ultima, se viene dopo [questa]. */
    fun dopo(questa: String): String? = connessione("$pagina/latest") {
        requestMethod = "HEAD"
        responseCode
        // La pagina dell'ultima versione rimanda a quella con il suo nome, che finisce con «/tag/v1.0.8».
        url.path.substringAfterLast("/tag/v", "").takeIf { vieneDopo(it, questa) }
    }

    /** La mette [dove] solo quando è arrivata tutta. */
    fun scarica(versione: String, dove: File) {
        val parte = File("$dove.parte")
        try {
            connessione("$pagina/download/v$versione/DoGroupGame-$versione.apk") {
                if (responseCode != HttpURLConnection.HTTP_OK) throw IOException("Risposta $responseCode")
                val arrivati = inputStream.use { da -> parte.outputStream().use { da.copyTo(it) } }
                if (contentLengthLong !in listOf(-1, arrivati)) throw IOException("Arrivati $arrivati byte su $contentLengthLong")
            }
            if (!parte.renameTo(dove)) throw IOException("Non si riesce a scrivere $dove")
        } finally {
            parte.delete()
        }
    }

    private fun <T> connessione(indirizzo: String, cosa: HttpURLConnection.() -> T): T {
        val connessione = URL(indirizzo).openConnection() as HttpURLConnection
        try {
            connessione.connectTimeout = ATTESA
            connessione.readTimeout = ATTESA
            // Android ci scriverebbe il modello del telefono, e chiederebbe un file compresso senza dire quanto è lungo.
            connessione.setRequestProperty("User-Agent", "DoGroupGame")
            connessione.setRequestProperty("Accept-Encoding", "identity")
            return connessione.cosa()
        } finally {
            connessione.disconnect()
        }
    }

    private companion object {
        const val ATTESA = 15_000
    }
}

/** Vero se [una] è più nuova di [altra]: si confrontano i numeri, quindi 1.0.10 viene dopo 1.0.9. */
internal fun vieneDopo(una: String, altra: String): Boolean {
    val (a, b) = listOf(una, altra).map { versione -> versione.split('.').map { it.toIntOrNull() ?: return false } }
    for (i in 0 until maxOf(a.size, b.size)) {
        val differenza = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
        if (differenza != 0) return differenza > 0
    }
    return false
}
