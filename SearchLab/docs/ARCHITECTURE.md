# Algoritmet dhe arkitektura

## 1. Parimet e projektimit

1. **Logjika e algoritmeve është e ndarë nga ndërfaqja.** Paketa `algorithms` nuk importon asgjë nga Swing.
2. **Tre hyrje, një logjikë.** Çdo algoritëm ofron:
   - `search(a, key)` — versioni i pastër, i përdorur për matjen e kohës;
   - `searchCounted(a, key, counter)` — numëron probes dhe krahasimet e çelësit;
   - `trace(a, key)` — regjistron çdo gjendje për vizualizimin hap pas hapi.
   Testet verifikojnë që të tre kthejnë të njëjtin index dhe që numëruesit e `trace` janë identikë me ato të `searchCounted`.
3. **Vizualizimi riprodhon trace-in.** `ArrayView` ngjyros kartelat vetëm nga fushat e `SearchStep` (`lo`, `hi`, `mutedBelow`, `mutedAbove`, `probe`, `bound`, `result`). Nuk ka logjikë kërkimi në UI.
4. **Determinizëm.** Të dhënat dhe target-et gjenerohen me `SplittableRandom` dhe seed të dukshëm.

## 2. Paketat

| Paketa | Përgjegjësia | Klasat kryesore |
|---|---|---|
| `app` | hyrja dhe mjete pa ndërfaqe | `SearchLabApp`, `BenchmarkCli`, `ScreenshotTool` |
| `algorithms` | implementimet | `SearchAlgorithm`, `AlgorithmType`, `BinarySearch`, `InterpolationSearch`, `ExponentialSearch` |
| `model` | gjendja dhe metrikat | `Counter`, `SearchStep`, `SearchTrace`, `TraceBuilder`, `Phase`, `StepKind` |
| `data` | gjenerimi i të dhënave | `Distribution`, `DatasetGenerator`, `WorkloadGenerator` |
| `benchmark` | eksperimentet | `BenchmarkConfig`, `BenchmarkRunner`, `BenchmarkResult`, `BenchmarkReport`, `CsvExporter`, `Interpretation` |
| `visualization` | vizatim Java2D | `ArrayView`, `IntervalStrip`, `PseudocodeView`, `ChartBase`, `GroupedBarChart`, `LineChart`, `DistributionChart` |
| `ui` | ekranet | `MainFrame`, `VisualLabPanel`, `ExplanationPanel`, `BenchmarkLabPanel`, `TheoryPanel`, `TheoryContent`, `Theme` |
| `ui.components` | kontrolle të personalizuara | `BlueButton`, `GlassCard`, `SegmentedControl`, `OptionList`, `MetricTile`, `Chip`, `WrapText`, `Widgets` |
| `utils` | ndihmës | `ArrayParser`, `Fmt` |
| `tests` | testet | `TestRunner`, `UiSmokeTest` |

Rrjedha e të dhënave në Visual Lab:

```
DatasetGenerator ─► int[] ─► SearchAlgorithm.trace() ─► SearchTrace (List<SearchStep>)
                                                         │
                     Timer / Next Step / Prapa ──────────┤
                                                         ▼
                                  ArrayView · IntervalStrip · ExplanationPanel · PseudocodeView
```

Rrjedha në Benchmark Lab:

```
BenchmarkConfig ─► BenchmarkRunner (SwingWorker, thread në sfond)
                     ├─ DatasetGenerator + WorkloadGenerator (të njëjtat për të gjithë algoritmet)
                     ├─ searchCounted() → probes, krahasime, validim
                     └─ search() + System.nanoTime() → kohë
                  ─► BenchmarkReport ─► grafikë, tabelë, Interpretation, CsvExporter
```

## 3. Algoritmet

### 3.1 Binary Search
```
low ← 0; high ← n − 1
while low ≤ high:
  mid ← low + ⌊(high − low)/2⌋          (implementuar si (low + high) >>> 1, pa tejkalim)
  if A[mid] = key: return mid
  if A[mid] < key: low ← mid + 1
  else: high ← mid − 1
return −1
```
Kompleksiteti: best O(1), average O(log n), worst O(log n) — maksimumi ⌊log₂ n⌋ + 1 probes (verifikuar në teste). Hapësira O(1).

