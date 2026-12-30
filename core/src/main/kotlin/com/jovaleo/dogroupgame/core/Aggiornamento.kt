package com.jovaleo.dogroupgame.core

import java.net.HttpURLConnection
import java.net.URL

/** Una versione nuova dell'app: la prima schermata offre di scaricarla. */
class Aggiornamento(val versione: String, val scarica: () -> Unit)

/**
 * Le versioni dell'app pubblicate su GitHub. Le trova dal nome che gli dà `android.yml`: se lì cambia,
 * le app già installate non trovano più quelle nuove.
 */
class Pubblicate(private val pagina: String = "https://github.com/jovaleo/DoGroupGame/releases") {
    /** L'ultima, se viene dopo [questa]. */
    fun dopo(questa: String): String? {
        val connessione = URL("$pagina/latest").openConnection() as HttpURLConnection
        try {
            connessione.requestMethod = "HEAD"
            connessione.connectTimeout = ATTESA
            connessione.readTimeout = ATTESA
            // Da solo Android ci scriverebbe il modello del telefono.
            connessione.setRequestProperty("User-Agent", "DoGroupGame")
            connessione.responseCode
            // La pagina dell'ultima versione rimanda a quella con il suo nome, che finisce con «/tag/v1.0.8».
            return connessione.url.path.substringAfterLast("/tag/v", "").takeIf { vieneDopo(it, questa) }
        } finally {
            connessione.disconnect()
        }
    }

    /** Il file da installare di una [versione], che scarica il browser. */
    fun apk(versione: String) = "$pagina/download/v$versione/DoGroupGame-$versione.apk"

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
