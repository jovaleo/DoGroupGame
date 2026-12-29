package com.jovaleo.dogroupgame.core.giochi

/** Una domanda del quiz, con la risposta giusta e due sbagliate. */
data class Domanda(val testo: String, val giusta: String, val sbagliate: List<String>)

/**
 * Le domande del quiz, scritte apposta per l'app. Una per riga: la domanda, la risposta giusta e due
 * sbagliate. Devono valere anche tra dieci anni e stare in una zona piccola: non più di 60 lettere
 * la domanda e 19 le risposte.
 */
val DOMANDE: List<Domanda> = """
# Italia
Qual è il fiume più lungo d'Italia? | Po | Tevere | Adige
Qual è il lago più grande d'Italia? | Garda | Como | Trasimeno
In quale regione si trova l'Etna? | Sicilia | Campania | Calabria
Qual è il capoluogo della Basilicata? | Potenza | Matera | Campobasso
Qual è il capoluogo dell'Umbria? | Perugia | Terni | Ancona
Qual è il capoluogo del Molise? | Campobasso | Isernia | L'Aquila
Qual è la regione italiana più estesa? | Sicilia | Piemonte | Sardegna
Qual è la regione italiana più piccola? | Valle d'Aosta | Molise | Liguria
Quante sono le regioni italiane? | 20 | 18 | 22
Quale stretto separa la Sicilia dalla Calabria? | Messina | Otranto | Bonifacio
In quale regione si trovano i trulli di Alberobello? | Puglia | Basilicata | Sicilia
In quale regione si trovano le Cinque Terre? | Liguria | Toscana | Campania
In quale regione si trova la Costa Smeralda? | Sardegna | Sicilia | Puglia
In quale regione si trova Matera? | Basilicata | Puglia | Calabria
Quale fiume attraversa Roma? | Tevere | Arno | Po
Quale fiume attraversa Firenze? | Arno | Tevere | Adige
Quale mare bagna Rimini? | Adriatico | Tirreno | Ionio
Quale mare bagna Genova? | Ligure | Adriatico | Ionio
Quale vulcano distrusse Pompei? | Vesuvio | Etna | Stromboli
In quale città si trova il Ponte Vecchio? | Firenze | Venezia | Verona
In quale città si trova la Mole Antonelliana? | Torino | Milano | Genova
In quale città si trova il Colosseo? | Roma | Verona | Napoli
In quale città si trova il teatro alla Scala? | Milano | Napoli | Venezia
In quale città si trova il Maschio Angioino? | Napoli | Palermo | Bari
In quale città si corre il Palio in Piazza del Campo? | Siena | Asti | Ferrara
Quale città è famosa per la torre pendente? | Pisa | Lucca | Siena
Quale città italiana ha le gondole? | Venezia | Trieste | Ravenna
Quale piccolo Stato si trova dentro Roma? | Vaticano | San Marino | Monaco
Qual è la residenza del presidente della Repubblica? | Quirinale | Montecitorio | Palazzo Madama
Dove si riunisce la Camera dei deputati? | Montecitorio | Quirinale | Palazzo Madama
Quale colore sta al centro della bandiera italiana? | Bianco | Verde | Rosso
Quale festa cade il 25 aprile in Italia? | Liberazione | Repubblica | Epifania
Quale festa cade il 2 giugno in Italia? | Repubblica | Liberazione | Ferragosto
In che giorno cade Ferragosto? | 15 agosto | 1 agosto | 31 agosto
Quale moneta si usava in Italia prima dell'euro? | Lira | Franco | Marco

# Mondo
Qual è la capitale della Francia? | Parigi | Lione | Marsiglia
Qual è la capitale dell'Australia? | Canberra | Sydney | Melbourne
Qual è la capitale del Canada? | Ottawa | Toronto | Montréal
Qual è la capitale del Brasile? | Brasilia | Rio de Janeiro | San Paolo
Qual è la capitale della Turchia? | Ankara | Istanbul | Smirne
Qual è la capitale del Portogallo? | Lisbona | Porto | Madrid
Qual è la capitale del Giappone? | Tokyo | Kyoto | Osaka
Qual è la capitale della Norvegia? | Oslo | Stoccolma | Copenaghen
Qual è la capitale della Grecia? | Atene | Sparta | Salonicco
Qual è la capitale dell'Irlanda? | Dublino | Belfast | Cork
Qual è la capitale della Polonia? | Varsavia | Cracovia | Praga
Qual è la capitale dell'Ungheria? | Budapest | Bucarest | Vienna
Qual è l'oceano più grande? | Pacifico | Atlantico | Indiano
Qual è il monte più alto sul livello del mare? | Everest | K2 | Kilimangiaro
Qual è il monte più alto delle Alpi? | Monte Bianco | Cervino | Monte Rosa
Qual è il Paese più grande del mondo? | Russia | Canada | Cina
Qual è lo Stato più piccolo del mondo? | Vaticano | Monaco | San Marino
Qual è l'isola più grande del Mediterraneo? | Sicilia | Sardegna | Cipro
In quale continente si trova il deserto del Sahara? | Africa | Asia | Oceania
Quale continente è quasi tutto coperto dal ghiaccio? | Antartide | Oceania | Asia
Quale fiume attraversa Londra? | Tamigi | Senna | Danubio
Quale fiume attraversa Parigi? | Senna | Loira | Reno
In quale Paese si trovano le piramidi di Giza? | Egitto | Messico | Perù
In quale Paese si trova Machu Picchu? | Perù | Messico | Cile
In quale Paese si trova il Taj Mahal? | India | Iran | Egitto
In quale Paese si parla portoghese? | Brasile | Perù | Argentina
Quale lingua si parla in Austria? | Tedesco | Austriaco | Ungherese
Con quale Paese confina il Portogallo? | Spagna | Francia | Marocco
Quale canale unisce il Mediterraneo al Mar Rosso? | Suez | Panama | Corinto
Quale mare si trova tra l'Italia e la Croazia? | Adriatico | Tirreno | Ionio
In quale città si trova la Torre Eiffel? | Parigi | Londra | Bruxelles
In quale città si trova il Big Ben? | Londra | Dublino | New York
In quale città si trova la Sagrada Família? | Barcellona | Madrid | Siviglia
In quale città americana c'è la Statua della Libertà? | New York | Boston | Chicago
Quale città è chiamata la Città eterna? | Roma | Atene | Parigi
Quale Paese ha una foglia d'acero sulla bandiera? | Canada | Austria | Danimarca
Di che colore è il cerchio sulla bandiera giapponese? | Rosso | Giallo | Bianco
Quale di queste bandiere non è un rettangolo? | Nepal | India | Cina
Qual è la moneta del Regno Unito? | Sterlina | Euro | Dollaro
Qual è la moneta del Giappone? | Yen | Yuan | Won
In quale stagione cade gennaio in Australia? | Estate | Inverno | Autunno

# Animali e piante
Qual è l'animale più grande del mondo? | Balenottera azzurra | Elefante | Squalo balena
Qual è l'animale terrestre più veloce? | Ghepardo | Leone | Cavallo
Qual è l'animale più alto? | Giraffa | Elefante | Cammello
Qual è il felino più grande? | Tigre | Leone | Giaguaro
Quale felino ha la criniera? | Leone | Tigre | Leopardo
Quante zampe ha un ragno? | 8 | 6 | 10
Quante zampe ha un insetto? | 6 | 8 | 4
Quanti cuori ha un polpo? | 3 | 1 | 2
Quante gobbe ha un dromedario? | Una | Due | Nessuna
Quante braccia ha di solito una stella marina? | 5 | 4 | 8
Quale uccello non sa volare? | Struzzo | Cigno | Fenicottero
Quale uccello è il simbolo della pace? | Colomba | Aquila | Gufo
Come si chiama il piccolo della mucca? | Vitello | Puledro | Agnello
Come si chiama il piccolo della pecora? | Agnello | Capretto | Vitello
Come si chiama il piccolo del cavallo? | Puledro | Vitello | Mulo
Come si chiama il verso del cavallo? | Nitrito | Raglio | Muggito
Come si chiama il verso dell'asino? | Raglio | Nitrito | Grugnito
Quale animale barrisce? | Elefante | Leone | Cervo
Che cosa mangia soprattutto il panda gigante? | Bambù | Pesce | Eucalipto
Quali foglie mangia il koala? | Eucalipto | Bambù | Ulivo
Quale animale costruisce dighe? | Castoro | Lontra | Tasso
Quale insetto fa il miele? | Ape | Vespa | Formica
Quale animale produce la seta per i tessuti? | Un bruco | Un ragno | Una capra
Quale mammifero vola davvero? | Pipistrello | Scoiattolo | Pinguino
Quale animale dorme a testa in giù? | Pipistrello | Gufo | Volpe
Dove vivono i pinguini in natura? | Antartide | Polo Nord | Siberia
Quale rettile è famoso perché cambia colore? | Camaleonte | Iguana | Coccodrillo
Di che cosa è fatto il corno del rinoceronte? | Cheratina | Avorio | Osso
Di che colore sono le penne del merlo maschio? | Nere | Grigie | Marroni
Quale animale ha impronte simili alle nostre? | Koala | Cane | Cavallo
Come si chiama un gruppo di lupi? | Branco | Stormo | Gregge
Come si chiama un gruppo di pecore? | Gregge | Stormo | Sciame
Come si chiama un gruppo di api? | Sciame | Stormo | Banco
Come si chiama un gruppo di pesci? | Banco | Sciame | Gregge
Come si chiama la casa delle api? | Alveare | Nido | Tana
Quale albero fa le ghiande? | Quercia | Faggio | Pino
Quale albero fa le pigne? | Pino | Quercia | Ulivo
Quale fiore si gira verso il sole? | Girasole | Papavero | Tulipano
Che cos'è il pomodoro, per i botanici? | Un frutto | Una radice | Un fiore
Quale di questi cresce sottoterra? | Patata | Zucchina | Melanzana

# Scienza
Qual è l'organo più esteso del corpo umano? | Pelle | Fegato | Stomaco
Quante ossa ha un adulto? | 206 | 156 | 306
Quanti denti ha un adulto, con quelli del giudizio? | 32 | 28 | 36
Quale organo pompa il sangue? | Cuore | Fegato | Polmone
Dove si trova il femore? | Nella gamba | Nel braccio | Nella schiena
Dove si trova il timpano? | Nell'orecchio | Nel naso | Nell'occhio
Quale vitamina produciamo grazie al sole? | D | C | A
A quanti gradi bolle l'acqua al livello del mare? | 100 | 90 | 120
A quanti gradi gela l'acqua? | 0 | 4 | 10
Qual è la formula dell'acqua? | H2O | CO2 | O2
Quale gas serve per respirare? | Ossigeno | Elio | Idrogeno
Quale gas c'è di più nell'aria? | Azoto | Ossigeno | Elio
Quale pianeta è il più vicino al Sole? | Mercurio | Venere | Marte
Qual è il pianeta più grande del sistema solare? | Giove | Saturno | Nettuno
Quale pianeta è chiamato il pianeta rosso? | Marte | Venere | Giove
Quale pianeta ha gli anelli più grandi? | Saturno | Marte | Mercurio
Quanti pianeti ha il sistema solare? | 8 | 9 | 7
Che cos'è il Sole? | Una stella | Un pianeta | Una cometa
Quanto impiega la Terra a girare intorno al Sole? | Un anno | Un mese | Un giorno
Quanto impiega la Terra a girare su sé stessa? | Un giorno | Un mese | Un anno
Chi fu il primo uomo sulla Luna? | Neil Armstrong | Jurij Gagarin | Buzz Aldrin
Chi fu il primo uomo nello spazio? | Jurij Gagarin | Neil Armstrong | John Glenn
Che cosa attira il ferro? | Una calamita | Una candela | Una moneta
Quale metallo è liquido a temperatura ambiente? | Mercurio | Piombo | Stagno
Qual è il simbolo chimico dell'oro? | Au | Or | Ag
Qual è il simbolo chimico del ferro? | Fe | Fr | Ir
Qual è il minerale più duro? | Diamante | Quarzo | Gesso
Quale strumento misura la temperatura? | Termometro | Barometro | Cronometro
Quale strumento registra i terremoti? | Sismografo | Termometro | Altimetro
Che cosa misura il barometro? | La pressione | La velocità | Il peso
Quale colore viene mescolando blu e giallo? | Verde | Viola | Arancione
Quale colore viene mescolando rosso e giallo? | Arancione | Verde | Viola
Che cosa viaggia più veloce? | La luce | Il suono | Un aereo
Chi formulò la teoria della relatività? | Einstein | Newton | Galileo
Chi scoprì la penicillina? | Fleming | Pasteur | Darwin
Chi inventò la pila elettrica? | Volta | Edison | Galvani
Quale italiano prese il Nobel per la radio? | Marconi | Volta | Meucci
Chi vinse il Nobel sia per la fisica sia per la chimica? | Marie Curie | Einstein | Fermi
Chi capì la gravità guardando una mela, si racconta? | Newton | Galileo | Keplero
Di che cosa è fatto soprattutto il vetro? | Sabbia | Argilla | Gesso
Da che cosa si ricava la carta? | Legno | Sabbia | Lana

# Numeri
Quanti lati ha un esagono? | 6 | 5 | 8
Quanti lati ha un ottagono? | 8 | 6 | 10
Quanto fa 12 per 12? | 144 | 124 | 148
Quanti gradi ha un angolo retto? | 90 | 180 | 45
Quanti minuti ci sono in due ore? | 120 | 100 | 90
Quanti secondi ci sono in un'ora? | 3600 | 360 | 6000
Quante ore ci sono in una settimana? | 168 | 148 | 188
Quanti giorni ha un anno bisestile? | 366 | 365 | 364
Quale mese ha 28 giorni negli anni normali? | Febbraio | Novembre | Aprile
Quante facce ha un cubo? | 6 | 4 | 8
Quanti grammi ci sono in un chilo e mezzo? | 1500 | 150 | 1050
Quanto fa la metà di un quarto? | Un ottavo | Un terzo | Un sesto
Come si scrive 50 in numeri romani? | L | C | D
Come si scrive 40 in numeri romani? | XL | LX | XC
Qual è il numero primo più piccolo? | 2 | 1 | 3
Se ieri era martedì, che giorno è domani? | Giovedì | Mercoledì | Venerdì

# Storia
In che anno Colombo arrivò in America? | 1492 | 1592 | 1392
Quale esploratore ha dato il nome all'America? | Vespucci | Colombo | Magellano
Da quale città partì Marco Polo? | Venezia | Genova | Pisa
Chi fu il primo imperatore romano? | Augusto | Giulio Cesare | Nerone
Chi fondò Roma, secondo la leggenda? | Romolo | Enea | Remo
Chi allattò Romolo e Remo, nella leggenda? | Una lupa | Un'orsa | Una capra
Con quali animali Annibale attraversò le Alpi? | Elefanti | Cammelli | Leoni
In quale città cadde un muro nel 1989? | Berlino | Vienna | Praga
In quale città antica nacque la democrazia? | Atene | Sparta | Roma
In quale Paese nacquero le Olimpiadi? | Grecia | Italia | Egitto
In che anno l'Italia diventò una repubblica? | 1946 | 1861 | 1918
In che anno nacque il Regno d'Italia? | 1861 | 1789 | 1946
Chi guidò la spedizione dei Mille? | Garibaldi | Mazzini | Cavour
In che anno finì la Seconda guerra mondiale? | 1945 | 1918 | 1939
Quale popolo costruì Machu Picchu? | Inca | Maya | Aztechi
Come si chiamavano i re dell'antico Egitto? | Faraoni | Zar | Sultani
Come si chiamavano gli imperatori di Russia? | Zar | Faraoni | Kaiser
Come si chiama la scrittura degli antichi Egizi? | Geroglifici | Rune | Alfabeto greco
Quale nave affondò nel 1912 contro un iceberg? | Titanic | Santa Maria | Lusitania
Chi fu mandato in esilio all'isola d'Elba? | Napoleone | Nerone | Garibaldi

# Arte, libri e musica
Chi dipinse la Gioconda? | Leonardo | Raffaello | Caravaggio
Chi dipinse la volta della Cappella Sistina? | Michelangelo | Raffaello | Giotto
Chi dipinse la Nascita di Venere? | Botticelli | Leonardo | Tiziano
Chi dipinse la Notte stellata? | Van Gogh | Monet | Picasso
Chi dipinse Guernica? | Picasso | Dalí | Goya
Chi scrisse la Divina Commedia? | Dante | Petrarca | Boccaccio
Chi scrisse I promessi sposi? | Manzoni | Leopardi | Verga
Chi sono i promessi sposi di Manzoni? | Renzo e Lucia | Romeo e Giulietta | Paolo e Francesca
Chi scrisse la poesia L'infinito? | Leopardi | Foscolo | Carducci
Chi scrisse Le avventure di Pinocchio? | Collodi | Rodari | De Amicis
Che cosa si allunga a Pinocchio con le bugie? | Il naso | Le orecchie | Le gambe
Chi scrisse Romeo e Giulietta? | Shakespeare | Dante | Molière
Dove vivevano Romeo e Giulietta? | Verona | Venezia | Padova
Chi scrisse l'Iliade, secondo la tradizione? | Omero | Virgilio | Sofocle
Quale eroe torna a Itaca dopo vent'anni? | Ulisse | Achille | Ettore
Dentro che cosa i Greci entrarono a Troia? | Un cavallo | Una botte | Un carro
Chi era il mago di re Artù? | Merlino | Lancillotto | Excalibur
Quanti sono i nani di Biancaneve? | Sette | Sei | Otto
Che cosa perde Cenerentola al ballo? | Una scarpetta | Un guanto | Un anello
Chi si traveste da nonna in Cappuccetto Rosso? | Il lupo | La strega | La volpe
Quante corde ha un violino? | 4 | 5 | 6
Quante corde ha di solito una chitarra? | 6 | 4 | 8
Quanti tasti ha di solito un pianoforte? | 88 | 66 | 100
Quale nota viene dopo il mi? | Fa | Sol | Re
Chi compose Le quattro stagioni? | Vivaldi | Verdi | Rossini
Chi compose l'Aida? | Verdi | Puccini | Rossini
Chi compose la sinfonia con l'Inno alla gioia? | Beethoven | Mozart | Bach
Di quale famiglia fa parte il tamburo? | Percussioni | Archi | Fiati

# Miti
Chi era il re degli dei greci? | Zeus | Ares | Apollo
Come chiamavano Zeus i Romani? | Giove | Marte | Nettuno
Chi era il dio romano del mare? | Nettuno | Marte | Bacco
Chi era la dea romana dell'amore? | Venere | Minerva | Diana
Quale mostro viveva nel labirinto di Creta? | Minotauro | Medusa | Ciclope
Quanti occhi aveva un ciclope? | Uno | Due | Tre
Che cosa aveva Medusa al posto dei capelli? | Serpenti | Foglie | Piume
Qual era il punto debole di Achille? | Il tallone | Il ginocchio | La mano

# In cucina
In quale città è nata la pizza margherita? | Napoli | Roma | Palermo
Quale formaggio va nella carbonara, per tradizione? | Pecorino | Gorgonzola | Mozzarella
Con che cosa si fa il pesto alla genovese? | Basilico | Prezzemolo | Menta
Da quale città viene il panettone? | Milano | Verona | Siena
Da quale città viene il pandoro? | Verona | Milano | Torino
Quale spezia rende giallo il risotto alla milanese? | Zafferano | Curcuma | Paprica
Con quale frutto si fa il guacamole? | Avocado | Mango | Ananas
Da che cosa si ricava il cioccolato? | Cacao | Caffè | Nocciole
Quale cereale c'è nel sushi? | Riso | Mais | Farro
Con quale cereale si fa la polenta gialla? | Mais | Orzo | Riso
Quale latte serve per la mozzarella campana DOP? | Bufala | Capra | Pecora
Quale formaggio c'è nel tiramisù? | Mascarpone | Pecorino | Provola
Con che cosa si fa il marzapane? | Mandorle | Noci | Castagne
Da quale regione vengono le orecchiette? | Puglia | Liguria | Veneto
Da quale regione vengono i cannoli? | Sicilia | Toscana | Piemonte
Da quale Paese vengono i tacos? | Messico | Spagna | Perù

# Sport e giochi
Quanti giocatori ha in campo una squadra di calcio? | 11 | 10 | 12
Quanti giocatori ha in campo una squadra di pallavolo? | 6 | 5 | 7
Quanti giocatori ha in campo una squadra di basket? | 5 | 6 | 7
Quanto dura una partita di calcio, senza recupero? | 90 minuti | 80 minuti | 60 minuti
Ogni quanti anni ci sono le Olimpiadi estive? | 4 | 2 | 5
Quanti anelli ha la bandiera olimpica? | 5 | 4 | 6
Che maglia ha chi è in testa al Giro d'Italia? | Rosa | Gialla | Verde
Che maglia ha chi è in testa al Tour de France? | Gialla | Rosa | Rossa
Quanto è lunga una maratona, circa? | 42 km | 21 km | 50 km
In quale sport si fa meta? | Rugby | Tennis | Nuoto
In quale sport si usa il volano? | Badminton | Tennis | Golf
Quante buche ha di solito un campo da golf? | 18 | 12 | 24
Quale stile di nuoto si fa a pancia in su? | Dorso | Rana | Farfalla
Quale pezzo degli scacchi si muove a L? | Cavallo | Alfiere | Torre
Quale pezzo degli scacchi non si può perdere? | Re | Regina | Alfiere
Quante caselle ha una scacchiera? | 64 | 81 | 100
Quante carte si usano per giocare a scopa? | 40 | 52 | 36

# Parole
Quante lettere ha l'alfabeto italiano? | 21 | 26 | 24
Qual è il plurale di «uovo»? | Uova | Uovi | Uove
Qual è il femminile di «attore»? | Attrice | Attora | Attoressa
Come si dice «gatto» in inglese? | Cat | Dog | Cow
Come si dice «grazie» in francese? | Merci | Gracias | Danke
Come si dice «ciao» in spagnolo? | Hola | Hello | Salut
Come si dice «buongiorno» in tedesco? | Guten Tag | Bonjour | Buenos días
Come si chiama chi ripara le scarpe? | Calzolaio | Falegname | Fabbro
Come si chiama chi cura gli animali? | Veterinario | Pediatra | Dentista
Come si chiama la paura dei ragni? | Aracnofobia | Claustrofobia | Agorafobia
""".lines().filter { it.isNotBlank() && !it.startsWith("#") }.map { riga ->
    val parti = riga.split(" | ")
    Domanda(parti[0], parti[1], parti.drop(2))
}
