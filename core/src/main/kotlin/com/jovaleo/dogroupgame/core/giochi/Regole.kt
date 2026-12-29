package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.Colori
import com.jovaleo.dogroupgame.core.Equita
import com.jovaleo.dogroupgame.core.Punto
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

// Le regole dei giochi, senza disegni: si provano da sole nei test.

/** Riflessi: lo schermo diventa verde quando nessuno se lo aspetta, e il punto va a chi tocca per primo. */
class Riflessi(val giocatori: Int, private val caso: Random) {
    /** Vero da quando lo schermo è verde finché non comincia un altro turno. */
    var verde = false
        private set

    /** Chi ha toccato prima del verde: per questo turno è fuori. */
    val fuori = BooleanArray(giocatori)
    val punti = IntArray(giocatori)

    /** Chi ha preso il punto. Due dita nello stesso istante lo prendono insieme: non sceglie il telefono. */
    var primi: Set<Int> = emptySet()
        private set

    /** I secondi passati tra il verde e il primo tocco. */
    var tempo = 0f
        private set
    private val toccato = mutableSetOf<Int>()
    private var daInizio = 0f
    private var attesa = 0f
    private var pausa = 0f

    val vincitori get() = punti.indices.filter { punti[it] >= TRAGUARDO }

    /** Finita davvero: anche l'ultimo turno si è visto abbastanza. */
    val finita get() = vincitori.isNotEmpty() && pausa <= 0

    init {
        nuovoTurno()
    }

    /** Vero se ha toccato troppo presto, ed è fuori dal turno. */
    fun tocca(chi: Int): Boolean {
        if (pausa > 0 || fuori[chi] || finita) return false
        if (verde) {
            toccato += chi
            return false
        }
        // Appena cominciato il turno arrivano ancora i tocchi di quello prima.
        if (daInizio < CALMA) return false
        fuori[chi] = true
        if (fuori.all { it }) pausa = PAUSA
        return true
    }

    enum class Evento { VERDE, PRESO }

    fun avanza(secondi: Float): Evento? {
        if (finita) return null
        if (pausa > 0) {
            pausa -= secondi
            if (pausa <= 0 && vincitori.isEmpty()) nuovoTurno()
            return null
        }
        if (!verde) {
            daInizio += secondi
            attesa -= secondi
            if (attesa > 0) return null
            verde = true
            return Evento.VERDE
        }
        tempo += secondi
        if (toccato.isEmpty()) return null
        primi = toccato.toSet()
        for (chi in primi) punti[chi]++
        pausa = PAUSA
        return Evento.PRESO
    }

    private fun nuovoTurno() {
        verde = false
        fuori.fill(false)
        primi = emptySet()
        toccato.clear()
        tempo = 0f
        daInizio = 0f
        attesa = 1.6f + caso.nextFloat() * 3.6f
    }

    companion object {
        const val TRAGUARDO = 5
        const val PAUSA = 1.9f
        const val CALMA = 0.5f
    }
}

/** Un, due, tre, stella: chi tiene premuto avanza, ma quando esce la stella deve staccare il dito. */
class Stella(val giocatori: Int, private val caso: Random) {
    /** Vero mentre si avanza, falso quando c'è la stella e bisogna stare fermi. */
    var via = false
        private set

    /** Falso finché non si è dato il primo via. */
    var iniziata = false
        private set
    val strada = FloatArray(giocatori)
    val premuto = BooleanArray(giocatori)

    /** Chi si è mosso con la stella ed è tornato alla partenza. */
    val tornato = BooleanArray(giocatori)

    /** Dov'era arrivato chi è tornato alla partenza. */
    val daDove = FloatArray(giocatori)
    private var resta = INIZIO
    private var daStella = 0f

    val finita get() = strada.any { it >= 1f }

    fun premi(chi: Int) {
        premuto[chi] = true
    }

    fun lascia(chi: Int) {
        premuto[chi] = false
    }

    /** Restituisce chi torna alla partenza in questo istante. */
    fun avanza(secondi: Float): List<Int> {
        if (finita) return emptyList()
        resta -= secondi
        if (resta <= 0) {
            via = !via
            iniziata = true
            daStella = 0f
            tornato.fill(false)
            resta = if (via) tra(1.0f, 3.2f) else tra(1.3f, 2.2f)
        }
        if (via) {
            for (i in strada.indices) if (premuto[i]) strada[i] = min(1f, strada[i] + secondi / TRAGITTO)
            return emptyList()
        }
        daStella += secondi
        if (daStella <= TOLLERANZA) return emptyList()
        val mossi = strada.indices.filter { premuto[it] && !tornato[it] && strada[it] > 0f }
        for (i in mossi) {
            daDove[i] = strada[i]
            strada[i] = 0f
            tornato[i] = true
        }
        return mossi
    }

    private fun tra(da: Float, a: Float) = da + caso.nextFloat() * (a - da)

    companion object {
        const val INIZIO = 1.4f

        /** Secondi di dito premuto per arrivare in fondo. */
        const val TRAGITTO = 7f

        /** Il tempo per accorgersi della stella e staccare il dito. */
        const val TOLLERANZA = 0.4f
    }
}

/** Quello che esce a ogni turno di una [GaraDiCarte]: la domanda, la carta giusta e tutte le carte. */
class Mano<D, T>(val domanda: D, val giusta: T, val carte: List<T>)

/**
 * Prende il punto chi tocca per primo, tra le sue carte, quella giusta. Le carte sono le stesse per
 * tutti, ma mescolate, e chi sbaglia salta il turno. Che cosa esce lo decide ogni gioco con [pesca],
 * che riceve la mano di prima per non ripeterla.
 */
open class GaraDiCarte<D, T>(
    val giocatori: Int, private val caso: Random, private val pesca: (prima: Mano<D, T>?) -> Mano<D, T>,
) {
    private var mano = pesca(null)
    private var uscita = false

    /** Niente finché la domanda non esce. */
    val domanda: D? get() = if (uscita) mano.domanda else null
    val giusta: T? get() = if (uscita) mano.giusta else null
    var carte: List<List<T>> = mescolate()
        private set
    val punti = IntArray(giocatori)

    /** Per chi salta il turno, la carta che ha sbagliato. */
    val errori = MutableList<T?>(giocatori) { null }
    var preso: Int? = null
        private set

    /** Chi ha toccato la carta giusta in questo istante. */
    private val pronti = mutableSetOf<Int>()

    // Non si sa quando esce: chi tocca a caso prima del tempo non ci guadagna.
    private var resta = attesa()

    /** Il turno è finito: qualcuno ha preso la carta, o hanno sbagliato tutti. */
    val svelata get() = preso != null || errori.all { it != null }
    val vincitore: Int? get() = punti.indices.firstOrNull { punti[it] >= TRAGUARDO }

    /** Finita davvero: anche l'ultima carta presa si è vista abbastanza. */
    val finita get() = vincitore != null && resta <= 0

    /**
     * Vero se la carta è giusta, falso se è sbagliata, niente se il tocco non vale. Il punto lo dà
     * [avanza]: tra due dita nello stesso istante sceglie il caso, e non il telefono.
     */
    fun tocca(chi: Int, carta: T): Boolean? {
        if (!uscita || svelata || errori[chi] != null || chi in pronti) return null
        if (carta == mano.giusta) return pronti.add(chi)
        errori[chi] = carta
        if (svelata) resta = PAUSA
        return false
    }

    enum class Evento { DOMANDA, PRESA }

    fun avanza(secondi: Float): Evento? {
        if (finita) return null
        if (pronti.isNotEmpty()) {
            preso = pronti.random(caso).also { punti[it]++ }
            pronti.clear()
            resta = PAUSA
            return Evento.PRESA
        }
        if (uscita && !svelata) return null
        resta -= secondi
        if (resta > 0) return null
        if (!uscita) {
            uscita = true
            return Evento.DOMANDA
        }
        if (vincitore == null) nuovoTurno()
        return null
    }

    private fun nuovoTurno() {
        mano = pesca(mano)
        uscita = false
        carte = mescolate()
        preso = null
        errori.fill(null)
        resta = attesa()
    }

    private fun mescolate() = List(giocatori) { mano.carte.shuffled(caso) }

    private fun attesa() = 0.9f + caso.nextFloat() * 1.3f

    companion object {
        const val TRAGUARDO = 5
        const val PAUSA = 1.5f
    }
}

/** Trova il simbolo: tra sei simboli si cerca quello che esce al centro, girato. */
class TrovaSimbolo(giocatori: Int, caso: Random) : GaraDiCarte<Float, Simbolo>(giocatori, caso, { prima ->
    val sei = Simbolo.entries.shuffled(caso).take(6)
    Mano(Equita.giro(giocatori, caso), sei.first { it != prima?.giusta }, sei)
}) {
    /** Di quanto è girato il simbolo al centro. */
    val giro get() = domanda ?: 0f
}

