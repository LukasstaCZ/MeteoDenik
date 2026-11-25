package cz.skola.meteodenik.navigace

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import cz.skola.meteodenik.data.MestaZdroj
import cz.skola.meteodenik.model.Mesto
import cz.skola.meteodenik.ui.MestaObrazovka
import cz.skola.meteodenik.ui.hledani.HledaniObrazovka
import cz.skola.meteodenik.ui.detail.DetailObrazovka
import cz.skola.meteodenik.ui.nastaveni.NastaveniObrazovka
import cz.skola.meteodenik.ui.pridani.PridatMestoObrazovka

@Composable
fun MeteoDenikNavHost(onZapsatZaznam: (Mesto) -> Unit) {
    val navController = rememberNavController()

    fun vratitSe(): Unit {
        if (!navController.popBackStack()) {
            navController.navigate(Seznam) { launchSingleTop = true }
        }
    }

    NavHost(navController = navController, startDestination = Seznam) {
        composable<Seznam> {
            MestaObrazovka(
                onOtevritMesto = { id ->
                    navController.navigate(Detail(mestoId = id)) { launchSingleTop = true }
                },
                onZapsatZaznam = onZapsatZaznam,
                onNastaveni = {
                    navController.navigate(Nastaveni) { launchSingleTop = true }
                },
                onHledani = {
                    navController.navigate(Hledani) { launchSingleTop = true }
                },
                onPrejitNaPridani = {
                    navController.navigate(PridatMesto) { launchSingleTop = true }
                }
            )
        }
        composable<Detail>(
            deepLinks = listOf(navDeepLink<Detail>(basePath = "meteodenik://mesto/detail"))
        ) {
            DetailObrazovka(onZpet = ::vratitSe)
        }
        composable<Nastaveni> {
            NastaveniObrazovka(onZpet = ::vratitSe)
        }
        composable<Hledani> {
            HledaniObrazovka(
                onZpet = ::vratitSe,
                onMestoPridano = {
                    navController.navigate(Seznam) {
                        popUpTo<Seznam> { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<PridatMesto> {
            PridatMestoObrazovka(
                onUlozit = { nazev, teplota, poznamka ->
                    MestaZdroj.pridej(nazev, teplota, poznamka)
                },
                onUlozeno = {
                    // 8. po uložení se přidání odstraní ze zásobníku
                    navController.navigate(Seznam) {
                        popUpTo<Seznam> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onZpet = ::vratitSe
            )
        }
    }
}
