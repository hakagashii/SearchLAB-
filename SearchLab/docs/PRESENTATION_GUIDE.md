# Udhëzuesi i prezantimit në universitet

Kohëzgjatja e sugjeruar: 12–15 minuta. Dritarja punon mirë në projektor me 1280×800 ose më shumë.

## Para prezantimit

1. Kontrolloni Java: `java -version` (17 ose më e re).
2. Hapni aplikacionin: `java -jar SearchLab.jar` (ose dyklik mbi JAR-in).
3. Opsionale: ekzekutoni një herë benchmark-un që JIT dhe disku të jenë “të ngrohtë”.
4. Përdorni seed 2026 në Visual Lab dhe seed 42 në Benchmark Lab që rezultatet të jenë të njëjta me ato në dokumentim.

## Skenari (8 demonstrime)

| # | Demonstrimi | Hapat | Çfarë të theksoni |
|---|---|---|---|
| 1 | Array me 30 elemente | Visual Lab → n = 30, Uniforme, seed 2026 → **Gjenero array** | 30 vlerat shfaqen në disa rreshta (p.sh. 4 × 8); index-i nën çdo vlerë |
| 2 | Binary Search hap pas hapi | Zgjidhni Binary Search → **Next Step** (→) disa herë | `low`, `high`, `mid` poshtë kartelave; formula `mid = low + ⌊(high − low)/2⌋`; intervali përgjysmohet; rreshti aktiv i pseudocode |
| 3 | Interpolation Search në të dhëna uniforme | Zgjidhni Interpolation Search, i njëjti target → Next Step | Formula e `pos`; vlerësimi i parë bie shumë afër target-it (në shembull: pos = 22 për target në index 20) |
| 4 | Exponential Search me dy faza | Zgjidhni Exponential Search → Next Step | Faza 1: `bound` = 1, 2, 4, 8, 16, …; mesazhi “Faza 1 përfundoi”; Faza 2: Binary Search në intervalin e gjetur |
| 5 | Ngarkesë identike | Benchmark Lab → të gjitha zgjedhjet aktive, seed 42 → **Ekzekuto benchmark** | Të njëjtat array dhe target-e për të tre; validimi “✓ Të gjitha korrekte”; UI mbetet aktive |
| 6 | Ndikimi i shpërndarjes | Grafiku **Probes**, n = 100 000, shkallë log; pastaj **Shpërndarjet** | Interpolation fiton në Uniforme, humbet në Kuadratike/E grupuar, degradon në Me vlerë ekstreme; kurba e vlerave kundrejt diagonales |
| 7 | Teoria kundrejt matjeve | **Shkallëzimi sipas n** (Uniforme, pastaj Me vlerë ekstreme); skeda **Interpretimi**; seksioni Teoria → Big O kundrejt kohës reale | log n kundrejt log log n kundrejt n; probes ≠ kohë |
| 8 | Eksport CSV | **Eksporto CSV** → hapeni në Excel/LibreOffice | Të dhënat e matura janë të verifikueshme |

## Pyetje të mundshme dhe ku gjendet përgjigjja

- *Pse Exponential Search bën më shumë probes se Binary Search?* — Teoria → Exponential Search; faza 1 shton ≈ log₂ i probes kur target-i nuk është afër fillimit.
- *Si numërohen krahasimet?* — Teoria → Probe dhe krahasim; README → Rregulli i numërimit.
- *A janë kohët e besueshme?* — Benchmark Lab → Metodologjia; docs/BENCHMARK_METHODOLOGY.md.
- *Çfarë ndodh me duplikatet?* — kthehet një index i vlefshëm; Teoria → Udhëzuesi.
- *Si dihet që algoritmet janë korrekte?* — `./test.sh`: mbi 2 milionë kontrolle, krahasim me `Arrays.binarySearch`, rezultatet në docs/TEST_CASES.md.

## Shkurtesa

| Tasti | Veprimi |
|---|---|
| Space | Start / Pause |
| → / ← | Next Step / Prapa |
| R | Reset |
| Ctrl/Cmd + 1, 2, 3 | Visual Lab, Benchmark Lab, Teoria |