/** Calcolo lampo: lo stesso conto per tutti, e quattro risultati tra cui trovare quello giusto. */
class CalcoloLampo(giocatori: Int, caso: Random) : GaraDiCarte<String, Int>(giocatori, caso, { prima ->
    generateSequence { conto(caso) }.first { it.domanda != prima?.domanda }
}) {
    companion object {
        fun conto(caso: Random): Mano<String, Int> {
            val a = caso.nextInt(4, 10)
            val b = caso.nextInt(3, 10)
            val grande = caso.nextInt(21, 60)
            val piccolo = caso.nextInt(6, 40)
            val (domanda, giusto) = when (caso.nextInt(4)) {
                0 -> "$grande + $piccolo" to grande + piccolo
                1 -> "${grande + piccolo} − $piccolo" to grande
                2 -> "$a × $b" to a * b
                else -> "${a * b} : $b" to a
            }
            val scarti = if ('×' in domanda) setOf(a, b, 1, 2) else if (':' in domanda) setOf(1, 2, 3) else setOf(1, 2, 9, 11)
            // Quello giusto è il più piccolo dei quattro, il secondo o un altro con la stessa probabilità.
            val minori = caso.nextInt(4)
            val altri = scarti.shuffled(caso).take(minori).map { giusto - it }.toMutableList()
            altri += scarti.shuffled(caso).take(3 - minori).map { giusto + it }
            // Uno sbagliato finisce con la stessa cifra: guardare solo quella non basta.
            if (':' !in domanda) caso.nextInt(3).let { altri[it] = if (altri[it] < giusto) giusto - 10 else giusto + 10 }
            return Mano(domanda, giusto, altri + giusto)
        }
    }
}

/** I colori da riconoscere, con il nome che si legge sullo schermo. */
enum class Tinta(val nome: String, val colore: Int) {
    BLU("blu", Colori.BLU_ACCESO),
    ARANCIO("arancio", Colori.ARANCIO),
    GIALLO("giallo", Colori.GIALLO),
    VERDE("verde", Colori.VERDE),
    ROSA("rosa", Colori.ROSA),
    VIOLA("viola", Colori.VIOLA),
}

/** Colore giusto: la domanda è una parola, e la carta giusta il colore in cui è scritta. */
class ColoreGiusto(giocatori: Int, caso: Random) : GaraDiCarte<Tinta, Tinta>(giocatori, caso, { prima ->
    val quattro = Tinta.entries.shuffled(caso).take(4)
    val giusta = quattro.first { it != prima?.giusta }
    // Anche il colore che dice la parola è tra le carte, per chi ci casca.
    Mano(quattro.first { it != giusta }, giusta, quattro)
})

/**
 * Quiz: la domanda è per tutti, ma risponde solo chi si prenota per primo. Se sbaglia, o se ci pensa
 * troppo, per quella domanda è fuori e tocca agli altri.
 */
class Quiz(val giocatori: Int, private val caso: Random, private val pesca: () -> Domanda) {
    enum class Fase { ATTESA, LETTURA, RISPOSTA, SVELATA }

    enum class Evento { DOMANDA, PRENOTATO, SCADUTO, SVELATA }

    var fase = Fase.ATTESA
        private set
    lateinit var domanda: Domanda
        private set
    var risposte: List<String> = emptyList()
        private set

    /** Le risposte già provate, e sbagliate. */
    val scartate = mutableSetOf<String>()

    enum class Errore { SBAGLIATA, SCADUTA }

    /** Perché ognuno è fuori da questa domanda, o niente se è ancora in gara. */
    val fuori = arrayOfNulls<Errore>(giocatori)
    val punti = IntArray(giocatori)

    /** Chi si è prenotato, e a risposta svelata chi ha indovinato. */
    var tocca: Int? = null
        private set
    private val prenotati = mutableSetOf<Int>()
    private var durata = 0f
    private var resta = 0f

    /** Quanto manca alla fine della fase, da 1 a 0. */
    val tempo get() = (resta / durata).coerceIn(0f, 1f)
    val vincitore: Int? get() = punti.indices.firstOrNull { punti[it] >= TRAGUARDO }

    /** Finita davvero: anche l'ultima risposta si è vista abbastanza. */
    val finita get() = vincitore != null && resta <= 0

    init {
        nuova()
    }

    /** Vero se la prenotazione vale. Tra due dita nello stesso istante sceglie il caso. */
    fun prenota(chi: Int): Boolean {
        if (fase != Fase.LETTURA || fuori[chi] != null) return false
        prenotati += chi
        return true
    }

    /** Vero se è giusta, falso se è sbagliata, niente se non tocca a lui o è già stata provata. */
    fun rispondi(chi: Int, risposta: String): Boolean? {
        // Subito dopo la prenotazione può arrivare un secondo tocco sullo stesso punto.
        if (fase != Fase.RISPOSTA || chi != tocca || risposta in scartate || durata - resta < CALMA) return null
        if (risposta == domanda.giusta) {
            punti[chi]++
            passa(Fase.SVELATA, SVELATA)
            return true
        }
        scartate += risposta
        esce(Errore.SBAGLIATA)
        return false
    }

    fun avanza(secondi: Float): Evento? {
        if (finita) return null
        if (prenotati.isNotEmpty()) {
            tocca = prenotati.random(caso)
            passa(Fase.RISPOSTA, RISPOSTA)
            return Evento.PRENOTATO
        }
        resta -= secondi
        if (resta > 0) return null
        when (fase) {
            Fase.ATTESA -> {
                passa(Fase.LETTURA, LETTURA)
                return Evento.DOMANDA
            }
            Fase.LETTURA -> {
                passa(Fase.SVELATA, SVELATA)
                return Evento.SVELATA
            }
            Fase.RISPOSTA -> {
                esce(Errore.SCADUTA)
                return Evento.SCADUTO
            }
            Fase.SVELATA -> if (vincitore == null) nuova()
        }
        return null
    }

    /** Chi rispondeva è fuori. Se non può più rispondere nessuno, o resta solo quella giusta, si svela. */
    private fun esce(perche: Errore) {
        fuori[tocca!!] = perche
        tocca = null
        if (fuori.all { it != null } || scartate.size == domanda.sbagliate.size) passa(Fase.SVELATA, SVELATA) else passa(Fase.LETTURA, RILETTURA)
    }

    private fun passa(nuova: Fase, quanto: Float) {
        fase = nuova
        durata = quanto
        resta = quanto
        prenotati.clear()
    }

    private fun nuova() {
        domanda = pesca()
        risposte = (domanda.sbagliate + domanda.giusta).shuffled(caso)
        scartate.clear()
        fuori.fill(null)
        tocca = null
        passa(Fase.ATTESA, ATTESA)
    }

    companion object {
        const val TRAGUARDO = 5
        const val ATTESA = 1.3f
        const val LETTURA = 15f

        /** Dopo un errore la domanda è già stata letta. */
        const val RILETTURA = 8f
        const val RISPOSTA = 7f
        const val CALMA = 0.35f
        const val SVELATA = 2.8f
    }
}

/**
 * Sumo: sulla pedana ognuno ha una freccia che gira, e al tocco si lancia da quella parte. Chi esce dal
 * bordo cade; chi resta da solo vince il giro. Le misure partono dal centro della pedana.
 */
class Sumo(val giocatori: Int, private val caso: Random) {
    class Lottatore internal constructor(val chi: Int) {
        var x = 0f
            internal set
        var y = 0f
            internal set

        /** Dove punta la freccia. */
        var gradi = 0f
            internal set

        /** Da quanti secondi è caduto, o niente se è ancora sulla pedana. */
        var caduto: Float? = null
            internal set
        internal var vx = 0f
        internal var vy = 0f

        val inPiedi get() = caduto == null

        /** Mentre scivola non può lanciarsi di nuovo. */
        val pronto get() = inPiedi && hypot(vx, vy) < LENTO
    }

    enum class Evento { VIA, URTO, CADUTA, GIRO }

    val lottatori = List(giocatori) { Lottatore(it) }
    val punti = IntArray(giocatori)

    /** Dopo un po' la pedana si stringe: chi sta fermo a guardare prima o poi si deve muovere. */
    var raggio = RAGGIO
        private set

    /** Chi ha vinto il giro appena finito, finché non ne comincia un altro. */
    var primo: Int? = null
        private set

    /** I secondi che mancano al via, poi quelli in cui si guarda com'è finito il giro. */
    private var attesa = 0f
    private var durata = 0f
    private var verso = 1
    private var finito = false

    val inAttesa get() = !finito && attesa > 0
    val vincitore: Int? get() = punti.indices.firstOrNull { punti[it] >= TRAGUARDO }

    /** Finita davvero: anche l'ultimo giro si è visto abbastanza. */
    val finita get() = vincitore != null && attesa <= 0
    private val inPiedi get() = lottatori.filter { it.inPiedi }

    init {
        nuovoGiro()
    }

    /** Vero se si è lanciato. */
    fun lancia(chi: Int): Boolean {
        val w = lottatori[chi]
        if (inAttesa || finito || !w.pronto || inPiedi.size < 2) return false
        val r = w.gradi * PI.toFloat() / 180
        w.vx = cos(r) * LANCIO
        w.vy = sin(r) * LANCIO
        return true
    }

