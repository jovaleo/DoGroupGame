package com.jovaleo.dogroupgame.core.giochi

/** Di che cosa si parla nell'Impostore: lo sanno tutti, anche chi non sa la parola. */
class Argomento(val nome: String, val simbolo: Simbolo)

/** Una parola segreta. */
data class Parola(val testo: String, val argomento: Argomento)

/**
 * Le parole segrete: cose che conoscono anche i bambini, che si possono far capire in tanti modi.
 * Per aggiungerne basta scriverle nella riga del loro argomento.
 */
val PAROLE: List<Parola> = listOf(
    Argomento("Al mare", Simbolo.OMBRELLO) to
        "Ombrellone, Sabbia, Onda, Scoglio, Bagnino, Conchiglia, Medusa, Barca, Granchio, Salvagente, Isola, Costume",
    Argomento("Alle feste", Simbolo.CUORE) to
        "Compleanno, Natale, Carnevale, Matrimonio, Regalo, Torta, Palloncino, Brindisi, Candelina, Ballo, Invito, Coriandoli",
    Argomento("In bagno", Simbolo.GOCCIA) to
        "Doccia, Sapone, Spazzolino, Specchio, Asciugamano, Rubinetto, Pettine, Vasca, Dentifricio, Bilancia, Accappatoio, Spugna",
    Argomento("Di notte", Simbolo.LUNA) to
        "Sogno, Pigiama, Cuscino, Stella, Gufo, Lampione, Incubo, Coperta, Sveglia, Fantasma, Pipistrello, Materasso",
    Argomento("Con la corrente", Simbolo.FULMINE) to
        "Lampadina, Frigorifero, Televisore, Telefono, Lavatrice, Ventilatore, Aspirapolvere, Frullatore, Tostapane, Ascensore, Robot, Semaforo",
    Argomento("In casa", Simbolo.CASA) to
        "Divano, Finestra, Scala, Poltrona, Porta, Cantina, Balcone, Tappeto, Armadio, Camino, Chiave, Cassetto",
    Argomento("Animali", Simbolo.PESCE) to
        "Delfino, Elefante, Coccodrillo, Gatto, Pinguino, Giraffa, Ape, Squalo, Tartaruga, Volpe, Ragno, Cavallo",
    Argomento("In giardino", Simbolo.FOGLIA) to
        "Albero, Rosa, Erba, Formica, Farfalla, Girasole, Radice, Lumaca, Siepe, Annaffiatoio, Altalena, Fontana",
    Argomento("A scuola", Simbolo.CAMPANA) to
        "Lavagna, Zaino, Maestra, Compito, Ricreazione, Penna, Quaderno, Interrogazione, Gita, Pagella, Gomma, Astuccio",
    Argomento("Nelle fiabe", Simbolo.FUNGO) to
        "Strega, Drago, Principessa, Castello, Lupo, Gnomo, Fata, Orco, Sirena, Pozione, Bacchetta, Tesoro",
    Argomento("In cielo", Simbolo.NUVOLA) to
        "Arcobaleno, Neve, Vento, Temporale, Nebbia, Sole, Aereo, Mongolfiera, Aquilone, Grandine, Paracadute, Elicottero",
    Argomento("A tavola", Simbolo.TAZZA) to
        "Pizza, Caffè, Spaghetti, Gelato, Cioccolato, Pane, Formaggio, Patatine, Miele, Minestra, Zucchero, Marmellata",
).flatMap { (argomento, parole) -> parole.split(", ").map { Parola(it, argomento) } }
