package com.jovaleo.dogroupgame.core.giochi

import com.jovaleo.dogroupgame.core.Tracciato

/** I simboli da cercare, in un quadrato di 48 per 48. Girati, restano tutti riconoscibili. */
enum class Simbolo(svg: String) {
    OMBRELLO("M24 5a20 20 0 0 1 20 20H27v12a7 7 0 0 1-14 0h5a2 2 0 0 0 4 0V25H4A20 20 0 0 1 24 5z"),
    CUORE("M24 43C3 29 6 9 16 9c5 0 8 4 8 7 0-3 3-7 8-7 10 0 13 20-8 34z"),
    GOCCIA("M24 4c8 11 15 17 15 26a15 15 0 0 1-30 0c0-9 7-15 15-26z"),
    LUNA("M43 27A20 20 0 1 1 22 5a16 16 0 0 0 21 22z"),
    FULMINE("M29 3L9 27h12l-4 18 22-26H27l6-16z"),
    CASA("M24 5l20 17v21H30V30H18v13H4V22z"),
    PESCE("M4 24c7-13 20-15 29-5l11-8v26l-11-8c-9 10-22 8-29-5z"),
    FOGLIA("M9 44l-5-3 5-7C5 17 18 6 44 5c0 25-11 38-29 34z"),
    CAMPANA("M24 3a4 4 0 0 1 4 4c8 2 11 8 11 16v8l5 6H4l5-6v-8c0-8 3-14 11-16a4 4 0 0 1 4-4zM17 40h14a7 7 0 0 1-14 0z"),
    FUNGO("M24 5c13 0 20 8 20 18H4C4 13 11 5 24 5zM17 26h14l4 17H13z"),
    NUVOLA("M14 39A11 11 0 0 1 12 17a13 13 0 0 1 25-1 12 12 0 0 1-1 23z"),
    TAZZA("M5 14h28v3h3a8 8 0 0 1 0 16h-4a14 14 0 0 1-13 9 14 14 0 0 1-14-14zM33 22v6h3a3 3 0 0 0 0-6z");

    val forma = Tracciato.da(svg)
}