    fun avanza(secondi: Float): Evento? {
        if (finita) return null
        for (w in lottatori) {
            w.gradi = (w.gradi + verso * GIRO * secondi).mod(360f)
            w.caduto = w.caduto?.plus(secondi)
        }
        if (attesa > 0) {
            attesa -= secondi
            if (attesa > 0) return null
            if (!finito) return Evento.VIA
            if (vincitore == null) nuovoGiro()
            return null
        }
        durata += secondi
        if (durata > CALMA) raggio = max(STRETTA, raggio - STRINGE * secondi)
        var urto = false
        repeat(2) { if (muovi(secondi / 2)) urto = true }
        var caduta = false
        for (w in inPiedi) if (hypot(w.x, w.y) > raggio) {
            w.caduto = 0f
            caduta = true
        }
        // Chi resta da solo aspetta un attimo: se sta scivolando fuori anche lui, il giro si rifà.
        if (inPiedi.size < 2 && (inPiedi.isEmpty() || inPiedi.all { it.pronto })) {
            finito = true
            attesa = PAUSA
            primo = inPiedi.firstOrNull()?.chi?.also { punti[it]++ }
            return Evento.GIRO
        }
        return if (caduta) Evento.CADUTA else if (urto) Evento.URTO else null
    }

    /** Fa scivolare e scontrare chi è in piedi. Vero se c'è stato un urto. */
    private fun muovi(secondi: Float): Boolean {
        val loro = inPiedi
        for (w in loro) {
            val prima = hypot(w.vx, w.vy)
            if (prima == 0f) continue
            val resta = max(0f, prima - ATTRITO * secondi) / prima
            w.vx *= resta
            w.vy *= resta
            w.x += w.vx * secondi
            w.y += w.vy * secondi
        }
        var urto = false
        for (i in loro.indices) for (j in 0 until i) {
            val a = loro[i]
            val b = loro[j]
            val d = hypot(b.x - a.x, b.y - a.y)
            if (d >= 2 * GROSSO || d == 0f) continue
            val nx = (b.x - a.x) / d
            val ny = (b.y - a.y) / d
            val dentro = GROSSO - d / 2
            a.x -= nx * dentro
            a.y -= ny * dentro
            b.x += nx * dentro
            b.y += ny * dentro
            val contro = (a.vx - b.vx) * nx + (a.vy - b.vy) * ny
            if (contro <= 0) continue
            // Una botta forte spinge più di quanto pesa, così conviene attaccare.
            val spinta = contro * if (contro > LENTO) BOTTA else 0.5f
            a.vx -= nx * spinta
            a.vy -= ny * spinta
            b.vx += nx * spinta
            b.vy += ny * spinta
            urto = urto || contro > LENTO
        }
        return urto
    }

    /** Tutti alla stessa distanza dal centro, con la freccia girata allo stesso modo. */
    private fun nuovoGiro() {
        val posti = when (giocatori) {
            2 -> listOf(-90, 90)
            3 -> listOf(-150, -30, 90)
            else -> listOf(-135, -45, 135, 45)
        }
        verso = if (caso.nextBoolean()) 1 else -1
        val inizio = caso.nextInt(360)
        for (w in lottatori) {
            val r = posti[w.chi] * PI.toFloat() / 180
            w.x = cos(r) * PARTENZA
            w.y = sin(r) * PARTENZA
            w.vx = 0f
            w.vy = 0f
            w.gradi = (posti[w.chi] + inizio).mod(360).toFloat()
            w.caduto = null
        }
        raggio = RAGGIO
        durata = 0f
        primo = null
        finito = false
        attesa = ATTESA
    }

    companion object {
        const val TRAGUARDO = 3
        const val RAGGIO = 184f

        /** Il raggio di un lottatore. */
        const val GROSSO = 44f
        const val PARTENZA = 106f
        const val GIRO = 160f
        const val LANCIO = 480f
        const val ATTRITO = 900f
        const val BOTTA = 0.9f
        const val LENTO = 70f
        const val CALMA = 10f
        const val STRINGE = 7f
        const val STRETTA = 70f
        const val ATTESA = 1.3f
        const val PAUSA = 1.7f
    }
}

/**
 * Salta l'ostacolo: tutti corrono sulla stessa strada, sempre più in fretta, e al tocco saltano.
 * Chi prende tre ostacoli è fuori, e vince l'ultimo che resta.
 */
class Salta(val giocatori: Int, private val caso: Random) {
    /** Un ostacolo: dove comincia lungo la strada, quanto è lungo e quanto è alto. */
    class Ostacolo(val numero: Int, val da: Float, val lungo: Float, val alto: Float)

    class Corridore internal constructor(val chi: Int) {
        var vite = VITE
            internal set

        /** A che punto è del salto, da 0 a 1, o niente se corre. */
        var salto: Float? = null
            internal set
        val altezza get() = salto?.let { 4 * SALTO * it * (1 - it) } ?: 0f

        /** Per quanti secondi, dopo un colpo, passa attraverso gli ostacoli. */
        var colpito = 0f
            internal set

        /** Il numero dell'ostacolo che l'ha messo fuori, e a che punto della strada. */
        var uscito: Int? = null
            internal set
        var fermo = 0f
            internal set
        internal var pronto = false
        val inGara get() = vite > 0
    }

    enum class Evento { VIA, COLPO, FINE }

    val corridori = List(giocatori) { Corridore(it) }
    val ostacoli = mutableListOf<Ostacolo>()

    /** Quanta strada hanno fatto tutti. */
    var strada = 0f
        private set
    var velocita = PARTENZA
        private set
    private var attesa = ATTESA
    private var numero = 0

    val inAttesa get() = attesa > 0
    private val inGara get() = corridori.count { it.inGara }
    val finita get() = inGara < 2

    /** Più ostacoli ha visto, meglio è andata. Chi esce sullo stesso è alla pari. */
    val risultati get() = corridori.map { (it.uscito ?: (numero + 1)).toFloat() }

    init {
        aggiungi(PRIMO)
    }

    /** Vero se salta. Un tocco appena prima di atterrare vale per quando atterra. */
    fun salta(chi: Int): Boolean {
        val c = corridori[chi]
        if (!c.inGara || inAttesa || finita) return false
        val salto = c.salto
        if (salto != null) {
            c.pronto = (1 - salto) * DURATA < ANTICIPO
            return false
        }
        c.salto = 0f
        return true
    }

    fun avanza(secondi: Float): Evento? {
        // Chi è in aria torna sempre a terra, anche se è fuori o se la gara è finita.
        for (c in corridori) {
            c.salto = c.salto?.let { it + secondi / DURATA }?.takeIf { it < 1 } ?: if (c.pronto && c.inGara && !finita) 0f else null
            if (c.salto == null || c.salto == 0f) c.pronto = false
            c.colpito = max(0f, c.colpito - secondi)
        }
        if (finita) return null
        if (attesa > 0) {
            attesa -= secondi
            return if (attesa <= 0) Evento.VIA else null
        }
        velocita = min(MASSIMA, velocita + CRESCE * secondi)
        strada += velocita * secondi
        while (ostacoli.last().da < strada + VISTA) aggiungi(ostacoli.last().run { da + lungo } + velocita * (0.95f + caso.nextFloat() * 1.1f))
        var colpo = false
        for (c in corridori) {
            if (!c.inGara || c.colpito > 0) continue
            val preso = ostacoli.firstOrNull { strada + MEZZO > it.da && strada - MEZZO < it.da + it.lungo && c.altezza < it.alto - 4 } ?: continue
            c.vite--
            c.colpito = INTOCCABILE
            if (!c.inGara) {
                c.uscito = preso.numero
                c.fermo = strada
            }
            colpo = true
        }
        return if (finita) Evento.FINE else if (colpo) Evento.COLPO else null
    }

    /** Più si va forte, più un ostacolo può essere lungo: il tempo per saltarlo resta lo stesso. */
    private fun aggiungi(da: Float) {
        val lungo = 14 + caso.nextFloat() * (min(velocita * 0.32f - 36, 50f) - 14)
        ostacoli += Ostacolo(numero++, da, lungo, 22 + caso.nextFloat() * 18)
    }

    companion object {
        const val VITE = 3
        const val ATTESA = 1.4f
        const val PRIMO = 330f
        const val PARTENZA = 190f
        const val CRESCE = 5f
        const val MASSIMA = 460f

        /** Quanto è alto un salto, e quanti secondi dura. */
        const val SALTO = 84f
        const val DURATA = 0.7f
        const val ANTICIPO = 0.15f
        const val INTOCCABILE = 1.2f

        /** Metà di quello che un corridore occupa sulla strada. */
        const val MEZZO = 16f

        /** Fin dove ci sono sempre ostacoli. */
        const val VISTA = 360f
    }
}

/**
 * Tiro alla fune: ogni tocco tira la fune un pezzetto, e vince il giro chi porta il fiocco oltre
 * la sua linea. In quattro si gioca due contro due.
 */
class Fune(val giocatori: Int) {
    enum class Evento { VIA, GIRO }

