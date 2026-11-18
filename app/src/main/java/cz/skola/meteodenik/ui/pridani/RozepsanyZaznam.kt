package cz.skola.meteodenik.ui.pridani

import android.os.Parcelable
import androidx.compose.runtime.saveable.listSaver
import kotlinx.parcelize.Parcelize

@Parcelize
data class RozepsanyZaznam(
    val nazev: String = "",
    val poznamka: String = "",
    val teplota: String = ""
) : Parcelable

// 8. saver pro případ bez parcelize
val zaznamListSaver = listSaver<RozepsanyZaznam, String>(
    save = { listOf(it.nazev, it.poznamka, it.teplota) },
    restore = { RozepsanyZaznam(it[0], it[1], it[2]) }
)