### 3.2 Interpolation Search
```
while low ≤ high ∧ A[low] ≤ key ≤ A[high]:
  if A[high] = A[low]: pos ← low                    (shmang pjesëtimin me zero)
  else: pos ← low + ⌊(key − A[low])·(high − low) / (A[high] − A[low])⌋
  ...
```
- Llogaritja bëhet me `long` (64-bit): `(key − A[low])` mund të arrijë 2³², shumëzuar me `(high − low)` < 2³¹ → < 2⁶³. Nuk ka tejkalim për asnjë vlerë int.
- Meqë `A[low] ≤ key ≤ A[high]`, gjithmonë `low ≤ pos ≤ high`.
- Kompleksiteti: best O(1), i pritur O(log log n) për çelësa uniformë, worst O(n). Hapësira O(1).

### 3.3 Exponential Search
```
if n = 0: return −1
if A[0] = key: return 0
bound ← 1
while bound < n ∧ A[bound] < key: bound ← 2·bound   (i mbrojtur nga tejkalimi)
Binary Search në [⌊bound/2⌋ + 1, min(bound, n − 1)]
```
Kompleksiteti: O(log i), ku i = pozicioni i target-it; worst O(log n). Hapësira O(1).

### 3.4 Duplikatet
Të tre algoritmet kthejnë **një** index të vlefshëm të target-it. Testet pranojnë çdo index `r` me `A[r] = key` dhe kontrollojnë `−1` vetëm kur çelësi mungon.

## 4. Modeli i trace-it

`SearchStep` përmban: llojin (`INIT`, `PROBE`, `DECISION`, `RANGE`, `FOUND`, `NOT_FOUND`), fazën, intervalin aktiv `[lo, hi]`, kufijtë e eliminimit, index-in e inspektuar dhe emrin e tij (`mid`/`pos`/`bound`/`a[0]`), `bound`, rezultatin, **numëruesit kumulativë**, rreshtin e pseudocode dhe tekstet (titull, shpjegim, formulë).

Invariantet e verifikuara nga testet (mbi mijëra trace të rastësishme):
- hapi i parë është `INIT`, vetëm i fundit është terminal;
- numëruesit janë monotonë dhe totali i tyre = `searchCounted`;
- një hap `PROBE` për çdo probe, dhe probe ndodhet brenda intervalit aktiv;
- `FOUND` tregon index-in real, `NOT_FOUND` ndodh vetëm kur çelësi mungon;
- çdo hap ka shpjegim dhe rresht të vlefshëm pseudocode.

## 5. Ndërfaqja

- **Swing + Java2D**, pa varësi të jashtme. Look-and-feel cross-platform me UI delegates të personalizuara (combo, checkbox, slider, scrollbar).
- `ArrayView` zgjedh madhësinë më të madhe të kartelës për të cilën rrjeti i balancuar (`rows = ⌈n / maxCols⌉`, `cols = ⌈n / rows⌉`) hyn në gjerësinë dhe lartësinë e disponueshme; scroll vertikal vetëm kur as madhësia minimale nuk mjafton. Rillogaritet në çdo ndryshim të dritares.
- Animacionet: interpolim i ngjyrave për kartelë (60 fps, `javax.swing.Timer`), ngritje e kartelës së inspektuar, hyrje e shkallëzuar e kartelave, fade midis seksioneve.
- Benchmark-u ekzekutohet në `SwingWorker`; UI përditësohet vetëm në EDT.
- Tastiera: Space/→/←/R në Visual Lab, Ctrl/Cmd + 1/2/3 për seksionet, shigjetat në listat e zgjedhjes.

## 6. Trajtimi i gabimeve

| Rasti | Sjellja |
|---|---|
| Array bosh | algoritmet kthejnë −1; trace me një hap shpjegues; UI njofton |
| Karaktere të pavlefshme | mesazh me vlerën dhe pozicionin |
| Vlerë jashtë int | mesazh me kufijtë e int |
| Array i parenditur | nuk aplikohet; ofrohet butoni “Rendite dhe përdore” (vetëm me kërkesë) |
| Target i pavlefshëm | fusha shënohet me të kuqe, mesazh në shqip, Start nuk vazhdon |
| Start/Pause/Reset të përsëritura, ndërrimi i algoritmit gjatë ekzekutimit, ndryshimi i dritares | të testuara në `UiSmokeTest` |