    val punti = IntArray(2)

    /** Dov'è il fiocco: va verso -1 se tira di più chi sta in alto, verso 1 se tira di più chi sta in basso. */
    var posto = 0f
        private set

    /** Quanto sono lontane le linee. Dopo un po' si avvicinano, così un giro alla pari finisce. */
    var linea = 1f
        private set

    /** La squadra che ha vinto il giro, finché non ne comincia un altro. */
    var vinto: Int? = null
        private set
    private var attesa = ATTESA
    private var tempo = 0f
    private val riposo = FloatArray(giocatori)

    val inAttesa get() = attesa > 0 && vinto == null
    val vincitrice: Int? get() = punti.indices.firstOrNull { punti[it] >= TRAGUARDO }

    fun squadra(chi: Int) = squadra(chi, giocatori)

    /** Vero se il tocco vale. Troppi dita insieme valgono come uno. */
    fun tira(chi: Int): Boolean {
        if (attesa > 0 || riposo[chi] > 0) return false
        riposo[chi] = RIPOSO
        val quanto = PASSO / (giocatori / 2)
        posto += if (squadra(chi) == 0) -quanto else quanto
        return true
    }

    fun avanza(secondi: Float): Evento? {
        for (i in riposo.indices) riposo[i] = max(0f, riposo[i] - secondi)
        if (vincitrice != null) return null
        if (attesa > 0) {
            attesa -= secondi
            if (attesa > 0) return null
            // Finita la festa del giro si torna in mezzo, e si aspetta un altro via.
            if (vinto == null) return Evento.VIA
            vinto = null
            posto = 0f
            linea = 1f
            tempo = 0f
            attesa = ATTESA
            return null
        }
        tempo += secondi
        linea = (1 - (tempo - PAZIENZA) / STRINGE).coerceIn(PASSO, 1f)
        // Si guarda dopo aver contato i tocchi di tutti: non conta chi ha toccato per primo.
        if (abs(posto) < linea - 1e-4f) return null
        val squadra = if (posto < 0) 0 else 1
        punti[squadra]++
        vinto = squadra
        attesa = FESTA
        return Evento.GIRO
    }

    companion object {
        const val TRAGUARDO = 2
        const val ATTESA = 1.6f
        const val FESTA = 1.8f

        /** Quanto tira un tocco: per vincere ne servono quattordici più degli altri. */
        const val PASSO = 1f / 14

        /** Il tempo più corto tra due tocchi che valgono. */
        const val RIPOSO = 0.06f

        /** Dopo quanto le linee cominciano ad avvicinarsi, e in quanto arrivano in mezzo. */
        const val PAZIENZA = 7f
        const val STRINGE = 8f
    }
}

/**
 * Scie: ognuno guida una linea che non si ferma mai e si lascia dietro una scia. Chi tocca una scia
 * o il bordo è fuori, e l'ultimo che resta vince il giro. Si gioca su una griglia.
 */
class Scie(val giocatori: Int, val colonne: Int, val righe: Int, private val caso: Random) {
    class Linea internal constructor(val chi: Int) {
        var x = 0
            internal set
        var y = 0
            internal set

        /** Dove va: 0 in su, poi in senso orario. */
        var verso = 0
            internal set
        val dx get() = DX[verso]
        val dy get() = DY[verso]

        /** Da dove è partita e i punti in cui ha girato. */
        val angoli = mutableListOf<Punto>()
        var inGara = true
            internal set
        internal val svolte = ArrayDeque<Int>()
    }

    enum class Evento { VIA, FUORI, GIRO }

    val linee = List(giocatori) { Linea(it) }
    val punti = IntArray(giocatori)
    private val piena = BooleanArray(colonne * righe)

    /** Chi parte da ogni posto. In tre i posti non sono tutti uguali, e a ogni giro si cambia. */
    private var posti = linee.indices.shuffled(caso)

    /** Quanti secondi mancano al via. */
    var attesa = ATTESA
        private set
    private var festa = 0f
    private var velocita = PARTENZA

    /** A che punto è il passo in corso, da 0 a 1: serve a far scorrere le linee senza scatti. */
    var passo = 1f
        private set

    /** Finito il giro, chi l'ha vinto: nessuno, se gli ultimi sono usciti insieme. */
    var primo: Int? = null
        private set

    val inAttesa get() = attesa > 0
    val giroFinito get() = festa > 0
    val vincitore: Int? get() = punti.indices.firstOrNull { punti[it] >= TRAGUARDO }

    init {
        schiera()
    }

    /** Tutti partono da vicino a un lato verso l'altro, ognuno a specchio con chi ha accanto e di fronte. */
    private fun schiera() {
        piena.fill(false)
        passo = 1f
        velocita = PARTENZA
        primo = null
        val lato = colonne / 4
        val dove = when (giocatori) {
            2 -> listOf(colonne / 2 to true, colonne / 2 to false)
            3 -> listOf(lato to true, colonne - 1 - lato to true, colonne / 2 to false)
            else -> listOf(lato to true, colonne - 1 - lato to true, lato to false, colonne - 1 - lato to false)
        }
        posti = if (giocatori == 3) posti.drop(1) + posti.first() else posti.sorted()
        dove.forEachIndexed { i, (x, inAlto) ->
            linee[posti[i]].apply {
                this.x = x
                y = if (inAlto) MARGINE else righe - 1 - MARGINE
                verso = if (inAlto) 2 else 0
                inGara = true
                svolte.clear()
                angoli.clear()
                angoli += Punto(x.toFloat(), y.toFloat())
                piena[y * colonne + x] = true
            }
        }
    }

    /** Vero se la casella è nel campo e nessuno ci è ancora passato. */
    fun libera(x: Int, y: Int) = x in 0 until colonne && y in 0 until righe && !piena[y * colonne + x]

    /** Gira appena arriva alla casella dopo. Se ne possono chiedere due di fila, per tornare indietro. */
    fun gira(chi: Int, aDestra: Boolean): Boolean {
        val linea = linee[chi]
        if (!linea.inGara || inAttesa || giroFinito || linea.svolte.size >= 2) return false
        linea.svolte.addLast(if (aDestra) 1 else 3)
        return true
    }

    fun avanza(secondi: Float): Evento? {
        if (vincitore != null) return null
        if (festa > 0) {
            festa -= secondi
            if (festa <= 0) {
                schiera()
                attesa = ATTESA
            }
            return null
        }
        if (attesa > 0) {
            attesa -= secondi
            return if (attesa <= 0) Evento.VIA else null
        }
        velocita = min(MASSIMA, velocita + CRESCE * secondi)
        passo += velocita * secondi
        if (passo < 1) return null
        passo -= 1
        return muovi()
    }

    /** Tutte le linee vanno avanti di una casella nello stesso momento. */
    private fun muovi(): Evento? {
        val vive = linee.filter { it.inGara }
        for (w in vive) w.svolte.removeFirstOrNull()?.let {
            w.angoli += Punto(w.x.toFloat(), w.y.toFloat())
            w.verso = (w.verso + it) % 4
        }
        val arrivi = vive.map { (it.x + it.dx) to (it.y + it.dy) }
        val fuori = vive.filterIndexed { i, _ ->
            !libera(arrivi[i].first, arrivi[i].second) || arrivi.count { it == arrivi[i] } > 1
        }
        vive.forEachIndexed { i, w ->
            if (w in fuori) w.inGara = false
            else {
                w.x = arrivi[i].first
                w.y = arrivi[i].second
                piena[w.y * colonne + w.x] = true
            }
        }
        if (fuori.isEmpty()) return null
        val restano = vive - fuori.toSet()
        if (restano.size > 1) return Evento.FUORI
        primo = restano.firstOrNull()?.chi
        primo?.let { punti[it]++ }
        festa = FESTA
        return Evento.GIRO
    }

    companion object {
        const val TRAGUARDO = 3
        const val ATTESA = 1.8f
        const val FESTA = 2f

        /** Quante caselle al secondo, alla partenza e al massimo, e di quanto si accelera. */
        const val PARTENZA = 7.5f
        const val MASSIMA = 13f
        const val CRESCE = 0.25f

        /** Quante caselle ci sono dietro a chi parte. */
        const val MARGINE = 3

        /** Quante caselle ha il campo, più o meno, su ogni schermo. */
        const val CASELLE = 1300
        private val DX = intArrayOf(0, 1, 0, -1)
        private val DY = intArrayOf(-1, 0, 1, 0)

        /** La griglia di un campo largo [l] e alto [a]: numeri dispari, così c'è una colonna in mezzo. */
        fun griglia(l: Float, a: Float): Pair<Int, Int> {
            val lato = sqrt(l * a / CASELLE)
            fun dispari(quante: Float) = (quante / 2).toInt() * 2 + 1
            return dispari(l / lato) to dispari(a / lato)
        }
    }
}

/** Nei giochi a squadre 0 è quella che sta in alto, 1 quella in basso. */
fun squadra(chi: Int, giocatori: Int) = if (giocatori == 2) chi else chi / 2

