# Rastet e testimit dhe rezultatet e validimit

Testet ekzekutohen me `./test.sh` (ose `test.bat`) pa asnjë varësi të jashtme. `./test.sh --ui` ekzekuton edhe testin e ndërfaqes grafike (kërkon ekran).
Output-i i plotë i ekzekutimit të fundit: [`results/test_output.txt`](results/test_output.txt).

**Rezultati real:** 21/21 teste algoritmike kaluan (2 076 235 kontrolle, 536 ms) + 11/11 kontrolle të ndërfaqes, pa asnjë exception të pakapur. Java 27, macOS (kompiluar me `--release 17`).

## A. Korrektësia e algoritmeve (`TestRunner`)

Çdo kontroll vlen për të tre algoritmet. Një rezultat është korrekt nëse kthen −1 saktësisht kur çelësi mungon, përndryshe një index `r` me `A[r] = key`. Për çdo rast krahasohen edhe versionet `search`, `searchCounted` dhe `trace` (i njëjti index, të njëjtët numërues).

| # | Rasti | Çfarë verifikohet | Kontrolle | Rezultati |
|---|---|---|---|---|
| 1 | Array bosh | −1, trace me një hap NOT_FOUND, 0 probes | 84 | PASS |
| 2 | Array me një element | gjetur / më i vogël / më i madh | 48 | PASS |
| 3 | Çdo index, vlera unike | n ∈ {2, 3, 7, 10, 16, 17, 30, 31, 64, 100}, çdo pozicion kthehet saktë | 5 040 | PASS |
| 4 | Vlera që mungojnë | poshtë minimumit, mbi maksimumin, midis vlerave, MIN/MAX int | 234 | PASS |
| 5 | Indekset kufitare | elementi i parë dhe i fundit, n = 1000 | 36 | PASS |
| 6 | Duplikate | array fiks + 400 array të rastësishëm me vlera 0–9 | 72 135 | PASS |
| 7 | Të gjitha vlerat të barabarta | mbrojtja nga pjesëtimi me zero | 180 | PASS |
| 8 | Numra negativë | vlera të pranishme dhe që mungojnë | 240 | PASS |
| 9 | Vlera ekstreme int | Integer.MIN_VALUE … MAX_VALUE, array që mbulon gjithë intervalin (tejkalim) | 1 005 | PASS |
| 10 | Kontroll i rastësishëm kundrejt `Arrays.binarySearch` | 4 shpërndarje × 60 array (n deri 3000) × 200 target-e, seed 20261212 | 144 000 | PASS |
| 11 | Tre versionet përputhen | rezultati dhe numëruesit e `search` / `searchCounted` / `trace` | 60 000 | PASS |
| 12 | Invariantet e trace-it | INIT i pari, terminal vetëm i fundit, numërues monotonë, një hap PROBE për probe, probe brenda intervalit, FOUND/NOT_FOUND të vërteta, rresht i vlefshëm pseudocode | 978 252 | PASS |
| 13 | Dy fazat e Exponential Search | zgjerimi para intervalit, intervali [17, 29] për n = 30, faza 2 = Binary Search | 10 | PASS |
| 14 | Kufiri i Binary Search | probes ≤ ⌊log₂ n⌋ + 1, krahasime ≤ 2·probes, n deri 100 000 | 4 800 | PASS |
| 15 | Kufiri i Exponential Search | probes ≤ 2(⌊log₂ n⌋ + 1) + 2; target në index 0 → 1 probe | 475 | PASS |
| 16 | Interpolation sipas shpërndarjes | të dhëna lineare → 1 probe; outlier → >10× probes e Binary Search | 1 033 | PASS |

## B. Të dhënat dhe benchmark-u

| # | Rasti | Çfarë verifikohet | Kontrolle | Rezultati |
|---|---|---|---|---|
| 17 | Gjeneruesi i dataset-eve | madhësia, renditja, determinizmi për të njëjtin seed, seed të ndryshëm → të dhëna të ndryshme, modaliteti unik, outlier ekstrem; n deri 100 000 | 808 357 | PASS |
| 18 | Gjeneruesi i target-eve | raporti i suksesit 0/20/50/80/100% (±3%), determinizmi, vlera që mungojnë vërtet edhe në array të dendur | 210 | PASS |
| 19 | Benchmark | një rresht për (shpërndarje, n, algoritëm); validim; probes identike në dy ekzekutime; sukseset identike për të tre algoritmet (ngarkesë identike); probes mesatare = rillogaritje e pavarur; anulimi funksionon | 72 | PASS |
| 20 | Eksporti CSV | header, numri i rreshtave dhe kolonave | 8 | PASS |
| 21 | Parser-i i array-t | ndarës të ndryshëm, negativë, minus Unicode, duplikate, bosh, token i pavlefshëm, tejkalim int, array i parenditur (pa ndryshim), kufiri i gjatësisë, target-i | 16 | PASS |

## C. Ndërfaqja grafike (`UiSmokeTest`)

| # | Rasti | Rezultati |
|---|---|---|
| 1 | Start/Pause/Reset të përsëritura 15 herë, pastaj ekzekutim deri në fund (butoni bëhet “Rinis”) | PASS |
| 2 | Ndërrimi i algoritmit gjatë ekzekutimit rivendos gjendjen | PASS |
| 3 | 12 × Next Step, Prapa, Start dhe ndryshim i madhësisë së dritares gjatë animacionit | PASS (pa exception) |
| 4 | Target i pavlefshëm (“12abc”) → mesazh në shqip | PASS |
| 5 | Array i parenditur → njoftim, array nuk ndryshohet | PASS |
| 6 | “Rendite dhe përdore” rendit vetëm me kërkesë | PASS |
| 7 | Kërkimi në array të personalizuar përfundon | PASS |
| 8 | Token i pavlefshëm në array → mesazh | PASS |
| 9 | EDT mbetet i përgjegjshëm gjatë benchmark-ut (vonesa maksimale 36 ms) | PASS |
| 10 | Benchmark-u nga UI përfundon dhe aktivizon eksportin | PASS |
| 11 | Mesazhi i përfundimit të benchmark-ut | PASS |

## D. Verifikime manuale / vizuale

Screenshots reale në `docs/screenshots/` (të kapura nga `ScreenshotTool`, i cili vizaton pemën reale të komponentëve Swing të aplikacionit):

- 30 elemente shfaqen në 4 rreshta × 8 kolona si në 1440×847 ashtu edhe në 1280×768, pa scroll dhe pa vlera të prera.
- Butonat kryesorë dhe kontrolli i shpejtësisë mbeten të dukshëm në 1280×768 (kontrollet kalojnë në rresht të dytë kur gjerësia nuk mjafton).
- `java -jar SearchLab.jar` u nis me sukses pa gabime në konsolë.
- Kontrolli i teksteve: asnjë emër autori apo metadata e padëshiruar në kod ose në ndërfaqe.
