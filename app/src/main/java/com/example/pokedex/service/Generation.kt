package com.example.pokedex.service

enum class Generation(val label: String, val offset: Int, val limit: Int) {
    ALL("Todas", 0, 1025),
    GEN1("Gen 1 • Kanto", 0, 151),
    GEN2("Gen 2 • Johto", 151, 100),
    GEN3("Gen 3 • Hoenn", 251, 135),
    GEN4("Gen 4 • Sinnoh", 386, 107),
    GEN5("Gen 5 • Unova", 493, 156),
    GEN6("Gen 6 • Kalos", 649, 72),
    GEN7("Gen 7 • Alola", 721, 88),
    GEN8("Gen 8 • Galar", 809, 96),
    GEN9("Gen 9 • Paldea", 905, 120)

}