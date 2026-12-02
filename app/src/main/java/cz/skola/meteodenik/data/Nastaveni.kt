package cz.skola.meteodenik.data

import kotlinx.coroutines.flow.Flow

interface Nastaveni {
    val jednotka: Flow<Jednotka>
    suspend fun nastavJednotku(nova: Jednotka)
}
