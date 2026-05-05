# Nakupovalec — Android shopping assistant

Domorodna Android aplikacija (Kotlin + Jetpack Compose), ki:

- spremlja akcije v **Lidlu, Hoferju, Intersparu in Leclercu**;
- te obvešča o novostih, **ko si doma** (geofence okoli vnesene domače lokacije);
- ve, kaj **vsak dan potrebuješ** (npr. mleko, kruh) in ti ob pravem času pripravi
  seznam — opomnik prejmeš na telefon;
- omogoča **ročno dodajanje** artiklov na seznam;
- na podlagi trenutnih akcij in tvoje izbrane lokacije (npr. Grosuplje) predlaga,
  v kateri trgovini se najbolj splača kupiti — in **po potrebi razdeli nakup
  med dve trgovini** (npr. mleko v Sparu po 12 paketov, ostalo v Lidlu);
- **uči se tvojih preferenc**: za vsak izdelek lahko poveš, kje ti je boljši, in
  ti to bo pri naslednjem predlogu upoštevano (rating ±, do 5% premije/popusta
  na efektivno ceno).

## Arhitektura

| Sloj | Komponente |
|---|---|
| UI | Jetpack Compose, Material 3, Navigation. Bottom-bar s 5 zavihki: Domov / Seznam / Akcije / Predlog / Nastavitve. |
| ViewModel | `ShoppingListViewModel`, `OffersViewModel`, `RecommendationViewModel`, `DailyNeedsViewModel`, `SettingsViewModel`. |
| Domena | `RecommendationEngine` — izračuna optimalno trgovino in po potrebi 2 trgovini. |
| Podatki | Room (`AppDatabase` z entitetami `Store`, `Offer`, `ShoppingItem`, `DailyNeed`, `Preference`, `Location`); repozitoriji. |
| Scraperji | `LidlScraper`, `HoferScraper`, `IntersparScraper`, `LeclercScraper` — OkHttp + Jsoup; ko parser ne najde rezultatov, vrne razumne vzorčne ponudbe, da je UI uporaben. |
| Ozadje | WorkManager (`RefreshOffersWorker` na 6h, `ListReminderWorker` na 12h) + Geofence (`HomeGeofence`, `GeofenceBroadcastReceiver`). |
| Obvestila | `Notifier` + 3 kanali (akcije, opomnik, dnevne potrebe). |

## Ključni tokovi

- **Geofence ob prihodu domov** zažene `RefreshOffersWorker` in `ListReminderWorker`.
  Refresh prinese sveže akcije; reminder doda dnevne potrebe (kruh/mleko ipd.) na
  seznam in pošlje obvestilo s povzetkom in predlogom trgovin.
- **Ročno dodajanje** je v zavihku *Seznam*.
- **Predlog** v zavihku *Predlog* prikaže glavno trgovino in po potrebi sekundarno;
  pri vsakem artiklu lahko klikneš »Top tu / Boljše tu / Slabše tu« za učenje.
- **Mesto** za predloge (npr. Grosuplje) vneseš v *Nastavitve*; lokacijo doma uporabi
  geofence.

## Zagon razvojnega okolja

1. Odpri projekt v Android Studio (Giraffe ali novejši — AGP 8.5, Kotlin 2.0).
2. Generiraj wrapper jar: `gradle wrapper` (lokalno) — repozitorij ne ships
   binarnega `gradle-wrapper.jar`.
3. Sync, izberi napravo z Android 8.0+ (minSdk 26), in zaženi.
4. Ob prvem zagonu odobri **Notifications** in **Location (Allow all the time)** —
   geofence rabi background permission.

## Razširitve, ki jih lahko dodaš

- pravi parserji za html/json strukture posameznih trgovin (selektorji v
  `Scrapers.kt` so zaenkrat ohlapni, fallback so vzorčne ponudbe);
- `ImportanceWeights` za obteževanje (npr. razdalja do trgovine v Grosupljem);
- export/import seznamov; sync čez DataStore + WorkManager;
- glasovni vnos artiklov (Speech-to-text) za hitro dodajanje.
