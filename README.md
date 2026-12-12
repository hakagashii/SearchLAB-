# SearchLab — BLUE 3D

Aplikacion desktop në Java për vizualizimin dhe analizën e performancës së **Binary Search**, **Interpolation Search** dhe **Exponential Search**.

## Punuar nga

- **Haka Gashi**
- **Anduena Zogaj**
- **Blearta Kodraliu**
- **Liberta Gashi**

Lënda: *Analiza e Algoritmeve* · Tema NR 3 — *Interpolation Search dhe Exponential Search: implementimi dhe analiza e performancës* (krahasim me Binary Search dhe ndikimi i shpërndarjes së të dhënave).

![Visual Lab](docs/screenshots/01_visual_binary_30_1440x847.png)

## Nisja e shpejtë

```bash
java -jar SearchLab.jar
```

Kërkesa: **Java 17 ose më e re** (JRE/JDK). Nuk ka varësi të jashtme, nuk kërkon internet. Funksionon në macOS, Windows dhe Linux.

## Ndërtimi nga kodi burimor

| Sistemi | Ndërtimi | Testet |
|---|---|---|
| macOS / Linux | `./build.sh` | `./test.sh` (ose `./test.sh --ui` për testin e ndërfaqes) |
| Windows | `build.bat` | `test.bat` (ose `test.bat --ui`) |

`build.sh` / `build.bat` kompilojnë me `javac --release 17` dhe krijojnë `SearchLab.jar` në rrënjën e projektit.

Mjete shtesë brenda të njëjtit JAR:

```bash
java -cp SearchLab.jar searchlab.app.BenchmarkCli rezultatet.csv     # benchmark pa ndërfaqe, eksport CSV
java -cp SearchLab.jar searchlab.app.ScreenshotTool docs/screenshots 1440 900   # screenshots reale të aplikacionit
```

## Tre tabs kryesore

Aplikacioni përmban **Visual Lab**, **Benchmark Lab** dhe **Teoria & Udhëzuesi**, të ndërtuara për demonstrim praktik dhe analizë krahasuese.

## Çfarë përmban aplikacioni

### 1. Visual Lab
- Zgjedhja e algoritmit, gjenerimi i array-t (n = 10 … 200, 4 shpërndarje, seed i përsëritshëm) ose array i personalizuar.
- Target i shkruar, i zgjedhur me klikim mbi kartelë, ose i rastësishëm (ekzistues / mungues).
- **Start, Pause, Next Step, Prapa, Reset** dhe shpejtësi e rregullueshme; shkurtesa: Space, →, ←, R.
- Kartelat 3D vendosen në **disa rreshta** sipas gjerësisë dhe lartësisë së dritares (p.sh. 30 vlera → 4 × 8 ose 3 × 10), pa scroll horizontal; madhësia e kartelave përshtatet që të mos nevojitet scroll vertikal kur kjo është e mundur.
- Ngjyrat: pa vizituar, intervali aktiv (cyan), index i kontrolluar (portokalli), i eliminuar, u gjet (jeshile), nuk u gjet (e kuqe).
- Paneli i shpjegimit: tekst në shqip për çdo hap, formula (mid, pos, bound), metrikat live (probes, krahasime, intervali, index-i, rezultati), pseudocode me rreshtin aktual dhe historiku i hapave.
- Vizualizimi riprodhon **trace-in real** të algoritmit — asnjë hap nuk shpiket.

### 2. Benchmark Lab
- 4 shpërndarje: Uniforme, Kuadratike, E grupuar, Me vlerë ekstreme (outlier).
- n = 100, 1 000, 10 000, 100 000; numri i kërkimeve, përqindja e suksesit, përsëritjet, warm-up, seed.
- Ngarkesë identike për të gjithë algoritmet, warm-up i JIT, matje të përsëritura me `System.nanoTime()`, mediana, validim i çdo rezultati, checksum kundër eliminimit të kodit.
- Grafikë Java2D me tooltip: probes, krahasime, kohë (ns/kërkim), shkallëzimi sipas n, forma e shpërndarjeve.
- Tabela me renditje, interpretim i ndërtuar vetëm nga numrat e matur, eksport CSV.
- Ekzekutim në sfond (SwingWorker) me progres dhe anulim.

### 3. Teoria & Udhëzuesi
Shpjegimi i algoritmeve, pseudocode, shembuj të ekzekutuar realisht nga implementimi, complexity (best/average/worst, hapësira), probe kundrejt krahasimit, Big O kundrejt kohës reale, udhëzuesi i përdorimit, skenari i prezantimit dhe referencat.

## Struktura e projektit

```
SearchLab/
├── SearchLab.jar                 JAR i ekzekutueshëm
├── build.sh · build.bat          ndërtimi
├── test.sh · test.bat            testet
├── src/main/java/searchlab/
│   ├── app/            hyrja (SearchLabApp), BenchmarkCli, ScreenshotTool
│   ├── algorithms/     BinarySearch, InterpolationSearch, ExponentialSearch
│   ├── model/          Counter, SearchStep, SearchTrace, TraceBuilder, Phase, StepKind
│   ├── data/           DatasetGenerator, WorkloadGenerator, Distribution
│   ├── benchmark/      BenchmarkRunner, BenchmarkConfig/Result/Report, CsvExporter, Interpretation
│   ├── visualization/  ArrayView, IntervalStrip, PseudocodeView, grafikët
│   ├── ui/             MainFrame, VisualLabPanel, BenchmarkLabPanel, TheoryPanel, Theme
│   │   └── components/ butona, karta, kontrolle të personalizuara
│   └── utils/          ArrayParser, Fmt
├── tests/searchlab/tests/        TestRunner (algoritme, trace, benchmark), UiSmokeTest (GUI)
└── docs/
    ├── ARCHITECTURE.md           algoritmet dhe arkitektura
    ├── BENCHMARK_METHODOLOGY.md  metodologjia e matjeve
    ├── PRESENTATION_GUIDE.md     udhëzuesi i prezantimit
    ├── TEST_CASES.md             rastet e testimit dhe rezultatet reale
    ├── results/                  output real i testeve dhe benchmark-ut (CSV)
    └── screenshots/              screenshots reale (1440×847 dhe 1280×768)
```

## Sjellja me duplikate

Kur target-i përsëritet, çdo algoritëm kthen **një** index të vlefshëm `i` me `A[i] = target` (jo domosdoshmërisht të parin). Animacioni tregon gjithmonë index-in që kthen realisht algoritmi.

## Rregulli i numërimit

- **Probe** — një element i zgjedhur dhe i inspektuar nga algoritmi (`mid`, `pos`, `A[0]`, `A[bound]`).
- **Krahasim i çelësit** — çdo test `==`, `<`, `>` midis target-it dhe një elementi (përfshirë dy testet e kufijve të Interpolation Search). Krahasimet e indekseve dhe `A[high] = A[low]` nuk numërohen.

## Referenca

Clifford A. Shaffer, *Data Structures and Algorithm Analysis*, botimi 3: Kap. 9.1 (kërkimi në array të renditur: Binary Search, kërkimi me interpolim) dhe Kap. 3.11 (analiza empirike). Exponential Search nuk trajtohet në këto seksione — shih Bentley & Yao (1976). Detajet në `docs/ARCHITECTURE.md`.
