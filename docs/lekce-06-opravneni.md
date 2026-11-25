# Lekce 06 — ověření runtime oprávnění k poloze

Oprávnění: `android.permission.ACCESS_COARSE_LOCATION`.

| Stav | Co se má zobrazit | Screenshot po ručním ověření |
|---|---|---|
| `NEZNAMY` | Tlačítko „Zjistit moji polohu“, první žádost otevře systémový dialog. | `lekce-06-poloha-neznamy.png` |
| `ODMITNUTO` | Po jednom zamítnutí se při dalším kliknutí zobrazí vlastní vysvětlení **před** systémovým dialogem. | `lekce-06-poloha-odmitnuto.png` |
| `ODMITNUTO_NATRVALO` | Po opakovaném zamítnutí vysvětlení, že aplikace funguje dál, a odkaz do Nastavení. Bez dalšího systémového dialogu. | `lekce-06-poloha-trvale.png` |
| `UDELENO` | Text „Poloha je povolena“ a skutečné souřadnice, pokud jsou v systému dostupné; jinak text o nedostupnosti. | `lekce-06-poloha-udeleno.png` |

**Proč přibližná a ne přesná poloha:** `ACCESS_COARSE_LOCATION` stačí pro oblast/město, kde má MeteoDeník nabídnout místní počasí. `ACCESS_FINE_LOCATION` poskytuje přesnější určení (typicky GPS); aplikace ho nepotřebuje, takže o něj nemá důvod žádat. Android může přibližnou polohu poskytnout s přesností řádově kilometrů, nikoli přesnou adresu.

**Proč stav trvalého zamítnutí až v callbacku:** `shouldShowRequestPermissionRationale()` je `false` také před první žádostí, takže podle samotné hodnoty při spuštění nelze trvalé zamítnutí poznat. Teprve po výsledku žádosti `false` a současném `shouldShow… == false` aplikace podle modelu z lekce přejde do `ODMITNUTO_NATRVALO`.

## Jak prakticky ověřit

1. Spusťte aplikaci v emulátoru a projděte první žádost a zamítnutí.
2. Po dalším kliknutí ověřte vlastní text vysvětlení a teprve potom systémovou žádost. Zamítněte znovu.
3. Ověřte, že po opakovaném zamítnutí vede tlačítko pouze do Nastavení.
4. V Nastavení povolte polohu. Pokud nemá NETWORK_PROVIDER poslední známý fix, může být výsledek `null`; v tomto případě se zobrazí přeložený informativní text.
5. Pro čisté zopakování testu použijte terminál, viz příkazy níže. Zachyťte všechny čtyři screenshoty do `docs/`.

```bash
adb shell pm revoke cz.skola.meteodenik android.permission.ACCESS_COARSE_LOCATION
adb shell pm clear-permission-flags cz.skola.meteodenik android.permission.ACCESS_COARSE_LOCATION user-set user-fixed
# Doplňte virtuální polohu (zeměpisná délka, šířka):
adb emu geo fix 17.6683 49.2265
```

**Ověření nebylo v tomto ZIPu fyzicky provedeno na emulátoru.** PNG screenshoty je nutné vytvořit v Android Studiu na vlastní instalaci; nebyly vygenerovány ani předstírány.
