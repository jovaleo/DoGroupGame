package com.jovaleo.dogroupgame.core

import com.jovaleo.dogroupgame.core.giochi.PartitaBocce
import com.jovaleo.dogroupgame.core.giochi.PartitaCalcolo
import com.jovaleo.dogroupgame.core.giochi.PartitaCinque
import com.jovaleo.dogroupgame.core.giochi.PartitaColore
import com.jovaleo.dogroupgame.core.giochi.PartitaCoppie
import com.jovaleo.dogroupgame.core.giochi.PartitaDadi
import com.jovaleo.dogroupgame.core.giochi.PartitaFune
import com.jovaleo.dogroupgame.core.giochi.PartitaHockey
import com.jovaleo.dogroupgame.core.giochi.PartitaImpostore
import com.jovaleo.dogroupgame.core.giochi.PartitaLudo
import com.jovaleo.dogroupgame.core.giochi.PartitaQuadratini
import com.jovaleo.dogroupgame.core.giochi.PartitaQuiz
import com.jovaleo.dogroupgame.core.giochi.PartitaRacchette
import com.jovaleo.dogroupgame.core.giochi.PartitaRiflessi
import com.jovaleo.dogroupgame.core.giochi.PartitaSalta
import com.jovaleo.dogroupgame.core.giochi.PartitaScie
import com.jovaleo.dogroupgame.core.giochi.PartitaSimbolo
import com.jovaleo.dogroupgame.core.giochi.PartitaStella
import com.jovaleo.dogroupgame.core.giochi.PartitaSumo

/** Come si gioca su un telefono solo: sono i due gruppi dell'elenco. */
enum class Modo(val titolo: String, val sotto: String) {
    SCHERMO_DIVISO("Schermo diviso", "Tutti insieme, un dito a testa"),
    A_TURNO("A turno", "Si gioca uno per volta, poi si passa il telefono"),
}

/**
 * I giochi dell'app. Per aggiungerne uno si scrive la sua [Partita] e si aggiunge qui una voce,
 * con il disegno per l'elenco in Copertine.kt.
 */
enum class Gioco(
    val titolo: String,
    val giocatori: Set<Int>,
    val modo: Modo,
    /** Le regole in due righe: ognuno le legge nella sua zona prima di cominciare. */
    val regole: String,
    val crea: (Tavolo) -> Partita,
) {
    RIFLESSI(
        "Riflessi", setOf(2, 3, 4, 5, 6), Modo.SCHERMO_DIVISO,
        "Tocca per primo quando diventa verde. Se tocchi prima, salti il turno.", ::PartitaRiflessi,
    ),
    STELLA(
        "Un, due, tre, stella", setOf(2, 3, 4), Modo.SCHERMO_DIVISO,
        "Tieni premuto per avanzare. Quando esce la stella, stacca il dito.", ::PartitaStella,
    ),
    SUMO(
        "Sumo", setOf(2, 3, 4), Modo.SCHERMO_DIVISO,
        "Tocca e ti lanci verso la freccia. Vince chi resta sulla pedana.", ::PartitaSumo,
    ),
    SALTA(
        "Salta l'ostacolo", setOf(2, 3, 4), Modo.SCHERMO_DIVISO,
        "Tocca per saltare. Hai tre vite: vince l'ultimo in piedi.", ::PartitaSalta,
    ),
    FUNE(
        "Tiro alla fune", setOf(2, 4), Modo.SCHERMO_DIVISO,
        "Tocca più in fretta che puoi e tira la fune. Vince chi arriva a 2.", ::PartitaFune,
    ),
    QUIZ(
        "Quiz a prenotazione", setOf(2, 3, 4, 5, 6), Modo.SCHERMO_DIVISO,
        "Sai la risposta? Prenotati per primo. Se sbagli, tocca agli altri.", ::PartitaQuiz,
    ),
    SIMBOLO(
        "Trova il simbolo", setOf(2, 3, 4), Modo.SCHERMO_DIVISO,
        "Tocca per primo il simbolo al centro. Se sbagli, salti il turno.", ::PartitaSimbolo,
    ),
    CALCOLO(
        "Calcolo lampo", setOf(2, 3, 4), Modo.SCHERMO_DIVISO,
        "Tocca per primo il risultato giusto. Se sbagli, salti il turno.", ::PartitaCalcolo,
    ),
    COLORE(
        "Colore giusto", setOf(2, 3, 4), Modo.SCHERMO_DIVISO,
        "Tocca il colore in cui è scritta la parola, non quello che dice.", ::PartitaColore,
    ),
    SCIE(
        "Scie", setOf(2, 3, 4), Modo.SCHERMO_DIVISO,
        "Gira con i due pulsanti. Se tocchi una scia o il bordo, sei fuori.", ::PartitaScie,
    ),
    RACCHETTE(
        "Racchette", setOf(2, 4), Modo.SCHERMO_DIVISO,
        "Trascina il dito e respingi la pallina. Vince chi arriva a 7.", ::PartitaRacchette,
    ),
    HOCKEY(
        "Hockey", setOf(2, 4), Modo.SCHERMO_DIVISO,
        "Trascina il dito e spingi il disco in porta. Vince chi arriva a 5.", ::PartitaHockey,
    ),
    CINQUE(
        "Cinque secondi", setOf(2, 3, 4, 5, 6), Modo.A_TURNO,
        "Ferma il tempo a cinque secondi esatti, contando a mente.", ::PartitaCinque,
    ),
    QUADRATINI(
        "Quadratini", setOf(2, 3, 4, 5, 6), Modo.A_TURNO,
        "Traccia una linea per volta. Chi chiude un quadrato gioca ancora.", ::PartitaQuadratini,
    ),
    LUDO(
        "Ludo", setOf(2, 3, 4), Modo.A_TURNO,
        "Tira il dado e porta a casa le pedine. Con il 6 tiri di nuovo.", ::PartitaLudo,
    ),
    COPPIE(
        "Coppie", setOf(2, 3, 4, 5, 6), Modo.A_TURNO,
        "Scopri due carte per volta. Chi trova una coppia gioca ancora.", ::PartitaCoppie,
    ),
    BOCCE(
        "Bocce", setOf(2, 3, 4, 5, 6), Modo.A_TURNO,
        "Lancia con il dito. Vince chi va più vicino al pallino.", ::PartitaBocce,
    ),
    IMPOSTORE(
        "Impostore", setOf(3, 4, 5, 6), Modo.A_TURNO,
        "Tutti sanno la parola, tranne uno. Un indizio a testa, poi si vota.", ::PartitaImpostore,
    ),
    DADI(
        "Dadi bugiardi", setOf(2, 3, 4, 5, 6), Modo.A_TURNO,
        "Dichiara sempre di più. Chi non ci crede scopre i dadi.", ::PartitaDadi,
    );

    val quanti: String
        get() = when (giocatori) {
            setOf(2, 4) -> "2 o 4 giocatori"
            else -> "${giocatori.min()}–${giocatori.max()} giocatori"
        }
}
