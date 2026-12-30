# DoGroupGame – specifica

Una app Android open source con tanti giochi brevi da fare in gruppo, da 2 a 6 persone, con un telefono solo. Il telefono sta sul tavolo: o lo schermo si divide tra i giocatori, che giocano tutti insieme, o si gioca una volta per uno.

## I posti

| Giocatori | Schermo diviso |
| --- | --- |
| 2 | Uno per lato corto |
| 3 | Due da un lato corto, uno dall'altro |
| 4 | Due per lato corto |
| 5 e 6 | I due di mezzo giocano dai lati lunghi |

Ogni zona si vede dritta per chi ci gioca: quelle in alto sono capovolte, quelle dei lati lunghi girate di un quarto.

I giocatori sono sempre in quest'ordine: Tondo (blu), Spigolo (arancio), Quadro (giallo), Fiore (verde), Duna (rosa), Bullone (viola).

## Equità

- **Immagini che guardano tutti.** Fino a quattro giocatori stanno di traverso, a 90 o 270 gradi, con il verso sorteggiato a ogni turno: sono storte allo stesso modo per tutti. In cinque o sei nessun angolo va bene per tutti, quindi si sorteggia l'angolo intero e i vantaggi si compensano. È `Equita.giro`.
- **Parole e numeri** non si girano a caso, perché si leggerebbero male: si ripetono dritti in ogni zona.
- **Stesse carte per tutti**, ma in ordine mescolato.
- **Campi comuni simmetrici**, e la partenza (della pallina, per esempio) in una direzione sorteggiata.
- **Posti che non possono essere uguali**, come in tre in Scie e in Ludo: si cambia posto a ogni giro, o si sorteggia chi ci sta.
- **Due dita nello stesso istante** non le mette in ordine il telefono: il punto va a tutti e due, o si sorteggia.
- **A turno**, chi comincia si sorteggia.

A fine partita ognuno prende un punto per ogni giocatore che ha battuto; chi ha lo stesso risultato prende gli stessi punti. I punti si sommano per tutta la serata e ripartono da zero se cambia il numero di giocatori.

## Schermate

| Schermata | Che cosa fa |
| --- | --- |
| Inizio | Si sceglie in quanti si gioca e lo schermo si divide di conseguenza. Se c'è una versione nuova si installa da qui |
| Elenco | I giochi, in due gruppi: «Schermo diviso» e «A turno». Quelli non adatti a quanti siete sono sbiaditi. In fondo c'è «Scegli a caso», per chi non decide |
| Posti | Solo a schermo diviso: ognuno tiene il dito sulla sua pedina e legge le regole; si parte quando ci sono tutti |
| Partita | Il gioco. Con il tasto indietro, o se l'app va in secondo piano, si ferma in pausa |
| Classifica | Chi ha vinto e i punti della serata; da qui rivincita o un altro gioco |
| Informazioni | Versione, licenze e indirizzo del codice |

<p>
  <img src="schermate/inizio.png" width="19%" alt="Inizio">
  <img src="schermate/elenco.png" width="19%" alt="Elenco">
  <img src="schermate/posti.png" width="19%" alt="Posti">
  <img src="schermate/quadratini.png" width="19%" alt="Quadratini">
  <img src="schermate/classifica.png" width="19%" alt="Classifica">
</p>

## Aggiornamenti

Quando si apre, l'app cerca su GitHub l'ultima versione pubblicata. Se è più nuova la offre nella prima schermata: toccando il pulsante la scarica il browser, poi si apre il file e Android chiede conferma.

L'app non la scarica e non la installa da sé: le servirebbe il permesso di installare app, che Google non ammette per aggiornarsi da soli e per cui Play Protect può bloccarla come dannosa. La 1.0.9 lo chiedeva, e su un telefono è stata bloccata.

Senza rete non cambia niente: si riprova la prossima volta che si apre. Nella richiesta non c'è niente di chi gioca, nemmeno il modello del telefono.

## Stile

- Colori pieni e piatti, uno per giocatore, con un tono chiaro e uno scuro. Neri e scritte in inchiostro `#1B1730`. Sono tutti in `Colori.kt`.
- Titoli in DynaPuff grassetto, tutto il resto in Rubik.
- Personaggi fatti di una forma semplice con la faccia: l'umore cambia con quello che succede.
- Forme grandi e tonde, da toccare senza mirare. Le scritte sono poche e corte.
- Le regole di un gioco stanno in due righe: se non ci stanno, il gioco è troppo complicato.
- Il telefono vibra per il via, lo stop, i punti e gli errori.

## I giochi

Sono nell'ordine dell'elenco. Un gioco nuovo si propone qui, con «Da fare»: le sue regole si fissano quando lo si fa.

### Schermo diviso

