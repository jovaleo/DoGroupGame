# DoGroupGame – istruzioni per Claude Code

App Android open source, in Kotlin: giochi di gruppo da 2 a 6 persone su un solo telefono. Chi la sviluppa lo fa dal telefono con Claude e la installa dalle release di GitHub. Legge dal telefono: rispondi in italiano e in modo breve.

La specifica è in `docs/specifica.md`: posti, equità, stile e i 19 giochi. Leggi la parte che riguarda il lavoro prima di cominciare e seguila. Se qualcosa manca o non torna, chiedi invece di inventare.

## Struttura

- `core/`: libreria Kotlin senza Android, con tutto il gioco. Regole, schermate e disegni.
  - `Tavolo`: in quanti si gioca, i punti della serata e la schermata aperta. Riceve dita e tempo. `orologio` è il momento esatto, anche di un tocco; `pesca` sceglie domande e parole senza ripeterle.
  - `Schermata`: si disegna su una `Tela`, riceve `giu`, `muovi`, `su` e va avanti con `avanza`. `Menu` ha i pulsanti, `Partita` è un gioco in corso. Da `Partita` vengono `PartitaATurno`, con i pulsanti, la fascia di chi gioca e i gettoni con i punti, e `PartitaDiCarte`, per chi tocca prima la carta giusta.
  - `Gioco` (in `Catalogo.kt`): l'elenco dei giochi. `Copertine.kt` ha i disegni dell'elenco, `Disegni.kt` quelli che servono a più giochi.
  - `Zone.kt` divide lo schermo tra i giocatori, `Equita.kt` gira le immagini comuni e dà i punti.
  - `Aggiornamento.kt` trova su GitHub la versione nuova dell'app.
  - `giochi/Regole.kt`: le regole, senza disegni. `giochi/Partita….kt`: come ogni gioco si vede e si tocca. `giochi/Domande.kt` e `giochi/Parole.kt`: le domande del Quiz e le parole dell'Impostore, da allungare lì.
- `app/`: lo strato sottile per Android. `GiocoActivity` è l'unica schermata, `TavoloView` passa dita e tempo al `Tavolo`, `TelaAndroid` disegna sul Canvas, `Aggiornamenti` cerca la versione nuova e la fa scaricare dal browser. Niente regole qui.

Le misure sono in unità: lo schermo è largo almeno 390 e alto almeno 760, e l'app ingrandisce tutto. Può essere più largo che alto, sui tablet.

Dati dell'app: `applicationId` = `com.jovaleo.dogroupgame`, Android minimo 11 (API 30). L'`applicationId` non si cambia: per Android diventerebbe un'altra app.

La chiave di firma sta solo nei segreti di GitHub (`ANDROID_KEYSTORE_BASE64` e `ANDROID_KEYSTORE_PASSWORD`). Non metterla mai nel repository e non rigenerarla: gli aggiornamenti non si installerebbero più.

## Comandi

- Prove dei giochi: `./gradlew -p core test`. Con `-p core` non serve la parte Android, che la rete dell'ambiente cloud di solito non lascia scaricare: non provare a installare l'SDK Android.
- Le prove disegnano le schermate in `core/build/schermate/<formato>/<giocatori>-<gioco>-<momento>.png`. Dopo ogni modifica che si vede, guardale: anche con 2, 3, 5 e 6 giocatori e nei formati `corto` e `orizzontale`.
- Le immagini di `docs/schermate` vengono da `core/build/schermate/leggimi`, rimpicciolite a metà. Se cambia quello che si vede, si rifanno.
- L'app la costruisce GitHub Actions a ogni pull request (`android.yml`). Se cambia `app/`, `telefono.yml` ci gioca su due Android simulati e controlla che trovi la versione nuova. Controlla l'esito e, se fallisce, correggi.
- Al merge su `main` `android.yml` firma l'APK e lo pubblica in una release. Il numero di versione lo assegna il flusso: non cambiarlo a mano. È lì che l'app trova la versione nuova: se cambiano il nome della release o quello dell'APK, chi l'ha già installata non la trova più.

## Aggiungere un gioco

1. Le regole in `giochi/Regole.kt`: una classe senza disegni, che riceve il caso (`Random`) da fuori. Le sue prove in `RegoleTest.kt`.
2. La partita in `giochi/Partita….kt`: a schermo diviso estende `Partita` e disegna ogni zona con `inZona`; a turno estende `PartitaATurno`. Alla fine chiama `finita` con un risultato per giocatore, più alto se è andata meglio.
3. Se si tiene premuto o si trascina, `giaGiu` prende le dita già appoggiate da quando ci si è seduti. Se conta chi tocca prima, il punto si dà in `avanza` e non al tocco: due dita nello stesso istante non le mette in ordine il telefono.
4. Una voce in `Gioco`, con le regole in due righe corte, e il disegno in `Copertine.kt`.
5. Le prove disegnano il gioco nuovo da sole, in ogni formato e con dita a caso. Guarda le immagini. Se a caso non finirebbe mai, si aggiunge la sua `mossa` in `Aiuti.kt`.
6. La riga del gioco in `docs/specifica.md` passa a «Fatto» e nel README si aggiunge alla tabella.

## Come lavorare

- Un gioco, o una correzione, per pull request.
- Prima di tutto l'equità: nessuno deve essere avvantaggiato dal posto. Le regole sono nella specifica.
- Un solo telefono: niente account, pubblicità o raccolta di dati. I giochi non usano né la rete né permessi: la rete serve solo a sapere se c'è una versione nuova.
- Niente permesso di installare app (`REQUEST_INSTALL_PACKAGES`) e niente APK scaricati dall'app: Google non lo ammette per aggiornarsi da soli, e Play Protect può bloccarla come dannosa. La 1.0.9 lo chiedeva, e su un telefono è stata bloccata. Su un Android simulato invece passava: lì il blocco non si vede.
- Ogni giocatore si riconosce dal colore e dalla forma, mai dal solo colore.
- Nomi di classi e funzioni in italiano (`PartitaStella`, `corpoCheSta`), testi dell'interfaccia in italiano e corti: si leggono dal tavolo.
- Personaggi e disegni sono originali. Niente marchi, personaggi, suoni o caratteri di altri senza una licenza libera.
- Il repository è pubblico: nessun segreto e nessun dato personale, nemmeno nei messaggi dei commit, nelle pull request e nei registri di GitHub Actions.
