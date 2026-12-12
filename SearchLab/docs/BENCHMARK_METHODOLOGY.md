# Metodologjia e benchmark-ut

## Qëllimi

Të matet si ndikon shpërndarja e të dhënave të renditura në performancën e Interpolation Search dhe Exponential Search, krahasuar me Binary Search.

## Variablat

| Lloji | Vlerat |
|---|---|
| Shpërndarja | Uniforme, Kuadratike (u²·R), E grupuar (2–6 grupe Gaussiane, σ = 1,2% e R), Me vlerë ekstreme (n−1 vlera në [0, R/10], e fundit min(1000·R, 10⁹)) |
| Madhësia n | 100, 1 000, 10 000, 100 000 |
| Intervali i vlerave R | max(1000, 10·n) |
| Kërkime për kombinim | 200 – 5 000 (parazgjedhur 1 000) |
| Kërkime të suksesshme | 0 – 100% (parazgjedhur 80%) |
| Metrikat | probes mesatare, krahasime mesatare, max probes, ns/kërkim (mediana, mesatarja, min, σ), koha totale |

## Procedura

1. **Warm-up global i JIT**: secili algoritëm ekzekutohet mbi dy dataset-e (uniform dhe kuadratik, n = 4096) në 12 raunde para çdo matjeje.
2. **Të dhëna identike**: për çdo (shpërndarje, n) gjenerohet një array me `seed·1 000 003 + ordinal·7 919 + n` dhe një sekuencë target-esh me një seed të derivuar. **Të gjithë algoritmet kërkojnë të njëjtat target-e në të njëjtin array.**
3. **Target-e të pasuksesshme**: 85% zgjidhen brenda boshllëqeve midis vlerave fqinje (ndjekin shpërndarjen), 15% jashtë intervalit të vlerave.
4. **Kalimi i numërimit (pa kohë)**: `searchCounted` për çdo target; çdo rezultat verifikohet me `Arrays.binarySearch` si referencë (ekzistenca dhe `A[r] = key`) dhe krahasohet me versionin e pastër `search`.
5. **Kalibrimi**: sekuenca përsëritet `passes` herë që një matje të zgjasë ≥ 2 ms (rezolucioni i `System.nanoTime()` bëhet i papërfillshëm).
6. **Warm-up për kombinim**: 1–10 raunde (parazgjedhur 3).
7. **Matjet**: 3–20 përsëritje (parazgjedhur 5). Renditja e algoritmeve **rrotullohet** në çdo përsëritje për të ulur efektin e renditjes.
8. **Raportimi**: mediana e ns/kërkim (rezistente ndaj zhurmës), si dhe mesatarja, minimumi dhe devijimi standard.
9. **Anti dead-code**: çdo index i kthyer mblidhet në një checksum që publikohet në një fushë `volatile`; JIT nuk mund t'i eliminojë thirrjet.
10. **Thread në sfond**: `SwingWorker`, me progres dhe anulim.

## Kufizimet

- Koha varet nga procesori, cache, versioni i JVM, frekuenca dhe ngarkesa e sistemit. Krahasoni vetëm rezultate të së njëjtës makinë dhe të së njëjtës ekzekutim.
- Diferenca të vogla (≈10% ose më pak) nuk janë provë e qëndrueshme se një algoritëm është më i shpejtë.
- Probes dhe krahasimet janë deterministe; ato pasqyrojnë drejtpërdrejt analizën teorike.
- Nuk përdoret JMH, sepse projekti nuk lejon varësi të jashtme; procedura e mësipërme imiton parimet kryesore të tij (warm-up, përsëritje, blackhole/checksum, kalibrim).

## Rezultatet reale të një ekzekutimi (seed 42, parametrat e parazgjedhur)

Skedarët: [`results/benchmark_seed42.csv`](results/benchmark_seed42.csv) dhe [`results/benchmark_seed42_console.txt`](results/benchmark_seed42_console.txt) — të prodhuar me `java -cp SearchLab.jar searchlab.app.BenchmarkCli`.

Mjedisi: Java 27 (OpenJDK 64-Bit Server VM), macOS aarch64, 14 CPU logjike. Probes mesatare për kërkim, n = 100 000:

| Shpërndarja | Binary | Interpolation | Exponential | Max probes Interpolation |
|---|---|---|---|---|
| Uniforme | 15,72 | **3,75** | 30,30 | 9 |
| Kuadratike | **15,64** | 19,02 | 30,53 | 267 |
| E grupuar | **15,57** | 28,89 | 30,11 | 84 |
| Me vlerë ekstreme | **15,17** | 25 520,70 | 29,95 | 49 042 |

Vërejtje që dalin drejtpërdrejt nga numrat:
- Në të dhëna uniforme, Interpolation Search kreu ≈ 4,2× më pak probes se Binary Search, dhe numri i tij i probes u rrit vetëm nga 2,20 (n = 100) në 3,75 (n = 100 000), ndërsa Binary Search nga 5,90 në 15,72 — në përputhje me O(log log n) kundrejt O(log n).
- Në shpërndarjen me vlerë ekstreme, probes e Interpolation Search u rritën afërsisht në proporcion me n (47 → 473 → 4 934 → 25 521): sjellje lineare, rasti O(n).
- Exponential Search kreu ≈ 2× probes e Binary Search për target-e të shpërndarë në gjithë array-n (faza 1 shton ≈ log₂ i probes).
- Koha mediane ndoqi të njëjtën renditje si probes në këtë ekzekutim, por me diferenca më të vogla në uniform (8,3 ns kundrejt 14,5 ns për n = 100 000), sepse një probe e interpolimit kushton më shumë.

Këto numra vlejnë për këtë makinë dhe këtë ekzekutim; benchmark-u në aplikacion i rimat ato në kompjuterin e prezantimit.
