# DoGroupGame

Giochi di gruppo da 2 a 6 persone su un solo telefono Android, appoggiato in mezzo al tavolo. Lo schermo si divide tra i giocatori oppure si gioca una volta per uno.

Per giocare non serve internet. Non ha pubblicità e non raccoglie dati: usa la rete solo per scaricare da GitHub la sua versione nuova.

<p>
  <img src="docs/schermate/inizio.png" width="24%" alt="La prima schermata, divisa in quattro colori, chiede in quanti si gioca">
  <img src="docs/schermate/stella.png" width="24%" alt="Un, due, tre, stella: al centro c'è la stella e tutti devono stare fermi">
  <img src="docs/schermate/simbolo.png" width="24%" alt="Trova il simbolo: ognuno cerca tra le sue sei carte il simbolo che sta al centro">
  <img src="docs/schermate/racchette.png" width="24%" alt="Racchette: due contro due, con la pallina al centro del campo">
</p>
<p>
  <img src="docs/schermate/sumo.png" width="24%" alt="Sumo: quattro lottatori sulla pedana, ognuno con la freccia che dice dove si lancia">
  <img src="docs/schermate/ludo.png" width="24%" alt="Ludo: il percorso con le pedine, il dado e quante ne ha portate a casa ognuno">
  <img src="docs/schermate/bocce.png" width="24%" alt="Bocce: le bocce tirate intorno al pallino, e quanto manca a ognuno">
  <img src="docs/schermate/impostore.png" width="24%" alt="Impostore: la carta con la parola segreta, da guardare uno per volta">
</p>

## I giochi

| Gioco | Giocatori | Come si gioca |
| --- | --- | --- |
| Riflessi | 2–6 | Tocca per primo quando lo schermo diventa verde. Chi tocca prima salta il turno. |
| Un, due, tre, stella | 2–4 | Tieni premuto per avanzare e stacca il dito quando esce la stella: chi si muove torna alla partenza. |
| Sumo | 2–4 | Tocca e ti lanci verso la freccia: butta giù gli altri e resta sulla pedana. Vince chi arriva a 3 giri. |
| Salta l'ostacolo | 2–4 | Tocca per saltare, mentre la corsa va sempre più in fretta. Hai tre vite: vince l'ultimo in piedi. |
| Tiro alla fune | 2 o 4 | Tocca più in fretta che puoi e porta il fiocco oltre la tua linea. Vince chi arriva a 2 giri. In quattro si gioca a coppie. |
| Quiz a prenotazione | 2–6 | Chi sa la risposta si prenota per primo. Se sbaglia, tocca agli altri. Vince chi arriva a 5. |
| Trova il simbolo | 2–4 | Tocca per primo, tra le tue carte, il simbolo che esce al centro. Vince chi arriva a 5. |
| Calcolo lampo | 2–4 | Lo stesso conto per tutti: tocca per primo il risultato giusto. Vince chi arriva a 5. |
| Colore giusto | 2–4 | Una parola come «blu» è scritta in un altro colore: tocca il colore, non quello che dice. |
| Scie | 2–4 | Guida la tua linea con due pulsanti: chi tocca una scia o il bordo è fuori. Vince chi arriva a 3 giri. |
| Racchette | 2 o 4 | Trascina il dito e respingi la pallina. Vince chi arriva a 7. |
| Hockey | 2 o 4 | Trascina il dito e spingi il disco nella porta avversaria. Vince chi arriva a 5. In quattro si gioca a coppie. |
| Cinque secondi | 2–6 | Ferma il tempo a cinque secondi esatti, contando a mente. Vale il migliore di due tentativi. |
| Quadratini | 2–6 | Una linea per volta: chi chiude un quadrato lo prende e gioca ancora. |
| Ludo | 2–4 | Tira il dado e porta a casa le pedine. Se arrivi su quella di un altro, torna alla base. |
| Coppie | 2–6 | Scopri due carte per volta e cerca quelle uguali. Chi trova una coppia gioca ancora. |
| Bocce | 2–6 | Lancia la boccia con il dito e avvicinati al pallino. Tira sempre chi è più lontano. |
| Impostore | 3–6 | Tutti leggono la parola segreta, tranne uno. Un indizio a testa, a voce, e poi si vota. |
| Dadi bugiardi | 2–6 | Guarda i tuoi dadi di nascosto e dichiara sempre di più. Chi non ci crede li fa scoprire. |

Le regole per intero sono nella [specifica](docs/specifica.md).

## Installare l'app

Serve Android 11 o più nuovo. Dal telefono apri la pagina [Releases](../../releases), scarica l'ultimo file `.apk` e aprilo.

Poi si aggiorna da sé: quando la apri con internet cerca la versione nuova e la scarica, e nella prima schermata compare «Aggiorna». Toccalo e conferma. La prima volta Android ti chiede di permettere a DoGroupGame di installare app.

Se giocando in tre o più il telefono fa uno screenshot o perde le dita, spegni nelle sue impostazioni lo screenshot con tre dita: ce l'hanno diverse marche.

## Come si sviluppa

I giochi stanno in `core`, che è Kotlin senza Android: si provano e si guardano anche senza telefono.

```
./gradlew -p core test
```

Le prove giocano da sole, disegnano ogni schermata in `core/build/schermate` e controllano che le scritte non escano dallo schermo. Struttura e passi per aggiungere un gioco sono in [CLAUDE.md](CLAUDE.md), scritto per Claude Code ma utile a chiunque.

A ogni merge su `main` GitHub Actions costruisce l'APK, lo firma e lo pubblica in una release. La chiave di firma non sta nel repository. Servono due segreti (Settings > Secrets and variables > Actions): `ANDROID_KEYSTORE_BASE64`, la chiave scritta come testo, e `ANDROID_KEYSTORE_PASSWORD`, la sua password.

Idee, giochi e correzioni sono benvenuti: apri una issue o una pull request.

## Licenza

Il codice è open source, con licenza [MIT](LICENSE). I caratteri DynaPuff e Rubik hanno la SIL Open Font License 1.1: il testo è in [app/src/main/assets/licenze](app/src/main/assets/licenze).
