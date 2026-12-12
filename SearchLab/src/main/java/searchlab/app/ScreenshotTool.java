package searchlab.app;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;

import searchlab.benchmark.BenchmarkConfig;
import searchlab.benchmark.BenchmarkReport;
import searchlab.benchmark.BenchmarkRunner;
import searchlab.data.Distribution;
import searchlab.ui.MainFrame;

/**
 * Captures real screenshots of the running application by painting its Swing component tree into images.
 * Usage: {@code java -cp SearchLab.jar searchlab.app.ScreenshotTool <outDir> [width height]}
 */
public final class ScreenshotTool {

    private ScreenshotTool() {
    }

    public static void main(String[] args) throws Exception {
        Path out = Path.of(args.length > 0 ? args[0] : "docs/screenshots");
        int w = args.length > 2 ? Integer.parseInt(args[1]) : 1440;
        int h = args.length > 2 ? Integer.parseInt(args[2]) : 900;
        Files.createDirectories(out);
        MainFrame[] holder = new MainFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            SearchLabApp.installDefaults();
            MainFrame f = new MainFrame();
            f.setMinimumSize(new Dimension(800, 600));
            f.setSize(w, h);
            f.setVisible(true);
            holder[0] = f;
        });
        MainFrame f = holder[0];
        Thread.sleep(1500);
        String suffix = "_" + f.getContentPane().getWidth() + "x" + f.getContentPane().getHeight();

        // 1. Binary Search, 30 elements, a few steps in
        SwingUtilities.invokeAndWait(() -> f.visualLab.demo(0, 30, Distribution.UNIFORM, 3));
        Thread.sleep(1200);
        capture(f, out.resolve("01_visual_binary_30" + suffix + ".png"));

        // 2. Interpolation Search on uniform data
        SwingUtilities.invokeAndWait(() -> f.visualLab.demo(1, 30, Distribution.UNIFORM, 2));
        Thread.sleep(1200);
        capture(f, out.resolve("02_visual_interpolation" + suffix + ".png"));

        // 3. Exponential Search, stage 2 visible
        SwingUtilities.invokeAndWait(() -> f.visualLab.demo(2, 30, Distribution.UNIFORM, 8));
        Thread.sleep(1200);
        capture(f, out.resolve("03_visual_exponential" + suffix + ".png"));

        // 4. Finished search (found), 50 elements quadratic
        SwingUtilities.invokeAndWait(() -> f.visualLab.demo(0, 50, Distribution.QUADRATIC, 40));
        Thread.sleep(1200);
        capture(f, out.resolve("04_visual_found_50" + suffix + ".png"));

        // 5. Benchmark with real measurements
        BenchmarkConfig cfg = BenchmarkConfig.defaults();
        BenchmarkReport rep = new BenchmarkRunner().run(cfg, (d, t, m) -> System.out.println("  " + m));
        SwingUtilities.invokeAndWait(() -> {
            f.select(1);
            f.benchmarkLab.setReport(rep);
            f.benchmarkLab.showChart(0, 0);
        });
        Thread.sleep(1200);
        capture(f, out.resolve("05_benchmark_probes" + suffix + ".png"));
        SwingUtilities.invokeAndWait(() -> f.benchmarkLab.showChart(3, 1));
        Thread.sleep(800);
        capture(f, out.resolve("06_benchmark_scaling" + suffix + ".png"));
        SwingUtilities.invokeAndWait(() -> f.benchmarkLab.showChart(4, 2));
        Thread.sleep(800);
        capture(f, out.resolve("07_benchmark_distributions" + suffix + ".png"));
        SwingUtilities.invokeAndWait(() -> f.benchmarkLab.showChart(2, 0));
        Thread.sleep(800);
        capture(f, out.resolve("08_benchmark_time" + suffix + ".png"));

        // 6. Theory
        SwingUtilities.invokeAndWait(() -> f.select(2));
        Thread.sleep(800);
        capture(f, out.resolve("09_theory" + suffix + ".png"));

        SwingUtilities.invokeAndWait(f::dispose);
        System.out.println("Screenshots: " + out.toAbsolutePath());
        System.exit(0);
    }

    private static void capture(MainFrame f, Path file) throws Exception {
        BufferedImage[] img = new BufferedImage[1];
        SwingUtilities.invokeAndWait(() -> {
            JComponent root = (JComponent) f.getContentPane();
            BufferedImage b = new BufferedImage(root.getWidth(), root.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = b.createGraphics();
            root.paintAll(g);
            g.dispose();
            img[0] = b;
        });
        ImageIO.write(img[0], "png", new File(file.toString()));
        System.out.println("  " + file.getFileName());
    }
}