/** Racchette: due squadre, una sopra e una sotto, e una pallina che va sempre più forte. */
class Racchette(val giocatori: Int, var l: Float, var a: Float, private val caso: Random) {
    /** Il centro di ogni racchetta, da sinistra. */
    val racchette = FloatArray(giocatori) { (minimo(it) + massimo(it)) / 2 }
    private val dove = racchette.copyOf()
    val punti = IntArray(2)
    var x = l / 2
        private set
    var y = a / 2
        private set
    private var vx = 0f
    private var vy = 0f
    private var attesa = ATTESA

    val inAttesa get() = attesa > 0
    val vincitrice: Int? get() = punti.indices.firstOrNull { punti[it] >= TRAGUARDO }

    fun squadra(chi: Int) = squadra(chi, giocatori)

    /** Quanto è alta, da sopra, la faccia della racchetta che tocca la pallina. */
    fun faccia(squadra: Int) = if (squadra == 0) BORDO + SPESSORE else a - BORDO - SPESSORE

    private fun minimo(chi: Int) = LARGA / 2 + if (giocatori == 4 && chi % 2 == 1) l / 2 else 0f
    private fun massimo(chi: Int) = (if (giocatori == 4 && chi % 2 == 0) l / 2 else l) - LARGA / 2

    fun trascina(chi: Int, verso: Float) {
        dove[chi] = verso.coerceIn(minimo(chi), massimo(chi))
    }

    fun ridimensiona(nuovaL: Float, nuovaA: Float) {
        val kx = nuovaL / l
        val ky = nuovaA / a
        l = nuovaL
        a = nuovaA
        x *= kx
        y *= ky
        for (i in racchette.indices) {
            racchette[i] = (racchette[i] * kx).coerceIn(minimo(i), massimo(i))
            dove[i] = racchette[i]
        }
    }

    enum class Evento { RIMBALZO, PUNTO }

    fun avanza(secondi: Float): Evento? {
        for (i in racchette.indices) {
            val manca = dove[i] - racchette[i]
            racchette[i] += manca.coerceIn(-RAPIDA * secondi, RAPIDA * secondi)
        }
        if (vincitrice != null) return null
        if (attesa > 0) {
            attesa -= secondi
            if (attesa <= 0) batti()
            return null
        }
        val prima = y
        x += vx * secondi
        y += vy * secondi
        if (x < RAGGIO && vx < 0 || x > l - RAGGIO && vx > 0) {
            vx = -vx
            x = x.coerceIn(RAGGIO, l - RAGGIO)
        }
        val squadra = if (vy < 0) 0 else 1
        val linea = faccia(squadra) + if (squadra == 0) RAGGIO else -RAGGIO
        val passata = if (squadra == 0) prima >= linea && y <= linea else prima <= linea && y >= linea
        if (passata) {
            val chi = racchette.indices.filter { squadra(it) == squadra }.minBy { abs(racchette[it] - x) }
            val scarto = (x - racchette[chi]) / (LARGA / 2 + RAGGIO * 0.7f)
            if (abs(scarto) <= 1) {
                rimbalza(squadra, scarto, linea)
                return Evento.RIMBALZO
            }
        }
        if (y < -RAGGIO || y > a + RAGGIO) {
            punti[if (y < 0) 1 else 0]++
            x = l / 2
            y = a / 2
            vx = 0f
            vy = 0f
            attesa = ATTESA
            return Evento.PUNTO
        }
        return null
    }

    /** Da che parte parte la pallina lo decide il caso, non chi ha appena segnato. */
    private fun batti() {
        val angolo = (caso.nextFloat() * 2 - 1) * 35 * PI.toFloat() / 180
        val verso = if (caso.nextBoolean()) 1 else -1
        vx = sin(angolo) * PARTENZA
        vy = cos(angolo) * PARTENZA * verso
    }

    /** Più si colpisce di lato, più la pallina esce inclinata. */
    private fun rimbalza(squadra: Int, scarto: Float, linea: Float) {
        val forza = min(MASSIMA, hypot(vx, vy) * 1.05f)
        val angolo = scarto * 55 * PI.toFloat() / 180
        vx = sin(angolo) * forza
        vy = cos(angolo) * forza * if (squadra == 0) 1 else -1
        y = linea
    }

    companion object {
        const val TRAGUARDO = 7
        const val LARGA = 122f
        const val SPESSORE = 26f
        const val BORDO = 26f
        const val RAGGIO = 19f
        const val ATTESA = 1.1f
        const val PARTENZA = 330f
        const val MASSIMA = 780f
        const val RAPIDA = 1500f
    }
}

/**
 * Hockey: ogni dito muove una mazza nella sua metà del campo, e in quattro nel suo quarto, e con
 * quella spinge il disco nella porta avversaria. Le porte sono in alto e in basso.
 */
class Hockey(val giocatori: Int, var l: Float, var a: Float, private val caso: Random) {
    class Mazza internal constructor(val chi: Int, var x: Float, var y: Float) {
        internal var versoX = x
        internal var versoY = y
        internal var vx = 0f
        internal var vy = 0f
    }

    enum class Evento { COLPO, GOL }

    val mazze = List(giocatori) { Mazza(it, (minimoX(it) + massimoX(it)) / 2, if (squadra(it) == 0) CASA else a - CASA) }
    val punti = IntArray(2)
    var x = l / 2
        private set
    var y = a / 2
        private set
    var vx = 0f
        private set
    var vy = 0f
        private set
    var attesa = ATTESA
        private set
    private var daSolo = 0f

    /** Quanto è larga la porta: di più in quattro, perché a difenderla si è in due. */
    val porta get() = l * if (giocatori == 4) 0.56f else 0.44f
    val inAttesa get() = attesa > 0
    val vincitrice: Int? get() = punti.indices.firstOrNull { punti[it] >= TRAGUARDO }

    fun squadra(chi: Int) = squadra(chi, giocatori)

    private fun minimoX(chi: Int) = MAZZA + if (giocatori == 4 && chi % 2 == 1) l / 2 else 0f
    private fun massimoX(chi: Int) = (if (giocatori == 4 && chi % 2 == 0) l / 2 else l) - MAZZA
    private fun minimoY(chi: Int) = MAZZA + if (squadra(chi) == 1) a / 2 else 0f
    private fun massimoY(chi: Int) = (if (squadra(chi) == 0) a / 2 else a) - MAZZA

    /** La mazza va verso il dito, senza uscire dalla sua parte. */
    fun trascina(chi: Int, x: Float, y: Float) {
        mazze[chi].versoX = x.coerceIn(minimoX(chi), massimoX(chi))
        mazze[chi].versoY = y.coerceIn(minimoY(chi), massimoY(chi))
    }

    fun ridimensiona(nuovaL: Float, nuovaA: Float) {
        val kx = nuovaL / l
        val ky = nuovaA / a
        l = nuovaL
        a = nuovaA
        x *= kx
        y *= ky
        for (m in mazze) {
            trascina(m.chi, m.x * kx, m.y * ky)
            m.x = m.versoX
            m.y = m.versoY
        }
    }

    /** Il tempo si divide in passi corti: così il disco non attraversa una mazza nemmeno quando corre. */
    fun avanza(secondi: Float): Evento? {
        var evento: Evento? = null
        val passi = ceil(secondi / PASSO).toInt()
        repeat(passi) {
            val e = passo(secondi / passi)
            if (e == Evento.GOL) return e
            if (e != null) evento = e
        }
        return evento
    }

    private fun passo(dt: Float): Evento? {
        for (m in mazze) {
            // Segue il dito da vicino, ma se quello scende lontano ci arriva di corsa e non d'un colpo.
            val manca = hypot(m.versoX - m.x, m.versoY - m.y)
            val quanto = min(1 - exp(-dt * SVELTA), RAPIDA * dt / max(manca, 1f))
            val dx = (m.versoX - m.x) * quanto
            val dy = (m.versoY - m.y) * quanto
            m.x += dx
            m.y += dy
            m.vx = dx / dt
            m.vy = dy / dt
        }
        if (vincitrice != null) return null
        if (attesa > 0) {
            attesa -= dt
            if (attesa <= 0) lancia()
            return null
        }
        val freno = exp(-dt * ATTRITO)
        vx *= freno
        vy *= freno
        x += vx * dt
        y += vy * dt
        val colpo = colpi()
        if (sponde()) {
            punti[if (y < 0) 1 else 0]++
            centra()
            return Evento.GOL
        }
        // Un disco che nessuno tocca più, perché è fermo o gira a vuoto, torna in mezzo.
        daSolo = if (colpo) 0f else daSolo + dt
        if (daSolo > PAZIENZA) centra()
        return if (colpo) Evento.COLPO else null
    }

    private fun centra() {
        x = l / 2
        y = a / 2
        vx = 0f
        vy = 0f
        attesa = ATTESA
        daSolo = 0f
    }

    /** Da che parte parte il disco lo decide il caso, non chi ha appena segnato. */
    private fun lancia() {
        val angolo = (caso.nextFloat() * 2 - 1) * 40 * PI.toFloat() / 180
        val verso = if (caso.nextBoolean()) 1 else -1
        vx = sin(angolo) * PARTENZA
        vy = cos(angolo) * PARTENZA * verso
    }

