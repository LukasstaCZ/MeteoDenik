package cz.skola.meteodenik.ui

import androidx.annotation.StringRes
import cz.skola.meteodenik.R
import cz.skola.meteodenik.data.DuvodSelhani
import cz.skola.meteodenik.model.StavOvzdusi
import cz.skola.meteodenik.model.StavPocasi

@StringRes
fun DuvodSelhani.textProUzivatele(): Int = when (this) {
    DuvodSelhani.BEZ_PRIPOJENI -> R.string.sit_bez_pripojeni
    DuvodSelhani.SERVER_NEODPOVIDA -> R.string.sit_server_neodpovida
    DuvodSelhani.PRILIS_MNOHO_DOTAZU -> R.string.sit_prilis_mnoho_dotazu
    DuvodSelhani.CHYBA_POZADAVKU -> R.string.sit_chyba_pozadavku
    DuvodSelhani.CHYBA_SERVERU -> R.string.sit_chyba_serveru
    DuvodSelhani.NEPLATNA_ODPOVED -> R.string.sit_neplatna_odpoved
    DuvodSelhani.JINA_CHYBA_SITE -> R.string.sit_jina_chyba
}

@StringRes
fun StavPocasi.textProUzivatele(): Int = when (this) {
    StavPocasi.JASNO -> R.string.pocasi_jasno
    StavPocasi.POLOJASNO -> R.string.pocasi_polojasno
    StavPocasi.ZATAZENO -> R.string.pocasi_zatazeno
    StavPocasi.MLHA -> R.string.pocasi_mlha
    StavPocasi.MRHOLENI -> R.string.pocasi_mrholeni
    StavPocasi.DEST -> R.string.pocasi_dest
    StavPocasi.SNEZENI -> R.string.pocasi_snezeni
    StavPocasi.PREHANKY -> R.string.pocasi_prehanky
    StavPocasi.BOURKA -> R.string.pocasi_bourka
    StavPocasi.NEZNAMY -> R.string.pocasi_neznamy
}

@StringRes
fun StavOvzdusi.textProUzivatele(): Int = when (this) {
    StavOvzdusi.DOBRA -> R.string.ovzdusi_dobra
    StavOvzdusi.MIRNA -> R.string.ovzdusi_mirna
    StavOvzdusi.ZHORSENA -> R.string.ovzdusi_zhorsena
    StavOvzdusi.SPATNA -> R.string.ovzdusi_spatna
    StavOvzdusi.NEZNAMA -> R.string.ovzdusi_neznama
}
