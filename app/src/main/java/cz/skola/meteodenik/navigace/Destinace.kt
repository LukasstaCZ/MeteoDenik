package cz.skola.meteodenik.navigace

import kotlinx.serialization.Serializable

@Serializable
data object Seznam

@Serializable
data class Detail(val mestoId: Int)

@Serializable
data object Nastaveni

@Serializable
data object PridatMesto

@Serializable
data object Hledani