    /**
     * Il disco rimbalza sulle mazze, che non si fermano mai: più arrivano svelte, più lui va forte.
     * I colpi si contano tutti insieme: se è stretto tra due mazze non conta quale si guarda prima.
     */
    private fun colpi(): Boolean {
        var colpo = false
        var sx = 0f
        var sy = 0f
        var svx = 0f
        var svy = 0f
        for (m in mazze) {
            val dx = x - m.x
            val dy = y - m.y
            val distanza = hypot(dx, dy)
            if (distanza >= MAZZA + DISCO) continue
            val nx = if (distanza > 0.01f) dx / distanza else 0f
            val ny = if (distanza > 0.01f) dy / distanza else if (squadra(m.chi) == 0) 1f else -1f
            sx += nx * (MAZZA + DISCO - distanza)
            sy += ny * (MAZZA + DISCO - distanza)
            val contro = (vx - m.vx) * nx + (vy - m.vy) * ny
            if (contro >= 0) continue
            svx -= (1 + RIMBALZO) * contro * nx
            svy -= (1 + RIMBALZO) * contro * ny
            colpo = true
        }
        x += sx
        y += sy
        if (!colpo) return false
        vx += svx
        vy += svy
        val forza = hypot(vx, vy)
        if (forza > MASSIMA) {
            vx *= MASSIMA / forza
            vy *= MASSIMA / forza
        }
        return true
    }

    /** I rimbalzi sui bordi e sui pali. Vero se il disco è entrato in una porta. */
    private fun sponde(): Boolean {
        if (x < DISCO || x > l - DISCO) {
            vx = abs(vx) * SPONDA * if (x < DISCO) 1 else -1
            x = x.coerceIn(DISCO, l - DISCO)
        }
        val fondo = if (y < a / 2) 0f else a
        if (abs(y - fondo) >= DISCO && y in 0f..a) return false
        val palo = l / 2 + if (x < l / 2) -porta / 2 else porta / 2
        if (abs(x - l / 2) >= porta / 2) {
            vy = abs(vy) * SPONDA * if (fondo == 0f) 1 else -1
            y = if (fondo == 0f) DISCO else a - DISCO
            return false
        }
        // Davanti alla porta passa, a meno che non prenda il palo.
        val dx = x - palo
        val dy = y - fondo
        val distanza = hypot(dx, dy)
        if (distanza < DISCO && distanza > 0.01f) {
            val contro = (vx * dx + vy * dy) / distanza
            if (contro < 0) {
                vx -= (1 + SPONDA) * contro * dx / distanza
                vy -= (1 + SPONDA) * contro * dy / distanza
            }
            x = palo + dx / distanza * DISCO
            y = fondo + dy / distanza * DISCO
        }
        return y < -DISCO || y > a + DISCO
    }

    companion object {
        const val TRAGUARDO = 5
        const val MAZZA = 33f
        const val DISCO = 19f

        /** Quanto è lontana dal fondo una mazza che nessuno ha ancora toccato. */
        const val CASA = 110f
        const val ATTESA = 1.2f
        const val PARTENZA = 260f
        const val MASSIMA = 1100f
        const val ATTRITO = 0.35f
        const val RIMBALZO = 0.8f
        const val SPONDA = 0.9f

        /** Quanto in fretta la mazza raggiunge il dito, e quanto può correre al massimo. */
        const val SVELTA = 45f
        const val RAPIDA = 2400f
        const val PASSO = 0.004f

        /** Dopo quanti secondi senza un colpo il disco torna in mezzo. */
        const val PAZIENZA = 6f
    }
}

/**
 * Cinque secondi: chi è di turno fa partire il tempo, conta a mente e lo ferma quando crede che ne
 * siano passati cinque. Due tentativi a testa, e vale il migliore.
 */
class CinqueSecondi(val giocatori: Int, val primo: Int) {
    enum class Fase { PRONTO, CONTA, ESITO, FINITA }

    var fase = Fase.PRONTO
        private set
    private var turno = 0
    private var partito = 0.0

    /** Il tempo dell'ultimo tentativo, in centesimi: quelli che si leggono sullo schermo. */
    var centesimi = 0
        private set

    /** Lo scarto più piccolo di ognuno, in centesimi, prima o dopo i cinque secondi. */
    val migliori = arrayOfNulls<Int>(giocatori)

    val chi get() = (primo + turno) % giocatori
    val tentativo get() = turno / giocatori
    val ultimo get() = turno == giocatori * TENTATIVI - 1

    /** Quanti centesimi prima, o dopo se è positivo, dei cinque secondi. */
    val scarto get() = centesimi - ESATTI

    /** Chi arriva allo stesso centesimo è alla pari. */
    val risultati get() = migliori.map { -abs(it ?: Int.MAX_VALUE).toFloat() }

    /** Fa partire o ferma il tempo, che si legge da un orologio qualsiasi in secondi. Vero se è servito. */
    fun tocca(adesso: Double): Boolean {
        when (fase) {
            Fase.PRONTO -> {
                partito = adesso
                fase = Fase.CONTA
            }
            // Due tocchi attaccati sono uno sbaglio, non un tentativo.
            Fase.CONTA -> if (adesso - partito < MINIMO) return false else ferma(adesso)
            else -> return false
        }
        return true
    }

    /** Chi si dimentica di fermare il tempo prima o poi lo trova fermo. Vero se è successo adesso. */
    fun avanza(adesso: Double): Boolean {
        if (fase != Fase.CONTA || adesso - partito < MASSIMO) return false
        ferma(partito + MASSIMO)
        return true
    }

    private fun ferma(adesso: Double) {
        centesimi = ((adesso - partito) * 100).roundToInt()
        val prima = migliori[chi]
        if (prima == null || abs(scarto) < abs(prima)) migliori[chi] = scarto
        fase = Fase.ESITO
    }

    /** Il tentativo a metà non vale, per esempio perché si è messo in pausa. */
    fun annulla() {
        if (fase == Fase.CONTA) fase = Fase.PRONTO
    }

    fun avanti() {
        if (fase != Fase.ESITO) return
        if (ultimo) {
            fase = Fase.FINITA
        } else {
            turno++
            fase = Fase.PRONTO
        }
    }

    companion object {
        const val TENTATIVI = 2
        const val ESATTI = 500
        const val MINIMO = 1.0
        const val MASSIMO = 15.0
    }
}

/**
 * Coppie: dodici simboli, due carte uguali per ognuno, tutte coperte. Se ne scoprono due per volta:
 * chi trova una coppia la prende e gioca ancora, altrimenti si ricoprono e tocca al prossimo.
 */
class Coppie(val giocatori: Int, primo: Int, caso: Random) {
    val carte = Simbolo.entries.shuffled(caso).take(QUANTE).flatMap { listOf(it, it) }.shuffled(caso)

    /** Chi ha preso ogni carta. */
    private val prese = arrayOfNulls<Int>(carte.size)
    private val girate = mutableListOf<Int>()
    private var attesa = 0f
    var turno = primo
        private set

    /** Vero mentre si guardano due carte diverse, prima che si ricoprano. */
    val inAttesa get() = attesa > 0
    val finita get() = prese.all { it != null }

    /** Vero se ha scoperto la prima carta e gli manca la seconda. */
    val aMeta get() = girate.size == 1

    fun chi(carta: Int) = prese[carta]
    fun scoperta(carta: Int) = carta in girate || prese[carta] != null
    fun punti(chi: Int) = prese.count { it == chi } / 2

    /** Vero se la carta si gira: quelle già scoperte e quelle prese non contano. */
    fun scopri(carta: Int): Boolean {
        if (inAttesa || scoperta(carta)) return false
        girate += carta
        if (girate.size < 2) return true
        if (carte[girate[0]] == carte[girate[1]]) {
            for (c in girate) prese[c] = turno
            girate.clear()
        } else {
            attesa = GUARDA
        }
        return true
    }

    /** Vero quando due carte diverse si ricoprono e il turno passa. */
    fun avanza(secondi: Float): Boolean {
        if (!inAttesa) return false
        attesa -= secondi
        if (inAttesa) return false
        girate.clear()
        turno = (turno + 1) % giocatori
        return true
    }

    companion object {
        const val QUANTE = 12

        /** Per quanti secondi si vedono due carte diverse: il tempo di ricordarsele, uguale per tutti. */
        const val GUARDA = 1.5f
    }
}

/**
 * Bocce: si lancia dal basso del campo verso il pallino. Prima tirano tutti una volta, poi tira
 * sempre chi è più lontano, finché ha bocce. Vince chi ne ha una più vicina delle altre.
 */
class Bocce(val giocatori: Int, private val ordine: List<Int>, caso: Random) {
    /** Una boccia ferma o in movimento. Il pallino non è di nessuno. */
    class Boccia internal constructor(val chi: Int?, var x: Float, var y: Float, val raggio: Float, internal val massa: Float) {
        internal var vx = 0f
        internal var vy = 0f
        internal val ferma get() = vx == 0f && vy == 0f
    }

