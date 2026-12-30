package com.jovaleo.dogroupgame

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import android.util.Log
import com.jovaleo.dogroupgame.core.Aggiornamento
import com.jovaleo.dogroupgame.core.Pubblicate
import java.io.File
import kotlin.concurrent.thread

private const val APK = "application/vnd.android.package-archive"

/** Dove sta la versione scaricata, finché non la si installa. */
private fun Context.scaricata() = File(filesDir, "aggiornamento.apk")

/**
 * Tiene aggiornata l'app: cerca su GitHub una versione più nuova, la scarica e, quando è [pronta], la offre.
 * Si installa solo se qualcuno tocca «Aggiorna», e Android chiede ancora conferma.
 */
class Aggiornamenti(private val contesto: Context, private val pronta: (Aggiornamento) -> Unit) {
    private val pacchetti = contesto.packageManager
    private val questa = pacchetti.getPackageInfo(contesto.packageName, 0)
    private val apk = contesto.scaricata()
    private var ricerca: Thread? = null

    /** Non fa aspettare chi gioca. Se qualcosa va storto si gioca lo stesso, e si riprova quando l'app si riapre. */
    fun cerca() {
        if (ricerca?.isAlive == true) return
        ricerca = thread(name = "aggiornamenti", priority = Thread.MIN_PRIORITY) {
            try {
                synchronized(UNA_PER_VOLTA, ::cercaEScarica)
            } catch (errore: Exception) {
                Log.i("DoGroupGame", "L'aggiornamento è rimandato", errore)
            }
        }
    }

    private fun cercaEScarica() {
        // Quella scaricata l'ultima volta si può installare anche senza rete, e si cambia solo con una più nuova.
        val scaricata = leggi()
        offri(scaricata)
        val nuova = Pubblicate().dopo((scaricata ?: questa).versionName.orEmpty()) ?: return
        Pubblicate().scarica(nuova, apk)
        offri(leggi())
    }

    /** La versione scaricata, se viene dopo questa. Se no il file non serve: è quella appena installata, o è rovinato. */
    private fun leggi(): PackageInfo? {
        val scaricata = pacchetti.getPackageArchiveInfo(apk.path, PackageManager.GET_SIGNING_CERTIFICATES)
        if (scaricata != null && scaricata.longVersionCode > questa.longVersionCode) return scaricata
        apk.delete()
        return null
    }

    private fun offri(nuova: PackageInfo?) {
        if (nuova == null || nuova.packageName != contesto.packageName || !stessaFirma(nuova)) return
        val aggiornamento = Aggiornamento(nuova.versionName.orEmpty(), ::installa)
        Handler(Looper.getMainLooper()).post { pronta(aggiornamento) }
    }

    /** Con un'altra firma Android non la installerebbe sopra questa: capita alle versioni di prova. */
    private fun stessaFirma(nuova: PackageInfo) = nuova.signingInfo?.apkContentsSigners.orEmpty().any {
        pacchetti.hasSigningCertificate(contesto.packageName, it.toByteArray(), PackageManager.CERT_INPUT_RAW_X509)
    }

    /**
     * L'app si chiude mentre viene sostituita: l'installatore sta per conto suo, così alla fine può riaprirla.
     * Comincia ogni volta da capo, perché l'ultima può esserci rimasta aperta la pagina del permesso.
     */
    private fun installa() = contesto.startActivity(
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(Uri.parse("content://${contesto.packageName}.aggiornamento/DoGroupGame.apk"), APK)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION),
    )

    private companion object {
        /** Due ricerche insieme scriverebbero lo stesso file. */
        val UNA_PER_VOLTA = Any()
    }
}

/** Fa leggere all'installatore di Android la versione scaricata, e nient'altro. */
class AggiornamentoProvider : ContentProvider() {
    private val apk get() = requireContext().scaricata()

    override fun onCreate() = true

    override fun getType(uri: Uri) = APK

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor =
        ParcelFileDescriptor.open(apk, ParcelFileDescriptor.MODE_READ_ONLY)

    override fun query(uri: Uri, projection: Array<String>?, selection: String?, selectionArgs: Array<String>?, sortOrder: String?): Cursor {
        val colonne = projection ?: arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        val valori = colonne.map {
            when (it) {
                OpenableColumns.DISPLAY_NAME -> uri.lastPathSegment
                OpenableColumns.SIZE -> apk.length()
                else -> null
            }
        }
        return MatrixCursor(colonne, 1).apply { addRow(valori) }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?) = 0

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?) = 0
}
