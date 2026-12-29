package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.*
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class PartitaLudo(tavolo: Tavolo) : PartitaATurno(tavolo, Gioco.LUDO) {
    /** Si tira, il dado rotola, si sceglie una pedina se ce n'è più d'una, e quella cammina. */
    private enum class Fase { TIRA, ROTOLA, SCEGLI, OBBLIGATA, NIENTE, CAMMINA, TORNA, FESTA }

    private val gara = Ludo(giocatori, tavolo.caso)
    private var fase = Fase.TIRA
    private var tempo = 0f

    /** Chi sta giocando: cambia quando la sua mossa si è vista tutta. */
    private var g = Giocatore.entries[gara.turno]
    private var fatto = 0
    private var ancora = false
    private var dito = -1
    private var scelta: Ludo.Pedina? = null

    /** Le pedine appena mangiate, con il punto da cui tornano alla base. */
    private var tornano: Map<Ludo.Pedina, Punto> = emptyMap()

    override val inMovimento get() = fase != Fase.TIRA && fase != Fase.SCEGLI

    /** Sugli schermi larghi il dado sta accanto al percorso, che così viene più grande. */
    private val alta get() = a - misure.sotto - fineTestata
    private val latoSopra get() = min(l - 30, alta - 220)
    private val latoAccanto get() = min(l - PANNELLO - 72, alta - 32)
    private val inFila get() = latoAccanto > latoSopra
    private val lato get() = max(latoSopra, latoAccanto)

    /** Quanto spazio resta in altezza, da dividere tra le parti. */
    private val resto get() = alta - 220 - lato
    private val x0 get() = if (inFila) (l - lato - 36 - PANNELLO) / 2 else (l - lato) / 2
    private val y0 get() = fineTestata + if (inFila) 16f else 14 + resto * 0.12f

    /** Il centro del riquadro con il dado e le pedine a casa. */
    private val pannelloX get() = if (inFila) x0 + lato + 36 + PANNELLO / 2 else l / 2
    private val pannelloY get() = if (inFila) y0 + lato / 2 - 12 else y0 + lato + 16 + resto * 0.24f + 73

    override fun avanza(secondi: Float) {
        tempo += secondi
        when (fase) {
            Fase.ROTOLA -> if (tempo >= ROTOLA) fermo()
            Fase.OBBLIGATA -> if (tempo >= OBBLIGATA) vai(gara.mosse.first(), Fase.CAMMINA)
            Fase.NIENTE -> if (tempo >= NIENTE) {
                gara.passa()
                prossimo()
            }
            Fase.CAMMINA -> if (tempo >= passi(scelta!!) * PASSO) arrivata()
            Fase.TORNA -> if (tempo >= TORNA) prossimo()
            Fase.FESTA -> if (tempo >= FESTA) finita(gara.risultati)
            Fase.TIRA, Fase.SCEGLI -> Unit
        }
    }

    private fun vai(pedina: Ludo.Pedina?, nuova: Fase) {
        scelta = pedina
        fase = nuova
        tempo = 0f
    }

    private fun tira() {
        if (fase != Fase.TIRA) return
        fatto = gara.tira()
        vai(null, Fase.ROTOLA)
    }

    private fun fermo() {
        tavolo.effetto(Effetto.FERMI)
        // Due pedine nello stesso posto sono la stessa mossa.
        when (gara.mosse.distinctBy { it.passo }.size) {
            0 -> vai(null, Fase.NIENTE)
            1 -> vai(null, Fase.OBBLIGATA)
            else -> vai(null, Fase.SCEGLI)
        }
    }

    private fun passi(p: Ludo.Pedina) = if (p.passo == Ludo.BASE) 2 else gara.arrivo(p)!! - p.passo

    private fun arrivata() {
        val p = scelta!!
        val prima = gara.pedine.associateWith { posto(it) }
        val mangiate = gara.muovi(p).orEmpty()
        tornano = mangiate.associateWith { prima.getValue(it) }
        when {
            gara.vince != null -> {
                tavolo.effetto(Effetto.VITTORIA)
                vai(null, Fase.FESTA)
            }
            mangiate.isNotEmpty() -> {
                tavolo.effetto(Effetto.ERRORE)
                vai(null, Fase.TORNA)
            }
            else -> {
                tavolo.effetto(if (p.passo == Ludo.CASA) Effetto.PUNTO else Effetto.TOCCO)
                prossimo()
            }
        }
    }

    private fun prossimo() {
        ancora = fatto == 6
        g = Giocatore.entries[gara.turno]
        tornano = emptyMap()
        vai(null, Fase.TIRA)
    }

    override fun giu(dito: Int, x: Float, y: Float) {
        if (fase != Fase.SCEGLI) return super.giu(dito, x, y)
        if (this.dito >= 0) return
        this.dito = dito
        scelta = vicina(x, y)
    }

    override fun muovi(dito: Int, x: Float, y: Float) {
        if (dito == this.dito) scelta = vicina(x, y)
    }

    override fun su(dito: Int, x: Float, y: Float) {
        super.su(dito, x, y)
        if (dito != this.dito) return
        val p = scelta
        staccaDita()
        if (p != null) vai(p, Fase.CAMMINA)
    }

    override fun staccaDita() {
        super.staccaDita()
        dito = -1
        if (fase == Fase.SCEGLI) scelta = null
    }

    /** La pedina che si può muovere più vicina al dito, se non è troppo lontana. */
    private fun vicina(x: Float, y: Float): Ludo.Pedina? {
        val k = lato / LATO
        fun lontana(p: Ludo.Pedina) = posto(p).let { hypot(x0 + it.x * k - x, y0 + it.y * k - y) }
        return gara.mosse.minByOrNull { lontana(it) }?.takeIf { lontana(it) < 44 }
    }

    // Il percorso si misura in unità sue: 15 caselle da 24, come nella bozza.

    /** Lo stesso punto visto da un altro angolo, girando in senso orario. */
    private fun giro(p: Punto, quarti: Int): Punto = if (quarti == 0) p else giro(Punto(LATO - p.y, p.x), quarti - 1)

    /** Il centro di una casella del percorso, per chi parte da un angolo. */
    private fun casella(angolo: Int, passo: Int): Punto = when {
        passo == Ludo.CASA -> giro(Punto(158f, 180f), angolo)
        passo > Ludo.GIRO -> giro(Punto((passo - Ludo.GIRO + 0.5f) * 24, 180f), angolo)
        else -> {
            val quale = (angolo * Ludo.LATO + passo) % (4 * Ludo.LATO)
            giro(STRADA[quale % Ludo.LATO], quale / Ludo.LATO)
        }
    }

    private fun posto(p: Ludo.Pedina): Punto {
        val angolo = gara.angoli[p.chi]
        if (p.passo != Ludo.BASE) return casella(angolo, p.passo)
        return Punto(46f + p.numero % 2 * 52 + if (angolo in 1..2) 216 else 0, 46f + p.numero / 2 * 52 + if (angolo > 1) 216 else 0)
    }

    override fun disegna(tela: Tela) = with(tela) {
        rettangolo(0f, 0f, l, a, 0f, Colori.BIANCO)
        val titolo = if (fase == Fase.FESTA) listOf(g.nome, "è arrivato!") else listOf("Tocca a", g.nome)
        testata(g, titolo, sotto(), if (fase == Fase.FESTA) Umore.FELICE else if (fase == Fase.NIENTE) Umore.ZITTO else Umore.CALMO)
        con(x0, y0, fattore = lato / LATO) {
            percorso()
            if (fase == Fase.SCEGLI) mosse()
            pedine()
        }
        dado()
        aCasa()
        scritta("Con il 6 si esce e si tira di nuovo", pannelloX, pannelloY + if (inFila) 110f else 93 + resto * 0.2f, 16f, Colori.GRIGIO, Carattere.TESTO)
    }

    private fun sotto() = when (fase) {
        Fase.TIRA -> if (ancora) "Hai fatto 6: tira ancora!" else "Tira il dado"
        Fase.ROTOLA -> "Rotola…"
        Fase.SCEGLI -> "Hai fatto $fatto: quale muovi?"
        Fase.NIENTE -> "Hai fatto $fatto: niente da muovere"
        Fase.TORNA -> if (tornano.size == 1) "Mangiata! Torna alla base" else "Mangiate! Tornano alla base"
        Fase.OBBLIGATA, Fase.CAMMINA -> "Hai fatto $fatto"
        Fase.FESTA -> "Le sue pedine sono a casa"
    }

    private fun Tela.percorso() {
        rettangolo(0f, 0f, LATO, LATO, 24f, Colori.INCHIOSTRO)
        fun quadretto(p: Punto, colore: Int) = rettangolo(p.x - 10.5f, p.y - 10.5f, 21f, 21f, 5f, colore)
        for (angolo in 0..3) {
            val suo = Giocatore.entries.getOrNull(gara.angoli.indexOf(angolo))
            for (passo in 0 until Ludo.LATO) quadretto(casella(angolo, passo), if (passo == 0 && suo != null) suo.colore else Colori.BIANCO)
            for (passo in Ludo.GIRO + 1 until Ludo.CASA) quadretto(casella(angolo, passo), suo?.colore ?: Colori.NOTTE)
            con(180f, 180f, angolo * 90f) { forma(SPICCHIO, suo?.colore ?: Colori.NOTTE) }
            val x = if (angolo in 1..2) 222f else 6f
            val y = if (angolo > 1) 222f else 6f
            rettangolo(x, y, 132f, 132f, 20f, suo?.colore ?: Colori.NOTTE)
            if (suo != null) for (i in 0 until Ludo.PEDINE) cerchio(x + 40 + i % 2 * 52, y + 40 + i / 2 * 52, 22f, suo.chiaro)
        }
    }

    /** Un cerchio rosa intorno a quelle che si possono muovere; per quella sotto il dito, anche dove arriva. */
    private fun Tela.mosse() {
        for (p in gara.mosse) posto(p).let { anello(it.x, it.y, 18f, 4.5f, Colori.ROSA) }
        val p = scelta ?: return
        val angolo = gara.angoli[p.chi]
        val fine = gara.arrivo(p)!!
        for (passo in max(p.passo, 0) + 1 until fine) casella(angolo, passo).let {
            cerchio(it.x, it.y, 5f, if (passo > Ludo.GIRO) g.chiaro else g.colore)
        }
        casella(angolo, fine).let { anello(it.x, it.y, 14f, 4.5f, Colori.ROSA) }
    }

    private fun Tela.pedine() {
        val ferme = gara.pedine.filter { it.passo != Ludo.CASA && it !in tornano && !(fase == Fase.CAMMINA && it === scelta) }
        for (insieme in ferme.groupBy { posto(it) }) {
            val quante = insieme.value.size
            insieme.value.forEachIndexed { i, p ->
                val dx = if (quante == 1) 0f else if (i % 2 == 0) -6f else 6f
                val dy = if (quante < 3) 0f else if (i < 2) -6f else 6f
                pedina(Giocatore.entries[p.chi], insieme.key.x + dx, insieme.key.y + dy, if (quante == 1) 29f else 21f, chiara = sulSuo(p.passo))
            }
        }
        for ((p, da) in tornano) {
            val t = if (fase == Fase.TORNA) (tempo / TORNA).coerceAtMost(1f) else 1f
            val a = posto(p)
            pedina(Giocatore.entries[p.chi], da.x + (a.x - da.x) * t, da.y + (a.y - da.y) * t, 29f, umore = Umore.FUORI, gradi = 360 * t)
        }
        val p = scelta
        if (fase == Fase.CAMMINA && p != null) {
            val fatti = (tempo / PASSO).coerceAtMost(passi(p).toFloat())
            val intero = min(fatti.toInt(), passi(p) - 1)
            val t = fatti - intero
            val angolo = gara.angoli[p.chi]
            // Uscire dalla base è un salto solo, un po' più lungo.
            val da = if (p.passo == Ludo.BASE) posto(p) else casella(angolo, p.passo + intero)
            val a = if (p.passo == Ludo.BASE) casella(angolo, 0) else casella(angolo, p.passo + intero + 1)
            val quanto = if (p.passo == Ludo.BASE) fatti / passi(p) else t
            val salto = sin(quanto * PI.toFloat()) * 8
            pedina(g, da.x + (a.x - da.x) * quanto, da.y + (a.y - da.y) * quanto - salto, 29 + salto / 2, chiara = sulSuo(p.passo + intero + if (t > 0.5f) 1 else 0))
        }
    }

    /** Vero dove la casella è del colore della pedina, che allora si disegna chiara. */
    private fun sulSuo(passo: Int) = passo == 0 || passo > Ludo.GIRO

    private fun Tela.dado() {
        val x = pannelloX - PANNELLO / 2
        val y = pannelloY - 73
        val p = Pulsante(x, y, 138f, 146f, ::tira)
        pulsanti = if (fase == Fase.TIRA) listOf(p) else emptyList()
        val dentro = if (p.premuto) 4f else 0f
        con(0f, 8f) { dado(0, x + 69, y + 69, 138f, g.scuro, g.scuro) }
        val rotola = fase == Fase.ROTOLA
        val faccia = if (rotola) 1 + (tempo / 0.07f).toInt() * 5 % 6 else fatto
        dado(if (fase == Fase.TIRA) 0 else faccia, x + 69, y + 69 + dentro, 138f, g.colore, g.scritte, if (rotola) sin(tempo * 30) * 9 else 0f)
        if (fase == Fase.TIRA) scritta("Tira!", x + 69, y + 69 + dentro, 46f, g.scritte, Carattere.TITOLO)
    }

    /** Quante pedine ha già portato a casa ognuno, di quelle che servono. */
    private fun Tela.aCasa() {
        val x = pannelloX - PANNELLO / 2 + 172
        val alto = pannelloY - (giocatori * 32 + 22) / 2f
        testo("Pedine a casa", x, alto + 14, 17f, Colori.INCHIOSTRO, Carattere.FORTE, Allinea.SINISTRA)
        for (chi in Giocatore.entries.take(giocatori)) {
            val y = alto + 40 + chi.ordinal * 32
            pedina(chi, x + 14, y, 26f)
            for (i in 0 until gara.traguardo) {
                val cx = x + 48 + i * 27
                if (i < gara.aCasa(chi.ordinal)) cerchio(cx, y, 11f, chi.scuro) else anello(cx, y, 9.5f, 3f, chi.scuro)
            }
        }
    }

    private companion object {
        /** Il lato del percorso, nelle sue unità, e quanto è largo il riquadro con il dado. */
        const val LATO = 360f
        const val PANNELLO = 342f

        // Quanti secondi dura ogni momento.
        const val ROTOLA = 0.6f
        const val OBBLIGATA = 0.4f
        const val NIENTE = 1.2f
        const val PASSO = 0.13f
        const val TORNA = 0.6f
        const val FESTA = 2f

        /** Le prime tredici caselle di chi parte in alto a sinistra: per gli altri sono le stesse, girate. */
        val STRADA = listOf(1 to 6, 2 to 6, 3 to 6, 4 to 6, 5 to 6, 6 to 5, 6 to 4, 6 to 3, 6 to 2, 6 to 1, 6 to 0, 7 to 0, 8 to 0)
            .map { (colonna, riga) -> Punto(colonna * 24 + 12f, riga * 24 + 12f) }

        /** Lo spicchio di casa a sinistra del centro. */
        val SPICCHIO = Tracciato.da("M0 0L-34-34V34z")
    }
}