    enum class Evento { URTO, FERME }

    val pallino = Boccia(null, LARGO * (0.2f + 0.6f * caso.nextFloat()), LUNGO * (0.18f + 0.3f * caso.nextFloat()), PALLINO, 0.35f)
    val tirate = mutableListOf<Boccia>()
    private val tutte get() = tirate + pallino

    /** Quante bocce ha ognuno: meno se si è in tanti, così la partita dura uguale. */
    val aTesta = when (giocatori) {
        2 -> 4
        in 3..4 -> 3
        else -> 2
    }

    /** A chi tocca, o niente quando le bocce sono finite. */
    var turno: Int? = ordine.first()
        private set
    var inMoto = false
        private set
    val finita get() = turno == null && !inMoto

    fun restano(chi: Int) = aTesta - tirate.count { it.chi == chi }

    /** Quanto manca a una boccia per toccare il pallino, in centimetri: sul campo un'unità ne vale uno. */
    fun distanza(b: Boccia) = max(0, (hypot(b.x - pallino.x, b.y - pallino.y) - b.raggio - pallino.raggio).roundToInt())

    /** La boccia più vicina di ognuno. */
    fun migliore(chi: Int) = tirate.filter { it.chi == chi }.minByOrNull { distanza(it) }

    val risultati get() = List(giocatori) { chi -> -(migliore(chi)?.let { distanza(it) } ?: Int.MAX_VALUE).toFloat() }

    /**
     * Lancia dalla linea, con la velocità che aveva il dito. Una boccia va tanto più lontano quanto
     * più svelto è il dito, in proporzione: così la forza si impara presto. Falso se era troppo piano.
     */
    fun lancia(x: Float, dx: Float, dy: Float): Boolean {
        val chi = turno ?: return false
        val forza = hypot(dx, dy)
        if (inMoto || forza * PORTATA < MINIMO || dy > -forza * 0.25f) return false
        val velocita = sqrt(2 * ATTRITO * min(forza * PORTATA, MASSIMO))
        tirate += Boccia(chi, x.coerceIn(BOCCIA, LARGO - BOCCIA), LINEA, BOCCIA, 1f).apply {
            vx = dx / forza * velocita
            vy = dy / forza * velocita
        }
        inMoto = true
        return true
    }

    fun avanza(secondi: Float): Evento? {
        if (!inMoto) return null
        var urto = false
        val passi = ceil(secondi / PASSO).toInt()
        repeat(passi) { urto = passo(secondi / passi) || urto }
        if (tutte.any { !it.ferma }) return if (urto) Evento.URTO else null
        inMoto = false
        turno = prossimo()
        return Evento.FERME
    }

    /** Finché qualcuno non ha ancora tirato si segue l'ordine, poi tocca a chi è più lontano. */
    private fun prossimo(): Int? {
        val possono = ordine.filter { restano(it) > 0 }
        return possono.firstOrNull { restano(it) == aTesta } ?: possono.maxByOrNull { distanza(migliore(it)!!) }
    }

    private fun passo(dt: Float): Boolean {
        for (b in tutte) {
            val v = hypot(b.vx, b.vy)
            val dopo = max(0f, v - ATTRITO * dt)
            if (v > 0) {
                b.vx *= dopo / v
                b.vy *= dopo / v
            }
            b.x += b.vx * dt
            b.y += b.vy * dt
            if (b.x < b.raggio || b.x > LARGO - b.raggio) {
                b.vx = abs(b.vx) * SPONDA * if (b.x < b.raggio) 1 else -1
                b.x = b.x.coerceIn(b.raggio, LARGO - b.raggio)
            }
            if (b.y < b.raggio || b.y > LUNGO - b.raggio) {
                b.vy = abs(b.vy) * SPONDA * if (b.y < b.raggio) 1 else -1
                b.y = b.y.coerceIn(b.raggio, LUNGO - b.raggio)
            }
        }
        var urto = false
        val tutte = tutte
        for (i in tutte.indices) for (j in 0 until i) urto = urtano(tutte[i], tutte[j]) || urto
        return urto
    }

    /** Due bocce che si toccano si separano e si scambiano la spinta. Il pallino pesa meno e va più lontano. */
    private fun urtano(a: Boccia, b: Boccia): Boolean {
        val dx = b.x - a.x
        val dy = b.y - a.y
        val distanza = hypot(dx, dy)
        val manca = a.raggio + b.raggio - distanza
        if (manca <= 0) return false
        val nx = if (distanza > 0.01f) dx / distanza else 0f
        val ny = if (distanza > 0.01f) dy / distanza else 1f
        val totale = a.massa + b.massa
        a.x -= nx * manca * b.massa / totale
        a.y -= ny * manca * b.massa / totale
        b.x += nx * manca * a.massa / totale
        b.y += ny * manca * a.massa / totale
        val contro = (b.vx - a.vx) * nx + (b.vy - a.vy) * ny
        if (contro >= 0) return false
        val spinta = (1 + RIMBALZO) * contro / totale
        a.vx += spinta * b.massa * nx
        a.vy += spinta * b.massa * ny
        b.vx -= spinta * a.massa * nx
        b.vy -= spinta * a.massa * ny
        return contro < -20
    }

    companion object {
        /** Il campo, sempre delle stesse misure: chi disegna lo ingrandisce quanto serve. */
        const val LARGO = 350f
        const val LUNGO = 500f
        const val BOCCIA = 16f
        const val PALLINO = 9f

        /** Da dove si tira. */
        const val LINEA = LUNGO - 34

        /** Quanta strada fa una boccia per ogni unità al secondo del dito, e quanta almeno e al massimo. */
        const val PORTATA = 0.2f
        const val MINIMO = 50f
        const val MASSIMO = 800f
        const val ATTRITO = 230f
        const val RIMBALZO = 0.8f
        const val SPONDA = 0.5f
        const val PASSO = 0.004f
    }
}

/**
 * Ludo: con il dado si portano le pedine dalla base a casa, facendo il giro del percorso in senso
 * orario. Si esce con il 6, che fa anche tirare di nuovo. Chi arriva su una pedina di un altro la
 * rimanda alla base. Vince chi porta a casa per primo le pedine che servono.
 */
class Ludo(val giocatori: Int, private val caso: Random) {
    /** Una pedina. [passo] è quanta strada ha fatto da quando è uscita. */
    class Pedina internal constructor(val chi: Int, val numero: Int, passo: Int) {
        var passo = passo
            internal set
    }

    /**
     * L'angolo di ognuno, in senso orario da quello in alto a sinistra. In due sono opposti; in tre
     * chi ha accanto l'angolo vuoto lo decide il caso, perché i posti non sono tutti uguali.
     */
    val angoli: List<Int> = when (giocatori) {
        2 -> listOf(0, 2)
        3 -> {
            val vuoto = caso.nextInt(4)
            val primo = caso.nextInt(3)
            List(3) { (vuoto + 1 + (it + primo) % 3) % 4 }
        }
        else -> listOf(0, 1, 3, 2)
    }

    /** Quante pedine bisogna portare a casa. In tanti ne bastano meno, o la partita durerebbe il doppio. */
    val traguardo = if (giocatori == 2) PEDINE else 2

    /** Si gioca in senso orario, come si muovono le pedine. */
    private val ordine = List(giocatori) { it }.sortedBy { angoli[it] }

    /** Una pedina a testa è già uscita, così si comincia subito a muovere. */
    val pedine = List(giocatori * PEDINE) { Pedina(it / PEDINE, it % PEDINE, if (it % PEDINE == 0) 0 else BASE) }
    var turno = caso.nextInt(giocatori)
        private set

    /** Quello che ha fatto il dado, finché non si muove. */
    var dado: Int? = null
        private set

    fun aCasa(chi: Int) = pedine.count { it.chi == chi && it.passo == CASA }
    val vince get() = (0 until giocatori).firstOrNull { aCasa(it) >= traguardo }

    fun tira(): Int {
        dado?.let { return it }
        return caso.nextInt(1, 7).also { dado = it }
    }

    /** Dove arriva una pedina con il dado di adesso, o niente se non si può muovere. */
    fun arrivo(p: Pedina): Int? {
        val dado = dado ?: return null
        return when {
            p.chi != turno || p.passo == CASA -> null
            p.passo == BASE -> if (dado == 6) 0 else null
            // Per entrare in casa non serve il numero esatto.
            else -> min(p.passo + dado, CASA)
        }
    }

    val mosse get() = pedine.filter { arrivo(it) != null }

    /** Muove una pedina e restituisce quelle rimandate alla base. Niente, se non si può. */
    fun muovi(p: Pedina): List<Pedina>? {
        val dove = arrivo(p) ?: return null
        val mangiate = if (dove > GIRO) emptyList() else pedine.filter {
            it.chi != turno && it.passo in 0..GIRO && casella(it.chi, it.passo) == casella(turno, dove)
        }
        p.passo = dove
        for (m in mangiate) m.passo = BASE
        prossimo()
        return mangiate
    }