| Gioco | Giocatori | Come si gioca | Stato |
| --- | --- | --- | --- |
| Riflessi | 2–6 | Quando lo schermo diventa verde prende il punto il primo che tocca; chi tocca prima è fuori dal turno. Vince chi arriva a 5 | Fatto |
| Un, due, tre, stella | 2–4 | Si tiene premuto per avanzare; quando esce la stella chi non stacca torna alla partenza | Fatto |
| Sumo | 2–4 | Un solo pulsante: la freccia gira e al tocco il personaggio si lancia da quella parte. Chi resta da solo sulla pedana, che dopo un po' si stringe, vince il giro; se cadono tutti insieme si rifà. Vince chi arriva a 3 giri | Fatto, dalla [bozza](bozze/sumo.png) |
| Salta l'ostacolo | 2–4 | Tutti corrono sulla stessa strada, sempre più in fretta, e al tocco saltano. Chi prende tre ostacoli è fuori: vince l'ultimo in piedi | Fatto |
| Tiro alla fune | 2 o 4 | Chi tocca più in fretta tira la fune dalla sua parte; il giro lo vince chi porta il fiocco oltre la sua linea. Dopo un po' le linee si avvicinano. Vince chi arriva a 2 giri. In quattro si gioca a coppie | Fatto |
| Quiz a prenotazione | 2–6 | La domanda è in ogni zona; risponde tra tre risposte chi si prenota per primo, e se sbaglia passa agli altri. Mentre uno risponde la domanda non si vede. Vince chi arriva a 5 | Fatto |
| Trova il simbolo | 2–4 | Tocca per primo, tra le sue sei carte, il simbolo al centro; vince chi arriva a 5 | Fatto |
| Calcolo lampo | 2–4 | Lo stesso conto per tutti: tocca per primo il risultato giusto tra i suoi quattro; vince chi arriva a 5 | Fatto |
| Colore giusto | 2–4 | Una parola come «blu» scritta in un altro colore: si tocca il colore, non la parola; vince chi arriva a 5 | Fatto |
| Scie | 2–4 | Ognuno guida una linea che non si ferma, con due pulsanti per girare. Chi tocca una scia o il bordo è fuori, e chi resta vince il giro; se gli ultimi escono insieme si rifà. In tre si parte a turno da ogni posto. Vince chi arriva a 3 giri | Fatto |
| Racchette | 2 o 4 | Una pallina e una racchetta a testa; vince chi arriva a 7. In quattro si gioca a coppie | Fatto |
| Hockey | 2 o 4 | Con il dito si muove una mazza nella propria metà e si spinge il disco nella porta avversaria. Vince chi arriva a 5. In quattro si gioca a coppie, ognuno nel suo quarto di campo | Fatto |

### A turno

| Gioco | Giocatori | Come si gioca | Stato |
| --- | --- | --- | --- |
| Cinque secondi | 2–6 | Si fa partire il tempo, si conta a mente e lo si ferma a cinque secondi esatti. Mentre si conta lo schermo non si muove. Due tentativi a testa, e vale il più vicino | Fatto |
| Quadratini | 2–6 | Una linea per volta; chi chiude un quadrato lo prende e gioca ancora | Fatto |
| Ludo | 2–4 | Si tira il dado e si portano le pedine a casa in senso orario. Con il 6 si esce e si tira di nuovo; chi arriva su una pedina di un altro la rimanda alla base. Una pedina a testa parte già fuori. In due si portano a casa tutte e quattro, in tre o quattro ne bastano due: così dura una decina di minuti | Fatto, dalla [bozza](bozze/ludo.png) |
| Coppie | 2–6 | Ventiquattro carte coperte, due per simbolo. Se ne scoprono due per volta: chi trova una coppia la prende e gioca ancora. Vince chi ne prende di più | Fatto |
| Bocce | 2–6 | Si lancia la boccia con il dito, tanto più lontano quanto più svelto. Prima tirano tutti una volta, poi sempre chi è più lontano dal pallino; vince la boccia più vicina. Quattro bocce a testa in due, tre in tre o quattro, due in cinque o sei | Fatto |
| Impostore | 3–6 | Uno per volta si legge la parola segreta, tranne uno che sa solo di che cosa si parla. Ognuno dà un indizio a voce, poi si vota. L'impostore vince se si accusa un altro o se, scoperto, indovina la parola | Fatto, dalla [bozza](bozze/impostore.png) |
| Dadi bugiardi | 2–6 | Cinque dadi a testa, che si vedono solo tenendo premuto. A turno si dichiara quanti ce ne sono in tutto con una faccia: ogni volta uno in più, o gli stessi con una faccia più alta. Chi non ci crede li fa scoprire. Chi aveva ragione prende un punto, l'altro ricomincia; vince chi arriva a tre, o a due se si è in quattro o più | Fatto |

L'elenco viene da [questa bozza](bozze/elenco.png).
