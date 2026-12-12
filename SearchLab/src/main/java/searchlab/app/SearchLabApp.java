package searchlab.app;

import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

import searchlab.ui.MainFrame;
import searchlab.ui.Theme;

/** Application entry point: {@code java -jar SearchLab.jar}. */
public final class SearchLabApp {

    private SearchLabApp() {
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        System.setProperty("apple.awt.application.name", "SearchLab");
        System.setProperty("apple.awt.application.appearance", "NSAppearanceNameDarkAqua");
        System.setProperty("sun.java2d.uiScale.enabled", "true");
        SwingUtilities.invokeLater(() -> {
            try {
                installDefaults();
                MainFrame f = new MainFrame();
                f.setVisible(true);
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(null, "SearchLab nuk mund të hapej: " + ex.getMessage(), "Gabim", JOptionPane.ERROR_MESSAGE);
                throw ex;
            }
        });
    }

    /** Dark defaults for standard Swing pieces (tooltips, popups, option panes). */
    public static void installDefaults() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ignored) {
            // the default look and feel is used
        }
        UIManager.put("ToolTip.background", new ColorUIResource(new Color(0x0B2340)));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Theme.TEXT));
        UIManager.put("ToolTip.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x2A5B8F)), BorderFactory.createEmptyBorder(6, 9, 6, 9)));
        UIManager.put("ToolTip.font", new FontUIResource(Theme.font(Font.PLAIN, 12.5f)));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(new Color(0x1E4FB8)));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(Theme.TEXT));
        UIManager.put("ComboBox.background", new ColorUIResource(new Color(0x0C2038)));
        UIManager.put("ComboBox.foreground", new ColorUIResource(Theme.TEXT));
        UIManager.put("ComboBox.disabledForeground", new ColorUIResource(Theme.TEXT3));
        UIManager.put("Panel.background", new ColorUIResource(Theme.BG));
        UIManager.put("OptionPane.background", new ColorUIResource(Theme.BG2));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(Theme.TEXT));
        UIManager.put("Label.foreground", new ColorUIResource(Theme.TEXT));
        UIManager.put("CheckBox.foreground", new ColorUIResource(Theme.TEXT));
        UIManager.put("Slider.focus", new ColorUIResource(new Color(0, 0, 0, 0)));
        ToolTipManager.sharedInstance().setInitialDelay(350);
    }
}
