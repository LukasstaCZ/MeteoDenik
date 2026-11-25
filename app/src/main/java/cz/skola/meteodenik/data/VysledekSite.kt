package cz.skola.meteodenik.data

import java.time.format.DateTimeParseException
import java.net.ConnectException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

sealed interface VysledekSite<out T> {
    data class Uspech<out T>(val data: T) : VysledekSite<T>
    data class Selhani(val duvod: DuvodSelhani) : VysledekSite<Nothing>
}

enum class DuvodSelhani {
    BEZ_PRIPOJENI,
    SERVER_NEODPOVIDA,
    PRILIS_MNOHO_DOTAZU,
    CHYBA_POZADAVKU,
    CHYBA_SERVERU,
    NEPLATNA_ODPOVED,
    JINA_CHYBA_SITE
}

// 11. zrušené volání nikdy nepřevádíme na chybu
suspend fun <T> bezpecneVolani(volani: suspend () -> T): VysledekSite<T> = try {
    VysledekSite.Uspech(volani())
} catch (e: CancellationException) {
    throw e
} catch (e: SocketTimeoutException) {
    VysledekSite.Selhani(DuvodSelhani.SERVER_NEODPOVIDA)
} catch (e: UnknownHostException) {
    VysledekSite.Selhani(DuvodSelhani.BEZ_PRIPOJENI)
} catch (e: ConnectException) {
    VysledekSite.Selhani(DuvodSelhani.BEZ_PRIPOJENI)
} catch (e: HttpException) {
    val duvod = when (e.code()) {
        429 -> DuvodSelhani.PRILIS_MNOHO_DOTAZU
        in 400..499 -> DuvodSelhani.CHYBA_POZADAVKU
        in 500..599 -> DuvodSelhani.CHYBA_SERVERU
        else -> DuvodSelhani.JINA_CHYBA_SITE
    }
    VysledekSite.Selhani(duvod)
} catch (e: SerializationException) {
    VysledekSite.Selhani(DuvodSelhani.NEPLATNA_ODPOVED)
} catch (e: DateTimeParseException) {
    VysledekSite.Selhani(DuvodSelhani.NEPLATNA_ODPOVED)
} catch (e: IllegalArgumentException) {
    VysledekSite.Selhani(DuvodSelhani.NEPLATNA_ODPOVED)
} catch (e: SocketException) {
    VysledekSite.Selhani(DuvodSelhani.BEZ_PRIPOJENI)
} catch (e: IOException) {
    VysledekSite.Selhani(DuvodSelhani.JINA_CHYBA_SITE)
}
