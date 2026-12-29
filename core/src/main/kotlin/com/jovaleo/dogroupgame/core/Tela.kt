package com.jovaleo.dogroupgame.core

enum class Carattere { TITOLO, TESTO, FORTE }

enum class Allinea { SINISTRA, CENTRO, DESTRA }

/**
 * Dove si disegna. L'app la realizza con il Canvas di Android, i test con un'immagine Java:
 * così le schermate si provano e si guardano anche senza telefono.
 *
 * Le misure sono in unità: lo schermo è largo almeno 390 e alto almeno 760.
 */
interface Tela {
    fun rettangolo(x: Float, y: Float, l: Float, a: Float, raggio: Float, colore: Int)
    fun bordo(x: Float, y: Float, l: Float, a: Float, raggio: Float, spessore: Float, colore: Int)
    fun cerchio(x: Float, y: Float, r: Float, colore: Int)

    /** Con [passo] maggiore di zero la linea diventa una fila di puntini. */
    fun anello(x: Float, y: Float, r: Float, spessore: Float, colore: Int, passo: Float = 0f)
    fun linea(x1: Float, y1: Float, x2: Float, y2: Float, spessore: Float, colore: Int, passo: Float = 0f)
    fun forma(tracciato: Tracciato, colore: Int)
    fun contorno(tracciato: Tracciato, spessore: Float, colore: Int, passo: Float = 0f)

    /** Scrive su una riga; [base] è l'altezza su cui poggiano le lettere. */
    fun testo(testo: String, x: Float, base: Float, corpo: Float, colore: Int, carattere: Carattere, allinea: Allinea)
    fun larghezza(testo: String, corpo: Float, carattere: Carattere): Float

    fun salva()
    fun ripristina()
    fun sposta(dx: Float, dy: Float)
    fun ruota(gradi: Float)
    fun ingrandisci(fattore: Float)
}

/** Disegna spostando, girando e ingrandendo il foglio, poi lo rimette com'era. */
inline fun Tela.con(dx: Float = 0f, dy: Float = 0f, gradi: Float = 0f, fattore: Float = 1f, disegno: () -> Unit) {
    salva()
    sposta(dx, dy)
    if (gradi != 0f) ruota(gradi)
    if (fattore != 1f) ingrandisci(fattore)
    disegno()
    ripristina()
}

/** Scritta centrata in un punto, in orizzontale e in verticale. */
fun Tela.scritta(testo: String, cx: Float, cy: Float, corpo: Float, colore: Int, carattere: Carattere = Carattere.FORTE) =
    testo(testo, cx, cy + corpo * 0.35f, corpo, colore, carattere, Allinea.CENTRO)

/** Più righe centrate in un punto. */
fun Tela.righe(righe: List<String>, cx: Float, cy: Float, corpo: Float, passo: Float, colore: Int, carattere: Carattere) =
    righe.forEachIndexed { i, riga -> scritta(riga, cx, cy + (i - (righe.size - 1) / 2f) * passo, corpo, colore, carattere) }

/** Il corpo più grande, fino a [corpo], con cui [testo] sta in [spazio]. */
fun Tela.corpoCheSta(testo: String, spazio: Float, corpo: Float, carattere: Carattere): Float {
    val larga = larghezza(testo, corpo, carattere)
    return if (larga <= spazio) corpo else corpo * spazio / larga
}

/** Divide un testo in righe non più larghe di [spazio]. */
fun Tela.aCapo(testo: String, spazio: Float, corpo: Float, carattere: Carattere): List<String> {
    val righe = mutableListOf<String>()
    var riga = ""
    for (parola in testo.split(' ')) {
        val prova = if (riga.isEmpty()) parola else "$riga $parola"
        if (riga.isNotEmpty() && larghezza(prova, corpo, carattere) > spazio) {
            righe += riga
            riga = parola
        } else {
            riga = prova
        }
    }
    if (riga.isNotEmpty()) righe += riga
    return righe
}