    /** Se nessuna pedina si può muovere, tocca al prossimo. */
    fun passa() {
        if (dado != null && mosse.isEmpty()) prossimo()
    }

    private fun prossimo() {
        if (dado != 6 && vince == null) turno = ordine[(ordine.indexOf(turno) + 1) % giocatori]
        dado = null
    }

    /** Il numero della casella del percorso comune, contate dalla partenza dell'angolo in alto a sinistra. */
    fun casella(chi: Int, passo: Int) = (angoli[chi] * LATO + passo) % (4 * LATO)

    /** Prima chi ha più pedine a casa, poi chi ha fatto più strada. */
    val risultati get() = List(giocatori) { chi -> aCasa(chi) * 1000f + pedine.filter { it.chi == chi }.sumOf { it.passo + 1 } }

    companion object {
        const val PEDINE = 4
        const val BASE = -1

        /** Quante caselle ci sono tra una partenza e l'altra, e l'ultima del percorso comune prima di girare verso casa. */
        const val LATO = 13
        const val GIRO = 50
        const val CASA = 56
    }
}

/**
 * Impostore: uno per volta tutti leggono la parola segreta, tranne uno che sa solo di che cosa si
 * parla. Poi ognuno dà un indizio a voce e si vota chi è. L'impostore vince se si accusa un altro,
 * oppure se, scoperto, indovina la parola.
 */
class Impostore(val giocatori: Int, val parola: Parola, caso: Random) {
    enum class Fase { GUARDA, INDIZI, VOTO, ULTIMA, FINE }

    val impostore = caso.nextInt(giocatori)

    /** Chi dà il primo indizio. Può toccare anche all'impostore: altrimenti si saprebbe che non è lui. */
    val primo = caso.nextInt(giocatori)
    var fase = Fase.GUARDA
        private set

    /** Chi ha in mano la carta, e se la sta guardando. */
    var chi = 0
        private set
    var scoperta = false
        private set
    var accusato: Int? = null
        private set
    var vinceImpostore = false
        private set

    fun scopri() {
        if (fase == Fase.GUARDA) scoperta = true
    }

    fun copri() {
        scoperta = false
    }

    /** Chi ha guardato la carta la copre e la passa. Dopo l'ultimo si danno gli indizi. */
    fun passa() {
        if (!scoperta) return
        scoperta = false
        if (chi == giocatori - 1) fase = Fase.INDIZI else chi++
    }

    fun vota() {
        if (fase == Fase.INDIZI) fase = Fase.VOTO
    }

    fun accusa(chi: Int) {
        if (fase != Fase.VOTO) return
        accusato = chi
        vinceImpostore = chi != impostore
        fase = if (vinceImpostore) Fase.FINE else Fase.ULTIMA
    }

    /** L'impostore, scoperto, ha detto la sua: gli altri sanno se è la parola giusta. */
    fun prova(giusta: Boolean) {
        if (fase != Fase.ULTIMA) return
        vinceImpostore = giusta
        fase = Fase.FINE
    }

    val risultati get() = List(giocatori) { if ((it == impostore) == vinceImpostore) 1f else 0f }
}

/**
 * Dadi bugiardi: ognuno ha cinque dadi che vede solo lui. A turno si dichiara quanti ce ne sono in
 * tutto con una faccia, sempre di più, finché qualcuno non ci crede: allora si scoprono e si contano.
 * Chi aveva ragione prende un punto, l'altro ricomincia. Il primo che arriva al traguardo vince.
 */
class DadiBugiardi(val giocatori: Int, primo: Int, private val caso: Random) {
    /** «Ce ne sono almeno quattro con il tre». */
    data class Dichiarazione(val quanti: Int, val faccia: Int)

    enum class Fase { DICHIARA, CONTA, ESITO, FINITA }

    var fase = Fase.DICHIARA
        private set

    /** In tanti ogni mano è più lunga: con meno punti la partita dura uguale. */
    val traguardo = if (giocatori < 4) 3 else 2
    val punti = IntArray(giocatori)

    /** I dadi di ognuno, in ordine. */
    var dadi = lancia()
        private set
    val quantiDadi = giocatori * DADI
    var turno = primo
        private set
    var detta: Dichiarazione? = null
        private set

    /** Chi ha fatto l'ultima dichiarazione. */
    var haDetto = primo
        private set

    /** Quanti dadi ci sono davvero con la faccia dichiarata. */
    val veri get() = dadi.sumOf { mano -> mano.count { it == detta?.faccia } }
    private val vera get() = veri >= (detta?.quanti ?: 0)

    /** Chi aveva ragione, quando qualcuno non ci crede, e chi aveva torto. */
    val vince get() = if (vera) haDetto else turno
    val perde get() = if (vera) turno else haDetto

    private fun lancia() = List(giocatori) { List(DADI) { caso.nextInt(1, 7) }.sorted() }

    /**
     * Quanti dadi con una faccia bisogna dichiarare almeno: uno in più di prima, o gli stessi se la
     * faccia è più alta. Niente, se non ci sono abbastanza dadi.
     */
    fun minimo(faccia: Int): Int? {
        val prima = detta ?: return 1
        return (if (faccia > prima.faccia) prima.quanti else prima.quanti + 1).takeIf { it <= quantiDadi }
    }

    fun dichiara(quanti: Int, faccia: Int): Boolean {
        val minimo = minimo(faccia)
        if (fase != Fase.DICHIARA || minimo == null || quanti !in minimo..quantiDadi) return false
        detta = Dichiarazione(quanti, faccia)
        haDetto = turno
        turno = (turno + 1) % giocatori
        return true
    }

    /** Chi è di turno non crede a chi ha appena dichiarato: si scoprono i dadi. */
    fun dubita(): Boolean {
        if (fase != Fase.DICHIARA || detta == null) return false
        fase = Fase.CONTA
        return true
    }

    /** I dadi sono contati: chi aveva ragione prende il punto. */
    fun conclude() {
        if (fase != Fase.CONTA) return
        punti[vince]++
        fase = Fase.ESITO
    }

    fun avanti() {
        if (fase != Fase.ESITO) return
        if (punti.max() == traguardo) {
            fase = Fase.FINITA
            return
        }
        turno = perde
        haDetto = turno
        detta = null
        dadi = lancia()
        fase = Fase.DICHIARA
    }

    val risultati get() = punti.map { it.toFloat() }

    companion object {
        const val DADI = 5
    }
}

/** Quadratini: una linea per volta, e chi chiude un quadrato lo prende e gioca ancora. */
class Quadratini(val giocatori: Int, primo: Int, val lato: Int = 5) {
    /** Una linea tra due punti vicini, che parte dal punto in [riga] e [colonna]. */
    data class Linea(val orizzontale: Boolean, val riga: Int, val colonna: Int)

    private data class Mossa(val linea: Linea, val turno: Int, val presi: List<Pair<Int, Int>>)

    private val mosse = mutableListOf<Mossa>()
    private val tracciate = mutableSetOf<Linea>()
    private val padroni = Array(lato) { IntArray(lato) { -1 } }
    var turno = primo
        private set

    val linee: Set<Linea> get() = tracciate
    val ultima: Linea? get() = mosse.lastOrNull()?.linea
    val finita get() = tracciate.size == 2 * lato * (lato + 1)

    /** Di chi è un quadrato, o -1 se è ancora aperto. */
    fun padrone(riga: Int, colonna: Int) = padroni[riga][colonna]

    fun punti(chi: Int) = padroni.sumOf { riga -> riga.count { it == chi } }

    fun esiste(linea: Linea) = with(linea) {
        riga >= 0 && colonna >= 0 &&
            riga <= (if (orizzontale) lato else lato - 1) && colonna <= (if (orizzontale) lato - 1 else lato)
    }

    fun libera(linea: Linea) = esiste(linea) && linea !in tracciate

    /** Restituisce quanti quadrati ha chiuso, o niente se la linea c'era già. */
    fun traccia(linea: Linea): Int? {
        if (!libera(linea)) return null
        tracciate += linea
        val vicini = with(linea) {
            if (orizzontale) listOf(riga - 1 to colonna, riga to colonna) else listOf(riga to colonna - 1, riga to colonna)
        }
        val presi = vicini.filter { (r, c) -> r in 0 until lato && c in 0 until lato && chiuso(r, c) }
        for ((r, c) in presi) padroni[r][c] = turno
        mosse += Mossa(linea, turno, presi)
        if (presi.isEmpty()) turno = (turno + 1) % giocatori
        return presi.size
    }

    /** Toglie l'ultima linea. Falso se non ce ne sono. */
    fun annulla(): Boolean {
        val mossa = mosse.removeLastOrNull() ?: return false
        tracciate -= mossa.linea
        for ((r, c) in mossa.presi) padroni[r][c] = -1
        turno = mossa.turno
        return true
    }

    private fun chiuso(r: Int, c: Int) =
        Linea(true, r, c) in tracciate && Linea(true, r + 1, c) in tracciate &&
            Linea(false, r, c) in tracciate && Linea(false, r, c + 1) in tracciate
}
